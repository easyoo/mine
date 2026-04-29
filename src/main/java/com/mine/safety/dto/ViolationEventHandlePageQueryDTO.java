package com.mine.safety.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ViolationEventHandlePageQueryDTO {
    private long pageNo = 1;
    private long pageSize = 20;

    private Integer id;
    private Integer eventId;
    private Integer handlerEmployeeId;
    private String action;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime createdAtStart;
    private LocalDateTime createdAtEnd;

    private String conditionType = "and";
}
