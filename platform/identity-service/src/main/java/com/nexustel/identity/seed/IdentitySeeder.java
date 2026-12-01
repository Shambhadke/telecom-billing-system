package com.nexustel.identity.seed;

import com.nexustel.common.DemoIds;
import com.nexustel.identity.entity.UserAccount;
import com.nexustel.identity.repo.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Order(1)
@ConditionalOnProperty(name = "tbs.seed.enabled", havingValue = "true", matchIfMissing = true)
public class IdentitySeeder implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public IdentitySeeder(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        String hash = encoder.encode(DemoIds.DEMO_PASSWORD);
        save(DemoIds.ADMIN_ID, "Super Admin", "admin@telecom.com", hash, "ADMIN");
        save(DemoIds.SUPPORT_ID, "Support Representative", "support@telecom.com", hash, "SUPPORT");
        save(DemoIds.USER_1, "Aarav Sharma", "customer@telecom.com", hash, "CUSTOMER");
        save(DemoIds.USER_2, "Riya Patel", "riya@telecom.com", hash, "CUSTOMER");
        save(DemoIds.USER_3, "Vikram Malhotra", "vikram@telecom.com", hash, "CUSTOMER");
    }

    private void save(String id, String name, String email, String hash, String role) {
        UserAccount user = new UserAccount();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(hash);
        user.setRole(role);
        user.setStatus("ACTIVE");
        Instant now = Instant.parse("2026-09-01T00:00:00Z");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        users.save(user);
    }
}
