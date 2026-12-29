package com.oskott.oskottbackend.pushup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.oskott.oskottbackend.user.Role;
import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import java.time.LocalDate;
import java.time.Month;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "jwt.secret=test-only-secret-key-at-least-32-bytes-long")
class PushupServiceTest {

    @Autowired
    private PushupService pushupService;

    @Autowired
    private UserRepository userRepository;

    private User createUser(String username) {
        User user = new User(username, username + "@example.com", username, "hash", Role.USER);
        return userRepository.save(user);
    }

    @Test
    void targetIsDayOfYear() {
        assertThat(PushupTarget.target(LocalDate.of(2026, Month.JANUARY, 1))).isEqualTo(1);
        assertThat(PushupTarget.target(LocalDate.of(2026, Month.DECEMBER, 31))).isEqualTo(365);
        assertThat(PushupTarget.target(LocalDate.of(2028, Month.DECEMBER, 31))).isEqualTo(366); // leap year
    }

    @Test
    void upsertEntryForFutureDateThrows() {
        User user = createUser("futuredateuser");
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        assertThrows(InvalidEntryDateException.class, () -> pushupService.upsertEntry(user, tomorrow, 10));
    }

    @Test
    void upsertEntryWithNegativeAmountThrows() {
        User user = createUser("negativeamountuser");

        assertThrows(
                InvalidEntryAmountException.class, () -> pushupService.upsertEntry(user, LocalDate.now(), -1));
    }

    @Test
    void upsertEntryTwiceUpdatesSameRow() {
        User user = createUser("upsertuser");
        LocalDate date = LocalDate.now().minusDays(1);

        pushupService.upsertEntry(user, date, 5);
        EntryResponse updated = pushupService.upsertEntry(user, date, 12);

        assertThat(updated.amount()).isEqualTo(12);

        UserOverviewResponse overview = pushupService.getUserOverview(user.getUsername());
        assertThat(overview.entries()).hasSize(1);
        assertThat(overview.entries().get(0).amount()).isEqualTo(12);
        assertThat(overview.total()).isEqualTo(12);
    }

    @Test
    void leaderboardIsSortedByTotalDescending() {
        User low = createUser("lowtotaluser");
        User high = createUser("hightotaluser");

        pushupService.upsertEntry(low, LocalDate.now(), 2);
        pushupService.upsertEntry(high, LocalDate.now(), 50);

        var leaderboard = pushupService.getLeaderboard();
        int lowIndex = indexOfUsername(leaderboard, low.getUsername());
        int highIndex = indexOfUsername(leaderboard, high.getUsername());

        assertThat(highIndex).isLessThan(lowIndex);
    }

    @Test
    void getUserOverviewForUnknownUsernameThrows() {
        assertThrows(UserNotFoundException.class, () -> pushupService.getUserOverview("does-not-exist"));
    }

    private static int indexOfUsername(java.util.List<LeaderboardEntryResponse> leaderboard, String username) {
        for (int i = 0; i < leaderboard.size(); i++) {
            if (leaderboard.get(i).username().equals(username)) {
                return i;
            }
        }
        throw new AssertionError("Username not found in leaderboard: " + username);
    }
}
