package com.mine.safety.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DepartmentPageQueryDTO {
    private long pageNo = 1;
    private long pageSize = 20;

    // 查询条件 - 所有 Department 字段
    private Integer id;
    private String name;
    private String code;
    private Integer parentId;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime createdAtStart;
    private LocalDateTime createdAtEnd;
    private LocalDateTime updatedAt;
    private LocalDateTime updatedAtStart;
    private LocalDateTime updatedAtEnd;

    // 条件组合方式："and" 或 "or"，默认 and
    private String conditionType = "and";
}
