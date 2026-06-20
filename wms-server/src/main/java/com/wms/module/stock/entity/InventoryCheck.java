package com.wms.module.stock.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("t_inventory_check")
public class InventoryCheck {
    @TableId(type = IdType.AUTO)
    private Long checkId;
    private String checkNo;
    private Long productId;
    private BigDecimal bookQuantity;
    private BigDecimal actualQuantity;
    private BigDecimal diffQuantity;
    private Long operatorId;
    private LocalDate checkDate;
    private Integer status;
    private String remark;
}
