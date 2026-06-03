# -*- coding: utf-8 -*-
"""Generate draw.io ER with full attributes (16px). Output path as argv[1]."""
import sys
import xml.sax.saxutils as xu

schemas = []

def T(name, title_cn, rows):
    schemas.append((name, title_cn, rows))

T('sys_user', '用户信息', [
    ('user_id', 'bigint', 'PK'),
    ('username', 'varchar(50)', 'UK'),
    ('password', 'varchar(100)', ''),
    ('nickname', 'varchar(50)', ''),
    ('phone', 'varchar(20)', ''),
    ('email', 'varchar(50)', ''),
    ('status', 'char(1)', ''),
    ('del_flag', 'char(1)', ''),
    ('login_ip', 'varchar(128)', ''),
    ('login_date', 'datetime', ''),
    ('create_by', 'varchar(64)', ''),
    ('create_time', 'datetime', ''),
    ('update_by', 'varchar(64)', ''),
    ('update_time', 'datetime', ''),
    ('remark', 'varchar(500)', ''),
])
T('sys_role', '角色', [
    ('role_id', 'bigint', 'PK'), ('role_name', 'varchar(30)', ''), ('role_key', 'varchar(100)', ''),
    ('role_sort', 'int', ''), ('status', 'char(1)', ''), ('del_flag', 'char(1)', ''),
    ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''),
    ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('sys_menu', '菜单权限', [
    ('menu_id', 'bigint', 'PK'), ('menu_name', 'varchar(50)', ''), ('parent_id', 'bigint', ''),
    ('order_num', 'int', ''), ('path', 'varchar(200)', ''), ('component', 'varchar(255)', ''),
    ('is_frame', 'int', ''), ('menu_type', 'char(1)', ''), ('visible', 'char(1)', ''),
    ('status', 'char(1)', ''), ('perms', 'varchar(100)', ''), ('icon', 'varchar(100)', ''),
    ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''),
    ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('sys_user_role', '用户角色关联', [('user_id', 'bigint', 'PK/FK'), ('role_id', 'bigint', 'PK/FK')])
T('sys_role_menu', '角色菜单关联', [('role_id', 'bigint', 'PK/FK'), ('menu_id', 'bigint', 'PK/FK')])
T('sys_oper_log', '操作日志', [
    ('oper_id', 'bigint', 'PK'), ('title', 'varchar(50)', ''), ('business_type', 'int', ''),
    ('method', 'varchar(100)', ''), ('request_method', 'varchar(10)', ''), ('operator_type', 'int', ''),
    ('oper_name', 'varchar(50)', ''), ('oper_url', 'varchar(255)', ''), ('oper_ip', 'varchar(128)', ''),
    ('oper_location', 'varchar(255)', ''), ('oper_param', 'varchar(2000)', ''), ('json_result', 'varchar(2000)', ''),
    ('status', 'int', ''), ('error_msg', 'varchar(2000)', ''), ('oper_time', 'datetime', ''),
])
T('person_link', '人员员工映射', [
    ('id', 'bigint', 'PK'), ('user_id', 'bigint', 'FK UK'), ('employee_id', 'bigint', 'FK UK'),
    ('link_status', 'char(1)', ''), ('create_time', 'datetime', ''), ('update_time', 'datetime', ''),
])
T('base_plot', '地块', [
    ('plot_id', 'bigint', 'PK'), ('plot_no', 'varchar(50)', 'UK'), ('location', 'varchar(255)', ''),
    ('area', 'decimal(10,2)', ''), ('center_lng', 'decimal(12,7)', ''), ('center_lat', 'decimal(12,7)', ''),
    ('boundary_points', 'longtext', ''), ('geo_json', 'longtext', ''), ('soil_type', 'varchar(50)', ''),
    ('fertility_level', 'varchar(20)', ''), ('status', 'char(1)', ''), ('fill_color', 'varchar(20)', ''),
    ('stroke_color', 'varchar(20)', ''), ('fill_opacity', 'decimal(3,2)', ''), ('stroke_opacity', 'decimal(3,2)', ''),
    ('stroke_weight', 'int', ''), ('del_flag', 'char(1)', ''), ('create_by', 'varchar(64)', ''),
    ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''), ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('base_crop', '作物种子档案', [
    ('crop_id', 'bigint', 'PK'), ('crop_name', 'varchar(50)', ''), ('variety', 'varchar(50)', ''),
    ('growth_cycle', 'int', ''), ('crop_type', 'char(1)', ''), ('seed_batch_no', 'varchar(100)', ''),
    ('supplier_name', 'varchar(100)', ''), ('source_type', 'varchar(30)', ''), ('purchase_date', 'datetime', ''),
    ('purchase_quantity', 'decimal(12,2)', ''), ('unit', 'varchar(20)', ''), ('certificate_no', 'varchar(100)', ''),
    ('quarantine_no', 'varchar(100)', ''), ('suitable_condition', 'varchar(500)', ''), ('technical_points', 'text', ''),
    ('status', 'char(1)', ''), ('del_flag', 'char(1)', ''), ('create_by', 'varchar(64)', ''),
    ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''), ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('base_employee', '员工', [
    ('employee_id', 'bigint', 'PK'), ('user_id', 'bigint', 'FK UK'), ('employee_name', 'varchar(50)', ''),
    ('gender', 'char(1)', ''), ('entry_date', 'date', ''), ('department', 'varchar(50)', ''),
    ('position', 'varchar(50)', ''), ('status', 'char(1)', ''), ('create_by', 'varchar(64)', ''),
    ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''), ('update_time', 'datetime', ''),
])
T('plant_plan', '种植计划', [
    ('plan_id', 'bigint', 'PK'), ('plan_no', 'varchar(50)', 'UK'), ('plan_name', 'varchar(100)', ''),
    ('year', 'int', ''), ('season', 'varchar(20)', ''), ('plot_id', 'bigint', 'FK'), ('crop_id', 'bigint', 'FK'),
    ('seed_crop_id', 'bigint', 'FK'), ('expected_area', 'decimal(10,2)', ''), ('expected_yield', 'decimal(10,2)', ''),
    ('start_time', 'datetime', ''), ('end_time', 'datetime', ''), ('status', 'char(1)', ''), ('del_flag', 'char(1)', ''),
    ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''),
    ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('harvest_record', '采收记录', [
    ('harvest_id', 'bigint', 'PK'), ('harvest_no', 'varchar(50)', 'UK'), ('plan_id', 'bigint', 'FK'),
    ('plot_id', 'bigint', 'FK'), ('crop_id', 'bigint', 'FK'), ('seed_crop_id', 'bigint', 'FK'),
    ('harvest_date', 'datetime', ''), ('harvester_id', 'bigint', ''), ('harvester_name', 'varchar(50)', ''),
    ('harvest_quantity', 'decimal(12,2)', ''), ('unit', 'varchar(20)', ''), ('batch_no', 'varchar(100)', ''),
    ('quality_status', 'varchar(30)', ''), ('status', 'char(1)', ''), ('del_flag', 'char(1)', ''),
    ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''),
    ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('plant_plan_audit', '计划审核', [
    ('audit_id', 'bigint', 'PK'), ('plan_id', 'bigint', 'FK'), ('audit_user_id', 'bigint', ''),
    ('audit_user_name', 'varchar(50)', ''), ('audit_status', 'char(1)', ''), ('audit_opinion', 'varchar(500)', ''),
    ('audit_time', 'datetime', ''),
])
T('plant_plan_change', '计划变更', [
    ('change_id', 'bigint', 'PK'), ('plan_id', 'bigint', 'FK'), ('change_content', 'text', ''),
    ('change_reason', 'varchar(500)', ''), ('status', 'char(1)', ''), ('create_by', 'varchar(64)', ''),
    ('create_time', 'datetime', ''),
])
T('task_info', '农事任务', [
    ('task_id', 'bigint', 'PK'), ('task_no', 'varchar(50)', 'UK'), ('task_name', 'varchar(100)', ''),
    ('task_type', 'varchar(20)', ''), ('plan_id', 'bigint', 'FK'), ('plot_id', 'bigint', 'FK'),
    ('executor_id', 'bigint', ''), ('executor_name', 'varchar(50)', ''), ('deadline', 'datetime', ''),
    ('quality_standard', 'text', ''), ('status', 'char(1)', ''), ('del_flag', 'char(1)', ''),
    ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''),
    ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('task_execution', '任务执行反馈', [
    ('execution_id', 'bigint', 'PK'), ('task_id', 'bigint', 'FK'), ('signin_time', 'datetime', ''),
    ('start_time', 'datetime', ''), ('end_time', 'datetime', ''), ('weather', 'varchar(50)', ''),
    ('content', 'text', ''), ('usage_data', 'varchar(1000)', ''), ('photos', 'varchar(2000)', ''),
    ('videos', 'varchar(2000)', ''), ('status', 'char(1)', ''), ('create_time', 'datetime', ''),
    ('update_time', 'datetime', ''),
])
T('task_inspection', '任务验收', [
    ('inspection_id', 'bigint', 'PK'), ('task_id', 'bigint', 'FK'), ('inspector_id', 'bigint', ''),
    ('inspector_name', 'varchar(50)', ''), ('score', 'int', ''), ('inspection_opinion', 'varchar(500)', ''),
    ('status', 'char(1)', ''), ('inspection_time', 'datetime', ''),
])
T('task_anomaly', '异常上报', [
    ('anomaly_id', 'bigint', 'PK'), ('task_id', 'bigint', 'FK'), ('type', 'varchar(50)', ''),
    ('plot_id', 'bigint', 'FK'), ('reporter_id', 'bigint', ''), ('reporter_name', 'varchar(50)', ''),
    ('content', 'text', ''), ('photos', 'varchar(2000)', ''), ('status', 'char(1)', ''),
    ('create_time', 'datetime', ''), ('update_time', 'datetime', ''),
])
T('input_category', '投入品分类', [
    ('category_id', 'bigint', 'PK'), ('category_name', 'varchar(50)', ''), ('parent_id', 'bigint', ''),
    ('order_num', 'int', ''), ('status', 'char(1)', ''), ('del_flag', 'char(1)', ''),
    ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''),
    ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('input_supplier', '供应商', [
    ('supplier_id', 'bigint', 'PK'), ('supplier_name', 'varchar(100)', ''), ('contact_person', 'varchar(50)', ''),
    ('contact_phone', 'varchar(20)', ''), ('address', 'varchar(255)', ''), ('qualification', 'varchar(500)', ''),
    ('rating', 'int', ''), ('status', 'char(1)', ''), ('del_flag', 'char(1)', ''),
    ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''), ('update_by', 'varchar(64)', ''),
    ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('input_catalog', '投入品目录', [
    ('catalog_id', 'bigint', 'PK'), ('catalog_name', 'varchar(100)', ''), ('category_id', 'bigint', 'FK'),
    ('spec', 'varchar(50)', ''), ('unit', 'varchar(20)', ''), ('manufacturer', 'varchar(100)', ''),
    ('shelf_life', 'int', ''), ('safety_standard', 'varchar(200)', ''), ('status', 'char(1)', ''),
    ('del_flag', 'char(1)', ''), ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''),
    ('update_by', 'varchar(64)', ''), ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('input_inventory', '投入品库存', [
    ('inventory_id', 'bigint', 'PK'), ('catalog_id', 'bigint', 'FK'), ('supplier_id', 'bigint', 'FK'),
    ('batch_no', 'varchar(50)', ''), ('quantity', 'decimal(12,2)', ''), ('unit_price', 'decimal(10,2)', ''),
    ('expiry_date', 'date', ''), ('create_time', 'datetime', ''), ('update_time', 'datetime', ''),
])
T('input_stock_record', '库存流水', [
    ('record_id', 'bigint', 'PK'), ('inventory_id', 'bigint', 'FK'), ('type', 'char(1)', ''),
    ('quantity', 'decimal(12,2)', ''), ('operator_id', 'bigint', ''), ('operator_name', 'varchar(50)', ''),
    ('purpose', 'varchar(200)', ''), ('task_id', 'bigint', 'FK'), ('create_time', 'datetime', ''),
    ('remark', 'varchar(500)', ''),
])
T('input_usage_record', '使用记录', [
    ('usage_id', 'bigint', 'PK'), ('inventory_id', 'bigint', 'FK'), ('plot_id', 'bigint', 'FK'),
    ('crop_id', 'bigint', 'FK'), ('plan_id', 'bigint', 'FK'), ('task_id', 'bigint', 'FK'),
    ('usage_quantity', 'decimal(12,2)', ''), ('usage_time', 'datetime', ''), ('operator_id', 'bigint', ''),
    ('operator_name', 'varchar(50)', ''), ('create_time', 'datetime', ''),
])
T('trace_record', '溯源明细', [
    ('trace_id', 'bigint', 'PK'), ('trace_no', 'varchar(50)', 'UK'), ('crop_id', 'bigint', 'FK'),
    ('crop_name', 'varchar(50)', ''), ('plan_id', 'bigint', 'FK'), ('plot_id', 'bigint', 'FK'),
    ('start_time', 'datetime', ''), ('end_time', 'datetime', ''), ('trace_data', 'longtext', ''),
    ('create_time', 'datetime', ''), ('update_time', 'datetime', ''), ('remark', 'varchar(500)', ''),
])
T('trace_report', '溯源报告', [
    ('report_id', 'bigint', 'PK'), ('trace_id', 'bigint', 'FK'), ('report_name', 'varchar(100)', ''),
    ('report_url', 'varchar(500)', ''), ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''),
])
T('sys_file', '文件记录(旧)', [
    ('file_id', 'bigint', 'PK'), ('file_name', 'varchar(255)', ''), ('file_path', 'varchar(500)', ''),
    ('file_type', 'varchar(50)', ''), ('file_size', 'bigint', ''), ('business_type', 'varchar(50)', ''),
    ('business_id', 'bigint', ''), ('create_by', 'varchar(64)', ''), ('create_time', 'datetime', ''),
])
T('sys_file_record', '统一附件', [
    ('file_id', 'bigint', 'PK'), ('file_name', 'varchar(255)', ''), ('original_name', 'varchar(255)', ''),
    ('file_path', 'varchar(500)', ''), ('file_url', 'varchar(500)', ''), ('file_ext', 'varchar(50)', ''),
    ('file_size', 'bigint', ''), ('content_type', 'varchar(100)', ''), ('biz_type', 'varchar(100)', ''),
    ('upload_user_id', 'bigint', ''), ('upload_user_name', 'varchar(100)', ''), ('status', 'char(1)', ''),
    ('del_flag', 'char(1)', ''), ('create_time', 'datetime', ''), ('update_time', 'datetime', ''),
])
T('sys_file_biz_link', '文件业务关联', [
    ('link_id', 'bigint', 'PK'), ('file_id', 'bigint', 'FK'), ('biz_type', 'varchar(100)', ''),
    ('biz_id', 'bigint', ''), ('biz_sub_type', 'varchar(100)', ''), ('sort_no', 'int', ''),
    ('remark', 'varchar(500)', ''), ('create_time', 'datetime', ''), ('update_time', 'datetime', ''),
])

colors = {
    'sys_user': '#dae8fc', 'sys_role': '#dae8fc', 'sys_menu': '#dae8fc',
    'sys_user_role': '#fff9c4', 'sys_role_menu': '#fff9c4',
    'sys_oper_log': '#dae8fc', 'person_link': '#dae8fc',
    'base_': '#d5e8d4',
    'plant_': '#fff2cc', 'harvest_': '#fff2cc',
    'task_': '#e1d5f5',
    'input_': '#ffccbc',
    'trace_': '#bbdefb',
    'sys_file': '#eceff1', 'sys_file_record': '#eceff1', 'sys_file_biz_link': '#eceff1',
}

def bg(tbl):
    if tbl in colors:
        return colors[tbl]
    for k, v in colors.items():
        if k.endswith('_') and tbl.startswith(k):
            return v
    return '#f5f5f5'


def box_html(tbl, title_cn, rows):
    parts = [
        '<div style="font-size:16px;line-height:1.35;text-align:left">',
        '<b>', xu.escape(title_cn), '</b><br/>',
        '<span style="font-size:16px;color:#333">', xu.escape(tbl), '</span>',
        '<hr size="1"/>',
    ]
    for fname, typ, tag in rows:
        fn, ty, tg = xu.escape(fname), xu.escape(typ), xu.escape(tag)
        if 'PK' in tag:
            parts.append('<u><b>' + fn + '</b></u> ' + ty + ' <b>' + tg + '</b><br/>')
        elif 'FK' in tag or 'UK' in tag:
            parts.append(fn + ' ' + ty + ' <i>' + tg + '</i><br/>')
        else:
            parts.append(fn + ' ' + ty + '<br/>')
    parts.append('</div>')
    return ''.join(parts)


def esc_attr(s):
    return (s.replace('&', '&amp;')
            .replace('"', '&quot;')
            .replace('<', '&lt;')
            .replace('>', '&gt;'))


def main():
    out = sys.argv[1]
    ncols = 3
    colw, gap = 500, 40
    rowh = 560
    page_w = 40 + ncols * colw + 80
    nrows = (len(schemas) + ncols - 1) // ncols
    page_h = 120 + nrows * rowh + 100

    cells = []
    for i, (tbl, title_cn, rows) in enumerate(schemas):
        col, row = i % ncols, i // ncols
        x = 40 + col * colw
        y = 100 + row * rowh
        h = min(40 + len(rows) * 23, rowh - 30)
        w = colw - gap
        vid = 'ent_%d' % i
        val = box_html(tbl, title_cn, rows)
        val = esc_attr(val)
        fill = bg(tbl)
        st = (
            'rounded=1;whiteSpace=wrap;html=1;fillColor=%s;strokeColor=#000000;'
            'align=left;verticalAlign=top;fontSize=16;spacingLeft=10;spacingTop=8;'
            'spacingBottom=8;spacingRight=8;fontStyle=0' % fill
        )
        cells.append(
            '        <mxCell id="%s" parent="1" style="%s" value="%s" vertex="1">\n'
            '          <mxGeometry height="%d" width="%d" x="%d" y="%d" as="geometry" />\n'
            '        </mxCell>' % (vid, st, val, h, w, x, y)
        )

    header = '''<?xml version="1.0" encoding="UTF-8"?>
<mxfile host="app.diagrams.net" agent="FarmCultivation-ER" version="22.1.0" type="device">
  <diagram id="er-attr" name="E-R实体属性-全库">
    <mxGraphModel dx="1800" dy="1200" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="%d" pageHeight="%d" math="0" shadow="0">
      <root>
        <mxCell id="0" />
        <mxCell id="1" parent="0" />
        <mxCell id="title" parent="1" style="text;html=1;strokeColor=none;fillColor=none;align=left;fontStyle=1;fontSize=16;" value="数据库全局 E-R（实体-属性，矩形内为全部字段；主键下划线加粗，外键/唯一键斜体标注；依据 sql/*.sql）" vertex="1">
          <mxGeometry height="36" width="1400" x="40" y="36" as="geometry" />
        </mxCell>
''' % (page_w, page_h)

    footer = '''
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>
'''
    with open(out, 'w', encoding='utf-8') as f:
        f.write(header)
        f.write('\n'.join(cells))
        f.write(footer)
    print('Wrote', out, 'entities:', len(schemas))


if __name__ == '__main__':
    main()
