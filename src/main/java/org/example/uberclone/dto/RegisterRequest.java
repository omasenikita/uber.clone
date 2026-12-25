package org.example.uberclone.dto;

import jakarta.validation.constraints.*;
import org.example.uberclone.enums.Role;

public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "\\d{10}", message = "Mobile must be 10 digits") String mobile,
        @NotBlank @Size(min = 8) String password,
        @NotNull Role role,
        String vehicleNo   // drivers only
) {}