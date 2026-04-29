package com.mine.safety.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("violation_event_handle")
public class ViolationEventHandle {
    @TableId
    private Integer id;

    private Integer eventId;
    private Integer handlerEmployeeId;
    private String action;
    private String remark;
    private LocalDateTime createdAt;
}
