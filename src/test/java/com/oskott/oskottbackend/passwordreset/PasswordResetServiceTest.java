package com.oskott.oskottbackend.passwordreset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.oskott.oskottbackend.user.Role;
import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "jwt.secret=test-only-secret-key-at-least-32-bytes-long")
class PasswordResetServiceTest {

    @Autowired
    private PasswordResetService passwordResetService;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User createUser(String username) {
        User user = new User(
                username, username + "@example.com", username, passwordEncoder.encode("old-password"), Role.USER);
        return userRepository.save(user);
    }

    @Test
    void generatedTokenResetsPasswordAndIsSingleUse() {
        User user = createUser("resetuser");

        String token = passwordResetService.generateForUser(user);
        passwordResetService.resetPassword(token, "new-password123");

        User reloaded = userRepository.findByUsername("resetuser").orElseThrow();
        assertThat(passwordEncoder.matches("new-password123", reloaded.getPasswordHash())).isTrue();

        // Reusing the same token a second time must fail.
        assertThrows(
                InvalidResetTokenException.class, () -> passwordResetService.resetPassword(token, "another-password"));
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        User user = createUser("expireduser");
        String rawToken = "known-raw-token-for-expiry-test";
        passwordResetTokenRepository.save(
                new PasswordResetToken(user, sha256Base64(rawToken), java.time.Instant.now().minusSeconds(3600)));

        assertThrows(
                InvalidResetTokenException.class,
                () -> passwordResetService.resetPassword(rawToken, "new-password123"));
    }

    /** Mirrors {@code PasswordResetService}'s private hashing so the test can pre-populate an expired token row. */
    private static String sha256Base64(String rawToken) throws java.security.NoSuchAlgorithmException {
        byte[] hashed = java.security.MessageDigest.getInstance("SHA-256")
                .digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return java.util.Base64.getEncoder().encodeToString(hashed);
    }

    @Test
    void unknownTokenIsRejected() {
        assertThrows(
                InvalidResetTokenException.class,
                () -> passwordResetService.resetPassword("not-a-real-token", "new-password123"));
    }

    @Test
    void generatingANewLinkDoesNotInvalidatePreviousUnusedLinks() {
        User user = createUser("multilinkuser");

        String firstToken = passwordResetService.generateForUser(user);
        String secondToken = passwordResetService.generateForUser(user);

        // The first (older) token should still be usable even though a newer one was generated.
        passwordResetService.resetPassword(firstToken, "first-new-password");

        User reloaded = userRepository.findByUsername("multilinkuser").orElseThrow();
        assertThat(passwordEncoder.matches("first-new-password", reloaded.getPasswordHash())).isTrue();
        assertThat(secondToken).isNotEqualTo(firstToken);
    }
}
