package com.mine.safety.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mine.safety.dto.CameraPageQueryDTO;
import com.mine.safety.entity.Camera;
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
class CameraControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testList() throws Exception {
        mockMvc.perform(get("/api/cameras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPage() throws Exception {
        CameraPageQueryDTO dto = new CameraPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/cameras/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithDeviceId() throws Exception {
        CameraPageQueryDTO dto = new CameraPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setDeviceId(1);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/cameras/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testPageWithCodec() throws Exception {
        CameraPageQueryDTO dto = new CameraPageQueryDTO();
        dto.setPageNo(1);
        dto.setPageSize(10);
        dto.setCodec("H264");

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/api/cameras/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById() throws Exception {
        mockMvc.perform(get("/api/cameras/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/cameras/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdate() throws Exception {
        Camera camera = new Camera();
        camera.setRtspUrl("rtsp://192.168.1.101:554/stream");
        camera.setChannelNo(1);
        camera.setCodec("H265");
        camera.setRtspUsername("admin");
        camera.setRtspPassword("admin123");
        camera.setDeviceId(1);

        String json = objectMapper.writeValueAsString(camera);

        mockMvc.perform(put("/api/cameras/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateWithEmptyRtspUrl() throws Exception {
        Camera camera = new Camera();
        camera.setRtspUrl("");
        camera.setChannelNo(1);
        camera.setCodec("H264");
        camera.setRtspUsername("admin");
        camera.setRtspPassword("admin123");
        camera.setDeviceId(1);

        String json = objectMapper.writeValueAsString(camera);

        mockMvc.perform(put("/api/cameras/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/cameras/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
