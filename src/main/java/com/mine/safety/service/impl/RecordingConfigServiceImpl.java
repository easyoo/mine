package com.mine.safety.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mine.safety.entity.RecordingConfig;
import com.mine.safety.mapper.RecordingConfigMapper;
import com.mine.safety.service.RecordingConfigService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class RecordingConfigServiceImpl extends ServiceImpl<RecordingConfigMapper, RecordingConfig> implements RecordingConfigService {
    
    @Override
    public RecordingConfig getConfig() {
        // There should only be one config record, get the first one
        RecordingConfig config = lambdaQuery().oneOpt().orElse(null);
        if (config == null) {
            // Create default config if not exists
            config = new RecordingConfig();
            config.setSegmentDuration(10);
            config.setSaveDirectory("/var/recordings");
            config.setCreatedAt(LocalDateTime.now());
            save(config);
        }
        return config;
    }
    
    @Override
    public RecordingConfig updateConfig(Integer segmentDuration, String saveDirectory) {
        RecordingConfig config = getConfig();
        if (config == null) {
            // Create default config if not exists
            config = new RecordingConfig();
            config.setSegmentDuration(segmentDuration != null ? segmentDuration : 10);
            config.setSaveDirectory(saveDirectory != null ? saveDirectory : "/var/recordings");
            config.setCreatedAt(LocalDateTime.now());
            save(config);
        } else {
            // Update existing config
            if (segmentDuration != null) {
                config.setSegmentDuration(segmentDuration);
            }
            if (saveDirectory != null) {
                config.setSaveDirectory(saveDirectory);
            }
            config.setUpdatedAt(LocalDateTime.now());
            updateById(config);
        }
        return config;
    }
}
