package com.myfirst.boot.entity.dto;

import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Data
public class CommonTableQueryDTO {
    // 表名或者视图名
    @NotBlank(message = "表/视图名称不能为空")
    private String tableName;

    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum = 1;

    @Min(value = 1, message = "每页条数最小为1")
    private Integer pageSize = 10;

    // 排序参数 示例：id desc  / create_time asc
    private String order;
}