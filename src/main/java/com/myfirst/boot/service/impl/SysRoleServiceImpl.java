package com.myfirst.boot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myfirst.boot.entity.po.SysPermission;
import com.myfirst.boot.entity.po.SysRole;
import com.myfirst.boot.entity.po.SysRolePermission;
import com.myfirst.boot.mapper.SysRoleMapper;
import com.myfirst.boot.mapper.SysRolePermissionMapper;
import com.myfirst.boot.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Autowired
    private SysRolePermissionMapper rolePermissionMapper;

    @Override
    public IPage<SysRole> pageQuery(Integer pageNum, Integer pageSize, String roleName) {
        Page<SysRole> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(roleName)) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        wrapper.orderByDesc(SysRole::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public boolean addRole(SysRole role) {
        // 角色标识唯一校验
        long count = this.count(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, role.getRoleCode()));
        if (count > 0) {
            throw new RuntimeException("角色标识已存在，请勿重复添加");
        }
        return this.save(role);
    }

    @Override
    public boolean updateRole(SysRole role) {
        // 角色标识唯一校验（排除自身）
        long count = this.count(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, role.getRoleCode())
                .ne(SysRole::getRoleId, role.getRoleId()));
        if (count > 0) {
            throw new RuntimeException("角色标识已存在，请修改");
        }
        return this.updateById(role);
    }

    @Override
    public boolean deleteRole(Long roleId) {
        // 逻辑删除角色，可同步删除关联表数据
        boolean result = this.removeById(roleId);
        if (result) {
            rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                    .eq(SysRolePermission::getRoleId, roleId));
        }
        return result;
    }

    @Override
    public List<SysPermission> getPermsByRoleId(Long roleId) {
        // 调用Mapper联表查询
        return rolePermissionMapper.getPermsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignPerms(Long roleId, List<Long> permIds) {
        // 1. 先删除该角色原有所有权限关联
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, roleId));

        // 2. 批量插入新的权限关联
        if (permIds == null || permIds.isEmpty()) {
            return true;
        }

        List<SysRolePermission> list = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Long permId : permIds) {
            SysRolePermission rp = new SysRolePermission();
            rp.setRoleId(roleId);
            rp.setPermId(permId);
            rp.setCreateTime(now);
            list.add(rp);
        }

        // 批量插入
        for (SysRolePermission rp : list) {
            rolePermissionMapper.insert(rp);
        }
        return true;
    }
}