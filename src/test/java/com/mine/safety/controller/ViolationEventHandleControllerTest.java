package com.mine.safety.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mine.safety.dto.ViolationEventHandlePageQueryDTO;
import com.mine.safety.entity.ViolationEventHandle;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ViolationEventHandleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testListByEventId() throws Exception {
        mockMvc.perform(get("/api/violation-event-handles")
                        .param("eventId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPage() throws Exception {
        ViolationEventHandlePageQueryDTO dto = new ViolationEventHandlePageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/violation-event-handles/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithEventId() throws Exception {
        ViolationEventHandlePageQueryDTO dto = new ViolationEventHandlePageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setEventId(1);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/violation-event-handles/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById() throws Exception {
        mockMvc.perform(get("/api/violation-event-handles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/violation-event-handles/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdate() throws Exception {
        ViolationEventHandle handle = new ViolationEventHandle();
        handle.setEventId(1);
        handle.setHandlerEmployeeId(1);
        handle.setAction("已整改");
        handle.setRemark("已完成整改");

        String json = objectMapper.writeValueAsString(handle);

        mockMvc.perform(put("/api/violation-event-handles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateWithEmptyAction() throws Exception {
        ViolationEventHandle handle = new ViolationEventHandle();
        handle.setEventId(1);
        handle.setHandlerEmployeeId(1);
        handle.setAction("");
        handle.setRemark("已完成整改");

        String json = objectMapper.writeValueAsString(handle);

        mockMvc.perform(put("/api/violation-event-handles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/violation-event-handles/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
