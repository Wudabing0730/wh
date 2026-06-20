package com.wms.module.inbound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_inbound_order")
public class InboundOrder {
    @TableId(type = IdType.AUTO)
    private Long orderId;
    private String orderNo;
    private Long productId;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private String supplier;
    private Long operatorId;
    private Long confirmOperatorId;
    private LocalDateTime orderTime;
    private LocalDateTime confirmTime;
    private Integer status;
    private String remark;
}
