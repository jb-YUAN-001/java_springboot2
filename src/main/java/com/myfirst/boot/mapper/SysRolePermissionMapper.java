package com.myfirst.boot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myfirst.boot.entity.po.SysPermission;
import com.myfirst.boot.entity.po.SysRolePermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SysRolePermissionMapper extends BaseMapper<SysRolePermission> {

    /**
     * 根据角色ID联表查询权限列表（联表：sys_role_permission + sys_permission）
     */
    List<SysPermission> getPermsByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据用户ID查询权限标识字符串列表（用于鉴权）
     */
    List<String> getPermCodesByUserId(@Param("userId") Long userId);
}