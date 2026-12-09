package dev.practicetest.fleet.commands;

/** Incoming request. Validate its fields at the API boundary. */
public record CommandRequest(
        String vehicleId,
        String commandId,
        String payload,
        Integer priority
) {}
