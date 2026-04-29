package com.mine.safety.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("video_record")
public class VideoRecord {
    @TableId
    private Integer id;
    private Integer cameraId;
    private Integer deviceId;
    private Integer areaId;
    private Integer segmentIndex;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationSeconds;
    private String filePath;
    private Long fileSize;
    private String fileFormat;
    private Integer recordingEnabled;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
