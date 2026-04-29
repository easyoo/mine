package com.mine.safety.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mine.safety.dto.DepartmentPageQueryDTO;
import com.mine.safety.entity.Department;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testList() throws Exception {
        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPage() throws Exception {
        DepartmentPageQueryDTO dto = new DepartmentPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/departments/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithName() throws Exception {
        DepartmentPageQueryDTO dto = new DepartmentPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setName("安全");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/departments/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithCode() throws Exception {
        DepartmentPageQueryDTO dto = new DepartmentPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setCode("DEPT");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/departments/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById() throws Exception {
        mockMvc.perform(get("/api/departments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/departments/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdate() throws Exception {
        Department dept = new Department();
        dept.setName("更新后的部门");
        dept.setCode("DEPT_SAFETY");
        dept.setParentId(null);
        dept.setStatus(1);

        String json = objectMapper.writeValueAsString(dept);

        mockMvc.perform(put("/api/departments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateWithDuplicateCode() throws Exception {
        Department dept = new Department();
        dept.setName("更新后的部门");
        dept.setCode("DEPT_PRODUCTION");
        dept.setParentId(null);
        dept.setStatus(1);

        String json = objectMapper.writeValueAsString(dept);

        mockMvc.perform(put("/api/departments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateWithEmptyName() throws Exception {
        Department dept = new Department();
        dept.setName("");
        dept.setCode("DEPT_SAFETY");
        dept.setParentId(null);
        dept.setStatus(1);

        String json = objectMapper.writeValueAsString(dept);

        mockMvc.perform(put("/api/departments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/departments/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
