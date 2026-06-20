package com.wms.module.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.R;
import com.wms.module.base.entity.Product;
import com.wms.module.base.mapper.ProductMapper;
import com.wms.module.inbound.entity.InboundOrder;
import com.wms.module.inbound.mapper.InboundOrderMapper;
import com.wms.module.outbound.entity.OutboundOrder;
import com.wms.module.outbound.mapper.OutboundOrderMapper;
import com.wms.module.stock.entity.BorrowRecord;
import com.wms.module.stock.entity.InventoryCheck;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.BorrowRecordMapper;
import com.wms.module.stock.mapper.InventoryCheckMapper;
import com.wms.module.stock.mapper.StockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/base/product")
public class ProductController {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private StockMapper stockMapper;
    @Autowired
    private InboundOrderMapper inboundOrderMapper;
    @Autowired
    private OutboundOrderMapper outboundOrderMapper;
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    @Autowired
    private InventoryCheckMapper inventoryCheckMapper;

    @GetMapping("/list")
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Product::getProductName, keyword)
                    .or().like(Product::getProductCode, keyword));
        }
        wrapper.eq(Product::getStatus, 1).orderByDesc(Product::getCreateTime);
        return R.ok(productMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/all")
    public R<?> all() {
        return R.ok(productMapper.selectList(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(productMapper.selectById(id));
    }

    @PostMapping
    public R<?> save(@RequestBody Product product) {
        productMapper.insert(product);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Product product) {
        productMapper.updateById(product);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public R<?> delete(@PathVariable Long id) {
        Long stockCount = stockMapper.selectCount(
                new LambdaQueryWrapper<Stock>().eq(Stock::getProductId, id));
        if (stockCount > 0) {
            return R.error("该产品存在库存记录，请先清空库存");
        }
        Long inboundCount = inboundOrderMapper.selectCount(
                new LambdaQueryWrapper<InboundOrder>().eq(InboundOrder::getProductId, id));
        Long outboundCount = outboundOrderMapper.selectCount(
                new LambdaQueryWrapper<OutboundOrder>().eq(OutboundOrder::getProductId, id));
        if (inboundCount > 0 || outboundCount > 0) {
            return R.error("该产品存在关联单据，请先处理相关单据");
        }
        Long borrowCount = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getProductId, id));
        Long checkCount = inventoryCheckMapper.selectCount(
                new LambdaQueryWrapper<InventoryCheck>().eq(InventoryCheck::getProductId, id));
        if (borrowCount > 0 || checkCount > 0) {
            return R.error("该产品存在关联记录，请先处理相关记录");
        }
        productMapper.deleteById(id);
        return R.ok();
    }
}
