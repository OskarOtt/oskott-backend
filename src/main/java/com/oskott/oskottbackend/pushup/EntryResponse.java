package com.oskott.oskottbackend.pushup;

import java.time.LocalDate;

public record EntryResponse(LocalDate date, int target, int amount, boolean completed) {

    public static EntryResponse of(LocalDate date, int amount) {
        int target = PushupTarget.target(date);
        return new EntryResponse(date, target, amount, amount >= target);
    }
}
