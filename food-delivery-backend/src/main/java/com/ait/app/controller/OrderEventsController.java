package com.ait.app.controller;
import com.ait.app.live.OrderLiveEvents;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import jakarta.servlet.http.HttpServletResponse;

@RestController @RequiredArgsConstructor
public class OrderEventsController {
 private final OrderLiveEvents events;
 @GetMapping(value="/api/orders/events",produces=MediaType.TEXT_EVENT_STREAM_VALUE)
 public SseEmitter stream(Authentication authentication,HttpServletResponse response) {
  response.setHeader("Cache-Control","no-cache, no-transform");response.setHeader("X-Accel-Buffering","no");
  return events.subscribe(authentication);
 }
}
