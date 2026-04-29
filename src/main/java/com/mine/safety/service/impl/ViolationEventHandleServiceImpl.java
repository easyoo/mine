package com.mine.safety.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mine.safety.entity.ViolationEventHandle;
import com.mine.safety.mapper.ViolationEventHandleMapper;
import com.mine.safety.service.ViolationEventHandleService;
import org.springframework.stereotype.Service;

@Service
public class ViolationEventHandleServiceImpl extends ServiceImpl<ViolationEventHandleMapper, ViolationEventHandle> implements ViolationEventHandleService {
}
