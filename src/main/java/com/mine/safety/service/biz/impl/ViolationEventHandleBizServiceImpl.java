package com.mine.safety.service.biz.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.ViolationEventHandlePageQueryDTO;
import com.mine.safety.entity.Employee;
import com.mine.safety.entity.ViolationEvent;
import com.mine.safety.entity.ViolationEventHandle;
import com.mine.safety.mapper.EmployeeMapper;
import com.mine.safety.mapper.ViolationEventMapper;
import com.mine.safety.service.ViolationEventHandleService;
import com.mine.safety.service.biz.ViolationEventHandleBizService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ViolationEventHandleBizServiceImpl implements ViolationEventHandleBizService {

    private final ViolationEventHandleService violationEventHandleService;
    private final ViolationEventMapper violationEventMapper;
    private final EmployeeMapper employeeMapper;

    public ViolationEventHandleBizServiceImpl(ViolationEventHandleService violationEventHandleService, ViolationEventMapper violationEventMapper, EmployeeMapper employeeMapper) {
        this.violationEventHandleService = violationEventHandleService;
        this.violationEventMapper = violationEventMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public boolean create(ViolationEventHandle violationEventHandle) {
        validateForUpsert(null, violationEventHandle);
        boolean result = violationEventHandleService.save(violationEventHandle);
        // update violation event status based on action
        updateViolationEventStatus(violationEventHandle.getEventId(), violationEventHandle.getAction());
        return result;
    }

    @Override
    public boolean update(Integer id, ViolationEventHandle violationEventHandle) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        validateForUpsert(id, violationEventHandle);
        violationEventHandle.setId(id);
        boolean result = violationEventHandleService.updateById(violationEventHandle);
        // update violation event status based on action
        updateViolationEventStatus(violationEventHandle.getEventId(), violationEventHandle.getAction());
        return result;
    }

    private void updateViolationEventStatus(Integer eventId, String action) {
        if (eventId == null || eventId <= 0 || !StringUtils.hasText(action)) {
            return;
        }
        ViolationEvent event = violationEventMapper.selectById(eventId);
        if (event == null) {
            return;
        }
        int newStatus;
        switch (action) {
            case "CONFIRM":
                newStatus = 1;
                break;
            case "MARK_FALSE":
                newStatus = 2;
                break;
            case "IGNORE":
                newStatus = 3;
                break;
            default:
                return;
        }
        event.setStatus(newStatus);
        violationEventMapper.updateById(event);
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        return violationEventHandleService.removeById(id);
    }

    @Override
    public Page<ViolationEventHandle> page(ViolationEventHandlePageQueryDTO dto) {
        LambdaQueryWrapper<ViolationEventHandle> qw = new LambdaQueryWrapper<>();

        boolean isOr = "or".equalsIgnoreCase(dto.getConditionType());

        if (isOr) {
            qw.and(wrapper -> {
                if (dto.getId() != null) wrapper.or().eq(ViolationEventHandle::getId, dto.getId());
                if (dto.getEventId() != null) wrapper.or().eq(ViolationEventHandle::getEventId, dto.getEventId());
                if (dto.getHandlerEmployeeId() != null) wrapper.or().eq(ViolationEventHandle::getHandlerEmployeeId, dto.getHandlerEmployeeId());
                if (dto.getAction() != null && !dto.getAction().isBlank()) wrapper.or().eq(ViolationEventHandle::getAction, dto.getAction());
                if (dto.getRemark() != null && !dto.getRemark().isBlank()) wrapper.or().like(ViolationEventHandle::getRemark, dto.getRemark());
                if (dto.getCreatedAt() != null) wrapper.or().eq(ViolationEventHandle::getCreatedAt, dto.getCreatedAt());
                if (dto.getCreatedAtStart() != null) wrapper.or().ge(ViolationEventHandle::getCreatedAt, dto.getCreatedAtStart());
                if (dto.getCreatedAtEnd() != null) wrapper.or().le(ViolationEventHandle::getCreatedAt, dto.getCreatedAtEnd());
            });
        } else {
            if (dto.getId() != null) qw.eq(ViolationEventHandle::getId, dto.getId());
            if (dto.getEventId() != null) qw.eq(ViolationEventHandle::getEventId, dto.getEventId());
            if (dto.getHandlerEmployeeId() != null) qw.eq(ViolationEventHandle::getHandlerEmployeeId, dto.getHandlerEmployeeId());
            if (dto.getAction() != null && !dto.getAction().isBlank()) qw.eq(ViolationEventHandle::getAction, dto.getAction());
            if (dto.getRemark() != null && !dto.getRemark().isBlank()) qw.like(ViolationEventHandle::getRemark, dto.getRemark());
            if (dto.getCreatedAt() != null) qw.eq(ViolationEventHandle::getCreatedAt, dto.getCreatedAt());
            if (dto.getCreatedAtStart() != null) qw.ge(ViolationEventHandle::getCreatedAt, dto.getCreatedAtStart());
            if (dto.getCreatedAtEnd() != null) qw.le(ViolationEventHandle::getCreatedAt, dto.getCreatedAtEnd());
        }

        qw.orderByDesc(ViolationEventHandle::getCreatedAt);
        return violationEventHandleService.page(new Page<>(dto.getPageNo(), dto.getPageSize()), qw);
    }

    private void validateForUpsert(Integer id, ViolationEventHandle violationEventHandle) {
        if (violationEventHandle == null) {
            throw new IllegalArgumentException("violationEventHandle不能为空");
        }
        if (!StringUtils.hasText(violationEventHandle.getAction())) {
            throw new IllegalArgumentException("处理动作不能为空");
        }

        Integer eventId = violationEventHandle.getEventId();
        if (eventId != null && eventId > 0) {
            ViolationEvent event = violationEventMapper.selectById(eventId);
            if (event == null) {
                throw new IllegalStateException("关联违规事件不存在");
            }
        }

        Integer handlerEmployeeId = violationEventHandle.getHandlerEmployeeId();
        if (handlerEmployeeId != null && handlerEmployeeId > 0) {
            Employee employee = employeeMapper.selectById(handlerEmployeeId);
            if (employee == null) {
                throw new IllegalStateException("关联处理员工不存在");
            }
        }
    }
}
