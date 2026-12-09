package dev.practicetest.fleet.service;

import dev.practicetest.fleet.model.FleetSummary;
import dev.practicetest.fleet.model.IngestResult;
import dev.practicetest.fleet.model.TelemetryMessage;
import dev.practicetest.fleet.model.VehicleState;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicReference;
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
        AtomicReference<IngestResult> result = new AtomicReference<>();
        latest.compute(message.vehicleId(), (id, previous) -> {
            if (previous != null && message.sequence() <= previous.sequence()) {
                result.set(new IngestResult(false, "duplicate_or_out_of_order", previous.sequence()));
                return previous;
            }
            Instant received = previous != null && previous.lastReceivedAt().isAfter(now)
                    ? previous.lastReceivedAt() : now;
            VehicleState incoming = new VehicleState(id, message.sequence(),
                    message.observedAt(), received, message.latitude(),
                    message.longitude(), message.batteryPct());
            result.set(new IngestResult(true, "accepted", incoming.sequence()));
            return incoming;
        });
        return result.get();
    }

    public Optional<VehicleState> getVehicle(String vehicleId) {
        return Optional.ofNullable(latest.get(vehicleId));
    }

    public List<VehicleState> listVehicles() {
        return latest.values().stream()
                .sorted(Comparator.comparing(VehicleState::vehicleId)).toList();
    }

    public FleetSummary summary() {
        Instant cutoff = clock.instant().minusSeconds(30);
        List<VehicleState> snapshot = listVehicles();
        int online = (int) snapshot.stream()
                .filter(state -> !state.lastReceivedAt().isBefore(cutoff)).count();
        return new FleetSummary(snapshot.size(), online, snapshot.size() - online);
    }
}
