package com.mine.safety.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mine.safety.dto.DevicePageQueryDTO;
import com.mine.safety.entity.Device;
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
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testList() throws Exception {
        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPage() throws Exception {
        DevicePageQueryDTO dto = new DevicePageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/devices/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithName() throws Exception {
        DevicePageQueryDTO dto = new DevicePageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setName("摄像头");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/devices/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithDeviceType() throws Exception {
        DevicePageQueryDTO dto = new DevicePageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setDeviceType("摄像头");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/devices/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById() throws Exception {
        mockMvc.perform(get("/api/devices/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/devices/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdate() throws Exception {
        Device device = new Device();
        device.setSn("SN001");
        device.setName("更新后的设备");
        device.setDeviceType("摄像头");
        device.setAreaId(1);
        device.setInstallLocation("主井口东侧");
        device.setOnlineStatus(1);

        String json = objectMapper.writeValueAsString(device);

        mockMvc.perform(put("/api/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateWithDuplicateSn() throws Exception {
        Device device = new Device();
        device.setSn("SN002");
        device.setName("更新后的设备");
        device.setDeviceType("摄像头");
        device.setAreaId(1);
        device.setInstallLocation("主井口东侧");
        device.setOnlineStatus(1);

        String json = objectMapper.writeValueAsString(device);

        mockMvc.perform(put("/api/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateWithEmptySn() throws Exception {
        Device device = new Device();
        device.setSn("");
        device.setName("更新后的设备");
        device.setDeviceType("摄像头");
        device.setAreaId(1);
        device.setInstallLocation("主井口东侧");
        device.setOnlineStatus(1);

        String json = objectMapper.writeValueAsString(device);

        mockMvc.perform(put("/api/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/devices/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
