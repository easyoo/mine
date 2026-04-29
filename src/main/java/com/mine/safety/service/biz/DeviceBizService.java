package com.mine.safety.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.DevicePageQueryDTO;
import com.mine.safety.entity.Device;

public interface DeviceBizService {
    boolean create(Device device);

    boolean update(Integer id, Device device);

    boolean delete(Integer id);

    Page<Device> page(DevicePageQueryDTO dto);
}
