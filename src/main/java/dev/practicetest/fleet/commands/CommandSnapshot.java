package dev.practicetest.fleet.commands;

import java.time.Instant;

/** API-facing immutable representation of a command. */
public record CommandSnapshot(
        String vehicleId,
        String commandId,
        String payload,
        int priority,
        CommandStatus status,
        Instant createdAt
) {}
