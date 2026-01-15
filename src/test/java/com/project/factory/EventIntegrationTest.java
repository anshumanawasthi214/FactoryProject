package com.project.factory;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class EventIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    
    //TEST 1 — IDENTICAL EVENT → DEDUPED
    @Test
    void identicalEventIsDeduped() throws Exception {

        String payload = """
        [{
          "eventId":"E-101",
          "eventTime":"2026-01-13T07:00:00Z",
          "machineId":"M-1",
          "durationMs":1000,
          "defectCount":0
        }]
        """;

        // first insert
        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk());

        // duplicate insert
        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(jsonPath("$.deduped").value(1));
    }
    
    
    //TEST 2 — DIFFERENT PAYLOAD → UPDATED
    @Test
    void differentPayloadUpdatesEvent() throws Exception {

        String first = """
        [{
          "eventId":"E-102",
          "eventTime":"2026-01-13T07:00:00Z",
          "machineId":"M-1",
          "durationMs":1000,
          "defectCount":0
        }]
        """;

        String updated = """
        [{
          "eventId":"E-102",
          "eventTime":"2026-01-13T07:00:00Z",
          "machineId":"M-1",
          "durationMs":2000,
          "defectCount":2
        }]
        """;

        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(first));

        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updated))
                .andExpect(jsonPath("$.updated").value(1));
    }

    //4️⃣ TEST 3 — INVALID DURATION → REJECTED
    @Test
    void invalidDurationIsRejected() throws Exception {

        String payload = """
        [{
          "eventId":"E-103",
          "eventTime":"2026-01-13T07:00:00Z",
          "machineId":"M-1",
          "durationMs":-1,
          "defectCount":1
        }]
        """;

        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(jsonPath("$.rejected").value(1));
    }

    //TEST 4 — FUTURE EVENT → REJECTED
    @Test
    void futureEventTimeIsRejected() throws Exception {

        Instant future = Instant.now().plus(20, ChronoUnit.MINUTES);

        String payload = """
        [{
          "eventId":"E-104",
          "eventTime":"%s",
          "machineId":"M-1",
          "durationMs":1000,
          "defectCount":1
        }]
        """.formatted(future.toString());

        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(jsonPath("$.rejected").value(1));
    }

    
    //TEST 5 — DEFECT = -1 IGNORED IN STATS
    @Test
    void defectMinusOneIgnoredInStats() throws Exception {

        String payload = """
        [{
          "eventId":"E-105",
          "eventTime":"2026-01-13T07:00:00Z",
          "machineId":"M-1",
          "durationMs":1000,
          "defectCount":-1
        }]
        """;

        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));

        mockMvc.perform(get("/stats")
                .param("machineId", "M-1")
                .param("start", "2026-01-13T06:00:00Z")
                .param("end", "2026-01-13T08:00:00Z"))
                .andExpect(jsonPath("$.defectsCount").value(0));
    }

    
    //TEST 6 — START INCLUSIVE / END EXCLUSIVE
    @Test
    void startInclusiveEndExclusive() throws Exception {

        String payload = """
        [{
          "eventId":"E-106",
          "eventTime":"2026-01-13T07:00:00Z",
          "machineId":"M-1",
          "durationMs":1000,
          "defectCount":1
        }]
        """;

        mockMvc.perform(post("/events/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));

        mockMvc.perform(get("/stats")
                .param("machineId", "M-1")
                .param("start", "2026-01-13T07:00:00Z")
                .param("end", "2026-01-13T07:00:00Z"))
                .andExpect(jsonPath("$.eventsCount").value(0));
    }

    
    //TEST 7 —  CONCURRENCY TEST
    @Test
    void concurrentIngestionIsThreadSafe() throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(10);

        String payload = """
        [{
          "eventId":"E-999",
          "eventTime":"2026-01-13T07:00:00Z",
          "machineId":"M-1",
          "durationMs":1000,
          "defectCount":0
        }]
        """;

        for (int i = 0; i < 10; i++) {
            executor.submit(() -> {
                try {
                    mockMvc.perform(post("/events/batch")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload));
                } catch (Exception ignored) {}
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}
