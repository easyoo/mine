package com.mine.safety.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DevicePageQueryDTO {
    private long pageNo = 1;
    private long pageSize = 20;

    private Integer id;
    private String sn;
    private String name;
    private String deviceType;
    private Integer areaId;
    private String installLocation;
    private Integer onlineStatus;
    private LocalDateTime lastHeartbeat;
    private LocalDateTime lastHeartbeatStart;
    private LocalDateTime lastHeartbeatEnd;
    private LocalDateTime createdAt;
    private LocalDateTime createdAtStart;
    private LocalDateTime createdAtEnd;
    private LocalDateTime updatedAt;
    private LocalDateTime updatedAtStart;
    private LocalDateTime updatedAtEnd;

    private String conditionType = "and";
}
