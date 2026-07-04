package com.myfirst.boot.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myfirst.boot.entity.po.SysPermission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {
}
