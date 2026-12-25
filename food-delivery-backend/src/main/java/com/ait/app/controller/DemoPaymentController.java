package com.ait.app.controller;
import com.ait.app.entity.Payment;
import com.ait.app.repository.*;
import com.ait.app.config.AccountAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.*;
@RestController
@ConditionalOnProperty(name = "app.payments.demo-enabled", havingValue = "true")
@RequiredArgsConstructor
public class DemoPaymentController {
 private final OrderRepository orders;
 private final PaymentRepository payments;
 public record DemoRequest(int orderId, String method) {}
 @PostMapping("/api/payments/demo")
 @Transactional
 public Payment pay(@RequestBody DemoRequest request) {
  if (request.method() == null || !Set.of("UPI","DEBIT_CARD","CREDIT_CARD","NETBANKING").contains(request.method())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid demo method");
  var order = orders.findForPayment(request.orderId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  AccountAccess.require(order.getUser());
  if ("COD".equals(order.getPaymentMethod()) || "CASH".equals(order.getPaymentMethod())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Cash-on-delivery orders cannot be paid through this demo route");

  if ("CANCELLED".equals(order.getOrderStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Order cannot accept payment");
  if ("PAID".equals(order.getPaymentStatus())) {
   return payments.findAll().stream().filter(p -> p.getOrderId().equals((long)order.getId()) && "PAID".equals(p.getPaymentStatus())).findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,"Order is already paid"));
  }
  Payment payment = new Payment();
  payment.setOrderId((long)order.getId()); payment.setUserId((long)order.getUser().getId());
  payment.setAmount(order.getTotalAmount().doubleValue()); payment.setPaymentMethod("DEMO_"+request.method());
  payment.setTransactionId("DEMO_"+UUID.randomUUID()); payment.setPaymentStatus("PAID"); payment.setPaymentDate(LocalDateTime.now());
  order.setPaymentStatus("PAID"); orders.save(order); return payments.save(payment);
 }
}
