package com.oskott.oskottbackend.passwordreset;

import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Generates single-use, time-limited password reset tokens (for an admin to
 * hand to a user out-of-band, e.g. by chat) and redeems them to set a new
 * password. Only the SHA-256 hash of a token is ever persisted; the raw
 * token exists only in the generated link.
 */
@Service
public class PasswordResetService {

    private static final Duration TOKEN_VALIDITY = Duration.ofHours(1);
    private static final int TOKEN_BYTES = 32;

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            PasswordResetTokenRepository passwordResetTokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String generateForUser(User user) {
        String rawToken = generateRawToken();
        PasswordResetToken token = new PasswordResetToken(user, hash(rawToken), Instant.now().plus(TOKEN_VALIDITY));
        passwordResetTokenRepository.save(token);
        return rawToken;
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        PasswordResetToken token = passwordResetTokenRepository
                .findByTokenHash(hash(rawToken))
                .orElseThrow(InvalidResetTokenException::new);

        if (token.isUsed() || token.isExpired()) {
            throw new InvalidResetTokenException();
        }

        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        token.markUsed();
        passwordResetTokenRepository.save(token);
    }

    private String generateRawToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
