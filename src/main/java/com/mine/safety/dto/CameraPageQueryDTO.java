package com.mine.safety.dto;

import lombok.Data;

@Data
public class CameraPageQueryDTO {
    private long pageNo = 1;
    private long pageSize = 20;

    private Integer id;
    private String rtspUrl;
    private Integer channelNo;
    private String codec;
    private String rtspUsername;
    private String rtspPassword;
    private Integer deviceId;

    private String conditionType = "and";
}
