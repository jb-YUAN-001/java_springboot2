package com.myfirst.boot.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myfirst.boot.entity.po.Product;
import com.myfirst.boot.mapper.ProductMapper;
import com.myfirst.boot.service.ProductService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public Page<Product> getProductPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        // 名称模糊查询
        wrapper.like(StringUtils.isNotBlank(keyword), Product::getName, keyword);
        // 按创建时间倒序排列
        wrapper.orderByDesc(Product::getCreateTime);
        return this.page(page, wrapper);
    }
}
