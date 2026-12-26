package com.ait.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SequrityConfig {
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())
		.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ASYNC).permitAll()
				.requestMatchers("/").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/onboarding/applications").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/onboarding/applications/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/food/all", "/food/{id}", "/api/restaurants", "/api/restaurants/**", "/api/restaurant-addresses", "/api/restaurant-addresses/**").permitAll()
				.requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/actuator/info", "/actuator/prometheus").hasRole("ADMIN")
				.requestMatchers(HttpMethod.POST, "/api/webhooks/stripe").permitAll()
				.requestMatchers(HttpMethod.PUT, "/api/payments/*/status", "/api/orders/*").hasRole("ADMIN")
				.requestMatchers(HttpMethod.DELETE, "/api/payments/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.DELETE, "/api/cart/items").hasRole("ADMIN")
				.requestMatchers(HttpMethod.POST, "/food/**", "/api/restaurants/**", "/api/restaurant-addresses/**", "/delieverypricing/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.PUT, "/food/**", "/api/restaurants/**", "/api/restaurant-addresses/**", "/delieverypricing/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.DELETE, "/food/**", "/api/restaurants/**", "/api/restaurant-addresses/**", "/delieverypricing/**", "/api/users").hasRole("ADMIN")
				.requestMatchers(HttpMethod.POST, "/api/users").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/roles", "/api/roles/**").permitAll()
				.requestMatchers("/api/roles", "/api/roles/**").hasRole("ADMIN")
			    .requestMatchers("/api/admin/**").hasRole("ADMIN")
			    .requestMatchers("/api/owner/**").hasRole("OWNER")
			    .requestMatchers("/api/user/**").hasRole("CUSTOMER")
			    .requestMatchers("/api/delivery/**").hasRole("DELIVERY_BOY")
			    .anyRequest().authenticated()
			)
		.httpBasic(Customizer.withDefaults());
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
