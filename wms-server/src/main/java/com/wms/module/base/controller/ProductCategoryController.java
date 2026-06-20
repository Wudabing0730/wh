package com.wms.module.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.R;
import com.wms.module.base.entity.ProductCategory;
import com.wms.module.base.mapper.ProductCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/base/category")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryMapper categoryMapper;

    @GetMapping("/list")
    public R<?> list() {
        List<ProductCategory> list = categoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getStatus, 1)
                        .orderByAsc(ProductCategory::getSortOrder));
        return R.ok(list);
    }

    @GetMapping("/tree")
    public R<?> tree() {
        List<ProductCategory> all = categoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getStatus, 1)
                        .orderByAsc(ProductCategory::getSortOrder));
        return R.ok(buildTree(all, null));
    }

    private List<ProductCategory> buildTree(List<ProductCategory> all, Long parentId) {
        List<ProductCategory> children = all.stream()
                .filter(c -> parentId == null ? c.getParentId() == null : parentId.equals(c.getParentId()))
                .toList();
        for (ProductCategory c : children) {
            List<ProductCategory> sub = buildTree(all, c.getCategoryId());
        }
        return children;
    }

    @PostMapping
    public R<?> save(@RequestBody ProductCategory category) {
        categoryMapper.insert(category);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody ProductCategory category) {
        categoryMapper.updateById(category);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return R.ok();
    }
}
