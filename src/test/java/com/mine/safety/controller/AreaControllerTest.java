package com.mine.safety.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mine.safety.dto.AreaPageQueryDTO;
import com.mine.safety.entity.Area;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AreaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testList() throws Exception {
        mockMvc.perform(get("/api/areas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPage() throws Exception {
        AreaPageQueryDTO dto = new AreaPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/areas/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithName() throws Exception {
        AreaPageQueryDTO dto = new AreaPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setName("井");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/areas/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithAreaType() throws Exception {
        AreaPageQueryDTO dto = new AreaPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setAreaType("生产区");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/areas/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById() throws Exception {
        mockMvc.perform(get("/api/areas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/areas/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdate() throws Exception {
        Area area = new Area();
        area.setName("更新后的区域");
        area.setCode("AREA_MAIN_WELL");
        area.setParentId(null);
        area.setAreaType("生产区");
        area.setRiskLevel(2);
        area.setStatus(1);

        String json = objectMapper.writeValueAsString(area);

        mockMvc.perform(put("/api/areas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateWithDuplicateCode() throws Exception {
        Area area = new Area();
        area.setName("更新后的区域");
        area.setCode("AREA_AUX_WELL");
        area.setParentId(null);
        area.setAreaType("生产区");
        area.setRiskLevel(2);
        area.setStatus(1);

        String json = objectMapper.writeValueAsString(area);

        mockMvc.perform(put("/api/areas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateWithEmptyName() throws Exception {
        Area area = new Area();
        area.setName("");
        area.setCode("AREA_MAIN_WELL");
        area.setParentId(null);
        area.setAreaType("生产区");
        area.setRiskLevel(2);
        area.setStatus(1);

        String json = objectMapper.writeValueAsString(area);

        mockMvc.perform(put("/api/areas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/areas/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
