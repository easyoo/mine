package com.mine.safety.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mine.safety.dto.EmployeePageQueryDTO;
import com.mine.safety.entity.Employee;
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
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testList() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPage() throws Exception {
        EmployeePageQueryDTO dto = new EmployeePageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/employees/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithName() throws Exception {
        EmployeePageQueryDTO dto = new EmployeePageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setName("张");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/employees/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithDepartmentId() throws Exception {
        EmployeePageQueryDTO dto = new EmployeePageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setDepartmentId(1);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/employees/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById() throws Exception {
        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/employees/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdate() throws Exception {
        Employee employee = new Employee();
        employee.setEmployeeCode("EMP001");
        employee.setName("更新后的员工");
        employee.setDepartmentId(1);
        employee.setPhone("13800000001");
        employee.setEmploymentStatus(1);

        String json = objectMapper.writeValueAsString(employee);

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateWithDuplicateCode() throws Exception {
        Employee employee = new Employee();
        employee.setEmployeeCode("EMP002");
        employee.setName("更新后的员工");
        employee.setDepartmentId(1);
        employee.setPhone("13800000001");
        employee.setEmploymentStatus(1);

        String json = objectMapper.writeValueAsString(employee);

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateWithEmptyCode() throws Exception {
        Employee employee = new Employee();
        employee.setEmployeeCode("");
        employee.setName("更新后的员工");
        employee.setDepartmentId(1);
        employee.setPhone("13800000001");
        employee.setEmploymentStatus(1);

        String json = objectMapper.writeValueAsString(employee);

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/employees/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
