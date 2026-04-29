package com.mine.safety.service.biz.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.ViolationEventPageQueryDTO;
import com.mine.safety.entity.Area;
import com.mine.safety.entity.Camera;
import com.mine.safety.entity.Device;
import com.mine.safety.entity.Employee;
import com.mine.safety.entity.ViolationEvent;
import com.mine.safety.mapper.AreaMapper;
import com.mine.safety.mapper.CameraMapper;
import com.mine.safety.mapper.DeviceMapper;
import com.mine.safety.mapper.EmployeeMapper;
import com.mine.safety.service.ViolationEventService;
import com.mine.safety.service.biz.ViolationEventBizService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ViolationEventBizServiceImpl implements ViolationEventBizService {

    private final ViolationEventService violationEventService;
    private final AreaMapper areaMapper;
    private final DeviceMapper deviceMapper;
    private final CameraMapper cameraMapper;
    private final EmployeeMapper employeeMapper;

    public ViolationEventBizServiceImpl(ViolationEventService violationEventService, AreaMapper areaMapper, DeviceMapper deviceMapper, CameraMapper cameraMapper, EmployeeMapper employeeMapper) {
        this.violationEventService = violationEventService;
        this.areaMapper = areaMapper;
        this.deviceMapper = deviceMapper;
        this.cameraMapper = cameraMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public boolean create(ViolationEvent violationEvent) {
        validateForUpsert(null, violationEvent);
        return violationEventService.save(violationEvent);
    }

    @Override
    public boolean update(Integer id, ViolationEvent violationEvent) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        validateForUpsert(id, violationEvent);
        violationEvent.setId(id);
        return violationEventService.updateById(violationEvent);
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        return violationEventService.removeById(id);
    }

    @Override
    public Page<ViolationEvent> page(ViolationEventPageQueryDTO dto) {
        LambdaQueryWrapper<ViolationEvent> qw = new LambdaQueryWrapper<>();

        boolean isOr = "or".equalsIgnoreCase(dto.getConditionType());

        if (isOr) {
            qw.and(wrapper -> {
                if (dto.getId() != null) wrapper.or().eq(ViolationEvent::getId, dto.getId());
                if (dto.getAreaId() != null) wrapper.or().eq(ViolationEvent::getAreaId, dto.getAreaId());
                if (dto.getDeviceId() != null) wrapper.or().eq(ViolationEvent::getDeviceId, dto.getDeviceId());
                if (dto.getCameraId() != null) wrapper.or().eq(ViolationEvent::getCameraId, dto.getCameraId());
                if (dto.getEmployeeId() != null) wrapper.or().eq(ViolationEvent::getEmployeeId, dto.getEmployeeId());
                if (dto.getEventType() != null && !dto.getEventType().isBlank()) wrapper.or().eq(ViolationEvent::getEventType, dto.getEventType());
                if (dto.getEventLevel() != null) wrapper.or().eq(ViolationEvent::getEventLevel, dto.getEventLevel());
                if (dto.getConfidence() != null) wrapper.or().eq(ViolationEvent::getConfidence, dto.getConfidence());
                if (dto.getOccurTime() != null) wrapper.or().eq(ViolationEvent::getOccurTime, dto.getOccurTime());
                if (dto.getOccurTimeStart() != null) wrapper.or().ge(ViolationEvent::getOccurTime, dto.getOccurTimeStart());
                if (dto.getOccurTimeEnd() != null) wrapper.or().le(ViolationEvent::getOccurTime, dto.getOccurTimeEnd());
                if (dto.getSnapshotUrl() != null && !dto.getSnapshotUrl().isBlank()) wrapper.or().eq(ViolationEvent::getSnapshotUrl, dto.getSnapshotUrl());
                if (dto.getVideoClipUrl() != null && !dto.getVideoClipUrl().isBlank()) wrapper.or().eq(ViolationEvent::getVideoClipUrl, dto.getVideoClipUrl());
                if (dto.getStatus() != null) wrapper.or().eq(ViolationEvent::getStatus, dto.getStatus());
                if (dto.getCreatedAt() != null) wrapper.or().eq(ViolationEvent::getCreatedAt, dto.getCreatedAt());
                if (dto.getCreatedAtStart() != null) wrapper.or().ge(ViolationEvent::getCreatedAt, dto.getCreatedAtStart());
                if (dto.getCreatedAtEnd() != null) wrapper.or().le(ViolationEvent::getCreatedAt, dto.getCreatedAtEnd());
                if (dto.getUpdatedAt() != null) wrapper.or().eq(ViolationEvent::getUpdatedAt, dto.getUpdatedAt());
                if (dto.getUpdatedAtStart() != null) wrapper.or().ge(ViolationEvent::getUpdatedAt, dto.getUpdatedAtStart());
                if (dto.getUpdatedAtEnd() != null) wrapper.or().le(ViolationEvent::getUpdatedAt, dto.getUpdatedAtEnd());
            });
        } else {
            if (dto.getId() != null) qw.eq(ViolationEvent::getId, dto.getId());
            if (dto.getAreaId() != null) qw.eq(ViolationEvent::getAreaId, dto.getAreaId());
            if (dto.getDeviceId() != null) qw.eq(ViolationEvent::getDeviceId, dto.getDeviceId());
            if (dto.getCameraId() != null) qw.eq(ViolationEvent::getCameraId, dto.getCameraId());
            if (dto.getEmployeeId() != null) qw.eq(ViolationEvent::getEmployeeId, dto.getEmployeeId());
            if (dto.getEventType() != null && !dto.getEventType().isBlank()) qw.eq(ViolationEvent::getEventType, dto.getEventType());
            if (dto.getEventLevel() != null) qw.eq(ViolationEvent::getEventLevel, dto.getEventLevel());
            if (dto.getConfidence() != null) qw.eq(ViolationEvent::getConfidence, dto.getConfidence());
            if (dto.getOccurTime() != null) qw.eq(ViolationEvent::getOccurTime, dto.getOccurTime());
            if (dto.getOccurTimeStart() != null) qw.ge(ViolationEvent::getOccurTime, dto.getOccurTimeStart());
            if (dto.getOccurTimeEnd() != null) qw.le(ViolationEvent::getOccurTime, dto.getOccurTimeEnd());
            if (dto.getSnapshotUrl() != null && !dto.getSnapshotUrl().isBlank()) qw.eq(ViolationEvent::getSnapshotUrl, dto.getSnapshotUrl());
            if (dto.getVideoClipUrl() != null && !dto.getVideoClipUrl().isBlank()) qw.eq(ViolationEvent::getVideoClipUrl, dto.getVideoClipUrl());
            if (dto.getStatus() != null) qw.eq(ViolationEvent::getStatus, dto.getStatus());
            if (dto.getCreatedAt() != null) qw.eq(ViolationEvent::getCreatedAt, dto.getCreatedAt());
            if (dto.getCreatedAtStart() != null) qw.ge(ViolationEvent::getCreatedAt, dto.getCreatedAtStart());
            if (dto.getCreatedAtEnd() != null) qw.le(ViolationEvent::getCreatedAt, dto.getCreatedAtEnd());
            if (dto.getUpdatedAt() != null) qw.eq(ViolationEvent::getUpdatedAt, dto.getUpdatedAt());
            if (dto.getUpdatedAtStart() != null) qw.ge(ViolationEvent::getUpdatedAt, dto.getUpdatedAtStart());
            if (dto.getUpdatedAtEnd() != null) qw.le(ViolationEvent::getUpdatedAt, dto.getUpdatedAtEnd());
        }

        qw.orderByDesc(ViolationEvent::getOccurTime);
        return violationEventService.page(new Page<>(dto.getPageNo(), dto.getPageSize()), qw);
    }

    private void validateForUpsert(Integer id, ViolationEvent violationEvent) {
        if (violationEvent == null) {
            throw new IllegalArgumentException("violationEvent不能为空");
        }
        if (!StringUtils.hasText(violationEvent.getEventType())) {
            throw new IllegalArgumentException("事件类型不能为空");
        }

        Integer areaId = violationEvent.getAreaId();
        if (areaId != null && areaId > 0) {
            Area area = areaMapper.selectById(areaId);
            if (area == null) {
                throw new IllegalStateException("关联区域不存在");
            }
        }

        Integer deviceId = violationEvent.getDeviceId();
        if (deviceId != null && deviceId > 0) {
            Device device = deviceMapper.selectById(deviceId);
            if (device == null) {
                throw new IllegalStateException("关联设备不存在");
            }
        }

        Integer cameraId = violationEvent.getCameraId();
        if (cameraId != null && cameraId > 0) {
            Camera camera = cameraMapper.selectById(cameraId);
            if (camera == null) {
                throw new IllegalStateException("关联摄像头不存在");
            }
        }

        Integer employeeId = violationEvent.getEmployeeId();
        if (employeeId != null && employeeId > 0) {
            Employee employee = employeeMapper.selectById(employeeId);
            if (employee == null) {
                throw new IllegalStateException("关联员工不存在");
            }
        }
    }
}
