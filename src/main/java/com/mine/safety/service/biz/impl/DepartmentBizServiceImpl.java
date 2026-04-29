package com.mine.safety.service.biz.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.DepartmentPageQueryDTO;
import com.mine.safety.entity.Department;
import com.mine.safety.entity.Employee;
import com.mine.safety.mapper.EmployeeMapper;
import com.mine.safety.service.DepartmentService;
import com.mine.safety.service.biz.DepartmentBizService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class DepartmentBizServiceImpl implements DepartmentBizService {

    private final DepartmentService departmentService;
    private final EmployeeMapper employeeMapper;

    public DepartmentBizServiceImpl(DepartmentService departmentService, EmployeeMapper employeeMapper) {
        this.departmentService = departmentService;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public boolean create(Department department) {
        validateForUpsert(null, department);
        return departmentService.save(department);
    }

    @Override
    public boolean update(Integer id, Department department) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        validateForUpsert(id, department);
        department.setId(id);
        return departmentService.updateById(department);
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }

        Long childCount = departmentService.count(new LambdaQueryWrapper<Department>()
                .eq(Department::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new IllegalStateException("该部门存在子部门，无法删除");
        }

        Long empCount = employeeMapper.selectCount(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getDepartmentId, id));
        if (empCount != null && empCount > 0) {
            throw new IllegalStateException("该部门存在员工，无法删除");
        }

        return departmentService.removeById(id);
    }

    private void validateForUpsert(Integer id, Department department) {
        if (department == null) {
            throw new IllegalArgumentException("department不能为空");
        }
        if (!StringUtils.hasText(department.getName())) {
            throw new IllegalArgumentException("部门名称不能为空");
        }
        if (!StringUtils.hasText(department.getCode())) {
            throw new IllegalArgumentException("部门编码不能为空");
        }

        LambdaQueryWrapper<Department> codeQw = new LambdaQueryWrapper<Department>()
                .eq(Department::getCode, department.getCode());
        if (id != null) {
            codeQw.ne(Department::getId, id);
        }
        Long codeExists = departmentService.count(codeQw);
        if (codeExists != null && codeExists > 0) {
            throw new IllegalStateException("部门编码已存在");
        }

        Integer parentId = department.getParentId();
        if (parentId != null && parentId > 0) {
            Department parent = departmentService.getById(parentId);
            if (parent == null) {
                throw new IllegalStateException("父部门不存在");
            }
        }
    }

    @Override
    public Page<Department> page(DepartmentPageQueryDTO dto) {
        LambdaQueryWrapper<Department> qw = new LambdaQueryWrapper<>();

        boolean isOr = "or".equalsIgnoreCase(dto.getConditionType());

        if (isOr) {
            qw.and(wrapper -> {
                if (dto.getId() != null) {
                    wrapper.or().eq(Department::getId, dto.getId());
                }
                if (dto.getName() != null && !dto.getName().isBlank()) {
                    wrapper.or().like(Department::getName, dto.getName());
                }
                if (dto.getCode() != null && !dto.getCode().isBlank()) {
                    wrapper.or().eq(Department::getCode, dto.getCode());
                }
                if (dto.getParentId() != null) {
                    wrapper.or().eq(Department::getParentId, dto.getParentId());
                }
                if (dto.getStatus() != null) {
                    wrapper.or().eq(Department::getStatus, dto.getStatus());
                }
                if (dto.getCreatedAt() != null) {
                    wrapper.or().eq(Department::getCreatedAt, dto.getCreatedAt());
                }
                if (dto.getCreatedAtStart() != null) {
                    wrapper.or().ge(Department::getCreatedAt, dto.getCreatedAtStart());
                }
                if (dto.getCreatedAtEnd() != null) {
                    wrapper.or().le(Department::getCreatedAt, dto.getCreatedAtEnd());
                }
                if (dto.getUpdatedAt() != null) {
                    wrapper.or().eq(Department::getUpdatedAt, dto.getUpdatedAt());
                }
                if (dto.getUpdatedAtStart() != null) {
                    wrapper.or().ge(Department::getUpdatedAt, dto.getUpdatedAtStart());
                }
                if (dto.getUpdatedAtEnd() != null) {
                    wrapper.or().le(Department::getUpdatedAt, dto.getUpdatedAtEnd());
                }
            });
        } else {
            if (dto.getId() != null) {
                qw.eq(Department::getId, dto.getId());
            }
            if (dto.getName() != null && !dto.getName().isBlank()) {
                qw.like(Department::getName, dto.getName());
            }
            if (dto.getCode() != null && !dto.getCode().isBlank()) {
                qw.eq(Department::getCode, dto.getCode());
            }
            if (dto.getParentId() != null) {
                qw.eq(Department::getParentId, dto.getParentId());
            }
            if (dto.getStatus() != null) {
                qw.eq(Department::getStatus, dto.getStatus());
            }
            if (dto.getCreatedAt() != null) {
                qw.eq(Department::getCreatedAt, dto.getCreatedAt());
            }
            if (dto.getCreatedAtStart() != null) {
                qw.ge(Department::getCreatedAt, dto.getCreatedAtStart());
            }
            if (dto.getCreatedAtEnd() != null) {
                qw.le(Department::getCreatedAt, dto.getCreatedAtEnd());
            }
            if (dto.getUpdatedAt() != null) {
                qw.eq(Department::getUpdatedAt, dto.getUpdatedAt());
            }
            if (dto.getUpdatedAtStart() != null) {
                qw.ge(Department::getUpdatedAt, dto.getUpdatedAtStart());
            }
            if (dto.getUpdatedAtEnd() != null) {
                qw.le(Department::getUpdatedAt, dto.getUpdatedAtEnd());
            }
        }

        qw.orderByAsc(Department::getId);
        return departmentService.page(new Page<>(dto.getPageNo(), dto.getPageSize()), qw);
    }
}
