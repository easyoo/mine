package com.mine.safety.controller;

import com.mine.safety.common.ApiResponse;
import com.mine.safety.entity.RecordingConfig;
import com.mine.safety.service.RecordingConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recording-config")
public class RecordingConfigController {
    
    private static final Logger logger = LoggerFactory.getLogger(RecordingConfigController.class);
    
    private final RecordingConfigService recordingConfigService;
    
    public RecordingConfigController(RecordingConfigService recordingConfigService) {
        this.recordingConfigService = recordingConfigService;
    }
    
    @GetMapping
    public ApiResponse<RecordingConfig> getConfig() {
        try {
            logger.info("Getting recording config");
            RecordingConfig config = recordingConfigService.getConfig();
            logger.info("Recording config retrieved: {}", config);
            return ApiResponse.ok(config);
        } catch (Exception e) {
            logger.error("Failed to get recording config", e);
            return ApiResponse.error(500, "获取录制配置失败: " + e.getMessage());
        }
    }
    
    @PutMapping
    public ApiResponse<RecordingConfig> updateConfig(@RequestBody RecordingConfig config) {
        try {
            logger.info("Updating recording config: {}", config);
            RecordingConfig updated = recordingConfigService.updateConfig(
                config.getSegmentDuration(),
                config.getSaveDirectory()
            );
            logger.info("Recording config updated: {}", updated);
            return ApiResponse.ok(updated);
        } catch (Exception e) {
            logger.error("Failed to update recording config", e);
            return ApiResponse.error(500, "更新录制配置失败: " + e.getMessage());
        }
    }
}
