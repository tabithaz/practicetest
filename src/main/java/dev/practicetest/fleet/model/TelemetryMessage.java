package dev.practicetest.fleet.model;

import java.time.Instant;

// TODO: Add Jakarta Bean Validation annotations to the fields.
// TODO: Ensure the controller actually triggers validation.
public record TelemetryMessage(
        String vehicleId,
        long sequence,
        Instant observedAt,
        double latitude,
        double longitude,
        int batteryPct
) {}
