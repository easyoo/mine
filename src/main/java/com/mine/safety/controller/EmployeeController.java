package com.mine.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.dto.EmployeePageQueryDTO;
import com.mine.safety.entity.Employee;
import com.mine.safety.service.EmployeeService;
import com.mine.safety.service.biz.EmployeeBizService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeBizService employeeBizService;

    public EmployeeController(EmployeeService employeeService, EmployeeBizService employeeBizService) {
        this.employeeService = employeeService;
        this.employeeBizService = employeeBizService;
    }

    @GetMapping
    public ApiResponse<List<Employee>> list() {
        return ApiResponse.ok(employeeService.list());
    }

    @PostMapping("/page")
    public ApiResponse<Page<Employee>> page(@RequestBody EmployeePageQueryDTO dto) {
        return ApiResponse.ok(employeeBizService.page(dto));
    }

    @GetMapping("/{id}")
    public ApiResponse<Employee> get(@PathVariable Integer id) {
        return ApiResponse.ok(employeeService.getById(id));
    }

    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Employee employee) {
        return ApiResponse.ok(employeeBizService.create(employee));
    }

    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Integer id, @RequestBody Employee employee) {
        return ApiResponse.ok(employeeBizService.update(id, employee));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Integer id) {
        return ApiResponse.ok(employeeBizService.delete(id));
    }
}
