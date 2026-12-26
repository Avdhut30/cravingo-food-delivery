package com.ait.app;

import com.ait.app.config.CloudDevelopmentData;
import com.ait.app.repository.RoleRepository;
import com.ait.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:cloud-bootstrap;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.bootstrap.email=cloud-admin@example.test", "app.bootstrap.password=CloudTestOnly2026!",
    "logging.level.root=WARN"
})
@ActiveProfiles("cloud-demo")
@Transactional
class CloudBootstrapTests {
    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired PasswordEncoder encoder;
    @Autowired CloudDevelopmentData bootstrap;

    @Test void cloudSeedsRolesAndPrivateAdminWithoutLocalDefaultAndPreservesExistingAccount() {
        var admin = users.findByEmail("cloud-admin@example.test");
        assertNotNull(admin);
        assertTrue(encoder.matches("CloudTestOnly2026!", admin.getPassword()));
        assertEquals("ADMIN", admin.getRole().getRoleName());
        assertNull(users.findByEmail("admin@foodapp.local"));
        assertEquals(4, roles.count());
        String originalHash = admin.getPassword();
        long before = users.count();
        bootstrap.run();
        assertEquals(before, users.count());
        assertEquals(originalHash, users.findByEmail("cloud-admin@example.test").getPassword());
    }

    @Test void emptyDatabaseRejectsMissingOrWeakBootstrapCredentials() {
        var emptyUsers = org.mockito.Mockito.mock(UserRepository.class);
        var emptyRoles = org.mockito.Mockito.mock(RoleRepository.class);
        var missing = new CloudDevelopmentData(emptyRoles, emptyUsers, encoder, "", "");
        assertThrows(IllegalStateException.class, missing::run);
        var weak = new CloudDevelopmentData(emptyRoles, emptyUsers, encoder, "valid@example.test", "short");
        assertThrows(IllegalStateException.class, weak::run);
        org.mockito.Mockito.verify(emptyUsers, org.mockito.Mockito.never()).save(org.mockito.ArgumentMatchers.any());
    }
}
