package com.mine.safety.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.dto.ViolationEventHandlePageQueryDTO;
import com.mine.safety.entity.ViolationEventHandle;
import com.mine.safety.service.ViolationEventHandleService;
import com.mine.safety.service.biz.ViolationEventHandleBizService;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/violation-event-handles")
public class ViolationEventHandleController {

    private final ViolationEventHandleService handleService;
    private final ViolationEventHandleBizService handleBizService;

    public ViolationEventHandleController(ViolationEventHandleService handleService, ViolationEventHandleBizService handleBizService) {
        this.handleService = handleService;
        this.handleBizService = handleBizService;
    }

    @GetMapping
    public ApiResponse<List<ViolationEventHandle>> listByEventId(@RequestParam Integer eventId) {
        List<ViolationEventHandle> list = handleService.list(new LambdaQueryWrapper<ViolationEventHandle>()
                .eq(ViolationEventHandle::getEventId, eventId)
                .orderByAsc(ViolationEventHandle::getCreatedAt));
        return ApiResponse.ok(list);
    }

    @PostMapping("/page")
    public ApiResponse<Page<ViolationEventHandle>> page(@RequestBody ViolationEventHandlePageQueryDTO dto) {
        return ApiResponse.ok(handleBizService.page(dto));
    }

    @GetMapping("/{id}")
    public ApiResponse<ViolationEventHandle> get(@PathVariable Integer id) {
        return ApiResponse.ok(handleService.getById(id));
    }

    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody ViolationEventHandle handle, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null) {
            handle.setHandlerEmployeeId(userId.intValue());
        }
        return ApiResponse.ok(handleBizService.create(handle));
    }

    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Integer id, @RequestBody ViolationEventHandle handle, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null) {
            handle.setHandlerEmployeeId(userId.intValue());
        }
        return ApiResponse.ok(handleBizService.update(id, handle));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Integer id) {
        return ApiResponse.ok(handleBizService.delete(id));
    }
}
