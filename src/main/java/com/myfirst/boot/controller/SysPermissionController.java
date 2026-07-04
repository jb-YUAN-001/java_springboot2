package com.myfirst.boot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.myfirst.boot.common.result.R;
import com.myfirst.boot.entity.po.SysPermission;
import com.myfirst.boot.service.SysPermissionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/permission")
@Api(tags = "权限管理模块")
public class SysPermissionController {

    @Autowired
    private SysPermissionService permissionService;

    /**
     * 分页查询权限列表（权限管理页面使用）
     */
    @GetMapping("/list")
    @ApiOperation("分页查询权限列表")
    public R<IPage<SysPermission>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String permName) {
        IPage<SysPermission> page = permissionService.pageQuery(pageNum, pageSize, permName);
        return R.ok(page);
    }

    /**
     * 查询全量权限列表（角色分配权限弹窗使用，仅返回未删除数据）
     */
    @GetMapping("/all")
    @ApiOperation("查询全量权限列表")
    public R<List<SysPermission>> getAll() {
        List<SysPermission> list = permissionService.getAllPermList();
        return R.ok(list);
    }

    /**
     * 根据ID查询权限详情
     */
    @GetMapping("/{permId}")
    @ApiOperation("根据ID查询权限详情")
    public R<SysPermission> getById(@PathVariable Long permId) {
        SysPermission permission = permissionService.getById(permId);
        return R.ok(permission);
    }

    /**
     * 新增权限
     */
    @PostMapping
    @ApiOperation("新增权限")
    public R<Void> add(@RequestBody SysPermission permission) {
        permissionService.addPermission(permission);
        return R.ok();
    }

    /**
     * 修改权限
     */
    @PutMapping
    @ApiOperation("修改权限")
    public R<Void> update(@RequestBody SysPermission permission) {
        permissionService.updatePermission(permission);
        return R.ok();
    }

    /**
     * 删除权限（逻辑删除）
     */
    @DeleteMapping("/{permId}")
    @ApiOperation("删除权限")
    public R<Void> delete(@PathVariable Long permId) {
        permissionService.deletePermission(permId);
        return R.ok();
    }
}
