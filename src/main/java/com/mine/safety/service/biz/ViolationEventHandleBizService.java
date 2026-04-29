package com.mine.safety.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.ViolationEventHandlePageQueryDTO;
import com.mine.safety.entity.ViolationEventHandle;

public interface ViolationEventHandleBizService {
    boolean create(ViolationEventHandle violationEventHandle);

    boolean update(Integer id, ViolationEventHandle violationEventHandle);

    boolean delete(Integer id);

    Page<ViolationEventHandle> page(ViolationEventHandlePageQueryDTO dto);
}
