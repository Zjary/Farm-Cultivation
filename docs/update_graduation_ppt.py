# -*- coding: utf-8 -*-
"""根据毕业答辩PPT总结.md与项目代码，补充并调整答辩PPT字号与内容。"""
from pptx import Presentation
from pptx.util import Pt, Cm
from pptx.enum.text import PP_ALIGN
from pptx.dml.color import RGBColor

SRC = r"d:\develop\java\FarmCultivation\docs\20220002162-张杰.pptx"
OUT = r"d:\develop\java\FarmCultivation\docs\20220002162-张杰-补充.pptx"

FONT_NAME = "微软雅黑"


def pt(n):
    return Pt(n)


def set_run_font(run, size_pt, bold=None):
    run.font.name = FONT_NAME
    run.font.size = pt(size_pt)
    if bold is not None:
        run.font.bold = bold


def set_paragraph_font(paragraph, size_pt, bold=None):
    for run in paragraph.runs:
        set_run_font(run, size_pt, bold)
    if not paragraph.runs and paragraph.text:
        run = paragraph.add_run()
        run.text = paragraph.text
        paragraph.text = ""
        set_run_font(run, size_pt, bold)


def set_shape_text(shape, text, size_pt=14, bold=False, align=None):
    """将形状文本设为单段或多段（按换行分割）。"""
    tf = shape.text_frame
    tf.word_wrap = True
    lines = text.split("\n")
    while len(tf.paragraphs) > 1:
        el = tf.paragraphs[-1]._element
        el.getparent().remove(el)
    for i, line in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = line
        p.level = 0
        if align is not None:
            p.alignment = align
        for run in p.runs:
            set_run_font(run, size_pt, bold if i == 0 and bold else False)
        if not p.runs and line:
            run = p.add_run()
            run.text = line
            set_run_font(run, size_pt, bold if i == 0 and bold else False)


def apply_min_font_to_slide(slide, min_pt=12, skip_large=28):
    """将幻灯片中过小的正文字号提升到 min_pt。"""
    for shape in slide.shapes:
        if not shape.has_text_frame:
            continue
        for para in shape.text_frame.paragraphs:
            for run in para.runs:
                if run.font.size and run.font.size.pt < min_pt:
                    if run.font.size.pt >= skip_large:
                        continue
                    run.font.size = pt(min_pt)
                    run.font.name = FONT_NAME


ARCH_DIAGRAM = """┌──────────────────────────────────────────────────────────┐
│              浏览器端（Vue 3 + Element Plus 管理端）           │
├──────────────────────────────────────────────────────────┤
│         Spring Cloud Gateway（统一 API 网关 :8080）         │
│   /base  /plant  /input  /task  /trace  /user  /file     │
├──────────────────────────────────────────────────────────┤
│     Nacos 注册中心 + Nacos 配置中心（服务发现与配置）        │
├──────────────────────────────────────────────────────────┤
│ user服务 │ base服务 │ plant服务 │ task服务 │ input服务     │
│ file服务 │ trace服务 │        OpenFeign 微服务间调用       │
├──────────────────────────────────────────────────────────┤
│        MySQL 8.0（按业务域分7库） + Redis 缓存             │
└──────────────────────────────────────────────────────────┘"""

MICRO_MODULES = """系统按业务能力拆分为 9 个模块：

· farm-cultivation-gateway：统一入口、路由转发
· farm-cultivation-user：用户/角色/菜单、登录鉴权 [farm_user]
· farm-cultivation-base：地块、作物、员工 [farm_base]
· farm-cultivation-plant：种植计划、审核、变更、采收 [farm_plant]
· farm-cultivation-task：农事任务、执行反馈、验收、异常 [farm_task]
· farm-cultivation-input：投入品分类/库存/出入库/使用 [farm_input]
· farm-cultivation-file：附件上传、归档、业务关联 [farm_file]
· farm-cultivation-trace：溯源聚合、二维码、PDF [farm_trace]
· farm-cultivation-admin：Vue 3 管理前端"""

GATEWAY_YAML = """spring:
  cloud:
    gateway:
      routes:
        - id: farm-cultivation-base
          uri: lb://farm-cultivation-base
          predicates: [Path=/base/**]
        - id: farm-cultivation-plant
          uri: lb://farm-cultivation-plant
          predicates: [Path=/plant/**]
        - id: farm-cultivation-input
          uri: lb://farm-cultivation-input
          predicates: [Path=/input/**]
        - id: farm-cultivation-task
          uri: lb://farm-cultivation-task
          predicates: [Path=/task/**]
        - id: farm-cultivation-trace
          uri: lb://farm-cultivation-trace
          predicates: [Path=/trace/**]
        - id: farm-cultivation-user
          uri: lb://farm-cultivation-user
          predicates: [Path=/user/**]
        - id: farm-cultivation-file
          uri: lb://farm-cultivation-file
          predicates: [Path=/file/**]"""

GATEWAY_NOTE = """代码功能解析：
Gateway 将 /base、/plant、/input、/task、/trace、/user、/file
等路径前缀的请求，通过 Nacos 服务发现负载均衡（lb://）
转发至对应微服务，实现统一入口、鉴权前置与路由隔离。"""

TRACE_CONTENT = """【多服务数据聚合】
TraceRecordServiceImpl 通过 OpenFeign 调用 plant、task、input、
file 等微服务，按 plan_id 聚合计划、任务、投入品、验收、
异常、附件等数据至统一 traceMap。

【标准化报告区块】
产品信息、产地环境、种子档案、农事操作、投入品使用、
采收信息、质量检验与附件凭证。

【自动产物生成】
· 自动生成 TRACE 前缀溯源码
· QRCodeUtils 生成二维码（跳转公开溯源页）
· PDFBox 生成 PDF 溯源报告并归档至 file 服务

【双模式呈现】内部归档查看 + 游客扫码公开查询"""

SLIDE4_CONTENT = """【政策驱动】
· 2024年农业农村部发布智慧农业相关政策与"十四五"规划，
  推进种植精准管理与农业全链条数字化。
· 2022年中央一号文件：推进数字乡村与智慧农业发展。
· "十四五"规划：建设智慧农业，加快农业农村现代化。

【行业痛点】
· 计划零散：计划编制分散，缺乏统一管理平台。
· 协作效率低：任务分派靠口头/纸质，协作低效。
· 台账缺失：种子、化肥、农药采购与使用缺乏完整记录。
· 追溯断裂：采后溯源不完整，难以实现田间到餐桌溯源。
· 数据真实性不足：缺少统一批次、操作、检验及凭证信息。"""

BACKEND_STACK = """【后端技术栈】
· Spring Boot 2.7.18：微服务基础框架，自动配置与内嵌服务器
· Spring Cloud 2021.0.8：微服务治理整体方案
· Spring Cloud Gateway：API 网关，统一入口、路由、负载均衡
· Nacos：服务注册发现 + 分布式配置中心
· OpenFeign：声明式 HTTP 客户端，微服务间远程调用
· MyBatis：ORM 框架，连接 MySQL 数据库"""

FRONTEND_STACK = """【前端技术栈】
· Vue 3 + Vite：构建 SPA 单页应用，快速开发
· Element Plus：表格、表单、弹窗、导航等 UI 组件
· Axios：HTTP 请求，封装 Token、分页与统一错误处理
· ECharts：任务完成、库存量、溯源趋势等数据可视化
· 高德地图 API：地块多边形绘制、卫星图层切换
· Pinia + Vue Router：状态管理与路由权限守卫"""

DATA_STACK = """【数据存储】
· MySQL 8.0：按微服务分库，行级锁 + 事务保证一致性
· Redis：缓存热点字典/会话/高频只读数据（旁路缓存）

【其他关键技术】
· PDFBox：自动生成 PDF 溯源报告
· QRCodeUtils（ZXing）：生成溯源二维码
· RBAC：用户-角色-菜单权限控制模型"""

SYSTEM_GOALS = """【建设目标】覆盖生产前、中、后全过程管理：
1. 基础信息集中维护：地块、作物、种子档案、员工、用户角色
2. 种植计划全流程：创建 → 审核 → 执行 → 归档
3. 农事活动任务化：分派 → 执行反馈 → 验收 → 异常上报
4. 投入品完整链路：分类→目录→供应商→库存→出入库→使用记录
5. 采收与溯源：采收登记 → 附件归档 → 二维码+PDF 报告生成

【功能需求】
· 基础数据与 RBAC 权限；地块含 GeoJSON 地图数据
· 种植计划状态机：草稿→审核中→执行中→完成→归档
· 投入品与溯源：基于 plan_id 聚合全流程数据生成报告"""

ROLE_CONTENT = """【角色与权限范围】
· 管理员（admin）：全部权限（*:*:*），用户/角色/菜单、系统参数
· 农场主（owner）：工作台、基础信息、种植流程、投入品、溯源、文件
· 农事员（worker）：概况查看、执行任务、库存管理、使用记录、异常上报
· 游客：仅可访问公开溯源查询页面

【RBAC 模型】
sys_user → sys_user_role → sys_role → sys_role_menu → sys_menu
动态路由按角色菜单生成；按钮级权限如 user:add、plan:delete"""

DB_CONTENT = """【分库策略】Database per Service
按微服务业务域拆分为 7 个独立数据库：
farm_user、farm_base、farm_plant、farm_task、
farm_input、farm_file、farm_trace

【核心数据表】
base_plot（地块）、base_crop（作物）、sys_user（用户）、
plant_plan（种植计划）、task_info（农事任务）、
input_item（投入品）、trace_record（溯源记录）

【跨服务关联】plan_id、task_id、plot_id、crop_id 串联全流程
【设计原则】符合三范式，主外键保证完整性与灵活性"""

FLOW_LEFT = """维护基础数据（地块/作物/人员）
    ↓
创建种植计划 → 提交审核 → 审核通过 → 进入执行
    ↓
围绕计划安排农事任务
    ↓
执行人员反馈现场情况（时间/天气/图片/视频）
    ↓
验收人员完成检查 → 异常填报（如有）
    ↓
投入品按库存/使用流程与任务/计划关联
    ↓
采收完成 → 溯源服务按计划维度聚合全过程数据
    ↓
生成溯源码 + 二维码 + PDF → 内部归档/公开展示"""

FLOW_RIGHT = """【服务间调用】OpenFeign 远程调用

【跨服务关联标识】
· plan_id → 种植计划
· task_id → 农事任务
· plot_id → 地块
· crop_id → 作物
· inventory_id → 投入品库存

【状态机（种植计划）】
草稿 → 审核中 → 执行中 → 完成 → 归档
              ↓         ↓
            终止      驳回→草稿

【计划编号】创建时自动生成 PP 前缀编号"""

IMPL_CORE = """【用户管理与权限】
RBAC 五表关联；动态路由；按钮级权限与后端接口授权一致

【基础数据与地块地图 ★亮点】
存储 center_lng/lat、boundary_points、geo_json 及样式字段；
PlotMapCanvas / PlotEditorMap 集成高德地图，支持标准/卫星图层

【种植计划与状态流转 ★核心】
PP 前缀自动编号；状态机保护（仅草稿/驳回可编辑删除）；
计划审核表、计划变更表记录完整历史

【任务协作与投入品】
task_info → task_execution → task_inspection → task_anomaly；
input_usage_record 关联 inventory/plan/task/plot

【文件归档】SysFileServiceImpl 通过 bizType/bizId 绑定业务附件

【溯源聚合 ★亮点】见下页"""

TEST_ENV = """【测试环境】
· 操作系统：Windows 10 64 位
· 后端：JDK 21 + Spring Boot 2.7.18 + Spring Cloud 2021.0.8
· 前端：Node.js + Vite + Vue 3
· 数据库：MySQL 8.0；服务治理：Nacos
· 浏览器：Chrome / Edge"""

TEST_CASES_TEXT = """【核心功能测试（全部通过）】
模块          测试内容                    结论
用户登录      正确账号密码登录            ✅通过
地块管理      新增地块并绘制边界          ✅通过
种植计划      创建计划并状态流转          ✅通过
任务执行      登记反馈并提交验收          ✅通过
投入品管理    入库/出库/使用记录          ✅通过
采收管理      新增采收并标记完成          ✅通过
溯源生成      生成溯源码/二维码/PDF       ✅通过
公开查询      traceNo 访问公开页          ✅通过"""

SUMMARY_MAIN = """【主要成果】
1. 完整微服务体系：8 个后端微服务 + 网关 + Vue 前端，高内聚低耦合
2. 全流程信息化：地块→计划→任务→投入品→采收→归档→溯源全链条
3. 地图可视化：高德 API 实现地块空间化管理与边界绘制
4. 智能溯源：多源聚合自动生成溯源码、二维码与 PDF 报告
5. RBAC 权限：动态路由 + 按钮级权限，支持多角色协同

【系统价值】
解决"计划零散、协作低效、台账缺失、追溯断裂"痛点；
实现标准化管理与品质可追溯；微服务架构便于扩展部署。"""

SUMMARY_FUTURE = """【后续工作方向】
1. 加强安全性：密码加密、JWT 标准认证、完善权限审计
2. 增加自动化测试：单元测试 + 集成测试 + 压力测试
3. 接入物联网：集成环境传感器与农业 IoT 数据，
   从"管理平台"升级为"智能决策平台\""""


def find_shape_by_text_prefix(slide, prefix, min_len=0):
    for shape in slide.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            if t.startswith(prefix) and len(t) >= min_len:
                return shape
    return None


def update_presentation():
    prs = Presentation(SRC)
    slides = prs.slides

    # Slide 4 - 项目背景
    s4 = slides[3]
    sh = find_shape_by_text_prefix(s4, "【政策驱动】", 50) or find_shape_by_text_prefix(s4, "政策驱动")
    if sh:
        set_shape_text(sh, SLIDE4_CONTENT, 14)
    apply_min_font_to_slide(s4, 12)

    # Slide 5 - 研究意义
    s5 = slides[4]
    title_map = {
        "提升管理效率": "全程信息化管理",
        "实现数据驱动决策": "标准化与可追溯",
        "降低运营成本": "提质增效降本",
    }
    for shape in s5.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            if t.startswith("实现农场") or t.startswith("有利于农业") or t.startswith("提高组织"):
                set_shape_text(shape, t, 16)
            elif t in title_map:
                set_shape_text(shape, title_map[t], 22, bold=True)

    # Slide 7 - 技术栈三栏
    s7 = slides[6]
    texts = {
        "【后端技术栈】": (BACKEND_STACK, 13),
        "【前端技术栈】": (FRONTEND_STACK, 13),
        "【数据存储】": (DATA_STACK, 13),
    }
    for shape in s7.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            for key, (content, sz) in texts.items():
                if key in t[:20]:
                    set_shape_text(shape, content, sz)
                    break
    apply_min_font_to_slide(s7, 12)

    # Slide 8
    s8 = slides[7]
    for shape in s8.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            if "建设目标" in t or "功能需求" in t:
                set_shape_text(shape, SYSTEM_GOALS, 13)
    apply_min_font_to_slide(s8, 12)

    # Slide 9
    s9 = slides[8]
    for shape in s9.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            if "管理员" in t and "农场主" in t:
                set_shape_text(shape, ROLE_CONTENT, 13)
            elif "RBAC" in t and len(t) < 120:
                pass  # merged into above if separate small box
    apply_min_font_to_slide(s9, 12)

    # Slide 11 - 架构图
    s11 = slides[10]
    for shape in s11.shapes:
        if shape.has_text_frame and "├" in shape.text_frame.text:
            set_shape_text(shape, ARCH_DIAGRAM, 11)
    apply_min_font_to_slide(s11, 10, skip_large=20)

    # Slide 12 - 微服务模块
    s12 = slides[11]
    for shape in s12.shapes:
        if not shape.has_text_frame:
            continue
        t = shape.text_frame.text.strip()
        if t.startswith("系统按业务能力") or "farm-cultivation-gateway" in t:
            set_shape_text(shape, MICRO_MODULES, 12)
        elif t == "用户认证服务":
            set_shape_text(shape, "用户权限服务", 20, bold=True)
        elif "负责用户管理" in t:
            set_shape_text(
                shape,
                "farm-cultivation-user：用户/角色/菜单管理、\n登录鉴权，支撑 RBAC 与动态路由。",
                14,
            )
        elif t == "设备管理服务":
            set_shape_text(shape, "种植计划服务", 20, bold=True)
        elif "农机设备" in t:
            set_shape_text(
                shape,
                "farm-cultivation-plant：种植计划创建、\n审核流转、变更记录与采收登记。",
                14,
            )
        elif t == "任务调度服务":
            set_shape_text(shape, "溯源聚合服务", 20, bold=True)
        elif "耕种任务" in t:
            set_shape_text(
                shape,
                "farm-cultivation-trace：Feign 聚合多服务数据，\n生成溯源码、二维码与 PDF 报告。",
                14,
            )
    apply_min_font_to_slide(s12, 11)

    # Slide 13 - 数据库
    s13 = slides[12]
    for shape in s13.shapes:
        if shape.has_text_frame and "分库策略" in shape.text_frame.text:
            set_shape_text(shape, DB_CONTENT, 13)
    apply_min_font_to_slide(s13, 12)

    # Slide 14 - 业务流程
    s14 = slides[13]
    shapes_text = list(s14.shapes)
    for shape in shapes_text:
        if not shape.has_text_frame:
            continue
        t = shape.text_frame.text.strip()
        if t.startswith("维护基础数据"):
            set_shape_text(shape, FLOW_LEFT, 12)
        elif "OpenFeign" in t or "plan_id" in t:
            set_shape_text(shape, FLOW_RIGHT, 12)
    apply_min_font_to_slide(s14, 11)

    # Slide 16 - duplicate tech (implementation intro)
    s16 = slides[15]
    for shape in s16.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            if "Spring Boot" in t and "【后端" in t:
                set_shape_text(shape, BACKEND_STACK, 12)
            elif "Vue 3" in t and "【前端" in t:
                set_shape_text(shape, FRONTEND_STACK, 12)
            elif "MySQL" in t and "【数据" in t:
                set_shape_text(shape, DATA_STACK, 12)
    apply_min_font_to_slide(s16, 11)

    # Slide 17 - 核心功能实现（分栏更新）
    s17 = slides[16]
    rbac_text = (
        "RBAC：sys_user→sys_user_role→sys_role→sys_role_menu→sys_menu\n"
        "动态路由按角色菜单生成；按钮级权限（user:add、plan:delete）"
    )
    plot_text = (
        "地块空间化：center_lng/lat、boundary_points、geo_json、样式字段\n"
        "PlotMapCanvas 查看 / PlotEditorMap 编辑边界\n"
        "高德地图标准/卫星图层；卡片+地图双视图"
    )
    task_text = (
        "计划 PP 前缀自动编号；状态机：草稿→审核中→执行中→完成→归档\n"
        "task_info→execution→inspection→anomaly 四表联动\n"
        "input_usage_record 关联 inventory/plan/task/plot"
    )
    for shape in s17.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            if "RBAC模型" in t or ("sys_user" in t and "动态路由" in t):
                set_shape_text(shape, rbac_text, 12)
            elif "center_lng" in t or "boundary_points" in t:
                set_shape_text(shape, plot_text, 12)
            elif "PP" in t or "状态机" in t or "task_info" in t.lower():
                set_shape_text(shape, task_text, 12)
    apply_min_font_to_slide(s17, 11)

    # Slide 18 - Gateway（标题保留，左 YAML 右说明）
    s18 = slides[17]
    yaml_done = False
    note_done = False
    for shape in s18.shapes:
        if not shape.has_text_frame:
            continue
        t = shape.text_frame.text.strip()
        if "关键配置" in t and "网关" in t:
            set_shape_text(shape, "关键配置展示：API 网关路由", 28, bold=True)
        elif (t.startswith("spring:") or "user-auth-service" in t) and not yaml_done:
            set_shape_text(shape, GATEWAY_YAML, 11)
            yaml_done = True
        elif not note_done and (
            t.startswith("代码功能解析")
            or (yaml_done and t.startswith("spring:"))
            or (yaml_done and "Gateway 将" in t and len(t) > 50)
        ):
            set_shape_text(shape, GATEWAY_NOTE, 14)
            note_done = True

    # Slide 19 - 溯源
    s19 = slides[18]
    for shape in s19.shapes:
        if not shape.has_text_frame:
            continue
        t = shape.text_frame.text.strip()
        if "TaskList" in t or "<template>" in t or "el-table" in t:
            set_shape_text(shape, TRACE_CONTENT, 13)
        elif "TraceRecordServiceImpl" in t or "多服务数据聚合" in t:
            set_shape_text(shape, TRACE_CONTENT, 13)
        elif "多源数据聚合" in t:
            set_shape_text(shape, "多源数据聚合 → 溯源码 + 二维码 + PDF → 内部归档 / 公开展示", 16, bold=True)
    apply_min_font_to_slide(s19, 12)

    # Slide 21 - 测试
    s21 = slides[20]
    for shape in s21.shapes:
        if not shape.has_text_frame:
            continue
        t = shape.text_frame.text.strip()
        if t.startswith("覆盖用户登录"):
            set_shape_text(
                shape,
                TEST_ENV + "\n\n" + TEST_CASES_TEXT,
                12,
            )
        elif t.startswith("测试原则"):
            set_shape_text(
                shape,
                "【测试原则】\n"
                "1. 全面覆盖：覆盖主要功能模块，保证核心流程畅通\n"
                "2. 逻辑严谨：明确输入与预期输出，确保可复现\n"
                "3. 数据一致：验证跨模块、跨库、跨服务数据链路一致",
                13,
            )
    apply_min_font_to_slide(s21, 11)

    # Slide 22 - 测试结果
    s22 = slides[21]
    for shape in s22.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            if t.startswith("▌") or "所有核心功能" in t:
                set_shape_text(
                    shape,
                    "【测试结论】\n"
                    "▌ 8 项核心功能测试全部通过，业务数据流可追踪\n"
                    "▌ 跨模块、跨库、跨服务数据在全流程路径上保持一致\n"
                    "▌ Gateway 路由与前端 API 路径对应清晰，联调顺畅\n"
                    "▌ 溯源码、二维码、PDF 报告均可正常生成与公开查询",
                    15,
                    bold=False,
                )
    apply_min_font_to_slide(s22, 13)

    # Slide 24 - 总结
    s24 = slides[23]
    for shape in s24.shapes:
        if not shape.has_text_frame:
            continue
        t = shape.text_frame.text.strip()
        if t.startswith("完整的微服务") or "主要成果" in t and len(t) > 40:
            set_shape_text(shape, SUMMARY_MAIN, 12)
        elif "解决了传统农场" in t or t.startswith("解决"):
            set_shape_text(
                shape,
                "【系统价值】\n"
                "解决传统农场计划零散、协作低效、台账缺失、追溯断裂等痛点；\n"
                "实现农业生产标准化与农产品品质可追溯；\n"
                "微服务架构为功能扩展与独立部署奠定基础。",
                12,
            )
        elif "加强安全性" in t or "JWT" in t:
            set_shape_text(shape, SUMMARY_FUTURE, 12)
    apply_min_font_to_slide(s24, 11)

    # Slide 25 - 未来展望（与24呼应）
    s25 = slides[24]
    cards = {
        "加强安全性": "密码加密、JWT 标准认证、完善权限审计与操作日志",
        "自动化测试": "单元测试 + 集成测试 + 压力测试，提升系统鲁棒性",
        "物联网设备": "接入环境传感器与农业 IoT，升级为智能决策平台",
    }
    for shape in s25.shapes:
        if shape.has_text_frame:
            t = shape.text_frame.text.strip()
            for title, body in cards.items():
                if title in t and len(t) < 30:
                    set_shape_text(shape, title, 22, bold=True)
                elif title[:2] in t and len(t) > 20:
                    set_shape_text(shape, body, 16)

    # 全局：修正过小字号（保留封面/章节大标题）
    for idx, slide in enumerate(slides):
        if idx in (0, 1, 2, 9, 14, 19, 22, 25):  # 封面、目录、章节页、致谢
            continue
        apply_min_font_to_slide(slide, 11, skip_large=26)

    prs.save(OUT)
    print(f"Saved: {OUT}")


if __name__ == "__main__":
    update_presentation()
