package com.wms.module.stock.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>().eq(Stock::getProductId, record.getProductId()));
        if (stock == null || stock.getQuantity().compareTo(record.getQuantity()) < 0) {
            return R.error("库存不足");
        }

        stock.setQuantity(stock.getQuantity().subtract(record.getQuantity()));
        stock.setLastUpdateTime(LocalDateTime.now());
        stockMapper.updateById(stock);

        record.setRecordNo("BR" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                System.currentTimeMillis() % 10000);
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

        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>().eq(Stock::getProductId, record.getProductId()));
        if (stock != null) {
            stock.setQuantity(stock.getQuantity().add(actualReturn));
            stock.setLastUpdateTime(LocalDateTime.now());
            stockMapper.updateById(stock);
        }

        BigDecimal totalReturn = prevReturn.add(actualReturn);
        record.setReturnQuantity(totalReturn);
        record.setActualReturnDate(LocalDate.now());

        if (totalReturn.compareTo(borrowed) >= 0) {
            record.setStatus(1);
        } else {
            record.setStatus(2);
        }
        borrowRecordMapper.updateById(record);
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
