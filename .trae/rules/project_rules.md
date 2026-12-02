# 项目规则：JavaEE 编程基础课程项目（通用）

本规则适用于《JavaEE 编程基础》课程所有项目开发环节。你在为本项目生成任何代码前，必须遵守以下约定；与本规则冲突的生成内容一律以本规则为准。

## 一、技术栈（不得自行更换）

- Java 17 + Spring Boot 3.x
- 持久层：MyBatis-Plus（禁止混用原生 JDBC 或其他 ORM）
- 数据库：MySQL 8.x
- 视图层：Thymeleaf（服务端渲染，不引入 Vue/React 等前端框架）
- 接口测试：Apifox；接口文档：Swagger（springdoc-openapi）
- 代码托管：Gitee

## 二、包结构（所有新增类必须放入对应包）

```
com.example.<项目名>
├── controller      // 接口层：只做参数接收、调用 Service、返回结果
├── service         // 业务接口
│   └── impl        // 业务实现：事务、业务规则全部在此层
├── mapper          // MyBatis-Plus Mapper 接口
├── entity          // 数据库实体类，与表一一对应
├── dto             // 前端传入的请求对象（UserDTO、OrderDTO 等）
├── vo              // 返回给前端的视图对象（UserVO、OrderVO 等）
├── common          // 通用组件：Result 统一返回、全局异常处理、分页封装
├── config          // 配置类（Swagger、MyBatis-Plus、JWT 等）
└── util            // 工具类（JwtUtil 等）
```

禁止把业务逻辑写在 Controller；禁止跨层调用（Controller 只能调 Service，Service 只能调 Mapper）。

## 三、命名规范

| 对象 | 规则 | 示例 |
|---|---|---|
| 类名 | 大驼峰，带层后缀 | `UserController`、`UserServiceImpl`、`UserMapper` |
| 方法名 | 小驼峰，动词开头 | `registerUser`、`getUserById` |
| 变量名 | 小驼峰，见名知义 | `createdTime`，禁止 `a`、`temp2` |
| 常量 | 全大写 + 下划线 | `MAX_PAGE_SIZE = 100` |
| 数据库表 | 小写 + 下划线 | `user`、`order_record` |
| 数据库字段 | 小写 + 下划线 | `user_id`、`created_at` |
| REST 路径 | 复数名词 + 小写连字符 | `/api/users`、`/api/users/{id}/orders` |
| 返回统一结构 | `Result<T>`：code / message / data | — |

## 四、注释规范

- 每个类顶部必须有 Javadoc：一句话说明职责 + `@author`（写学生本人姓名）+ 日期。禁止把"作者"写成 AI。
- Service 接口每个方法必须有 Javadoc：说明业务含义、参数、返回、可能抛出的业务异常。
- 核心业务逻辑（业务规则判断、事务边界、状态流转）处必须有中文行注释说明"为什么这么做"。
- 禁止生成大段复述代码的无效注释；AI 生成代码中的英文注释须改写为中文。

## 五、代码风格

- 缩进 4 空格，UTF-8 编码，`{` 不换行。
- Controller 方法返回统一 `Result<T>`，禁止直接返回实体或 Map。
- 所有写操作接口必须做参数校验：DTO 上用 `@NotNull` / `@NotBlank` / `@Min` 等 JSR-380 注解 + Controller `@Validated`，禁止在 Service 里手写 if 判空替代校验注解。
- 异常统一由 `@RestControllerAdvice` 全局处理：业务异常抛自定义 `BizException(code, message)`，禁止在 Controller 里 try-catch 后返回拼装的错误 Result。
- 事务边界：`@Transactional` 只允许加在 Service 实现层方法上（该层是本项目的事务规范层），禁止加在 Controller 或 Mapper 上。
- 禁止出现魔法值，统一提取为常量或枚举。
- 逻辑删除用 `deleted` 标志字段，禁止物理 delete。

## 六、Git 提交规范

- 提交信息格式：`<type>: <描述>`，type 取 `feat / fix / docs / refactor / test / chore`，一次提交只做一件事。
- 提交信息末尾必须标注 AI 参与程度：`[AI-生成]`（整段由 AI 生成并采用）、`[AI-辅助]`（AI 提供参考、本人改写）、`[人工]`。
- 示例：`feat: 实现用户登录接口与参数校验 [AI-辅助]`。
