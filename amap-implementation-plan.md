# 基于高德地图开放 API 的农场地块可视化功能实施方案

## 1. 文档目标

本文档基于当前项目 `FarmCultivation` 的实际代码结构，给出一套完整的高德地图功能实施方案，用于将现有首页中的“地图管理”占位区域，升级为可视化农场地块总览，并将现有“农场地块管理”页面升级为带地图绘制、编辑、样式配置和空间展示能力的业务页面。

目标效果对应你提供的 4 张截图：

1. 第一张图：当前项目现状，首页地图区域仍是占位组件。
2. 第二张图：目标一，地块管理页支持卫星图底图、地块面展示、左侧地块列表联动。
3. 第三张图：目标二，地块编辑弹窗支持地图绘制、颜色调整、透明度与边框样式配置。
4. 第四张图：目标三，首页控制台支持展示真实地块分布图，而不是占位提示。

---

## 2. 项目现状分析

### 2.1 前端现状

前端工程位于 `farm-cultivation-admin`，技术栈如下：

- `Vue 3`
- `TypeScript`
- `Vue Router 4`
- `Pinia`
- `Element Plus`
- `ECharts`
- `Vite`

当前与地图相关的关键文件如下：

- 首页控制台：`farm-cultivation-admin/src/views/dashboard/index.vue`
- 地块管理页：`farm-cultivation-admin/src/views/farm/index.vue`
- 路由配置：`farm-cultivation-admin/src/router/index.ts`
- 地块前端接口：`farm-cultivation-admin/src/api/base.ts`
- Axios 配置：`farm-cultivation-admin/src/utils/request.ts`

当前问题：

1. 首页 `dashboard` 中的地图区域仅为占位 DOM，没有接入任何地图 SDK。
2. `farm/index.vue` 仍是纯表格 + 表单模式，无法绘制地块边界。
3. 前端未引入高德地图 SDK，也没有高德地图 Key 配置。
4. 当前地块数据模型只有 `location` 字符串，没有经纬度、边界坐标、多边形样式等地图字段。

### 2.2 后端现状

地块服务位于 `farm-cultivation-base`：

- Controller：`farm-cultivation-base/src/main/java/org/zajry/farm_cultivation_base/controller/BasePlotController.java`
- Service：`farm-cultivation-base/src/main/java/org/zajry/farm_cultivation_base/service/IBasePlotService.java`
- ServiceImpl：`farm-cultivation-base/src/main/java/org/zajry/farm_cultivation_base/service/impl/BasePlotServiceImpl.java`
- Mapper：`farm-cultivation-base/src/main/java/org/zajry/farm_cultivation_base/mapper/BasePlotMapper.java`
- Mapper XML：`farm-cultivation-base/src/main/resources/mapper/BasePlotMapper.xml`
- 实体：`farm-cultivation-common/src/main/java/org/zajry/farm_cultivation_common/domain/base/BasePlot.java`
- 建表 SQL：`sql/farm_base.sql`

当前接口通过网关路由 `/base/**` 转发到基础数据服务，这一点已具备，不需要新增网关路由。网关配置位于：

- `farm-cultivation-gateway/src/main/resources/bootstrap.yml`

当前问题：

1. `base_plot` 表没有保存地图几何数据。
2. `BasePlot` 实体没有地图展示需要的字段。
3. `BasePlotMapper.xml` 的查询、插入、更新语句不支持地图字段。
4. 当前接口只能支撑“文本位置”的地块管理，不能支撑“地块面绘制 + 地图渲染”。

---

## 3. 功能建设目标

### 3.1 首页控制台目标

将 `dashboard/index.vue` 中的“地图管理”区域升级为农场地块总览地图，支持：

- 显示高德地图底图
- 根据地块边界渲染多边形
- 通过颜色区分地块状态
- 点击地块显示基础信息
- 支持卫星图/标准图切换
- 支持缩放、比例尺、工具条
- 点击“地图管理”跳转到地块地图管理页

### 3.2 地块管理页目标

将 `farm/index.vue` 改造成“列表 + 地图 + 地块编辑”的综合管理页面，支持：

- 左侧地块列表展示
- 右侧高德地图展示全部地块
- 点击列表高亮地图中的地块
- 点击地图中的地块联动选中左侧列表
- 新增地块时在地图上绘制多边形
- 编辑地块时可拖拽、重绘边界
- 支持颜色、边框、透明度配置
- 支持自动计算中心点与面积
- 支持地址搜索 / 定位到地块
- 支持地图底图切换（矢量图 / 卫星图）

### 3.3 数据层目标

为每个地块保存以下空间信息：

- 地块中心点经纬度
- 地块边界点集合
- 地块 GeoJSON 或 JSON 边界串
- 地块显示颜色与透明度
- 地块边框颜色与宽度

---

## 4. 技术方案选型

## 4.1 高德 API 选型

建议使用 **高德地图 JavaScript API 2.0**，并结合以下插件：

- `AMap.Scale`：比例尺
- `AMap.ToolBar`：缩放和平移工具条
- `AMap.MapType`：标准图/卫星图切换
- `AMap.Geolocation`：定位
- `AMap.PlaceSearch`：地点搜索
- `AMap.Geocoder`：地理编码 / 逆地理编码
- `AMap.MouseTool`：绘制多边形
- `AMap.PolygonEditor`：编辑多边形
- `AMap.DistrictSearch`：后续可扩展行政区边界

### 4.2 前端接入方式

推荐方案：**前端动态加载高德 JS SDK**，不要把地图脚本直接硬编码在页面里。

原因：

1. 便于统一封装地图加载逻辑。
2. 便于多个页面复用。
3. 便于通过环境变量管理 Key。
4. 便于按需加载插件。

推荐新增：

- `farm-cultivation-admin/src/utils/amap.ts`
- `farm-cultivation-admin/src/components/amap/PlotMap.vue`
- `farm-cultivation-admin/src/components/amap/PlotEditorMap.vue`
- `farm-cultivation-admin/src/components/amap/PlotPreviewMap.vue`

### 4.3 地块边界数据格式

推荐采用两种数据同时保留的方式：

1. **业务展示主字段**：`boundaryPoints`
   - 类型：JSON 字符串
   - 内容：经纬度数组
2. **标准交换字段**：`geoJson`
   - 类型：JSON 字符串
   - 内容：标准 GeoJSON Polygon

推荐 `boundaryPoints` 格式：

```json
[
  { "lng": 125.332, "lat": 43.901 },
  { "lng": 125.335, "lat": 43.902 },
  { "lng": 125.336, "lat": 43.899 },
  { "lng": 125.333, "lat": 43.898 }
]
```

推荐 `geoJson` 格式：

```json
{
  "type": "Polygon",
  "coordinates": [
    [
      [125.332, 43.901],
      [125.335, 43.902],
      [125.336, 43.899],
      [125.333, 43.898],
      [125.332, 43.901]
    ]
  ]
}
```

说明：

- 前端高德渲染时直接使用 `boundaryPoints` 最方便。
- 后续若要对接 GIS、地图分析、导出标准空间数据，`geoJson` 更规范。

---

## 5. 详细功能设计

## 5.1 首页地图总览模块

### 5.1.1 页面位置

- 文件：`farm-cultivation-admin/src/views/dashboard/index.vue`
- 当前模块标题：`地图管理`

### 5.1.2 实现目标

将当前：

- 占位图标
- “地图组件加载中...” 文案

替换为真实地图组件，展示全量地块。

### 5.1.3 展示内容

- 默认居中到全部地块的包围盒中心
- 地块状态颜色区分
  - 空闲：绿色
  - 种植中：橙色/黄色
  - 休耕：灰蓝色
- 点击地块弹出信息窗体：
  - 地块编号
  - 位置
  - 面积
  - 土壤类型
  - 肥力等级
  - 当前状态

### 5.1.4 数据来源

仍优先使用现有接口：

- `GET /base/plot/list`

但返回数据需扩展地图字段。

### 5.1.5 交互要求

- 初次进入首页时加载全部地块
- 若无边界数据，则显示默认中心点 Marker 或显示“暂无地块边界数据”
- 提供地图类型切换
- 点击“更多/地图管理”跳转 `/base/farm`

---

## 5.2 地块管理地图页

### 5.2.1 页面位置

- 文件：`farm-cultivation-admin/src/views/farm/index.vue`
- 当前路由：`/base/farm`
- 当前菜单：`农场地块管理`

### 5.2.2 页面布局建议

建议采用两栏布局：

- 左侧 320px：地块列表、搜索、状态筛选
- 右侧自适应：地图画布

页面结构建议：

1. 顶部工具栏
   - 新增地块
   - 批量导入边界
   - 导出地块
   - 底图切换
2. 左侧地块列表
   - 地块编号
   - 面积
   - 状态标签
   - 快速定位
3. 右侧地图区域
   - 全部地块渲染
   - 当前选中地块高亮
   - 搜索框
   - 工具条

### 5.2.3 地块列表交互

左侧列表每条地块至少提供：

- 地块编号
- 位置名称
- 面积
- 状态
- 编辑
- 删除
- 定位

交互逻辑：

1. 点击列表项，地图聚焦到该地块。
2. 点击“定位”，执行 `map.setFitView([polygon])`。
3. 点击“编辑”，打开地图编辑弹窗。
4. 点击“删除”，先删除数据库记录，再移除地图覆盖物。

### 5.2.4 地图绘制交互

新增地块流程：

1. 点击“新增地块”
2. 弹出地块编辑对话框
3. 默认展示高德地图
4. 点击“绘制地块边界”
5. 使用 `AMap.MouseTool.polygon()` 开始绘制
6. 绘制完成后获取多边形路径
7. 自动计算：
   - 中心点
   - 面积
   - 包围盒
8. 可设置颜色和透明度
9. 点击确定后保存数据库

编辑地块流程：

1. 打开已有地块
2. 根据 `boundaryPoints` 回显 polygon
3. 通过 `AMap.PolygonEditor` 开启编辑
4. 支持拖点、加点、删点
5. 保存时重新计算中心点和面积

### 5.2.5 地块编辑弹窗字段设计

在现有字段基础上，新增如下字段：

- 地块名称或编号：`plotNo`
- 位置名称：`location`
- 面积（亩）：`area`
- 土壤类型：`soilType`
- 肥力等级：`fertilityLevel`
- 状态：`status`
- 中心经度：`centerLng`
- 中心纬度：`centerLat`
- 边界坐标：`boundaryPoints`
- GeoJSON：`geoJson`
- 填充颜色：`fillColor`
- 边框颜色：`strokeColor`
- 填充透明度：`fillOpacity`
- 边框透明度：`strokeOpacity`
- 边框宽度：`strokeWeight`
- 备注：`remark`

建议弹窗布局：

1. 上方：地点搜索输入框
2. 左侧：地图绘制区域
3. 右侧：地块属性区域
4. 底部：确定 / 取消

### 5.2.6 样式与颜色策略

参考目标截图，建议支持以下默认样式：

| 状态 | 默认填充色 | 默认边框色 |
|---|---|---|
| 空闲 | `#67C23A` | `#3B8B1E` |
| 种植中 | `#E6A23C` | `#B87916` |
| 休耕 | `#909399` | `#606266` |

默认透明度建议：

- 填充透明度：`0.45`
- 边框透明度：`0.9`
- 边框宽度：`2`

### 5.2.7 搜索与定位功能

建议提供两类搜索：

1. **业务搜索**
   - 地块编号
   - 位置
   - 状态
2. **地图搜索**
   - 通过 `PlaceSearch` 搜索地址或地名
   - 搜索后地图跳转到目标地点

---

## 6. 数据库与实体改造方案

## 6.1 `base_plot` 表扩展建议

建议在 `sql/farm_base.sql` 中为 `base_plot` 表新增以下字段：

```sql
ALTER TABLE `base_plot`
ADD COLUMN `center_lng` decimal(12,7) DEFAULT NULL COMMENT '中心点经度' AFTER `location`,
ADD COLUMN `center_lat` decimal(12,7) DEFAULT NULL COMMENT '中心点纬度' AFTER `center_lng`,
ADD COLUMN `boundary_points` longtext DEFAULT NULL COMMENT '地块边界坐标JSON' AFTER `center_lat`,
ADD COLUMN `geo_json` longtext DEFAULT NULL COMMENT 'GeoJSON边界数据' AFTER `boundary_points`,
ADD COLUMN `fill_color` varchar(20) DEFAULT '#67C23A' COMMENT '填充颜色' AFTER `geo_json`,
ADD COLUMN `stroke_color` varchar(20) DEFAULT '#3B8B1E' COMMENT '边框颜色' AFTER `fill_color`,
ADD COLUMN `fill_opacity` decimal(3,2) DEFAULT 0.45 COMMENT '填充透明度' AFTER `stroke_color`,
ADD COLUMN `stroke_opacity` decimal(3,2) DEFAULT 0.90 COMMENT '边框透明度' AFTER `fill_opacity`,
ADD COLUMN `stroke_weight` int DEFAULT 2 COMMENT '边框宽度' AFTER `stroke_opacity`;
```

如需更贴近 GIS 规范，也可继续扩展：

- `bounding_box`
- `map_zoom`
- `sort_order`
- `tenant_id`
- `version`

但第一阶段不建议过度设计。

## 6.2 Java 实体改造

修改文件：

- `farm-cultivation-common/src/main/java/org/zajry/farm_cultivation_common/domain/base/BasePlot.java`

建议新增字段：

```java
private BigDecimal centerLng;
private BigDecimal centerLat;
private String boundaryPoints;
private String geoJson;
private String fillColor;
private String strokeColor;
private BigDecimal fillOpacity;
private BigDecimal strokeOpacity;
private Integer strokeWeight;
```

### 6.3 MyBatis 映射改造

需要同步修改：

- `farm-cultivation-base/src/main/resources/mapper/BasePlotMapper.xml`

改造点：

1. `resultMap` 增加新字段映射。
2. `selectBasePlotVo` 增加新字段。
3. `insertBasePlot` 增加新字段插入。
4. `updateBasePlot` 增加新字段更新。

---

## 7. 后端接口改造方案

## 7.1 现有接口延伸即可满足一期

当前已有接口：

- `GET /base/plot/list`
- `GET /base/plot/{plotId}`
- `POST /base/plot`
- `PUT /base/plot`
- `DELETE /base/plot/{plotIds}`

一期建议**不新增路由**，直接扩展现有接口请求/响应字段即可。

原因：

1. 改造量小。
2. 前端接入成本低。
3. 与现有地块 CRUD 逻辑兼容。

## 7.2 建议新增辅助接口

为了更好支持地图功能，建议新增以下接口：

### 7.2.1 查询地图专用列表

接口：

- `GET /base/plot/map/list`

用途：

- 返回地图渲染所需的精简字段，避免列表页一次返回过多非必要数据。

返回字段建议：

- `plotId`
- `plotNo`
- `location`
- `area`
- `status`
- `centerLng`
- `centerLat`
- `boundaryPoints`
- `fillColor`
- `strokeColor`
- `fillOpacity`
- `strokeOpacity`
- `strokeWeight`

### 7.2.2 根据地块获取地图详情

接口：

- `GET /base/plot/map/{plotId}`

用途：

- 编辑时加载完整几何信息与样式信息。

### 7.2.3 批量更新地块边界

接口：

- `PUT /base/plot/boundary`

用途：

- 仅更新地块边界和地图样式，适合未来地图端单独保存。

### 7.2.4 面积重新计算接口（可选）

接口：

- `POST /base/plot/recalculate-area`

用途：

- 当边界更新后，后端统一校验并重算面积，保证数据一致性。

## 7.3 后端业务建议

Service 层可增加以下能力：

1. 校验边界点数量至少为 3。
2. 校验经纬度范围合法。
3. 若前端未传面积，则根据边界点自动估算面积。
4. 若前端未传中心点，则自动由边界点计算。
5. 删除地块时同步清理缓存。

---

## 8. 前端详细改造方案

## 8.1 环境变量配置

由于项目当前没有 `.env` 文件，建议新增：

- `farm-cultivation-admin/.env.development`
- `farm-cultivation-admin/.env.production`

建议内容：

```env
VITE_APP_BASE_API=/api
VITE_AMAP_KEY=你的高德Web端Key
VITE_AMAP_SECURITY_JS_CODE=你的安全密钥
```

说明：

1. `VITE_AMAP_KEY` 用于加载 JS API。
2. `VITE_AMAP_SECURITY_JS_CODE` 用于高德安全校验。
3. 生产环境要在高德控制台配置域名白名单。

## 8.2 地图 SDK 封装

新增文件：

- `farm-cultivation-admin/src/utils/amap.ts`

职责：

1. 动态注入高德地图脚本
2. 防止重复加载
3. 统一加载插件
4. 返回全局 `AMap` 对象

建议封装方法：

- `loadAMap()`
- `createMap(container, options)`
- `loadPlugins(pluginNames)`
- `convertPolygonPath(boundaryPoints)`
- `buildGeoJsonFromPath(path)`

## 8.3 API 封装扩展

修改文件：

- `farm-cultivation-admin/src/api/base.ts`

建议新增方法：

- `listPlotMap()`
- `getPlotMap(plotId)`
- `updatePlotBoundary(data)`

如一期仍直接复用原接口，则至少补充类型定义。

## 8.4 地图组件拆分建议

推荐按职责拆分为 3 个组件。

### 8.4.1 `PlotPreviewMap.vue`

用途：

- 首页地块总览

能力：

- 地块多边形渲染
- 视野自适应
- InfoWindow 展示
- 底图切换

### 8.4.2 `PlotMap.vue`

用途：

- 地块管理主页面右侧地图

能力：

- 列表联动
- 选中高亮
- 全量地块渲染
- 地块定位
- 事件派发

### 8.4.3 `PlotEditorMap.vue`

用途：

- 新增/编辑地块时的地图画布

能力：

- 绘制多边形
- 编辑多边形
- 清空重绘
- 搜索地址
- 样式预览
- 面积和中心点计算

## 8.5 首页改造说明

修改文件：

- `farm-cultivation-admin/src/views/dashboard/index.vue`

改造内容：

1. 保留原有统计面板。
2. 将地图占位区域替换为 `PlotPreviewMap`。
3. 在 `loadDashboardData()` 之外新增 `loadPlotMapData()`。
4. 首页加载时请求地块地图数据并渲染。

## 8.6 地块管理页改造说明

修改文件：

- `farm-cultivation-admin/src/views/farm/index.vue`

改造方向：

1. 由“表格为主”改为“列表 + 地图”为主。
2. 保留查询条件，但把查询区域压缩到顶部或左侧。
3. 对话框内嵌 `PlotEditorMap`。
4. 保存时将地图路径同步写入表单字段。

建议页面状态：

- `plotList`
- `activePlotId`
- `mapLoading`
- `editorVisible`
- `editorMode`
- `currentPath`
- `currentStyle`

## 8.7 地图绘制与数据转换逻辑

绘制完成后，需要做以下转换：

1. `polygon.getPath()` 获取高德坐标数组
2. 转成普通对象数组：

```ts
[{ lng: 125.33, lat: 43.90 }]
```

3. 生成 `boundaryPoints` JSON 字符串
4. 生成 `geoJson` JSON 字符串
5. 计算中心点 `centerLng`、`centerLat`
6. 计算面积并换算为亩

面积计算建议：

- 优先使用高德几何工具或路径面积算法
- 最终以亩为单位展示
- 1 亩 = 666.6667 平方米

---

## 9. 推荐的文件改造清单

## 9.1 前端修改文件

- `farm-cultivation-admin/package.json`
- `farm-cultivation-admin/src/views/dashboard/index.vue`
- `farm-cultivation-admin/src/views/farm/index.vue`
- `farm-cultivation-admin/src/api/base.ts`
- `farm-cultivation-admin/src/vite-env.d.ts`

## 9.2 前端新增文件

- `farm-cultivation-admin/.env.development`
- `farm-cultivation-admin/.env.production`
- `farm-cultivation-admin/src/utils/amap.ts`
- `farm-cultivation-admin/src/types/plot.ts`
- `farm-cultivation-admin/src/components/amap/PlotPreviewMap.vue`
- `farm-cultivation-admin/src/components/amap/PlotMap.vue`
- `farm-cultivation-admin/src/components/amap/PlotEditorMap.vue`
- `farm-cultivation-admin/src/components/amap/usePlotPolygon.ts`

## 9.3 后端修改文件

- `farm-cultivation-common/src/main/java/org/zajry/farm_cultivation_common/domain/base/BasePlot.java`
- `farm-cultivation-base/src/main/resources/mapper/BasePlotMapper.xml`
- `farm-cultivation-base/src/main/java/org/zajry/farm_cultivation_base/controller/BasePlotController.java`
- `farm-cultivation-base/src/main/java/org/zajry/farm_cultivation_base/service/IBasePlotService.java`
- `farm-cultivation-base/src/main/java/org/zajry/farm_cultivation_base/service/impl/BasePlotServiceImpl.java`

## 9.4 后端新增文件

可选新增：

- `farm-cultivation-common/src/main/java/org/zajry/farm_cultivation_common/dto/base/PlotMapDTO.java`
- `farm-cultivation-common/src/main/java/org/zajry/farm_cultivation_common/vo/base/PlotMapVO.java`

## 9.5 SQL 修改文件

- `sql/farm_base.sql`

---

## 10. 分阶段实施步骤

## 10.1 第一阶段：底座建设

目标：

- 完成高德地图接入
- 完成数据库字段扩展
- 完成实体与 Mapper 改造

工作项：

1. 申请高德 Web 端 Key
2. 配置前端环境变量
3. 编写 `amap.ts` 加载器
4. 扩展 `base_plot` 表
5. 扩展 `BasePlot` 实体和 MyBatis 映射
6. 联调现有 `plot` CRUD 接口

交付结果：

- 页面可以成功加载高德地图
- 后端可以保存和查询地图字段

## 10.2 第二阶段：地块管理页重构

目标：

- 完成地块列表与地图联动
- 完成新增/编辑弹窗的地图绘制能力

工作项：

1. 改造 `farm/index.vue`
2. 编写 `PlotMap.vue`
3. 编写 `PlotEditorMap.vue`
4. 实现绘制、回显、编辑、删除
5. 完成样式配置和面积计算

交付结果：

- 地块管理页达到第二、第三张截图的核心效果

## 10.3 第三阶段：首页总览升级

目标：

- 完成首页地块地图总览

工作项：

1. 编写 `PlotPreviewMap.vue`
2. 改造 `dashboard/index.vue`
3. 接入地块地图数据
4. 增加点击弹窗和状态颜色区分

交付结果：

- 首页地图区域达到第四张截图的核心效果

## 10.4 第四阶段：增强功能

可选增强：

1. 地块批量导入 GeoJSON
2. 行政区检索
3. 地块热力层
4. 轨迹回放
5. 设备点位上图
6. 任务图层叠加
7. 农事作业路径展示

---

## 11. 核心交互流程

## 11.1 新增地块流程

1. 用户点击“新增地块”
2. 打开地块编辑弹窗
3. 地图默认定位到农场区域
4. 用户使用鼠标绘制地块边界
5. 系统自动生成面积、中心点、边界 JSON
6. 用户设置状态、颜色、透明度
7. 点击保存
8. 前端调用 `POST /base/plot`
9. 后端落库
10. 页面刷新地图与列表

## 11.2 编辑地块流程

1. 用户点击“编辑”
2. 查询地块详情
3. 回显边界
4. 开启多边形编辑器
5. 用户调整边界和样式
6. 点击保存
7. 前端调用 `PUT /base/plot`
8. 后端更新数据
9. 页面重绘 polygon

## 11.3 首页查看流程

1. 用户进入 `/dashboard`
2. 页面请求地图数据
3. 地图组件加载高德 SDK
4. 渲染所有地块 polygon
5. 点击任意地块显示信息窗体
6. 点击地图管理跳转 `/base/farm`

---

## 12. 权限与安全建议

当前项目已有权限控制指令 `v-hasPermi`，地图功能建议继续沿用。

建议补充权限点：

- `base:plot:map:view`
- `base:plot:map:add`
- `base:plot:map:edit`
- `base:plot:map:remove`

高德 Key 使用建议：

1. 开发环境使用测试 Key。
2. 生产环境必须配置域名白名单。
3. 不要把安全策略写死在业务代码中。
4. 若后续要调用高德 Web 服务 REST API，建议由后端转发，避免服务端密钥直接暴露。

---

## 13. 测试与验收标准

## 13.1 功能测试点

### 首页地图

- 地图是否正常加载
- 地块 polygon 是否正常展示
- 颜色是否随状态正确变化
- 点击地块是否展示信息窗体
- 无地块数据时是否优雅降级

### 地块管理页

- 左侧列表与右侧地图是否联动
- 新增时是否可以绘制多边形
- 编辑时是否可以拖点修改
- 删除后地图是否实时消失
- 地图搜索是否可用
- 样式配置是否即时预览

### 数据一致性

- 保存后重新打开页面，边界是否正确回显
- 面积是否与地图绘制结果一致
- 中心点是否正确保存
- 更新后数据库字段是否完整

## 13.2 验收标准

满足以下条件即可判定一期完成：

1. 首页显示真实地块地图。
2. `/base/farm` 页面支持地块面展示。
3. 新增地块支持地图绘制。
4. 编辑地块支持边界修改。
5. 地块数据可保存并回显。
6. 地图样式可配置。
7. 接口联调稳定，无明显卡顿和报错。

---

## 14. 风险与注意事项

## 14.1 当前最大风险

当前项目原始地块数据没有经纬度，也没有边界信息，因此无法直接生成截图中的真实地块多边形效果。

这意味着：

1. 如果现有数据库没有边界数据，需要人工绘制一次初始地块。
2. 如果只有地址文本，最多只能通过地理编码定位到大概位置，不能自动形成地块边界。
3. 想达到目标截图的彩色块面效果，必须引入边界点数据存储。

## 14.2 技术风险

1. 高德 JS API 是浏览器 SDK，必须处理异步加载与重复初始化问题。
2. 地块较多时，polygon 渲染性能要控制。
3. 多边形编辑后面积计算要统一单位。
4. 若用户网络受限，地图瓦片加载可能变慢。

## 14.3 实施建议

建议先做“一期可用版本”，不要一开始就引入复杂 GIS 能力。

一期只需要完成：

- 地图加载
- 地块面展示
- 地块绘制与编辑
- 样式配置
- 首页总览

这已经足以实现你给出的目标界面效果。

---

## 15. 最终实施结论

基于当前项目结构，使用高德地图开放 API 实现目标效果是完全可行的，且与当前系统的代码结构兼容度较高。

最核心的改造点不是路由，也不是菜单，而是以下 3 件事：

1. **前端接入高德地图 SDK，并封装通用地图组件**
2. **后端扩展 `base_plot` 数据模型，保存地块边界和样式信息**
3. **将 `dashboard/index.vue` 与 `farm/index.vue` 改造成真实地图驱动页面**

如果按本文档实施，最终可以达到：

- 首页显示地块分布总览
- 地块管理页实现列表 + 地图联动
- 地块编辑支持绘制、修改、颜色配置
- 效果整体接近你提供的目标图

---

## 16. 建议的下一步

建议按以下顺序正式动手：

1. 先改数据库和实体，补齐地图字段。
2. 再接入高德 SDK，完成基础地图加载。
3. 优先完成 `/base/farm` 的地图版地块管理页。
4. 最后替换首页的地图占位模块。

如果需要，我下一步可以继续直接帮你把这份方案落地成代码，先从 `base_plot` 表结构和 `farm/index.vue` 的地图版页面开始实施。
