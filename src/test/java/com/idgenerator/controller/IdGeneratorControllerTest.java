package com.idgenerator.controller;

import com.idgenerator.generator.SnowflakeIdGenerator;
import com.idgenerator.service.IdGeneratorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for IdGeneratorController.
 */
@WebMvcTest(IdGeneratorController.class)
class IdGeneratorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public SnowflakeIdGenerator snowflakeIdGenerator() {
            return new SnowflakeIdGenerator(1, 1);
        }

        @Bean
        public IdGeneratorService idGeneratorService(SnowflakeIdGenerator generator) {
            return new IdGeneratorService(generator);
        }
    }

    @Test
    @DisplayName("GET /api/v1/ids should return single ID")
    void shouldReturnSingleId() throws Exception {
        mockMvc.perform(get("/api/v1/ids"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.idString").isString())
            .andExpect(jsonPath("$.generatedAt").isString());
    }

    @Test
    @DisplayName("GET /api/v1/ids/batch should return batch of IDs")
    void shouldReturnBatchOfIds() throws Exception {
        int count = 50;

        mockMvc.perform(get("/api/v1/ids/batch")
                .param("count", String.valueOf(count)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ids", hasSize(count)))
            .andExpect(jsonPath("$.idStrings", hasSize(count)))
            .andExpect(jsonPath("$.count").value(count))
            .andExpect(jsonPath("$.generatedAt").isString());
    }

    @Test
    @DisplayName("GET /api/v1/ids/batch with default count should return 10 IDs")
    void shouldReturnDefaultBatchSize() throws Exception {
        mockMvc.perform(get("/api/v1/ids/batch"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.count").value(10))
            .andExpect(jsonPath("$.ids", hasSize(10)));
    }

    @Test
    @DisplayName("GET /api/v1/ids/batch with invalid count should return error")
    void shouldReturnErrorForInvalidBatchCount() throws Exception {
        mockMvc.perform(get("/api/v1/ids/batch")
                .param("count", "0"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errorCode").value("INVALID_ARGUMENT"));

        mockMvc.perform(get("/api/v1/ids/batch")
                .param("count", "10001"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errorCode").value("INVALID_ARGUMENT"));
    }

    @Test
    @DisplayName("GET /api/v1/ids/{id}/parse should return parsed ID info")
    void shouldReturnParsedIdInfo() throws Exception {
        // First generate an ID
        String responseBody = mockMvc.perform(get("/api/v1/ids"))
            .andReturn()
            .getResponse()
            .getContentAsString();

        // Extract the ID from response (simple extraction)
        long id = Long.parseLong(
            responseBody.split("\"id\":")[1].split(",")[0].trim()
        );

        // Parse the ID
        mockMvc.perform(get("/api/v1/ids/{id}/parse", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.datacenterId").value(1))
            .andExpect(jsonPath("$.machineId").value(1))
            .andExpect(jsonPath("$.sequence").isNumber())
            .andExpect(jsonPath("$.timestamp").isString());
    }

    @Test
    @DisplayName("GET /api/v1/ids/info should return generator info")
    void shouldReturnGeneratorInfo() throws Exception {
        mockMvc.perform(get("/api/v1/ids/info"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datacenterId").value(1))
            .andExpect(jsonPath("$.machineId").value(1))
            .andExpect(jsonPath("$.maxSequencePerMs").value(4096))
            .andExpect(jsonPath("$.maxDatacenters").value(32))
            .andExpect(jsonPath("$.maxMachinesPerDatacenter").value(32))
            .andExpect(jsonPath("$.maxIdsPerSecond").value(4096000));
    }
}
