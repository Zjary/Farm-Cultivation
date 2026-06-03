# -*- coding: utf-8 -*-
"""答辩PPT生成 - 基于Spring Cloud微服务的农场耕种作业管理系统"""
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.enum.shapes import MSO_CONNECTOR_TYPE, MSO_SHAPE

GD = RGBColor(0x1B, 0x5E, 0x20)
GM = RGBColor(0x2E, 0x7D, 0x32)
GL = RGBColor(0x4C, 0xAF, 0x50)
GP = RGBColor(0xC8, 0xE6, 0xC9)
W = RGBColor(0xFF, 0xFF, 0xFF)
BK = RGBColor(0x21, 0x21, 0x21)
DG = RGBColor(0x42, 0x42, 0x42)
MG = RGBColor(0x75, 0x75, 0x75)
LG = RGBColor(0xE0, 0xE0, 0xE0)
BL = RGBColor(0x15, 0x6B, 0xC1)
OR = RGBColor(0xE6, 0x7E, 0x22)
PU = RGBColor(0x7B, 0x1F, 0xA2)
RD = RGBColor(0xC6, 0x28, 0x28)
TC = RGBColor(0x00, 0x89, 0x7B)
GA = RGBColor(0xBB, 0xBB, 0xBB)
LA = RGBColor(0x81, 0xC7, 0x84)

prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)
TOTAL = 28

def bg(sl, c=W):
    sl.background.fill.solid(); sl.background.fill.fore_color.rgb = c

def rr(sl, l, t, w, h, c):
    s = sl.shapes.add_shape(MSO_SHAPE.RECTANGLE, l, t, w, h)
    s.fill.solid(); s.fill.fore_color.rgb = c; s.line.fill.background()
    return s

def rn(sl, l, t, w, h, c):
    s = sl.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, l, t, w, h)
    s.fill.solid(); s.fill.fore_color.rgb = c; s.line.fill.background()
    return s

def tb(sl, l, t, w, h, txt, sz=14, c=BK, b=False, a=PP_ALIGN.LEFT):
    bx = sl.shapes.add_textbox(l, t, w, h)
    tf = bx.text_frame; tf.word_wrap = True
    p = tf.paragraphs[0]; p.text = txt
    p.font.size = Pt(sz); p.font.color.rgb = c; p.font.bold = b; p.font.name = 'Microsoft YaHei'; p.alignment = a
    return bx

def mt(sl, l, t, w, h, lines, sz=14, c=BK, ls=1.5):
    bx = sl.shapes.add_textbox(l, t, w, h)
    tf = bx.text_frame; tf.word_wrap = True
    for i, ld in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        if isinstance(ld, str):
            p.text = ld; p.font.size = Pt(sz); p.font.color.rgb = c; p.font.name = 'Microsoft YaHei'
        else:
            p.text = ld.get('t', ''); p.font.size = Pt(ld.get('s', sz))
            p.font.color.rgb = ld.get('c', c); p.font.bold = ld.get('b', False); p.font.name = 'Microsoft YaHei'
        p.space_after = Pt(sz * (ls - 1))
    return bx

def hdr(sl, title, sub=None):
    rr(sl, Inches(0), Inches(0), prs.slide_width, Inches(1.2), GD)
    tb(sl, Inches(0.8), Inches(0.15), Inches(11), Inches(0.7), title, 30, W, True)
    rr(sl, Inches(0.8), Inches(0.85), Inches(1.5), Inches(0.06), LA)
    if sub: tb(sl, Inches(0.8), Inches(0.95), Inches(11), Inches(0.25), sub, 12, GA)

def pn(sl, n):
    tb(sl, Inches(12.2), Inches(7.1), Inches(1), Inches(0.3), f'{n}/{TOTAL}', 10, MG, False, PP_ALIGN.RIGHT)

def bbar(sl):
    rr(sl, Inches(0), Inches(7.2), prs.slide_width, Inches(0.05), GL)

def card(sl, l, t, w, h, title, lines, tc=GD):
    s = rn(sl, l, t, w, h, W); s.line.color.rgb = LG; s.line.width = Pt(1)
    rr(sl, l + Inches(0.1), t, w - Inches(0.2), Inches(0.45), tc)
    tb(sl, l + Inches(0.2), t + Inches(0.05), w - Inches(0.4), Inches(0.35), title, 14, W, True, PP_ALIGN.CENTER)
    mt(sl, l + Inches(0.2), t + Inches(0.55), w - Inches(0.4), h - Inches(0.65), lines, 11, DG, 1.3)

def fb(sl, l, t, w, h, txt, c=GM, sz=12):
    s = rn(sl, l, t, w, h, c); tf = s.text_frame; tf.word_wrap = True
    p = tf.paragraphs[0]; p.text = txt; p.font.size = Pt(sz); p.font.color.rgb = W
    p.font.bold = True; p.font.name = 'Microsoft YaHei'; p.alignment = PP_ALIGN.CENTER

def ar(sl, l, t, w, h, c=GL):
    s = sl.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, l, t, w, h)
    s.fill.solid(); s.fill.fore_color.rgb = c; s.line.fill.background()

def da(sl, l, t, w, h, c=MG):
    s = sl.shapes.add_shape(MSO_SHAPE.DOWN_ARROW, l, t, w, h)
    s.fill.solid(); s.fill.fore_color.rgb = c; s.line.fill.background()

def mp(sl, l, t, w, h, pn_data):
    """多段落"""
    for pd in pn_data:
        tb(sl, pd[0], pd[1], pd[2], pd[3], pd[4], pd[5], pd[6], pd[7], pd[8])

# ===== 第1页：封面 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl, GD)
rr(sl, Inches(0), Inches(0), prs.slide_width, Inches(0.08), LA)
tb(sl, Inches(1.5), Inches(1.5), Inches(10.3), Inches(1.2), '基于Spring Cloud微服务的\n农场耕种作业管理系统的设计与实现', 38, W, True, PP_ALIGN.CENTER)
rr(sl, Inches(5), Inches(2.9), Inches(3.3), Inches(0.06), LA)
tb(sl, Inches(1.5), Inches(3.2), Inches(10.3), Inches(0.5), 'Design and Implementation of Farm Cultivation Operation Management System\nBased on Spring Cloud Microservices', 13, GP, False, PP_ALIGN.CENTER)
mt(sl, Inches(3.5), Inches(4.3), Inches(6.3), Inches(1.6), [
    {'t': '答辩人：张杰', 's': 20, 'c': W}, {'t': '专  业：计算机科学与技术', 's': 18, 'c': GP},
    {'t': '指导教师：张艺竞', 's': 18, 'c': GP}], ls=1.6)
tb(sl, Inches(1.5), Inches(6.5), Inches(10.3), Inches(0.4), '电气与信息工程学院  ·  2026年6月', 14, GP, False, PP_ALIGN.CENTER)
rr(sl, Inches(0), Inches(7.42), prs.slide_width, Inches(0.08), LA)

# ===== 第2页：目录 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '目  录', 'CONTENTS'); pn(sl, 2); bbar(sl)
toc = [('01','研究背景与意义','Background & Significance'),('02','相关技术简介','Related Technologies'),
       ('03','系统分析','System Analysis'),('04','系统设计','System Design'),
       ('05','系统实现','System Implementation'),('06','系统测试','System Testing'),
       ('07','总结与展望','Summary & Outlook')]
for i,(n,t,e) in enumerate(toc):
    y = Inches(1.6) + Inches(0.78)*i
    c = sl.shapes.add_shape(MSO_SHAPE.OVAL, Inches(1.5), y, Inches(0.55), Inches(0.55))
    c.fill.solid(); c.fill.fore_color.rgb = GM; c.line.fill.background()
    p = c.text_frame.paragraphs[0]; p.text = n; p.font.size = Pt(16); p.font.color.rgb = W; p.font.bold = True; p.font.name = 'Microsoft YaHei'; p.alignment = PP_ALIGN.CENTER
    tb(sl, Inches(2.3), y+Inches(0.02), Inches(6), Inches(0.35), t, 22, DG, True)
    tb(sl, Inches(2.3), y+Inches(0.35), Inches(6), Inches(0.25), e, 11, MG)
    if i < len(toc)-1: rr(sl, Inches(2.3), y+Inches(0.7), Inches(9), Inches(0.01), LG)

# ===== 第3页：研究背景 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '1. 研究背景', 'RESEARCH BACKGROUND'); pn(sl, 3); bbar(sl)
card(sl, Inches(0.6), Inches(1.6), Inches(5.8), Inches(5.3), '政策背景', [
    {'t': '◆ 《关于大力发展智慧农业的意见》（2024）', 's': 12, 'b': True},
    {'t': '◆ 中央一号文件：推进数字乡村建设', 's': 12},
    {'t': '◆ "十四五"规划：加快农业农村现代化', 's': 12},
    {'t': '◆ 《数字乡村发展战略纲要》', 's': 12},
    {'t': '', 's': 6}, {'t': '核心方向：农业全链条信息数字化、\n精准化管理、数字化追溯', 's': 13, 'c': GD, 'b': True}], BL)
card(sl, Inches(6.8), Inches(1.6), Inches(5.8), Inches(5.3), '行业痛点', [
    {'t': '✘ 计划零散：种植计划缺乏统一管理', 's': 12, 'b': True},
    {'t': '✘ 协作低效：农事任务口头传达，无记录', 's': 12},
    {'t': '✘ 台账缺失：投入品采购/使用无闭环', 's': 12},
    {'t': '✘ 溯源断裂：采后追溯链条不完整', 's': 12},
    {'t': '', 's': 6}, {'t': '多数农场仍使用Excel或纸质单据，\n信息化程度严重不足', 's': 13, 'c': OR, 'b': True}], OR)

# ===== 第4页：研究意义与创新点 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '1. 研究意义与创新点', 'SIGNIFICANCE & INNOVATION'); pn(sl, 4); bbar(sl)
for i,(t,items,tc) in enumerate([('生产效率',['✓ 种植计划线上化审批流转','✓ 农事任务精准分派与跟踪','✓ 投入品库存实时管控','✓ 减少人工统计工作量'],BL),
    ('质量追溯',['✓ 全过程数据自动聚合','✓ 二维码+PDF溯源报告','✓ 投入品-任务-采收全关联','✓ 内部归档+外部查询'],GM),
    ('技术创新',['✓ Spring Cloud微服务架构','✓ 高德地图+GeoJSON可视化','✓ RBAC权限+多角色协作','✓ 状态机驱动业务流程'],OR)]):
    card(sl, Inches(0.7)+Inches(4.1)*i, Inches(1.6), Inches(3.8), Inches(3.8), t, items, tc)
tb(sl, Inches(0.8), Inches(5.8), Inches(2), Inches(0.4), '✦ 核心创新点', 18, GD, True)
mt(sl, Inches(0.8), Inches(6.25), Inches(11.7), Inches(0.9), [
    '① 基于微服务架构实现农场全业务流程闭环管理，各服务独立部署、可扩展',
    '② 地块地图化管理——GeoJSON+高德地图API实现空间可视化',
    '③ 溯源引擎——自动聚合多源数据生成二维码及PDF报告，实现"内部归档+外部查询"'], 13, DG, 1.4)

# ===== 第5页：研究内容与技术路线 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '1. 研究内容与技术路线', 'CONTENT & TECHNICAL ROUTE'); pn(sl, 5); bbar(sl)
tb(sl, Inches(0.8), Inches(1.5), Inches(5), Inches(0.4), '◆ 研究内容', 20, GD, True)
mt(sl, Inches(0.8), Inches(2.0), Inches(11.5), Inches(2.5), [
    '① 分析农场耕种作业业务流程，梳理基础数据→种植计划→任务协作→投入品→采收→溯源的数据关系',
    '② 结合系统复杂度和扩展需求，设计基于Spring Cloud的微服务总体架构，完成服务边界划分',
    '③ 完成数据库结构设计、核心接口设计以及前后端实现',
    '④ 对系统进行功能和运行验证，分析实现效果与存在不足'], 13, DG, 1.6)
tb(sl, Inches(0.8), Inches(4.0), Inches(5), Inches(0.4), '◆ 技术路线', 20, GD, True)
flow = [('Vue3+Vite',BL),('Gateway',GM),('Nacos',OR),('微服务×8',GD),('OpenFeign',PU),('MySQL+Redis',DG)]
for i,(t,c) in enumerate(flow):
    x = Inches(0.5)+Inches(2.1)*i; fb(sl, x, Inches(4.6), Inches(1.8), Inches(1.2), t, c, 13)
    if i<5: ar(sl, x+Inches(1.85), Inches(5.0), Inches(0.2), Inches(0.35), GL)
tb(sl, Inches(0.8), Inches(6.1), Inches(11.5), Inches(0.7), '前端：Vue3+Vite+Pinia+Element Plus+ECharts+高德地图 | 后端：Spring Boot+MyBatis+ZXing+PDFBox', 12, MG, False, PP_ALIGN.CENTER)

# ===== 第6页：技术全景 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '2. 相关技术简介 — 技术全景', 'TECHNOLOGY OVERVIEW'); pn(sl, 6); bbar(sl)
layers = [('表现层',['Vue 3 + Vite','Element Plus','ECharts','高德地图 API'],GP),
    ('接入层',['Spring Cloud Gateway','路由转发·限流熔断','跨域处理·统一鉴权'],RGBColor(0xBB,0xDE,0xFB)),
    ('服务层',['Nacos 注册/配置中心','8个业务微服务','OpenFeign远程调用','RBAC权限模型'],RGBColor(0xFF,0xE0,0xB2)),
    ('数据层',['MySQL分库存储','Redis缓存','GeoJSON空间数据','PDFBox+ZXing'],RGBColor(0xF0,0xF4,0xC3))]
for i,(ln,items,bgc) in enumerate(layers):
    y = Inches(1.6)+Inches(1.35)*i
    lb = rn(sl, Inches(0.6), y, Inches(1.8), Inches(1.15), GD)
    p = lb.text_frame.paragraphs[0]; p.text = ln; p.font.size = Pt(16); p.font.color.rgb = W; p.font.bold = True; p.font.name = 'Microsoft YaHei'; p.alignment = PP_ALIGN.CENTER
    for j,it in enumerate(items):
        x = Inches(2.7)+Inches(2.5)*j; bx = rn(sl, x, y+Inches(0.1), Inches(2.3), Inches(0.95), bgc)
        p = bx.text_frame.paragraphs[0]; p.text = it; p.font.size = Pt(13); p.font.color.rgb = DG; p.font.name = 'Microsoft YaHei'; p.alignment = PP_ALIGN.CENTER

# ===== 第7页：Spring Cloud详解 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '2. Spring Cloud 微服务架构详解', 'SPRING CLOUD ARCHITECTURE'); pn(sl, 7); bbar(sl)
techs = [('Spring Boot','业务服务基础框架\n自动配置、内嵌容器\nIoC/DI管理组件',GM),
    ('Spring Cloud\nGateway','统一API网关\n路由转发、负载均衡\n限流熔断、跨域处理',BL),
    ('Nacos','服务注册与发现\n集中配置管理\n动态配置下发',OR),
    ('OpenFeign','声明式HTTP客户端\n服务间远程调用\n负载均衡集成',PU)]
for i,(t,d,c) in enumerate(techs):
    x = Inches(0.5)+Inches(3.15)*i; bx = rn(sl, x, Inches(1.6), Inches(2.9), Inches(2.5), W)
    bx.line.color.rgb = c; bx.line.width = Pt(2); rr(sl, x, Inches(1.6), Inches(2.9), Inches(0.07), c)
    tb(sl, x+Inches(0.2), Inches(1.85), Inches(2.5), Inches(0.5), t, 18, c, True, PP_ALIGN.CENTER)
    mt(sl, x+Inches(0.2), Inches(2.5), Inches(2.5), Inches(1.5), d.split('\n'), 13, DG, 1.4)
mt(sl, Inches(0.8), Inches(4.5), Inches(11.5), Inches(2.5), [
    '💡 微服务核心优势：',
    '  • 高度模块化 —— 按业务领域拆分为8个独立微服务，高内聚低耦合',
    '  • 独立部署 —— 每个服务可单独编译、测试、发布，互不影响',
    '  • 技术栈灵活 —— 不同服务可根据场景选择最优技术方案',
    '  • 故障隔离 —— 单个服务故障不会导致整个系统崩溃'], 14, DG, 1.5)

# ===== 第8页：前端技术+数据存储+其他 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '2. 前端技术栈 & 数据存储 & 其他技术', 'FRONTEND & DATA STORAGE & OTHERS'); pn(sl, 8); bbar(sl)
card(sl, Inches(0.6), Inches(1.6), Inches(4.0), Inches(5.3), '前端技术栈 (Vue 3 生态)', [
    '◆ Vue 3 + Vite — 响应式UI框架','◆ Element Plus — 表格/表单/弹窗组件',
    '◆ Vue Router 4 — 路由与导航守卫','◆ Pinia — 状态管理(Token/角色/权限)',
    '◆ Axios — HTTP异步请求封装','◆ ECharts — 仪表盘数据可视化',
    '◆ 高德地图 API — 地块空间展示'], BL)
card(sl, Inches(4.9), Inches(1.6), Inches(4.0), Inches(5.3), '数据存储架构', [
    '◆ MySQL 8.0 — 关系型数据库','  按微服务分库：base/plant/task/',
    '  input/trace/user/file','  行级锁+事务保证一致性',
    '◆ Redis — 缓存中间件','  热点字典/配置缓存',
    '  旁路缓存模式 降低数据库负载'], GM)
card(sl, Inches(9.2), Inches(1.6), Inches(3.8), Inches(5.3), '辅助技术', [
    '◆ 高德地图 + GeoJSON','  地块多边形可视化',
    '◆ PDFBox','  结构化溯源报告生成',
    '◆ ZXing','  溯源码二维码编码',
    '◆ JWT + Token','  无状态身份认证',
    '◆ RBAC权限模型','  前后端双重鉴权'], OR)

# ===== 第9页：系统建设目标 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '3. 系统分析 — 建设目标与可行性', 'SYSTEM OBJECTIVES & FEASIBILITY'); pn(sl, 9); bbar(sl)
goals = [('🌱','基础信息管理','地块/作物/种子/员工\n角色权限的集中维护'),
    ('📋','种植计划管理','计划创建/审核/执行\n变更/归档全流程管理'),
    ('🔧','农事任务协同','任务分派/执行反馈\n验收和异常上报'),
    ('📦','投入品管理','目录/供应商/库存\n出入库/使用记录完整链'),
    ('📄','溯源报告生成','采收登记+附件归档\n二维码+PDF报告自动生成')]
for i,(ico,t,d) in enumerate(goals):
    x = Inches(0.5)+Inches(2.5)*i
    c = sl.shapes.add_shape(MSO_SHAPE.OVAL, x+Inches(0.7), Inches(1.7), Inches(0.9), Inches(0.9))
    c.fill.solid(); c.fill.fore_color.rgb = GP; c.line.fill.background()
    p = c.text_frame.paragraphs[0]; p.text = ico; p.font.size = Pt(28); p.alignment = PP_ALIGN.CENTER
    tb(sl, x+Inches(0.1), Inches(2.8), Inches(2.3), Inches(0.4), t, 15, GD, True, PP_ALIGN.CENTER)
    tb(sl, x+Inches(0.1), Inches(3.3), Inches(2.3), Inches(1.2), d, 11, MG, False, PP_ALIGN.CENTER)
tb(sl, Inches(0.8), Inches(4.8), Inches(11.5), Inches(1.0), '🎯 总体目标：建立一套覆盖生产前（基础数据准备）→ 生产中（计划→任务→投入品）→ 生产后（采收→溯源→归档）的全过程数字化管理平台', 16, GD, True)
tb(sl, Inches(0.8), Inches(5.8), Inches(11.5), Inches(1.2), '✓ 技术可行：全部开源技术栈(Vue/Spring Cloud/MySQL/Redis)，技术成熟、社区活跃\n✓ 经济可行：无需商业授权，降低人工统计成本，提高管理效率\n✓ 操作可行：B/S架构，浏览器访问，角色化功能分配，降低学习门槛', 12, DG)

# ===== 第10页：功能需求 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '3. 系统分析 — 功能需求与角色', 'FUNCTIONAL REQUIREMENTS & ROLES'); pn(sl, 10); bbar(sl)
for i,(t,items,tc) in enumerate([('基础数据与\n组织权限',['地块档案（含GeoJSON）','作物品种档案管理','员工/用户/角色管理','RBAC菜单权限控制'],GM),
    ('生产过程\n管理',['种植计划CRUD+流转','计划审核与变更','农事任务执行反馈','任务验收与异常上报'],BL),
    ('投入品与\n溯源',['投入品分类/目录/供应商','库存/出入库流水','采收记录管理','二维码+PDF溯源报告'],OR)]):
    card(sl, Inches(0.5)+Inches(4.2)*i, Inches(1.6), Inches(3.9), Inches(3.2), t, items, tc)
tb(sl, Inches(0.8), Inches(5.2), Inches(11.5), Inches(0.4), '👥 多角色协作体系', 18, GD, True)
for i,(role,perm,desc,color) in enumerate([('管理员','admin/*:*:*','用户/角色/菜单/系统参数',BL),('农场主','owner','工作台/计划流程/溯源查看',GM),
    ('农事员','worker','任务执行/投入品领用/异常上报',OR),('质检员','inspector','任务验收/溯源详情/报告生成',PU)]):
    x = Inches(0.4)+Inches(3.2)*i; bx = rn(sl, x, Inches(5.7), Inches(2.9), Inches(1.3), W)
    bx.line.color.rgb = color; bx.line.width = Pt(2)
    rr(sl, x, Inches(5.7), Inches(2.9), Inches(0.38), color)
    tb(sl, x+Inches(0.1), Inches(5.72), Inches(2.7), Inches(0.35), f'{role} ({perm})', 11, W, True, PP_ALIGN.CENTER)
    tb(sl, x+Inches(0.1), Inches(6.15), Inches(2.7), Inches(0.75), desc, 10, DG, False, PP_ALIGN.CENTER)

# ===== 第11页：非功能需求 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '3. 系统分析 — 非功能需求', 'NON-FUNCTIONAL REQUIREMENTS'); pn(sl, 11); bbar(sl)
for i,(t,items) in enumerate([('⚡ 性能需求',['• 日常查询响应 < 1秒','• 多实例+Nacos负载均衡','• Redis缓存热点数据','• 分页/虚拟滚动防卡顿','• 高并发下事务一致性']),
    ('🔒 安全需求',['• JWT Token无状态认证','• RBAC前后端双重鉴权','• 参数化查询防SQL注入','• 操作日志AOP记录','• 路由守卫+权限指令']),
    ('📱 兼容性需求',['• Chrome/Edge/Firefox','• 服务端跨平台部署','• 浏览器访问无需插件','• 响应式设计（平板适配）','• 渐进增强老旧浏览器']),
    ('🔧 可扩展性',['• 8个独立微服务模块','• 新增功能可独立部署','• Nacos动态配置管理','• 预留物联网/传感器接口','• OpenFeign松耦合通信'])]):
    card(sl, Inches(0.3)+Inches(3.25)*i, Inches(1.6), Inches(3.0), Inches(5.3), t, items)

# ===== 第12页：总体架构图 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '4. 系统设计 — 总体架构图 ⭐重点', 'SYSTEM ARCHITECTURE (KEY POINT)'); pn(sl, 12); bbar(sl)
fb(sl, Inches(5.2), Inches(1.5), Inches(2.8), Inches(0.7), '👤 用户浏览器\n(Vue 3 管理端)', BL, 13)
da(sl, Inches(6.3), Inches(2.25), Inches(0.5), Inches(0.3), BL)
fb(sl, Inches(4.0), Inches(2.7), Inches(5.2), Inches(0.7), 'Spring Cloud Gateway (API网关)\n统一入口·路由转发·限流熔断·跨域处理', GD, 13)
da(sl, Inches(6.3), Inches(3.45), Inches(0.5), Inches(0.3), GD)
fb(sl, Inches(9.5), Inches(2.7), Inches(2.8), Inches(0.7), 'Nacos\n注册中心+配置中心', OR, 13)
svcs = ['user\n用户服务','base\n基础数据','plant\n种植计划','task\n农事任务','input\n投入品','trace\n溯源','file\n文件服务','common\n公共模块']
svc_colors = [GM,GL,BL,OR,PU,GD,MG,TC]
for i,(svc,color) in enumerate(zip(svcs, svc_colors)):
    if i<4: x=Inches(0.5)+Inches(3.15)*i; y=Inches(3.9)
    else: x=Inches(0.5)+Inches(3.15)*(i-4); y=Inches(5.1)
    fb(sl, x, y, Inches(2.9), Inches(1.0), svc, color, 11)
rr(sl, Inches(0.5), Inches(6.3), Inches(12.3), Inches(0.05), LG)
tb(sl, Inches(0.8), Inches(6.45), Inches(11.5), Inches(0.5), '数据层：MySQL分库(user/base/plant/task/input/trace/file) + Redis缓存 + GeoJSON空间数据', 13, MG, False, PP_ALIGN.CENTER)
tb(sl, Inches(0.5), Inches(6.0), Inches(12.3), Inches(0.3), '⬌ OpenFeign 服务间通信 ⬎', 11, OR, False, PP_ALIGN.CENTER)

# ===== 第13页：微服务模块划分 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '4. 系统设计 — 微服务模块划分 ⭐重点', 'MICROSERVICE MODULE DIVISION (KEY POINT)'); pn(sl, 13); bbar(sl)
mods = [('user','用户与权限','RBAC/登录/用户角色菜单',GD),('base','基础数据','地块GeoJSON/作物/员工',GM),
    ('plant','种植计划','状态机/审核/变更/采收',BL),('task','农事任务','分派/执行/验收/异常',OR),
    ('input','投入品管理','分类/库存/出入库/使用',PU),('trace','质量溯源','数据聚合/二维码/PDF',RD),
    ('file','文件管理','上传下载/绑定/归档',MG),('gateway','API网关','路由/跨域/负载均衡',TC)]
for i,(code,title,desc,color) in enumerate(mods):
    if i<4: x=Inches(0.3)+Inches(3.25)*i; y=Inches(1.6)
    else: x=Inches(0.3)+Inches(3.25)*(i-4); y=Inches(3.9)
    fb(sl, x, y, Inches(3.0), Inches(0.55), f'farm-cultivation-{code}', color, 11)
    mt(sl, x+Inches(0.1), y+Inches(0.7), Inches(2.8), Inches(1.3), [
        {'t': title, 's': 13, 'b': True, 'c': color}] + [{'t': l, 's': 10, 'c': DG} for l in desc.split('/')], ls=1.2)
tb(sl, Inches(0.8), Inches(6.3), Inches(11.5), Inches(0.7), '⚙ OpenFeign声明式调用 | 公共依赖：farm-cultivation-common(统一返回体/异常处理/共享模型)\n🔑 关键外键串联：plan_id → task_id → plot_id → crop_id → inventory_id 实现全流程数据关联', 12, DG)

# ===== 第14页：核心业务流程图 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '4. 系统设计 — 核心业务流程图 ⭐重点', 'CORE BUSINESS FLOW (KEY POINT)'); pn(sl, 14); bbar(sl)
for i,(t,c) in enumerate([('基础数据准备',GM),('创建种植计划',BL),('计划审核执行',OR),('农事任务分派',PU),
    ('执行反馈验收',GD),('投入品领用',TC),('采收登记',RD),('溯源生成报告',DG)]):
    x = Inches(0.3)+Inches(1.6)*i; fb(sl, x, Inches(1.8), Inches(1.4), Inches(1.2), t, c, 12)
    if i<7: ar(sl, x+Inches(1.45), Inches(2.2), Inches(0.12), Inches(0.35), GL)
for i,(t,items) in enumerate([('📌 计划状态机',['草稿→审核中→执行中→完成→归档','支持驳回/变更/终止等流转','自动生成PP开头计划编号']),
    ('🔧 任务协作',['基于计划生成任务(RW开头编号)','执行反馈：签到/天气/照片/视频','验收表：评分/评论/最终决定']),
    ('📦 投入品链路',['分类→目录→供应商→入库→出库→使用','按plan_id/task_id关联使用记录','溯源可查各环节投入品情况'])]):
    card(sl, Inches(0.5)+Inches(4.2)*i, Inches(3.4), Inches(3.9), Inches(2.6), t, items)
tb(sl, Inches(0.8), Inches(6.3), Inches(11.5), Inches(0.7), '💡 设计亮点：plan_id串联全过程 | 状态机保证业务流程合法性 | 业务附件全流程绑定', 13, GD, True)

# ===== 第15页：数据库设计 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '4. 系统设计 — 数据库设计 ⭐重点', 'DATABASE DESIGN (KEY POINT)'); pn(sl, 15); bbar(sl)
tb(sl, Inches(0.8), Inches(1.5), Inches(11.5), Inches(0.4), '📊 按业务域分库设计（MySQL + Redis）', 20, GD, True)
for i,(db,desc,color) in enumerate([('farm_user','用户/角色/菜单\nRBAC权限表',GD),('farm_base','地块(GeoJSON)\n作物/员工/字典',GM),
    ('farm_plant','种植计划/审核\n变更/采收记录',BL),('farm_task','任务/执行反馈\n验收/异常记录',OR),
    ('farm_input','分类/目录/供应商\n库存/出入库/使用',PU),('farm_trace','溯源记录/报告\n二维码元数据',RD),('farm_file','文件信息/业务绑定\n归档记录',MG)]):
    x = Inches(0.3)+Inches(1.85)*i; fb(sl, x, Inches(2.1), Inches(1.7), Inches(1.5), f'{db}\n\n{desc}', color, 11)
tb(sl, Inches(0.8), Inches(4.0), Inches(11.5), Inches(0.4), '📋 核心数据表关联 (通过外键串联全流程)', 16, DG, True)
tables = ['sys_user\n(user_id)','base_plot\n(plot_id)','base_crop\n(crop_id)','plant_plan\n(plan_id)','task_info\n(task_id)','input_inventory\n(inventory_id)','trace_record\n(trace_no)']
for i,t in enumerate(tables):
    x = Inches(0.3)+Inches(1.8)*i; bx = rn(sl, x, Inches(4.6), Inches(1.6), Inches(0.9), GP)
    p = bx.text_frame.paragraphs[0]; p.text = t; p.font.size = Pt(10); p.font.color.rgb = DG; p.font.name = 'Microsoft YaHei'; p.alignment = PP_ALIGN.CENTER
    if i<6: ar(sl, x+Inches(1.65), Inches(4.9), Inches(0.12), Inches(0.3), LG)
mt(sl, Inches(0.8), Inches(5.8), Inches(11.5), Inches(1.2), [
    '✓ 按微服务边界分库，服务与数据库一一对应，降低耦合',
    '✓ 各表以自增主键作为实体唯一标识，满足三范式要求',
    '✓ 通过plan_id/task_id/plot_id/crop_id/inventory_id等外键实现全流程串联',
    '✓ Redis缓存热点字典/配置数据，旁路缓存模式保证最终一致性'], 12, DG, 1.5)

# ===== 第16页：用户管理与RBAC =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '5. 系统实现 — 用户管理与RBAC权限 ⭐重点', 'USER MANAGEMENT & RBAC (KEY POINT)'); pn(sl, 16); bbar(sl)
tb(sl, Inches(0.8), Inches(1.5), Inches(11.5), Inches(0.4), '🔐 RBAC权限模型 (user微服务 /user/**)', 18, GD, True)
for i,(t,c) in enumerate([('sys_user',BL),('sys_user_role',MG),('sys_role',GM),('sys_role_menu',MG),('sys_menu',OR)]):
    x = Inches(0.5)+Inches(2.5)*i; fb(sl, x, Inches(2.1), Inches(2.2), Inches(0.6), t, c, 12)
    if i<4: ar(sl, x+Inches(2.25), Inches(2.25), Inches(0.2), Inches(0.3), LG)
tb(sl, Inches(0.8), Inches(2.9), Inches(11.5), Inches(0.3), '用户 ←→ 角色 (多对多) ←→ 菜单/权限标识 (多对多) → 路由守卫 + 后端接口鉴权', 13, MG, False, PP_ALIGN.CENTER)
for i,(t,desc,color) in enumerate([('用户管理',['账号/昵称/手机/状态检索','新增/批量删除/启用切换','菜单权限分配'],BL),
    ('角色管理',['角色CRUD','关联菜单权限','assignMenu方法'],GM),('菜单管理',['树形表格层级展示','路由/组件/权限标识','添加子节点/编辑/删除'],OR),
    ('权限控制',['前端：路由守卫+权限指令','后端：接口二次验证','前后端双重鉴权'],GD)]):
    card(sl, Inches(0.3)+Inches(3.25)*i, Inches(3.5), Inches(3.0), Inches(2.8), t, desc, color)
tb(sl, Inches(0.8), Inches(6.5), Inches(11.5), Inches(0.5), '💡 实现要点：SysUserServiceImpl维护用户-角色关系 | SysRoleServiceImpl.assignMenu实现角色-菜单绑定 | SysMenuServiceImpl构建树形菜单并同步到用户', 11, DG)

# ===== 第17页：系统首页与数据看板 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '5. 系统实现 — 系统首页与数据看板 ⭐重点', 'DASHBOARD & DATA VISUALIZATION (KEY POINT)'); pn(sl, 17); bbar(sl)
card(sl, Inches(0.6), Inches(1.5), Inches(5.8), Inches(2.5), '首页数据看板布局', [
    '📊 统计卡片：基地面积/种养品种/地块数/计划数',
    '🥧 圆饼图：任务协作状态分布', '📈 折线图：投入品库存趋势+溯源趋势',
    '📋 进度条：种植计划完成进度', '🗺️ 地图概览：地块空间分布一目了然'], GD)
card(sl, Inches(6.8), Inches(1.5), Inches(5.8), Inches(2.5), 'ECharts 数据可视化', [
    '◆ 仪表盘统计：任务完成/待处理/超期', '◆ 库存趋势：种子/化肥/农药变化',
    '◆ 溯源数量：按月份统计报告生成量', '◆ 计划进度：各阶段完成百分比',
    '◆ 饼图/折线图/柱状图多维度呈现'], BL)
tb(sl, Inches(0.8), Inches(4.3), Inches(11.5), Inches(0.4), '📊 可视化数据示例（ECharts图表模拟）', 14, DG, True)
chart_bg = rr(sl, Inches(0.8), Inches(4.8), Inches(11.7), Inches(2.2), RGBColor(0xFA,0xFA,0xFA)); chart_bg.line.color.rgb = LG
# 柱状图模拟
for i,(h,c) in enumerate([(1.4,GM),(1.0,BL),(0.7,OR),(0.5,PU),(0.3,GD)]):
    rr(sl, Inches(1.5)+Inches(1.0)*i, Inches(6.3)-Inches(h), Inches(0.6), Inches(h), c)
tb(sl, Inches(1.3), Inches(6.4), Inches(5), Inches(0.3), '1月    2月    3月    4月    5月    (投入品库存趋势)', 9, MG, False, PP_ALIGN.CENTER)
# 折线图模拟
pts = [(Inches(8.0),Inches(5.5)),(Inches(9.0),Inches(5.1)),(Inches(10.0),Inches(5.6)),(Inches(11.0),Inches(5.2))]
for i in range(3):
    s = sl.shapes.add_connector(MSO_CONNECTOR_TYPE.STRAIGHT, pts[i][0], pts[i][1], pts[i+1][0], pts[i+1][1])
    s.line.color.rgb = GM; s.line.width = Pt(2)
for pt in pts:
    d = sl.shapes.add_shape(MSO_SHAPE.OVAL, pt[0]-Inches(0.08), pt[1]-Inches(0.08), Inches(0.16), Inches(0.16))
    d.fill.solid(); d.fill.fore_color.rgb = GM; d.line.fill.background()
tb(sl, Inches(7.8), Inches(6.4), Inches(4), Inches(0.3), 'Q1      Q2      Q3      Q4      (溯源趋势)', 9, MG, False, PP_ALIGN.CENTER)

# ===== 第18页：地块地图管理 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '5. 系统实现 — 地块地图管理（亮点功能）⭐重点', 'PLOT MAP MANAGEMENT (HIGHLIGHT)'); pn(sl, 18); bbar(sl)
tb(sl, Inches(0.8), Inches(1.5), Inches(5.5), Inches(0.3), '🗺️ 技术实现方案', 18, GD, True)
mt(sl, Inches(0.8), Inches(2.0), Inches(6.0), Inches(3.0), [
    '◆ 数据库存储：center_lng/center_lat/boundary_points/geo_json',
    '◆ 前端组件：PlotMapCanvas + PlotEditorMap',
    '◆ 地图SDK：高德地图API加载底图',
    '◆ 多边形图层：依据边界坐标绘制地块多边形',
    '◆ 交互操作：缩放至中心、调整中心点、编辑边界',
    '◆ 图层切换：标准地图 + 卫星地图'], 12, DG, 1.5)
map_bg = rr(sl, Inches(7.5), Inches(1.5), Inches(5.3), Inches(4.0), RGBColor(0xE8,0xF5,0xE9)); map_bg.line.color.rgb = LG
tb(sl, Inches(8.0), Inches(1.6), Inches(4.3), Inches(0.3), '📍 地块地图可视化（模拟）', 12, DG, True)
plots = [(Inches(8.5),Inches(2.3),Inches(1.6),Inches(1.2),GP,'A-001\n12.5亩'),
    (Inches(10.3),Inches(2.1),Inches(1.8),Inches(1.4),RGBColor(0xBB,0xDE,0xFB),'A-002\n8.3亩'),
    (Inches(8.8),Inches(3.8),Inches(1.4),Inches(0.9),RGBColor(0xFF,0xF9,0xC4),'B-001\n15.0亩'),
    (Inches(10.5),Inches(3.6),Inches(1.5),Inches(1.0),RGBColor(0xFF,0xCC,0xBC),'B-002\n6.7亩')]
for x,y,w,h,c,label in plots:
    pl = rn(sl, x, y, w, h, c); pl.line.color.rgb = MG
    p = pl.text_frame.paragraphs[0]; p.text = label; p.font.size = Pt(9); p.font.color.rgb = DG; p.font.name = 'Microsoft YaHei'; p.alignment = PP_ALIGN.CENTER
tb(sl, Inches(8.0), Inches(5.6), Inches(4.3), Inches(0.3), '🟢已种植  🔵计划中  🟡待耕作  🟠休耕中', 9, MG)
tb(sl, Inches(0.8), Inches(5.5), Inches(11.5), Inches(1.5), '💡 创新亮点：将农田地块从纸质文件变为可视化图形，支持空间操作（定位/缩放/编辑边界），\n与传统文字列表相比，地图化管理更直观，便于管理者快速掌握土地使用情况', 14, GD, True)

# ===== 第19页：种植计划与状态机 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '5. 系统实现 — 种植计划与状态机 ⭐重点', 'PLANTING PLAN & STATE MACHINE (KEY POINT)'); pn(sl, 19); bbar(sl)
tb(sl, Inches(0.8), Inches(1.5), Inches(11.5), Inches(0.4), '🔄 种植计划状态机流转', 18, GD, True)
for i,(name,color) in enumerate([('草稿',GP),( '审核中',RGBColor(0xBB,0xDE,0xFB)),('执行中',GM),('完成',RGBColor(0xFF,0xE0,0xB2)),('归档',RGBColor(0xD1,0xC4,0xE9))]):
    x = Inches(0.5)+Inches(2.5)*i; fb(sl, x, Inches(2.1), Inches(2.2), Inches(0.7), name, color, 14)
    if i<4: ar(sl, x+Inches(2.25), Inches(2.3), Inches(0.2), Inches(0.3), GL)
fb(sl, Inches(2.0), Inches(3.0), Inches(2.2), Inches(0.5), '驳回 (可重新编辑)', RD, 11)
fb(sl, Inches(8.5), Inches(3.0), Inches(2.2), Inches(0.5), '终止 (流程结束)', DG, 11)
tb(sl, Inches(0.8), Inches(3.8), Inches(11.5), Inches(0.3), '📋 关键实现逻辑', 16, DG, True)
for i,(t,desc) in enumerate([('编号生成',['自动生成PP开头计划编号','默认状态/年份/创建时间','保存前检查作物档案有效性']),
    ('状态控制',['仅草稿/驳回态可编辑删除','状态转换有严格规则','保证业务流程合法性']),
    ('审核变更',['计划审核表记录审批意见','计划变更表记录变更内容','全过程留痕可追溯']),
    ('任务关联',['plan_id串联所有任务','可查询计划下任务执行情况','计划是安排，任务是执行'])]):
    card(sl, Inches(0.3)+Inches(3.25)*i, Inches(4.2), Inches(3.0), Inches(2.6), t, desc)
tb(sl, Inches(0.8), Inches(7.0), Inches(11.5), Inches(0.3), '💡 PlantPlanServiceImpl：自动生成PP编号 | 检查作物/种子档案有效性 | 状态流转规则 | 审核表/变更表记录全量历史', 10, MG)

# ===== 第20页：任务协作与投入品 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '5. 系统实现 — 任务协作与投入品管理 ⭐重点', 'TASK & INPUT MANAGEMENT (KEY POINT)'); pn(sl, 20); bbar(sl)
tb(sl, Inches(0.8), Inches(1.5), Inches(5.5), Inches(0.35), '🔧 农事任务管理 (task微服务)', 17, GD, True)
for i,(name,desc,color) in enumerate([('task_info','任务基本信息\nRW开头编号',GM),('task_execution','执行反馈\n签到/天气/照片',BL),
    ('task_inspection','任务验收\n评分/评论/决定',OR),('task_anomaly','异常上报\n病虫害/灾害',RD)]):
    x = Inches(0.3)+Inches(1.55)*i; fb(sl, x, Inches(2.0), Inches(1.4), Inches(1.0), f'{name}\n{desc}', color, 10)
for i,(t,c) in enumerate([('待处理',MG),('进行中',BL),('待验收',OR),('完成',GM)]):
    x = Inches(0.3)+Inches(1.65)*i; fb(sl, x, Inches(3.2), Inches(1.45), Inches(0.5), t, c, 10)
    if i<3: ar(sl, x+Inches(1.5), Inches(3.3), Inches(0.12), Inches(0.3), GL)
tb(sl, Inches(6.6), Inches(1.5), Inches(6), Inches(0.35), '📦 投入品管理 (input微服务)', 17, OR, True)
for i,(name,color) in enumerate([('分类/目录',GM),('供应商',BL),('库存/出入库',OR),('使用记录',RD)]):
    x = Inches(6.8)+Inches(1.55)*i; fb(sl, x, Inches(2.0), Inches(1.4), Inches(0.6), name, color, 10)
    if i<3: ar(sl, x+Inches(1.45), Inches(2.15), Inches(0.08), Inches(0.3), LG)
tb(sl, Inches(6.6), Inches(3.2), Inches(6), Inches(0.5), 'input_usage_record通过\ninventory_id/plan_id/task_id/plot_id\n关联到具体投入品使用行为', 11, DG)
card(sl, Inches(0.3), Inches(4.0), Inches(6.1), Inches(2.8), '任务执行反馈细节', [
    '◆ 签到时间 + 开始/结束时间', '◆ 天气情况记录', '◆ 执行事项描述',
    '◆ 现场照片/视频上传', '◆ 验收表：评分/评论/最终决定(通过/退回)',
    '◆ 异常表：病虫害/自然灾害/设备故障 + 处理方案'], GM)
card(sl, Inches(6.8), Inches(4.0), Inches(6.0), Inches(2.8), '投入品管理链路', [
    '◆ 种子/化肥/农药等目录化维护', '◆ 供应商信息管理',
    '◆ 入库/出库流水记录', '◆ 库存数量实时更新',
    '◆ 使用记录关联计划/任务/地块', '◆ 溯源服务可追溯各环节投入品使用情况'], OR)

# ===== 第21页：文件归档与溯源聚合 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '5. 系统实现 — 文件归档与溯源聚合（亮点功能）⭐重点', 'FILE ARCHIVING & TRACEABILITY (HIGHLIGHT)'); pn(sl, 21); bbar(sl)
card(sl, Inches(0.6), Inches(1.5), Inches(5.8), Inches(2.5), '文件归档 (file微服务)', [
    '◆ SysFileServiceImpl上传即关联', '◆ bizType/bizId/bizSubType绑定',
    '◆ 计划附件/任务照片/异常图片', '◆ 投入品附件/采收图片',
    '◆ 溯源二维码和PDF报告自动归档', '◆ 全流程附件按业务主键可查'], GM)
card(sl, Inches(6.8), Inches(1.5), Inches(5.8), Inches(2.5), '溯源聚合 (trace微服务)', [
    '◆ TraceRecordServiceImpl聚合多源数据', '◆ 通过PlantPlanClient获取种植计划',
    '◆ 调用input/task/file服务接口', '◆ 聚合到traceMap并写入trace_data',
    '◆ 构造标准化区块组织溯源信息', '◆ 自动生成TRACE开头溯源码'], RD)
tb(sl, Inches(0.8), Inches(4.3), Inches(11.5), Inches(0.4), '📊 溯源报告生成流程', 16, GD, True)
for i,(t,c) in enumerate([('获取种植\n计划信息',GM),('聚合任务\n投入品数据',BL),('整合采收\n附件信息',OR),('生成TRACE\n溯源码',PU),('QRCodeUtils\n生成二维码',RD),('PDFBox\n输出PDF报告',GD),('归档至\n文件服务',MG)]):
    x = Inches(0.3)+Inches(1.85)*i; fb(sl, x, Inches(4.9), Inches(1.65), Inches(1.0), t, c, 11)
    if i<6: ar(sl, x+Inches(1.7), Inches(5.2), Inches(0.12), Inches(0.35), GL)
mt(sl, Inches(0.8), Inches(6.1), Inches(11.5), Inches(0.9), [
    '💡 溯源报告包含：产品基本信息、产地环境、种子档案、农事操作、投入品使用、采收信息、质量与附件、溯源产物',
    '💡 "内部归档 + 外部查询"模式：二维码拼接公开溯源页面地址，扫码即可查阅'], 12, DG, 1.5)

# ===== 第22页：系统测试——环境与方法 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '6. 系统测试 — 测试环境与方法', 'TESTING ENVIRONMENT & METHOD'); pn(sl, 22); bbar(sl)
card(sl, Inches(0.6), Inches(1.5), Inches(6.0), Inches(3.0), '测试环境', [
    '◆ 操作系统：Windows 10/11 64位', '◆ JDK版本：与生产环境一致',
    '◆ 框架：Spring Boot + Spring Cloud', '◆ 注册/配置中心：Nacos',
    '◆ 前端：Node.js + Vite + Vue 3', '◆ 数据库：MySQL 8.0',
    '◆ 缓存：Redis', '◆ 客户端：Chrome/Edge/Firefox'], GM)
card(sl, Inches(7.0), Inches(1.5), Inches(5.8), Inches(3.0), '测试目的与方法', [
    '◆ 测试目的：验证需求功能是否达标', '  - 业务流程连贯性检查',
    '  - 跨模块/跨库/跨服务数据一致性', '  - 前后台显示与数据库保存一致性',
    '◆ 测试方法：', '  - 黑盒测试：各角色操作场景验证',
    '  - 接口测试：Postman检查请求/响应',
    '  - 集成测试：Maven测试上下文加载',
    '  - 流程串联：端到端业务全流程验证'], BL)
tb(sl, Inches(0.8), Inches(4.8), Inches(11.5), Inches(0.4), '📋 测试范围', 18, GD, True)
mt(sl, Inches(0.8), Inches(5.3), Inches(11.5), Inches(1.7), [
    '→ 身份认证 → 地块及空间信息管理 → 种植计划全流程 → 任务安排与验收',
    '→ 投入品出入库记录 → 采收完成信息保存 → 溯源编号/二维码/PDF生成 → 外部页面traceNo查询',
    '', '核心测试路径："基础档案 → 计划编制与流转 → 农事任务协同 → 投入品进销用 → 采收闭环 → 溯源生成与对外查询"'], 13, DG, 1.5)

# ===== 第23页：功能测试用例 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '6. 系统测试 — 功能测试用例', 'FUNCTIONAL TEST CASES'); pn(sl, 23); bbar(sl)
test_cases = [
    ('用户与权限', ['用户登录/登出','Token认证与刷新','角色/菜单权限控制','路由守卫校验'], GM),
    ('基础数据', ['地块新增/编辑/删除','GeoJSON地图展示','作物品种CRUD','员工信息管理'], BL),
    ('种植计划', ['计划创建与状态流转','计划审核(通过/驳回)','计划变更与记录','采收记录管理'], OR),
    ('农事任务', ['任务分派与领取','执行反馈(签到/照片)','任务验收(评分/通过)','异常上报与处理'], PU),
    ('投入品与溯源', ['投入品目录/库存管理','出入库流水记录','溯源报告生成','二维码+PDF输出'], RD),
]
for i,(t,items,color) in enumerate(test_cases):
    if i<3: x=Inches(0.3); y=Inches(1.5)+Inches(1.95)*i
    else: x=Inches(6.6); y=Inches(1.5)+Inches(1.95)*(i-3)
    card(sl, x, y, Inches(6.0), Inches(1.75), t, items, color)
tb(sl, Inches(0.8), Inches(7.1), Inches(11.5), Inches(0.3), '✅ 所有测试用例结论均为"通过"，系统在指定条件下可实现相应功能，业务数据流可追踪', 12, GD, True)

# ===== 第24页：测试结果分析 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '6. 系统测试 — 测试结果分析', 'TEST RESULT ANALYSIS'); pn(sl, 24); bbar(sl)
card(sl, Inches(0.6), Inches(1.5), Inches(5.8), Inches(5.0), '✅ 测试成果', [
    '✓ 系统主要流程可形成闭合回路', '✓ 种植计划-任务-投入品-采收-溯源',
    '  关系全面，业务流体现良好', '✓ 前端页面与后端接口模块划分一致',
    '✓ 附件归档/地图展示/溯源报告', '  自动生成等方面有自身特点',
    '✓ 注重数据关系及过程可追溯性',
    '✓ 模块划分清晰、服务可拓展性高'], GM)
card(sl, Inches(6.8), Inches(1.5), Inches(5.8), Inches(5.0), '⚠ 存在不足', [
    '❶ 用户认证与密码管理仍为简易方式', '  安全性有待加强',
    '❷ 自动化测试覆盖率较低', '  主要依赖启动测试与人工联调',
    '❸ 运行时参数使用Nacos或本地固定路径', '  如文件上传位置直接写死在代码中',
    '', '后续优化方向：',
    '→ 增强安全：密码加密 + 标准JWT',
    '→ 自动化测试 + 压力测试',
    '→ 接入物联网/传感器数据'], OR)

# ===== 第25页：总结 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '7. 总结 — 项目成果', 'SUMMARY — PROJECT ACHIEVEMENTS'); pn(sl, 25); bbar(sl)
card(sl, Inches(0.6), Inches(1.5), Inches(5.8), Inches(5.3), '🏆 项目完成情况', [
    '✓ 完成需求分析到系统实现全流程', '✓ 基于Spring Cloud微服务体系结构',
    '✓ 8个独立业务微服务 + 网关', '✓ MySQL分库 + Redis缓存',
    '✓ Vue 3管理端完整开发',
    '✓ 地块地图化管理（GeoJSON+高德地图）',
    '✓ 种植计划状态机全生命周期管理',
    '✓ 农事任务协作+投入品完整链路',
    '✓ 溯源聚合+二维码+PDF报告自动生成'], GM)
card(sl, Inches(6.8), Inches(1.5), Inches(5.8), Inches(5.3), '💡 项目特色与价值', [
    '✦ 全流程闭环：从基础数据→计划→任务→\n  投入品→采收→溯源一条龙',
    '✦ 地块可视化：地图化管理替代纸质文件',
    '✦ 智能溯源：自动聚合多源数据生成可验\n  证的二维码及PDF报告',
    '✦ 松耦合架构：微服务+分库+独立部署',
    '✦ 质量追溯应用价值高，可支撑品牌化建设',
    '', '技术栈：Spring Cloud + Nacos + Vue 3',
    '       + MySQL + Redis + 高德地图 + ECharts'], GD)

# ===== 第26页：展望 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl); hdr(sl, '7. 总结 — 未来展望', 'SUMMARY — FUTURE OUTLOOK'); pn(sl, 26); bbar(sl)
card(sl, Inches(0.6), Inches(1.5), Inches(3.8), Inches(5.0), '🔐 安全性增强', [
    '• 密码加密存储(Bcrypt)', '• 标准JWT认证方案',
    '• OAuth2.0/Spring Security集成', '• API接口细粒度权限控制',
    '• 操作审计日志完善'], BL)
card(sl, Inches(4.7), Inches(1.5), Inches(3.8), Inches(5.0), '🧪 质量保障', [
    '• 单元测试覆盖率提升', '• JMeter压力测试',
    '• 自动化回归测试', '• CI/CD持续集成流水线',
    '• SonarQube代码质量检测'], GM)
card(sl, Inches(8.8), Inches(1.5), Inches(3.8), Inches(5.0), '🚀 智能化升级', [
    '• 物联网设备数据接入', '• 环境传感器（温湿度/光照/土壤）',
    '• 农机作业调度', '• 水肥一体化智能控制',
    '• AI病虫害识别', '• 从"管理平台"→"智能决策平台"'], OR)
tb(sl, Inches(0.8), Inches(6.8), Inches(11.5), Inches(0.4), ' 🎯 愿景：打造集生产管理、质量追溯、智能决策于一体的现代化智慧农业平台', 16, GD, True, PP_ALIGN.CENTER)

# ===== 第27页：致谢 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl, GD)
rr(sl, Inches(0), Inches(0), prs.slide_width, Inches(0.08), LA)
tb(sl, Inches(1.5), Inches(2.0), Inches(10.3), Inches(1.0), '致  谢', 48, W, True, PP_ALIGN.CENTER)
rr(sl, Inches(5.5), Inches(3.1), Inches(2.3), Inches(0.06), LA)
mt(sl, Inches(1.5), Inches(3.5), Inches(10.3), Inches(3.0), [
    {'t': '感谢指导教师张艺竞老师在课题选题、系统设计、\n论文撰写和修改过程中的耐心指导', 's': 18, 'c': W},
    {'t': '', 's': 10},
    {'t': '感谢学院各位任课教师在大学阶段对本人专业知识、\n工程实践能力和学术规范意识的培养', 's': 16, 'c': GP},
    {'t': '', 's': 10},
    {'t': '感谢同学们在项目交流、功能联调和资料整理过程中给予的帮助与支持', 's': 16, 'c': GP},
    {'t': '', 's': 10},
    {'t': '感谢家人在整个毕业设计阶段给予的理解、鼓励与陪伴', 's': 16, 'c': GP},
], ls=1.4)
rr(sl, Inches(0), Inches(7.42), prs.slide_width, Inches(0.08), LA)
tb(sl, Inches(1.5), Inches(7.0), Inches(10.3), Inches(0.3), '答辩人：张杰', 14, GP, False, PP_ALIGN.CENTER)

# ===== 第28页：结束页 =====
sl = prs.slides.add_slide(prs.slide_layouts[6]); bg(sl, GD)
rr(sl, Inches(0), Inches(0), prs.slide_width, Inches(0.08), LA)
tb(sl, Inches(1.5), Inches(2.2), Inches(10.3), Inches(1.2), '感谢各位老师！', 48, W, True, PP_ALIGN.CENTER)
rr(sl, Inches(5.5), Inches(3.5), Inches(2.3), Inches(0.06), LA)
tb(sl, Inches(1.5), Inches(4.0), Inches(10.3), Inches(1.0), '恳请批评指正', 28, GP, False, PP_ALIGN.CENTER)
tb(sl, Inches(1.5), Inches(5.2), Inches(10.3), Inches(0.5), '基于Spring Cloud微服务的农场耕种作业管理系统的设计与实现', 18, W, False, PP_ALIGN.CENTER)
tb(sl, Inches(1.5), Inches(5.8), Inches(10.3), Inches(0.5), '答辩人：张杰  |  指导教师：张艺竞  |  2026年6月', 14, GP, False, PP_ALIGN.CENTER)
rr(sl, Inches(0), Inches(7.42), prs.slide_width, Inches(0.08), LA)

# ===== 保存 =====
output_path = r'd:\develop\java\FarmCultivation\docs\答辩PPT_农场耕种作业管理系统.pptx'
prs.save(output_path)
print(f'PPT已生成: {output_path}')
print(f'共 {len(prs.slides)} 页')
