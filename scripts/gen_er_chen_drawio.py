# -*- coding: utf-8 -*-
"""Generate draw.io E-R in Chen notation: rectangle=entity, ellipse=attribute, rhombus=relationship."""
from __future__ import annotations

import os
import sys
import xml.sax.saxutils as xu

# Reuse canonical table definitions from gen_er_drawio.py
_SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
if _SCRIPT_DIR not in sys.path:
    sys.path.insert(0, _SCRIPT_DIR)
import gen_er_drawio as ger  # noqa: E402

FONT = 16
ATTR_W, ATTR_H = 118, 34
ENT_W, ENT_H = 140, 52
DIA_W, DIA_H = 100, 64
ATTR_GAP = 10
MARGIN_L = 40
COL_STEP = 520
ROW_BASE = 100

# (child_table, fk_column) -> Chinese label on diamond (when not generic)
REL_LABEL: dict[tuple[str, str], str] = {
    ('sys_user_role', 'user_id'): '分配',
    ('sys_user_role', 'role_id'): '授予',
    ('sys_role_menu', 'role_id'): '授权',
    ('sys_role_menu', 'menu_id'): '挂载',
    ('person_link', 'user_id'): '绑定',
    ('person_link', 'employee_id'): '对应',
    ('base_employee', 'user_id'): '登录账号',
    ('plant_plan', 'plot_id'): '安排在',
    ('plant_plan', 'crop_id'): '种植',
    ('plant_plan', 'seed_crop_id'): '种源',
    ('harvest_record', 'plan_id'): '来自计划',
    ('harvest_record', 'plot_id'): '采收地块',
    ('harvest_record', 'crop_id'): '采收作物',
    ('harvest_record', 'seed_crop_id'): '种源批次',
    ('plant_plan_audit', 'plan_id'): '审核',
    ('plant_plan_change', 'plan_id'): '变更',
    ('task_info', 'plan_id'): '隶属计划',
    ('task_info', 'plot_id'): '执行地块',
    ('task_execution', 'task_id'): '执行',
    ('task_inspection', 'task_id'): '验收',
    ('task_anomaly', 'task_id'): '异常任务',
    ('task_anomaly', 'plot_id'): '发生地块',
    ('input_catalog', 'category_id'): '归类',
    ('input_inventory', 'catalog_id'): '目录项',
    ('input_inventory', 'supplier_id'): '供货',
    ('input_stock_record', 'inventory_id'): '库存变动',
    ('input_stock_record', 'task_id'): '关联任务',
    ('input_usage_record', 'inventory_id'): '消耗库存',
    ('input_usage_record', 'plot_id'): '使用地块',
    ('input_usage_record', 'crop_id'): '关联作物',
    ('input_usage_record', 'plan_id'): '关联计划',
    ('input_usage_record', 'task_id'): '关联任务',
    ('trace_record', 'crop_id'): '溯源作物',
    ('trace_record', 'plan_id'): '溯源计划',
    ('trace_record', 'plot_id'): '溯源地块',
    ('trace_report', 'trace_id'): '生成自',
    ('sys_file_biz_link', 'file_id'): '附件',
}


def fk_target(child_tbl: str, col: str) -> str | None:
    if col == 'user_id':
        return 'sys_user'
    if col == 'role_id':
        return 'sys_role'
    if col == 'menu_id':
        return 'sys_menu'
    if col == 'employee_id':
        return 'base_employee'
    if col == 'plot_id':
        return 'base_plot'
    if col in ('crop_id', 'seed_crop_id'):
        return 'base_crop'
    if col == 'plan_id':
        return 'plant_plan'
    if col == 'task_id':
        return 'task_info'
    if col == 'catalog_id':
        return 'input_catalog'
    if col == 'supplier_id':
        return 'input_supplier'
    if col == 'inventory_id':
        return 'input_inventory'
    if col == 'category_id':
        return 'input_category'
    if col == 'trace_id':
        return 'trace_record'
    if col == 'file_id':
        return 'sys_file_record'
    if col == 'parent_id':
        if child_tbl == 'sys_menu':
            return 'sys_menu'
        if child_tbl == 'input_category':
            return 'input_category'
    return None


def is_fk_row(tag: str) -> bool:
    return 'FK' in tag


def esc(s: str) -> str:
    return (xu.escape(s).replace('\n', '&#xa;'))


def cell_style_entity(fill: str) -> str:
    return (
        f'rounded=0;whiteSpace=wrap;html=1;fillColor={fill};strokeColor=#000000;'
        f'fontSize={FONT};fontStyle=1;align=center;verticalAlign=middle;'
    )


def cell_style_attr() -> str:
    return (
        f'ellipse;whiteSpace=wrap;html=1;fillColor=#ffffff;strokeColor=#000000;'
        f'fontSize={FONT};align=center;verticalAlign=middle;'
    )


def cell_style_diamond() -> str:
    return (
        f'rhombus;whiteSpace=wrap;html=1;fillColor=#fff2cc;strokeColor=#000000;'
        f'fontSize={FONT};align=center;verticalAlign=middle;'
    )


def cell_style_edge() -> str:
    return 'endArrow=none;html=1;strokeWidth=1;fontSize=%d;' % FONT


def cell_style_card() -> str:
    return f'text;html=1;strokeColor=none;fillColor=none;align=center;fontSize={FONT};fontStyle=1'


def schema_map() -> dict[str, tuple[str, list[tuple[str, str, str]]]]:
    return {name: (cn, rows) for name, cn, rows in ger.schemas}


PAGES: list[tuple[str, list[str]]] = [
    ('Chen-用户与权限', [
        'sys_user', 'sys_role', 'sys_menu', 'sys_user_role', 'sys_role_menu',
        'sys_oper_log', 'person_link', 'base_employee',
    ]),
    ('Chen-基地与种植', [
        'base_plot', 'base_crop', 'plant_plan', 'harvest_record',
        'plant_plan_audit', 'plant_plan_change',
    ]),
    ('Chen-农事任务', [
        'task_info', 'task_execution', 'task_inspection', 'task_anomaly',
    ]),
    ('Chen-投入品', [
        'input_category', 'input_supplier', 'input_catalog', 'input_inventory',
        'input_stock_record', 'input_usage_record',
    ]),
    ('Chen-溯源与附件', [
        'trace_record', 'trace_report', 'sys_file', 'sys_file_record', 'sys_file_biz_link',
    ]),
]


def attr_display_count(tbl: str, rows: list[tuple[str, str, str]], page_tables: list[str]) -> int:
    n = 0
    for fname, typ, tag in rows:
        if is_fk_row(tag):
            tgt = fk_target(tbl, fname)
            if tgt and tgt in page_tables:
                continue
        n += 1
    return n


def layout_entities(page_tables: list[str], smap: dict) -> tuple[
    dict[str, tuple[int, int]],
    dict[str, int],
    list[int],
    list[int],
    int,
    int,
]:
    """x_ent per tbl, block_h per tbl, row_y tops, row_heights, page_w, page_h."""
    ncols = 2
    n = len(page_tables)
    nrows = (n + ncols - 1) // ncols
    row_heights = [0] * nrows

    heights: dict[str, int] = {}
    x_col: dict[str, int] = {}
    for idx, tbl in enumerate(page_tables):
        _, rows = smap[tbl]
        nf = attr_display_count(tbl, rows, page_tables)
        stack_h = nf * (ATTR_H + ATTR_GAP) - (ATTR_GAP if nf else 0)
        block_h = max(stack_h, ENT_H) + 24
        heights[tbl] = block_h
        r, c = idx // ncols, idx % ncols
        row_heights[r] = max(row_heights[r], block_h)
        x_col[tbl] = MARGIN_L + c * COL_STEP + 220

    y_cursor = ROW_BASE
    row_y: list[int] = []
    for r in range(nrows):
        row_y.append(y_cursor)
        y_cursor += row_heights[r] + 60

    page_h = y_cursor + 80
    page_w = MARGIN_L + ncols * COL_STEP + 120
    return x_col, heights, row_y, row_heights, page_w, page_h


def emit_page(
    page_name: str,
    page_tables: list[str],
    smap: dict,
    gid: int,
) -> tuple[str, int]:
    x_col, heights_tbl, row_y, row_heights, page_w, page_h = layout_entities(page_tables, smap)
    ncols = 2
    cells: list[str] = []
    ent_ids: dict[str, str] = {}
    positions: dict[str, tuple[int, int, int, int]] = {}

    def add_cell(cid: str, parent: str, style: str, value: str, geom: str, vertex: bool = True, edge: bool = False):
        v = 'vertex="1"' if vertex else ''
        e = 'edge="1"' if edge else ''
        cells.append(
            f'        <mxCell id="{cid}" parent="{parent}" style="{style}" value="{esc(value)}" {v} {e}>\n'
            f'          {geom}\n'
            f'        </mxCell>'
        )

    # Title
    add_cell(
        f't_{gid}',
        '1',
        cell_style_card(),
        f'Chen 表示法 E-R：{page_name}（矩形=实体，椭圆=属性，菱形=联系；同页外键用菱形，跨页外键保留在椭圆中标注 FK）',
        f'<mxGeometry height="40" width="{page_w - 80}" x="{MARGIN_L}" y="36" as="geometry" />',
    )

    for idx, tbl in enumerate(page_tables):
        title_cn, rows = smap[tbl]
        eid = f'e_{gid}_{tbl}'
        ent_ids[tbl] = eid
        r = idx // ncols
        y0 = row_y[r]
        block_h = heights_tbl[tbl]
        cluster_top = y0 + (row_heights[r] - block_h) // 2
        center_y = cluster_top + block_h // 2

        displayed: list[tuple[str, str, str]] = []
        for fname, typ, tag in rows:
            if is_fk_row(tag):
                tgt = fk_target(tbl, fname)
                if tgt and tgt in page_tables:
                    continue
            displayed.append((fname, typ, tag))

        n_attr = len(displayed)
        stack_h = n_attr * (ATTR_H + ATTR_GAP) - (ATTR_GAP if n_attr else 0)
        x = x_col[tbl]
        y = int(center_y - ENT_H // 2)
        w, h = ENT_W, ENT_H
        positions[tbl] = (x, y, w, h)
        fill = ger.bg(tbl)
        add_cell(
            eid,
            '1',
            cell_style_entity(fill),
            f'{title_cn}\n{tbl}',
            f'<mxGeometry height="{h}" width="{w}" x="{x}" y="{y}" as="geometry" />',
        )

        ay = int(center_y - stack_h // 2)
        ax = x - ATTR_W - 36
        for fname, typ, tag in displayed:
            label = fname
            if 'PK' in tag:
                label = f'《PK》{fname}'
            elif 'UK' in tag and 'FK' not in tag:
                label = f'《UK》{fname}'
            elif 'FK' in tag and (not fk_target(tbl, fname) or fk_target(tbl, fname) not in page_tables):
                label = f'{fname}(FK)'
            label = f'{label}\n{typ}'
            aid = f'a_{gid}_{tbl}_{fname}'
            add_cell(
                aid,
                '1',
                cell_style_attr(),
                label,
                f'<mxGeometry height="{ATTR_H}" width="{ATTR_W}" x="{ax}" y="{ay}" as="geometry" />',
            )
            # attribute -> entity
            eid_edge = f'edge_{aid}_{eid}'
            cells.append(
                f'        <mxCell id="{eid_edge}" parent="1" source="{aid}" target="{eid}" style="{cell_style_edge()}" edge="1">\n'
                f'          <mxGeometry relative="1" as="geometry" />\n'
                f'        </mxCell>'
            )
            ay += ATTR_H + ATTR_GAP

    # Relationships (same-page FK)
    seen_dia: set[tuple[str, str, str]] = set()
    dcount = 0
    for tbl in page_tables:
        _, rows = smap[tbl]
        for fname, typ, tag in rows:
            if not is_fk_row(tag):
                continue
            parent_tbl = fk_target(tbl, fname)
            if not parent_tbl or parent_tbl not in page_tables:
                continue
            key = (tbl, parent_tbl, fname)
            if key in seen_dia:
                continue
            seen_dia.add(key)

            x1, y1, w1, h1 = positions[tbl]
            x2, y2, w2, h2 = positions[parent_tbl]
            cx1, cy1 = x1 + w1 / 2, y1 + h1 / 2
            cx2, cy2 = x2 + w2 / 2, y2 + h2 / 2
            mx, my = (cx1 + cx2) / 2 - DIA_W / 2, (cy1 + cy2) / 2 - DIA_H / 2

            dname = REL_LABEL.get((tbl, fname), '关联')
            did = f'd_{gid}_{tbl}_{fname}_{dcount}'
            dcount += 1
            add_cell(
                did,
                '1',
                cell_style_diamond(),
                dname,
                f'<mxGeometry height="{DIA_H}" width="{DIA_W}" x="{int(mx)}" y="{int(my)}" as="geometry" />',
            )

            # child --m-- diamond --1-- parent
            cells.append(
                f'        <mxCell id="ed_{did}_c" parent="1" source="{ent_ids[tbl]}" target="{did}" style="{cell_style_edge()}" value="m" edge="1">\n'
                f'          <mxGeometry relative="1" as="geometry" />\n'
                f'        </mxCell>'
            )
            cells.append(
                f'        <mxCell id="ed_{did}_p" parent="1" source="{did}" target="{ent_ids[parent_tbl]}" style="{cell_style_edge()}" value="1" edge="1">\n'
                f'          <mxGeometry relative="1" as="geometry" />\n'
                f'        </mxCell>'
            )

    diag_id = f'chen_{gid}'
    diagram = f'''  <diagram id="{diag_id}" name="{esc(page_name)}">
    <mxGraphModel dx="1400" dy="900" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="{page_w}" pageHeight="{page_h}" math="0" shadow="0">
      <root>
        <mxCell id="0" />
        <mxCell id="1" parent="0" />
'''
    body = '\n'.join(cells)
    diagram += body
    diagram += '''
      </root>
    </mxGraphModel>
  </diagram>
'''
    return diagram, gid + 1


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        os.path.dirname(_SCRIPT_DIR), 'docs', 'diagrams', 'ER-chen-notation.drawio'
    )
    smap = schema_map()
    gid = 0
    parts = ['<?xml version="1.0" encoding="UTF-8"?>\n<mxfile host="app.diagrams.net" agent="FarmCultivation-Chen-ER" version="22.1.0" type="device">']
    for page_id, tables in PAGES:
        short = page_id.replace('Chen-', '', 1)
        block, gid = emit_page(short, tables, smap, gid)
        parts.append(block)
    parts.append('</mxfile>\n')
    xml = '\n'.join(parts)
    with open(out, 'w', encoding='utf-8') as f:
        f.write(xml)
    print('Wrote', out)


if __name__ == '__main__':
    main()
