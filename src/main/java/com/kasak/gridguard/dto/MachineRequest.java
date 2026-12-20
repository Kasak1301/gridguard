package com.kasak.gridguard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MachineRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "motor|transformer", message = "must be motor or transformer") String type,
        String location) {}