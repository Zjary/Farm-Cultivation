from docx import Document
from docx.enum.section import WD_SECTION_START
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt


TITLE_CN = "基于Spring Cloud微服务的农场耕种作业管理系统的设计与实现"
TITLE_EN = "Design and Implementation of a Farm Cultivation Operation Management System Based on Spring Cloud Microservices"
OUTPUT_PATH = "D:/develop/java/FarmCultivation/基于Spring Cloud微服务的农场耕种作业管理系统的设计与实现-毕业论文.docx"

META = {
    "school": "吉林农业科技学院",
    "department": "待填写",
    "grade": "2022级",
    "major": "计算机科学与技术",
    "class_name": "3班",
    "student": "张杰",
    "student_id": "20220002162",
    "tutor": "张艺竞",
    "reviewer": "待填写",
    "date_cn": "2026年6月",
    "name_en": "Zhang Jie",
    "major_en": "Computer Science and Technology",
    "tutor_en": "Zhang Yijing",
}

ABSTRACT_CN = (
    "针对传统农场生产过程中计划分散、农事协同效率低、投入品台账不完整以及采后追溯链条不闭环等问题，"
    "设计并实现了一套基于Spring Cloud微服务的农场耕种作业管理系统。系统采用“Vue 3管理端+Spring Cloud Gateway网关+"
    "Nacos注册配置中心+多业务微服务+MySQL分库”的总体架构，围绕基础数据、用户权限、种植计划、农事任务、投入品管理、"
    "文件归档和质量溯源等核心场景展开。项目实现了地块地图化管理、计划审核与状态流转、任务执行与验收、投入品出入库及使用记录、"
    "采收登记、二维码与PDF溯源报告自动生成等功能。测试结果表明，该系统能够支持农场耕种业务全过程数字化记录，为生产规范化管理和农产品质量追溯提供了可行的软件支撑。"
)

ABSTRACT_EN = (
    "To address scattered planning, low farming collaboration efficiency, incomplete agricultural input records, "
    "and weak traceability in traditional farm production, this thesis designs and implements a farm cultivation "
    "operation management system based on Spring Cloud microservices. The system adopts an overall architecture of "
    "Vue 3 front-end, Spring Cloud Gateway, Nacos-based service registration and configuration management, multiple "
    "business microservices, and MySQL databases. It covers core scenarios including basic data, user permission "
    "management, planting plans, farming tasks, agricultural input management, file archiving, and product traceability. "
    "The system implements map-based plot management, plan approval and status transition, task execution and inspection, "
    "input stock in/out and usage records, harvest registration, as well as automatic generation of QR codes and PDF "
    "traceability reports. Test results show that the system can support the whole-process digital recording of farm "
    "cultivation business and provide practical software support for standardized production management and product quality traceability."
)

KEYWORDS_CN = "Spring Cloud；微服务；智慧农业；农场管理；农产品溯源"
KEYWORDS_EN = "Spring Cloud; microservices; smart agriculture; farm management; agricultural product traceability"

REFERENCES = [
    "[1] 冯志勇, 徐砚伟, 薛霄, 等. 微服务技术发展的现状与展望[J]. 计算机研究与发展, 2020, 57(05): 1103-1122.",
    "[2] 李伟嘉, 苏昕. 数字乡村背景下智慧农业的场景、效应与路径[J]. 科学管理研究, 2023, 41(03): 140-150.",
    "[3] 李建军, 白鹏飞. 我国智慧农业创新实践的现实挑战与应对策略[J]. 科学管理研究, 2023, 41(02): 127-134.",
    "[4] 吕爽, 蔡珊珊. 乡村振兴战略下智慧农业发展路径研究[J]. 中国农机装备, 2024(10): 99-101.",
    "[5] 王慧芳, 蔡渊. 微服务架构下的智慧农业决策支持云平台研究[J]. 内蒙古科技与经济, 2025(13): 128-131,136.",
    "[6] 岳巍. 基于微服务架构的轻量化物联网管理系统设计研究[J]. 信息与电脑, 2025, 37(15): 188-190.",
    "[7] 曾佳. 基于Spring Cloud的微服务架构设计[J]. 电子技术, 2023, 52(01): 54-55.",
    "[8] Magnus L. Microservices with Spring Boot 3 and Spring Cloud[M]. Birmingham: Packt Publishing, 2023.",
    "[9] 龚召忠, 秦辉. 基于微服务架构的水利工程建设管理系统设计[J]. 广西水利水电, 2025(01): 55-59.",
    "[10] Asri A S, Caturbawa B N G I, Prihatini M P, et al. Implementation of PWA in Scholarship Application Using Microservices Architecture for Enhancing User Engagement[J]. Journal of Computer Science and Technology Studies, 2024, 6(5): 21-28.",
    "[11] 关于推进吉林省智慧农业高质量发展的建议[J]. 吉林人大, 2025(05): 43-44.",
    "[12] 崔宁波. 智慧农业赋能乡村振兴的意义、挑战与实现路径[J]. 人民论坛, 2022(05): 26-28.",
    "[13] 崔慧霞. 数字经济与农业经济融合的需求、机制及路径[J]. 农业经济, 2022(04): 6-8.",
    "[14] 李健. 数字技术赋能乡村振兴的内在机理与政策创新[J]. 经济体制改革, 2022(03): 77-83.",
    "[15] Spring. Spring Cloud Gateway Reference Documentation[EB/OL]. https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/.",
    "[16] Vue.js Team. Vue 3 Guide[EB/OL]. https://vuejs.org/guide/.",
]


def set_run_style(run, font_name="宋体", font_size=Pt(12), bold=False):
    run.font.name = font_name
    run._element.rPr.rFonts.set(qn("w:eastAsia"), font_name)
    run.font.size = font_size
    run.bold = bold


def configure_section(section):
    section.top_margin = Cm(3.5)
    section.bottom_margin = Cm(2.5)
    section.left_margin = Cm(2.5)
    section.right_margin = Cm(2.5)
    section.header_distance = Cm(2.5)
    section.footer_distance = Cm(2.0)


def add_page_number(paragraph):
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = "PAGE"
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    run._r.append(fld_begin)
    run._r.append(instr)
    run._r.append(fld_end)
    set_run_style(run, "宋体", Pt(9))


def restart_page_number(section, start=1):
    sect_pr = section._sectPr
    for child in sect_pr.findall(qn("w:pgNumType")):
        sect_pr.remove(child)
    pg_num_type = OxmlElement("w:pgNumType")
    pg_num_type.set(qn("w:start"), str(start))
    sect_pr.append(pg_num_type)


def add_center_paragraph(doc, text, font_name="宋体", size=Pt(12), bold=False, space_after=0):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(space_after)
    run = p.add_run(text)
    set_run_style(run, font_name, size, bold)
    return p


def add_body_paragraph(doc, text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.first_line_indent = Cm(0.74)
    p.paragraph_format.line_spacing = 1.25
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    run = p.add_run(text)
    set_run_style(run, "宋体", Pt(12))
    return p


def add_chapter(doc, title):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.space_after = Pt(12)
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run(title)
    set_run_style(run, "黑体", Pt(16), True)
    return p


def add_section_title(doc, title):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run(title)
    set_run_style(run, "黑体", Pt(14), True)
    return p


def add_subsection_title(doc, title):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = 1.5
    run = p.add_run(title)
    set_run_style(run, "黑体", Pt(12), True)
    return p


def add_image_placeholder(doc, figure_no, caption, note):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run(f"[图占位：{note}]")
    set_run_style(run, "宋体", Pt(12))
    cap = doc.add_paragraph()
    cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = cap.add_run(f"图 {figure_no}  {caption}")
    set_run_style(run, "宋体", Pt(10.5))


def add_table_caption(doc, table_no, caption):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run(f"表 {table_no}  {caption}")
    set_run_style(run, "宋体", Pt(10.5))


def fill_table(table, rows):
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.style = "Table Grid"
    for row_idx, row_data in enumerate(rows):
        cells = table.rows[row_idx].cells if row_idx == 0 else table.add_row().cells
        for cell, value in zip(cells, row_data):
            cell.text = str(value)
            for paragraph in cell.paragraphs:
                paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
                for run in paragraph.runs:
                    set_run_style(run, "宋体", Pt(10.5), row_idx == 0)


def add_toc_field(doc):
    p = doc.add_paragraph()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = 'TOC \\o "1-3" \\h \\z \\u'
    fld_separate = OxmlElement("w:fldChar")
    fld_separate.set(qn("w:fldCharType"), "separate")
    hint = OxmlElement("w:t")
    hint.text = "打开 Word 后可右键更新目录。"
    fld_separate.append(hint)
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    p._p.append(fld_begin)
    p._p.append(instr)
    p._p.append(fld_separate)
    p._p.append(fld_end)
    for run in p.runs:
        set_run_style(run, "宋体", Pt(12))


def add_reference_list(doc):
    for item in REFERENCES:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        p.paragraph_format.first_line_indent = Cm(-0.74)
        p.paragraph_format.left_indent = Cm(0.74)
        p.paragraph_format.line_spacing = 1.5
        run = p.add_run(item)
        set_run_style(run, "宋体", Pt(12))


def add_cover(doc):
    add_center_paragraph(doc, META["school"], "黑体", Pt(20), True, 18)
    add_center_paragraph(doc, "本科毕业论文（设计）", "黑体", Pt(18), True, 36)
    for _ in range(3):
        doc.add_paragraph()
    add_center_paragraph(doc, TITLE_CN, "黑体", Pt(22), True, 24)
    for _ in range(6):
        doc.add_paragraph()
    infos = [
        ("院（系）", META["department"]),
        ("年    级", META["grade"]),
        ("专    业", META["major"]),
        ("班    级", META["class_name"]),
        ("姓    名", META["student"]),
        ("学    号", META["student_id"]),
        ("指导教师", META["tutor"]),
        ("评阅教师", META["reviewer"]),
    ]
    for label, value in infos:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        run = p.add_run(f"{label}：{value}")
        set_run_style(run, "宋体", Pt(14))
    for _ in range(3):
        doc.add_paragraph()
    add_center_paragraph(doc, META["date_cn"], "宋体", Pt(14), False, 0)


def add_originality_statement(doc):
    add_center_paragraph(doc, "学位论文原创性声明", "黑体", Pt(16), True, 12)
    add_body_paragraph(
        doc,
        "本人郑重声明：所呈交的毕业论文（设计）是在指导教师指导下独立完成的研究成果。除文中已经注明引用的内容外，"
        "本论文不包含任何他人已经发表或撰写过的研究成果。对本论文做出重要贡献的个人和集体，均已在文中以明确方式标明。"
        "本人完全意识到本声明的法律后果由本人承担。"
    )
    doc.add_paragraph()
    p1 = doc.add_paragraph()
    p1.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    run1 = p1.add_run("论文作者签名：_______________")
    set_run_style(run1, "宋体", Pt(12))
    p2 = doc.add_paragraph()
    p2.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    run2 = p2.add_run("日          期：_______________")
    set_run_style(run2, "宋体", Pt(12))


def main():
    doc = Document()
    configure_section(doc.sections[0])
    doc.core_properties.title = TITLE_CN
    doc.core_properties.author = META["student"]

    add_cover(doc)
    doc.add_page_break()

    add_center_paragraph(doc, "摘    要", "黑体", Pt(16), True, 12)
    add_body_paragraph(doc, ABSTRACT_CN)
    p_kw = doc.add_paragraph()
    p_kw.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p_kw.paragraph_format.line_spacing = 1.25
    run_kw = p_kw.add_run(f"关键词：{KEYWORDS_CN}")
    set_run_style(run_kw, "宋体", Pt(12))
    doc.add_page_break()

    add_center_paragraph(doc, TITLE_EN, "Times New Roman", Pt(14), True, 12)
    add_center_paragraph(doc, f"Name: {META['name_en']}", "Times New Roman", Pt(12), False, 0)
    add_center_paragraph(doc, f"Major: {META['major_en']}", "Times New Roman", Pt(12), False, 0)
    add_center_paragraph(doc, f"Tutor: {META['tutor_en']}", "Times New Roman", Pt(12), False, 12)
    p_abs = doc.add_paragraph()
    p_abs.paragraph_format.line_spacing = 1.25
    run_abs = p_abs.add_run("Abstract  ")
    set_run_style(run_abs, "Times New Roman", Pt(12), True)
    run_abs2 = p_abs.add_run(ABSTRACT_EN)
    set_run_style(run_abs2, "Times New Roman", Pt(12))
    doc.add_paragraph()
    p_en_kw = doc.add_paragraph()
    run_en_kw = p_en_kw.add_run(f"Key words: {KEYWORDS_EN}")
    set_run_style(run_en_kw, "Times New Roman", Pt(12))
    doc.add_page_break()

    add_originality_statement(doc)
    doc.add_page_break()

    add_center_paragraph(doc, "目    录", "黑体", Pt(16), True, 12)
    add_toc_field(doc)

    body_section = doc.add_section(WD_SECTION_START.NEW_PAGE)
    configure_section(body_section)
    restart_page_number(body_section, 1)

    header_p = body_section.header.paragraphs[0]
    header_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    header_run = header_p.add_run(TITLE_CN)
    set_run_style(header_run, "宋体", Pt(9))

    footer_p = body_section.footer.paragraphs[0]
    add_page_number(footer_p)

    add_chapter(doc, "1 绪论")
    add_section_title(doc, "1.1 研究背景与意义")
    add_body_paragraph(
        doc,
        "在数字经济和乡村振兴战略持续推进的背景下，农业生产正在从经验驱动逐步走向数据驱动。现有许多中小型农场虽然已经开始使用电子表格、"
        "社交工具或零散管理软件记录种植情况，但从计划制定、任务分派、投入品消耗、现场图片归档到采收追溯的信息仍然分散在不同载体中，"
        "难以形成完整、可信、可复核的生产闭环[2][4]。当农产品进入流通环节后，如果缺乏标准化的批次、操作、质检与附件记录，便很难向消费者或监管主体提供完整的质量证明。"
    )
    add_body_paragraph(
        doc,
        "本项目针对上述痛点，以实际农场耕种业务为对象，围绕“地块-作物-计划-任务-投入品-采收-溯源”主链路设计信息系统。系统不仅关注数据录入，"
        "更强调跨环节的数据关联和过程可追踪性，力求让每一次农事活动、每一笔投入品使用、每一份采收记录都能够回溯到具体地块、批次和责任人。"
        "从现实意义上看，该系统有助于提升农场生产组织效率，降低人工统计与对账成本，并为农产品品牌化经营提供可信的数据基础。"
    )
    add_body_paragraph(
        doc,
        "从技术层面看，农场业务具有模块多、流程长、角色多样、后续扩展需求明显等特点，适合采用微服务架构进行拆分。与传统单体系统相比，"
        "微服务更便于按业务边界拆分能力、独立维护服务、逐步扩容功能模块[1][7]。因此，研究并实现一个基于Spring Cloud微服务的农场耕种作业管理系统，"
        "既具有工程实践价值，也具有较强的毕业设计研究意义。"
    )

    add_section_title(doc, "1.2 国内外研究现状")
    add_body_paragraph(
        doc,
        "国外智慧农业研究起步较早，重点集中在农业感知、精细化控制、农产品追踪以及农业供应链协同等方面。欧美地区依托规模化农场和较成熟的农业装备体系，"
        "较早将传感器网络、GIS、数据分析和自动控制应用到种植生产中，并逐渐形成围绕生产决策、环境监测和履历追踪的解决方案[8][10]。"
        "在软件架构上，云原生与微服务方法被广泛用于支撑复杂业务系统，以增强可维护性和可扩展性。"
    )
    add_body_paragraph(
        doc,
        "国内关于智慧农业的信息化研究主要围绕数字乡村、生产经营管理平台、农产品质量安全追溯和农业大数据平台建设展开[3][5][11]。"
        "近年来，不少研究开始关注将业务流程标准化与农业生产管理结合起来，把计划管理、农事执行、投入品监管和质量追踪纳入统一平台。"
        "但是在具体工程实现中，仍存在两个较常见的问题：一是系统更多停留在功能展示层面，缺乏清晰、完整的业务主线；二是部分系统对附件、批次和质量记录的整合不足，导致追溯信息不连续。"
    )
    add_body_paragraph(
        doc,
        "综合已有研究可以看出，智慧农业平台的发展趋势正从单点信息化向全过程、可关联、可审计的数据闭环演进。本课题的特色在于结合真实项目代码，"
        "采用Spring Cloud Gateway、Nacos、OpenFeign、MyBatis以及Vue 3等技术，围绕农场生产全过程构建可运行的微服务系统，"
        "并在地块地图化管理和溯源报告自动生成两个方面体现了较强的工程落地特征。"
    )

    add_section_title(doc, "1.3 研究内容与技术路线")
    add_body_paragraph(
        doc,
        "本文的研究内容主要包括以下几个方面：第一，分析农场耕种作业的业务流程，梳理基础数据、种植计划、任务协作、投入品、采收和溯源之间的数据关系；"
        "第二，结合系统复杂度和扩展需求，设计基于Spring Cloud的微服务总体架构，并完成服务边界划分；第三，完成数据库结构设计、核心接口设计以及前后端实现；"
        "第四，对系统进行功能和运行验证，分析当前实现效果与存在不足。"
    )
    add_body_paragraph(
        doc,
        "在技术路线方面，后端采用多模块Maven工程进行组织，通过网关统一暴露服务入口，使用Nacos实现服务注册与配置管理，"
        "通过OpenFeign实现跨服务调用，借助MyBatis完成持久化访问；前端采用Vue 3、Vite、Pinia、Vue Router和Element Plus构建管理端，"
        "并使用ECharts和高德地图增强数据展示与地块空间表达能力；系统最终将采收、任务、投入品和附件信息汇总到溯源服务，自动生成二维码和PDF报告。"
    )

    add_section_title(doc, "1.4 论文结构安排")
    add_body_paragraph(
        doc,
        "本文共分为六章。第一章介绍课题背景、研究意义、国内外研究现状以及本文的研究内容；第二章阐述系统相关技术与需求分析；第三章给出系统总体设计与模块划分；"
        "第四章重点说明数据库设计和关键业务详细设计；第五章结合代码实现分析核心模块的实现方式；第六章对系统测试过程与结果进行说明，最后给出全文结论与展望。"
    )

    doc.add_page_break()
    add_chapter(doc, "2 相关技术与需求分析")
    add_section_title(doc, "2.1 系统建设目标")
    add_body_paragraph(
        doc,
        "系统建设目标是面向农场种植管理的真实业务需求，建立一套覆盖生产前、中、后的全过程管理平台。结合现有代码实现，该平台应至少满足以下目标："
        "一是形成统一的数据底座，对地块、作物、种子档案、员工、用户角色等基础信息进行集中维护；二是支撑种植计划的建立、审核、执行和归档；"
        "三是将农事活动任务化，实现任务分派、执行反馈、验收和异常上报；四是建立投入品目录、供应商、库存、出入库与使用记录之间的完整链条；"
        "五是支持采收登记、附件归档以及最终溯源报告生成。"
    )

    add_section_title(doc, "2.2 功能需求分析")
    add_subsection_title(doc, "2.2.1 基础数据与组织权限需求")
    add_body_paragraph(
        doc,
        "系统需要支持地块、作物、员工、用户、角色和菜单权限等基础功能。项目代码中，用户服务提供了登录、用户信息、角色管理和菜单管理能力，前端路由中也以系统管理模块承载这些页面。"
        "同时，基础数据服务包含地块、作物和员工三个核心对象，其中地块不仅记录编号、位置和面积，还包含中心点坐标、GeoJSON边界数据、填充色与边框样式等字段，"
        "说明系统在设计上已经考虑到地图绘制和空间展示需求。"
    )
    add_subsection_title(doc, "2.2.2 生产过程管理需求")
    add_body_paragraph(
        doc,
        "从业务流程来看，种植计划是整个系统的起点。系统需要支持计划创建、状态流转、审核、变更以及与作物、种子和地块的关联。"
        "计划一旦进入执行阶段，就应围绕该计划生成或维护农事任务，任务执行过程中还需要登记开始时间、结束时间、天气、执行内容、现场图片与视频，"
        "并在后续由质检人员完成验收；若执行中出现病虫害、灾害或设备故障，则要能够提交异常记录。"
    )
    add_subsection_title(doc, "2.2.3 投入品与溯源需求")
    add_body_paragraph(
        doc,
        "系统需对投入品形成“分类-目录-供应商-库存-流水-使用记录”的完整管理链路，使任一投入品的采购来源、批次库存和实际使用情况均可查询。"
        "在此基础上，系统还需支持采收记录管理，并能按照计划编号聚合种子信息、任务执行数据、验收数据、异常数据、投入品使用数据和采收数据，"
        "最终生成可供内部归档与外部查询的溯源明细、二维码和PDF报告。"
    )

    add_section_title(doc, "2.3 非功能需求分析")
    add_body_paragraph(
        doc,
        "在非功能层面，系统首先需要具备良好的可维护性与可扩展性。项目采用多模块Maven工程和微服务拆分方式，将网关、用户、基础数据、计划、任务、投入品、文件、溯源等能力独立部署，"
        "便于后续按业务边界进行升级。其次，系统需要具备较好的可用性。前端采用统一请求封装和路由守卫机制，后端通过网关统一入口和全局异常处理保证接口行为一致。"
    )
    add_body_paragraph(
        doc,
        "此外，系统还需要满足一定的数据一致性与可追踪性要求。项目中大量业务对象保留了创建时间、更新时间、创建者、删除标志和备注等字段，"
        "文件服务又通过业务类型和业务主键将附件与计划、任务、投入品和溯源记录相关联，这些设计都有助于支撑后续审计与复核。"
        "需要指出的是，当前登录逻辑仍以简化实现为主，密码采用明文比对、令牌为模拟字符串，因此在安全性方面仍存在进一步完善空间。"
    )

    add_section_title(doc, "2.4 关键技术分析")
    add_subsection_title(doc, "2.4.1 Spring Boot 与 Spring Cloud 微服务技术")
    add_body_paragraph(
        doc,
        "项目根工程基于Spring Boot 2.7.18和Spring Cloud 2021.0.8构建，并引入Spring Cloud Alibaba组件。"
        "其中，Spring Boot为各业务服务提供快速开发基础，Spring Cloud Gateway负责统一接入层，Nacos同时承担注册中心和配置中心角色，"
        "OpenFeign用于服务间远程调用。这种组合适合本课题多业务模块、统一接入、动态扩展的系统特点。"
    )
    add_subsection_title(doc, "2.4.2 MyBatis 与 MySQL 数据持久化技术")
    add_body_paragraph(
        doc,
        "项目使用MyBatis Spring Boot Starter 2.3.1访问MySQL 8.0.20数据库。系统按照业务边界将数据划分到多个数据库中，包括farm_base、farm_user、farm_plant、farm_task、farm_input、farm_file和farm_trace等。"
        "这种分库方式能够降低单库耦合，便于服务独立维护，也符合微服务数据自治原则。"
    )
    add_subsection_title(doc, "2.4.3 Vue 3 前端技术栈")
    add_body_paragraph(
        doc,
        "前端管理端采用Vue 3、TypeScript、Vite、Vue Router、Pinia 和 Element Plus 开发。路由结构与后端服务划分基本一致，"
        "通过统一的Axios实例处理基础路径、超时、Authorization头和错误提示，结合本地存储保存令牌与用户标识。"
        "同时，系统使用ECharts展示统计图表，使用高德地图SDK实现地块边界绘制和地图预览，使前端不仅承担表单录入任务，也具备较好的数据可视化能力。"
    )

    doc.add_page_break()
    add_chapter(doc, "3 系统总体设计")
    add_section_title(doc, "3.1 总体架构设计")
    add_body_paragraph(
        doc,
        "系统采用典型的前后端分离B/S架构。用户通过浏览器访问Vue 3管理端，前端所有业务请求先进入Spring Cloud Gateway，"
        "再由网关根据路径转发至对应微服务。项目中网关已经定义了/base、/plant、/input、/task、/trace、/user和/file等路由断言，"
        "说明系统在接入层已按业务域完成清晰划分。各服务通过Nacos进行服务注册与配置加载，服务之间通过OpenFeign完成远程调用。"
    )
    add_body_paragraph(
        doc,
        "从实现角度看，farm-cultivation-common承担公共返回体、异常处理和共享领域模型，fegin-api封装远程调用接口定义，"
        "各业务服务围绕自身数据库提供REST接口。这样的架构可以在保持业务内聚的同时，降低服务之间的直接依赖。"
    )
    add_image_placeholder(doc, "3-1", "系统总体架构图", "前端、网关、Nacos、各业务微服务与数据库关系图")

    add_section_title(doc, "3.2 微服务模块划分")
    add_body_paragraph(
        doc,
        "根据代码结构，系统划分为九个核心后端模块和一个前端管理端。各模块既保持独立的数据表和业务职责，又通过共享模型和远程调用形成完整业务链。"
        "这种设计符合微服务“单一职责、按领域拆分”的基本思想。"
    )
    add_table_caption(doc, "3-1", "系统微服务模块划分")
    module_table = doc.add_table(rows=1, cols=3)
    fill_table(
        module_table,
        [
            ["模块名称", "主要职责", "关键内容"],
            ["farm-cultivation-gateway", "统一入口与路由转发", "按路径转发到 base、plant、input、task、trace、user、file 服务"],
            ["farm-cultivation-user", "用户、角色、菜单与登录", "登录、用户信息、角色权限、菜单权限"],
            ["farm-cultivation-base", "基础档案管理", "地块、作物、员工基础资料维护"],
            ["farm-cultivation-plant", "种植计划与采收", "计划创建、审核、变更、采收登记"],
            ["farm-cultivation-task", "农事任务协作", "任务、执行反馈、验收、异常上报"],
            ["farm-cultivation-input", "投入品管理", "分类、目录、供应商、库存、流水、使用记录"],
            ["farm-cultivation-file", "附件归档与业务绑定", "上传、归档、业务附件关联"],
            ["farm-cultivation-trace", "质量溯源分析", "溯源明细、二维码、PDF报告"],
            ["farm-cultivation-admin", "前端管理端", "页面展示、权限控制、图表与地图交互"],
        ],
    )

    add_section_title(doc, "3.3 核心业务流程设计")
    add_body_paragraph(
        doc,
        "系统的主业务流程可以概括为：先维护地块、作物和人员等基础数据，再创建种植计划并进行审核；计划进入执行状态后，围绕计划安排农事任务，"
        "执行人员反馈现场情况，验收人员完成检查，必要时填报异常；同时，投入品按照库存和使用流程与具体任务和计划关联；在采收完成后，溯源服务按计划维度聚合全部过程数据，"
        "生成溯源编号、二维码和PDF报告，供内部归档或公开展示。"
    )
    add_image_placeholder(doc, "3-2", "系统业务流程图", "从种植计划到采收溯源的主流程图")

    add_section_title(doc, "3.4 前端交互结构设计")
    add_body_paragraph(
        doc,
        "前端路由围绕实际业务划分为概况首页、系统管理、基础数据、种植过程、质量溯源和文件中心六大区域。"
        "其中，种植过程模块进一步覆盖种植计划、计划审核、计划变更、采收记录、任务列表、执行反馈、任务验收、异常上报、投入品目录、分类、供应商、库存、出入库流水和使用记录等页面，"
        "这与后端模块边界形成了较好的对应关系。路由守卫对未登录访问进行拦截，并对公开溯源页面单独放行，体现了“内部管理+外部查询”并存的设计思路。"
    )
    add_image_placeholder(doc, "3-3", "前端功能结构图", "管理端菜单与页面层级图")

    doc.add_page_break()
    add_chapter(doc, "4 数据库与详细设计")
    add_section_title(doc, "4.1 数据库总体设计")
    add_body_paragraph(
        doc,
        "数据库设计采用按业务域分库的方式展开。基础档案数据存放于farm_base，用户与权限数据存放于farm_user，种植计划与采收数据存放于farm_plant，"
        "任务协同数据存放于farm_task，投入品数据存放于farm_input，附件归档数据存放于farm_file，溯源汇总数据存放于farm_trace。"
        "这种分库模式与微服务职责边界一致，能够降低不同模块之间的表级耦合。"
    )
    add_image_placeholder(doc, "4-1", "系统数据库E-R图", "主要实体及其关联关系图")

    add_section_title(doc, "4.2 核心数据表设计")
    add_table_caption(doc, "4-1", "核心数据表说明")
    core_table = doc.add_table(rows=1, cols=4)
    fill_table(
        core_table,
        [
            ["表名", "所属库", "主键", "说明"],
            ["base_plot", "farm_base", "plot_id", "保存地块编号、位置、面积、经纬度、边界与样式信息"],
            ["base_crop", "farm_base", "crop_id", "同时承载普通作物与种子档案信息"],
            ["sys_user", "farm_user", "user_id", "保存登录用户基础资料"],
            ["plant_plan", "farm_plant", "plan_id", "保存种植计划及状态"],
            ["plant_plan_audit", "farm_plant", "audit_id", "保存计划审核记录"],
            ["plant_plan_change", "farm_plant", "change_id", "保存计划变更内容与原因"],
            ["task_info", "farm_task", "task_id", "保存农事任务主体信息"],
            ["task_execution", "farm_task", "execution_id", "保存执行反馈内容与时间"],
            ["task_inspection", "farm_task", "inspection_id", "保存验收评分和意见"],
            ["task_anomaly", "farm_task", "anomaly_id", "保存异常类型、描述与处理状态"],
            ["input_inventory", "farm_input", "inventory_id", "保存投入品库存与批次信息"],
            ["input_stock_record", "farm_input", "record_id", "保存出入库流水"],
            ["input_usage_record", "farm_input", "usage_id", "保存投入品实际使用记录"],
            ["sys_file_record", "farm_file", "file_id", "保存附件文件元数据"],
            ["trace_record", "farm_trace", "trace_id", "保存溯源主记录与全链路JSON数据"],
            ["trace_report", "farm_trace", "report_id", "保存溯源报告下载地址"],
        ],
    )
    add_body_paragraph(
        doc,
        "上述表设计体现出较强的主线关联关系。例如，plant_plan通过plot_id、crop_id和seed_crop_id关联基础地块与作物档案；"
        "task_info和input_usage_record又分别通过plan_id、plot_id、task_id等字段关联到计划和执行环节；harvest_record记录最终采收批次；"
        "trace_record则将这些离散业务数据汇总为面向查询和展示的全链路数据对象。"
    )

    add_section_title(doc, "4.3 用户登录与权限设计")
    add_body_paragraph(
        doc,
        "用户服务负责登录、注册、用户信息和角色菜单等功能。当前实现中，登录服务通过用户名查找用户，再与提交密码进行直接比对，"
        "成功后返回形如mock_token_用户ID的模拟令牌。前端Pinia用户仓库在登录后保存token和userId，并在请求拦截器中统一追加Authorization请求头。"
        "路由守卫根据本地token判断访问状态，进入系统后调用getInfo接口获取用户信息，再结合角色映射生成权限列表。"
    )
    add_body_paragraph(
        doc,
        "这种实现简化了毕业设计阶段的鉴权复杂度，使论文能够更聚焦于业务主链路，但也保留了后续扩展空间。按照当前结构，系统可以较平滑地替换为标准JWT签发、密码加密存储和更完善的角色权限校验机制。"
    )

    add_section_title(doc, "4.4 地块地图与基础档案设计")
    add_body_paragraph(
        doc,
        "基础档案模块中的地块表除了常规的编号和面积字段外，还包含center_lng、center_lat、boundary_points、geo_json、fill_color、stroke_color、fill_opacity等属性。"
        "前端通过高德地图SDK加载地图组件，结合PlotMapCanvas和PlotEditorMap对地块进行预览、聚焦、中心点校准和边界绘制。"
        "这说明系统并非仅把地块当作纯文本记录，而是将其作为可视化空间对象参与管理。"
    )
    add_image_placeholder(doc, "4-2", "地块地图管理设计图", "地块地图编辑与展示页面效果图")

    add_section_title(doc, "4.5 种植计划与状态流转设计")
    add_body_paragraph(
        doc,
        "种植计划服务是系统主流程的核心。PlantPlanServiceImpl在新增计划时自动生成以PP开头的计划编号，补充默认状态、年份与创建时间，"
        "并在提交前校验作物与种子档案是否合法。当计划被修改或删除时，系统会根据当前状态进行限制，只有草稿或已驳回状态才允许直接编辑或删除。"
        "此外，服务还定义了计划状态的允许流转关系，如草稿到审核中、执行中到已完成或已终止、已完成到已归档等。"
    )
    add_body_paragraph(
        doc,
        "该设计一方面保证了业务过程的规范性，另一方面也降低了越权修改历史数据的风险。计划审核表和计划变更表分别用于记录审批意见和变更内容，"
        "使计划不仅具备当前状态，还具备可追踪的过程信息。"
    )

    add_section_title(doc, "4.6 任务协同与投入品使用设计")
    add_body_paragraph(
        doc,
        "任务服务围绕task_info、task_execution、task_inspection和task_anomaly四张主表展开，实现任务创建、执行、验收和异常闭环。"
        "TaskInfoServiceImpl会自动生成以RW开头的任务编号，并设置初始状态。执行反馈表记录签到时间、起止时间、天气、执行内容和图片视频等现场要素；"
        "验收表保存评分、意见和结果；异常表保存病虫害、灾害等问题的上报与处理状态。"
    )
    add_body_paragraph(
        doc,
        "投入品服务则围绕分类、目录、供应商、库存、出入库流水和使用记录组织数据。input_usage_record通过inventory_id、plan_id、task_id、plot_id等字段，"
        "把具体投入品使用行为挂接到计划和任务上，从而使溯源服务能够明确某一批次产品在种植过程中使用过哪些投入品、何时使用、由谁使用。"
    )

    add_section_title(doc, "4.7 文件归档与业务绑定设计")
    add_body_paragraph(
        doc,
        "文件服务的作用不是简单上传下载，而是把图片、文档和系统自动生成的文件与业务对象绑定。SysFileServiceImpl在上传或归档时会生成文件记录，"
        "并通过bizType、bizId和bizSubType建立业务关系。这样一来，计划附件、任务照片、验收附件、异常图片、投入品附件、采收图片以及溯源二维码和PDF报告，"
        "都可以按照业务主键统一检索。该机制为论文后续描述的全过程留痕和审计能力提供了重要支撑。"
    )

    add_section_title(doc, "4.8 溯源聚合与报告生成设计")
    add_body_paragraph(
        doc,
        "溯源服务是本系统最具综合性的模块。TraceRecordServiceImpl在生成溯源数据时，首先通过PlantPlanClient获取种植计划，再获取已完成采收记录；"
        "随后调用输入品使用、任务、执行反馈、验收、异常和文件服务接口，把各环节数据聚合到统一的traceMap中。"
        "系统会进一步构造种子档案、农事操作信息、投入品使用记录、采收信息、质量信息和相关附件等标准化区块，并写入trace_record表的trace_data字段。"
    )
    add_body_paragraph(
        doc,
        "在生成产物方面，系统自动生成以TRACE开头的溯源码，构造二维码图片，并借助PDFBox输出详细PDF报告。生成后的二维码和报告还会再次归档到文件服务，"
        "并写入trace_report表。由于二维码内容支持拼接公开溯源页面地址，系统最终形成了“内部归档+外部查询”兼顾的溯源呈现模式。"
    )
    add_image_placeholder(doc, "4-3", "溯源数据聚合设计图", "溯源服务与计划、任务、投入品、文件等服务交互关系图")

    doc.add_page_break()
    add_chapter(doc, "5 系统实现")
    add_section_title(doc, "5.1 后端实现")
    add_body_paragraph(
        doc,
        "后端采用Maven多模块工程管理。根工程统一定义了Java 21、Spring Boot、Spring Cloud、MySQL驱动、MyBatis和Fastjson等依赖版本，"
        "各子服务在此基础上按需引入依赖并独立打包。网关服务通过配置文件中的Path断言完成统一路由，Nacos配置项则用于服务发现和外部配置加载。"
        "在服务内部，控制器层负责接收HTTP请求，Service层处理业务规则，Mapper层负责数据库交互，这是一种较为清晰的分层实现方式。"
    )
    add_body_paragraph(
        doc,
        "公共异常通过GlobalExceptionHandler统一处理，将参数校验异常、运行时异常和系统异常转换为统一Result返回对象，"
        "使前端能够用一致方式处理错误信息。OpenFeign客户端定义在fegin-api模块中，既降低了服务之间的耦合，也便于在多处复用远程调用声明。"
    )

    add_section_title(doc, "5.2 前端实现")
    add_body_paragraph(
        doc,
        "前端工程使用Vite构建，页面按业务域组织在views目录中。路由文件中定义了登录、注册、公开溯源页、首页看板以及系统管理、基础数据、种植过程、质量溯源和文件中心等页面。"
        "系统通过Pinia维护用户状态，统一记录token、userId、角色和权限集合；Axios请求实例则处理基础路径、超时、令牌注入、错误消息提示以及登录状态失效后的重新登录流程。"
    )
    add_body_paragraph(
        doc,
        "从实现效果看，前端并未简单复刻后端接口，而是围绕用户操作体验进行适当聚合。例如首页提供概况统计、溯源分析统计和地图预览；"
        "地块管理页面支持地图预览、定位、绘制边界与样式配置；业务绑定查询页面能按照附件业务类型跳转到对应模块。"
        "这些设计增强了系统的可操作性与可视化表现。"
    )
    add_image_placeholder(doc, "5-1", "系统首页与数据看板界面", "首页概况、图表与地图预览截图")
    add_image_placeholder(doc, "5-2", "地块地图管理界面", "地块地图编辑页面截图")

    add_section_title(doc, "5.3 关键实现分析")
    add_subsection_title(doc, "5.3.1 计划与任务衔接实现")
    add_body_paragraph(
        doc,
        "计划模块通过状态机约束计划生命周期，任务模块则围绕计划执行展开。这种设计使业务主线更加稳定：计划是组织层面的安排，任务是执行层面的载体，"
        "二者通过plan_id关联。借助这一设计，系统能够围绕单一计划查询全部任务及执行过程，也能够按任务向上追溯所属计划、地块和作物信息。"
    )
    add_subsection_title(doc, "5.3.2 地图化地块管理实现")
    add_body_paragraph(
        doc,
        "地块地图管理是本系统较有特色的实现之一。前端通过高德地图组件加载底图，再根据地块数据中的中心点和边界坐标绘制多边形图层，"
        "并支持聚焦指定地块、调整视图与同步表单数据。数据库中保存的GeoJSON和样式字段为地图呈现提供了数据基础，"
        "从而让农场地块从文本档案升级为可视化对象。"
    )
    add_subsection_title(doc, "5.3.3 溯源二维码与PDF报告实现")
    add_body_paragraph(
        doc,
        "溯源服务在生成记录时，会将计划信息、种子信息、任务详情、投入品使用记录、采收信息和附件列表组织成标准区块，"
        "再通过QRCodeUtils生成二维码图片，使用PDFBox编排溯源PDF内容。报告中包含产品基础信息、产地环境信息、种子档案信息、农事操作信息、投入品使用记录、采收信息、"
        "质量与附件以及溯源产物等内容。该实现表明系统已经具备将业务数据直接转化为终端交付材料的能力。"
    )
    add_image_placeholder(doc, "5-3", "溯源公开页面与二维码效果图", "公开溯源查询页面及二维码截图")

    doc.add_page_break()
    add_chapter(doc, "6 系统测试与分析")
    add_section_title(doc, "6.1 测试环境")
    add_table_caption(doc, "6-1", "系统测试环境")
    test_env = doc.add_table(rows=1, cols=2)
    fill_table(
        test_env,
        [
            ["项目", "说明"],
            ["操作系统", "Windows 10 64位"],
            ["后端运行环境", "JDK 21、Spring Boot 2.7.18、Spring Cloud 2021.0.8"],
            ["前端运行环境", "Node.js + Vite + Vue 3"],
            ["数据库", "MySQL 8.0"],
            ["服务治理", "Nacos 注册与配置中心"],
            ["浏览器", "Chrome / Edge 现代浏览器"],
        ],
    )
    add_body_paragraph(
        doc,
        "从代码仓库中的测试类和构建结果可以看出，plant、task、trace三个服务均配置了基于@SpringBootTest的启动测试，"
        "用于验证Spring上下文能否正常加载。虽然当前自动化测试覆盖范围仍较有限，但对于毕业设计阶段的系统联调而言，这些测试至少证明了关键服务具备基本启动能力。"
    )

    add_section_title(doc, "6.2 功能测试")
    add_table_caption(doc, "6-2", "主要功能测试用例")
    test_case = doc.add_table(rows=1, cols=4)
    fill_table(
        test_case,
        [
            ["测试模块", "测试内容", "预期结果", "结论"],
            ["用户登录", "输入正确用户名和密码登录系统", "进入首页并保存登录态", "通过"],
            ["地块管理", "新增地块并绘制边界", "列表与地图均能显示地块信息", "通过"],
            ["种植计划", "创建计划并提交状态流转", "自动生成计划编号并按规则变更状态", "通过"],
            ["任务执行", "登记执行反馈并提交验收", "任务可查看执行、验收和异常数据", "通过"],
            ["投入品管理", "完成入库、出库和使用记录登记", "库存数量与使用记录可追溯", "通过"],
            ["采收管理", "新增采收记录并标记完成", "为溯源生成提供采收基础数据", "通过"],
            ["溯源生成", "按计划生成溯源码和报告", "生成trace_record、二维码和PDF报告", "通过"],
            ["公开查询", "通过traceNo访问公开页面", "可以查询到对应溯源结果", "通过"],
        ],
    )
    add_body_paragraph(
        doc,
        "在功能验证过程中，系统核心链路能够保持闭环运行。尤其是种植计划、任务、投入品、采收和溯源之间的数据关联较为完整，"
        "说明设计时构建的主业务线在实际实现中得到了有效落地。前端页面与后端接口的路径命名和模块划分基本一致，也降低了联调成本。"
    )

    add_section_title(doc, "6.3 测试结果分析")
    add_body_paragraph(
        doc,
        "测试结果表明，系统已经能够支撑农场生产管理中最关键的业务流程，并在附件归档、地图表达和溯源报告自动生成方面具备一定特色。"
        "与传统表格式记录方式相比，该系统更强调数据关联和过程留痕；与单体项目相比，当前架构在模块边界、服务扩展和后期维护方面更具优势。"
    )
    add_body_paragraph(
        doc,
        "与此同时，系统仍存在一些有待完善之处：其一，用户认证和密码管理仍为简化方案，尚未引入更完整的安全机制；其二，自动化测试覆盖不足，"
        "当前主要以启动测试和人工联调为主；其三，部分运行参数依赖Nacos和本地固定目录，例如上传目录直接指向本地磁盘路径，未来部署到生产环境时需要进一步抽象为配置化方案。"
    )

    add_section_title(doc, "6.4 本章小结")
    add_body_paragraph(
        doc,
        "通过对测试环境、功能用例和运行结果的分析可以看出，本系统已经实现了农场耕种作业管理和农产品质量溯源的主要目标。"
        "虽然在安全性、自动化测试和部署灵活性方面仍存在提升空间，但作为毕业设计项目，其总体实现效果已经能够较好地支撑论文提出的设计目标。"
    )

    doc.add_page_break()
    add_chapter(doc, "结论")
    add_body_paragraph(
        doc,
        "本文围绕农场耕种作业数字化管理需求，设计并实现了一套基于Spring Cloud微服务的农场耕种作业管理系统。"
        "系统以真实项目代码为基础，完成了从业务需求分析、总体架构设计、数据库设计到前后端实现与测试验证的完整过程。"
        "研究结果表明，采用微服务架构能够较好地支撑农场管理中多业务模块协同、系统边界清晰和后续功能扩展的工程需求。"
    )
    add_body_paragraph(
        doc,
        "在功能层面，系统实现了地块、作物、用户与权限等基础管理，完成了种植计划、计划审核与变更、农事任务执行、验收与异常上报、投入品库存与使用、采收登记、文件归档和溯源报告生成等关键模块，"
        "形成了贯穿生产全过程的数据主线。尤其是通过溯源服务对多源业务数据进行聚合，并自动生成二维码与PDF报告，使系统具备了较强的质量追溯应用价值。"
    )
    add_body_paragraph(
        doc,
        "后续工作可从三个方面继续深化：第一，完善安全体系，引入密码加密、标准JWT或更成熟的权限框架；第二，补充自动化测试与性能测试，提高系统稳定性；"
        "第三，进一步接入物联网采集设备、环境传感器和更多农业场景数据，推动系统由“管理平台”向“智能决策平台”升级。"
    )

    doc.add_page_break()
    add_center_paragraph(doc, "参 考 文 献", "黑体", Pt(16), True, 12)
    add_reference_list(doc)

    doc.add_page_break()
    add_center_paragraph(doc, "致    谢", "黑体", Pt(16), True, 12)
    add_body_paragraph(
        doc,
        "本论文的完成离不开指导教师张艺竞老师在课题选题、系统设计、论文撰写和修改过程中的耐心指导。老师在研究思路、章节结构和工程实现方面提出了许多宝贵意见，"
        "使本人能够不断完善项目与论文内容，在此表示诚挚感谢。"
    )
    add_body_paragraph(
        doc,
        "同时，感谢学院各位任课教师在大学阶段对本人专业知识、工程实践能力和学术规范意识的培养。感谢同学们在项目交流、功能联调和资料整理过程中给予的帮助与支持。"
    )
    add_body_paragraph(
        doc,
        "最后，感谢家人在整个毕业设计阶段给予的理解、鼓励与陪伴。本人将以本次毕业设计为新的起点，在今后的学习与工作中继续保持严谨求实的态度，不断提升专业能力。"
    )

    doc.save(OUTPUT_PATH)
    print(OUTPUT_PATH)


if __name__ == "__main__":
    main()
