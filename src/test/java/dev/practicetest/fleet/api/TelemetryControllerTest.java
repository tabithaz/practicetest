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
    @Test
    void validThenOlderAndInvalidMessagesPreserveState() throws Exception {
        String body = """
                {"vehicleId":"api-order","sequence":42,
                 "observedAt":"2026-12-11T18:00:00Z",
                 "latitude":34,"longitude":-118,"batteryPct":80}
                """;
        mvc.perform(post("/api/telemetry").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accepted").value(true));
        mvc.perform(post("/api/telemetry").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("42", "41")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accepted").value(false))
                .andExpect(jsonPath("$.latestSequence").value(42));
        mvc.perform(post("/api/telemetry").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("42", "43").replace("80}", "101}")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/vehicles/api-order"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.sequence").value(42));
    }

    @Test
    void rejectsMissingNumericFields() throws Exception {
        mvc.perform(post("/api/telemetry").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"vehicleId":"missing-numeric","observedAt":"2026-12-11T18:00:00Z"}
                    """))
                .andExpect(status().isBadRequest());
    }
}
