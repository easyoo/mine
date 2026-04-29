package com.mine.safety.service.biz.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.AreaPageQueryDTO;
import com.mine.safety.entity.Area;
import com.mine.safety.service.AreaService;
import com.mine.safety.service.biz.AreaBizService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AreaBizServiceImpl implements AreaBizService {

    private final AreaService areaService;

    public AreaBizServiceImpl(AreaService areaService) {
        this.areaService = areaService;
    }

    @Override
    public boolean create(Area area) {
        validateForUpsert(null, area);
        return areaService.save(area);
    }

    @Override
    public boolean update(Integer id, Area area) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        validateForUpsert(id, area);
        area.setId(id);
        return areaService.updateById(area);
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id不能为空");
        }

        Long childCount = areaService.count(new LambdaQueryWrapper<Area>()
                .eq(Area::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new IllegalStateException("该区域存在子区域，无法删除");
        }

        return areaService.removeById(id);
    }

    @Override
    public Page<Area> page(AreaPageQueryDTO dto) {
        LambdaQueryWrapper<Area> qw = new LambdaQueryWrapper<>();

        boolean isOr = "or".equalsIgnoreCase(dto.getConditionType());

        if (isOr) {
            qw.and(wrapper -> {
                if (dto.getId() != null) wrapper.or().eq(Area::getId, dto.getId());
                if (dto.getName() != null && !dto.getName().isBlank()) wrapper.or().like(Area::getName, dto.getName());
                if (dto.getCode() != null && !dto.getCode().isBlank()) wrapper.or().eq(Area::getCode, dto.getCode());
                if (dto.getParentId() != null) wrapper.or().eq(Area::getParentId, dto.getParentId());
                if (dto.getAreaType() != null && !dto.getAreaType().isBlank()) wrapper.or().eq(Area::getAreaType, dto.getAreaType());
                if (dto.getRiskLevel() != null) wrapper.or().eq(Area::getRiskLevel, dto.getRiskLevel());
                if (dto.getStatus() != null) wrapper.or().eq(Area::getStatus, dto.getStatus());
                if (dto.getCreatedAt() != null) wrapper.or().eq(Area::getCreatedAt, dto.getCreatedAt());
                if (dto.getCreatedAtStart() != null) wrapper.or().ge(Area::getCreatedAt, dto.getCreatedAtStart());
                if (dto.getCreatedAtEnd() != null) wrapper.or().le(Area::getCreatedAt, dto.getCreatedAtEnd());
                if (dto.getUpdatedAt() != null) wrapper.or().eq(Area::getUpdatedAt, dto.getUpdatedAt());
                if (dto.getUpdatedAtStart() != null) wrapper.or().ge(Area::getUpdatedAt, dto.getUpdatedAtStart());
                if (dto.getUpdatedAtEnd() != null) wrapper.or().le(Area::getUpdatedAt, dto.getUpdatedAtEnd());
            });
        } else {
            if (dto.getId() != null) qw.eq(Area::getId, dto.getId());
            if (dto.getName() != null && !dto.getName().isBlank()) qw.like(Area::getName, dto.getName());
            if (dto.getCode() != null && !dto.getCode().isBlank()) qw.eq(Area::getCode, dto.getCode());
            if (dto.getParentId() != null) qw.eq(Area::getParentId, dto.getParentId());
            if (dto.getAreaType() != null && !dto.getAreaType().isBlank()) qw.eq(Area::getAreaType, dto.getAreaType());
            if (dto.getRiskLevel() != null) qw.eq(Area::getRiskLevel, dto.getRiskLevel());
            if (dto.getStatus() != null) qw.eq(Area::getStatus, dto.getStatus());
            if (dto.getCreatedAt() != null) qw.eq(Area::getCreatedAt, dto.getCreatedAt());
            if (dto.getCreatedAtStart() != null) qw.ge(Area::getCreatedAt, dto.getCreatedAtStart());
            if (dto.getCreatedAtEnd() != null) qw.le(Area::getCreatedAt, dto.getCreatedAtEnd());
            if (dto.getUpdatedAt() != null) qw.eq(Area::getUpdatedAt, dto.getUpdatedAt());
            if (dto.getUpdatedAtStart() != null) qw.ge(Area::getUpdatedAt, dto.getUpdatedAtStart());
            if (dto.getUpdatedAtEnd() != null) qw.le(Area::getUpdatedAt, dto.getUpdatedAtEnd());
        }

        qw.orderByAsc(Area::getId);
        return areaService.page(new Page<>(dto.getPageNo(), dto.getPageSize()), qw);
    }

    private void validateForUpsert(Integer id, Area area) {
        if (area == null) {
            throw new IllegalArgumentException("area不能为空");
        }
        if (!StringUtils.hasText(area.getName())) {
            throw new IllegalArgumentException("区域名称不能为空");
        }
        if (!StringUtils.hasText(area.getCode())) {
            throw new IllegalArgumentException("区域编码不能为空");
        }

        LambdaQueryWrapper<Area> codeQw = new LambdaQueryWrapper<Area>()
                .eq(Area::getCode, area.getCode());
        if (id != null) {
            codeQw.ne(Area::getId, id);
        }
        Long codeExists = areaService.count(codeQw);
        if (codeExists != null && codeExists > 0) {
            throw new IllegalStateException("区域编码已存在");
        }

        Integer parentId = area.getParentId();
        if (parentId != null && parentId > 0) {
            Area parent = areaService.getById(parentId);
            if (parent == null) {
                throw new IllegalStateException("父区域不存在");
            }
        }
    }
}
