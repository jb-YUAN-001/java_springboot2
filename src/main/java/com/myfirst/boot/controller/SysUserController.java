package com.myfirst.boot.controller;

import com.myfirst.boot.common.result.R;
import com.myfirst.boot.entity.dto.LoginDTO;
import com.myfirst.boot.entity.dto.UserDTO;
import com.myfirst.boot.entity.dto.UserQueryDTO;
import com.myfirst.boot.entity.po.SysUser;
import com.myfirst.boot.service.SysUserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/system/user")
@Api(tags = "用户管理模块")
public class SysUserController {

    @Autowired
    private SysUserService userService;
    @Autowired
    private HttpServletRequest request;

    @PostMapping("/login")
    @ApiOperation("账号登录，返回Token")
    public R<String> login(@RequestBody LoginDTO loginDTO) {
        String ip = request.getRemoteAddr();
        String browser = request.getHeader("User-Agent");
        String token = userService.login(loginDTO, ip, browser, browser);
        return R.ok(token);
    }

    @PostMapping("/logout")
    @ApiOperation("退出登录")
    public R<?> logout(@RequestHeader("token") String token) {
        userService.logout(token);
        return R.ok();
    }

    @GetMapping("/page")
    @ApiOperation("分页查询用户列表")
    public R<IPage<SysUser>> page(UserQueryDTO dto) {
        IPage<SysUser> page = userService.pageUser(dto);
        return R.ok(page);
    }

    @PostMapping("/add")
    @ApiOperation("新增用户")
    public R<?> add(@RequestBody UserDTO dto) {
        userService.addUser(dto);
        return R.ok();
    }

    @PutMapping("/update")
    @ApiOperation("编辑用户")
    public R<?> update(@RequestBody UserDTO dto) {
        userService.updateUser(dto);
        return R.ok();
    }

    @PutMapping("/status/{userId}/{status}")
    @ApiOperation("启用/禁用账号")
    public R<?> changeStatus(@PathVariable Long userId, @PathVariable Integer status) {
        userService.changeStatus(userId, status);
        return R.ok();
    }

    @DeleteMapping("/{userId}")
    @ApiOperation("删除用户（逻辑删除）")
    public R<?> delete(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return R.ok();
    }

    @GetMapping("/{userId}")
    @ApiOperation("根据ID查询用户详情")
    public R<SysUser> getInfo(@PathVariable Long userId) {
        SysUser user = userService.getById(userId);
        return R.ok(user);
    }
}