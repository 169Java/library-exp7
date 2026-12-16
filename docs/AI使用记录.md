# AI 使用记录

> 项目：实验七 · 图书管理系统  
> 使用工具：Trae AI（代码生成与调试辅助）  
> 使用日期：2026-12-02、2026-12-16  
> 规则文件：`project_rules.md`（同时放入 `.trae/rules/project_rules.md`）

## 一、使用概况

本项目在原有图书管理系统基础上进行功能增强。使用 AI 前，先将课程提供的 `project_rules.md` 放入项目 `.trae/rules/` 目录，约束技术栈、包结构、命名、注释、统一返回、异常处理与事务边界。AI 主要用于代码起草、接口设计、测试脚本和文档整理；业务规则、测试结果和最终提交内容由本人确认。

| 统计项 | 说明 |
| --- | --- |
| AI 参与环节 | 需求拆分、后端接口、前端交互、测试脚本、README 与提交材料 |
| AI 生成代码 | 统一异常处理、DTO 校验、图书分页/上下架、借阅事务、续借/逾期、JWT 工具与拦截器、Axios 令牌处理、Dashboard 统计接口与看板页面、JUnit5 测试草稿 |
| 人工修改 | 业务参数、统计口径、页面字段与文案、数据库迁移、测试数据、截图、演示视频、运行验证 |
| 未使用 AI 的部分 | 课程要求与规则原文、本机环境配置、最终验收与提交 |

## 二、关键提示词与用途

| 序号 | 关键提示词（摘要） | 用途 | 采用情况 |
| --- | --- | --- | --- |
| 1 | “帮我建立一个新的项目实验七并打开，后面完成一个图书管理系统……前端 Thymeleaf，后端 Spring Boot + MyBatis-Plus，数据库 MySQL，接口 RESTful，前端 Axios 异步调用” | 搭建初始项目：实体、Mapper、Service、Controller、Thymeleaf 页面与 Axios 脚本 | 采用基础框架；后续人工核对页面与接口字段 |
| 2 | “这个数据库的表格 我如果要选择自己截图 我该怎么操作” | 获取 MySQL Workbench / 命令行截图步骤 | 按步骤在本机数据库执行并截图 |
| 3 | “接口可通过 Apifox 测试通过 我需要交什么” | 明确 Apifox 测试截图、导入文件与测试报告等提交材料 | 采用材料清单，安装 Apifox 后自行测试截图 |
| 4 | “提供 Swagger 接口文档；代码提交至 Gitee。提交实现效果截图及项目的 README.md 文件” | 整理 Swagger、仓库与 README 的提交要求 | 采用，补充仓库操作与截图索引 |
| 5 | “请为项目《图书管理系统》设置 Trae 的 AI 规则（Rules），并完成：图书管理接口（上架/编辑/下架、多条件分页检索）、统一异常处理与参数校验；借阅归还事务与业务约束；续借、逾期处理；JWT 鉴权改造；异常场景联调自测；提交 project_rules.md、AI 使用记录与 README” | 核心开发：异常与校验、图书管理、事务与约束、续借逾期、JWT、测试与文档 | 采用代码与文档草稿；人工确定借阅上限 5 本、续借 2 次、罚金 0.5 元/天等规则并逐项验证 |
| 6 | “在主线项目基础上，自选一个方向进行创新扩展……实现数据统计 Dashboard 接口：借阅排行榜、热门图书、馆藏分类分布……编写单元测试……提交设计文档、运行效果截图、功能演示视频、AI 使用记录” | 选择 Dashboard 方向，新增聚合接口、管理端看板、JUnit5 测试、设计文档与演示视频 | 采用 Dashboard 方案与代码草稿；人工确定统计口径、图表样式、测试数据，录制并检查视频 |

## 三、AI 生成的主要内容

| 模块 | 文件 | 说明 |
| --- | --- | --- |
| 统一异常 | `common/GlobalExceptionHandler.java`、`common/BizException.java` | 处理参数校验、类型错误、JSON 错误、404/405、数据冲突与系统异常 |
| 参数校验 | `dto/BookSaveRequest.java`、`dto/BookQueryRequest.java`、`controller/BookController.java` | 请求体与查询参数校验，`@Validated` + JSR-380 注解 |
| 图书管理 | `service/BookService.java`、`mapper/BookMapper.java` | 多条件分页、上架/下架、逻辑删除、库存原子更新 |
| 借阅事务 | `service/BorrowService.java` | `@Transactional` 保证库存与记录一致；借阅上限、重复借阅、逾期限制 |
| 续借/逾期 | `BorrowService.renew`、`entity/BorrowRecord.java` | 续借次数与期限、逾期天数与罚金实时计算 |
| JWT 鉴权 | `util/JwtUtil.java`、`config/JwtAuthInterceptor.java`、`config/WebMvcConfig.java`、`service/AuthService.java` | 登录签发令牌、请求解析、角色校验、401/403 |
| 数据库迁移 | `config/DatabaseMigration.java`、`sql/schema.sql`、`sql/data.sql` | 旧库自动补字段，初始化数据含逾期示例 |
| 前端 | `static/js/common.js`、`admin.js`、`reader-borrows.js`、`templates/admin/index.html` | 请求头携带 JWT、多条件检索、上下架、续借、逾期展示 |
| 测试与文档 | `docs/异常场景自测报告.html`、`docs/screenshots/20~28`、`README.md` | 14 项异常场景报告与截图、README 更新 |
| 创新扩展 | `controller/DashboardController.java`、`service/DashboardService.java`、`service/impl/DashboardServiceImpl.java`、`mapper/DashboardMapper.java`、`vo/Dashboard*.java` | 看板聚合接口、统计 SQL、分类占比计算、管理员权限校验 |
| 看板前端 | `templates/admin/index.html`、`static/js/admin.js`、`static/css/style.css` | 指标卡、热门图书/读者排行、分类分布条形图 |
| 单元测试 | `src/test/java/.../BorrowServiceTest.java` | JUnit5 + Mockito 11 项核心业务与异常分支测试 |
| 设计文档与视频 | `docs/创新扩展设计文档.md`、`docs/video/功能演示.mp4`、`docs/screenshots/29-创新扩展-数据看板.png` | 完整设计说明、3 分 14 秒功能演示、截图 |

## 四、人工修改与确认

1. **规则与参数**：提供 `project_rules.md`，确定借阅上限 5 本、借期 30 天、最多续借 2 次、每次 30 天、逾期罚金 0.5 元/天。
2. **数据库**：在本机 MySQL 8.0 执行建表与初始化，确认旧库新增字段迁移成功；调整逾期示例数据与库存一致。
3. **代码检查**：逐项检查事务边界、角色校验、逻辑删除、库存原子更新与统一返回结构；修正启动阶段 SQL 初始化顺序问题。
4. **前端页面**：核对多条件检索字段、上下架按钮、续借按钮、逾期与罚金展示，调整页面文案与布局。
5. **联调测试**：使用 PowerShell 脚本逐项调用接口，验证 401/403/400/404/409 状态码与错误信息；使用 Edge + Playwright 截取页面和测试报告。
6. **创新扩展**：确认选择 Dashboard 方向，定义统计口径（借阅中、逾期、分类占比），核对实际统计结果（10 种 / 35 册 / 3 位读者 / 16 次借阅），调整图表配色与排序。
7. **单元测试**：运行 `mvn test`，确认 11 项测试全部通过，检查成功路径与异常分支断言。
8. **演示视频**：编写 Playwright 演示脚本，录制 3 分 14 秒视频并检查关键画面，转换为 MP4。
9. **提交材料**：整理截图、设计文档、视频、README、AI 使用记录，确认仓库地址与提交内容；Gitee 推送由本人账号完成。

## 五、说明

AI 生成代码均经过人工阅读、修改并在本机运行验证，不存在直接照搬未理解代码的情况。业务规则、测试结论、截图与最终提交内容由本人负责。
