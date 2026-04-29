package com.mine.safety.service.biz.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.EmployeePageQueryDTO;
import com.mine.safety.entity.Department;
import com.mine.safety.entity.Employee;
import com.mine.safety.mapper.DepartmentMapper;
import com.mine.safety.service.EmployeeService;
import com.mine.safety.service.biz.EmployeeBizService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class EmployeeBizServiceImpl implements EmployeeBizService {

    private final EmployeeService employeeService;
    private final DepartmentMapper departmentMapper;

    public EmployeeBizServiceImpl(EmployeeService employeeService, DepartmentMapper departmentMapper) {
        this.employeeService = employeeService;
        this.departmentMapper = departmentMapper;
    }

    @Override
    public boolean create(Employee employee) {
        validateForUpsert(null, employee);
        return employeeService.save(employee);
    }

    @Override
    public boolean update(Integer id, Employee employee) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        validateForUpsert(id, employee);
        employee.setId(id);
        return employeeService.updateById(employee);
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        return employeeService.removeById(id);
    }

    @Override
    public Page<Employee> page(EmployeePageQueryDTO dto) {
        LambdaQueryWrapper<Employee> qw = new LambdaQueryWrapper<>();

        boolean isOr = "or".equalsIgnoreCase(dto.getConditionType());

        if (isOr) {
            qw.and(wrapper -> {
                if (dto.getId() != null) wrapper.or().eq(Employee::getId, dto.getId());
                if (dto.getEmployeeCode() != null && !dto.getEmployeeCode().isBlank()) wrapper.or().eq(Employee::getEmployeeCode, dto.getEmployeeCode());
                if (dto.getName() != null && !dto.getName().isBlank()) wrapper.or().like(Employee::getName, dto.getName());
                if (dto.getDepartmentId() != null) wrapper.or().eq(Employee::getDepartmentId, dto.getDepartmentId());
                if (dto.getPhone() != null && !dto.getPhone().isBlank()) wrapper.or().eq(Employee::getPhone, dto.getPhone());
                if (dto.getEmploymentStatus() != null) wrapper.or().eq(Employee::getEmploymentStatus, dto.getEmploymentStatus());
                if (dto.getCreatedAt() != null) wrapper.or().eq(Employee::getCreatedAt, dto.getCreatedAt());
                if (dto.getCreatedAtStart() != null) wrapper.or().ge(Employee::getCreatedAt, dto.getCreatedAtStart());
                if (dto.getCreatedAtEnd() != null) wrapper.or().le(Employee::getCreatedAt, dto.getCreatedAtEnd());
                if (dto.getUpdatedAt() != null) wrapper.or().eq(Employee::getUpdatedAt, dto.getUpdatedAt());
                if (dto.getUpdatedAtStart() != null) wrapper.or().ge(Employee::getUpdatedAt, dto.getUpdatedAtStart());
                if (dto.getUpdatedAtEnd() != null) wrapper.or().le(Employee::getUpdatedAt, dto.getUpdatedAtEnd());
            });
        } else {
            if (dto.getId() != null) qw.eq(Employee::getId, dto.getId());
            if (dto.getEmployeeCode() != null && !dto.getEmployeeCode().isBlank()) qw.eq(Employee::getEmployeeCode, dto.getEmployeeCode());
            if (dto.getName() != null && !dto.getName().isBlank()) qw.like(Employee::getName, dto.getName());
            if (dto.getDepartmentId() != null) qw.eq(Employee::getDepartmentId, dto.getDepartmentId());
            if (dto.getPhone() != null && !dto.getPhone().isBlank()) qw.eq(Employee::getPhone, dto.getPhone());
            if (dto.getEmploymentStatus() != null) qw.eq(Employee::getEmploymentStatus, dto.getEmploymentStatus());
            if (dto.getCreatedAt() != null) qw.eq(Employee::getCreatedAt, dto.getCreatedAt());
            if (dto.getCreatedAtStart() != null) qw.ge(Employee::getCreatedAt, dto.getCreatedAtStart());
            if (dto.getCreatedAtEnd() != null) qw.le(Employee::getCreatedAt, dto.getCreatedAtEnd());
            if (dto.getUpdatedAt() != null) qw.eq(Employee::getUpdatedAt, dto.getUpdatedAt());
            if (dto.getUpdatedAtStart() != null) qw.ge(Employee::getUpdatedAt, dto.getUpdatedAtStart());
            if (dto.getUpdatedAtEnd() != null) qw.le(Employee::getUpdatedAt, dto.getUpdatedAtEnd());
        }

        qw.orderByAsc(Employee::getId);
        return employeeService.page(new Page<>(dto.getPageNo(), dto.getPageSize()), qw);
    }

    private void validateForUpsert(Integer id, Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("employee不能为空");
        }
        if (!StringUtils.hasText(employee.getEmployeeCode())) {
            throw new IllegalArgumentException("员工工号不能为空");
        }
        if (!StringUtils.hasText(employee.getName())) {
            throw new IllegalArgumentException("员工姓名不能为空");
        }

        LambdaQueryWrapper<Employee> codeQw = new LambdaQueryWrapper<Employee>()
                .eq(Employee::getEmployeeCode, employee.getEmployeeCode());
        if (id != null) {
            codeQw.ne(Employee::getId, id);
        }
        Long codeExists = employeeService.count(codeQw);
        if (codeExists != null && codeExists > 0) {
            throw new IllegalStateException("员工工号已存在");
        }

        Integer departmentId = employee.getDepartmentId();
        if (departmentId != null && departmentId > 0) {
            Department department = departmentMapper.selectById(departmentId);
            if (department == null) {
                throw new IllegalStateException("关联部门不存在");
            }
        }
    }
}
