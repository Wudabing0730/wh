package com.wms.module.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.R;
import com.wms.module.base.entity.WarehouseLocation;
import com.wms.module.base.mapper.WarehouseLocationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/base/location")
public class WarehouseLocationController {

    @Autowired
    private WarehouseLocationMapper locationMapper;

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
    public R<?> delete(@PathVariable Long id) {
        locationMapper.deleteById(id);
        return R.ok();
    }
}
