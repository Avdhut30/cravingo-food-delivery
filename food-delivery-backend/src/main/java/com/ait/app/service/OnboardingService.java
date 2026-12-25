package com.ait.app.service;

import com.ait.app.dto.OnboardingRequest;
import com.ait.app.entity.*;
import com.ait.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OnboardingService {
    private final OnboardingApplicationRepository applications;
    private final UserRepository users;
    private final RoleRepository roles;
    private final RestaurantRepository restaurants;
    private final RestaurantAddressRepository addresses;
    private final DeliveryPartnerRepository partners;
    private final PasswordEncoder passwords;

    private static ResponseStatusException bad(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private static String text(String value, String label, int max) {
        if (value == null || value.isBlank() || value.trim().length() > max) throw bad(label + " is required and must be at most " + max + " characters");
        return value.trim();
    }
    private void available(String email, String mobile) {
        if (users.existsByEmailIgnoreCase(email) || users.existsByMobile(mobile))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account already uses this email or mobile number");
    }

    @Transactional
    public Map<String, Object> apply(OnboardingRequest request) {
        if (request == null || !Set.of("OWNER", "DELIVERY_BOY").contains(request.role() == null ? "" : request.role())) throw bad("Only restaurant owners and delivery partners can apply");
        String email = text(request.email(), "Email", 254).toLowerCase(Locale.ROOT);
        String mobile = text(request.mobile(), "Mobile number", 10);
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw bad("Enter a valid email address");
        if (!mobile.matches("[0-9]{10}")) throw bad("Enter a 10-digit mobile number");
        if (request.password() == null || request.password().length() < 8 || request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) throw bad("Password must be at least 8 characters and at most 72 UTF-8 bytes");
        available(email, mobile);
        if (applications.existsByEmailIgnoreCase(email) || applications.existsByMobile(mobile)) throw new ResponseStatusException(HttpStatus.CONFLICT, "An application already exists for this email or mobile. Use your saved application reference to check its status or contact an administrator.");
        var application = new OnboardingApplication();
        application.setId(UUID.randomUUID().toString());
        application.setName(text(request.name(), "Full name", 120)); application.setEmail(email); application.setMobile(mobile);
        application.setRole(request.role()); application.setStatus("PENDING"); application.setCreatedAt(Instant.now());
        application.setPasswordHash(passwords.encode(request.password()));
        if ("OWNER".equals(request.role())) {
            application.setRestaurantName(text(request.restaurantName(), "Restaurant name", 180));
            application.setDescription(text(request.description(), "Restaurant description", 255));
            if (request.shopNo() == null || request.shopNo() < 1) throw bad("Enter a positive shop number");
            application.setShopNo(request.shopNo());
            application.setStreet(text(request.street(), "Street", 200)); application.setArea(text(request.area(), "Area", 120));
            application.setCity(text(request.city(), "City", 120)); application.setState(text(request.state(), "State", 120));
            if (request.pincode() == null || !request.pincode().matches("[1-9][0-9]{5}")) throw bad("Enter a valid 6-digit pincode");
            application.setPincode(request.pincode());
            if (request.latitude() == null || !Double.isFinite(request.latitude()) || Math.abs(request.latitude()) > 90 || request.longitude() == null || !Double.isFinite(request.longitude()) || Math.abs(request.longitude()) > 180) throw bad("Enter valid restaurant latitude and longitude");
            application.setLatitude(request.latitude()); application.setLongitude(request.longitude());
        } else {
            String vehicleType = text(request.vehicleType(), "Vehicle type", 30);
            if (!Set.of("BICYCLE", "MOTORCYCLE", "SCOOTER", "CAR").contains(vehicleType)) throw bad("Choose a supported vehicle type");
            application.setVehicleType(vehicleType);
            application.setVehicleNumber(text(request.vehicleNumber(), "Vehicle number or bicycle identifier", 40));
            application.setCity(text(request.city(), "Delivery city", 120));
        }
        applications.saveAndFlush(application);
        return status(application);
    }

    public Map<String, Object> status(String id) {
        return status(applications.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application reference not found")));
    }
    private Map<String, Object> status(OnboardingApplication application) {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("reference", application.getId()); result.put("role", application.getRole()); result.put("status", application.getStatus());
        result.put("createdAt", application.getCreatedAt()); result.put("reviewedAt", application.getReviewedAt()); result.put("reviewNote", application.getReviewNote());
        return result;
    }

    @Transactional(readOnly = true)
    public List<OnboardingApplication> list() { return applications.findAllByOrderByCreatedAtDesc(); }

    @Transactional
    public Map<String, Object> decide(String id, String decision, String note, String reviewer) {
        if (!Set.of("APPROVED", "REJECTED").contains(decision == null ? "" : decision)) throw bad("Choose APPROVED or REJECTED");
        String reviewNote = note == null ? "" : note.trim();
        if (reviewNote.length() > 1000) throw bad("Review note must be at most 1000 characters");
        if ("REJECTED".equals(decision) && reviewNote.isBlank()) throw bad("Explain why the application was rejected");
        var application = applications.findForReview(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!"PENDING".equals(application.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT, "This application has already been reviewed");
        if ("APPROVED".equals(decision)) {
            available(application.getEmail(), application.getMobile());
            Role role = roles.findAll().stream().filter(item -> application.getRole().equals(item.getRoleName())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "The required account role is not configured"));
            if ("OWNER".equals(application.getRole())) {
                if (restaurants.findAll().stream().anyMatch(item -> application.getEmail().equalsIgnoreCase(item.getEmail()) || application.getMobile().equals(item.getPhone()))) throw new ResponseStatusException(HttpStatus.CONFLICT, "A restaurant already uses this email or phone");
                var restaurant = new Restaurant();
                restaurant.setName(application.getRestaurantName()); restaurant.setEmail(application.getEmail()); restaurant.setPhone(application.getMobile());
                restaurant.setDescription(application.getDescription()); restaurant.setOpen(false);
                restaurant = restaurants.save(restaurant);
                var address = new RestaurantAddress(); address.setRestaurant(restaurant); address.setShopNo(application.getShopNo());
                address.setStreet(application.getStreet()); address.setArea(application.getArea()); address.setCity(application.getCity()); address.setState(application.getState());
                address.setPincode(application.getPincode()); address.setLatitude(application.getLatitude()); address.setLongitude(application.getLongitude());
                addresses.save(address); application.setProfileId(restaurant.getId());
            } else {
                if (partners.findAll().stream().anyMatch(item -> application.getEmail().equalsIgnoreCase(item.getEmail()) || application.getMobile().equals(item.getPhone()))) throw new ResponseStatusException(HttpStatus.CONFLICT, "A delivery profile already uses this email or phone");
                var partner = new DeliveryPartner(); partner.setName(application.getName()); partner.setEmail(application.getEmail()); partner.setPhone(application.getMobile());
                partner.setVehicleType(application.getVehicleType()); partner.setVehicleNumber(application.getVehicleNumber()); partner.setActive(true); partner.setAvailable(true);
                application.setProfileId(partners.save(partner).getId());
            }
            var user = new User(); user.setName(application.getName()); user.setEmail(application.getEmail()); user.setMobile(application.getMobile());
            user.setPassword(application.getPasswordHash()); user.setRole(role);
            application.setUserId(users.save(user).getId());
        }
        application.setStatus(decision); application.setReviewedAt(Instant.now()); application.setReviewedBy(reviewer); application.setReviewNote(reviewNote);
        application.setPasswordHash(null);
        applications.saveAndFlush(application);
        return status(application);
    }
}
