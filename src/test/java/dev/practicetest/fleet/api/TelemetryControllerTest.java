package dev.practicetest.fleet.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TelemetryControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void healthEndpointWorks() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void unknownVehicleReturns404() throws Exception {
        mvc.perform(get("/api/vehicles/does-not-exist"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidBattery() throws Exception {
        mvc.perform(post("/api/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vehicleId":"invalid-battery","sequence":1,
                                "observedAt":"2026-12-11T18:00:00Z",
                                "latitude":34,"longitude":-118,"batteryPct":120}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsBlankVehicleId() throws Exception {
        mvc.perform(post("/api/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vehicleId":"  ","sequence":1,
                                "observedAt":"2026-12-11T18:00:00Z",
                                "latitude":34,"longitude":-118,"batteryPct":80}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMissingObservedAt() throws Exception {
        mvc.perform(post("/api/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vehicleId":"no-time","sequence":1,
                                "latitude":34,"longitude":-118,"batteryPct":80}
                                """))
                .andExpect(status().isBadRequest());
    }
}
