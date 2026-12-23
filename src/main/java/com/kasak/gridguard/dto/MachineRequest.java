package com.kasak.gridguard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record MachineRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "motor|transformer", message = "must be motor or transformer") String type,
        String location,
        @Positive Double ratedCurrent) {}