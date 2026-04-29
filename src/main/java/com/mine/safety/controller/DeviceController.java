package com.mine.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.dto.DevicePageQueryDTO;
import com.mine.safety.entity.Device;
import com.mine.safety.service.DeviceService;
import com.mine.safety.service.biz.DeviceBizService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceBizService deviceBizService;

    public DeviceController(DeviceService deviceService, DeviceBizService deviceBizService) {
        this.deviceService = deviceService;
        this.deviceBizService = deviceBizService;
    }

    @GetMapping
    public ApiResponse<List<Device>> list() {
        return ApiResponse.ok(deviceService.list());
    }

    @PostMapping("/page")
    public ApiResponse<Page<Device>> page(@RequestBody DevicePageQueryDTO dto) {
        return ApiResponse.ok(deviceBizService.page(dto));
    }

    @GetMapping("/{id}")
    public ApiResponse<Device> get(@PathVariable Integer id) {
        return ApiResponse.ok(deviceService.getById(id));
    }

    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Device device) {
        return ApiResponse.ok(deviceBizService.create(device));
    }

    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Integer id, @RequestBody Device device) {
        return ApiResponse.ok(deviceBizService.update(id, device));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Integer id) {
        return ApiResponse.ok(deviceBizService.delete(id));
    }
}
