package com.ait.app.controller;
import com.ait.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.util.*;

@RestController @RequiredArgsConstructor
public class DeliveryAssignmentController {
 private final com.ait.app.live.OrderLiveEvents liveEvents;
 private final OrderRepository orders;
 private final DeliveryPartnerRepository partners;
 public record Assignment(Long partnerId) {}
 public record Partner(Long id,String name,String vehicleType) {}
 @GetMapping({"/api/owner/panel/delivery-partners","/api/admin/delivery-partners"})
 public List<Partner> list() { return partners.findAll().stream().filter(p -> p.isActive() && p.isAvailable()).map(p -> new Partner(p.getId(),p.getName(),p.getVehicleType())).toList(); }
 @PostMapping({"/api/owner/panel/orders/{id}/assignment","/api/admin/orders/{id}/assignment"})
 @Transactional
 public Map<String,Object> assign(@PathVariable int id,@RequestBody Assignment request,Principal principal,jakarta.servlet.http.HttpServletRequest servlet) {
  var order = orders.findForAssignment(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  if (servlet.getRequestURI().startsWith("/api/owner/") && !principal.getName().equalsIgnoreCase(order.getRestaurant().getEmail())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"This order belongs to another restaurant");
  if (!Set.of("CONFIRMED","PREPARING").contains(order.getOrderStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Assign delivery after confirming the order and before pickup");
  if (request == null || request.partnerId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose a delivery partner");
  var partner = partners.findForAssignment(request.partnerId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Delivery partner not found"));
  if (!partner.isActive() || !partner.isAvailable()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Delivery partner is unavailable");
  if (orders.findAll().stream().anyMatch(other -> other.getId()!=order.getId() && other.getDeliveryPartner()!=null && other.getDeliveryPartner().getId().equals(partner.getId()) && !Set.of("DELIVERED","CANCELLED").contains(other.getOrderStatus()))) throw new ResponseStatusException(HttpStatus.CONFLICT,"Delivery partner already has an active assignment");
  String previousEmail=order.getDeliveryPartner()==null?null:order.getDeliveryPartner().getEmail();
  order.setDeliveryPartner(partner);orders.save(order);liveEvents.publish(order,previousEmail);
  return Map.of("partnerId",partner.getId(),"partnerName",partner.getName());
 }
}
