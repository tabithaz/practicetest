package dev.practicetest.fleet.model;

import java.time.Instant;
import jakarta.validation.constraints.*;

public record TelemetryMessage(
        @NotBlank String vehicleId,
        @NotNull @PositiveOrZero Long sequence,
        @NotNull Instant observedAt,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @NotNull @Min(0) @Max(100) Integer batteryPct
) {
    @AssertTrue(message = "Coordinates must be finite")
    public boolean isCoordinatesFinite() {
        return latitude != null && longitude != null
                && Double.isFinite(latitude) && Double.isFinite(longitude);
    }
}
