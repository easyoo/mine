package com.mine.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.dto.CameraPageQueryDTO;
import com.mine.safety.entity.Camera;
import com.mine.safety.service.CameraService;
import com.mine.safety.service.biz.CameraBizService;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cameras")
public class CameraController {

    private final CameraService cameraService;
    private final CameraBizService cameraBizService;

    public CameraController(CameraService cameraService, CameraBizService cameraBizService) {
        this.cameraService = cameraService;
        this.cameraBizService = cameraBizService;
    }

    @GetMapping
    public ApiResponse<List<Camera>> list() {
        return ApiResponse.ok(cameraService.list());
    }

    @PostMapping("/page")
    public ApiResponse<Page<Camera>> page(@RequestBody CameraPageQueryDTO dto) {
        return ApiResponse.ok(cameraBizService.page(dto));
    }

    @GetMapping("/{id}")
    public ApiResponse<Camera> get(@PathVariable Integer id) {
        return ApiResponse.ok(cameraService.getById(id));
    }

    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Camera camera) {
        return ApiResponse.ok(cameraBizService.create(camera));
    }

    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Integer id, @RequestBody Camera camera) {
        return ApiResponse.ok(cameraBizService.update(id, camera));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Integer id) {
        return ApiResponse.ok(cameraBizService.delete(id));
    }
}
