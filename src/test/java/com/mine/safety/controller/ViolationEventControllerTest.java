package com.mine.safety.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mine.safety.dto.ViolationEventPageQueryDTO;
import com.mine.safety.entity.ViolationEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ViolationEventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testList() throws Exception {
        mockMvc.perform(get("/api/violation-events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPage() throws Exception {
        ViolationEventPageQueryDTO dto = new ViolationEventPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/violation-events/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithEventType() throws Exception {
        ViolationEventPageQueryDTO dto = new ViolationEventPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setEventType("未戴安全帽");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/violation-events/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithStatus() throws Exception {
        ViolationEventPageQueryDTO dto = new ViolationEventPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setStatus(0);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/violation-events/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithEventLevel() throws Exception {
        ViolationEventPageQueryDTO dto = new ViolationEventPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setEventLevel(2);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/violation-events/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById() throws Exception {
        mockMvc.perform(get("/api/violation-events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/violation-events/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdate() throws Exception {
        ViolationEvent event = new ViolationEvent();
        event.setAreaId(1);
        event.setDeviceId(1);
        event.setCameraId(1);
        event.setEmployeeId(1);
        event.setEventType("未戴安全帽");
        event.setEventLevel(2);
        event.setConfidence(new BigDecimal("0.95"));
        event.setOccurTime(LocalDateTime.now());
        event.setStatus(1);

        String json = objectMapper.writeValueAsString(event);

        mockMvc.perform(put("/api/violation-events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateWithEmptyEventType() throws Exception {
        ViolationEvent event = new ViolationEvent();
        event.setAreaId(1);
        event.setDeviceId(1);
        event.setCameraId(1);
        event.setEmployeeId(1);
        event.setEventType("");
        event.setEventLevel(2);
        event.setConfidence(new BigDecimal("0.95"));
        event.setOccurTime(LocalDateTime.now());
        event.setStatus(1);

        String json = objectMapper.writeValueAsString(event);

        mockMvc.perform(put("/api/violation-events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/violation-events/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
