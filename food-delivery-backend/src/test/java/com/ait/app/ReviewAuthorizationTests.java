package com.ait.app;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import com.ait.app.entity.*;
import com.ait.app.repository.FeedbackRepository;
import com.ait.app.serviceImplExtra.FeedbackServiceImpl;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class ReviewAuthorizationTests {
 @AfterEach void clear() { SecurityContextHolder.clearContext(); }
 @Test void anotherCustomerCannotDeleteReview() {
  var repository = mock(FeedbackRepository.class);
  var service = new FeedbackServiceImpl();
  ReflectionTestUtils.setField(service,"feedbackRepository",repository);
  User author = new User(); author.setEmail("author@example.com");
  Feedback review = new Feedback(); review.setUser(author);
  when(repository.existsById(1)).thenReturn(true);
  when(repository.findById(1)).thenReturn(Optional.of(review));
  SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("other@example.com","",List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))));
  assertThrows(org.springframework.security.access.AccessDeniedException.class,()->service.deleteFeedback(1));
  verify(repository,never()).deleteById(anyInt());
 }
}
