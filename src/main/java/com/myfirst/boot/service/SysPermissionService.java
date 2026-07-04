package com.myfirst.boot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.myfirst.boot.entity.po.SysPermission;

import java.util.List;

public interface SysPermissionService extends IService<SysPermission> {

    /**
     * 分页查询权限列表
     */
    IPage<SysPermission> pageQuery(Integer pageNum, Integer pageSize, String permName);

    /**
     * 查询所有未删除的权限列表（用于角色分配权限）
     */
    List<SysPermission> getAllPermList();

    /**
     * 新增权限
     */
    boolean addPermission(SysPermission permission);

    /**
     * 修改权限
     */
    boolean updatePermission(SysPermission permission);

    /**
     * 删除权限（逻辑删除）
     */
    boolean deletePermission(Long permId);
}