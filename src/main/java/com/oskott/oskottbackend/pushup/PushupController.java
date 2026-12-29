package com.oskott.oskottbackend.pushup;

import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pushups")
public class PushupController {

    private final PushupService pushupService;
    private final UserRepository userRepository;

    public PushupController(PushupService pushupService, UserRepository userRepository) {
        this.pushupService = pushupService;
        this.userRepository = userRepository;
    }

    @GetMapping("/today")
    public ResponseEntity<EntryResponse> today(Principal principal) {
        return ResponseEntity.ok(pushupService.getToday(currentUser(principal)));
    }

    @PutMapping("/entries/{date}")
    public ResponseEntity<EntryResponse> upsertEntry(
            Principal principal,
            @PathVariable LocalDate date,
            @Valid @RequestBody EntryRequest request) {
        return ResponseEntity.ok(pushupService.upsertEntry(currentUser(principal), date, request.amount()));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardEntryResponse>> leaderboard() {
        return ResponseEntity.ok(pushupService.getLeaderboard());
    }

    @GetMapping("/users/{username}")
    public ResponseEntity<UserOverviewResponse> userOverview(@PathVariable String username) {
        return ResponseEntity.ok(pushupService.getUserOverview(username));
    }

    private User currentUser(Principal principal) {
        return userRepository.findByEmail(principal.getName()).orElseThrow();
    }
}
