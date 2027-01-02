package com.oskott.oskottbackend.config;

import com.oskott.oskottbackend.user.Role;
import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.lang.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a single admin user from environment variables on startup, if one
 * doesn't already exist. Intended for bootstrapping a fresh environment
 * (e.g. a new Kubernetes deployment) with an initial account; does nothing
 * when the seed env vars are unset, so it is safe to leave enabled in prod.
 */
@Component
public class AdminUserSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String seedAdminUsername;
    private final String seedAdminEmail;
    private final String seedAdminDisplayName;
    private final String seedAdminPassword;

    public AdminUserSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${seed.admin.username:admin}") String seedAdminUsername,
            @Value("${seed.admin.email:}") @Nullable String seedAdminEmail,
            @Value("${seed.admin.display-name:Administrator}") String seedAdminDisplayName,
            @Value("${seed.admin.password:}") @Nullable String seedAdminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedAdminUsername = seedAdminUsername;
        this.seedAdminEmail = seedAdminEmail;
        this.seedAdminDisplayName = seedAdminDisplayName;
        this.seedAdminPassword = seedAdminPassword;
    }

    @Override
    public void run(String... args) {
        if (seedAdminEmail == null || seedAdminEmail.isBlank() || seedAdminPassword == null || seedAdminPassword.isBlank()) {
            log.info("No SEED_ADMIN_EMAIL/SEED_ADMIN_PASSWORD configured; skipping admin seeding.");
            return;
        }

        String email = seedAdminEmail.toLowerCase();

        if (userRepository.existsByEmail(email) || userRepository.existsByUsername(seedAdminUsername)) {
            log.info("Admin user {} already exists; skipping seeding.", email);
            return;
        }

        userRepository.save(new User(
                seedAdminUsername,
                email,
                seedAdminDisplayName,
                passwordEncoder.encode(seedAdminPassword),
                Role.ADMIN));
        log.info("Seeded admin user {} ({}).", seedAdminEmail, seedAdminUsername);
    }
}
