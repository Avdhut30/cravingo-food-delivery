package com.ait.app.controller;
import com.ait.app.repository.*;
import com.ait.app.config.AccountAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.time.Instant;
import java.util.*;
@RestController
@RequiredArgsConstructor
public class LocationController {
 private final OrderRepository orders;
 private final DeliveryPartnerRepository partners;
 private final RestaurantAddressRepository addresses;
 public record Position(double latitude,double longitude,double accuracy) {}
 @PutMapping("/api/delivery/location")
 @Transactional
 public void update(@RequestBody Position position, Principal principal) {
  if (!Double.isFinite(position.latitude()) || !Double.isFinite(position.longitude()) || !Double.isFinite(position.accuracy()) || Math.abs(position.latitude())>90 || Math.abs(position.longitude())>180 || position.accuracy()<0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid coordinates");
  var partner = partners.findAll().stream().filter(p -> principal.getName().equalsIgnoreCase(p.getEmail())).findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Delivery profile not linked"));
  partner.setLatitude(position.latitude()); partner.setLongitude(position.longitude()); partner.setLocationAccuracy(position.accuracy()); partner.setLocationUpdatedAt(Instant.now()); partners.save(partner);
 }
 @DeleteMapping("/api/delivery/location")
 @Transactional
 public void stop(Principal principal) {
  var partner = partners.findAll().stream().filter(p -> principal.getName().equalsIgnoreCase(p.getEmail())).findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  partner.setLatitude(null); partner.setLongitude(null); partner.setLocationUpdatedAt(null); partners.save(partner);
 }
 @GetMapping("/api/orders/{id}/tracking")
 @Transactional(readOnly=true)
 public Map<String,Object> tracking(@PathVariable int id) {
  var order = orders.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  AccountAccess.require(order.getUser());
  Map<String,Object> result = new LinkedHashMap<>();
  addresses.findAll().stream().filter(a -> a.getRestaurant().getId().equals(order.getRestaurant().getId())).findFirst().ifPresent(a -> { if(a.getLatitude()!=null && a.getLongitude()!=null) result.put("restaurant",Map.of("latitude",a.getLatitude(),"longitude",a.getLongitude(),"name",order.getRestaurant().getName())); });
  var partner = order.getDeliveryPartner();
  if ("OUT_FOR_DELIVERY".equals(order.getOrderStatus()) && partner!=null && partner.getLatitude()!=null && partner.getLongitude()!=null && partner.getLocationUpdatedAt()!=null && partner.getLocationUpdatedAt().isAfter(Instant.now().minusSeconds(120))) result.put("driver",Map.of("latitude",partner.getLatitude(),"longitude",partner.getLongitude(),"accuracy",partner.getLocationAccuracy(),"updatedAt",partner.getLocationUpdatedAt()));
  return result;
 }
}
