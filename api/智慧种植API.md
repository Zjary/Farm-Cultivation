---
title: 智慧种植API
language_tabs:
  - shell: Shell
  - http: HTTP
  - javascript: JavaScript
  - ruby: Ruby
  - python: Python
  - php: PHP
  - java: Java
  - go: Go
toc_footers: []
includes: []
search: true
code_clipboard: true
highlight_theme: darkula
headingLevel: 2
generator: "@tarslib/widdershins v4.0.30"

---

# 智慧种植API

管理

Base URLs:

# Authentication

# 用户与权限模块

## POST 注册

POST /user/register

> Body 请求参数

```json
{
  "username": "farm_worker_02",
  "password": "password123",
  "nickname": "张三",
  "phone": "13800138000",
  "email": "zhangsan@farm.com"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":"注册成功"}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询用户列表

GET /user/user/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[{"userId":1,"username":"admin","password":"$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dMnvzhk7Y.I7C3/Pj.","nickname":"管理员","phone":"13800000000","email":"admin@farm.com","status":"0","delFlag":"0","loginIp":"127.0.0.1","loginDate":"2026-03-09 21:00:35","createBy":"admin","createTime":"2026-03-09 21:00:35","updateBy":"","updateTime":null,"remark":"超级管理员","roles":null,"roleIds":null},{"userId":2,"username":"farm_worker_01","password":"password123","nickname":"张三","phone":"13800138000","email":"zhangsan@farm.com","status":"0","delFlag":"0","loginIp":"","loginDate":null,"createBy":"","createTime":"2026-03-10 00:32:06","updateBy":"","updateTime":null,"remark":null,"roles":null,"roleIds":null},{"userId":3,"username":"farm_worker_02","password":"123456","nickname":"张三","phone":"13800138000","email":"zhangsan@farm.com","status":"0","delFlag":"0","loginIp":"","loginDate":null,"createBy":"","createTime":"2026-03-16 23:40:00","updateBy":"","updateTime":null,"remark":null,"roles":null,"roleIds":null}]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取用户详情

GET /user/user/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":{"userId":1,"username":"admin","password":"$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dMnvzhk7Y.I7C3/Pj.","nickname":"管理员","phone":"13800000000","email":"admin@farm.com","status":"0","delFlag":"0","loginIp":"127.0.0.1","loginDate":"2026-03-09 21:00:35","createBy":"admin","createTime":"2026-03-09 21:00:35","updateBy":"","updateTime":null,"remark":"超级管理员","roles":null,"roleIds":null}}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增用户

POST /user/user

> Body 请求参数

```json
{
  "username": "farm_worker_12",
  "password": "123456",
  "nickname": "张三",
  "phone": "13800138000",
  "email": "zhangsan@farm.com"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改用户

PUT /user/user

> Body 请求参数

```json
{
  "username": "farm_worker_12",
  "password": "123456",
  "nickname": "李四",
  "phone": "13800138000",
  "email": "zhangsan@farm.com"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## DELETE 删除用户

DELETE /user/user/4

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":{"userId":4,"username":"farm_worker_12","password":"123456","nickname":"张三","phone":"13800138000","email":"zhangsan@farm.com","status":"0","delFlag":"0","loginIp":"","loginDate":null,"createBy":"","createTime":"2026-03-16 23:44:20","updateBy":"","updateTime":null,"remark":null,"roles":null,"roleIds":null}}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

# 基础数据模块

## POST 新增地块 (Plot)

POST /base/plot

> Body 请求参数

```json
{
  "plotNo": "t1",
  "area": 50.5,
  "location": "农场西北角",
  "soilType": "黑土",
  "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改地块信息

PUT /base/plot

> Body 请求参数

```json
{
    "plotId": "2",
    "plotNo": "t2",
    "area": 50.5,
    "location": "农场东北角",
    "soilType": "黄土",
    "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增作物 (Crop)

POST /base/crop

> Body 请求参数

```json
{
  "cropName": "红富士苹果",
  "category": "水果",
  "variety": "晚熟品种",
  "growthCycle": 180
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改作物品种

PUT /base/crop

> Body 请求参数

```json
{
    "cropId":"3",
    "cropName": "红富士苹果",
    "category": "水果",
    "variety": "晚熟品种",
    "growthCycle": 180
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取地块详细信息

GET /base/plot/1

> 返回示例

> 200 Response

```json
{}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询作物品种列表

GET /base/crop/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[{"cropId":1,"cropName":"红富士苹果","variety":"晚熟品种","growthCycle":180,"suitableCondition":null,"technicalPoints":null,"status":"0","delFlag":"0","createBy":"","createTime":"2026-03-09T18:27:01.000+00:00","updateBy":"","updateTime":null,"remark":null},{"cropId":2,"cropName":"红富士苹果","variety":"晚熟品种","growthCycle":180,"suitableCondition":null,"technicalPoints":null,"status":"0","delFlag":"0","createBy":"","createTime":"2026-03-13T08:55:14.000+00:00","updateBy":"","updateTime":null,"remark":null}]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取作物品种详情

GET /base/crop/2

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":{"cropId":2,"cropName":"红富士苹果","variety":"晚熟品种","growthCycle":180,"suitableCondition":null,"technicalPoints":null,"status":"0","delFlag":"0","createBy":"","createTime":"2026-03-13T08:55:14.000+00:00","updateBy":"","updateTime":null,"remark":null}}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## DELETE 删除作物品种

DELETE /base/crop/3

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## DELETE 删除地块信息

DELETE /base/plot/2

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

# 种植计划模块

## POST 新增种植计划

POST /plant/plan

> Body 请求参数

```json
{
  "planNo": "2027ta",
  "planName": "2026春季葡萄种植计划",
  "year": "2026",
  "season":"春季",
  "plotId": 1,
  "cropId": 1,
  "startTime": "2026-03-2 00:00:00",
  "endTime": "2026-09-2 00:00:00",
  "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改种植计划

PUT /plant/plan

> Body 请求参数

```json
{
    "planId": 6,
    "planNo": "2027ta",
    "planName": "2026春季金桔种植计划",
    "year": "2026",
    "season": "春季",
    "plotId": 1,
    "cropId": 1,
    "startTime": "2026-03-2 00:00:00",
    "endTime": "2026-09-2 00:00:00",
    "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## DELETE 删除种植计划

DELETE /plant/plan/6

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

# 投入品管理模块

## POST 投入品入库

POST /input/inventory/stockIn

> Body 请求参数

```json
{
  "inventoryId": 1,
  "catalogId": 1,
  "supplierId": 1,
  "batch_no":"2026-3-10-2",
  "quantity": 100.0
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 投入品出库

POST /input/inventory/stockOut

> Body 请求参数

```json
{
  "inventoryId": 1,
  "catalogId": 1,
  "supplierId": 1,
  "batch_no":"2026-3-10-2",
  "quantity": 10
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取分类详情

GET /input/category/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":{"categoryId":1,"categoryName":"化肥类","parentId":1,"orderNum":0,"status":"0","delFlag":"0","createBy":"","createTime":"2026-03-16 20:48:23","updateBy":"","updateTime":null,"remark":null}}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## DELETE 删除分类

DELETE /input/category/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增分类

POST /input/category

> Body 请求参数

```json
{
  "categoryName": "化肥类",
  "parentId": "1",
  "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改分类

PUT /input/category

> Body 请求参数

```json
{
  "categoryName": "化肥",
  "parentId": "1",
  "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询投入品目录列表

GET /input/catalog/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取目录详情

GET /input/catalog/1

> 返回示例

> 200 Response

```json
{}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## DELETE 删除目录

DELETE /input/catalog/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增目录

POST /input/catalog

> Body 请求参数

```json
{
  "catalogName": "施肥",
  "categoryId": "1",
  "spec": "500",
  "unit": "袋",
  "manufacturer": "生产厂家",
  "shelfLife": 365,
  "safetyStandard": "安全标准"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改目录

PUT /input/catalog

> Body 请求参数

```json
{
  "catalogName": "肥料",
  "categoryId": "1",
  "spec": "500",
  "unit": "袋",
  "manufacturer": "生产厂家",
  "shelfLife": 365,
  "safetyStandard": "安全标准"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询供应商列表

GET /input/supplier/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询供应商详情

GET /input/supplier/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":null}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## DELETE 删除供应商

DELETE /input/supplier/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增供应商

POST /input/supplier

> Body 请求参数

```json
{
  "supplierName": "华为",
  "contactPerson": "余承东",
  "contactPhone": "1669299999",
  "status": "0",
  "delFlag": "0"
}

```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改供应商

PUT /input/supplier

> Body 请求参数

```json
{
  "supplierName": "华为",
  "contactPerson": "余承东",
  "contactPhone": "1669290000",
  "status": "0",
  "delFlag": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询库存列表

GET /input/inventory/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取库存详情

GET /input/inventory/1

> 返回示例

> 200 Response

```json
{}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增库存

POST /input/inventory

> Body 请求参数

```json
{
  "catalogId": 1,
  "supplierId":1,
  "batchNo": "te2026",
  "quantity": 100,
  "unitPrice": 16.36
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询使用记录列表

GET /input/usage/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取使用记录详情

GET /input/usage/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":null}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

# 任务协作模块

## POST 指派农事任务

POST /task/info

> Body 请求参数

```json
{
  "taskNo": "TASK20250309001",
  "taskName": "一号田春季施肥",
  "taskType": "施肥",
  "planId": 1,
  "plotId": 1,
  "executorId": 1,
  "executorName": "李四",
  "deadline": "2026-03-16 18:00:00",
  "qualityStandard": "均匀撒施，深度5cm"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改任务

PUT /task/info

> Body 请求参数

```json
{
  "taskNo": "TASK20250309001",
  "taskName": "一号田春季施肥",
  "taskType": "浇水",
  "planId": 1,
  "plotId": 1,
  "executorId": 1,
  "executorName": "李四",
  "deadline": "2026-03-16 18:00:00",
  "qualityStandard": "均匀撒施，深度5cm"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 提交任务反馈

POST /task/execution

> Body 请求参数

```json
{
  "taskId": 1,
  "signinTime": "2026-03-10 08:30:00",
  "content": "已完成浇水任务，地块覆盖均匀",
  "usageData": "{\"fertilizer_qty\": \"10kg\"}",
  "status": "1"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改执行反馈

PUT /task/execution

> Body 请求参数

```json
{
  "taskId": 1,
  "signinTime": "2026-03-16 08:30:00",
  "content": "已完成浇水任务，地块覆盖均匀",
  "usageData": "{\"fertilizer_qty\": \"10kg\"}",
  "status": "1"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取任务详情

GET /task/info/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":{"taskId":1,"taskNo":"TASK20260309001","taskName":"一号田春季施肥","taskType":"施肥","planId":1,"plotId":1,"executorId":1,"executorName":"张三","priority":null,"parentTaskId":null,"deadline":"2026-03-15 18:00:00","qualityStandard":"均匀撒施，深度5cm","status":"0","delFlag":"0","createBy":"","createTime":"2026-03-13 06:25:26","updateBy":"","updateTime":null,"remark":null,"plotName":null,"planName":null}}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取执行反馈详情

GET /task/execution/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":{"executionId":1,"taskId":1,"signinTime":"2026-03-10 08:30:00","startTime":null,"endTime":null,"weather":null,"content":"已完成施肥任务，地块覆盖均匀","usageData":"{\"fertilizer_qty\": \"10kg\"}","photos":null,"videos":null,"status":"1","createTime":"2026-03-13 06:25:33","updateTime":null}}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询异常上报列表

GET /task/anomaly/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 获取异常上报详情

GET /task/anomaly/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":null}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增异常上报

POST /task/anomaly

> Body 请求参数

```json
{
    "taskId": 1,
    "type": "病虫害",
    "plotId": 1,
    "reporterId": 1,
    "reporterName": "凯西",
    "content":"虫害",
    "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## PUT 修改异常上报

PUT /task/anomaly

> Body 请求参数

```json
{
    "taskId": 1,
    "type": "虫害",
    "plotId": 1,
    "reporterId": 1,
    "reporterName": "凯西",
    "content":"虫害",
    "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":0}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询验收记录列表

GET /task/inspection/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询验收记录详情

GET /task/inspection/1

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":null}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增验收记录

POST /task/inspection

> Body 请求参数

```json
{
    "taskId": 1,
    "inspectorId":1,
    "inspectorName": "sorry",
    "sore": 99,
    "status": "0"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询执行反馈列表

GET /task/execution/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[{"executionId":1,"taskId":1,"signinTime":"2026-03-10 08:30:00","startTime":null,"endTime":null,"weather":null,"content":"已完成施肥任务，地块覆盖均匀","usageData":"{\"fertilizer_qty\": \"10kg\"}","photos":null,"videos":null,"status":"1","createTime":"2026-03-13 06:25:33","updateTime":null},{"executionId":2,"taskId":1,"signinTime":"2026-03-10 08:30:00","startTime":null,"endTime":null,"weather":null,"content":"已完成施肥任务，地块覆盖均匀","usageData":"{\"fertilizer_qty\": \"10kg\"}","photos":null,"videos":null,"status":"1","createTime":"2026-03-13 16:54:37","updateTime":null}]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

# 网关

## POST 网关登录

POST /user/login

> Body 请求参数

```json
{
  "username": "farm_worker_02",
  "password": "123456"
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":{"token":"mock_token_3"}}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 网关获取地块信息列表

GET /base/plot/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[{"plotId":1,"plotNo":"t1","location":"农场西北角","area":50.50,"soilType":"黑土","fertilityLevel":null,"status":"0","delFlag":"0","createBy":"","createTime":"2026-03-10 02:24:45","updateBy":"","updateTime":null,"remark":null},{"plotId":4,"plotNo":"t2","location":"农场西北角","area":50.50,"soilType":"黑土","fertilityLevel":null,"status":"0","delFlag":"0","createBy":"","createTime":"2026-03-14 14:46:48","updateBy":"","updateTime":null,"remark":null}]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 网关获取种植计划列表

GET /plant/plan/list

> 返回示例

> 200 Response

```json
{"timestamp":"2026-03-31T14:04:06.316+00:00","path":"/plant/plan/list","status":503,"error":"Service Unavailable","requestId":"52cd7c6b-34"}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 网关获取种植计划详情

GET /plant/plan/1

> 返回示例

> 200 Response

```json
{}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 网关获取投入品分类列表

GET /input/category/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 网关获取农事任务列表

GET /task/info/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[{"taskId":1,"taskNo":"TASK20260309001","taskName":"一号田春季施肥","taskType":"施肥","planId":1,"plotId":1,"executorId":1,"executorName":"张三","priority":null,"parentTaskId":null,"deadline":"2026-03-15 18:00:00","qualityStandard":"均匀撒施，深度5cm","status":"0","delFlag":"0","createBy":"","createTime":"2026-03-13 06:25:26","updateBy":"","updateTime":null,"remark":null,"plotName":null,"planName":null},{"taskId":5,"taskNo":"TASK20250309001","taskName":"一号田春季施肥","taskType":"施肥","planId":1,"plotId":1,"executorId":1,"executorName":"李四","priority":null,"parentTaskId":null,"deadline":"2026-03-16 18:00:00","qualityStandard":"均匀撒施，深度5cm","status":"0","delFlag":"0","createBy":"","createTime":"2026-03-16 22:48:33","updateBy":"","updateTime":null,"remark":null,"plotName":null,"planName":null}]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 根据溯源编号查询

GET /trace/record/no/TRACE20260309001

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":null}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## POST 新增溯源明细

POST /trace/record

> Body 请求参数

```json
{
    "traceNo": "TEST202603000660",
    "cropId": 1,
    "cropName": "葡萄",
    "planId": 1,
    "plotId": 1
}
```

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|body|body|object| 是 |none|

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":1}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询溯源报告列表

GET /trace/report/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[{"reportId":1,"traceId":1,"reportName":"葡萄","reportUrl":null,"createBy":"","createTime":"2026-03-16 23:38:46"}]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

## GET 查询溯源明细列表

GET /trace/record/list

> 返回示例

> 200 Response

```json
{"code":200,"msg":"操作成功","data":[{"traceId":2,"traceNo":"TASK202603000660","cropId":1,"cropName":"葡萄","planId":1,"plotId":1,"startTime":null,"endTime":null,"traceData":null,"createTime":"2026-03-16 23:31:37","updateTime":null,"remark":null},{"traceId":3,"traceNo":"TEST202603000660","cropId":1,"cropName":"葡萄","planId":1,"plotId":1,"startTime":null,"endTime":null,"traceData":null,"createTime":"2026-03-16 23:52:12","updateTime":null,"remark":null}]}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|

### 返回数据结构

# 数据模型

