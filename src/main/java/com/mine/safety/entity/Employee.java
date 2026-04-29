package com.mine.safety.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("employee")
public class Employee {
    @TableId
    private Integer id;
    private String employeeCode;
    private String name;
    private String username;
    private String password;
    private Integer departmentId;
    private String phone;
    private Integer employmentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
