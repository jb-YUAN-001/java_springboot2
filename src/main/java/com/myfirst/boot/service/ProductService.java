package com.myfirst.boot.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.myfirst.boot.entity.po.Product;

public interface ProductService extends IService<Product> {

    /**
     * 分页查询产品列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param keyword 产品名称模糊查询
     */
    Page<Product> getProductPage(Integer pageNum, Integer pageSize, String keyword);
}
