package com.myfirst.boot.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.myfirst.boot.entity.po.SysPermission;
import com.myfirst.boot.entity.po.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    /**
     * 分页查询角色列表
     */
    IPage<SysRole> pageQuery(Integer pageNum, Integer pageSize, String roleName);

    /**
     * 新增角色
     */
    boolean addRole(SysRole role);

    /**
     * 修改角色
     */
    boolean updateRole(SysRole role);

    /**
     * 删除角色（逻辑删除）
     */
    boolean deleteRole(Long roleId);

    /**
     * 根据角色ID查询关联的权限列表（联表查询）
     */
    List<SysPermission> getPermsByRoleId(Long roleId);

    /**
     * 给角色分配权限（先删后增，事务保证）
     */
    boolean assignPerms(Long roleId, List<Long> permIds);
}