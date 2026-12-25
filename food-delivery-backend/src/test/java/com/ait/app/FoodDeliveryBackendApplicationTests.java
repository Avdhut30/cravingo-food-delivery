package com.ait.app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:auth-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "logging.level.root=INFO", "debug=false"
})
@ActiveProfiles("local")
@AutoConfigureMockMvc
class FoodDeliveryBackendApplicationTests {

    @Autowired
    MockMvc mvc;
    @Autowired com.fasterxml.jackson.databind.ObjectMapper json;
    @Autowired com.ait.app.repository.UserRepository users;
    @Autowired com.ait.app.repository.UserAddressRepository addresses;
    @Autowired com.ait.app.repository.RestaurantRepository restaurants;
    @Autowired com.ait.app.repository.FooditemRepo foods;
    @Autowired com.ait.app.repository.RoleRepository roles;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder encoder;

    @Test
    void publicCatalogContainsRestaurantMenusAndSeedingIsRepeatable() throws Exception {
        mvc.perform(get("/api/restaurants")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(106));
        mvc.perform(get("/food/all")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(824))
            .andExpect(jsonPath("$[0].restaurantId").isNumber());
        long restaurantCount = restaurants.count();
        long foodCount = foods.count();
        demoMenu.run();
        org.junit.jupiter.api.Assertions.assertEquals(restaurantCount, restaurants.count());
        org.junit.jupiter.api.Assertions.assertEquals(foodCount, foods.count());
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void emptyCartCanSwitchKitchensButFilledCartCannot() throws Exception {
        var admin = users.findByEmail("admin@foodapp.local");
        var menu = foods.findAll();
        var first = menu.get(0);
        var other = menu.stream().filter(f -> !f.getRestaurant().getId().equals(first.getRestaurant().getId())).findFirst().orElseThrow();
        mvc.perform(post("/api/cart").header("Authorization", adminAuth()).contentType("application/json")
            .content("{\"userId\":" + admin.getId() + ",\"restaurentId\":" + first.getRestaurant().getId() + "}"))
            .andExpect(status().isCreated());
        int cartId = json.readTree(mvc.perform(get("/api/cart/" + admin.getId()).header("Authorization", adminAuth()))
            .andReturn().getResponse().getContentAsString()).get("cartId").asInt();
        mvc.perform(post("/api/cart/items").header("Authorization", adminAuth()).contentType("application/json")
            .content("{\"cartId\":" + cartId + ",\"foodItemId\":" + other.getFoodid() + ",\"quantity\":1}"))
            .andExpect(status().isCreated());
        mvc.perform(post("/api/cart/items").header("Authorization", adminAuth()).contentType("application/json")
            .content("{\"cartId\":" + cartId + ",\"foodItemId\":" + first.getFoodid() + ",\"quantity\":1}"))
            .andExpect(status().isBadRequest());
    }

    @Autowired com.ait.app.config.LocalDemoMenu demoMenu;

    private String adminAuth() {
        return "Basic " + Base64.getEncoder().encodeToString("admin@foodapp.local:FoodApp@2026!".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void cartRejectsUnavailableAndMixedRestaurantDishes() throws Exception {
        var admin = users.findByEmail("admin@foodapp.local");
        var restaurant = restaurants.findAll().get(0);
        var food = foods.findAll().get(0);
        String auth = adminAuth();
        mvc.perform(post("/api/cart").header("Authorization", auth).contentType("application/json")
            .content("{\"userId\":" + admin.getId() + ",\"restaurentId\":" + restaurant.getId() + "}"))
            .andExpect(status().isCreated());
        int cartId = json.readTree(mvc.perform(get("/api/cart/" + admin.getId()).header("Authorization", auth))
            .andReturn().getResponse().getContentAsString()).get("cartId").asInt();
        String body = "{\"cartId\":" + cartId + ",\"foodItemId\":" + food.getFoodid() + ",\"quantity\":1}";
        food.setAvailable(false); foods.save(food);
        mvc.perform(post("/api/cart/items").header("Authorization", auth).contentType("application/json").content(body))
            .andExpect(status().isBadRequest());
        food.setAvailable(true); foods.save(food);
        mvc.perform(post("/api/cart/items").header("Authorization", auth).contentType("application/json").content(body))
            .andExpect(status().isCreated());
        var another = new com.ait.app.entity.Restaurant();
        another.setName("Other"); another.setPhone("9000000002"); another.setEmail("other@foodapp.local");
        restaurants.save(another); food.setRestaurant(another); foods.save(food);
        mvc.perform(post("/api/cart/items").header("Authorization", auth).contentType("application/json").content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void demoCheckoutUsesQuoteAndRejectsPaymentTamperingAndForeignAccess() throws Exception {
        var admin = users.findByEmail("admin@foodapp.local");
        var restaurant = restaurants.findAll().get(0);
        var food = foods.findAll().get(0);
        var address = addresses.findAll().get(0);
        String auth = adminAuth();
        mvc.perform(post("/api/cart").header("Authorization", auth).contentType("application/json")
            .content("{\"userId\":" + admin.getId() + ",\"restaurentId\":" + restaurant.getId() + "}"))
            .andExpect(status().isCreated());
        var cart = json.readTree(mvc.perform(get("/api/cart/" + admin.getId()).header("Authorization", auth))
            .andReturn().getResponse().getContentAsString());
        int cartId = cart.get("cartId").asInt();
        mvc.perform(post("/api/cart/items").header("Authorization", auth).contentType("application/json")
            .content("{\"cartId\":" + cartId + ",\"foodItemId\":" + food.getFoodid() + ",\"quantity\":1}"))
            .andExpect(status().isCreated());
        var result = mvc.perform(post("/api/orders").header("Authorization", auth).contentType("application/json")
            .content("{\"userId\":" + admin.getId() + ",\"deliveryAddressId\":" + address.getId() + ",\"paymentMethod\":\"COD\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.deliveryFee").value(30.0)).andReturn();
        var order = json.readTree(result.getResponse().getContentAsString());
        long orderId = order.get("orderId").asLong();
        mvc.perform(post("/api/payments").header("Authorization", auth).contentType("application/json")
            .content("{\"orderId\":" + orderId + ",\"amount\":1,\"userId\":999,\"paymentMethod\":\"COD\",\"paymentStatus\":\"SUCCESS\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.amount").value(food.getPrice() + 30))
            .andExpect(jsonPath("$.userId").value(admin.getId())).andExpect(jsonPath("$.paymentStatus").value("PENDING"));
        mvc.perform(put("/api/orders/" + orderId).param("status", "DELIVERED").header("Authorization", auth))
            .andExpect(status().isBadRequest());
        var other = new com.ait.app.entity.User();
        other.setName("Other Customer"); other.setEmail("other@example.com");
        other.setPassword(encoder.encode("Test@123"));
        other.setRole(roles.findAll().stream().filter(role -> "CUSTOMER".equals(role.getRoleName())).findFirst().orElseThrow());
        users.save(other);
        String otherAuth = "Basic " + Base64.getEncoder().encodeToString("other@example.com:Test@123".getBytes(StandardCharsets.UTF_8));
        mvc.perform(get("/api/orders/" + orderId).header("Authorization", otherAuth)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/orders/" + orderId).header("Authorization", otherAuth)).andExpect(status().isForbidden());
        mvc.perform(post("/api/webhooks/stripe").contentType("application/json").content("{}"))
            .andExpect(status().isServiceUnavailable());
    }

	@Test
	void contextLoads() {
	}

    @Test
    void publicStatusAndHealthWorkWithoutLogin() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void localAccountAuthenticatesAndInvalidPasswordFails() throws Exception {
        String valid = Base64.getEncoder().encodeToString("admin@foodapp.local:FoodApp@2026!".getBytes(StandardCharsets.UTF_8));
        String invalid = Base64.getEncoder().encodeToString("admin@foodapp.local:wrong".getBytes(StandardCharsets.UTF_8));
        mvc.perform(get("/api/users/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/1").header("Authorization", "Basic " + valid)).andExpect(status().isOk());
        mvc.perform(get("/api/auth/me").header("Authorization", "Basic " + valid))
            .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("admin@foodapp.local"));
        mvc.perform(get("/api/roles")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").isNumber());
        mvc.perform(get("/api/users/1").header("Authorization", "Basic " + invalid)).andExpect(status().isUnauthorized());
    }

    @Test
    void browserPreflightDoesNotRequireAuthentication() throws Exception {
        mvc.perform(options("/api/restaurants").header("Origin", "http://localhost:4002")
            .header("Access-Control-Request-Method", "GET")
            .header("Access-Control-Request-Headers", "authorization"))
            .andExpect(status().isOk()).andExpect(header().exists("Access-Control-Allow-Origin"));
        mvc.perform(get("/actuator/health").header("Origin", "http://localhost:4002"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4002"));
        mvc.perform(options("/actuator/health").header("Origin", "http://localhost:4002")
            .header("Access-Control-Request-Method", "GET")
            .header("Access-Control-Request-Headers", "authorization,content-type"))
            .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4002"));
    }

    @Test
    void anonymousUsersCannotChangeRolesOrRegisterAdministrators() throws Exception {
        mvc.perform(post("/api/roles").contentType("application/json").content("{\"roleName\":\"ADMIN\"}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/users").contentType("application/json")
            .content("{\"name\":\"Test\",\"email\":\"test@example.com\",\"mobile\":\"9876543210\",\"password\":\"Test@123\",\"roleId\":2}"))
            .andExpect(status().isForbidden());
    }

}
