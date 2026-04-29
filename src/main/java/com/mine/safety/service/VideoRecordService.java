package com.mine.safety.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.entity.VideoRecord;

import java.time.LocalDateTime;

public interface VideoRecordService extends IService<VideoRecord> {
    
    /**
     * Start recording for a camera
     * @param cameraId Camera ID
     * @return Video record ID
     */
    Integer startRecording(Integer cameraId);
    
    /**
     * Stop recording for a camera
     * @param cameraId Camera ID
     */
    void stopRecording(Integer cameraId);
    
    /**
     * Get video records by camera ID with pagination
     * @param cameraId Camera ID
     * @param pageNo Page number
     * @param pageSize Page size
     * @return Page of video records
     */
    Page<VideoRecord> getRecordsByCamera(Integer cameraId, Integer pageNo, Integer pageSize);
    
    /**
     * Get video records by time range with pagination
     * @param startTime Start time
     * @param endTime End time
     * @param pageNo Page number
     * @param pageSize Page size
     * @return Page of video records
     */
    Page<VideoRecord> getRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Integer pageNo, Integer pageSize);
    
    /**
     * Delete a video record
     * @param id Video record ID
     * @return Success flag
     */
    boolean deleteRecord(Integer id);
}
