package com.wms.module.inbound.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.R;
import com.wms.module.base.entity.Product;
import com.wms.module.base.mapper.ProductMapper;
import com.wms.module.inbound.entity.InboundOrder;
import com.wms.module.inbound.mapper.InboundOrderMapper;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.StockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/inbound/order")
public class InboundOrderController {

    @Autowired
    private InboundOrderMapper inboundOrderMapper;
    @Autowired
    private StockMapper stockMapper;
    @Autowired
    private ProductMapper productMapper;

    @GetMapping("/list")
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) Integer status,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(InboundOrder::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(InboundOrder::getOrderNo, keyword);
        }
        wrapper.orderByDesc(InboundOrder::getOrderTime);
        return R.ok(inboundOrderMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(inboundOrderMapper.selectById(id));
    }

    @PostMapping
    public R<?> save(@RequestBody InboundOrder order) {
        order.setOrderNo("IN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + System.nanoTime() % 100000);
        order.setStatus(0);
        order.setOrderTime(LocalDateTime.now());
        inboundOrderMapper.insert(order);
        return R.ok();
    }

    @PutMapping("/confirm/{id}")
    @Transactional
    public R<?> confirm(@PathVariable Long id, @RequestParam Long operatorId) {
        InboundOrder order = inboundOrderMapper.selectById(id);
        if (order == null) {
            return R.error("入库单不存在");
        }
        if (order.getStatus() != 0) {
            return R.error("该入库单已审核");
        }

        order.setStatus(1);
        order.setConfirmOperatorId(operatorId);
        order.setConfirmTime(LocalDateTime.now());
        inboundOrderMapper.updateById(order);

        int affected = stockMapper.update(null,
                new LambdaUpdateWrapper<Stock>()
                        .setSql("quantity = quantity + " + order.getQuantity())
                        .set(Stock::getLastUpdateTime, LocalDateTime.now())
                        .eq(Stock::getProductId, order.getProductId()));
        if (affected == 0) {
            Stock stock = new Stock();
            stock.setProductId(order.getProductId());
            stock.setQuantity(order.getQuantity());
            Product product = productMapper.selectById(order.getProductId());
            if (product != null) {
                stock.setLocationId(product.getDefaultLocationId());
            }
            stock.setLastUpdateTime(LocalDateTime.now());
            stockMapper.insert(stock);
        }
        return R.ok();
    }

    @PutMapping("/reject/{id}")
    @Transactional
    public R<?> reject(@PathVariable Long id, @RequestParam Long operatorId) {
        InboundOrder order = inboundOrderMapper.selectById(id);
        if (order == null) {
            return R.error("入库单不存在");
        }
        if (order.getStatus() != 0) {
            return R.error("该入库单已审核或已拒绝");
        }
        order.setStatus(2);
        order.setConfirmOperatorId(operatorId);
        order.setConfirmTime(LocalDateTime.now());
        inboundOrderMapper.updateById(order);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        InboundOrder order = inboundOrderMapper.selectById(id);
        if (order != null && order.getStatus() == 1) {
            return R.error("已审核的入库单不能删除");
        }
        inboundOrderMapper.deleteById(id);
        return R.ok();
    }
}
