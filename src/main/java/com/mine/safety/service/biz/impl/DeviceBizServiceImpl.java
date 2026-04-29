package com.mine.safety.service.biz.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.DevicePageQueryDTO;
import com.mine.safety.entity.Area;
import com.mine.safety.entity.Device;
import com.mine.safety.mapper.AreaMapper;
import com.mine.safety.service.DeviceService;
import com.mine.safety.service.biz.DeviceBizService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DeviceBizServiceImpl implements DeviceBizService {

    private final DeviceService deviceService;
    private final AreaMapper areaMapper;

    public DeviceBizServiceImpl(DeviceService deviceService, AreaMapper areaMapper) {
        this.deviceService = deviceService;
        this.areaMapper = areaMapper;
    }

    @Override
    public boolean create(Device device) {
        validateForUpsert(null, device);
        return deviceService.save(device);
    }

    @Override
    public boolean update(Integer id, Device device) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        validateForUpsert(id, device);
        device.setId(id);
        return deviceService.updateById(device);
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        return deviceService.removeById(id);
    }

    @Override
    public Page<Device> page(DevicePageQueryDTO dto) {
        LambdaQueryWrapper<Device> qw = new LambdaQueryWrapper<>();

        boolean isOr = "or".equalsIgnoreCase(dto.getConditionType());

        if (isOr) {
            qw.and(wrapper -> {
                if (dto.getId() != null) wrapper.or().eq(Device::getId, dto.getId());
                if (dto.getSn() != null && !dto.getSn().isBlank()) wrapper.or().eq(Device::getSn, dto.getSn());
                if (dto.getName() != null && !dto.getName().isBlank()) wrapper.or().like(Device::getName, dto.getName());
                if (dto.getDeviceType() != null && !dto.getDeviceType().isBlank()) wrapper.or().eq(Device::getDeviceType, dto.getDeviceType());
                if (dto.getAreaId() != null) wrapper.or().eq(Device::getAreaId, dto.getAreaId());
                if (dto.getInstallLocation() != null && !dto.getInstallLocation().isBlank()) wrapper.or().like(Device::getInstallLocation, dto.getInstallLocation());
                if (dto.getOnlineStatus() != null) wrapper.or().eq(Device::getOnlineStatus, dto.getOnlineStatus());
                if (dto.getLastHeartbeat() != null) wrapper.or().eq(Device::getLastHeartbeat, dto.getLastHeartbeat());
                if (dto.getLastHeartbeatStart() != null) wrapper.or().ge(Device::getLastHeartbeat, dto.getLastHeartbeatStart());
                if (dto.getLastHeartbeatEnd() != null) wrapper.or().le(Device::getLastHeartbeat, dto.getLastHeartbeatEnd());
                if (dto.getCreatedAt() != null) wrapper.or().eq(Device::getCreatedAt, dto.getCreatedAt());
                if (dto.getCreatedAtStart() != null) wrapper.or().ge(Device::getCreatedAt, dto.getCreatedAtStart());
                if (dto.getCreatedAtEnd() != null) wrapper.or().le(Device::getCreatedAt, dto.getCreatedAtEnd());
                if (dto.getUpdatedAt() != null) wrapper.or().eq(Device::getUpdatedAt, dto.getUpdatedAt());
                if (dto.getUpdatedAtStart() != null) wrapper.or().ge(Device::getUpdatedAt, dto.getUpdatedAtStart());
                if (dto.getUpdatedAtEnd() != null) wrapper.or().le(Device::getUpdatedAt, dto.getUpdatedAtEnd());
            });
        } else {
            if (dto.getId() != null) qw.eq(Device::getId, dto.getId());
            if (dto.getSn() != null && !dto.getSn().isBlank()) qw.eq(Device::getSn, dto.getSn());
            if (dto.getName() != null && !dto.getName().isBlank()) qw.like(Device::getName, dto.getName());
            if (dto.getDeviceType() != null && !dto.getDeviceType().isBlank()) qw.eq(Device::getDeviceType, dto.getDeviceType());
            if (dto.getAreaId() != null) qw.eq(Device::getAreaId, dto.getAreaId());
            if (dto.getInstallLocation() != null && !dto.getInstallLocation().isBlank()) qw.like(Device::getInstallLocation, dto.getInstallLocation());
            if (dto.getOnlineStatus() != null) qw.eq(Device::getOnlineStatus, dto.getOnlineStatus());
            if (dto.getLastHeartbeat() != null) qw.eq(Device::getLastHeartbeat, dto.getLastHeartbeat());
            if (dto.getLastHeartbeatStart() != null) qw.ge(Device::getLastHeartbeat, dto.getLastHeartbeatStart());
            if (dto.getLastHeartbeatEnd() != null) qw.le(Device::getLastHeartbeat, dto.getLastHeartbeatEnd());
            if (dto.getCreatedAt() != null) qw.eq(Device::getCreatedAt, dto.getCreatedAt());
            if (dto.getCreatedAtStart() != null) qw.ge(Device::getCreatedAt, dto.getCreatedAtStart());
            if (dto.getCreatedAtEnd() != null) qw.le(Device::getCreatedAt, dto.getCreatedAtEnd());
            if (dto.getUpdatedAt() != null) qw.eq(Device::getUpdatedAt, dto.getUpdatedAt());
            if (dto.getUpdatedAtStart() != null) qw.ge(Device::getUpdatedAt, dto.getUpdatedAtStart());
            if (dto.getUpdatedAtEnd() != null) qw.le(Device::getUpdatedAt, dto.getUpdatedAtEnd());
        }

        qw.orderByAsc(Device::getId);
        return deviceService.page(new Page<>(dto.getPageNo(), dto.getPageSize()), qw);
    }

    private void validateForUpsert(Integer id, Device device) {
        if (device == null) {
            throw new IllegalArgumentException("device不能为空");
        }
        if (!StringUtils.hasText(device.getSn())) {
            throw new IllegalArgumentException("设备序列号不能为空");
        }
        if (!StringUtils.hasText(device.getName())) {
            throw new IllegalArgumentException("设备名称不能为空");
        }

        LambdaQueryWrapper<Device> snQw = new LambdaQueryWrapper<Device>()
                .eq(Device::getSn, device.getSn());
        if (id != null) {
            snQw.ne(Device::getId, id);
        }
        Long snExists = deviceService.count(snQw);
        if (snExists != null && snExists > 0) {
            throw new IllegalStateException("设备序列号已存在");
        }

        Integer areaId = device.getAreaId();
        if (areaId != null && areaId > 0) {
            Area area = areaMapper.selectById(areaId);
            if (area == null) {
                throw new IllegalStateException("关联区域不存在");
            }
        }
    }
}
