package com.mine.safety.service.biz.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.config.ZLMediaApiClient;
import com.mine.safety.config.ZLMediaConfig;
import com.mine.safety.dto.CameraPageQueryDTO;
import com.mine.safety.entity.Camera;
import com.mine.safety.entity.Device;
import com.mine.safety.mapper.DeviceMapper;
import com.mine.safety.service.CameraService;
import com.mine.safety.service.StreamMappingService;
import com.mine.safety.service.biz.CameraBizService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Service
public class CameraBizServiceImpl implements CameraBizService {

    private final CameraService cameraService;
    private final DeviceMapper deviceMapper;
    private final ZLMediaApiClient zlMediaApiClient;
    private final StreamMappingService streamMappingService;

    public CameraBizServiceImpl(CameraService cameraService, DeviceMapper deviceMapper,
                                ZLMediaApiClient zlMediaApiClient, StreamMappingService streamMappingService) {
        this.cameraService = cameraService;
        this.deviceMapper = deviceMapper;
        this.zlMediaApiClient = zlMediaApiClient;
        this.streamMappingService = streamMappingService;
    }

    @Override
    public boolean create(Camera camera) {
        validateForUpsert(null, camera);
        boolean saved = cameraService.save(camera);

        if (saved && camera.getRtspUrl() != null) {
            try {
                // Generate unique stream name
                String streamName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);

                // Call ZLM API to add stream proxy
                String response = zlMediaApiClient.addStreamProxy(camera.getRtspUrl(), streamName);
                System.out.println("ZLM addStreamProxy response: " + response);

                // Build HTTP-FLV URL (config url already includes http://)
                String httpFlvUrl = String.format(
                    "%s:%s/%s/%s.live.mp4",
                    zlMediaApiClient.getConfig().getUrl(),
                    zlMediaApiClient.getConfig().getPort(),
                    zlMediaApiClient.getConfig().getApp(),
                    streamName
                );

                // Add mapping to StreamMappingService
                streamMappingService.putMapping(camera.getRtspUrl(), httpFlvUrl);
                System.out.println("Added mapping: " + camera.getRtspUrl() + " -> " + httpFlvUrl);

            } catch (Exception e) {
                System.err.println("Failed to add stream proxy or mapping: " + e.getMessage());
                e.printStackTrace();
                // Don't fail the camera creation if ZLM integration fails
            }
        }

        return saved;
    }

    @Override
    public boolean update(Integer id, Camera camera) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        validateForUpsert(id, camera);

        // Get existing camera to check if RTSP URL changed
        Camera existingCamera = cameraService.getById(id);
        boolean rtspChanged = false;
        if (existingCamera != null && camera.getRtspUrl() != null) {
            rtspChanged = !camera.getRtspUrl().equals(existingCamera.getRtspUrl());
        }

        camera.setId(id);
        boolean updated = cameraService.updateById(camera);

        // If RTSP URL changed, re-register stream proxy
        if (updated && rtspChanged && camera.getRtspUrl() != null) {
            try {
                // Remove old mapping if exists
                if (existingCamera != null && existingCamera.getRtspUrl() != null) {
                    streamMappingService.removeMapping(existingCamera.getRtspUrl());
                }

                // Register new stream proxy
                String streamName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
                String response = zlMediaApiClient.addStreamProxy(camera.getRtspUrl(), streamName);
                System.out.println("ZLM addStreamProxy response: " + response);

                // Build HTTP-FLV URL (config url already includes http://)
                String httpFlvUrl = String.format(
                    "%s:%s/%s/%s.live.mp4",
                    zlMediaApiClient.getConfig().getUrl(),
                    zlMediaApiClient.getConfig().getPort(),
                    zlMediaApiClient.getConfig().getApp(),
                    streamName
                );

                // Add new mapping to StreamMappingService
                streamMappingService.putMapping(camera.getRtspUrl(), httpFlvUrl);
                System.out.println("Added mapping: " + camera.getRtspUrl() + " -> " + httpFlvUrl);

            } catch (Exception e) {
                System.err.println("Failed to re-register stream proxy: " + e.getMessage());
                e.printStackTrace();
                // Don't fail the camera update if ZLM integration fails
            }
        }

        return updated;
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        return cameraService.removeById(id);
    }

    @Override
    public Page<Camera> page(CameraPageQueryDTO dto) {
        LambdaQueryWrapper<Camera> qw = new LambdaQueryWrapper<>();

        boolean isOr = "or".equalsIgnoreCase(dto.getConditionType());

        if (isOr) {
            qw.and(wrapper -> {
                if (dto.getId() != null) wrapper.or().eq(Camera::getId, dto.getId());
                if (dto.getRtspUrl() != null && !dto.getRtspUrl().isBlank()) wrapper.or().like(Camera::getRtspUrl, dto.getRtspUrl());
                if (dto.getChannelNo() != null) wrapper.or().eq(Camera::getChannelNo, dto.getChannelNo());
                if (dto.getCodec() != null && !dto.getCodec().isBlank()) wrapper.or().eq(Camera::getCodec, dto.getCodec());
                if (dto.getRtspUsername() != null && !dto.getRtspUsername().isBlank()) wrapper.or().eq(Camera::getRtspUsername, dto.getRtspUsername());
                if (dto.getDeviceId() != null) wrapper.or().eq(Camera::getDeviceId, dto.getDeviceId());
            });
        } else {
            if (dto.getId() != null) qw.eq(Camera::getId, dto.getId());
            if (dto.getRtspUrl() != null && !dto.getRtspUrl().isBlank()) qw.like(Camera::getRtspUrl, dto.getRtspUrl());
            if (dto.getChannelNo() != null) qw.eq(Camera::getChannelNo, dto.getChannelNo());
            if (dto.getCodec() != null && !dto.getCodec().isBlank()) qw.eq(Camera::getCodec, dto.getCodec());
            if (dto.getRtspUsername() != null && !dto.getRtspUsername().isBlank()) qw.eq(Camera::getRtspUsername, dto.getRtspUsername());
            if (dto.getDeviceId() != null) qw.eq(Camera::getDeviceId, dto.getDeviceId());
        }

        qw.orderByAsc(Camera::getId);
        return cameraService.page(new Page<>(dto.getPageNo(), dto.getPageSize()), qw);
    }

    private void validateForUpsert(Integer id, Camera camera) {
        if (camera == null) {
            throw new IllegalArgumentException("camera不能为空");
        }
        if (!StringUtils.hasText(camera.getRtspUrl())) {
            throw new IllegalArgumentException("RTSP地址不能为空");
        }

        Integer deviceId = camera.getDeviceId();
        if (deviceId != null && deviceId > 0) {
            Device device = deviceMapper.selectById(deviceId);
            if (device == null) {
                throw new IllegalStateException("关联设备不存在");
            }
        }
    }
}
