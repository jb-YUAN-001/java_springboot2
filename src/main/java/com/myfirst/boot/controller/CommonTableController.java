package com.myfirst.boot.controller;

import com.github.pagehelper.PageInfo;
import com.myfirst.boot.common.result.R;
import com.myfirst.boot.entity.dto.CommonTableQueryDTO;
import com.myfirst.boot.service.ICommonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/system/commonquery")
@Api("通用查询")
public class CommonTableController {
    @Resource
    private ICommonService commonService;

    @PostMapping("/pagequery")
    @ApiOperation("分页查询")
    public R<PageInfo<Map<String,Object>>> universalTableQuery(@Validated @RequestBody CommonTableQueryDTO dto){
        PageInfo<Map<String, Object>> pageData = commonService.commonQuery(dto);
        return R.ok(pageData);
    }
}
