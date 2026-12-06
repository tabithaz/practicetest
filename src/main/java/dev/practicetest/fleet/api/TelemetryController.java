package dev.practicetest.fleet.api;

import dev.practicetest.fleet.model.FleetSummary;
import dev.practicetest.fleet.model.IngestResult;
import dev.practicetest.fleet.model.TelemetryMessage;
import dev.practicetest.fleet.model.VehicleState;
import dev.practicetest.fleet.service.FleetService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TelemetryController {
    private final FleetService service;

    public TelemetryController(FleetService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/telemetry")
    public IngestResult ingest(@RequestBody TelemetryMessage message) {
        // TODO: Reject invalid payloads with HTTP 400.
        return service.ingest(message);
    }

    @GetMapping("/vehicles")
    public List<VehicleState> vehicles() {
        return service.listVehicles();
    }

    @GetMapping("/vehicles/{vehicleId}")
    public ResponseEntity<VehicleState> vehicle(@PathVariable String vehicleId) {
        return ResponseEntity.of(service.getVehicle(vehicleId));
    }

    @GetMapping("/fleet/summary")
    public FleetSummary summary() {
        return service.summary();
    }
}
