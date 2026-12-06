package dev.practicetest.fleet.model;

import java.time.Instant;

public record VehicleState(
        String vehicleId,
        long sequence,
        Instant observedAt,
        Instant lastReceivedAt,
        double latitude,
        double longitude,
        int batteryPct
) {}
