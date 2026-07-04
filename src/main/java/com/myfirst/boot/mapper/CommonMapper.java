package com.myfirst.boot.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

public interface CommonMapper {
    // 获取分页数据，返回Map动态适配任意表的字段结构
    List<Map<String, Object>> selectByTableName(@Param("tableName") String tableName,
                                                @Param("orderSql") String orderSql,
                                                @Param("offset") long offset,
                                                @Param("pageSize") Integer pageSize);
    // 查询总条数
    Long selectTotalCount(@Param("tableName") String tableName);
}