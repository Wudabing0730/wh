package com.wms.module.stock.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("t_borrow_record")
public class BorrowRecord {
    @TableId(type = IdType.AUTO)
    private Long recordId;
    private String recordNo;
    private Long productId;
    private BigDecimal quantity;
    private String borrower;
    private LocalDate borrowDate;
    private LocalDate expectedReturnDate;
    private LocalDate actualReturnDate;
    private BigDecimal returnQuantity;
    private Long operatorId;
    private Integer status;
    private String remark;
}
