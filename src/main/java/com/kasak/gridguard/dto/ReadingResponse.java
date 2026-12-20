package com.kasak.gridguard.dto;

import java.time.Instant;

public record ReadingResponse(Long id, Instant recordedAt, double vibration,
                              double current, double temperature) {}