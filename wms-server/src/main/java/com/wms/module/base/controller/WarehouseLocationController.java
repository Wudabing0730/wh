package com.wms.module.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.R;
import com.wms.module.base.entity.Product;
import com.wms.module.base.entity.WarehouseLocation;
import com.wms.module.base.mapper.ProductMapper;
import com.wms.module.base.mapper.WarehouseLocationMapper;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.StockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/base/location")
public class WarehouseLocationController {

    @Autowired
    private WarehouseLocationMapper locationMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private StockMapper stockMapper;

    @GetMapping("/list")
    public R<?> list() {
        return R.ok(locationMapper.selectList(
                new LambdaQueryWrapper<WarehouseLocation>().eq(WarehouseLocation::getStatus, 1)));
    }

    @PostMapping
    public R<?> save(@RequestBody WarehouseLocation location) {
        locationMapper.insert(location);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody WarehouseLocation location) {
        locationMapper.updateById(location);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public R<?> delete(@PathVariable Long id) {
        Long productCount = productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getDefaultLocationId, id));
        if (productCount > 0) {
            return R.error("该库位被产品设为默认库位，请先修改产品信息");
        }
        Long stockCount = stockMapper.selectCount(
                new LambdaQueryWrapper<Stock>().eq(Stock::getLocationId, id));
        if (stockCount > 0) {
            return R.error("该库位下存在库存记录，请先移走库存");
        }
        locationMapper.deleteById(id);
        return R.ok();
    }
}
