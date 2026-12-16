# 实验七 · 图书管理系统

基于 **Spring Boot + MyBatis-Plus + Thymeleaf + MySQL** 的图书管理系统。后端提供 RESTful 风格接口，前端使用 **Axios** 异步调用；在原有图书借阅功能基础上，完成了统一异常处理与参数校验、图书上架/下架、多条件分页检索、借阅归还事务与业务约束、续借与逾期处理，以及 **JWT 无状态鉴权**改造。

> 演示账号：管理员 `admin / admin123`，读者 `zhangsan / 123456`、`lisi / 123456`（`lisi` 存在逾期记录，用于演示逾期场景；`wangwu` 已被禁用）。

## 一、技术栈

| 层次 | 技术 | 版本 / 说明 |
| --- | --- | --- |
| 开发语言 | Java | 17 |
| 后端框架 | Spring Boot | 3.3.5 |
| 持久层 | MyBatis-Plus | 3.5.9（BaseMapper、条件构造器、分页插件、逻辑删除） |
| 模板引擎 | Thymeleaf | Spring Boot Starter |
| 数据库 | MySQL | 8.0，utf8mb4 |
| 鉴权 | JWT（jjwt） | 0.12.6，HS256，令牌有效期 120 分钟 |
| 前后端交互 | Axios + RESTful API | 统一 JSON 响应 `code / message / data` |
| 参数校验 | Jakarta Bean Validation | `@Valid` + `@NotBlank` / `@Min` / `@Max` 等 |
| 接口文档 | springdoc-openapi（Swagger UI） | 2.6.0，支持 Bearer Token 调试 |
| 单元测试 | JUnit 5 + Mockito | spring-boot-starter-test，11 个核心业务测试 |
| 构建工具 | Maven | 3.9 |
| AI 规则 | Trae Rules | `.trae/rules/project_rules.md` |

## 二、功能说明

### 读者端

- 首页浏览上架图书，支持按 **书名、作者、ISBN、分类** 多条件组合检索与分页；
- 自助注册、登录，登录后获取 JWT，前端自动在请求头携带 `Authorization: Bearer <token>`；
- 借阅图书：校验账号状态、图书是否上架、库存、借阅上限（5 本）、重复借阅与逾期记录；
- 我的借阅：查看借阅记录、逾期天数与罚金，支持 **续借**（最多 2 次、每次 30 天）与归还；
- 逾期规则：应还日期早于今天即视为逾期，逾期图书不能续借，且读者在还清前不能继续借书。

### 管理员端

- 图书管理：多条件分页检索（书名 / 作者 / ISBN / 分类 / 上下架状态）、新增、编辑、上架、下架、逻辑删除；
- 读者管理：分页查询、新增、修改、启用 / 禁用、逻辑删除；
- 借阅管理：查看全部记录、按关键字检索、只看逾期记录、登记归还；
- **数据看板（创新扩展）**：馆藏与借阅总览、热门图书 Top 5、读者借阅排行、馆藏分类分布；
- 所有管理接口都需要管理员角色的 JWT，读者令牌访问返回 403。

### 权限控制

| 操作 | 游客 | 读者 | 管理员 |
| --- | --- | --- | --- |
| 浏览 / 搜索上架图书 | ✔ | ✔ | ✔ |
| 注册、登录 | ✔ | — | — |
| 借阅、续借、归还、我的借阅 | ✘ | ✔ | 管理员可代登记归还 |
| 图书上下架 / 编辑 / 删除 | ✘ | ✘ | ✔ |
| 读者管理、全部借阅、逾期列表 | ✘ | ✘ | ✔ |
| 数据看板 Dashboard | ✘ | ✘ | ✔ |

JWT 鉴权流程：登录成功签发令牌 → Axios 请求拦截器附加令牌 → `JwtAuthInterceptor` 解析并写入 `UserContext` → Service / Controller 校验角色 → 401 / 403 由全局异常处理器统一返回。

## 三、项目结构

完整结构图见 [docs/screenshots/00-项目结构图.png](docs/screenshots/00-项目结构图.png)。

```text
实验七/
├── pom.xml
├── README.md
├── project_rules.md                     # 课程项目 AI 规则（提交用）
├── .trae/rules/project_rules.md         # Trae 工作区规则
├── sql/library_exp7.sql                 # 建库建表与初始化数据
├── docs/
│   ├── openapi.json                     # Swagger / Apifox 接口文档
│   ├── 异常场景自测报告.html             # 14 项异常场景测试报告
│   ├── 创新扩展设计文档.md               # Dashboard 创新扩展完整设计文档
│   ├── AI使用记录.md                    # 关键提示词与用途说明
│   ├── video/功能演示.mp4                # 3 分 14 秒功能演示视频
│   └── screenshots/                     # 页面、看板、数据表、测试截图
├── src/test/java/.../BorrowServiceTest.java  # JUnit5 单元测试（11 项）
└── src/main/
    ├── java/com/example/library7/
    │   ├── Library7Application.java
    │   ├── common/                      # Result、BizException、全局异常、JWT 用户上下文、常量
    │   ├── config/                      # Swagger、MyBatis-Plus、JWT 拦截器、数据库迁移
    │   ├── controller/                  # Auth / Book / Reader / Borrow / Dashboard / Page
    │   ├── service/                     # 认证、图书、读者、借阅接口；impl 下为看板实现
    │   ├── mapper/                      # MyBatis-Plus Mapper、库存原子更新、逾期联查、看板统计
    │   ├── entity/                      # Admin / Reader / Book / BorrowRecord
    │   ├── dto/                         # 登录、注册、图书查询/保存、读者保存
    │   ├── vo/                          # LoginResponse、Dashboard 系列 VO
    │   └── util/                        # JwtUtil
    └── resources/
        ├── application.yml              # 数据源、JWT 密钥与有效期、Swagger
        ├── sql/                         # schema.sql / data.sql（启动自动初始化）
        ├── static/css/style.css
        ├── static/js/                   # Axios 封装、各页面脚本
        └── templates/                   # index / login / register / reader / admin
```

## 四、数据库设计

数据库名 `library_exp7`，共 4 张表：

| 表名 | 说明 | 关键字段 |
| --- | --- | --- |
| `admin` | 管理员 | id、username（唯一）、password、name、create_time |
| `reader` | 读者 | id、username（唯一）、password、name、phone、email、status、deleted、create_time |
| `book` | 图书 | id、title、author、isbn（唯一）、publisher、category、price、total_copies、available_copies、status、deleted、description |
| `borrow_record` | 借阅记录 | id、reader_id（外键）、book_id（外键）、borrow_date、due_date、return_date、status、renew_count、last_renew_time |

字段说明：

- `book.status`：`1` 上架、`0` 下架；读者端只查询上架图书。
- `book.deleted` / `reader.deleted`：逻辑删除标记，由 MyBatis-Plus `@TableLogic` 自动过滤。
- `borrow_record.renew_count`：已续借次数；`last_renew_time` 记录最近续借时间。
- 逾期天数和罚金不落库，由后端根据 `due_date`、`return_date` 实时计算（每天 0.50 元）。

关系：`reader 1 — N borrow_record N — 1 book`。

表数据截图：

| admin | reader |
| --- | --- |
| ![admin](docs/screenshots/11-数据表-admin.png) | ![reader](docs/screenshots/12-数据表-reader.png) |

| book | borrow_record |
| --- | --- |
| ![book](docs/screenshots/13-数据表-book.png) | ![borrow_record](docs/screenshots/14-数据表-borrow_record.png) |

建库脚本：[sql/library_exp7.sql](sql/library_exp7.sql)。启动时也会自动执行 `schema.sql` 与 `data.sql`，并通过 `DatabaseMigration` 为旧库补充新增字段。

## 五、RESTful 接口

统一返回结构：

```json
{ "code": 200, "message": "操作成功", "data": { } }
```

除登录、注册与公开图书查询外，其余接口需在请求头携带：

```text
Authorization: Bearer <登录接口返回的 token>
```

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | 登录，返回 `token` 与角色 | 公开 |
| POST | `/api/auth/register` | 读者注册 | 公开 |
| POST | `/api/auth/logout` | 退出登录 | 登录 |
| GET | `/api/auth/me` | 当前登录用户 | 公开 |
| GET | `/api/books` | 读者端多条件分页检索（title / author / isbn / category / page / size） | 公开 |
| GET | `/api/books/manage` | 管理端多条件分页检索，可按 status 筛选 | 管理员 |
| GET | `/api/books/stats` | 馆藏统计 | 公开 |
| GET | `/api/books/{id}` | 图书详情 | 公开 |
| POST | `/api/books` | 新增图书并上架 | 管理员 |
| PUT | `/api/books/{id}` | 编辑图书 | 管理员 |
| PUT | `/api/books/{id}/shelf` | 上架 | 管理员 |
| PUT | `/api/books/{id}/unshelf` | 下架 | 管理员 |
| DELETE | `/api/books/{id}` | 逻辑删除（有未归还记录时禁止） | 管理员 |
| GET | `/api/readers` | 分页查询读者 | 管理员 |
| POST | `/api/readers` | 新增读者（默认密码 123456） | 管理员 |
| PUT | `/api/readers/{id}` | 修改读者 / 启禁用 | 管理员 |
| DELETE | `/api/readers/{id}` | 逻辑删除读者 | 管理员 |
| POST | `/api/borrows?bookId=1` | 借阅图书 | 读者 |
| PUT | `/api/borrows/{id}/return` | 归还图书 | 读者本人 / 管理员 |
| PUT | `/api/borrows/{id}/renew` | 续借（最多 2 次） | 读者本人 / 管理员 |
| GET | `/api/borrows/my` | 我的借阅记录（含逾期天数、罚金） | 读者 |
| GET | `/api/borrows/overdue` | 逾期未还记录 | 管理员 |
| GET | `/api/borrows` | 全部借阅记录 | 管理员 |
| GET | `/api/dashboard?limit=5` | 看板聚合数据（总览 + 两类排行 + 分类分布） | 管理员 |
| GET | `/api/dashboard/overview` | 总览指标 | 管理员 |
| GET | `/api/dashboard/popular-books?limit=5` | 热门图书排行 | 管理员 |
| GET | `/api/dashboard/reader-ranking?limit=5` | 读者借阅排行 | 管理员 |
| GET | `/api/dashboard/category-distribution` | 馆藏分类分布 | 管理员 |

### 统一异常处理与参数校验

- 请求体使用 DTO + JSR-380 注解校验，查询参数使用 `@Min` / `@Max` 约束；
- 业务异常统一抛 `BizException(code, message)`；
- `GlobalExceptionHandler` 处理校验异常、类型错误、JSON 格式错误、数据库冲突、404、405 与系统异常；
- 前端 Axios 拦截器统一弹出后端 `message`，401 自动清理令牌并跳转登录页。

### Swagger 接口文档

启动后访问：<http://localhost:8081/swagger-ui.html>

Swagger 已配置 `bearerAuth`，点击 **Authorize** 填入登录返回的 token 即可调试受保护接口。

![Swagger](docs/screenshots/24-Swagger-JWT接口文档.png)

### Apifox 测试

1. 打开 Apifox，新建项目 → 导入 → 选择 `docs/openapi.json`（或填写 URL `http://localhost:8081/v3/api-docs`）；
2. 调用 `POST /api/auth/login` 获取 `data.token`；
3. 在 Apifox 环境变量中配置 `token`，请求头添加 `Authorization: Bearer {{token}}`；
4. 读者接口使用 `zhangsan`，管理员接口使用 `admin` 登录后的令牌。

## 六、运行步骤

1. 启动 MySQL，默认账号 `root / 123456`。如需修改，编辑 [application.yml](src/main/resources/application.yml)；
2. 数据库无需手工创建，连接串已配置 `createDatabaseIfNotExist=true`，建表、初始化数据与字段迁移自动完成；也可手动执行 `sql/library_exp7.sql`；
3. 启动项目：

```powershell
cd 实验七
mvn spring-boot:run
# 或打包运行
mvn -DskipTests package
java -jar target/library-exp7-1.0.0.jar
```

4. 访问地址：

| 地址 | 说明 |
| --- | --- |
| <http://localhost:8081/> | 首页（图书展示） |
| <http://localhost:8081/login> | 登录 |
| <http://localhost:8081/register> | 读者注册 |
| <http://localhost:8081/reader/borrows> | 我的借阅（读者） |
| <http://localhost:8081/admin> | 管理后台（管理员） |
| <http://localhost:8081/swagger-ui.html> | Swagger 接口文档 |

## 七、页面运行效果

| 首页（未登录） | 登录页 |
| --- | --- |
| ![home](docs/screenshots/01-首页-未登录.png) | ![login](docs/screenshots/02-登录页.png) |

| 读者注册 | 首页（读者登录） |
| --- | --- |
| ![register](docs/screenshots/03-注册页.png) | ![home-reader](docs/screenshots/04-首页-读者登录.png) |

| 我的借阅（旧版） | 管理员 · 图书管理（旧版） |
| --- | --- |
| ![my](docs/screenshots/05-我的借阅.png) | ![admin-books](docs/screenshots/06-管理员-图书管理.png) |

### 本次新增功能截图

| 管理端多条件检索与上下架 | 管理端逾期记录 |
| --- | --- |
| ![manage](docs/screenshots/20-管理端-图书多条件检索与上下架.png) | ![overdue-admin](docs/screenshots/21-管理端-逾期记录.png) |

| 读者续借与逾期信息 | 读者续借按钮 |
| --- | --- |
| ![reader-overdue](docs/screenshots/22-读者-续借与逾期信息.png) | ![renew](docs/screenshots/27-读者-续借按钮.png) |

| 续借成功 | 逾期借阅异常提示 |
| --- | --- |
| ![renew-ok](docs/screenshots/28-读者-续借成功.png) | ![borrow-error](docs/screenshots/23-读者-逾期借阅异常提示.png) |

| 异常场景联调自测（14 项） | Swagger JWT 文档 |
| --- | --- |
| ![test](docs/screenshots/25-异常场景-联调自测.png) | ![swagger](docs/screenshots/24-Swagger-JWT接口文档.png) |

### 创新扩展：数据统计 Dashboard

![dashboard](docs/screenshots/29-创新扩展-数据看板.png)

功能演示视频（3 分 14 秒）：[docs/video/功能演示.mp4](docs/video/功能演示.mp4)

完整测试报告：[docs/异常场景自测报告.html](docs/异常场景自测报告.html)。

## 八、异常场景联调自测

已覆盖以下场景，全部返回预期状态码与统一错误信息（详见测试报告截图）：

| 场景 | 状态码 | 响应 |
| --- | --- | --- |
| 未登录访问管理端 | 401 | 请先登录 |
| 读者越权访问管理端 | 403 | 仅管理员可以执行该操作 |
| 书名为空 / 库存为负 | 400 | `title：书名不能为空` 等字段级提示 |
| 页码 / 每页数量越界 | 400 | `page：页码必须大于 0；size：每页数量不能超过 100` |
| 重复借阅 | 409 | 您已借阅该书且尚未归还 |
| 超过借阅上限 | 409 | 最多同时借阅 5 本图书 |
| 借阅已下架图书 | 409 | 该图书已下架，暂不可借阅 |
| 第 3 次续借 | 409 | 已达到最大续借次数（2 次） |
| 逾期读者再次借阅 | 409 | 您存在逾期未还图书，请先归还后再借阅 |
| 逾期记录续借 | 409 | 图书已逾期，不能续借，请先归还 |
| 重复归还 | 409 | 该记录已归还，无需重复操作 |
| 查询已删除图书 | 404 | 图书不存在 |
| 请求体 JSON 格式错误 | 400 | 请求体格式不正确 |

## 九、创新扩展：数据统计 Dashboard

本次选择方向 **(2) 数据统计 Dashboard**，在管理后台新增“数据看板”页签。

实现内容：

- 总览指标：馆藏种类、馆藏册数、可借册数、注册读者、借阅中、逾期未还、累计借阅；
- 热门图书 Top 5：按历史借阅次数倒序；
- 读者借阅排行：累计借阅次数 + 当前借阅中数量；
- 馆藏分类分布：分类书目数、馆藏册数与占比条形图；
- 5 个管理员接口：`/api/dashboard` 聚合接口，以及 overview / popular-books / reader-ranking / category-distribution 独立接口；
- 前端使用原生 CSS 条形图，无额外图表库依赖；
- 新增 JUnit5 + Mockito 单元测试 11 项，覆盖借阅成功、上限、重复、逾期、下架、库存不足、归还、重复归还、续借等分支。

详细设计见 [docs/创新扩展设计文档.md](docs/创新扩展设计文档.md)。

| 材料 | 位置 |
| --- | --- |
| 设计文档 | [创新扩展设计文档.md](docs/创新扩展设计文档.md)、[PDF 版](docs/创新扩展设计文档.pdf)、[HTML 版](docs/创新扩展设计文档.html) |
| 看板截图 | [29-创新扩展-数据看板.png](docs/screenshots/29-创新扩展-数据看板.png) |
| 演示视频 | [功能演示.mp4](docs/video/功能演示.mp4)（3 分 14 秒） |
| 关键代码 | [DashboardController.java](src/main/java/com/example/library7/controller/DashboardController.java)、[DashboardServiceImpl.java](src/main/java/com/example/library7/service/impl/DashboardServiceImpl.java)、[DashboardMapper.java](src/main/java/com/example/library7/mapper/DashboardMapper.java) |
| 单元测试 | [BorrowServiceTest.java](src/test/java/com/example/library7/service/BorrowServiceTest.java) |

## 十、提交材料对照

| 题目 | 对应内容 |
| --- | --- |
| (1) 统一异常处理与参数校验 | `common/GlobalExceptionHandler.java`、`common/BizException.java`、`dto/BookSaveRequest.java`、`dto/BookQueryRequest.java`、`controller/BookController.java`；异常测试截图 `25-异常场景-联调自测.png` |
| (2) 事务管理与业务约束 | `service/BorrowService.java`（`@Transactional`、借阅上限、重复借阅、逾期校验）、`mapper/BookMapper.java`（原子扣减/回补库存）；截图 `23-读者-逾期借阅异常提示.png` |
| (3) 续借、逾期与 JWT 鉴权 | `service/BorrowService.java`（renew / overdue）、`util/JwtUtil.java`、`config/JwtAuthInterceptor.java`、`config/WebMvcConfig.java`、`entity/BorrowRecord.java`；截图 `21`、`22`、`27`、`28` |
| (4) 异常场景联调自测 | 上图 14 项测试报告；`docs/异常场景自测报告.html` |
| (5) project_rules.md、AI 使用记录、README | 根目录 `project_rules.md`、`.trae/rules/project_rules.md`、`docs/AI使用记录.md`、本 README 第十一节；代码仓库见第十二节 |
| 创新扩展（数据看板） | `controller/DashboardController.java`、`service/impl/DashboardServiceImpl.java`、`mapper/DashboardMapper.java`、`templates/admin/index.html`、`static/js/admin.js`；设计文档、看板截图与演示视频见第九节 |

## 十一、AI 使用说明

本项目在开发过程中使用了 Trae 的 AI 能力辅助完成，使用前已将课程 `project_rules.md` 放入 `.trae/rules/` 作为工作区规则，约束技术栈、包结构、命名、注释、异常与事务规范。

| 阶段 | AI 参与内容 | 人工处理 |
| --- | --- | --- |
| 需求梳理 | 帮助拆分 5 个小题，规划实体、接口与页面 | 提供课程要求与 project_rules.md，确认业务规则 |
| 后端开发 | 生成统一异常处理、DTO 校验、图书多条件分页、借阅事务、续借/逾期逻辑、JWT 工具与拦截器 | 检查事务边界、角色校验与返回结构，调整借阅上限 5 本、续借 2 次、罚金 0.5 元/天等参数 |
| 前端改造 | Axios 拦截器附加 Bearer Token、管理端多条件表单、上下架按钮、续借按钮与逾期展示 | 调整页面布局与提示文案，核对接口字段 |
| 测试 | 生成异常场景测试脚本与测试报告页面 | 在本机 MySQL 环境逐项运行，确认状态码与提示，补充截图 |
| 创新扩展 | 设计 Dashboard 聚合接口、统计 SQL、看板页面与 JUnit5 测试 | 确定统计口径，核对实际统计结果，调整图表样式，录制演示视频 |
| 文档 | 起草 README、设计文档、AI 使用记录与提交对照 | 核对截图路径、接口清单、视频时长与仓库地址 |

关键提示词与用途详见 [docs/AI使用记录.md](docs/AI使用记录.md)。AI 生成代码均经过人工阅读与运行验证，业务规则、测试结论与最终提交内容由本人确认。

## 十二、代码仓库

- GitHub：<https://github.com/169Java/library-exp7>

本地提交与推送：

```powershell
cd "d:\trae_project\exp05\实验七"
git add .
git commit -m "feat: 增加数据统计 Dashboard 与 JUnit5 单元测试 [AI-辅助]"
git push
```

课程要求提交至 Gitee；如使用 Gitee，可在 Gitee 新建同名空仓库后执行：

```powershell
git remote add gitee https://gitee.com/你的用户名/library-exp7.git
git push -u gitee main
```

## 十三、说明

- 课程演示项目为便于查看数据，密码以明文存储；生产环境应使用 BCrypt 等算法加密。
- JWT 密钥通过 `application.yml` 的 `jwt.secret` 配置，生产环境应使用环境变量 `JWT_SECRET` 注入。
- 借阅规则：借期 30 天，最多同时借阅 5 本，最多续借 2 次、每次 30 天；逾期每天罚金 0.50 元。
- 前端 Axios 使用本地 `static/js/axios.min.js`，无需联网即可运行。
- 旧库升级时，`DatabaseMigration` 会自动补充 `book.status`、`book.deleted`、`reader.deleted`、`borrow_record.renew_count`、`last_renew_time` 字段。
