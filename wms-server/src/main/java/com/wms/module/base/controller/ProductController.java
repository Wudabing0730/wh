package com.wms.module.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.R;
import com.wms.module.base.entity.Product;
import com.wms.module.base.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/base/product")
public class ProductController {

    @Autowired
    private ProductMapper productMapper;

    @GetMapping("/list")
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getProductName, keyword)
                   .or().like(Product::getProductCode, keyword);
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
    public R<?> delete(@PathVariable Long id) {
        productMapper.deleteById(id);
        return R.ok();
    }
}
