package com.mine.safety.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mine.safety.entity.ViolationEvent;
import com.mine.safety.mapper.ViolationEventMapper;
import com.mine.safety.service.ViolationEventService;
import org.springframework.stereotype.Service;

@Service
public class ViolationEventServiceImpl extends ServiceImpl<ViolationEventMapper, ViolationEvent> implements ViolationEventService {
}
