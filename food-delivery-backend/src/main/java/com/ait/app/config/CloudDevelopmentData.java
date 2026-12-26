package com.ait.app.config;

import com.ait.app.entity.Role;
import com.ait.app.entity.User;
import com.ait.app.repository.RoleRepository;
import com.ait.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Explicit cloud demo bootstrap; no public default administrator credentials. */
@Component
@Profile("cloud-demo")
@Order(0)
public class CloudDevelopmentData implements CommandLineRunner {
    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public CloudDevelopmentData(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
            @Value("${app.bootstrap.email:}") String email,
            @Value("${app.bootstrap.password:}") String password) {
        this.roles = roles;
        this.users = users;
        this.encoder = encoder;
        this.email = email.trim().toLowerCase(java.util.Locale.ROOT);
        this.password = password;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (String name : new String[]{"CUSTOMER", "ADMIN", "OWNER", "DELIVERY_BOY"}) {
            if (!roles.existsByRoleName(name)) {
                Role role = new Role();
                role.setRoleName(name);
                roles.save(role);
            }
        }
        if (users.findAll().stream().anyMatch(u -> "ADMIN".equals(u.getRole().getRoleName()))) return;
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || password.length() < 12
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Set APP_BOOTSTRAP_EMAIL and APP_BOOTSTRAP_PASSWORD (12 characters minimum, 72 UTF-8 bytes maximum) for initial cloud setup.");
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw new IllegalStateException("Bootstrap email already belongs to an account; choose another email.");
        }
        User admin = new User();
        admin.setName("Administrator");
        admin.setEmail(email);
        admin.setPassword(encoder.encode(password));
        admin.setRole(roles.findAll().stream().filter(r -> "ADMIN".equals(r.getRoleName())).findFirst().orElseThrow());
        users.save(admin);
    }
}
