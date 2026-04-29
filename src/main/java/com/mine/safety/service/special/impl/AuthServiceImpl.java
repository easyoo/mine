package com.mine.safety.service.special.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mine.safety.common.JwtUtil;
import com.mine.safety.dto.LoginRequest;
import com.mine.safety.dto.LoginResponse;
import com.mine.safety.dto.RegisterRequest;
import com.mine.safety.entity.Employee;
import com.mine.safety.mapper.EmployeeMapper;
import com.mine.safety.service.special.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginResponse login(LoginRequest request) {
        LambdaQueryWrapper<Employee> qw = new LambdaQueryWrapper<>();
        qw.eq(Employee::getUsername, request.getUsername());
        Employee employee = employeeMapper.selectOne(qw);

        if (employee == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        if (employee.getEmploymentStatus() == 0) {
            throw new IllegalArgumentException("员工已被禁用");
        }

        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(employee.getUsername(), employee.getId().longValue());

        return new LoginResponse(token, employee.getId(), employee.getUsername(), employee.getName());
    }

    @Override
    public void register(RegisterRequest request) {
        LambdaQueryWrapper<Employee> codeQw = new LambdaQueryWrapper<>();
        codeQw.eq(Employee::getEmployeeCode, request.getEmployeeCode());
        Employee existingCode = employeeMapper.selectOne(codeQw);

        if (existingCode != null) {
            throw new IllegalStateException("员工编码已存在");
        }

        LambdaQueryWrapper<Employee> qw = new LambdaQueryWrapper<>();
        qw.eq(Employee::getUsername, request.getUsername());
        Employee existingUser = employeeMapper.selectOne(qw);

        if (existingUser != null) {
            throw new IllegalStateException("用户名已存在");
        }

        if (request.getPhone() != null) {
            LambdaQueryWrapper<Employee> phoneQw = new LambdaQueryWrapper<>();
            phoneQw.eq(Employee::getPhone, request.getPhone());
            Employee existingPhone = employeeMapper.selectOne(phoneQw);
            if (existingPhone != null) {
                throw new IllegalStateException("手机号已被注册");
            }
        }

        Employee employee = new Employee();
        employee.setEmployeeCode(request.getEmployeeCode());
        employee.setUsername(request.getUsername());
        employee.setPassword(passwordEncoder.encode(request.getPassword()));
        employee.setName(request.getName());
        employee.setPhone(request.getPhone());
        employee.setDepartmentId(request.getDepartmentId());
        employee.setEmploymentStatus(1);
        employee.setCreatedAt(LocalDateTime.now());
        employee.setUpdatedAt(LocalDateTime.now());

        employeeMapper.insert(employee);
    }
}
