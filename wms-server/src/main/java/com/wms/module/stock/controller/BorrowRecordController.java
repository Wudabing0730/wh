package com.wms.module.stock.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.R;
import com.wms.module.stock.entity.BorrowRecord;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.BorrowRecordMapper;
import com.wms.module.stock.mapper.StockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/stock/borrow")
public class BorrowRecordController {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    @Autowired
    private StockMapper stockMapper;

    @GetMapping("/list")
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(BorrowRecord::getStatus, status);
        wrapper.orderByDesc(BorrowRecord::getBorrowDate);
        return R.ok(borrowRecordMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @PostMapping
    @Transactional
    public R<?> save(@RequestBody BorrowRecord record) {
        int affected = stockMapper.update(null,
                new LambdaUpdateWrapper<Stock>()
                        .setSql("quantity = quantity - " + record.getQuantity())
                        .set(Stock::getLastUpdateTime, LocalDateTime.now())
                        .eq(Stock::getProductId, record.getProductId())
                        .ge(Stock::getQuantity, record.getQuantity()));
        if (affected == 0) {
            return R.error("库存不足");
        }

        record.setRecordNo("BR" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                System.nanoTime() % 100000);
        record.setBorrowDate(LocalDate.now());
        record.setStatus(0);
        borrowRecordMapper.insert(record);
        return R.ok();
    }

    @PutMapping("/return/{id}")
    @Transactional
    public R<?> returnRecord(@PathVariable Long id, @RequestBody BorrowRecord param) {
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) return R.error("借出记录不存在");
        if (record.getStatus() == 1) return R.error("已全部归还");

        BigDecimal returnQty = param.getReturnQuantity();
        if (returnQty == null || returnQty.compareTo(BigDecimal.ZERO) <= 0) {
            return R.error("归还数量必须大于0");
        }

        BigDecimal borrowed = record.getQuantity();
        BigDecimal prevReturn = record.getReturnQuantity() != null ? record.getReturnQuantity() : BigDecimal.ZERO;
        BigDecimal stillOwed = borrowed.subtract(prevReturn);

        BigDecimal actualReturn = returnQty.compareTo(stillOwed) < 0 ? returnQty : stillOwed;
        BigDecimal totalReturn = prevReturn.add(actualReturn);

        int newStatus = totalReturn.compareTo(borrowed) >= 0 ? 1 : 2;

        LambdaUpdateWrapper<BorrowRecord> uw = new LambdaUpdateWrapper<BorrowRecord>()
                .set(BorrowRecord::getReturnQuantity, totalReturn)
                .set(BorrowRecord::getActualReturnDate, LocalDate.now())
                .set(BorrowRecord::getStatus, newStatus)
                .eq(BorrowRecord::getRecordId, id)
                .eq(BorrowRecord::getStatus, record.getStatus());
        if (prevReturn.compareTo(BigDecimal.ZERO) == 0) {
            uw.isNull(BorrowRecord::getReturnQuantity);
        } else {
            uw.eq(BorrowRecord::getReturnQuantity, prevReturn);
        }
        int recordAffected = borrowRecordMapper.update(null, uw);
        if (recordAffected == 0) {
            return R.error("归还失败，记录已被并发修改，请刷新后重试");
        }

        stockMapper.update(null,
                new LambdaUpdateWrapper<Stock>()
                        .setSql("quantity = quantity + " + actualReturn)
                        .set(Stock::getLastUpdateTime, LocalDateTime.now())
                        .eq(Stock::getProductId, record.getProductId()));
        return R.ok();
    }

    @GetMapping("/unreturned")
    public R<?> unreturned() {
        return R.ok(borrowRecordMapper.selectList(
                new LambdaQueryWrapper<BorrowRecord>().in(BorrowRecord::getStatus, 0, 2)));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public R<?> delete(@PathVariable Long id) {
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) return R.error("借出记录不存在");
        if (record.getStatus() == 0 || record.getStatus() == 2) return R.error("借出中或部分归还的记录不能删除，请先全部归还");
        borrowRecordMapper.deleteById(id);
        return R.ok();
    }
}
