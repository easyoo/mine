package com.mine.safety.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.AreaPageQueryDTO;
import com.mine.safety.entity.Area;

public interface AreaBizService {
    boolean create(Area area);

    boolean update(Integer id, Area area);

    boolean delete(Integer id);

    Page<Area> page(AreaPageQueryDTO dto);
}
