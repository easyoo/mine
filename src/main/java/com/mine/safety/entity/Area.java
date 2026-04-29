package com.mine.safety.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("area")
public class Area {
    @TableId
    private Integer id;
    private String name;
    private String code;
    private Integer parentId;
    private String areaType;
    private Integer riskLevel;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
