package com.ait.app.config;

import com.ait.app.entity.Role;
import com.ait.app.entity.User;
import com.ait.app.repository.RoleRepository;
import com.ait.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@org.springframework.core.annotation.Order(0)
@Profile("local")
public class LocalDevelopmentData implements CommandLineRunner {
    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${app.local.email:admin@foodapp.local}")
    private String email;
    @Value("${app.local.password:FoodApp@2026!}")
    private String password;

    public LocalDevelopmentData(RoleRepository roles, UserRepository users, PasswordEncoder encoder) {
        this.roles = roles;
        this.users = users;
        this.encoder = encoder;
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
        if (users.findByEmail(email) == null) {
            Role admin = roles.findAll().stream().filter(role -> "ADMIN".equals(role.getRoleName())).findFirst().orElseThrow();
            User user = new User();
            user.setName("Local Administrator");
            user.setEmail(email);
            user.setPassword(encoder.encode(password));
            user.setRole(admin);
            users.save(user);
        }
    }
}
