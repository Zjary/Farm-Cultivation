# 项目优化实施文档

> 基于用户需求整理，涵盖 8 项待改进点。每个需求包含现状分析、问题根因、实施方案、涉及文件。

---

## 需求 1：执行反馈 —— 用量/照片/视频填写不合理

### 现状分析

[execution.vue](file:///d:/develop/java/FarmCultivation/farm-cultivation-admin/src/views/task/execution.vue#L103-L117)

当前表单"用量、照片、视频"三个字段全部是 **纯文本输入框（textarea）**，需要用户手动输入：

```html
<!-- 用量：JSON 文本 -->
<el-input v-model="form.usageData" type="textarea" placeholder='可选，如 {"化肥":"10kg"}' />

<!-- 照片：URL 文本 -->
<el-input v-model="form.photos" type="textarea" placeholder="多个地址可用 JSON 数组或逗号分隔" />

<!-- 视频：URL 文本 -->
<el-input v-model="form.videos" type="textarea" placeholder="多个地址可用 JSON 数组或逗号分隔" />
```

### 问题根因

1. **用量字段** `usageData`：直接让用户手写 JSON，格式容易出错，不符合业务习惯
2. **照片字段** `photos`：期望用户粘贴图片 URL，用户根本无法操作
3. **视频字段** `videos`：同上
4. 后端 `TaskExecution` 实体可能没有专门的附件关联逻辑，照片/视频实际应该通过文件服务上传

### 实施方案

#### 方案：用量字段改造为结构化表单 + 照片/视频改为文件上传

**步骤 1**：用量字段改为结构化表单

```
┌─────────────────────────────────────┐
│  投入品用量                          │
│  ┌──────────┐ ┌──────┐ ┌──────┐     │
│  │ 投入品选择 │ │ 用量  │ │ 单位  │ + │ ← 动态添加行
│  └──────────┘ └──────┘ └──────┘     │
│  [+ 添加用量记录]                     │
└─────────────────────────────────────┘
```

用 `el-select` 关联投入品目录，`el-input-number` 输入用量，自动带出单位。

**涉及文件**：
- `src/views/task/execution.vue` — 改造表单模板、data、submitForm

**步骤 2**：照片/视频改为文件上传

使用 `el-upload` 组件，调用后端 `/file/file/upload` 接口：

```html
<el-upload
  action="/api/file/file/upload"
  list-type="picture-card"
  :on-success="handlePhotoSuccess"
  :before-upload="beforeUpload"
  multiple
>
  <el-icon><Plus /></el-icon>
</el-upload>
```

上传成功后保存 `fileId` 列表，通过 `listBizFiles` 关联到执行反馈。

**涉及文件**：
- `src/views/task/execution.vue` — 添加 upload 组件 + 上传登录逻辑
- `src/api/file.ts` — 确认 `uploadFile` / `bindFiles` API 可用

---

## 需求 2：异常上报 —— 关联任务显示 ID 而非名称

### 现状分析

[anomaly.vue](file:///d:/develop/java/FarmCultivation/farm-cultivation-admin/src/views/task/anomaly.vue#L36)

表格列直接展示 `taskId`：

```html
<el-table-column prop="taskId" label="关联任务" width="100" align="center" />
```

而表单中**新增/编辑弹窗**已经做了任务名称的下拉选择（通过 `listTask` 获取选项），但**列表没有展示名称**。

### 问题根因

异常实体 `TaskAnomaly` 中只有 `taskId` 字段，没有冗余的 `taskName`，SQL 也没有 join `task_info` 表。表格只显示了原始 ID。

### 实施方案

**前端方案（轻量）**：前端加载任务列表后，本地映射 ID → 名称

```typescript
// 在 getList 中增加映射
const taskNameMap: Record<number, string> = {}
listTask({ pageNum: 1, pageSize: 500 }).then(res => {
  (Array.isArray(res) ? res : []).forEach((t: any) => {
    taskNameMap[Number(t.taskId)] = t.taskName || t.taskNo || ''
  })
})

// 表格列改为
<el-table-column label="关联任务" width="120" align="center">
  <template #default="scope">
    {{ taskNameMap[Number(scope.row.taskId)] || scope.row.taskId || '-' }}
  </template>
</el-table-column>
```

**涉及文件**：
- `src/views/task/anomaly.vue` — 修改表格列模板 + `getList` 加载名称映射 + import `listTask`

---

## 需求 3：异常上报 —— 新增/修改异常时图片上传不合理

### 现状分析

[anomaly.vue](file:///d:/develop/java/FarmCultivation/farm-cultivation-admin/src/views/task/anomaly.vue#L96)

```html
<el-form-item label="现场照片">
  <el-input v-model="form.photos" placeholder="图片 URL，多个逗号分隔" />
</el-form-item>
```

与需求 1 问题一致——纯文本 URL 输入，用户无法使用。

### 实施方案

与需求 1 的照片方案相同，改用 `el-upload`：

```html
<el-form-item label="现场照片">
  <el-upload
    action="/api/file/file/upload"
    list-type="picture-card"
    :on-success="handlePhotoSuccess"
    :file-list="photoList"
    multiple
  >
    <el-icon><Plus /></el-icon>
  </el-upload>
</el-form-item>
```

上传成功后，将 `fileId` 通过附件绑定接口 `POST /file/biz-link/bind` 关联到 `bizType=task_anomaly_attachment, bizId=anomalyId`。

**涉及文件**：
- `src/views/task/anomaly.vue`

---

## 需求 4：概况首页 —— 图表布局 + 数据来源

### 现状布局

[dashboard/index.vue](file:///d:/develop/java/FarmCultivation/farm-cultivation-admin/src/views/dashboard/index.vue)

```
第一行 (el-row):
┌──────────────┬──────────────┬──────────────┐
│ 基地概况 1/3  │ 任务统计 1/3  │ 投入品 1/3   │
│ (6个DataBox)  │ (饼图+4项)   │ (饼图+2项)   │
└──────────────┴──────────────┴──────────────┘

第二行 (el-row):
┌──────────────┬──────────────────────────────┐
│ 左列 1/3     │ 地图管理 2/3                  │
│ ┌──────────┐ │                              │
│ │ 溯源趋势  │ │   AmapPreview                │
│ │ 折线图    │ │   (410px)                    │
│ ├──────────┤ │                              │
│ │ 计划概览  │ │                              │
│ │ 环形图    │ │                              │
│ └──────────┘ │                              │
└──────────────┴──────────────────────────────┘
```

### 问题

- 第二行左侧两个图表 `trace-panel` + `plan-panel` 各 `height: 240px`，加上 gap 后总共约 490px，但右侧地图只有 410px，左右高度不一致
- `overview-stack` 使用 `flex-direction: column`，两个图表面板堆叠，总高度 > 地图高度，右侧地图底部留白
- 基地概况用了两行 DataBox（3+3），在小屏幕上挤

### 数据来源

```typescript
// dashboard/index.vue loadDashboardData()
const [plotsRes, cropsRes, usersRes, plansRes, filesRes, tasksRes, inputsRes, tracesRes] =
  await Promise.allSettled([
    getPlotStatistics(),   // GET /base/plot/list          → 返回所有地块
    getCropStatistics(),   // GET /base/crop/list?cropType=0 → 返回作物品种
    getPersonStatistics(), // GET /user/user/list          → 返回所有用户
    getPlantStatistics(),  // GET /plant/plan/list         → 返回所有种植计划
    getFileStatistics(),   // GET /file/file/list          → 返回所有文件
    getCollaborationTaskStatistics(), // GET /task/info/list → 返回所有任务
    getInputStatistics(),  // GET /input/inventory/list    → 返回所有库存
    getTraceStatistics()   // GET /trace/record/list       → 返回所有溯源记录
  ])
```

| 统计项 | 计算方式 | 前端代码位置 |
|--------|---------|-------------|
| 基地面积 | `plots.reduce(sum, area)` | L286 |
| 种养种类 | `crops.length` | L287 |
| 地块数量 | `plots.length` | L286 |
| 人员总数 | `users.length` | L288 |
| 计划数量 | `plans.length` | L289 |
| 文件数量 | `files.length` | L290 |
| 任务统计 | 按 `status` 分组计数 | L295-L298 |
| 投入品预警 | `quantity <= minStock` | L300-L301 |
| 溯源趋势 | 按 `createTime` 按天分组 | L303-L307 |
| 计划状态 | 按 `status` 分组，0+1=待启动, 2=进行中, 3=已完成 | L293 |

**注意**：`getPlantStatistics()` 调用的是 `GET /plant/plan/list`，返回全部计划（可能很多），前端再做客户端分组计数。如果要优化性能，应在后端增加聚合查询接口。

### 实施方案

#### 优化布局

将第二行改为均等分布或调整地图高度匹配：

```scss
// 方案：让地图高度 = 溯源面板 + 计划面板 + gap
.mapMain {
  height: 490px; // 240 + 10 + 240
}
```

或将溯源和计划面板高度缩小，让整体更均衡。

**涉及文件**：
- `src/views/dashboard/index.vue` — 调整 CSS 和布局结构

---

## 需求 5：库存管理 —— 入库出库未实现

### 现状分析

[inventory.vue](file:///d:/develop/java/FarmCultivation/farm-cultivation-admin/src/views/input/inventory.vue#L16-L19)

页面有两个按钮：

```html
<el-button type="primary" icon="Plus" @click="handleAdd">入库</el-button>
<el-button type="warning" icon="Minus" @click="handleOutbound">出库</el-button>
```

- `handleAdd`：打开弹窗，仅新增/修改库存主数据（`input_inventory` 表）
- `handleOutbound`：弹出一个提示框，告诉用户"出库请前往库存流水"，**没有实际操作**

```typescript
const handleOutbound = () => {
  ElMessageBox.confirm('出库请前往「库存流水」新增出库记录；此处仅维护库存主数据。', '提示', {
    confirmButtonText: '知道了',
    showCancelButton: false,
    type: 'info'
  })
}
```

### 问题根因

库存管理页面职责不明确——既想做库存主数据管理（CRUD），又想做入库/出库操作。实际入库/出库应该直接操作库存数量，并自动写入流水。

### 实施方案

将库存管理页面的"入库""出库"按钮改为打开一个**简化的出入库弹窗**：

```
┌─────────────────────────────────────┐
│  入库                               │
│  ┌───────────────────────────────┐  │
│  │ 投入品 [下拉选择]              │  │
│  │ 供应商 [下拉选择]              │  │
│  │ 数量   [input-number]  单位    │  │
│  │ 批次号 [自动生成/手动]         │  │
│  │ 单价   [input-number]         │  │
│  │ 用途   [textarea]             │  │
│  └───────────────────────────────┘  │
│           [取消]  [确认入库]        │
└─────────────────────────────────────┘
```

**流程**：
1. 用户填写入库/出库信息
2. 前端调用 `POST /input/inventory/add`（如果批次不存在则新增，存在则增加数量）
3. 同时调用 `POST /input/stock-record` 写入流水记录
4. 刷新列表

**涉及文件**：
- `src/views/input/inventory.vue` — 替换 handleAdd/handleOutbound 逻辑
- `src/api/input.ts` — 确认 API 完整

---

## 需求 6：库存预警条件不明确

### 现状分析

[InputInventory.java](file:///d:/develop/java/FarmCultivation/farm-cultivation-input/src/main/java/org/zajry/farm_cultivation_input/domain/InputInventory.java#L14)

实体中有 `minStock` 字段：

```java
private BigDecimal minStock; // 最低库存预警值
```

前端概览页的判断逻辑（`dashboard/index.vue`）：

```typescript
const isLowStock = (item: any) => {
  if (item.isLowStock === true) return true
  const quantity = Number(item.quantity)
  const minStock = Number(item.minStock)
  return Number.isFinite(quantity) && Number.isFinite(minStock) && quantity <= minStock
}
```

### 问题

1. **`minStock` 字段在库存管理页面没有输入框**——用户无法设置预警阈值
2. 表格中库存数量列有颜色标记（`quantity < 10 ? danger : success`），但这是硬编码的 10，不是基于 `minStock` 的动态阈值
3. 没有专门的"预警标注"视觉提示（如表头筛选、预警图标、高亮行等）

### 实施方案

**步骤 1**：在库存新增/修改弹窗中增加 `minStock` 字段

在 [inventory.vue](file:///d:/develop/java/FarmCultivation/farm-cultivation-admin/src/views/input/inventory.vue) 的表单中添加：

```html
<el-form-item label="预警阈值" prop="minStock">
  <el-input-number v-model="inventoryForm.minStock" :min="0" :precision="2" style="width: 100%" />
  <span class="form-tip">库存低于该值时触发预警</span>
</el-form-item>
```

**步骤 2**：表格中基于 `minStock` 做预警标注

```html
<el-table-column prop="quantity" label="库存数量" width="130" align="center">
  <template #default="scope">
    <el-tag :type="isLowStockAlert(scope.row) ? 'danger' : 'success'">
      {{ scope.row.quantity }}
    </el-tag>
    <span v-if="isLowStockAlert(scope.row)" style="color: #F56C6C; font-size: 12px; margin-left: 4px">
      ⚠ 库存不足
    </span>
  </template>
</el-table-column>
```

判断逻辑改为：

```typescript
const isLowStockAlert = (row: any) => {
  const qty = Number(row.quantity)
  const min = Number(row.minStock)
  if (Number.isFinite(min) && min > 0) {
    return qty <= min
  }
  return false // 未设置阈值时不告警
}
```

**步骤 3**：增加搜索栏"预警状态"筛选

```html
<el-select v-model="searchForm.alertStatus" placeholder="预警状态" clearable>
  <el-option label="正常" value="0" />
  <el-option label="预警" value="1" />
</el-select>
```

**涉及文件**：
- `src/views/input/inventory.vue` — 表单 + 表格 + 搜索
- `src/views/dashboard/index.vue` — 同步修改 `isLowStock` 逻辑

---

## 需求 7：出入库流水添加后库存数量不变化

### 现状分析

[InputStockRecordServiceImpl.java](file:///d:/develop/java/FarmCultivation/farm-cultivation-input/src/main/java/org/zajry/farm_cultivation_input/service/impl/InputStockRecordServiceImpl.java#L52-L55)

```java
@Override
public int insertStockRecord(InputStockRecord stockRecord) {
    return inputStockRecordMapper.insertStockRecord(stockRecord);
}
```

**关键问题**：`insertStockRecord` 只做了 INSERT，没有调用 `applyInventoryEffect` 来更新库存数量。而 `updateStockRecord` 和 `deleteStockRecordById` 都有库存联动逻辑。

对比三个方法：

| 方法 | 更新库存数量 | 代码位置 |
|------|-----------|---------|
| `insertStockRecord` | ❌ 没有 | L52 |
| `updateStockRecord` | ✅ 有（先回滚旧值再应用新值） | L55-L64 |
| `deleteStockRecordById` | ✅ 有（回滚） | L67-L71 |

### 问题根因

新增流水时缺少库存联动，导致：
- 入库流水添加后，`input_inventory.quantity` 不变
- 出库流水添加后，库存数量不减少

### 实施方案

在 `insertStockRecord` 中增加 `@Transactional` 和 `applyInventoryEffect`：

```java
@Override
@Transactional(rollbackFor = Exception.class)
public int insertStockRecord(InputStockRecord stockRecord) {
    validateStockRecord(stockRecord);
    applyInventoryEffect(stockRecord);
    return inputStockRecordMapper.insertStockRecord(stockRecord);
}
```

同文件 L52 处修改，增加 2 行代码即可。

**涉及文件**：
- `farm-cultivation-input/.../service/impl/InputStockRecordServiceImpl.java` — L52

---

## 需求 8：溯源子页面顺序调整

### 现状

[路由定义](file:///d:/develop/java/FarmCultivation/farm-cultivation-admin/src/router/index.ts#L206-L228)

```typescript
{
  path: '/trace',
  component: Layout,
  meta: { title: '质量溯源', icon: 'Connection' },
  children: [
    { path: 'record',   name: 'TraceRecord',  meta: { title: '溯源明细' } },  // 第1
    { path: 'report',   name: 'TraceReport',  meta: { title: '溯源报告' } },  // 第2
    { path: 'generate', name: 'TraceGenerate', meta: { title: '溯源生成' } },  // 第3
  ]
}
```

侧边栏是平级展示，顺序为 **溯源明细 → 溯源报告 → 溯源生成**。

### 期望顺序

**溯源生成 → 溯源明细 → 溯源报告**

逻辑：先生成溯源数据，再查看明细，最后看报告。

### 实施方案

调整路由 children 数组顺序：

```typescript
children: [
  { path: 'generate', name: 'TraceGenerate', component: ..., meta: { title: '溯源生成', icon: 'Connection', perms: 'trace:record:generate' } },
  { path: 'record',   name: 'TraceRecord',   component: ..., meta: { title: '溯源明细', icon: 'Search', perms: 'trace:record:list' } },
  { path: 'report',   name: 'TraceReport',   component: ..., meta: { title: '溯源报告', icon: 'TrendCharts', perms: 'trace:report:list' } },
]
```

同时需要修改布局中的 `processMenuGroups`（trace 在路由中不是 process 的子路由，所以不受影响），以及侧边栏排序逻辑（Vue Router 的 children 数组顺序决定侧边栏顺序，直接调整即可）。

**涉及文件**：
- `src/router/index.ts` — L209-L227，调整 children 顺序

---

## 汇总：涉及文件清单

| 需求 | 涉及文件 | 改动类型 |
|------|---------|---------|
| 1 执行反馈用量/照片/视频 | `src/views/task/execution.vue` | 前端模板+逻辑 |
| 2 异常任务显示名称 | `src/views/task/anomaly.vue` | 前端模板+映射 |
| 3 异常图片上传 | `src/views/task/anomaly.vue` | 前端模板+逻辑 |
| 4 首页图表布局 | `src/views/dashboard/index.vue` | 前端 CSS |
| 5 库存出入库 | `src/views/input/inventory.vue` | 前端模板+逻辑 |
| 6 库存预警 | `src/views/input/inventory.vue` | 前端表单+表格 |
| 7 流水库存联动 | `farm-cultivation-input/.../InputStockRecordServiceImpl.java` | 后端 insertStockRecord |
| 8 溯源顺序 | `src/router/index.ts` | 路由 children 顺序 |
