package com.oskott.oskottbackend.user;

import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Minimal example of a protected endpoint, demonstrating how the current
 * user's email is available via {@link Principal} once populated by the
 * JWT authentication filter. Replace/extend with real domain endpoints.
 */
@RestController
public class CurrentUserController {

    private final UserRepository userRepository;

    public CurrentUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Principal principal) {
        User user = userRepository.findByEmail(principal.getName()).orElseThrow();
        return ResponseEntity.ok(
                new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName(), user.getRole()));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateMe(Principal principal, @Valid @RequestBody UpdateDisplayNameRequest request) {
        User user = userRepository.findByEmail(principal.getName()).orElseThrow();
        user.setDisplayName(request.displayName());
        userRepository.save(user);
        return ResponseEntity.ok(
                new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName(), user.getRole()));
    }

    public record UserResponse(Long id, String username, String email, String displayName, Role role) {}
}
