package com.mine.safety.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("camera")
public class Camera {
    @TableId
    private Integer id;
    private String rtspUrl;
    private Integer channelNo;
    private String codec;
    private String rtspUsername;
    private String rtspPassword;
    private Integer deviceId;
}
