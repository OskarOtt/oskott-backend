package com.oskott.oskottbackend.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.Principal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "jwt.secret=test-only-secret-key-at-least-32-bytes-long")
class CurrentUserControllerTest {

    @Autowired
    private CurrentUserController currentUserController;

    @Autowired
    private UserRepository userRepository;

    private User createUser(String username) {
        User user = new User(username, username + "@example.com", "Original Name", "hash", Role.USER);
        return userRepository.save(user);
    }

    @Test
    void updateMeChangesDisplayNameAndPersistsIt() {
        User user = createUser("displaynameuser");
        Principal principal = user::getEmail;

        var response = currentUserController.updateMe(principal, new UpdateDisplayNameRequest("New Name"));

        assertThat(response.getBody().displayName()).isEqualTo("New Name");
        assertThat(userRepository.findByEmail(user.getEmail()).orElseThrow().getDisplayName())
                .isEqualTo("New Name");
    }
}
