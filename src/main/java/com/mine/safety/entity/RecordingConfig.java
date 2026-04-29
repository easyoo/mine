package com.mine.safety.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("recording_config")
public class RecordingConfig {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer segmentDuration;  // Segment duration in minutes
    private String saveDirectory;     // Directory to save recordings
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
