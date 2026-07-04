package com.myfirst.boot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myfirst.boot.entity.po.SysPermission;
import com.myfirst.boot.entity.po.SysRolePermission;
import com.myfirst.boot.mapper.SysPermissionMapper;
import com.myfirst.boot.mapper.SysRolePermissionMapper;
import com.myfirst.boot.service.SysPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    @Autowired
    private SysRolePermissionMapper rolePermissionMapper;

    @Override
    public IPage<SysPermission> pageQuery(Integer pageNum, Integer pageSize, String permName) {
        Page<SysPermission> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(permName)) {
            wrapper.like(SysPermission::getPermName, permName);
        }
        wrapper.orderByAsc(SysPermission::getParentId).orderByAsc(SysPermission::getPermId);
        return this.page(page, wrapper);
    }

    @Override
    public List<SysPermission> getAllPermList() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getDelFlag, 0);
        wrapper.orderByAsc(SysPermission::getParentId).orderByAsc(SysPermission::getPermId);
        return this.list(wrapper);
    }

    @Override
    public boolean addPermission(SysPermission permission) {
        // 权限标识全局唯一校验
        long count = this.count(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getPermCode, permission.getPermCode()));
        if (count > 0) {
            throw new RuntimeException("权限标识已存在，请勿重复添加");
        }
        return this.save(permission);
    }

    @Override
    public boolean updatePermission(SysPermission permission) {
        // 权限标识唯一校验（排除自身）
        long count = this.count(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getPermCode, permission.getPermCode())
                .ne(SysPermission::getPermId, permission.getPermId()));
        if (count > 0) {
            throw new RuntimeException("权限标识已存在，请修改");
        }
        return this.updateById(permission);
    }

    @Override
    public boolean deletePermission(Long permId) {
        // 逻辑删除权限，同步清理角色-权限关联表，避免脏数据
        boolean result = this.removeById(permId);
        if (result) {
            rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                    .eq(SysRolePermission::getPermId, permId));
        }
        return result;
    }
}
