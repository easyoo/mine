package com.mine.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.dto.DepartmentPageQueryDTO;
import com.mine.safety.entity.Department;
import com.mine.safety.service.DepartmentService;
import com.mine.safety.service.biz.DepartmentBizService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DepartmentBizService departmentBizService;

    public DepartmentController(DepartmentService departmentService, DepartmentBizService departmentBizService) {
        this.departmentService = departmentService;
        this.departmentBizService = departmentBizService;
    }

    @GetMapping
    public ApiResponse<List<Department>> list() {
        return ApiResponse.ok(departmentService.list());
    }

    @PostMapping("/page")
    public ApiResponse<Page<Department>> page(@RequestBody DepartmentPageQueryDTO dto) {
        return ApiResponse.ok(departmentBizService.page(dto));
    }

    @GetMapping("/{id}")
    public ApiResponse<Department> get(@PathVariable Integer id) {
        return ApiResponse.ok(departmentService.getById(id));
    }

    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Department department) {
        return ApiResponse.ok(departmentBizService.create(department));
    }

    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Integer id, @RequestBody Department department) {
        return ApiResponse.ok(departmentBizService.update(id, department));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Integer id) {
        return ApiResponse.ok(departmentBizService.delete(id));
    }
}
