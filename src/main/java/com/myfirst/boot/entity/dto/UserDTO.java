package com.myfirst.boot.entity.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long userId;
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private Integer status;
    private Integer online;
}
