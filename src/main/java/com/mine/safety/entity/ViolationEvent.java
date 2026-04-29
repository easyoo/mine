package com.mine.safety.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("violation_event")
public class ViolationEvent {
    @TableId
    private Integer id;

    private Integer areaId;
    private Integer deviceId;
    private Integer cameraId;
    private Integer employeeId;

    private String eventType;
    private Integer eventLevel;
    private BigDecimal confidence;
    private LocalDateTime occurTime;

    private String snapshotUrl;
    private String videoClipUrl;

    private Integer status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
