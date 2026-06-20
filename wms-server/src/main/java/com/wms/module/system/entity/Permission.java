package com.wms.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_permission")
public class Permission {
    @TableId(type = IdType.AUTO)
    private Long permissionId;
    private String permissionCode;
    private String permissionName;
    private String resourceType;
    private Long parentId;
    private Integer status;
}
