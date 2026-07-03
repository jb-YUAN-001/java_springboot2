package com.myfirst.boot.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

// @ResponseBody // @ResponseBody注解表示该类中的方法返回的结果直接作为HTTP响应的内容，而不是被解析为视图名称。
// @Controller // @Controller注解表示该类是一个控制器类，负责处理HTTP请求并返回响应。

@Api(tags = "测试接口")
@RestController // @RestController注解是@Controller和@ResponseBody的组合注解，表示该类既是一个控制器类，又是一个RESTful风格的控制器，所有方法的返回值都会直接作为HTTP响应的内容。
public class Helloworld {

    // 直接注入Spring自动配置好的JdbcTemplate
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @ApiOperation("打招呼测试接口")
    @GetMapping("/hello01")
    public String sayHello(){
        return "Hello 测试接口";
    }

    @ApiOperation("数据库连接测试测试接口")
    @GetMapping("/testDb")
    public String testDbConnection() {
        // 直接使用注入的jdbcTemplate执行查询
        Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        return "数据库连接成功！查询结果：" + result;
    }

    @ApiOperation("查询sys_user表数据")
    @GetMapping("/testDbUser")
    public List<Map<String, Object>> testDbUser() {
        // 查询sys_user表所有数据
        String sql = "SELECT * FROM sys_user";
        return jdbcTemplate.queryForList(sql);
    }

}
