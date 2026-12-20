package com.kasak.gridguard.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;

public record ReadingRequest(
        @NotNull @PositiveOrZero Double vibration,
        @NotNull @PositiveOrZero Double current,
        @NotNull Double temperature,
        Instant recordedAt) {}