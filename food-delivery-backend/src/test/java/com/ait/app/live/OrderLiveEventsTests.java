package com.ait.app.live;
import com.ait.app.entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.transaction.event.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderLiveEventsTests {
 ApplicationEventPublisher publisher;
 OrderLiveEvents broker;
 @BeforeEach void setup(){publisher=mock(ApplicationEventPublisher.class);broker=spy(new OrderLiveEvents(publisher));}
 @AfterEach void cleanup(){broker.close();}
 SseEmitter connect(String email,String role) {
  var emitter=mock(SseEmitter.class);doReturn(emitter).when(broker).createEmitter();
  broker.subscribe(new UsernamePasswordAuthenticationToken(email,"",List.of(new SimpleGrantedAuthority("ROLE_"+role))));
  clearInvocations(emitter);return emitter;
 }
 @Test void eventsReachOnlyTheirAudienceAndAdministrators() throws Exception {
  var customer=connect("customer@test.local","CUSTOMER");var owner=connect("owner@test.local","OWNER");var driver=connect("driver@test.local","DELIVERY_BOY");var other=connect("other@test.local","CUSTOMER");var admin=connect("admin@test.local","ADMIN");
  broker.changed(new OrderLiveEvents.Changed(Set.of("customer@test.local","owner@test.local","driver@test.local")));
  for(var emitter:List.of(customer,owner,driver,admin))verify(emitter).send(any(SseEmitter.SseEventBuilder.class));
  verify(other,never()).send(any(SseEmitter.SseEventBuilder.class));
 }
 @Test void publisherCapturesImmutableAudienceIncludingPreviousAssignment() {
  var order=new Order();var customer=new User();customer.setEmail("Customer@test.local");order.setUser(customer);
  var restaurant=new Restaurant();restaurant.setEmail("Owner@test.local");order.setRestaurant(restaurant);
  var driver=new DeliveryPartner();driver.setEmail("Driver@test.local");order.setDeliveryPartner(driver);
  broker.publish(order,"previous@test.local");
  var captured=ArgumentCaptor.forClass(OrderLiveEvents.Changed.class);verify(publisher).publishEvent(captured.capture());
  assertEquals(Set.of("customer@test.local","owner@test.local","driver@test.local","previous@test.local"),captured.getValue().recipients());
 }
 @Test void disconnectRemovesClientAndCommitPhaseIsExplicit() throws Exception {
  var emitter=mock(SseEmitter.class);doReturn(emitter).when(broker).createEmitter();
  broker.subscribe(new UsernamePasswordAuthenticationToken("user@test.local","",List.of()));
  var callback=ArgumentCaptor.forClass(Runnable.class);verify(emitter).onCompletion(callback.capture());
  callback.getValue().run();clearInvocations(emitter);broker.heartbeat();verifyNoInteractions(emitter);
  var listener=OrderLiveEvents.class.getMethod("changed",OrderLiveEvents.Changed.class).getAnnotation(TransactionalEventListener.class);
  assertEquals(TransactionPhase.AFTER_COMMIT,listener.phase());
 }
}
