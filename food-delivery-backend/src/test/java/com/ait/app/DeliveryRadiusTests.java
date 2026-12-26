package com.ait.app;

import com.ait.app.config.GlobalExceptionHandling;
import com.ait.app.entity.*;
import com.ait.app.exception.DeliveryFeeException;
import com.ait.app.repository.*;
import com.ait.app.service.DistanceService;
import com.ait.app.serviceImplExtra.DeliveryFeeServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryRadiusTests {
 @Mock CartRepository carts;
 @Mock UserAddressRepository users;
 @Mock RestaurantAddressRepository restaurants;
 @Mock DistanceService distance;
 @Mock DelieveryPricingRuleRepository rules;
 @InjectMocks DeliveryFeeServiceImpl service;
 @BeforeEach void setup() {
  SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("admin", "", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
  var customer=new User();customer.setId(1);customer.setEmail("customer@example.test");
  var restaurant=new Restaurant();restaurant.setId(2L);
  var dispatch=new RestaurantAddress();dispatch.setRestaurant(restaurant);dispatch.setLatitude(18.52);dispatch.setLongitude(73.85);
  var address=new UserAddress();address.setUser(customer);address.setLatitude(18.49);address.setLongitude(73.80);
  var cart=new Cart();cart.setUser(customer);cart.setRestaurant(restaurant);cart.setTotalAmount(200);
  when(carts.findById(3)).thenReturn(Optional.of(cart));
  when(users.findById(4)).thenReturn(Optional.of(address));
  when(restaurants.findById(5L)).thenReturn(Optional.of(dispatch));
  when(rules.findByActiveTrue()).thenReturn(Optional.empty());
 }
 @AfterEach void cleanup() {SecurityContextHolder.clearContext();}
 @Test void nearbyCustomerReceivesAQuoteWithinTheDefaultRadius() {
  when(distance.getDistance(anyDouble(),anyDouble(),anyDouble(),anyDouble())).thenReturn(5.0);
  var quote=service.calculateDeliveryFee(5L,4,3);
  assertEquals(5.0,quote.get("distance"));assertEquals(15.0,quote.get("maxRadius"));assertEquals(60.0,quote.get("deliveryFee"));
  verify(distance).getDistance(73.85,18.52,73.80,18.49);
 }
 @Test void outOfRangeCannotCheckoutAndTheErrorIncludesDistanceAndDeliveryLimit() {
  when(distance.getDistance(anyDouble(),anyDouble(),anyDouble(),anyDouble())).thenReturn(4552.3);
  var error=assertThrows(DeliveryFeeException.class,()->service.calculateDeliveryFee(5L,4,3));
  var response=new GlobalExceptionHandling().handleDeliveryFeeException(error);
  assertEquals(400,response.getStatusCode().value());
  var body=(Map<?,?>)response.getBody();
  assertEquals("OUTSIDE_DELIVERY_RADIUS",body.get("code"));assertEquals(4552.3,body.get("distance"));assertEquals(15.0,body.get("maxRadius"));
 }

 @Test void fictionalRestaurantsDoNotUseRealGpsDistancesOrRadiusLimits() {
  org.springframework.test.util.ReflectionTestUtils.setField(service,"demoEnabled",true);
  var quote=service.calculateDeliveryFee(5L,4,3);
  assertEquals(true,quote.get("demo"));assertNull(quote.get("distance"));assertEquals(30.0,quote.get("deliveryFee"));
  verifyNoInteractions(distance);
 }
 @Test void demoDeliveryHonoursTheFreeDeliveryThreshold() {
  org.springframework.test.util.ReflectionTestUtils.setField(service,"demoEnabled",true);
  carts.findById(3).orElseThrow().setTotalAmount(500);
  var quote=service.calculateDeliveryFee(5L,4,3);
  assertEquals(0.0,quote.get("deliveryFee"));verifyNoInteractions(distance);
 }
 @Test void demoModeStillRequiresOwnershipOfTheCustomerCart() {
  org.springframework.test.util.ReflectionTestUtils.setField(service,"demoEnabled",true);
  SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("another-user","",List.of()));
  assertThrows(org.springframework.security.access.AccessDeniedException.class,()->service.calculateDeliveryFee(5L,4,3));
  verifyNoInteractions(distance);
 }
}
