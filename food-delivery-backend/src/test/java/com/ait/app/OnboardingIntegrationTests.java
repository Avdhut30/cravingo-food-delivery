package com.ait.app;

import com.ait.app.entity.User;
import com.ait.app.repository.*;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:onboarding-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop", "logging.level.root=WARN", "debug=false"
})
@ActiveProfiles("local")
@AutoConfigureMockMvc
@Transactional
class OnboardingIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired RestaurantRepository restaurants;
    @Autowired RestaurantAddressRepository addresses;
    @Autowired DeliveryPartnerRepository partners;
    @Autowired OnboardingApplicationRepository applications;
    @Autowired PasswordEncoder encoder;
    @Autowired FooditemRepo foods;
    @Autowired UserAddressRepository userAddresses;
    @jakarta.persistence.PersistenceContext jakarta.persistence.EntityManager entityManager;
    private static final String PASSWORD = "PartnerTest123!";
    private String auth(String email, String password) { return "Basic " + Base64.getEncoder().encodeToString((email+":"+password).getBytes(StandardCharsets.UTF_8)); }
    private String admin() { return auth("admin@foodapp.local", "FoodApp@2026!"); }
    private Map<String,Object> request(String role) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("role",role); body.put("name","Applicant"); body.put("email","applicant@example.test"); body.put("mobile","9123456789"); body.put("password",PASSWORD);
        body.put("restaurantName","New Test Kitchen"); body.put("description","Fresh local meals"); body.put("shopNo",7);
        body.put("street","Main Street"); body.put("area","Central"); body.put("city","Pune"); body.put("state","Maharashtra");
        body.put("pincode","411001"); body.put("latitude",18.52); body.put("longitude",73.85);
        body.put("vehicleType","SCOOTER"); body.put("vehicleNumber","MH12AB1234");
        return body;
    }
    private JsonNode apply(String role) throws Exception {
        return json.readTree(mvc.perform(post("/api/onboarding/applications").contentType("application/json").content(json.writeValueAsString(request(role))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.password").doesNotExist()).andExpect(jsonPath("$.passwordHash").doesNotExist())
            .andReturn().getResponse().getContentAsString());
    }
    private String decision(String id) { return "/api/admin/onboarding/applications/"+id+"/decision"; }
    private String approvedOwner() throws Exception {
        String id = apply("OWNER").get("reference").asText();
        mvc.perform(post(decision(id)).header("Authorization",admin()).contentType("application/json").content("{\"status\":\"APPROVED\"}")).andExpect(status().isOk());
        return auth("applicant@example.test",PASSWORD);
    }
    private Map<String,Object> dish() {
        return new LinkedHashMap<>(Map.of("foodname","Owner Special Curry", "description","Creamy tomato curry with paneer, serves one", "price",199.50,"foodtype","VEG","cuisine","North Indian","available",true));
    }
    @Test void customerAddressQuantityCheckoutAndAssignedDeliveryWorkEndToEnd() throws Exception {
        String ownerAuth=approvedOwner();
        var customer=new User();customer.setName("Flow Customer");customer.setEmail("flow-customer@example.test");customer.setPassword(encoder.encode(PASSWORD));
        customer.setRole(roles.findAll().stream().filter(r -> "CUSTOMER".equals(r.getRoleName())).findFirst().orElseThrow());users.saveAndFlush(customer);
        String customerAuth=auth(customer.getEmail(),PASSWORD);
        var addressBody=new LinkedHashMap<String,Object>();
        addressBody.put("userId",customer.getId());addressBody.put("houseNo","402");addressBody.put("buildingName","Heights");addressBody.put("street","Main Road");addressBody.put("area","Central");addressBody.put("city","Pune");addressBody.put("state","Maharashtra");addressBody.put("pincode",411001);addressBody.put("addressType","HOME");addressBody.put("latitude",18.52);addressBody.put("longitude",73.85);
        var invalid=new LinkedHashMap<>(addressBody);invalid.remove("latitude");
        mvc.perform(post("/api/user-address").header("Authorization",customerAuth).contentType("application/json").content(json.writeValueAsString(invalid))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/user-address").header("Authorization",customerAuth).contentType("application/json").content(json.writeValueAsString(addressBody))).andExpect(status().isCreated());
        var address=userAddresses.findAll().stream().filter(a -> a.getUser().getId()==customer.getId()).findFirst().orElseThrow();
        var food=json.readTree(mvc.perform(post("/api/owner/menu").header("Authorization",ownerAuth).contentType("application/json").content(json.writeValueAsString(dish()))).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        int foodId=food.get("foodid").asInt();long restaurantId=foods.findById(foodId).orElseThrow().getRestaurant().getId();
        mvc.perform(put("/api/owner/menu/status").header("Authorization",ownerAuth).contentType("application/json").content("{\"open\":true}")).andExpect(status().isOk());
        mvc.perform(post("/api/cart").header("Authorization",customerAuth).contentType("application/json").content("{\"userId\":"+customer.getId()+",\"restaurentId\":"+restaurantId+"}")).andExpect(status().isCreated());
        var cart=json.readTree(mvc.perform(get("/api/cart/"+customer.getId()).header("Authorization",customerAuth)).andReturn().getResponse().getContentAsString());int cartId=cart.get("cartId").asInt();
        mvc.perform(post("/api/cart/items").header("Authorization",customerAuth).contentType("application/json").content("{\"cartId\":"+cartId+",\"foodItemId\":"+foodId+",\"quantity\":2}")).andExpect(status().isCreated());
        entityManager.flush(); entityManager.clear(); // Match separate HTTP requests rather than a cached test collection.
        cart=json.readTree(mvc.perform(get("/api/cart/"+customer.getId()).header("Authorization",customerAuth)).andReturn().getResponse().getContentAsString());int itemId=cart.get("items").get(0).get("cartItemId").asInt();
        mvc.perform(put("/api/cart/items/"+itemId+"/quantity").param("quantity","1").header("Authorization",customerAuth)).andExpect(status().isOk());
        mvc.perform(get("/api/cart/"+customer.getId()).header("Authorization",customerAuth)).andExpect(jsonPath("$.items[0].quantity").value(1)).andExpect(jsonPath("$.totalAmount").value(199.5));
        mvc.perform(put("/api/cart/items/"+itemId+"/quantity").param("quantity","-1").header("Authorization",customerAuth)).andExpect(status().isBadRequest());
        var order=json.readTree(mvc.perform(post("/api/orders").header("Authorization",customerAuth).contentType("application/json").content("{\"userId\":"+customer.getId()+",\"deliveryAddressId\":"+address.getId()+",\"paymentMethod\":\"COD\"}"))
            .andDo(result -> {if(result.getResolvedException()!=null)throw new RuntimeException(result.getResolvedException());})
            .andExpect(status().isCreated()).andExpect(jsonPath("$.paymentMethod").value("COD")).andReturn().getResponse().getContentAsString());int orderId=order.get("orderId").asInt();
        mvc.perform(put("/api/owner/panel/orders/"+orderId).param("status","CONFIRMED").header("Authorization",ownerAuth)).andExpect(status().isOk());
        mvc.perform(put("/api/owner/panel/orders/"+orderId).param("status","PREPARING").header("Authorization",ownerAuth)).andExpect(status().isOk());
        var driver=new com.ait.app.entity.DeliveryPartner();driver.setName("Flow Driver");driver.setEmail("flow-driver@example.test");driver.setActive(true);driver.setAvailable(true);driver.setVehicleType("SCOOTER");partners.saveAndFlush(driver);
        var driverUser=new User();driverUser.setName("Flow Driver");driverUser.setEmail(driver.getEmail());driverUser.setPassword(encoder.encode(PASSWORD));driverUser.setRole(roles.findAll().stream().filter(r -> "DELIVERY_BOY".equals(r.getRoleName())).findFirst().orElseThrow());users.saveAndFlush(driverUser);
        mvc.perform(post("/api/owner/panel/orders/"+orderId+"/assignment").header("Authorization",customerAuth).contentType("application/json").content("{\"partnerId\":"+driver.getId()+"}")).andExpect(status().isForbidden());
        mvc.perform(post("/api/owner/panel/orders/"+orderId+"/assignment").header("Authorization",ownerAuth).contentType("application/json").content("{\"partnerId\":"+driver.getId()+"}")).andExpect(status().isOk());
        String driverAuth=auth(driver.getEmail(),PASSWORD);
        mvc.perform(get("/api/delivery/panel").header("Authorization",driverAuth)).andExpect(status().isOk()).andExpect(jsonPath("$.orders.length()").value(1));
        mvc.perform(put("/api/delivery/panel/orders/"+orderId).param("status","OUT_FOR_DELIVERY").header("Authorization",driverAuth)).andExpect(status().isOk());
        mvc.perform(put("/api/delivery/panel/orders/"+orderId).param("status","DELIVERED").header("Authorization",driverAuth)).andExpect(status().isOk());
        mvc.perform(get("/api/orders/"+orderId).header("Authorization",customerAuth)).andExpect(status().isOk()).andExpect(jsonPath("$.orderStatus").value("DELIVERED"));
    }
    @Test void openingRestaurantEnablesCustomerAddToCartAndClosingBlocksIt() throws Exception {
        String ownerAuth = approvedOwner();
        mvc.perform(put("/api/owner/menu/status").header("Authorization",ownerAuth).contentType("application/json").content("{\"open\":true}"))
            .andExpect(status().isConflict());
        var created = json.readTree(mvc.perform(post("/api/owner/menu").header("Authorization",ownerAuth).contentType("application/json").content(json.writeValueAsString(dish())))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        int foodId = created.get("foodid").asInt();
        long restaurantId = foods.findById(foodId).orElseThrow().getRestaurant().getId();
        var customer = new User(); customer.setName("Cart customer"); customer.setEmail("cart-customer@example.test"); customer.setPassword(encoder.encode(PASSWORD));
        customer.setRole(roles.findAll().stream().filter(role -> "CUSTOMER".equals(role.getRoleName())).findFirst().orElseThrow()); users.saveAndFlush(customer);
        String customerAuth = auth(customer.getEmail(),PASSWORD);
        mvc.perform(post("/api/cart").header("Authorization",customerAuth).contentType("application/json").content("{\"userId\":"+customer.getId()+",\"restaurentId\":"+restaurantId+"}"))
            .andExpect(status().isCreated());
        int cartId = json.readTree(mvc.perform(get("/api/cart/"+customer.getId()).header("Authorization",customerAuth)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("cartId").asInt();
        String cartBody = "{\"cartId\":"+cartId+",\"foodItemId\":"+foodId+",\"quantity\":1}";
        mvc.perform(post("/api/cart/items").header("Authorization",customerAuth).contentType("application/json").content(cartBody)).andExpect(status().isBadRequest());
        mvc.perform(put("/api/owner/menu/status").header("Authorization",customerAuth).contentType("application/json").content("{\"open\":true}")).andExpect(status().isForbidden());
        mvc.perform(put("/api/owner/menu/status").header("Authorization",ownerAuth).contentType("application/json").content("{\"open\":true}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.open").value(true));
        mvc.perform(post("/api/cart/items").header("Authorization",customerAuth).contentType("application/json").content(cartBody)).andExpect(status().isCreated());
        mvc.perform(put("/api/owner/menu/status").header("Authorization",ownerAuth).contentType("application/json").content("{\"open\":false}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.open").value(false));
        mvc.perform(post("/api/cart/items").header("Authorization",customerAuth).contentType("application/json").content(cartBody)).andExpect(status().isBadRequest());
    }

    @Test void ownerCanCreateAndEditMenuWithPriceDescriptionAndAvailability() throws Exception {
        String authorization = approvedOwner();
        long before = foods.count();
        var menu = json.readTree(mvc.perform(get("/api/owner/menu").header("Authorization",authorization)).andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0)).andReturn().getResponse().getContentAsString());
        var body = dish(); body.put("restaurantId",restaurants.findAll().get(0).getId()); // Untrusted restaurant IDs cannot change ownership.
        var created = json.readTree(mvc.perform(post("/api/owner/menu").header("Authorization",authorization).contentType("application/json").content(json.writeValueAsString(body)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.price").value(199.5)).andReturn().getResponse().getContentAsString());
        int foodId = created.get("foodid").asInt();
        assertEquals(menu.get("restaurantId").asLong(),foods.findById(foodId).orElseThrow().getRestaurant().getId());
        body.put("price",249.25); body.put("description","Updated recipe with extra paneer"); body.put("available",false);
        mvc.perform(put("/api/owner/menu/"+foodId).header("Authorization",authorization).contentType("application/json").content(json.writeValueAsString(body)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(249.25)).andExpect(jsonPath("$.available").value(false));
        mvc.perform(get("/food/"+foodId)).andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Updated recipe with extra paneer")).andExpect(jsonPath("$.price").value(249.25));
        assertEquals(before+1,foods.count());
    }

    @Test void ownerCannotEditForeignMenuAndOtherRolesCannotUseOwnerMenu() throws Exception {
        String authorization = approvedOwner();
        var foreign = foods.findAll().get(0); double originalPrice = foreign.getPrice();
        mvc.perform(put("/api/owner/menu/"+foreign.getFoodid()).header("Authorization",authorization).contentType("application/json").content(json.writeValueAsString(dish())))
            .andExpect(status().isNotFound());
        assertEquals(originalPrice,foods.findById(foreign.getFoodid()).orElseThrow().getPrice());
        mvc.perform(get("/api/owner/menu")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/owner/menu").header("Authorization",admin()).contentType("application/json").content(json.writeValueAsString(dish()))).andExpect(status().isForbidden());
        var unlinked = new User(); unlinked.setName("Unlinked owner"); unlinked.setEmail("unlinked-owner@example.test"); unlinked.setPassword(encoder.encode(PASSWORD)); unlinked.setRole(users.findByEmail("applicant@example.test").getRole()); users.saveAndFlush(unlinked);
        mvc.perform(get("/api/owner/menu").header("Authorization",auth(unlinked.getEmail(),PASSWORD))).andExpect(status().isConflict());
    }

    @Test void ownerMenuRejectsInvalidPricesMissingFieldsAndDuplicateNames() throws Exception {
        String authorization = approvedOwner(); long before = foods.count();
        for (Object price : List.of(0,-1,1.001,100001)) {
            var body = dish(); body.put("price",price);
            mvc.perform(post("/api/owner/menu").header("Authorization",authorization).contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isBadRequest());
        }
        for (String key : List.of("foodname","description","cuisine","foodtype")) {
            var body = dish(); body.put(key,"   ");
            mvc.perform(post("/api/owner/menu").header("Authorization",authorization).contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isBadRequest());
        }
        assertEquals(before,foods.count());
        mvc.perform(post("/api/owner/menu").header("Authorization",authorization).contentType("application/json").content(json.writeValueAsString(dish()))).andExpect(status().isCreated());
        var duplicate = dish(); duplicate.put("foodname"," owner special curry ");
        mvc.perform(post("/api/owner/menu").header("Authorization",authorization).contentType("application/json").content(json.writeValueAsString(duplicate))).andExpect(status().isConflict());
        assertEquals(before+1,foods.count());
    }

    @Test void applicationStaysPendingWithoutAnAccountAndOnlyExposesSafeStatus() throws Exception {
        String reference = apply("OWNER").get("reference").asText();
        assertFalse(users.existsByEmailIgnoreCase("applicant@example.test"));
        var saved = applications.findById(reference).orElseThrow();
        assertNotEquals(PASSWORD,saved.getPasswordHash()); assertTrue(encoder.matches(PASSWORD,saved.getPasswordHash()));
        mvc.perform(get("/api/onboarding/applications/"+reference)).andExpect(status().isOk())
            .andExpect(header().string("Cache-Control","no-store"))
            .andExpect(jsonPath("$.email").doesNotExist()).andExpect(jsonPath("$.mobile").doesNotExist())
            .andExpect(jsonPath("$.passwordHash").doesNotExist()).andExpect(jsonPath("$.status").value("PENDING"));
        mvc.perform(get("/api/auth/me").header("Authorization",auth(saved.getEmail(),PASSWORD))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/onboarding/applications/unknown")).andExpect(status().isNotFound());
    }

    @Test void ownerApprovalCreatesLinkedAccountRestaurantAndDispatchAddressExactlyOnce() throws Exception {
        long before = restaurants.count();
        String id = apply("OWNER").get("reference").asText();
        mvc.perform(post(decision(id)).header("Authorization",admin()).contentType("application/json").content("{\"status\":\"APPROVED\",\"note\":\"Welcome aboard\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
        var user = users.findByEmail("applicant@example.test");
        assertEquals("OWNER",user.getRole().getRoleName()); assertTrue(encoder.matches(PASSWORD,user.getPassword()));
        var application = applications.findById(id).orElseThrow();
        assertEquals(user.getId(),application.getUserId()); assertNull(application.getPasswordHash()); assertEquals("admin@foodapp.local",application.getReviewedBy());
        var restaurant = restaurants.findById(application.getProfileId()).orElseThrow();
        assertEquals(user.getEmail(),restaurant.getEmail()); assertFalse(restaurant.isOpen());
        var address = addresses.findAll().stream().filter(item -> restaurant.getId().equals(item.getRestaurantId())).findFirst().orElseThrow();
        assertEquals("411001",address.getPincode()); assertEquals(18.52,address.getLatitude());
        mvc.perform(get("/api/owner/panel").header("Authorization",auth(user.getEmail(),PASSWORD))).andExpect(status().isOk()).andExpect(jsonPath("$.linked").value(true));
        mvc.perform(post(decision(id)).header("Authorization",admin()).contentType("application/json").content("{\"status\":\"APPROVED\"}"))
            .andExpect(status().isConflict());
        assertEquals(before+1,restaurants.count());
    }

    @Test void deliveryApprovalCreatesAnActiveLinkedDeliveryProfile() throws Exception {
        String id = apply("DELIVERY_BOY").get("reference").asText();
        mvc.perform(post(decision(id)).header("Authorization",admin()).contentType("application/json").content("{\"status\":\"APPROVED\"}"))
            .andExpect(status().isOk());
        var application = applications.findById(id).orElseThrow();
        var partner = partners.findById(application.getProfileId()).orElseThrow();
        assertTrue(partner.isActive()); assertTrue(partner.isAvailable()); assertEquals("SCOOTER",partner.getVehicleType());
        assertEquals("DELIVERY_BOY",users.findByEmail(partner.getEmail()).getRole().getRoleName());
        mvc.perform(get("/api/delivery/panel").header("Authorization",auth(partner.getEmail(),PASSWORD))).andExpect(status().isOk()).andExpect(jsonPath("$.linked").value(true));
        mvc.perform(get("/api/auth/me").header("Authorization",auth("  APPLICANT@EXAMPLE.TEST  ",PASSWORD)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.username").value(partner.getEmail()));
        mvc.perform(get("/api/delivery/panel").header("Authorization",auth("APPLICANT@EXAMPLE.TEST",PASSWORD)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.linked").value(true));
        mvc.perform(get("/api/auth/me").header("Authorization",auth("APPLICANT@EXAMPLE.TEST","WrongPassword")))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/onboarding/applications").header("Authorization",admin())).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test void onlyAdminsCanListAndDecideApplications() throws Exception {
        String id = apply("DELIVERY_BOY").get("reference").asText();
        mvc.perform(get("/api/admin/onboarding/applications")).andExpect(status().isUnauthorized());
        mvc.perform(post(decision(id)).contentType("application/json").content("{\"status\":\"APPROVED\"}")).andExpect(status().isUnauthorized());
        var customer = new User(); customer.setName("Customer"); customer.setEmail("customer-application@example.test"); customer.setPassword(encoder.encode(PASSWORD));
        customer.setRole(roles.findAll().stream().filter(role -> "CUSTOMER".equals(role.getRoleName())).findFirst().orElseThrow()); users.saveAndFlush(customer);
        String customerAuth = auth(customer.getEmail(),PASSWORD);
        mvc.perform(get("/api/admin/onboarding/applications").header("Authorization",customerAuth)).andExpect(status().isForbidden());
        mvc.perform(post(decision(id)).header("Authorization",customerAuth).contentType("application/json").content("{\"status\":\"APPROVED\"}")).andExpect(status().isForbidden());
        assertEquals("PENDING",applications.findById(id).orElseThrow().getStatus());
    }

    @Test void rejectionRequiresReasonAndNeverCreatesAnAccount() throws Exception {
        long count = partners.count();
        String id = apply("DELIVERY_BOY").get("reference").asText();
        mvc.perform(post(decision(id)).header("Authorization",admin()).contentType("application/json").content("{\"status\":\"REJECTED\",\"note\":\"   \"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post(decision(id)).header("Authorization",admin()).contentType("application/json").content("{\"status\":\"REJECTED\",\"note\":\"Please contact us to verify your vehicle details.\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REJECTED"));
        mvc.perform(get("/api/onboarding/applications/"+id)).andExpect(jsonPath("$.reviewNote").value("Please contact us to verify your vehicle details."));
        assertFalse(users.existsByEmailIgnoreCase("applicant@example.test")); assertEquals(count,partners.count()); assertNull(applications.findById(id).orElseThrow().getPasswordHash());
        mvc.perform(post(decision(id)).header("Authorization",admin()).contentType("application/json").content("{\"status\":\"APPROVED\"}")).andExpect(status().isConflict());
    }

    @Test void validationPreventsPrivilegedRoleRequestsBadProfilesAndDuplicates() throws Exception {
        var body = request("ADMIN");
        mvc.perform(post("/api/onboarding/applications").contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isBadRequest());
        body = request("OWNER"); body.put("latitude",100);
        mvc.perform(post("/api/onboarding/applications").contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isBadRequest());
        body = request("DELIVERY_BOY"); body.put("vehicleType","PLANE");
        mvc.perform(post("/api/onboarding/applications").contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isBadRequest());
        body = request("DELIVERY_BOY"); body.put("password","short");
        mvc.perform(post("/api/onboarding/applications").contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isBadRequest());
        apply("OWNER"); body = request("OWNER"); body.put("email","APPLICANT@EXAMPLE.TEST");
        mvc.perform(post("/api/onboarding/applications").contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isConflict());
    }

    @Test void approvalConflictLeavesApplicationPendingWithoutPartialProfile() throws Exception {
        String id = apply("OWNER").get("reference").asText();
        long count = restaurants.count();
        var existing = new User(); existing.setEmail("applicant@example.test"); existing.setPassword(encoder.encode(PASSWORD)); users.saveAndFlush(existing);
        mvc.perform(post(decision(id)).header("Authorization",admin()).contentType("application/json").content("{\"status\":\"APPROVED\"}")).andExpect(status().isConflict());
        assertEquals(count,restaurants.count()); assertEquals("PENDING",applications.findById(id).orElseThrow().getStatus());
    }
}
