package com.mine.safety.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mine.safety.entity.RecordingConfig;

public interface RecordingConfigService extends IService<RecordingConfig> {
    RecordingConfig getConfig();
    RecordingConfig updateConfig(Integer segmentDuration, String saveDirectory);
}
