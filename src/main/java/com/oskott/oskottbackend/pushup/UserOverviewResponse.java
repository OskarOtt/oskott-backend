package com.oskott.oskottbackend.pushup;

import java.time.Instant;
import java.util.List;

public record UserOverviewResponse(
        String username, String displayName, Instant joinedAt, long total, List<EntryResponse> entries) {}
