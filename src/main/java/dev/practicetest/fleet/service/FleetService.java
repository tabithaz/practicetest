package dev.practicetest.fleet.service;

import dev.practicetest.fleet.model.FleetSummary;
import dev.practicetest.fleet.model.IngestResult;
import dev.practicetest.fleet.model.TelemetryMessage;
import dev.practicetest.fleet.model.VehicleState;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class FleetService {
    private final ConcurrentHashMap<String, VehicleState> latest = new ConcurrentHashMap<>();
    private final Clock clock;

    public FleetService(Clock clock) {
        this.clock = clock;
    }

    public IngestResult ingest(TelemetryMessage message) {
        Instant now = clock.instant();
        VehicleState incoming = new VehicleState(
                message.vehicleId(), message.sequence(), message.observedAt(), now,
                message.latitude(), message.longitude(), message.batteryPct());

        // BUG: A delayed/duplicate message overwrites newer state.
        // BUG: Concurrent read-then-write logic would also be unsafe.
        // TODO: Make comparison + update atomic per vehicle.
        latest.put(message.vehicleId(), incoming);
        return new IngestResult(true, "accepted", incoming.sequence());
    }

    public Optional<VehicleState> getVehicle(String vehicleId) {
        return Optional.ofNullable(latest.get(vehicleId));
    }

    public List<VehicleState> listVehicles() {
        return List.copyOf(latest.values());
    }

    public FleetSummary summary() {
        // TODO: Compute counts with server receipt time and a 30-second threshold.
        return new FleetSummary(latest.size(), 0, 0);
    }
}
