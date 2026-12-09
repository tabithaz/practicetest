package dev.practicetest.fleet.commands;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** TODO: Replace stub endpoints with calls to CommandQueue. */
@RestController
@RequestMapping("/api/commands")
public class CommandController {
    private final CommandQueue queue;

    public CommandController(CommandQueue queue) {
        this.queue = queue;
    }

    @PostMapping
    public ResponseEntity<?> enqueue(@RequestBody CommandRequest request) {
        // TODO: validate, call queue, 201 if created, 200 if same-ID retry, 409 conflict.
        return ResponseEntity.status(501).build();
    }

    @GetMapping("/next/{vehicleId}")
    public ResponseEntity<?> next(@PathVariable String vehicleId) {
        // TODO: 200 with command or 204 when empty.
        return ResponseEntity.status(501).build();
    }

    @PostMapping("/{commandId}/ack")
    public ResponseEntity<?> acknowledge(@PathVariable String commandId) {
        // TODO: 200 when acked or already acked; 409 if queued; 404 if unknown.
        return ResponseEntity.status(501).build();
    }

    @GetMapping("/{commandId}")
    public ResponseEntity<?> find(@PathVariable String commandId) {
        // TODO: 200 if found, 404 if unknown.
        return ResponseEntity.status(501).build();
    }
}
