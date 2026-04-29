package com.mine.safety.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.DepartmentPageQueryDTO;
import com.mine.safety.dto.DepartmentSearchDTO;
import com.mine.safety.entity.Department;

import java.util.List;

public interface DepartmentBizService {
    boolean create(Department department);

    boolean update(Integer id, Department department);

    boolean delete(Integer id);

    Page<Department> page(DepartmentPageQueryDTO dto);
}
