package com.mine.safety.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mine.safety.entity.Camera;
import com.mine.safety.entity.Device;
import com.mine.safety.entity.RecordingConfig;
import com.mine.safety.entity.VideoRecord;
import com.mine.safety.mapper.DeviceMapper;
import com.mine.safety.mapper.VideoRecordMapper;
import com.mine.safety.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class VideoRecordServiceImpl extends ServiceImpl<VideoRecordMapper, VideoRecord> implements VideoRecordService {

    private static final Logger logger = LoggerFactory.getLogger(VideoRecordServiceImpl.class);

    private final VideoRecordMapper videoRecordMapper;
    private final CameraService cameraService;
    private final DeviceMapper deviceMapper;
    private final StreamMappingService streamMappingService;
    private final RecordingConfigService recordingConfigService;
    private final StreamDownloadService streamDownloadService;
    
    @Autowired
    public VideoRecordServiceImpl(VideoRecordMapper videoRecordMapper, CameraService cameraService, DeviceMapper deviceMapper, StreamMappingService streamMappingService, RecordingConfigService recordingConfigService, StreamDownloadService streamDownloadService) {
        this.videoRecordMapper = videoRecordMapper;
        this.cameraService = cameraService;
        this.deviceMapper = deviceMapper;
        this.streamMappingService = streamMappingService;
        this.recordingConfigService = recordingConfigService;
        this.streamDownloadService = streamDownloadService;
    }
    
    @Value("${video.record.path:/tmp/recordings}")
    private String defaultRecordPath;
    
    @Value("${video.record.segment.minutes:30}")
    private int defaultSegmentMinutes;
    
    // Track active recordings by camera ID
    private final Map<Integer, RecordingSession> activeRecordings = new ConcurrentHashMap<>();
    
    // Scheduled executor for segment management
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);
    
    // Get configured segment duration, default to 30 minutes
    private int getSegmentDurationMinutes() {
        RecordingConfig config = recordingConfigService.getConfig();
        if (config != null && config.getSegmentDuration() != null && config.getSegmentDuration() > 0) {
            return config.getSegmentDuration();
        }
        return defaultSegmentMinutes;
    }
    
    // Get configured save directory, default to application property
    private String getSaveDirectory() {
        RecordingConfig config = recordingConfigService.getConfig();
        if (config != null && config.getSaveDirectory() != null && !config.getSaveDirectory().isEmpty()) {
            return config.getSaveDirectory();
        }
        return defaultRecordPath;
    }
    
    @Override
    public Integer startRecording(Integer cameraId) {
        Camera camera = cameraService.getById(cameraId);
        if (camera == null) {
            throw new IllegalArgumentException("Camera not found");
        }
        
        // Check if already recording (look for active recording in video_record table)
        List<VideoRecord> activeRecords = lambdaQuery()
                .eq(VideoRecord::getCameraId, cameraId)
                .eq(VideoRecord::getRecordingEnabled, 1)
                .eq(VideoRecord::getStatus, 0)
                .list();
        if (!activeRecords.isEmpty()) {
            // Instead of throwing error, stop the existing recordings first
            logger.info("Found {} existing active recording(s) for camera {}, stopping them first", activeRecords.size(), cameraId);
            stopRecording(cameraId);
            // Small delay to ensure cleanup
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Get proxy URL from stream mapping
        String proxyUrl = streamMappingService.getMapping(camera.getRtspUrl());
        if (proxyUrl == null) {
            throw new IllegalStateException("No stream mapping found for camera. Please ensure the camera has a valid RTSP stream configured.");
        }
        
        // Create recording session with proxy URL
        RecordingSession session = new RecordingSession(cameraId, proxyUrl, streamDownloadService);
        activeRecordings.put(cameraId, session);
        
        // Start recording in a separate thread
        scheduler.submit(() -> startRecordingSession(session));
        
        return cameraId;
    }
    
    @Override
    public void stopRecording(Integer cameraId) {
        RecordingSession session = activeRecordings.get(cameraId);
        if (session != null) {
            session.stop();
            activeRecordings.remove(cameraId);
        }
        
        // Update any remaining active records for this camera to completed
        List<VideoRecord> activeRecords = lambdaQuery()
                .eq(VideoRecord::getCameraId, cameraId)
                .eq(VideoRecord::getRecordingEnabled, 1)
                .eq(VideoRecord::getStatus, 0)
                .list();
        for (VideoRecord record : activeRecords) {
            record.setStatus(1); // Completed
            record.setRecordingEnabled(0);
            record.setEndTime(LocalDateTime.now());
            record.setDurationSeconds((int) java.time.Duration.between(record.getStartTime(), record.getEndTime()).getSeconds());
            // Update file size
            File file = new File(record.getFilePath());
            if (file.exists()) {
                record.setFileSize(file.length());
            }
            updateById(record);
        }
    }
    
    @Override
    public Page<VideoRecord> getRecordsByCamera(Integer cameraId, Integer pageNo, Integer pageSize) {
        Page<VideoRecord> page = new Page<>(pageNo, pageSize);
        if (cameraId != null) {
            return lambdaQuery()
                    .eq(VideoRecord::getCameraId, cameraId)
                    .orderByDesc(VideoRecord::getStartTime)
                    .page(page);
        } else {
            return lambdaQuery()
                    .orderByDesc(VideoRecord::getStartTime)
                    .page(page);
        }
    }
    
    @Override
    public Page<VideoRecord> getRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Integer pageNo, Integer pageSize) {
        Page<VideoRecord> page = new Page<>(pageNo, pageSize);
        return lambdaQuery()
                .ge(VideoRecord::getStartTime, startTime)
                .le(VideoRecord::getEndTime, endTime)
                .eq(VideoRecord::getStatus, 1)
                .orderByDesc(VideoRecord::getStartTime)
                .page(page);
    }
    
    @Override
    public boolean deleteRecord(Integer id) {
        VideoRecord record = getById(id);
        if (record != null) {
            // Delete file from disk
            File file = new File(record.getFilePath());
            if (file.exists()) {
                file.delete();
            }
            // Update status to deleted
            record.setStatus(2);
            updateById(record);
            return true;
        }
        return false;
    }
    
    private void startRecordingSession(RecordingSession session) {
        try {
            Camera camera = cameraService.getById(session.cameraId);
            Device device = deviceMapper.selectById(camera.getDeviceId());
            
            // Create record directory
            String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String dirPath = getSaveDirectory() + "/" + device.getId() + "/" + dateStr;
            File dir = new File(dirPath);
            dir.mkdirs();
            
            while (session.running) {
                LocalDateTime segmentStartTime = LocalDateTime.now();
                
                // Generate file path first (without saving to DB yet)
                String timestamp = segmentStartTime.format(DateTimeFormatter.ofPattern("HH-mm-ss"));
                String fileName = String.format("camera_%d_seg_%d_%s.mp4", camera.getId(), session.segmentIndex, timestamp);
                String filePath = dirPath + "/" + fileName;
                
                // Pull stream from proxy URL and write to disk
                SegmentResult result = recordSegment(session, filePath);
                
                if (result == SegmentResult.FAILED) {
                    // Download failed or no data - delete file, don't save record
                    logger.warn("Segment {} for camera {} failed, discarding", session.segmentIndex, session.cameraId);
                    deleteFileIfExists(filePath);
                    // Stop the session on failure
                    break;
                }
                
                // Check if file exists and has data
                File file = new File(filePath);
                if (!file.exists() || file.length() == 0) {
                    logger.warn("Segment {} for camera {} produced no data, discarding", session.segmentIndex, session.cameraId);
                    deleteFileIfExists(filePath);
                    break;
                }
                
                // Download succeeded - now save the record to DB
                LocalDateTime segmentEndTime = LocalDateTime.now();
                VideoRecord record = new VideoRecord();
                record.setCameraId(camera.getId());
                record.setDeviceId(device.getId());
                record.setAreaId(device.getAreaId());
                record.setSegmentIndex(session.segmentIndex);
                record.setStartTime(segmentStartTime);
                record.setEndTime(segmentEndTime);
                record.setDurationSeconds((int) java.time.Duration.between(segmentStartTime, segmentEndTime).getSeconds());
                record.setFileFormat("mp4");
                record.setRecordingEnabled(0); // This segment is completed
                record.setStatus(1); // Completed
                record.setFilePath(filePath);
                record.setFileSize(file.length());
                save(record);
                
                logger.info("Segment {} for camera {} saved ({} bytes, {}s) - {}",
                    session.segmentIndex, session.cameraId, file.length(),
                    record.getDurationSeconds(),
                    result == SegmentResult.DURATION_REACHED ? "duration reached" : "manually stopped");
                
                session.segmentIndex++;
                
                if (result == SegmentResult.MANUALLY_STOPPED) {
                    break;
                }
            }
        } catch (Exception e) {
            logger.error("Recording session error for camera {}", session.cameraId, e);
        } finally {
            activeRecordings.remove(session.cameraId);
        }
    }
    
    private void deleteFileIfExists(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            file.delete();
        }
    }
    
    private enum SegmentResult {
        DURATION_REACHED,   // Segment completed normally by duration timeout
        MANUALLY_STOPPED,   // Segment stopped by user
        FAILED              // Download failed or no data
    }
    
    /**
     * Record a single segment by pulling stream from proxy URL.
     * @return SegmentResult indicating how the segment ended
     */
    private SegmentResult recordSegment(RecordingSession session, String filePath) {
        try {
            int segmentDuration = getSegmentDurationMinutes();
            
            Object downloadTask = streamDownloadService.startDownload(
                session.proxyUrl,
                filePath,
                segmentDuration * 60
            );
            
            // Store download task for stopRecording to cancel
            session.downloadTask = downloadTask;
            
            // Wait for download to complete (either duration reached or cancelled)
            if (downloadTask instanceof StreamDownloadServiceImpl.DownloadTask) {
                StreamDownloadServiceImpl.DownloadTask task = (StreamDownloadServiceImpl.DownloadTask) downloadTask;
                try {
                    task.future.get();
                } catch (CancellationException e) {
                    logger.info("Download cancelled for camera {}", session.cameraId);
                    return SegmentResult.MANUALLY_STOPPED;
                } catch (ExecutionException e) {
                    logger.error("Download error for camera {}", session.cameraId, e.getCause());
                    return SegmentResult.FAILED;
                }
            } else if (downloadTask instanceof CompletableFuture<?>) {
                CompletableFuture<?> future = (CompletableFuture<?>) downloadTask;
                try {
                    future.get();
                } catch (CancellationException e) {
                    return SegmentResult.MANUALLY_STOPPED;
                } catch (ExecutionException e) {
                    logger.error("Download error for camera {}", session.cameraId, e.getCause());
                    return SegmentResult.FAILED;
                }
            }
            
            // If session is no longer running, it was stopped by user
            if (!session.running) {
                return SegmentResult.MANUALLY_STOPPED;
            }
            
            return SegmentResult.DURATION_REACHED;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return SegmentResult.FAILED;
        }
    }
    
    private static class RecordingSession {
        final Integer cameraId;
        final String proxyUrl;
        final StreamDownloadService streamDownloadService;
        volatile boolean running = true;
        int segmentIndex = 1;
        Integer currentRecordId;
        Object downloadTask;
        
        RecordingSession(Integer cameraId, String proxyUrl, StreamDownloadService streamDownloadService) {
            this.cameraId = cameraId;
            this.proxyUrl = proxyUrl;
            this.streamDownloadService = streamDownloadService;
        }
        
        void stop() {
            running = false;
            if (downloadTask != null) {
                streamDownloadService.stopDownload(downloadTask);
            }
        }
        
        Integer getCurrentRecordId() {
            return currentRecordId;
        }
        
        void setCurrentRecordId(Integer currentRecordId) {
            this.currentRecordId = currentRecordId;
        }
    }
}
