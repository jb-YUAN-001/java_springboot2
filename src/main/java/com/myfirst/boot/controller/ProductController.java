package com.myfirst.boot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myfirst.boot.common.result.R;
import com.myfirst.boot.entity.po.Product;
import com.myfirst.boot.service.ProductService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/product")
@Api(tags = "产品信息")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 分页查询产品列表
     */
    @GetMapping("/page")
    public R<Page<Product>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<Product> page = productService.getProductPage(pageNum, pageSize, keyword);
        return R.ok(page);
    }

    /**
     * 根据ID查询产品详情
     */
    @GetMapping("/{id}")
    public R<Product> getById(@PathVariable Long id) {
        return R.ok(productService.getById(id));
    }

    /**
     * 新增产品
     */
    @PostMapping
    public R<Void> add(@RequestBody Product product) {
        productService.save(product);
        return R.ok();
    }

    /**
     * 修改产品信息
     */
    @PutMapping
    public R<Void> update(@RequestBody Product product) {
        productService.updateById(product);
        return R.ok();
    }

    /**
     * 根据ID单条删除
     */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        productService.removeById(id);
        return R.ok();
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/batch")
    public R<Void> deleteBatch(@RequestBody List<Long> ids) {
        productService.removeByIds(ids);
        return R.ok();
    }
}