package com.wms.module.outbound.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.R;
import com.wms.module.outbound.entity.OutboundOrder;
import com.wms.module.outbound.mapper.OutboundOrderMapper;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.StockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/outbound/order")
public class OutboundOrderController {

    @Autowired
    private OutboundOrderMapper outboundOrderMapper;
    @Autowired
    private StockMapper stockMapper;

    @GetMapping("/list")
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) Integer status,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(OutboundOrder::getStatus, status);
        if (keyword != null && !keyword.isEmpty()) wrapper.like(OutboundOrder::getOrderNo, keyword);
        wrapper.orderByDesc(OutboundOrder::getOrderTime);
        return R.ok(outboundOrderMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @PostMapping
    public R<?> save(@RequestBody OutboundOrder order) {
        order.setOrderNo("OUT" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + System.currentTimeMillis() % 1000);
        order.setStatus(0);
        order.setOrderTime(LocalDateTime.now());
        outboundOrderMapper.insert(order);
        return R.ok();
    }

    @PutMapping("/confirm/{id}")
    @Transactional
    public R<?> confirm(@PathVariable Long id, @RequestParam Long operatorId) {
        OutboundOrder order = outboundOrderMapper.selectById(id);
        if (order == null) return R.error("出库单不存在");
        if (order.getStatus() != 0) return R.error("该出库单已审核");

        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>().eq(Stock::getProductId, order.getProductId()));
        if (stock == null || stock.getQuantity().compareTo(order.getQuantity()) < 0) {
            return R.error("库存不足，当前库存：" + (stock == null ? 0 : stock.getQuantity()));
        }

        stock.setQuantity(stock.getQuantity().subtract(order.getQuantity()));
        stock.setLastUpdateTime(LocalDateTime.now());
        stockMapper.updateById(stock);

        order.setStatus(1);
        order.setConfirmOperatorId(operatorId);
        order.setConfirmTime(LocalDateTime.now());
        outboundOrderMapper.updateById(order);
        return R.ok();
    }

    @PutMapping("/reject/{id}")
    @Transactional
    public R<?> reject(@PathVariable Long id, @RequestParam Long operatorId) {
        OutboundOrder order = outboundOrderMapper.selectById(id);
        if (order == null) return R.error("出库单不存在");
        if (order.getStatus() != 0) return R.error("该出库单已审核或已拒绝");
        order.setStatus(2);
        order.setConfirmOperatorId(operatorId);
        order.setConfirmTime(LocalDateTime.now());
        outboundOrderMapper.updateById(order);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        OutboundOrder order = outboundOrderMapper.selectById(id);
        if (order != null && order.getStatus() == 1) return R.error("已审核的出库单不能删除");
        outboundOrderMapper.deleteById(id);
        return R.ok();
    }
}
