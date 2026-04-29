package com.mine.safety.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.EmployeePageQueryDTO;
import com.mine.safety.entity.Employee;

public interface EmployeeBizService {
    boolean create(Employee employee);

    boolean update(Integer id, Employee employee);

    boolean delete(Integer id);

    Page<Employee> page(EmployeePageQueryDTO dto);
}
