package com.mine.safety.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("device")
public class Device {
    @TableId
    private Integer id;
    private String sn;
    private String name;
    private String deviceType;
    private Integer areaId;
    private String installLocation;
    private Integer onlineStatus;
    private LocalDateTime lastHeartbeat;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
