package com.ait.app.serviceImplExtra;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ait.app.dto.PaymentInitiationResponseDto;
import com.ait.app.dto.PaymentRequestDto;
import com.ait.app.entity.Order;
import com.ait.app.entity.Payment;
import com.ait.app.exception.PaymentException;
import com.ait.app.repository.OrderRepository;
import com.ait.app.repository.PaymentRepository;
import com.ait.app.service.PaymentService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final StripeGatewayService stripeGatewayService;

    private Order validatedOrder(PaymentRequestDto dto) {
        if (dto.getOrderId() == null || dto.getOrderId() <= 0 || dto.getOrderId() > Integer.MAX_VALUE) {
            throw new PaymentException("A valid order is required", HttpStatus.BAD_REQUEST);
        }
        Order order = orderRepository.findById(dto.getOrderId().intValue())
            .orElseThrow(() -> new PaymentException("Order not found", HttpStatus.NOT_FOUND));
        com.ait.app.config.AccountAccess.require(order.getUser());
        if ("CANCELLED".equals(order.getOrderStatus()) || "PAID".equals(order.getPaymentStatus())) {
            throw new PaymentException("Order cannot accept this payment", HttpStatus.BAD_REQUEST);
        }
        return order;
    }

    @Override
    @Transactional
    public PaymentInitiationResponseDto initiatePayment(PaymentRequestDto dto) {
        log.info("Initiating payment for orderId: {}", dto.getOrderId());

        try {
            // Stripe expects amount in smallest currency unit (cents)
            Order validated = validatedOrder(dto);
            long amountInSmallestUnit = validated.getTotalAmount().movePointRight(2).longValueExact();

            PaymentIntent intent = stripeGatewayService.createPaymentIntent(
                amountInSmallestUnit, 
                "inr"
            );

            Payment payment = new Payment();
            payment.setTransactionId(intent.getId());
            payment.setOrderId(dto.getOrderId());
            payment.setUserId((long) validated.getUser().getId());
            payment.setAmount(validated.getTotalAmount().doubleValue());
            payment.setPaymentMethod(dto.getPaymentMethod() != null ? dto.getPaymentMethod() : "STRIPE");
            payment.setPaymentStatus(intent.getStatus().toUpperCase());
            payment.setPaymentDate(LocalDateTime.now());

            Payment savedPayment = paymentRepository.save(payment);
            log.info("Payment record created with id: {} and transactionId: {}", 
                     savedPayment.getId(), intent.getId());

            // Mark order payment status as PROCESSING
            if (dto.getOrderId() != null) {
                orderRepository.findById(dto.getOrderId().intValue()).ifPresent(order -> {
                    order.setPaymentStatus("PROCESSING");
                    orderRepository.save(order);
                });
            }

            return PaymentInitiationResponseDto.builder()
                    .paymentId(savedPayment.getId())
                    .transactionId(savedPayment.getTransactionId())
                    .clientSecret(intent.getClientSecret())
                    .orderId(savedPayment.getOrderId())
                    .amount(savedPayment.getAmount())
                    .paymentStatus(savedPayment.getPaymentStatus())
                    .paymentDate(savedPayment.getPaymentDate())
                    .build();

        } catch (StripeException e) {
            log.error("Stripe gateway failure for orderId {}: {}", dto.getOrderId(), e.getMessage());
            throw new PaymentException("Payment gateway error: " + e.getUserMessage(), HttpStatus.BAD_GATEWAY);
        }
    }

    @Override
    @Transactional
    public Payment createPayment(PaymentRequestDto dto) {
        log.info("Recording direct payment for orderId: {}", dto.getOrderId());

        Order validated = validatedOrder(dto);
        if (!"CASH".equalsIgnoreCase(dto.getPaymentMethod()) && !"COD".equalsIgnoreCase(dto.getPaymentMethod())) {
            throw new PaymentException("Card payments must use the gateway", HttpStatus.BAD_REQUEST);
        }

        Payment payment = new Payment();
        payment.setTransactionId(dto.getTransactionId() != null ? dto.getTransactionId() : "TXN_" + System.currentTimeMillis());
        payment.setOrderId(dto.getOrderId());
        payment.setUserId((long) validated.getUser().getId());
        payment.setAmount(validated.getTotalAmount().doubleValue());
        payment.setPaymentMethod(dto.getPaymentMethod() != null ? dto.getPaymentMethod() : "CASH");
        payment.setPaymentStatus("PENDING");
        payment.setPaymentDate(LocalDateTime.now());

        Payment saved = paymentRepository.save(payment);

        if (dto.getOrderId() != null) {
            orderRepository.findById(dto.getOrderId().intValue()).ifPresent(order -> {
                order.setPaymentStatus(saved.getPaymentStatus());
                orderRepository.save(order);
            });
        }

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPayment(Long id) {
        log.debug("Fetching payment with id: {}", id);

        Payment payment = paymentRepository.findById(id).orElse(null);

        if (payment == null) {
            log.warn("Payment not found with id: {}", id);
            throw new PaymentException("Payment not found", HttpStatus.NOT_FOUND);
        }

        log.info("Payment found with id: {}", id);
        orderRepository.findById(payment.getOrderId().intValue()).ifPresent(order -> com.ait.app.config.AccountAccess.require(order.getUser()));
        return payment;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {
        log.debug("Fetching all payments");
        List<Payment> payments = paymentRepository.findAll().stream().filter(payment ->
            payment.getOrderId() != null && orderRepository.findById(payment.getOrderId().intValue())
                .map(order -> com.ait.app.config.AccountAccess.canAccess(order.getUser())).orElse(false)).toList();

        if (payments.isEmpty()) {
            log.warn("No payments found");
        } else {
            log.info("{} payment(s) found", payments.size());
        }

        return payments;
    }

    @Override
    @Transactional
    public void deletePayment(Long id) {
        log.info("Deleting payment with id: {}", id);

        Payment payment = paymentRepository.findById(id).orElse(null);

        if (payment == null) {
            log.warn("Cannot delete. Payment not found with id: {}", id);
            throw new PaymentException("Payment not found", HttpStatus.NOT_FOUND);
        }

        paymentRepository.deleteById(id);
        log.info("Payment deleted successfully with id: {}", id);
    }

    @Override
    @Transactional
    public Payment updatePaymentStatus(Long id, String status) {
        if (!java.util.Set.of("PAID", "FAILED", "PENDING").contains(status)) {
            throw new PaymentException("Invalid payment status", HttpStatus.BAD_REQUEST);
        }
        log.info("Updating payment status for id: {} to {}", id, status);

        Payment payment = paymentRepository.findById(id).orElse(null);

        if (payment == null) {
            log.warn("Cannot update payment status. Payment not found with id: {}", id);
            throw new PaymentException("Payment not found", HttpStatus.NOT_FOUND);
        }

        String previousStatus = payment.getPaymentStatus();
        if (!"CASH".equalsIgnoreCase(payment.getPaymentMethod()) && !"COD".equalsIgnoreCase(payment.getPaymentMethod())) {
            throw new PaymentException("Gateway payments require a verified webhook", HttpStatus.BAD_REQUEST);
        }
        payment.setPaymentStatus(status);

        Payment updatedPayment = paymentRepository.save(payment);

        // Sync order payment status
        if (updatedPayment.getOrderId() != null) {
            orderRepository.findById(updatedPayment.getOrderId().intValue()).ifPresent(order -> {
                order.setPaymentStatus(status.equalsIgnoreCase("PAID") || status.equalsIgnoreCase("SUCCESS") ? "PAID" : status);
                orderRepository.save(order);
            });
        }

        log.info("Payment status updated successfully for id: {} from {} to {}",
                id, previousStatus, status);

        return updatedPayment;
    }

    @Override
    @Transactional
    public Payment updatePaymentStatusByTransactionId(String transactionId, String status) {
        log.info("Updating payment status for transactionId: {} to {}", transactionId, status);

        Payment payment = paymentRepository.findByTransactionId(transactionId).orElse(null);
        if (payment == null) {
            log.warn("Payment not found for transactionId: {}", transactionId);
            return null;
        }

        payment.setPaymentStatus(status);
        Payment updated = paymentRepository.save(payment);

        if (updated.getOrderId() != null) {
            orderRepository.findById(updated.getOrderId().intValue()).ifPresent(order -> {
                order.setPaymentStatus(status.equalsIgnoreCase("PAID") || status.equalsIgnoreCase("SUCCESS") ? "PAID" : status);
                orderRepository.save(order);
            });
        }

        return updated;
    }
}
