package dev.practicetest.fleet.commands;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class CommandQueueTest {
    private final CommandQueue queue = new CommandQueue(
            Clock.fixed(Instant.parse("2026-12-11T18:00:00Z"), ZoneOffset.UTC));

    private CommandRequest command(String id, String vehicle, int priority) {
        return new CommandRequest(vehicle, id, "RETURN_HOME", priority);
    }

    @Test
    void newCommandStartsQueuedAndCanBeRead() {
        var result = queue.enqueue(command("cmd-a", "unit-1", 2));
        assertTrue(result.created());
        assertEquals(CommandStatus.QUEUED, result.command().status());
        assertEquals("cmd-a", queue.find("cmd-a").orElseThrow().commandId());
    }

    @Test
    void identicalRetryDoesNotDuplicate() {
        assertTrue(queue.enqueue(command("cmd-a", "unit-1", 2)).created());
        assertFalse(queue.enqueue(command("cmd-a", "unit-1", 2)).created());
        assertEquals("cmd-a", queue.next("unit-1").orElseThrow().commandId());
    }

    @Test
    void conflictingRetryIsRejected() {
        queue.enqueue(command("cmd-a", "unit-1", 2));
        assertThrows(CommandQueue.ConflictException.class,
                () -> queue.enqueue(command("cmd-a", "unit-1", 9)));
    }

    @Test
    void highestPriorityThenOldestCommandWins() {
        queue.enqueue(command("cmd-low", "unit-1", 1));
        queue.enqueue(command("cmd-high-old", "unit-1", 9));
        queue.enqueue(command("cmd-high-new", "unit-1", 9));
        assertEquals("cmd-high-old", queue.next("unit-1").orElseThrow().commandId());
        queue.acknowledge("cmd-high-old");
        assertEquals("cmd-high-new", queue.next("unit-1").orElseThrow().commandId());
        queue.acknowledge("cmd-high-new");
        assertEquals("cmd-low", queue.next("unit-1").orElseThrow().commandId());
    }

    @Test
    void pollingTwiceDoesNotDispatchTwoCommands() {
        queue.enqueue(command("cmd-a", "unit-1", 1));
        queue.enqueue(command("cmd-b", "unit-1", 2));
        var first = queue.next("unit-1").orElseThrow();
        var second = queue.next("unit-1").orElseThrow();
        assertEquals("cmd-b", first.commandId());
        assertEquals(first.commandId(), second.commandId());
        assertEquals(CommandStatus.IN_FLIGHT, second.status());
    }

    @Test
    void acknowledgementIsIdempotent() {
        queue.enqueue(command("cmd-a", "unit-1", 1));
        assertEquals(CommandStatus.IN_FLIGHT, queue.next("unit-1").orElseThrow().status());
        assertEquals(CommandStatus.ACKED, queue.acknowledge("cmd-a").orElseThrow().status());
        assertEquals(CommandStatus.ACKED, queue.acknowledge("cmd-a").orElseThrow().status());
        assertTrue(queue.next("unit-1").isEmpty());
    }

    @Test
    void vehiclesAreIndependent() {
        queue.enqueue(command("cmd-a", "unit-1", 1));
        queue.enqueue(command("cmd-b", "unit-2", 1));
        assertEquals("cmd-a", queue.next("unit-1").orElseThrow().commandId());
        assertEquals("cmd-b", queue.next("unit-2").orElseThrow().commandId());
    }

    @Test
    void queuedCommandCannotBeAcknowledgedEarly() {
        queue.enqueue(command("cmd-a", "unit-1", 1));
        assertThrows(CommandQueue.ConflictException.class,
                () -> queue.acknowledge("cmd-a"));
    }
}
