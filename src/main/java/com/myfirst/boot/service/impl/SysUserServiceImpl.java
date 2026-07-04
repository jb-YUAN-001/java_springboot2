package com.myfirst.boot.service.impl;

import com.myfirst.boot.common.utils.JwtUtil;
import com.myfirst.boot.common.utils.RsaPasswordDecoder;
import com.myfirst.boot.entity.dto.LoginDTO;
import com.myfirst.boot.entity.dto.UserDTO;
import com.myfirst.boot.entity.dto.UserQueryDTO;
import com.myfirst.boot.entity.po.SysLoginLog;
import com.myfirst.boot.entity.po.SysUser;
import com.myfirst.boot.entity.po.SysUserRole;
import com.myfirst.boot.mapper.SysLoginLogMapper;
import com.myfirst.boot.mapper.SysUserMapper;
import com.myfirst.boot.mapper.SysUserRoleMapper;
import com.myfirst.boot.service.SysUserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private SysLoginLogMapper loginLogMapper;
    @Autowired
    private HttpServletRequest request;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String login(LoginDTO loginDTO, String ip, String browser, String os) {
        // 查询用户
        SysUser user = baseMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, loginDTO.getUsername()));
        SysLoginLog log = new SysLoginLog();
        log.setUsername(loginDTO.getUsername());
        log.setLoginIp(ip);
        log.setBrowser(browser);
        log.setOs(os);
        log.setLoginTime(LocalDateTime.now());
        String rawPassword = RsaPasswordDecoder.passwordDecoder(loginDTO.getPassword());
//        System.out.println(rawPassword + "密码");

        if (user == null) {
            log.setStatus(0);
            log.setMsg("账号不存在");
            loginLogMapper.insert(log);
            throw new RuntimeException("账号或密码错误");
        }
        if (user.getStatus() == 0) {
            log.setStatus(0);
            log.setMsg("账号已被禁用");
            loginLogMapper.insert(log);
            throw new RuntimeException("账号已禁用");
        }
        if (!rawPassword.equals(user.getPassword())) {
            log.setStatus(0);
            log.setMsg("密码错误");
            loginLogMapper.insert(log);
            throw new RuntimeException("账号或密码错误");
        }
        /** !passwordEncoder.matches(rawPassword, user.getPassword())
         * if (!loginDTO.getPassword().equals(user.getPassword())) {
            log.setStatus(0);
            log.setMsg("密码错误");
            loginLogMapper.insert(log);
            throw new RuntimeException("账号或密码错误");
        } */
        // 登录成功
        String token = jwtUtil.generateToken(user.getUserId());
        log.setUserId(user.getUserId());
        log.setStatus(1);
        log.setMsg("登录成功");
        loginLogMapper.insert(log);
        loginLogMapper.insert(log);
        return token;
    }

    @Override
    public IPage<SysUser> pageUser(UserQueryDTO dto) {
        Page<SysUser> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return baseMapper.selectPage(page, Wrappers.<SysUser>lambdaQuery()
                .like(dto.getUsername() != null, SysUser::getUsername, dto.getUsername())
                .like(dto.getNickname() != null, SysUser::getNickname, dto.getNickname())
                .eq(dto.getStatus() != null, SysUser::getStatus, dto.getStatus())
                .orderByDesc(SysUser::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(UserDTO dto) {
        // 校验账号唯一
        long count = count(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        // BCrypt加密密码
        // user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPassword(dto.getPassword());
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(1);
        save(user);

        // 绑定角色
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            for (Long roleId : dto.getRoleIds()) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(user.getUserId());
                ur.setRoleId(roleId);
                sysUserRoleMapper.insert(ur);
            }
        }
    }

    @Override
    public void updateUser(UserDTO dto) {
        SysUser user = getById(dto.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 编辑不修改密码
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus());
        updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOnlineStatus(Long userId, Integer online) {
        // 只更新在线状态+更新时间，过滤已逻辑删除用户
        update(Wrappers.<SysUser>lambdaUpdate()
                .set(SysUser::getOnline, online)
                .set(SysUser::getUpdateTime, LocalDateTime.now())
                .eq(SysUser::getUserId, userId)
                .eq(SysUser::getDelFlag, 0));
    }

    @Override
    public void changeStatus(Long userId, Integer status) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public void deleteUser(Long userId) {
        removeById(userId);
    }

    @Override
    public void logout(String token) {
        // 简单实现：前端删除token，可扩展Redis黑名单
    }
}