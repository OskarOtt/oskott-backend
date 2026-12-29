package com.oskott.oskottbackend.pushup;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EntryRequest(@NotNull @Min(0) Integer amount) {}
