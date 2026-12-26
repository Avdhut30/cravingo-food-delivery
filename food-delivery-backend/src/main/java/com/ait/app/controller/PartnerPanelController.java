package com.ait.app.controller;

import com.ait.app.entity.Order;
import com.ait.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import java.security.Principal;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class PartnerPanelController {
    private final com.ait.app.live.OrderLiveEvents liveEvents;
    private final RestaurantRepository restaurants;
    private final OrderRepository orders;
    private final DeliveryPartnerRepository partners;

    // Partner records are linked to their authenticated account through a matching email.
    private boolean owns(Order order, Principal principal, boolean delivery) {
        return delivery ? order.getDeliveryPartner() != null && principal.getName().equalsIgnoreCase(order.getDeliveryPartner().getEmail())
            : order.getRestaurant() != null && principal.getName().equalsIgnoreCase(order.getRestaurant().getEmail());
    }
    private Map<String,Object> row(Order order) {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id", order.getId()); result.put("status", order.getOrderStatus());
        result.put("restaurant", order.getRestaurant().getName()); result.put("total", order.getTotalAmount());
        result.put("address", order.getDeliveryAddress()); result.put("createdAt", order.getCreatedAt());
        return result;
    }
    @GetMapping({"/api/owner/panel", "/api/delivery/panel"})
    @Transactional(readOnly = true)
    public Map<String,Object> panel(Principal principal, jakarta.servlet.http.HttpServletRequest request) {
        boolean delivery = request.getRequestURI().contains("/delivery/");
        boolean linked = delivery ? partners.findAll().stream().anyMatch(p -> principal.getName().equalsIgnoreCase(p.getEmail()))
            : restaurants.findAll().stream().anyMatch(r -> principal.getName().equalsIgnoreCase(r.getEmail()));
        return Map.of("linked", linked, "orders", orders.findAll().stream().filter(o -> owns(o, principal, delivery)).map(this::row).toList());
    }
    @PutMapping({"/api/owner/panel/orders/{id}", "/api/delivery/panel/orders/{id}"})
    @Transactional
    public Map<String,Object> advance(@PathVariable int id, @RequestParam String status, Principal principal, jakarta.servlet.http.HttpServletRequest request) {
        boolean delivery = request.getRequestURI().contains("/delivery/");
        Order order = orders.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!owns(order, principal, delivery)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        String next = delivery ? Map.of("PREPARING", "OUT_FOR_DELIVERY", "OUT_FOR_DELIVERY", "DELIVERED").get(order.getOrderStatus())
            : Map.of("PLACED", "CONFIRMED", "CONFIRMED", "PREPARING").get(order.getOrderStatus());
        if (!status.equals(next) && !( !delivery && "PLACED".equals(order.getOrderStatus()) && "CANCELLED".equals(status))) throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid order transition");
        order.setOrderStatus(status); orders.save(order); liveEvents.publish(order); return row(order);
    }
}
