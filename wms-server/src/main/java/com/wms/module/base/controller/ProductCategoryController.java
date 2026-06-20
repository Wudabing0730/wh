package com.wms.module.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.R;
import com.wms.module.base.entity.Product;
import com.wms.module.base.entity.ProductCategory;
import com.wms.module.base.mapper.ProductCategoryMapper;
import com.wms.module.base.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/base/category")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryMapper categoryMapper;
    @Autowired
    private ProductMapper productMapper;

    @GetMapping("/list")
    public R<?> list() {
        List<ProductCategory> list = categoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getStatus, 1)
                        .orderByAsc(ProductCategory::getCategoryId));
        return R.ok(list);
    }

    @GetMapping("/tree")
    public R<?> tree() {
        List<ProductCategory> all = categoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getStatus, 1)
                        .orderByAsc(ProductCategory::getCategoryId));
        return R.ok(buildTree(all, null));
    }

    private List<ProductCategory> buildTree(List<ProductCategory> all, Long parentId) {
        List<ProductCategory> children = all.stream()
                .filter(c -> parentId == null ? c.getParentId() == null : parentId.equals(c.getParentId()))
                .toList();
        for (ProductCategory c : children) {
            c.setChildren(buildTree(all, c.getCategoryId()));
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
    @Transactional
    public R<?> delete(@PathVariable Long id) {
        Long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<ProductCategory>().eq(ProductCategory::getParentId, id));
        if (childCount > 0) {
            return R.error("该分类下有子分类，请先删除子分类");
        }
        Long productCount = productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, id));
        if (productCount > 0) {
            return R.error("该分类下有关联产品，请先移除产品");
        }
        categoryMapper.deleteById(id);
        return R.ok();
    }
}
