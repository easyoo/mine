package com.mine.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.dto.AreaPageQueryDTO;
import com.mine.safety.entity.Area;
import com.mine.safety.service.AreaService;
import com.mine.safety.service.biz.AreaBizService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/areas")
public class AreaController {

    private final AreaService areaService;
    private final AreaBizService areaBizService;

    public AreaController(AreaService areaService, AreaBizService areaBizService) {
        this.areaService = areaService;
        this.areaBizService = areaBizService;
    }

    @GetMapping
    public ApiResponse<List<Area>> list() {
        return ApiResponse.ok(areaService.list());
    }

    @PostMapping("/page")
    public ApiResponse<Page<Area>> page(@RequestBody AreaPageQueryDTO dto) {
        return ApiResponse.ok(areaBizService.page(dto));
    }

    @GetMapping("/{id}")
    public ApiResponse<Area> get(@PathVariable Integer id) {
        return ApiResponse.ok(areaService.getById(id));
    }

    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Area area) {
        return ApiResponse.ok(areaBizService.create(area));
    }

    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Integer id, @RequestBody Area area) {
        return ApiResponse.ok(areaBizService.update(id, area));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Integer id) {
        return ApiResponse.ok(areaBizService.delete(id));
    }
}
