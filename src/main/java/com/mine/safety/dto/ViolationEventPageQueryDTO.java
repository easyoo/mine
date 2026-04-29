package com.mine.safety.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ViolationEventPageQueryDTO {
    private long pageNo = 1;
    private long pageSize = 20;

    private Integer id;
    private Integer areaId;
    private Integer deviceId;
    private Integer cameraId;
    private Integer employeeId;
    private String eventType;
    private Integer eventLevel;
    private BigDecimal confidence;
    private LocalDateTime occurTime;
    private LocalDateTime occurTimeStart;
    private LocalDateTime occurTimeEnd;
    private String snapshotUrl;
    private String videoClipUrl;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime createdAtStart;
    private LocalDateTime createdAtEnd;
    private LocalDateTime updatedAt;
    private LocalDateTime updatedAtStart;
    private LocalDateTime updatedAtEnd;

    private String conditionType = "and";
}
