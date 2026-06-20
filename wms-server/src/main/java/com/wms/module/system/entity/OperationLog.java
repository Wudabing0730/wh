package com.wms.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long logId;
    private Long userId;
    private String operation;
    private String module;
    private String ipAddress;
    private java.time.LocalDateTime operateTime;
}
