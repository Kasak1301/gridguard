package com.kasak.gridguard.dto;

import java.time.Instant;

public record AlertResponse(Long id, Long readingId, String severity,
                            String message, Instant createdAt) {}