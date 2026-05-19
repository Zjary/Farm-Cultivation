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
    add_subsection_title(doc, "1.1.1 研究背景")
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
    )
    add_subsection_title(doc, "1.1.2 研究意义")
    add_body_paragraph(
        doc,
        "从现实意义上看，该系统有助于提升农场生产组织效率，降低人工统计与对账成本，并为农产品品牌化经营提供可信的数据基础。"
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

    add_section_title(doc, "1.3 研究内容与方法")
    add_subsection_title(doc, "1.3.1 研究内容")
    add_body_paragraph(
        doc,
        "本文的研究内容主要包括以下几个方面：第一，分析农场耕种作业的业务流程，梳理基础数据、种植计划、任务协作、投入品、采收和溯源之间的数据关系；"
        "第二，结合系统复杂度和扩展需求，设计基于Spring Cloud的微服务总体架构，并完成服务边界划分；第三，完成数据库结构设计、核心接口设计以及前后端实现；"
        "第四，对系统进行功能和运行验证，分析当前实现效果与存在不足。"
    )
    add_subsection_title(doc, "1.3.2 研究方法")
    add_body_paragraph(
        doc,
        "在研究方法上，本文采用文献调研与工程实现相结合的方式：通过查阅智慧农业、农产品追溯与微服务架构相关文献形成设计依据；"
        "在实现阶段采用模块化、迭代式开发，以仓库中的Maven多模块工程与Vue工程为事实来源完成联调。"
        "技术路线方面，后端采用多模块Maven工程组织，通过Spring Cloud Gateway统一暴露服务入口，使用Nacos实现服务注册与配置管理，"
        "通过OpenFeign实现跨服务调用，借助MyBatis访问MySQL；前端采用Vue 3、Vite、Pinia、Vue Router和Element Plus构建管理端，"
        "使用ECharts与高德地图增强数据展示与地块空间表达；溯源服务聚合多源业务数据并自动生成二维码与PDF报告。"
    )

    add_section_title(doc, "1.4 论文结构安排")
    add_body_paragraph(
        doc,
        "本文共分为六章。第一章为绪论；第二章介绍系统所依赖的关键技术；第三章从可行性、功能与非功能角度完成系统分析；"
        "第四章给出系统功能模块、数据库与详细设计；第五章结合代码说明系统实现；第六章阐述测试目标、方法与结果；最后为结论、参考文献与致谢。"
    )

    doc.add_page_break()
    add_chapter(doc, "2 关键技术介绍")
    add_section_title(doc, "2.1 后端开发技术")
    add_subsection_title(doc, "2.1.1 Spring Boot 框架")
    add_body_paragraph(
        doc,
        "根工程以Spring Boot 2.7.18为父工程统一依赖与插件管理，各业务服务以独立Spring Boot应用形式部署，便于内嵌容器启动与打包。"
        "业务层普遍采用Controller—Service—Mapper分层，配合统一返回体与全局异常处理，使接口风格一致、错误信息可读。"
    )
    add_subsection_title(doc, "2.1.2 Spring Cloud 与 Spring Cloud Alibaba 组件")
    add_body_paragraph(
        doc,
        "系统集成Spring Cloud 2021.0.8与Spring Cloud Alibaba 2021.0.5.0。Spring Cloud Gateway作为统一入口，在bootstrap.yml中通过Path断言将"
        "/base、/plant、/input、/task、/trace、/user、/file等前缀路由到对应微服务；Nacos承担服务注册发现与配置管理；"
        "OpenFeign用于跨服务REST调用，接口契约集中在fegin-api模块，降低服务间编译耦合[7][15]。"
    )

    add_section_title(doc, "2.2 前端开发技术")
    add_body_paragraph(
        doc,
        "管理端采用Vue 3.4、TypeScript、Vite 5、Vue Router 4与Pinia 2构建单页应用，UI组件使用Element Plus 2.6；"
        "网络层采用Axios 1.6统一封装基地址、超时与Authorization头；数据可视化使用ECharts 5.5；"
        "地块空间展示与编辑通过高德地图JS API完成，与base_plot等表中的坐标、GeoJSON字段相对应。"
    )

    add_section_title(doc, "2.3 数据库与持久化技术")
    add_body_paragraph(
        doc,
        "持久层采用MyBatis Spring Boot Starter 2.3.1访问MySQL 8.0.20。与部分系统采用的多种异构数据库组合相比，本课题以多库MySQL分库实现数据自治："
        "farm_base、farm_user、farm_plant、farm_task、farm_input、farm_file、farm_trace分别对应各微服务库，通过业务主键在服务间逻辑关联，"
        "避免单库过度膨胀，同时保持技术栈统一、运维成本可控。"
    )

    add_section_title(doc, "2.4 其他技术")
    add_subsection_title(doc, "2.4.1 溯源展示与文档生成")
    add_body_paragraph(
        doc,
        "溯源环节使用ZXing生成二维码、Apache PDFBox生成PDF溯源报告，并将二维码图片与报告文件再次写入文件服务，形成可下载、可公开扫码的交付物。"
        "公开溯源页在路由层单独放行，与内部管理端权限模型区分，体现“对内管理、对外查询”的一体化设计。"
    )
    add_subsection_title(doc, "2.4.2 安全与接口约定（现状与扩展）")
    add_body_paragraph(
        doc,
        "当前用户服务采用用户名密码校验与模拟令牌（如mock_token_用户ID）以简化毕业设计联调；前端路由守卫与基于角色的菜单权限（admin、owner、worker、inspector等）"
        "共同约束功能可见范围。后续可替换为BCrypt密码存储、JWT与Spring Security等方案以贴近生产安全要求。"
    )

    doc.add_page_break()
    add_chapter(doc, "3 系统分析")
    add_section_title(doc, "3.1 可行性分析")
    add_subsection_title(doc, "3.1.1 技术可行性")
    add_body_paragraph(
        doc,
        "系统采用的Spring Boot、Spring Cloud Gateway、Nacos、OpenFeign、MyBatis、MySQL、Vue 3与Element Plus等均为成熟开源技术，"
        "社区资料丰富，与本项目分层清晰、前后端分离的目标相匹配。仓库已在JDK 21环境下完成多服务联调，说明主要技术风险可控。"
    )
    add_subsection_title(doc, "3.1.2 经济可行性")
    add_body_paragraph(
        doc,
        "开发所依赖的运行时、数据库与构建工具均可免费获取，硬件上仅需常规开发用计算机即可完成编码、调试与论文撰写，"
        "无需额外采购商业中间件，适合毕业设计阶段的经济条件。"
    )
    add_subsection_title(doc, "3.1.3 操作可行性")
    add_body_paragraph(
        doc,
        "系统以B/S方式交付，农场管理人员通过浏览器即可完成日常录入与查询；地块与溯源等能力在前端以可视化方式呈现，降低了非技术用户的使用门槛。"
        "部署上各微服务可拆分启动，便于按模块逐步验证。"
    )

    add_section_title(doc, "3.2 功能需求分析")
    add_subsection_title(doc, "3.2.1 用户侧需求（按角色）")
    add_body_paragraph(
        doc,
        "结合数据库角色种子（如sys_role中role_key取admin、owner、worker、inspector）与前端权限映射，系统面向多类参与者："
        "管理员负责用户、角色、菜单等系统管理；农场主侧重基础数据、计划审核与变更、任务与投入品全链路及溯源查询；"
        "农事员侧重任务执行、异常上报与投入品现场使用登记；质检员在农事员能力基础上增加任务验收与溯源生成相关能力；"
        "游客无需登录即可通过公开路由访问溯源查询页。路由守卫与菜单可见性需与上述角色策略一致。"
    )
    add_body_paragraph(
        doc,
        "需说明的是：采收记录功能在前端已配置权限标识plant:harvest:list，而当前角色—权限映射中对非管理员角色的该项授权仍需与业务方确认后同步扩展，"
        "论文表述应与代码迭代版本保持一致，避免夸大已授权范围。"
    )
    add_subsection_title(doc, "3.2.2 管理侧与业务维护需求")
    add_body_paragraph(
        doc,
        "除分角色操作外，系统还需统一维护地块、作物与员工等基础档案，支撑种植计划全生命周期、农事任务协同、投入品进销存与使用台账、"
        "采收登记、附件归档以及按计划聚合的溯源报告与二维码生成；网关路径与前端API前缀应与/user、/base、/plant、/task、/input、/file、/trace等服务域一致，便于运维与扩展。"
    )

    add_section_title(doc, "3.3 非功能需求分析")
    add_subsection_title(doc, "3.3.1 性能需求")
    add_body_paragraph(
        doc,
        "管理端面向并发有限的农场内部用户，首要目标是接口响应稳定与页面操作流畅；统计看板与地图渲染应控制单次加载数据规模，"
        "溯源聚合涉及多服务读取，应在实现上避免重复远程调用与过大JSON快照。"
    )
    add_subsection_title(doc, "3.3.2 安全需求")
    add_body_paragraph(
        doc,
        "当前版本以教学联调为目标，登录令牌与密码校验为简化实现，生产环境需引入密码哈希、可信令牌与更细粒度鉴权；"
        "网关作为统一入口，应配合HTTPS与限流等策略逐步加固。"
    )
    add_subsection_title(doc, "3.3.3 可靠性与可维护性需求")
    add_body_paragraph(
        doc,
        "各服务独立数据库与代码边界，有利于故障隔离与版本升级；统一Result与全局异常处理提升前端处理一致性；"
        "业务表普遍保留审计字段与逻辑删除标记，附件与业务主键绑定，便于追溯与排错。"
    )
    add_subsection_title(doc, "3.3.4 可扩展性需求")
    add_body_paragraph(
        doc,
        "新增业务域时可按“新服务+新库+网关路由”方式横向扩展；fegin-api集中声明远程接口，可减少调用侧重复定义；"
        "前端按路由域划分views目录，便于继续增加生产场景页面。"
    )

    doc.add_page_break()
    add_chapter(doc, "4 系统设计")
    add_section_title(doc, "4.1 系统功能模块设计")
    add_body_paragraph(
        doc,
        "系统采用前后端分离的B/S结构。浏览器访问farm-cultivation-admin，所有业务请求经Spring Cloud Gateway进入后端；"
        "网关按Path将流量分发至用户、基础数据、种植、任务、投入品、文件与溯源等微服务，各服务在Nacos注册并通过OpenFeign协同完成跨域业务流程。"
    )
    add_image_placeholder(doc, "4-1", "系统总体架构图", "前端、网关、Nacos、各业务微服务与数据库关系图")
    add_table_caption(doc, "4-1", "系统微服务模块划分")
    module_table = doc.add_table(rows=1, cols=3)
    fill_table(
        module_table,
        [
            ["模块名称", "主要职责", "关键内容"],
            ["farm-cultivation-gateway", "统一入口与路由转发", "Path断言转发 /base、/plant、/input、/task、/trace、/user、/file"],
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
    add_body_paragraph(
        doc,
        "主业务流程为：维护基础数据后创建种植计划并审核；计划执行阶段生成农事任务，记录执行、验收与异常；"
        "同步维护投入品库存与使用记录；采收完成后由溯源服务聚合多源数据生成溯源码、二维码与PDF报告，并支持公开页查询。"
    )
    add_image_placeholder(doc, "4-2", "系统业务流程图", "从种植计划到采收溯源的主流程图")
    add_body_paragraph(
        doc,
        "前端菜单划分为概况首页、系统管理、基础数据、种植过程、质量溯源与文件中心等，与网关服务域基本一一对应；"
        "公开溯源路由单独放行，与内部管理权限模型区分。"
    )
    add_image_placeholder(doc, "4-3", "前端功能结构图", "管理端菜单与页面层级图")

    add_section_title(doc, "4.2 数据库设计")
    add_subsection_title(doc, "4.2.1 主要数据表结构")
    add_body_paragraph(
        doc,
        "数据按业务域分库存放于farm_base、farm_user、farm_plant、farm_task、farm_input、farm_file、farm_trace，与微服务职责对齐。"
    )
    add_image_placeholder(doc, "4-4", "系统数据库E-R图", "主要实体及其关联关系图")
    add_table_caption(doc, "4-2", "核心数据表说明")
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
    add_subsection_title(doc, "4.2.2 表关系说明")
    add_body_paragraph(
        doc,
        "plant_plan通过plot_id、crop_id、seed_crop_id关联地块与作物档案；task_info、input_usage_record等通过plan_id、task_id、plot_id等字段挂接计划与现场执行；"
        "harvest_record承载采收批次；trace_record将分散业务数据汇总为面向展示与审计的全链路对象。"
    )
    add_subsection_title(doc, "4.2.3 设计思路说明")
    add_body_paragraph(
        doc,
        "分库设计遵循“服务即边界”的原则，减少跨库外键与耦合表，跨域一致性通过应用层事务与接口编排保证；"
        "溯源等读聚合场景允许短暂最终一致性，以换取清晰的模块边界与独立扩容能力。"
    )

    add_section_title(doc, "4.3 系统详细设计")
    add_subsection_title(doc, "4.3.1 用户登录与权限设计")
    add_body_paragraph(
        doc,
        "用户服务提供登录、注册、用户信息、角色与菜单等接口。当前实现采用用户名密码校验与模拟令牌，前端Pinia持久化token与userId，"
        "Axios拦截器统一附加Authorization头，路由守卫结合角色生成的权限集合控制菜单与路由访问，后续可替换为JWT与加密存储。"
    )
    add_subsection_title(doc, "4.3.2 基础数据与地块地图设计")
    add_body_paragraph(
        doc,
        "地块表除文本属性外，包含center_lng、center_lat、boundary_points、geo_json及样式字段；前端以高德地图组件绘制多边形并与表单双向同步，"
        "实现地块从“表格记录”到“空间对象”的管理。"
    )
    add_image_placeholder(doc, "4-5", "地块地图管理设计图", "地块地图编辑与展示页面效果图")
    add_subsection_title(doc, "4.3.3 种植计划与审核变更设计")
    add_body_paragraph(
        doc,
        "PlantPlanServiceImpl在新增时生成PP前缀计划编号并校验作物与种子档案；仅在草稿或已驳回等允许状态下编辑或删除；"
        "通过状态机约束草稿—审核—执行—完成/终止—归档等流转；审核与变更分表记录过程信息，保证计划全生命周期可追踪。"
    )
    add_subsection_title(doc, "4.3.4 任务执行与投入品使用设计")
    add_body_paragraph(
        doc,
        "任务域以task_info为主表，配合执行、验收、异常子表形成闭环；TaskInfoServiceImpl生成RW前缀任务编号。"
        "投入品域以库存与流水记录进销存，input_usage_record将使用行为绑定到计划、任务与地块，为溯源提供用料依据。"
    )
    add_subsection_title(doc, "4.3.5 文件归档、溯源报告与公开查询设计")
    add_body_paragraph(
        doc,
        "文件服务通过bizType、bizId、bizSubType将附件绑定到计划、任务、投入品、采收与溯源产物等实体。"
        "TraceRecordServiceImpl聚合计划、采收、任务、投入品、附件等远程数据写入trace_data，生成TRACE前缀溯源码、二维码与PDFBox报告，并回写文件服务与trace_report表；公开页通过traceNo对外展示。"
    )
    add_image_placeholder(doc, "4-6", "溯源数据聚合设计图", "溯源服务与计划、任务、投入品、文件等服务交互关系图")

    doc.add_page_break()
    add_chapter(doc, "5 系统实现")
    add_section_title(doc, "5.1 管理端通用功能实现")
    add_body_paragraph(
        doc,
        "前端以Vite构建，views目录按业务域划分页面；登录与注册调用用户服务，登录后拉取用户信息并生成权限集合。"
        "首页聚合概况统计、溯源统计与地图预览，实现管理入口的一站式总览。"
    )
    add_image_placeholder(doc, "5-1", "系统首页与数据看板界面", "首页概况、图表与地图预览截图")
    add_section_title(doc, "5.2 农场生产过程功能实现")
    add_body_paragraph(
        doc,
        "种植计划、任务、投入品、采收等页面通过统一Axios实例访问网关暴露的REST接口；计划状态机与任务plan_id关联在界面流上表现为"
        "“先有计划、后派任务、再记录执行与验收”。投入品入库、出库与使用登记联动库存数量；采收完成后即可触发溯源生成。"
        "地块管理页集成地图绘制、样式配置与列表维护，实现空间数据与业务表单一致。"
    )
    add_image_placeholder(doc, "5-2", "地块地图管理界面", "地块地图编辑页面截图")
    add_section_title(doc, "5.3 网关与服务间调用实现")
    add_body_paragraph(
        doc,
        "后端Maven多模块由根POM统一版本；各服务采用Controller—Service—Mapper分层，GlobalExceptionHandler统一封装异常。"
        "fegin-api声明OpenFeign客户端供溯源等跨服务编排调用；网关bootstrap.yml中的路由将前端/api前缀背后的服务调用透明转发至各业务端口。"
    )
    add_section_title(doc, "5.4 公开溯源与地图可视化实现")
    add_body_paragraph(
        doc,
        "溯源生成路径中，QRCodeUtils输出二维码，PDFBox排版报告；公开溯源页读取traceNo展示聚合结果，与内部管理端共用文件与溯源服务。"
        "地图可视化通过高德图层渲染GeoJSON与多边形，实现地块聚焦与边界编辑。"
    )
    add_image_placeholder(doc, "5-3", "溯源公开页面与二维码效果图", "公开溯源查询页面及二维码截图")

    doc.add_page_break()
    add_chapter(doc, "6 系统测试")
    add_section_title(doc, "6.1 测试目标")
    add_body_paragraph(
        doc,
        "验证各微服务可独立启动并完成注册；验证网关路由与前端主要业务流程可用；验证种植—任务—投入品—采收—溯源链路数据一致、附件与报告可生成；"
        "记录当前简化鉴权方案的适用范围，为后续安全加固提供基线。"
    )
    add_section_title(doc, "6.2 测试方法")
    add_body_paragraph(
        doc,
        "采用“自动化冒烟测试 + 手工联调”相结合的方法：对plant、task、trace等服务的@SpringBootTest启动测试检查Spring上下文；"
        "手工按用例在浏览器中走通登录、基础数据维护、计划与任务、投入品流水、溯源生成与公开查询等路径，并观察数据库与文件落盘结果。"
    )
    add_section_title(doc, "6.3 测试结果")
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
        "plant、task、trace等服务的启动测试用于验证基础装配正确；更广的功能覆盖依赖手工用例执行。"
    )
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
        "结果表明核心链路可闭环运行，模块边界与网关路由降低了联调成本；同时，鉴权简化、自动化测试覆盖有限及本地上传路径等仍是在生产化前需改进之处。"
    )
    add_section_title(doc, "6.4 本章小结")
    add_body_paragraph(
        doc,
        "本章给出了测试目标、方法与主要用例结果。系统在功能层面达到毕业设计预期，后续可在安全、自动化测试与部署参数化方向继续完善。"
    )

    doc.add_page_break()
    add_chapter(doc, "结论")
    add_body_paragraph(
        doc,
        "本文围绕农场耕种作业数字化管理需求，设计并实现了一套基于Spring Cloud微服务的农场耕种作业管理系统。"
        "系统以真实项目代码为基础，依次完成关键技术梳理、系统分析、系统设计、系统实现与系统测试，形成从需求到验证的完整闭环。"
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
