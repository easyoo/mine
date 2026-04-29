package com.mine.safety.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AreaPageQueryDTO {
    private long pageNo = 1;
    private long pageSize = 20;

    private Integer id;
    private String name;
    private String code;
    private Integer parentId;
    private String areaType;
    private Integer riskLevel;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime createdAtStart;
    private LocalDateTime createdAtEnd;
    private LocalDateTime updatedAt;
    private LocalDateTime updatedAtStart;
    private LocalDateTime updatedAtEnd;

    private String conditionType = "and";
}
