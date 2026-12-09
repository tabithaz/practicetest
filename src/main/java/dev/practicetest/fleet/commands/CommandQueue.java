package dev.practicetest.fleet.commands;

import java.time.Clock;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * TODO: Build a thread-safe in-memory queue.
 * Requirements are in EXERCISE_2.md. Choose your own data structures.
 *
 * Keep the public methods below so starter tests and controller can use them.
 * You may introduce helper methods and types.
 */
@Service
public class CommandQueue {
    private final Clock clock;

    public CommandQueue(Clock clock) {
        this.clock = clock;
    }

    /** Return the command and whether it was newly created. */
    public EnqueueResult enqueue(CommandRequest request) {
        // TODO: deduplicate IDs atomically; detect conflicts; preserve insertion order.
        throw new UnsupportedOperationException("Implement enqueue");
    }

    /** Mark next command IN_FLIGHT; repeat polls return the same unacked item. */
    public Optional<CommandSnapshot> next(String vehicleId) {
        // TODO: highest priority, then oldest insertion, one in flight per vehicle.
        throw new UnsupportedOperationException("Implement next");
    }

    /** Acknowledge a command. Unknown IDs and wrong states are distinct errors. */
    public Optional<CommandSnapshot> acknowledge(String commandId) {
        // TODO: transition IN_FLIGHT -> ACKED, idempotent repeated ACK.
        throw new UnsupportedOperationException("Implement acknowledge");
    }

    public Optional<CommandSnapshot> find(String commandId) {
        // TODO: retrieve by ID.
        throw new UnsupportedOperationException("Implement find");
    }

    public record EnqueueResult(CommandSnapshot command, boolean created) {}

    /** Use your own exception approach if preferred; map conflicts to HTTP 409. */
    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }
}
