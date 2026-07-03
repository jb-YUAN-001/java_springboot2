# idea_demo1 SpringBoot 后端项目
基于Spring Boot搭建的综合后端服务项目，整合了权限安全、Redis、WebSocket、MyBatis-Plus、接口文档、跨域、异步任务等常用后端能力，内置多业务控制器，可用于日常业务开发、即时通讯、文件上传等场景。

## 目录结构说明
```text
idea_demo1
├── .idea # IDEA 编辑器专属配置目录，本地 IDE 配置，无需提交团队统一配置时可忽略
├── .mvn # Maven 包装器相关配置，保证不同环境 Maven 版本一致性
├── src
│ ├── main
│ │ ├── java/com/myfirst/boot
│ │ │ ├── common # 通用模块：全局异常处理、统一返回封装、常量、工具类等公共代码
│ │ │ ├── config # 各类框架配置类
│ │ │ │ ├── AsyncConfig # 异步任务线程池配置
│ │ │ │ ├── CorsConfig # 全局跨域配置，解决前端跨域请求问题
│ │ │ │ ├── Knife4jConfig # Knife4j (Swagger 增强版) 接口文档配置
│ │ │ │ ├── MyBatisPlusConfig # MyBatis-Plus 分页、主键策略等配置
│ │ │ │ ├── RedisConfig # Redis 序列化、缓存相关配置
│ │ │ │ ├── SecurityConfig # SpringSecurity 权限认证、安全拦截配置
│ │ │ │ ├── WebConfig # Web 全局配置，如消息转换器、静态资源映射等
│ │ │ │ └── WebSocketConfig # WebSocket 连接配置，支撑实时通讯功能
│ │ │ ├── controller # 接口控制层，对外暴露 HTTP 接口
│ │ │ │ ├── ChatController # 聊天业务接口
│ │ │ │ ├── FileUploadController # 文件上传下载相关接口
│ │ │ │ ├── Helloworld # 测试演示接口
│ │ │ │ ├── IngestController # 数据录入相关接口
│ │ │ │ ├── ProductController # 商品业务接口
│ │ │ │ └── SysUserController # 系统用户模块接口
│ │ │ ├── entity # 数据库实体类，映射数据表结构
│ │ │ ├── mapper # MyBatis/MyBatis-Plus Mapper 接口，数据库 DAO 层
│ │ │ ├── model # 请求 VO、返回 VO、DTO、枚举等传输模型
│ │ │ ├── redis # Redis 操作封装、缓存自定义工具与 key 常量
│ │ │ ├── repo # 可用于存放自定义仓储层、非 Mybatis 的数据访问代码
│ │ │ ├── scheduler # 定时调度基础配置
│ │ │ ├── service # 业务逻辑服务层，拆分复杂业务代码
│ │ │ ├── task # 定时任务、异步任务具体业务实现
│ │ │ ├── websocket # WebSocket 业务处理器、会话管理代码
│ │ │ └── MainApplication # SpringBoot 项目启动主类
│ │ └── resources # 项目资源目录，存放 yml 配置、mapper XML、静态资源等
│ └── test # 单元测试代码目录
```
## 技术栈清单
1. 基础框架：Spring Boot
2. ORM框架：MyBatis-Plus，简化MySQL数据库操作
3. 权限框架：Spring Security 实现登录鉴权、接口权限管控
4. 缓存：Redis，实现缓存、分布式锁、会话缓存
5. 接口文档：Knife4j，可视化调试后端接口
6. 实时通信：原生WebSocket
7. 构建工具：Maven

## 环境前置要求
- JDK 版本：推荐JDK17 / JDK8（根据项目pom配置保持一致）
- Maven：3.6+
- MySQL：8.x 适配项目数据库
- Redis：本地或远程部署可用的Redis服务

## 部署&启动步骤
### 1. 配置修改
打开`resources`目录下配置文件（application.yml / application-dev.yml等），完成下述配置修改：
- MySQL数据库地址、账号、密码、数据库名
- Redis连接地址、端口、密码
- 文件上传存储路径等个性化参数

### 2. Maven依赖安装
IDEA打开项目，等待Maven自动拉取依赖；若拉取失败，自行切换国内Maven镜像源。

### 3. 启动项目
直接运行`com.myfirst.boot.MainApplication`主类即可启动后端服务。

### 4. 访问接口文档
项目正常启动后，浏览器访问Knife4j文档地址：http://localhost: 服务端口 /doc.html
就可以在线浏览全部接口、进行接口调试。

## 开发规范参考
1. 数据库交互代码统一放置`mapper`层，复杂业务下沉到`service`层，controller仅做参数校验与结果返回；
2. 前端入参、出参尽量放到`model`包划分DTO/VO，禁止直接把数据库entity返回前端；
3. 定时业务写在`scheduler`、`task`目录；实时聊天逻辑统一维护在`websocket`目录；
4. 通用工具、全局拦截器、统一异常处理统一收纳在`common`文件夹。

## 常见问题排查
1. 跨域报错：优先检查`CorsConfig`跨域放行配置；
2. Redis连接失败：核对Redis服务状态以及yml配置的连接参数；
3. WebSocket连接失败：检查`WebSocketConfig`的端口、拦截放行规则；
4. 接口无权限：前往`SecurityConfig`调整Security的接口放行策略。
