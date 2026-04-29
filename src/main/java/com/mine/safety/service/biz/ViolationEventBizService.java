package com.mine.safety.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.ViolationEventPageQueryDTO;
import com.mine.safety.entity.ViolationEvent;

public interface ViolationEventBizService {
    boolean create(ViolationEvent violationEvent);

    boolean update(Integer id, ViolationEvent violationEvent);

    boolean delete(Integer id);

    Page<ViolationEvent> page(ViolationEventPageQueryDTO dto);
}
