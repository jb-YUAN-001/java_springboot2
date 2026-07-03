package com.myfirst.boot.entity.dto;

import lombok.Data;

@Data
public class UserQueryDTO {
    private Long pageNum = 1L;
    private Long pageSize = 10L;
    private String username;
    private String nickname;
    private Integer online;
    private Integer status;
}
