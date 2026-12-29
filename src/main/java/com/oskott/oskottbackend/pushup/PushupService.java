package com.oskott.oskottbackend.pushup;

import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PushupService {

    private final PushupEntryRepository pushupEntryRepository;
    private final UserRepository userRepository;

    public PushupService(PushupEntryRepository pushupEntryRepository, UserRepository userRepository) {
        this.pushupEntryRepository = pushupEntryRepository;
        this.userRepository = userRepository;
    }

    public EntryResponse getToday(User user) {
        LocalDate today = LocalDate.now();
        int amount = pushupEntryRepository
                .findByUserAndEntryDate(user, today)
                .map(PushupEntry::getAmount)
                .orElse(0);
        return EntryResponse.of(today, amount);
    }

    @Transactional
    public EntryResponse upsertEntry(User user, LocalDate date, int amount) {
        if (date.isAfter(LocalDate.now())) {
            throw new InvalidEntryDateException();
        }
        if (amount < 0) {
            throw new InvalidEntryAmountException();
        }

        PushupEntry entry = pushupEntryRepository
                .findByUserAndEntryDate(user, date)
                .orElseGet(() -> new PushupEntry(user, date, amount));
        entry.setAmount(amount);
        pushupEntryRepository.save(entry);

        return EntryResponse.of(date, amount);
    }

    public List<LeaderboardEntryResponse> getLeaderboard() {
        LocalDate today = LocalDate.now();
        int todayTarget = PushupTarget.target(today);

        Map<Long, Long> totalsByUserId = new HashMap<>();
        for (PushupEntryRepository.UserTotal userTotal : pushupEntryRepository.findTotalsByUser()) {
            totalsByUserId.put(userTotal.getUserId(), userTotal.getTotal());
        }

        Map<Long, Integer> todayAmountByUserId = new HashMap<>();
        for (User user : userRepository.findAll()) {
            pushupEntryRepository
                    .findByUserAndEntryDate(user, today)
                    .ifPresent(entry -> todayAmountByUserId.put(user.getId(), entry.getAmount()));
        }

        return userRepository.findAll().stream()
                .map(user -> new LeaderboardEntryResponse(
                        user.getUsername(),
                        user.getDisplayName(),
                        todayAmountByUserId.getOrDefault(user.getId(), 0) >= todayTarget,
                        todayAmountByUserId.getOrDefault(user.getId(), 0),
                        todayTarget,
                        totalsByUserId.getOrDefault(user.getId(), 0L)))
                .sorted(Comparator.comparingLong(LeaderboardEntryResponse::total).reversed())
                .toList();
    }

    public UserOverviewResponse getUserOverview(String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException(username));

        List<EntryResponse> entries = pushupEntryRepository.findByUserOrderByEntryDateAsc(user).stream()
                .map(entry -> EntryResponse.of(entry.getEntryDate(), entry.getAmount()))
                .toList();

        long total = pushupEntryRepository.sumAmountByUser(user);

        return new UserOverviewResponse(user.getUsername(), user.getDisplayName(), user.getCreatedAt(), total, entries);
    }
}
