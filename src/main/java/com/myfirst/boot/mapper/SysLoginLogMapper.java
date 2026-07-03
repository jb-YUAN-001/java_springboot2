package com.myfirst.boot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myfirst.boot.entity.po.SysLoginLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {
}
