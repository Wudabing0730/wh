package com.wms.module.stock.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.R;
import com.wms.module.stock.entity.InventoryCheck;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.InventoryCheckMapper;
import com.wms.module.stock.mapper.StockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/stock/check")
public class InventoryCheckController {

    @Autowired
    private InventoryCheckMapper checkMapper;
    @Autowired
    private StockMapper stockMapper;

    @GetMapping("/list")
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<InventoryCheck> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(InventoryCheck::getStatus, status);
        wrapper.orderByDesc(InventoryCheck::getCheckDate);
        return R.ok(checkMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @PostMapping
    @Transactional
    public R<?> save(@RequestBody InventoryCheck check) {
        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>().eq(Stock::getProductId, check.getProductId()));
        BigDecimal bookQty = stock != null ? stock.getQuantity() : BigDecimal.ZERO;

        check.setCheckNo("CK" + java.time.LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + System.nanoTime() % 100000);
        check.setBookQuantity(bookQty);
        check.setDiffQuantity(check.getActualQuantity().subtract(bookQty));
        check.setCheckDate(LocalDate.now());
        check.setStatus(0);
        checkMapper.insert(check);
        return R.ok();
    }

    @PutMapping("/process/{id}")
    @Transactional
    public R<?> process(@PathVariable Long id) {
        InventoryCheck check = checkMapper.selectById(id);
        if (check == null) return R.error("盘点记录不存在");
        if (check.getStatus() != 0) return R.error("该盘点已处理");

        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>().eq(Stock::getProductId, check.getProductId()));
        if (stock != null) {
            stock.setQuantity(check.getActualQuantity());
            stock.setLastUpdateTime(java.time.LocalDateTime.now());
            stockMapper.updateById(stock);
        } else {
            stock = new Stock();
            stock.setProductId(check.getProductId());
            stock.setQuantity(check.getActualQuantity());
            stock.setLastUpdateTime(java.time.LocalDateTime.now());
            stockMapper.insert(stock);
        }

        check.setStatus(1);
        checkMapper.updateById(check);
        return R.ok();
    }

    @PutMapping("/cancel/{id}")
    @Transactional
    public R<?> cancel(@PathVariable Long id) {
        InventoryCheck check = checkMapper.selectById(id);
        if (check == null) return R.error("盘点记录不存在");
        if (check.getStatus() != 0) return R.error("该盘点已处理或已取消");
        check.setStatus(2);
        checkMapper.updateById(check);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public R<?> delete(@PathVariable Long id) {
        InventoryCheck check = checkMapper.selectById(id);
        if (check == null) return R.error("盘点记录不存在");
        if (check.getStatus() == 0) return R.error("待处理的盘点不能删除，请先处理或取消");
        checkMapper.deleteById(id);
        return R.ok();
    }
}
