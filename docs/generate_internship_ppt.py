# -*- coding: utf-8 -*-
"""Generate 4-slide internship handbook PPT from extracted content."""
import glob
import os
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN

OUTPUT_NAME = "电气与信息工程学院毕业生实习汇报.pptx"


def set_slide_bg(slide, rgb=(240, 248, 255)):
    fill = slide.background.fill
    fill.solid()
    fill.fore_color.rgb = RGBColor(*rgb)


def add_title_slide(prs):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_bg(slide)
    box = slide.shapes.add_textbox(Inches(0.6), Inches(1.8), Inches(8.8), Inches(1.2))
    tf = box.text_frame
    p = tf.paragraphs[0]
    p.text = "电气与信息工程学院"
    p.font.size = Pt(36)
    p.font.bold = True
    p.font.color.rgb = RGBColor(0, 51, 102)
    p.alignment = PP_ALIGN.CENTER

    p2 = tf.add_paragraph()
    p2.text = "毕业生岗位实习汇报"
    p2.font.size = Pt(28)
    p2.font.color.rgb = RGBColor(0, 102, 153)
    p2.alignment = PP_ALIGN.CENTER

    info = slide.shapes.add_textbox(Inches(1.2), Inches(3.4), Inches(7.6), Inches(2.8))
    tf2 = info.text_frame
    lines = [
        "姓    名：张杰",
        "专业班级：计算机科学与技术专业三班",
        "学    号：20220002162",
        "指导教师：张艺竞",
        "实习单位：苏州市盛弘森科技有限公司",
        "实习岗位：后端开发",
        "实习时间：2026年03月01日 — 2026年05月19日",
        "实习地点：江苏省苏州市吴中区港龙财智国际C3幢",
    ]
    for i, line in enumerate(lines):
        para = tf2.paragraphs[0] if i == 0 else tf2.add_paragraph()
        para.text = line
        para.font.size = Pt(18)
        para.font.color.rgb = RGBColor(51, 51, 51)
        para.space_after = Pt(6)


def add_bullet_slide(prs, title, bullets, subtitle=None):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    set_slide_bg(slide)

    title_box = slide.shapes.add_textbox(Inches(0.5), Inches(0.35), Inches(9), Inches(0.7))
    tp = title_box.text_frame.paragraphs[0]
    tp.text = title
    tp.font.size = Pt(28)
    tp.font.bold = True
    tp.font.color.rgb = RGBColor(0, 51, 102)

    y = 1.15
    if subtitle:
        sub = slide.shapes.add_textbox(Inches(0.7), Inches(y), Inches(8.6), Inches(0.45))
        sp = sub.text_frame.paragraphs[0]
        sp.text = subtitle
        sp.font.size = Pt(14)
        sp.font.italic = True
        sp.font.color.rgb = RGBColor(80, 80, 80)
        y += 0.55

    body = slide.shapes.add_textbox(Inches(0.7), Inches(y), Inches(8.6), Inches(5.8))
    tf = body.text_frame
    tf.word_wrap = True
    for i, text in enumerate(bullets):
        para = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        para.text = text
        para.level = 0
        para.font.size = Pt(16)
        para.font.color.rgb = RGBColor(40, 40, 40)
        para.space_after = Pt(10)
        if text.startswith("  "):
            para.level = 1
            para.font.size = Pt(14)


def main():
    prs = Presentation()
    prs.slide_width = Inches(10)
    prs.slide_height = Inches(7.5)

    add_title_slide(prs)

    add_bullet_slide(
        prs,
        "一、实习单位与岗位概况",
        [
            "单位性质：工业科技领域高新技术企业，专注制造业数字化与智能化",
            "所属行业：工业软件与智能制造（汽车零部件质量检测细分赛道）",
            "企业规模：成长型科技企业，设产品、研发、测试、实施交付等部门",
            "经营范围：质量管控软件系统、检测规范数据平台及技术咨询服务",
            "实习岗位：研发部 · 后端开发工程师",
            "协作模式：与产品经理、前端、测试紧密协作，推动版本交付与线上运维",
        ],
        subtitle="实习单位：苏州市盛弘森科技有限公司",
    )

    add_bullet_slide(
        prs,
        "二、主要工作内容（四个方向）",
        [
            "① 业务模块优化与迭代：负责三个核心业务模块后端优化，调整判定逻辑，新增报告导出、历史数据对比等功能；开展 SQL 优化与索引调整",
            "② 线上应急响应与稳定性：通过日志分析、调用链追踪定位生产问题，快速修复并回归验证；编写复盘文档，推动异常兜底与监控告警",
            "③ 新模块全流程开发：参与判定引擎与持久化层设计，完成 RESTful API、入参校验、单元测试及接口文档输出",
            "④ 前后端联调与需求对齐：使用 Postman 全链路自测，对齐字段与错误码；参与产品需求评审，产出需求分析文档",
            "⑤ 流程自动化提效：引入 AI 与脚本，实现检测规范文档信息提取、格式转换与结构化入库，沉淀可复用处理管线",
        ],
    )

    add_bullet_slide(
        prs,
        "三、实习过程与收获总结",
        [
            "实习阶段：融入理解 → 迭代交付 → 线上排障 → 效能提升（工具自动化）",
            "技术成长：接口设计、数据库优化、单元测试、可观测性与防御性编程",
            "协作成长：产品全局观、跨角色沟通、契约测试与文档先行交付习惯",
            "职业素养：主动复盘、结果导向、在压力下快速恢复业务的能力",
            "人才培养建议：强化工程化与系统设计；增加跨角色协作实战；引入效能与自动化思维培养",
        ],
        subtitle="实习心得：从校园知识到工业级实践的全方位成长",
    )

    out_dirs = [
        r"d:\develop\java\FarmCultivation\docs",
    ]
    internship_dirs = glob.glob(r"f:\*\a_*\*")
    if internship_dirs:
        parent = os.path.dirname(internship_dirs[0]) if False else None
    for base in glob.glob(r"f:\*\a_*"):
        out_dirs.insert(0, base)
        break

    saved = []
    for d in out_dirs:
        try:
            os.makedirs(d, exist_ok=True)
            path = os.path.join(d, OUTPUT_NAME)
            prs.save(path)
            saved.append(path)
        except OSError:
            continue

    for p in saved:
        print("Saved:", p)


if __name__ == "__main__":
    main()
