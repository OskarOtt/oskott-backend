package com.oskott.oskottbackend.admin;

import com.oskott.oskottbackend.passwordreset.PasswordResetService;
import com.oskott.oskottbackend.pushup.UserNotFoundException;
import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin-only endpoints. Authorization is enforced declaratively for the
 * whole {@code /admin/**} path by {@link com.oskott.oskottbackend.config.SecurityConfig}.
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordResetService passwordResetService;
    private final String frontendUrl;

    public AdminController(
            UserRepository userRepository,
            PasswordResetService passwordResetService,
            @Value("${app.frontend-url}") String frontendUrl) {
        this.userRepository = userRepository;
        this.passwordResetService = passwordResetService;
        this.frontendUrl = frontendUrl;
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> listUsers() {
        List<AdminUserResponse> users = userRepository.findAll().stream()
                .map(user -> new AdminUserResponse(user.getId(), user.getUsername(), user.getDisplayName()))
                .toList();
        return ResponseEntity.ok(users);
    }

    @PostMapping("/users/{username}/password-reset-links")
    public ResponseEntity<PasswordResetLinkResponse> generatePasswordResetLink(@PathVariable String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException(username));
        String token = passwordResetService.generateForUser(user);
        String resetLink = frontendUrl + "/pushups/reset-password?token=" + token;
        return ResponseEntity.ok(new PasswordResetLinkResponse(resetLink));
    }

    public record AdminUserResponse(Long id, String username, String displayName) {}

    public record PasswordResetLinkResponse(String resetLink) {}
}
