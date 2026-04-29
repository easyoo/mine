package com.mine.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.dto.ViolationEventPageQueryDTO;
import com.mine.safety.entity.ViolationEvent;
import com.mine.safety.service.ViolationEventService;
import com.mine.safety.service.biz.ViolationEventBizService;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/violation-events")
public class ViolationEventController {

    private final ViolationEventService violationEventService;
    private final ViolationEventBizService violationEventBizService;

    public ViolationEventController(ViolationEventService violationEventService, ViolationEventBizService violationEventBizService) {
        this.violationEventService = violationEventService;
        this.violationEventBizService = violationEventBizService;
    }

    @GetMapping
    public ApiResponse<List<ViolationEvent>> list() {
        return ApiResponse.ok(violationEventService.list());
    }

    @PostMapping("/page")
    public ApiResponse<Page<ViolationEvent>> page(@RequestBody ViolationEventPageQueryDTO dto) {
        return ApiResponse.ok(violationEventBizService.page(dto));
    }

    @GetMapping("/{id}")
    public ApiResponse<ViolationEvent> get(@PathVariable Integer id) {
        return ApiResponse.ok(violationEventService.getById(id));
    }

    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody ViolationEvent event, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null) {
            event.setEmployeeId(userId.intValue());
        }
        return ApiResponse.ok(violationEventBizService.create(event));
    }

    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Integer id, @RequestBody ViolationEvent event, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null) {
            event.setEmployeeId(userId.intValue());
        }
        return ApiResponse.ok(violationEventBizService.update(id, event));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Integer id) {
        return ApiResponse.ok(violationEventBizService.delete(id));
    }
}
