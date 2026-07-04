package com.myfirst.boot.service;

import java.util.Map;
import com.myfirst.boot.entity.dto.CommonTableQueryDTO;
import com.github.pagehelper.PageInfo;

public interface ICommonService {
    PageInfo<Map<String,Object>> commonQuery(CommonTableQueryDTO dto);
}