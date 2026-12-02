package com.yastikalti.core;

import com.yastikalti.core.autoconfigure.YastikaltiCoreProperties;
import com.yastikalti.core.web.advice.GlobalExceptionHandler;
import com.yastikalti.core.web.advice.JpaExceptionHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExceptionHandlerWebTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        YastikaltiCoreProperties properties = new YastikaltiCoreProperties();
        properties.setCorrelationIdMdcKey("customCorrId");
        MDC.put("customCorrId", "corr-test-1");

        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new JpaExceptionHandler(properties), new GlobalExceptionHandler(properties))
                .build();
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void returns400WhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/test/payload")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("CORE_400"))
                .andExpect(jsonPath("$.correlationId").value("corr-test-1"));
    }

    @Test
    void returns409WhenOptimisticLockingFails() throws Exception {
        mockMvc.perform(get("/test/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("CORE_409"))
                .andExpect(jsonPath("$.correlationId").value("corr-test-1"));
    }

    @RestController
    static class TestController {

        @PostMapping("/test/payload")
        String accept(@RequestBody SamplePayload payload) {
            return payload.name();
        }

        @GetMapping("/test/conflict")
        String conflict() {
            throw new ObjectOptimisticLockingFailureException("Order", "123");
        }
    }

    record SamplePayload(String name) {
    }
}
