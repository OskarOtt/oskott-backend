package com.oskott.oskottbackend.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.oskott.oskottbackend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "jwt.secret=test-only-secret-key-at-least-32-bytes-long")
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void registerThenLoginIssuesTokens() {
        String email = "new-user@example.com";
        AuthResponse registerResponse =
                authService.register(new RegisterRequest("newuser", email, "New User", "password123"));

        assertThat(registerResponse.accessToken()).isNotBlank();
        assertThat(registerResponse.refreshToken()).isNotBlank();
        assertThat(userRepository.existsByEmail(email)).isTrue();

        AuthResponse loginResponse = authService.login(new LoginRequest(email, "password123"));
        assertThat(loginResponse.accessToken()).isNotBlank();
    }

    @Test
    void registerWithMixedCaseEmailThenLoginWithDifferentCaseSucceeds() {
        AuthResponse registerResponse = authService.register(
                new RegisterRequest("mixedcaseuser", "MixedCase@Example.COM", "Mixed Case", "password123"));
        assertThat(registerResponse.accessToken()).isNotBlank();

        assertThat(userRepository.existsByEmail("mixedcase@example.com")).isTrue();

        AuthResponse loginResponse =
                authService.login(new LoginRequest("MIXEDCASE@EXAMPLE.COM", "password123"));
        assertThat(loginResponse.accessToken()).isNotBlank();
    }

    @Test
    void registerWithDuplicateEmailDifferentCaseThrows() {
        authService.register(new RegisterRequest("caseuser1", "same@example.com", "Case One", "password123"));

        org.junit.jupiter.api.Assertions.assertThrows(
                EmailAlreadyRegisteredException.class,
                () -> authService.register(new RegisterRequest("caseuser2", "SAME@EXAMPLE.COM", "Case Two", "password123")));
    }

    @Test
    void registerWithDuplicateEmailThrows() {
        String email = "duplicate@example.com";
        authService.register(new RegisterRequest("dupe1", email, "Dupe One", "password123"));

        assertThat(
                        org.junit.jupiter.api.Assertions.assertThrows(
                                EmailAlreadyRegisteredException.class,
                                () -> authService.register(new RegisterRequest("dupe2", email, "Dupe Two", "password123"))))
                .isNotNull();
    }

    @Test
    void registerWithDuplicateUsernameThrows() {
        String username = "takenname";
        authService.register(new RegisterRequest(username, "first@example.com", "First", "password123"));

        org.junit.jupiter.api.Assertions.assertThrows(
                UsernameAlreadyTakenException.class,
                () -> authService.register(new RegisterRequest(username, "second@example.com", "Second", "password123")));
    }

    @Test
    void loginWithWrongPasswordThrows() {
        String email = "wrongpass@example.com";
        authService.register(new RegisterRequest("wrongpassuser", email, "Wrong Pass", "password123"));

        org.junit.jupiter.api.Assertions.assertThrows(
                InvalidCredentialsException.class, () -> authService.login(new LoginRequest(email, "wrong-password")));
    }

    @Test
    void refreshWithAccessTokenThrows() {
        String email = "refresh-check@example.com";
        AuthResponse response = authService.register(new RegisterRequest("refreshcheck", email, "Refresh Check", "password123"));

        org.junit.jupiter.api.Assertions.assertThrows(
                InvalidRefreshTokenException.class, () -> authService.refresh(new RefreshRequest(response.accessToken())));
    }
}
