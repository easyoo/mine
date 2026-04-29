package com.mine.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.entity.VideoRecord;
import com.mine.safety.service.VideoRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/video-records")
public class VideoRecordController {

    @Autowired
    private VideoRecordService videoRecordService;

    /**
     * Start recording for a camera
     * POST /api/video-records/start
     * Body: { "cameraId": 1 }
     */
    @PostMapping("/start")
    public ApiResponse<?> startRecording(@RequestBody Map<String, Integer> request) {
        try {
            Integer cameraId = request.get("cameraId");
            if (cameraId == null) {
                return ApiResponse.error(400, "cameraId is required");
            }
            Integer recordId = videoRecordService.startRecording(cameraId);
            return ApiResponse.ok(recordId);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }

    /**
     * Stop recording for a camera
     * POST /api/video-records/stop
     * Body: { "cameraId": 1 }
     */
    @PostMapping("/stop")
    public ApiResponse<?> stopRecording(@RequestBody Map<String, Integer> request) {
        try {
            Integer cameraId = request.get("cameraId");
            if (cameraId == null) {
                return ApiResponse.error(400, "cameraId is required");
            }
            videoRecordService.stopRecording(cameraId);
            return ApiResponse.ok(null);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }

    /**
     * Get all video records with pagination
     * GET /api/video-records/list?pageNo=1&pageSize=20
     */
    @GetMapping("/list")
    public ApiResponse<Page<VideoRecord>> listRecords(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            Page<VideoRecord> page = videoRecordService.getRecordsByCamera(null, pageNo, pageSize);
            return ApiResponse.ok(page);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }

    /**
     * Get video records by camera ID with pagination
     * GET /api/video-records/camera/{cameraId}?pageNo=1&pageSize=20
     */
    @GetMapping("/camera/{cameraId}")
    public ApiResponse<Page<VideoRecord>> getRecordsByCamera(
            @PathVariable Integer cameraId,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            Page<VideoRecord> page = videoRecordService.getRecordsByCamera(cameraId, pageNo, pageSize);
            return ApiResponse.ok(page);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }

    /**
     * Get video records by time range with pagination
     * GET /api/video-records/range?startTime=2024-01-01 00:00:00&endTime=2024-01-02 00:00:00&pageNo=1&pageSize=20
     */
    @GetMapping("/range")
    public ApiResponse<Page<VideoRecord>> getRecordsByTimeRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        try {
            Page<VideoRecord> page = videoRecordService.getRecordsByTimeRange(startTime, endTime, pageNo, pageSize);
            return ApiResponse.ok(page);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }

    /**
     * Get video record by ID
     * GET /api/video-records/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<VideoRecord> getRecordById(@PathVariable Integer id) {
        try {
            VideoRecord record = videoRecordService.getById(id);
            if (record == null) {
                return ApiResponse.error(404, "Record not found");
            }
            return ApiResponse.ok(record);
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }

    /**
     * Delete a video record
     * DELETE /api/video-records/{id}
     */
    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteRecord(@PathVariable Integer id) {
        try {
            boolean success = videoRecordService.deleteRecord(id);
            if (success) {
                return ApiResponse.ok(null);
            } else {
                return ApiResponse.error(404, "Record not found");
            }
        } catch (Exception e) {
            return ApiResponse.error(500, e.getMessage());
        }
    }

    /**
     * Play video file
     * GET /api/video-records/play?path=/path/to/video.mp4
     */
    @GetMapping("/play")
    public ResponseEntity<Resource> playVideo(@RequestParam String path) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(file);
            Path filePath = Paths.get(path);
            String contentType = "video/mp4";
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
