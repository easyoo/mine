package com.mine.safety.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mine.safety.dto.CameraPageQueryDTO;
import com.mine.safety.entity.Camera;

public interface CameraBizService {
    boolean create(Camera camera);

    boolean update(Integer id, Camera camera);

    boolean delete(Integer id);

    Page<Camera> page(CameraPageQueryDTO dto);
}
