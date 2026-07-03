package com.myfirst.boot.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.myfirst.boot.entity.dto.LoginDTO;
import com.myfirst.boot.entity.dto.UserDTO;
import com.myfirst.boot.entity.dto.UserQueryDTO;
import com.myfirst.boot.entity.po.SysUser;

public interface SysUserService extends IService<SysUser> {
    // 登录返回token
    String login(LoginDTO loginDTO, String ip, String browser, String os);

    // 分页查询用户
    IPage<SysUser> pageUser(UserQueryDTO dto);

    // 新增用户
    void addUser(UserDTO dto);

    // 编辑用户
    void updateUser(UserDTO dto);

    // 启用/禁用账号
    void changeStatus(Long userId, Integer status);

    // 逻辑删除用户
    void deleteUser(Long userId);

    // 退出登录（简易：前端清空token，记录日志）
    void logout(String token);

    // ============ 新增：更新用户在线状态online ============
    void updateOnlineStatus(Long userId, Integer online);
}
