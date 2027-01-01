package com.oskott.oskottbackend.admin;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.oskott.oskottbackend.security.JwtService;
import com.oskott.oskottbackend.user.Role;
import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies that the declarative {@code /admin/**} -> {@code hasRole("ADMIN")}
 * rule in {@code SecurityConfig} actually protects these endpoints, and that
 * an admin can list users and generate a reset link end-to-end.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "jwt.secret=test-only-secret-key-at-least-32-bytes-long")
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private User createUser(String username, Role role) {
        User user = new User(username, username + "@example.com", username, passwordEncoder.encode("password123"), role);
        return userRepository.save(user);
    }

    @Test
    void regularUserIsForbiddenFromAdminEndpoints() throws Exception {
        User user = createUser("plainuser", Role.USER);
        String token = jwtService.generateAccessToken(user);

        mockMvc.perform(get("/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListUsersAndGeneratePasswordResetLink() throws Exception {
        User admin = createUser("adminuser", Role.ADMIN);
        User target = createUser("targetuser", Role.USER);
        String token = jwtService.generateAccessToken(admin);

        mockMvc.perform(get("/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].username").value(org.hamcrest.Matchers.hasItem("targetuser")));

        mockMvc.perform(post("/admin/users/{username}/password-reset-links", target.getUsername())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resetLink").value(containsString("/pushups/reset-password?token=")));
    }

    @Test
    void generatingLinkForUnknownUserReturnsNotFound() throws Exception {
        User admin = createUser("adminuser2", Role.ADMIN);
        String token = jwtService.generateAccessToken(admin);

        mockMvc.perform(post("/admin/users/{username}/password-reset-links", "does-not-exist")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
