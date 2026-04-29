package com.mine.safety.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmployeePageQueryDTO {
    private long pageNo = 1;
    private long pageSize = 20;

    private Integer id;
    private String employeeCode;
    private String name;
    private Integer departmentId;
    private String phone;
    private Integer employmentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime createdAtStart;
    private LocalDateTime createdAtEnd;
    private LocalDateTime updatedAt;
    private LocalDateTime updatedAtStart;
    private LocalDateTime updatedAtEnd;

    private String conditionType = "and";
}
