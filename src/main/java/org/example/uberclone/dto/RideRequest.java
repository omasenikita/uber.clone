package org.example.uberclone.dto;

import jakarta.validation.constraints.*;

public record RideRequest(
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double pickupLat,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double pickupLng,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double dropLat,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double dropLng) {}