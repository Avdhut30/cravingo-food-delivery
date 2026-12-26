package com.ait.app.live;

import com.ait.app.entity.Order;
import jakarta.annotation.PreDestroy;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@EnableScheduling
public class OrderLiveEvents {
 public record Changed(Set<String> recipients) {
  public Changed {recipients=Set.copyOf(recipients);}
 }
 private record Client(String email,boolean admin,SseEmitter emitter) {}
 private final Map<UUID,Client> clients=new ConcurrentHashMap<>();
 private final ApplicationEventPublisher publisher;
 public OrderLiveEvents(ApplicationEventPublisher publisher) {this.publisher=publisher;}
 SseEmitter createEmitter() {return new SseEmitter(300_000L);}
 public SseEmitter subscribe(Authentication auth) {
  if(auth==null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  if(clients.size()>=512) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Live updates are busy; automatic refresh remains available");
  UUID id=UUID.randomUUID();SseEmitter emitter=createEmitter();
  clients.put(id,new Client(auth.getName().toLowerCase(Locale.ROOT),auth.getAuthorities().stream().anyMatch(a->"ROLE_ADMIN".equals(a.getAuthority())),emitter));
  emitter.onCompletion(()->clients.remove(id));emitter.onTimeout(()->drop(id));emitter.onError(error->clients.remove(id));
  send(id,"ready");return emitter;
 }
 public void publish(Order order,String... previousRecipients) {
  Set<String> recipients=new HashSet<>();
  if(order.getUser()!=null) add(recipients,order.getUser().getEmail());
  if(order.getRestaurant()!=null) add(recipients,order.getRestaurant().getEmail());
  if(order.getDeliveryPartner()!=null) add(recipients,order.getDeliveryPartner().getEmail());
  for(String email:previousRecipients) add(recipients,email);
  publisher.publishEvent(new Changed(recipients));
 }
 private void add(Set<String> recipients,String email) {if(email!=null && !email.isBlank()) recipients.add(email.toLowerCase(Locale.ROOT));}
 // Capture recipients before commit, then notify only after the write succeeds.
 // Messages contain no order IDs, customer data, or delivery addresses.
 @TransactionalEventListener(fallbackExecution=true)
 public void changed(Changed event) {
  clients.forEach((id,client)->{if(client.admin || event.recipients.contains(client.email))send(id,"orders-changed");});
 }
 @Scheduled(fixedDelay=15000)
 public void heartbeat() {clients.keySet().forEach(id->send(id,"heartbeat"));}
 private void send(UUID id,String event) {
  Client client=clients.get(id);if(client==null)return;
  try {client.emitter.send(SseEmitter.event().name(event).data("{}"));}
  catch(Exception error) {drop(id);}
 }
 private void drop(UUID id) {Client client=clients.remove(id);if(client!=null)try{client.emitter.complete();}catch(Exception ignored){}}
 @PreDestroy public void close() {clients.keySet().forEach(this::drop);}
}
