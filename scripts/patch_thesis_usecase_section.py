# -*- coding: utf-8 -*-
"""Insert section 2.2.4 (user roles & use cases) before '2.3 非功能需求分析'."""
from pathlib import Path

from docx import Document

def find_anchor(doc: Document):
    for i, para in enumerate(doc.paragraphs):
        t = para.text.strip()
        if t.startswith("2.3") and "非功能" in t:
            return i, para
    raise RuntimeError("Anchor paragraph 2.3 not found")


def main():
    root = Path(__file__).resolve().parents[1]
    doc_path = root / "基于Spring Cloud微服务的农场耕种作业管理系统的设计与实现-毕业论文.docx"
    out_path = root / "基于Spring Cloud微服务的农场耕种作业管理系统的设计与实现-毕业论文-用例补充篇.docx"
    doc = Document(str(doc_path))
    for para in doc.paragraphs:
        if para.text.strip().startswith("2.2.4") and "用例" in para.text:
            print("Skip: section 2.2.4 already present in source:", doc_path)
            return
    _, anchor_para = find_anchor(doc)

    blocks = [
        "2.2.4 用户角色与用例分析",
        "",
        "在功能需求按业务条线划分的基础上，本节从使用者视角界定参与者（Actor）及其可发起的用例，并与权限模型、路由守卫及菜单可见性设计对齐。角色种子见数据库脚本 sql/farm_user.sql 中表 sys_role（role_key 取 admin、owner、worker、inspector）；管理端在 farm-cultivation-admin/src/store/user.ts 的 generatePermissionsByRole 中将角色映射为细粒度权限字符串，与 src/router/index.ts 各路由的 meta.perms 对应。未登录访问者作为游客，可通过公开路由查看溯源信息。",
        "（1）参与者说明。游客无需令牌即可访问溯源公开页（路由 /trace/public，路由守卫单独放行）。管理员对应 admin，权限为 *:*:*，可使用全部管理功能（含人员统一维护、用户管理、角色管理、菜单权限及按用户配置菜单等）。农场主对应 owner，覆盖工作台、基础数据（地块、作物品种、员工档案）、种植过程（计划、审核、变更、任务、执行反馈、验收、异常、投入品目录/分类/供应商、库存、出入库、使用记录、附件）、质量溯源与文件中心中的业务绑定查询等，但不包含系统管理类菜单项（与代码中 owner 权限列表一致）。农事员对应 worker，侧重执行与现场反馈：可查看概况与数据看板、种植计划，维护投入品库存与使用记录，处理任务执行与异常上报，不包含计划审核/变更、任务验收、溯源生成等权限。质检员对应 inspector，在农事员可见范围基础上增加任务验收以及溯源明细、报告与生成能力。",
        "（2）用例包与界面映射。结合前端路由常量，用例在界面上划分为：账户与公开溯源（登录、注册、溯源公开页）、工作台（概况首页、数据看板）、系统管理（人员维护、用户管理、角色管理、菜单权限）、基础数据（地块管理、作物品种、员工档案）、种植过程（种植计划、计划审核、计划变更、采收记录、农事任务、执行反馈、任务验收、异常上报、投入品目录/分类/供应商、库存与出入库流水、使用记录、过程附件）、质量溯源（溯源明细、溯源报告、溯源生成）、文件中心（附件管理、业务绑定查询）等。上述分区与网关路由前缀所指向的微服务域（如 /user、/base、/plant、/task、/input、/trace、/file）一致，有利于需求描述与实现结构相互印证。",
        "（3）与代码一致的特殊说明。采收记录页面在路由中声明权限 plant:harvest:list，而当前 generatePermissionsByRole 仅为 admin 配置了超级管理员通配权限，未对 owner、worker、inspector 单独授予该项。故在论文表述上应写明：采收记录功能已实现于前端与网关链路，但菜单级授权当前仅对管理员生效；若业务上需由农场主或生产人员登记采收，应在前后端同步扩展角色—权限映射。该写法体现需求分析实事求是、与迭代版本一致。",
        "",
        "图 2-1  用户用例图（建议依据仓库 docs/diagrams/03-use-cases.puml 或同目录 drawio 源文件导出插入本节。）",
        "",
        "表 2-1  角色与主要功能权限对照（摘自前端 generatePermissionsByRole）",
    ]

    # Reverse block order + moving cursor: stack upward so 2.2.4 ends at top, 表题紧贴 2.3 上方
    cursor = anchor_para
    for text in reversed(blocks):
        cursor = cursor.insert_paragraph_before(text)

    title_para = None
    for para in doc.paragraphs:
        if para.text.strip().startswith("表 2-1"):
            title_para = para
            break
    if title_para is None:
        raise RuntimeError("Table title paragraph not found after insert")
    rows = [
        ("角色", "role_key", "权限策略概要", "主要用例范围（归纳）"),
        ("管理员", "admin", "*:*:*", "全部菜单与功能，含系统管理与采收记录等"),
        ("农场主", "owner", "显式权限列表", "基础数据、计划审核/变更、任务与投入品全链路、溯源、附件与业务绑定；不含系统管理菜单"),
        ("农事员", "worker", "显式权限列表", "看板与计划查看、任务执行、异常、投入品库存/流水/使用、附件；不含审核/验收/溯源生成"),
        ("质检员", "inspector", "显式权限列表", "在农事员基础上增加任务验收与溯源查询/生成"),
    ]
    tbl = doc.add_table(rows=len(rows), cols=4)
    tbl.style = "Table Grid"
    for r, row in enumerate(rows):
        for c, cell_text in enumerate(row):
            tbl.rows[r].cells[c].text = cell_text

    title_para._p.addnext(tbl._tbl)

    try:
        doc.save(str(doc_path))
        print("Patched in place:", doc_path)
    except OSError as e:
        doc.save(str(out_path))
        print("Could not overwrite original (file may be open in Word):", e)
        print("Saved patched copy to:", out_path)


if __name__ == "__main__":
    main()
