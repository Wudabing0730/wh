package com.wms.module.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_warehouse_location")
public class WarehouseLocation {
    @TableId(type = IdType.AUTO)
    private Long locationId;
    private String locationCode;
    private String locationName;
    private String zone;
    private Integer status;
}
