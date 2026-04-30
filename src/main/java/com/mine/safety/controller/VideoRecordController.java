package com.mine.safety.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.common.ApiResponse;
import com.mine.safety.common.JwtUtil;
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

    @Autowired
    private JwtUtil jwtUtil;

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
     * Play video file with streaming support
     * GET /api/video-records/play?path=/path/to/video.mp4&token=xxx
     */
    @GetMapping("/play")
    public ResponseEntity<Resource> playVideo(
            @RequestParam String path,
            @RequestParam(required = false) String token,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {
        try {
            // Validate token
            if (token == null || token.isEmpty()) {
                return ResponseEntity.status(401).build();
            }
            try {
                jwtUtil.getClaimsFromToken(token);
            } catch (Exception e) {
                return ResponseEntity.status(401).build();
            }
            
            File file = new File(path);
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            long fileLength = file.length();
            String contentType = "video/mp4";
            
            // Handle Range header for streaming
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                String[] ranges = rangeHeader.substring(6).split("-");
                long start = Long.parseLong(ranges[0]);
                long end = ranges.length > 1 ? Long.parseLong(ranges[1]) : fileLength - 1;
                
                if (end >= fileLength) {
                    end = fileLength - 1;
                }
                
                long contentLength = end - start + 1;
                
                // Use a custom InputStream that reads only the requested range
                java.io.InputStream inputStream = new java.io.FileInputStream(file) {
                    private long bytesRemaining = contentLength;
                    private long skipped = 0;
                    
                    @Override
                    public long skip(long n) throws java.io.IOException {
                        long toSkip = Math.min(n, contentLength - skipped);
                        long actuallySkipped = super.skip(toSkip);
                        skipped += actuallySkipped;
                        return actuallySkipped;
                    }
                    
                    @Override
                    public int read() throws java.io.IOException {
                        if (bytesRemaining <= 0) return -1;
                        int b = super.read();
                        if (b != -1) bytesRemaining--;
                        return b;
                    }
                    
                    @Override
                    public int read(byte[] b, int off, int len) throws java.io.IOException {
                        if (bytesRemaining <= 0) return -1;
                        int bytesToRead = (int) Math.min(len, bytesRemaining);
                        int bytesRead = super.read(b, off, bytesToRead);
                        if (bytesRead != -1) bytesRemaining -= bytesRead;
                        return bytesRead;
                    }
                };
                
                // Skip to start position
                inputStream.skip(start);
                
                org.springframework.core.io.InputStreamResource resource = 
                    new org.springframework.core.io.InputStreamResource(inputStream);
                
                return ResponseEntity.status(org.springframework.http.HttpStatus.PARTIAL_CONTENT)
                        .header(HttpHeaders.CONTENT_TYPE, contentType)
                        .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                        .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileLength)
                        .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                        .body(resource);
            }
            
            // Return full content
            Resource resource = new FileSystemResource(file);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileLength))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                    .body(resource);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return ResponseEntity.status(400).build();
        } catch (Exception e) {
            // Return error response directly to avoid GlobalExceptionHandler conflict
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
}
