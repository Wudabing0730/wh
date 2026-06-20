package com.wms.module.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long productId;
    private String productCode;
    private String productName;
    private Long categoryId;
    private String unit;
    private String spec;
    private BigDecimal upperLimit;
    private BigDecimal lowerLimit;
    private Long defaultLocationId;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
