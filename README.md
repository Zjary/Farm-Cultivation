# FarmCultivation — 智慧农场耕种作业管理系统

基于 Spring Cloud 微服务架构的农场耕种作业管理平台，覆盖基础数据、种植计划、农事任务、投入品管理、溯源分析和 AI 智能助手等核心业务场景。

## 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| 基础框架 | Spring Boot | 2.7.18 |
| 微服务 | Spring Cloud (Gateway, OpenFeign, LoadBalancer) | 2021.0.8 |
| 服务治理 | Spring Cloud Alibaba + Nacos | 2021.0.5.0 |
| ORM | MyBatis | 2.3.1 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | — |
| 认证 | JWT (jjwt) | 0.11.5 |
| AI 框架 | LangChain4j + DeepSeek | 0.36.2 |
| 前端 | Vue 3 + TypeScript + Element Plus + Vite | — |
| 工具库 | Lombok, FastJSON, ZXing, PDFBox | — |
| Java | JDK 21 | — |

## 项目结构

```
FarmCultivation/
├── farm-cultivation-gateway    # API 网关 (Spring Cloud Gateway)
├── farm-cultivation-user       # 用户与权限服务 (登录/用户/角色/菜单)
├── farm-cultivation-base       # 基础数据服务 (作物/地块/员工)
├── farm-cultivation-input      # 投入品管理服务 (目录/库存/供应商/使用记录)
├── farm-cultivation-plant      # 种植计划服务 (计划/审核/变更/采收)
├── farm-cultivation-task       # 农事任务服务 (任务/执行反馈/质检/异常)
├── farm-cultivation-trace      # 溯源分析服务 (溯源记录/PDF报告/二维码)
├── farm-cultivation-file       # 文件存储服务 (上传/下载/业务绑定)
├── farm-cultivation-agent      # AI 智能助手 (LangChain4j + DeepSeek)
├── farm-cultivation-common     # 公共模块 (Result/JWT/拦截器/异常处理)
├── fegin-api                   # Feign 接口定义 (服务间调用契约)
├── farm-cultivation-admin      # 前端管理后台 (Vue 3)
├── sql/                        # 数据库初始化脚本 (8 个库)
├── docs/                       # 文档与图表
└── scripts/                    # 工具脚本
```

## 系统架构

```
                      ┌─────────────────────┐
                      │   Vue 3 前端管理后台   │
                      └──────────┬──────────┘
                                 │ HTTP
                      ┌──────────▼──────────┐
                      │   API Gateway (:??)  │
                      │ Spring Cloud Gateway │
                      └──┬──┬──┬──┬──┬──┬──┘
                         │  │  │  │  │  │
   /base  /user  /plant  /input  /task  /trace  /file  /agent
    │       │       │        │      │       │       │       │
┌───┴──┐ ┌─┴──┐ ┌──┴──┐ ┌───┴──┐ ┌─┴───┐ ┌─┴───┐ ┌─┴───┐ ┌─┴───┐
│ base │ │user│ │plant│ │input │ │task │ │trace│ │file │ │agent│
│ svc  │ │svc │ │ svc │ │ svc  │ │ svc │ │ svc │ │ svc │ │ svc │
└──┬───┘ └──┬─┘ └──┬──┘ └──┬───┘ └──┬──┘ └──┬──┘ └──┬──┘ └──┬──┘
   │        │       │        │        │        │        │        │
┌──┴────────┴───────┴────────┴────────┴────────┴────────┴────────┴──┐
│                    Nacos (注册中心 + 配置中心)                       │
│                localhost:8848  namespace:7e1c2b4e...               │
└──┬────────┬───────┬────────┬────────┬────────┬────────┬────────┬──┘
   │        │       │        │        │        │        │        │
┌──┴──┐ ┌───┴──┐ ┌──┴──┐ ┌───┴───┐ ┌──┴───┐ ┌──┴───┐ ┌──┴───┐ ┌──┴──┐
│MySQL │ │MySQL │ │MySQL │ │MySQL  │ │MySQL │ │MySQL │ │MySQL │ │MySQL│
│base  │ │user  │ │plant │ │input  │ │task  │ │trace │ │file  │ │agent│
└─────┘ └──────┘ └──────┘ └───────┘ └──────┘ └──────┘ └──────┘ └─────┘
         ┌──────┐
         │Redis │ (base 服务缓存)
         └──────┘
```

- 每个微服务独占一个 MySQL 数据库
- 所有服务通过 Nacos 注册发现，配置集中管理
- 服务间通过 OpenFeign 通信，由 Gateway 统一对外暴露 REST API
- JWT 认证 + `@RequiresPermissions` 注解实现 RBAC 权限控制

## 快速开始

### 环境要求

- JDK 21
- Maven 3.6+
- MySQL 8.0
- Redis (仅 base 服务需要)
- Nacos 2.x
- Node.js 18+ (前端)
- DeepSeek API Key (仅 AI Agent 服务需要)

### 1. 初始化数据库

依次执行 `sql/` 目录下的 SQL 脚本，创建 8 个业务数据库：

```bash
# 按任意顺序执行即可
mysql -u root -p < sql/farm_user.sql
mysql -u root -p < sql/farm_base.sql
mysql -u root -p < sql/farm_plant.sql
mysql -u root -p < sql/farm_input.sql
mysql -u root -p < sql/farm_task.sql
mysql -u root -p < sql/farm_trace.sql
mysql -u root -p < sql/farm_file.sql
mysql -u root -p < sql/farm_agent.sql
```

> 默认数据库连接：`localhost:3306`，用户名/密码：`root/root`。如需修改，请在各服务对应的 Nacos 配置中调整。

### 2. 启动 Nacos

确保 Nacos Server 运行在 `localhost:8848`，并创建命名空间 `7e1c2b4e-1356-4677-b373-e2ae05d37378`。

### 3. 配置 Nacos

在 Nacos 控制台中为每个服务创建配置，Data ID 格式为 `{服务名}-dev.yaml`（例如 `farm-cultivation-user-dev.yaml`），内容需包含数据源、端口等配置。

> 仅 `farm-cultivation-agent` 的数据源配置在本地 `application.yml` 中。

### 4. 启动后端服务

```bash
mvn clean package -DskipTests

# 建议按以下顺序启动
# 1. 基础服务
mvn -pl farm-cultivation-gateway spring-boot:run
mvn -pl farm-cultivation-user spring-boot:run
mvn -pl farm-cultivation-base spring-boot:run

# 2. 业务服务
mvn -pl farm-cultivation-input spring-boot:run
mvn -pl farm-cultivation-plant spring-boot:run
mvn -pl farm-cultivation-task spring-boot:run
mvn -pl farm-cultivation-trace spring-boot:run
mvn -pl farm-cultivation-file spring-boot:run

# 3. AI 服务 (可选)
mvn -pl farm-cultivation-agent spring-boot:run
```

### 5. 启动前端

```bash
cd farm-cultivation-admin
npm install
npm run dev
```

### 6. 访问系统

打开浏览器访问前端地址（默认 `http://localhost:5173`），使用预置账号登录：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin |

## 核心功能

### 用户与权限
- JWT 登录认证，Token 24 小时有效
- RBAC 权限模型：用户 → 角色 → 菜单/权限
- 预置角色：管理员、农场主、农事员、质检员

### 基础数据管理
- 作物品种、种植地块（含 GeoJSON 地理信息）、员工档案的 CRUD

### 种植计划管理
- 计划生命周期：草稿 → 审核中 → 执行中 → 已完成/已驳回/已归档/已终止
- 审核记录、变更记录全程留痕
- 采收记录与计划完成联动

### 农事任务协作
- 任务类型：播种、施肥、灌溉、除草、喷药、采收
- 任务流转：待执行 → 执行中 → 待质检 → 已完成 / 已驳回 / 逾期
- 执行反馈、质检记录、异常上报

### 投入品管理
- 分类树、供应商、产品目录、库存、出入库流水、使用记录
- 库存统计与预警

### 溯源分析
- 按种植计划自动生成全链路溯源数据
- 二维码生成（ZXing）+ PDF 溯源报告（PDFBox）

### AI 智能助手
- 基于 LangChain4j + DeepSeek 的对话式 AI
- **农事任务自动生成**：根据种植计划自动创建全套农事任务
- **病虫害智能诊断**：结合异常记录、作物知识库给出诊断建议
- **投入品智能补货**：分析库存与用量，生成补货建议
- **种植计划辅助创建**：根据空闲地块和作物信息推荐种植方案
- 支持普通对话和 SSE 流式对话

### 文件管理
- 通用文件上传/下载，支持任意文件类型
- 文件与业务实体绑定（如地块照片、任务附件）

## API 概览

所有接口统一返回格式 `Result<T>`：

```json
{ "code": 200, "msg": "操作成功", "data": {} }
```

通过 Gateway 统一路由访问：

| 路径前缀 | 服务 | 示例 |
|----------|------|------|
| `/user/**` | 用户服务 | `POST /user/login` |
| `/base/**` | 基础数据 | `GET /base/crop/list` |
| `/plant/**` | 种植计划 | `GET /plant/plan/list` |
| `/input/**` | 投入品管理 | `GET /input/inventory/list` |
| `/task/**` | 农事任务 | `GET /task/info/list` |
| `/trace/**` | 溯源分析 | `POST /trace/record/generate/{planId}` |
| `/file/**` | 文件服务 | `POST /file/upload` |
| `/agent/**` | AI 助手 | `POST /agent/chat/stream` |

## 数据库

8 个独立数据库，共 31 张表，均采用 `utf8mb4` 字符集：

| 数据库 | 表数 | 核心表 |
|--------|------|--------|
| `farm_user` | 7 | sys_user, sys_role, sys_menu, sys_user_role, sys_role_menu, sys_oper_log, person_link |
| `farm_base` | 3 | base_crop, base_plot, base_employee |
| `farm_input` | 6 | input_category, input_supplier, input_catalog, input_inventory, input_stock_record, input_usage_record |
| `farm_plant` | 4 | plant_plan, harvest_record, plant_plan_audit, plant_plan_change |
| `farm_task` | 4 | task_info, task_execution, task_inspection, task_anomaly |
| `farm_trace` | 2 | trace_record, trace_report |
| `farm_file` | 3 | sys_file, sys_file_record, sys_file_biz_link |
| `farm_agent` | 2 | agent_chat_session, agent_chat_message |

所有实体表均支持软删除（`del_flag` 字段）。

## 配置说明

- **Nacos**：`localhost:8848`，命名空间 `7e1c2b4e-1356-4677-b373-e2ae05d37378`
- **Profile**：`dev`
- **MySQL**：`localhost:3306`，root/root
- **Redis**：默认本地配置
- **JWT**：密钥从环境变量 `JWT_SECRET` 读取，有内置 fallback
- **DeepSeek**：API Key 配置在 `farm-cultivation-agent` 的 `application.yml` 中
- **文件上传**：存储于 `D:/develop/java/FarmCultivation/uploads/`，最大 100MB

## 项目文档

- `docs/` — 架构图、ER 图、用例图、业务流程图、数据流图（.drawio / .puml）
- `docs/DEV_PLAN.md` — 开发计划
- `docs/20220002162-张杰-*.docx` — 论文/毕业设计文档

## License

本项目为毕业设计作品，仅供学习参考。
