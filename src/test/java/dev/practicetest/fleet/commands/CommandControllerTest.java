package dev.practicetest.fleet.commands;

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
class CommandControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void createsACommandAndReturnsItsState() throws Exception {
        mvc.perform(post("/api/commands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"vehicleId":"api-unit-1","commandId":"api-cmd-1",
                             "payload":"RETURN_HOME","priority":5}
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("QUEUED"));
    }

    @Test
    void rejectsMissingPriority() throws Exception {
        mvc.perform(post("/api/commands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"vehicleId":"api-unit-2","commandId":"api-cmd-2",
                             "payload":"RETURN_HOME"}
                            """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsBlankVehicleId() throws Exception {
        mvc.perform(post("/api/commands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"vehicleId":" ","commandId":"api-cmd-3",
                             "payload":"RETURN_HOME","priority":3}
                            """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsPriorityAboveTen() throws Exception {
        mvc.perform(post("/api/commands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"vehicleId":"api-unit-4","commandId":"api-cmd-4",
                             "payload":"RETURN_HOME","priority":11}
                            """))
                .andExpect(status().isBadRequest());
    }
}
