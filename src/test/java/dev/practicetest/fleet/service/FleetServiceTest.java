package dev.practicetest.fleet.service;

import static org.junit.jupiter.api.Assertions.*;
import dev.practicetest.fleet.model.IngestResult;
import dev.practicetest.fleet.model.TelemetryMessage;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class FleetServiceTest {
    private static final Instant START = Instant.parse("2026-12-11T18:00:00Z");

    private TelemetryMessage message(String id, long sequence) {
        return new TelemetryMessage(id, sequence, START, 34.0, -118.0, 80);
    }

    @Test
    void acceptsFirstMessage() {
        FleetService service = new FleetService(Clock.fixed(START, ZoneOffset.UTC));
        IngestResult result = service.ingest(message("unit-a", 10));
        assertTrue(result.accepted());
        assertEquals(10, service.getVehicle("unit-a").orElseThrow().sequence());
    }

    @Test
    void duplicateDoesNotAdvanceReceiptTimeOrOverwrite() {
        MutableClock clock = new MutableClock(START);
        FleetService service = new FleetService(clock);
        service.ingest(message("unit-a", 10));
        clock.advanceSeconds(25);
        IngestResult result = service.ingest(message("unit-a", 10));
        assertFalse(result.accepted());
        assertEquals("duplicate_or_out_of_order", result.reason());
        assertEquals(START, service.getVehicle("unit-a").orElseThrow().lastReceivedAt());
        assertEquals(10, result.latestSequence());
    }

    @Test
    void olderMessageCannotOverwriteNewerState() {
        FleetService service = new FleetService(Clock.fixed(START, ZoneOffset.UTC));
        service.ingest(message("unit-a", 20));
        service.ingest(message("unit-a", 22));
        assertFalse(service.ingest(message("unit-a", 21)).accepted());
        assertEquals(22, service.getVehicle("unit-a").orElseThrow().sequence());
    }

    @Test
    void sequenceIsPerVehicle() {
        FleetService service = new FleetService(Clock.fixed(START, ZoneOffset.UTC));
        service.ingest(message("unit-a", 500));
        assertTrue(service.ingest(message("unit-b", 1)).accepted());
        assertEquals(2, service.listVehicles().size());
    }

    @Test
    void summaryUsesReceiptTimeAndPreservesStaleVehicles() {
        MutableClock clock = new MutableClock(START);
        FleetService service = new FleetService(clock);
        service.ingest(message("unit-a", 1));
        clock.advanceSeconds(20);
        service.ingest(message("unit-b", 1));
        assertEquals(2, service.summary().online());
        clock.advanceSeconds(11);
        assertEquals(1, service.summary().online());
        assertEquals(1, service.summary().stale());
        assertEquals(2, service.summary().total());
    }

    @Test
    void concurrentUpdatesNeverRegressSequence() throws Exception {
        FleetService service = new FleetService(Clock.fixed(START, ZoneOffset.UTC));
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch ready = new CountDownLatch(8);
        CountDownLatch go = new CountDownLatch(1);
        try {
            for (int i = 0; i < 8; i++) {
                final int index = i;
                pool.submit(() -> {
                    ready.countDown();
                    go.await();
                    for (int j = 0; j < 200; j++) {
                        service.ingest(message("unit-a", index * 200L + j));
                    }
                    return null;
                });
            }
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            go.countDown();
            pool.shutdown();
            assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
            assertEquals(1599, service.getVehicle("unit-a").orElseThrow().sequence());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void staleBoundaryAndDuplicateDoNotRefresh() {
        MutableClock clock = new MutableClock(START);
        FleetService service = new FleetService(clock);
        service.ingest(message("unit-a", 10));
        clock.advanceSeconds(30);
        assertEquals(1, service.summary().online());
        clock.advanceSeconds(1);
        assertFalse(service.ingest(message("unit-a", 10)).accepted());
        assertEquals(1, service.summary().stale());
        service.ingest(message("unit-a", 11));
        assertEquals(1, service.summary().online());
    }

    @Test
    void emptyFleetHasZeroCounts() {
        FleetService service = new FleetService(Clock.fixed(START, ZoneOffset.UTC));
        assertEquals(new dev.practicetest.fleet.model.FleetSummary(0, 0, 0), service.summary());
    }

    static class MutableClock extends Clock {
        private final AtomicReference<Instant> now;
        MutableClock(Instant start) { now = new AtomicReference<>(start); }
        void advanceSeconds(long seconds) { now.updateAndGet(t -> t.plusSeconds(seconds)); }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now.get(); }
    }
}
