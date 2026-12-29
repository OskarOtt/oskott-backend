package com.oskott.oskottbackend.pushup;

public record LeaderboardEntryResponse(
        String username,
        String displayName,
        boolean completedToday,
        int todayAmount,
        int todayTarget,
        long total) {}
