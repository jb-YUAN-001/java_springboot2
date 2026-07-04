package com.myfirst.boot.service.impl;

import com.github.pagehelper.PageInfo;
import com.myfirst.boot.config.TableWhiteConfig;
import com.myfirst.boot.entity.dto.CommonTableQueryDTO;
import com.myfirst.boot.mapper.CommonMapper;
import com.myfirst.boot.service.ICommonService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class CommonServiceImpl implements ICommonService {

    @Resource
    private CommonMapper commonMapper;
    // 排序正则：仅允许 字段名 + asc/desc，拦截排序位置的注入字符
    private static final Pattern ORDER_PATTERN = Pattern.compile("^[a-zA-Z0-9_,.\\s]*(asc|desc)?$",Pattern.CASE_INSENSITIVE);

    @Override
    public PageInfo<Map<String, Object>> commonQuery(CommonTableQueryDTO dto) {
        // 第一步校验表白名单
        if(!TableWhiteConfig.ALLOW_TABLE.contains(dto.getTableName())){
            throw new RuntimeException("禁止查询该表/视图，不在白名单范围");
        }
        String orderSql = "";
        // 第二步校验排序语句合法性
        if(StringUtils.hasText(dto.getOrder())){
            if(!ORDER_PATTERN.matcher(dto.getOrder()).matches()){
                throw new RuntimeException("排序参数存在非法字符");
            }
            orderSql = dto.getOrder();
        }
        long offset = (long) (dto.getPageNum()-1) * dto.getPageSize();
        List<Map<String,Object>> records = commonMapper.selectByTableName(dto.getTableName(),orderSql,offset,dto.getPageSize());
        Long total = commonMapper.selectTotalCount(dto.getTableName());
        // 手动组装分页结果
        PageInfo<Map<String,Object>> pageInfo = new PageInfo<>();
        pageInfo.setList(records);
        pageInfo.setPageNum(dto.getPageNum());
        pageInfo.setPageSize(dto.getPageSize());
        pageInfo.setTotal(total);
        pageInfo.setPages((int)Math.ceil((double)total / dto.getPageSize()));
        return pageInfo;
    }
}
