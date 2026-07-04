package com.myfirst.boot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;

import com.myfirst.boot.common.result.R;
import com.myfirst.boot.entity.po.SysPermission;
import com.myfirst.boot.entity.po.SysRole;
import com.myfirst.boot.service.SysRoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/role")
@Api(tags = "角色权限管理模块")
public class SysRoleController {

    @Autowired
    private SysRoleService roleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/list")
    @ApiOperation("分页查询角色列表")
    public R<IPage<SysRole>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName) {
        IPage<SysRole> page = roleService.pageQuery(pageNum, pageSize, roleName);
        return R.ok(page);
    }

    /**
     * 根据ID查询角色详情
     */
    @GetMapping("/{roleId}")
    @ApiOperation("根据ID查询角色详情")
    public R<SysRole> getById(@PathVariable Long roleId) {
        SysRole role = roleService.getById(roleId);
        return R.ok(role);
    }

    /**
     * 新增角色
     */
    @PostMapping
    @ApiOperation("新增角色")
    public R<Void> add(@RequestBody SysRole role) {
        roleService.addRole(role);
        return R.ok();
    }

    /**
     * 修改角色
     */
    @PutMapping
    @ApiOperation("修改角色")
    public R<Void> update(@RequestBody SysRole role) {
        roleService.updateRole(role);
        return R.ok();
    }

    /**
     * 删除角色（逻辑删除）
     */
    @DeleteMapping("/{roleId}")
    @ApiOperation("删除角色")
    public R<Void> delete(@PathVariable Long roleId) {
        roleService.deleteRole(roleId);
        return R.ok();
    }

    /**
     * 查询角色已绑定的权限列表（联表查询）
     */
    @GetMapping("/{roleId}/permissions")
    @ApiOperation("查询角色已绑定的权限列表")
    public R<List<SysPermission>> getRolePermissions(@PathVariable Long roleId) {
        List<SysPermission> perms = roleService.getPermsByRoleId(roleId);
        return R.ok(perms);
    }

    /**
     * 给角色批量分配权限
     * @param roleId 角色ID
     * @param permIds 权限ID集合
     */
    @PostMapping("/{roleId}/permissions")
    @ApiOperation("给角色批量分配权限")
    public R<Void> assignPermissions(
            @PathVariable Long roleId,
            @RequestBody List<Long> permIds) {
        roleService.assignPerms(roleId, permIds);
        return R.ok();
    }
}