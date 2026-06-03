package org.zajry.farm_cultivation_agent.tool;

import com.alibaba.fastjson.JSON;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zajry.example.client.*;
import org.zajry.farm_cultivation_common.domain.Result;

import java.util.List;
import java.util.Map;

/**
 * Agent 工具集 — 所有 @Tool 方法聚合在单个 Component 中，
 * 由 LangChain4j AiServices 自动发现并注册给 LLM 调用。
 *
 * 工具分为四组：
 * A. 农事任务自动生成（5个读取 + 1个写入）
 * B. 病虫害智能诊断（4个读取 + 1个写入）
 * C. 投入品智能补货（4个读取 + 1个写入）
 */
@Component
public class AgentToolsFacade {

    @Autowired
    private PlantPlanClient plantPlanClient;
    @Autowired
    private TaskInfoClient taskInfoClient;
    @Autowired
    private TaskAnomalyClient taskAnomalyClient;
    @Autowired
    private BasePlotClient basePlotClient;
    @Autowired
    private BaseCropClient baseCropClient;
    @Autowired
    private TaskWriteClient taskWriteClient;
    @Autowired
    private InventoryWriteClient inventoryWriteClient;
    @Autowired
    private PlantWriteClient plantWriteClient;
    @Autowired
    private HarvestRecordClient harvestRecordClient;
    @Autowired
    private InputUsageClient inputUsageClient;
    @Autowired
    private InputInventoryClient inputInventoryClient;
    @Autowired
    private InputCatalogClient inputCatalogClient;

    // ========================
    // A. 农事任务自动生成 Tools
    // ========================

    @Tool("查询指定种植计划的详细信息，包括计划名称、年份、季节、预计面积产量、起止时间、状态，以及关联的作物品种和地块信息。用于分析种植计划以自动生成农事任务序列。")
    public String getPlantPlanDetail(@P("种植计划ID") Long planId) {
        try {
            var planResult = plantPlanClient.getInfo(planId);
            if (planResult.getCode() != 200 || planResult.getData() == null) {
                return "未找到种植计划 planId=" + planId;
            }
            var plan = planResult.getData();

            // 获取关联的作物和地块信息
            StringBuilder sb = new StringBuilder();
            sb.append("【种植计划】").append(JSON.toJSONString(plan)).append("\n");

            if (plan.getCropId() != null) {
                try {
                    var cropResult = baseCropClient.getInfo(plan.getCropId());
                    if (cropResult.getCode() == 200 && cropResult.getData() != null) {
                        sb.append("【作物信息】").append(JSON.toJSONString(cropResult.getData())).append("\n");
                    }
                } catch (Exception ignored) {}
            }

            if (plan.getSeedCropId() != null) {
                try {
                    var seedResult = baseCropClient.getInfo(plan.getSeedCropId());
                    if (seedResult.getCode() == 200 && seedResult.getData() != null) {
                        sb.append("【种子信息】").append(JSON.toJSONString(seedResult.getData())).append("\n");
                    }
                } catch (Exception ignored) {}
            }

            if (plan.getPlotId() != null) {
                try {
                    var plotResult = basePlotClient.getInfo(plan.getPlotId());
                    if (plotResult.getCode() == 200 && plotResult.getData() != null) {
                        sb.append("【地块信息】").append(JSON.toJSONString(plotResult.getData())).append("\n");
                    }
                } catch (Exception ignored) {}
            }

            return sb.toString();
        } catch (Exception e) {
            return "查询种植计划失败: " + e.getMessage();
        }
    }

    @Tool("查询某个种植计划下已有的农事任务列表。用于检查哪些任务已经存在，避免重复生成。")
    public String getExistingTasks(@P("种植计划ID") Long planId) {
        try {
            var result = taskInfoClient.list(planId);
            if (result.getCode() == 200 && result.getData() != null) {
                return "已有的农事任务: " + JSON.toJSONString(result.getData());
            }
            return "该计划暂无任务";
        } catch (Exception e) {
            return "查询任务列表失败: " + e.getMessage();
        }
    }

    @Tool("查询指定作物的详细信息，包括品种、生长周期天数、作物类型、适宜种植条件、技术要点等。用于确定任务时间安排和技术标准。")
    public String getCropTechnicalInfo(@P("作物ID") Long cropId) {
        try {
            var result = baseCropClient.getInfo(cropId);
            if (result.getCode() == 200 && result.getData() != null) {
                return JSON.toJSONString(result.getData());
            }
            return "未找到作物 cropId=" + cropId;
        } catch (Exception e) {
            return "查询作物信息失败: " + e.getMessage();
        }
    }

    @Tool("查询指定地块的环境信息，包括地块名称、面积、土壤类型、肥力等级、地理坐标等。用于确定施肥、灌溉等任务的策略参数。")
    public String getPlotEnvironment(@P("地块ID") Long plotId) {
        try {
            var result = basePlotClient.getInfo(plotId);
            if (result.getCode() == 200 && result.getData() != null) {
                return JSON.toJSONString(result.getData());
            }
            return "未找到地块 plotId=" + plotId;
        } catch (Exception e) {
            return "查询地块信息失败: " + e.getMessage();
        }
    }

    @Tool("查询指定种植计划的采收记录，包括采收批次、数量、质量等级等。用于了解历史采收数据。")
    public String getHarvestHistory(@P("种植计划ID") Long planId) {
        try {
            var result = harvestRecordClient.listByPlan(planId, null);
            if (result.getCode() == 200 && result.getData() != null) {
                return JSON.toJSONString(result.getData());
            }
            return "暂无采收记录";
        } catch (Exception e) {
            return "查询采收记录失败: " + e.getMessage();
        }
    }

    // ========================
    // B. 病虫害智能诊断 Tools
    // ========================

    @Tool("查询指定异常上报的详细信息，包括异常类型、文字描述、现场照片URL列表、关联的地块和任务、处理状态等。用于病虫害诊断分析。")
    public String getAnomalyDetail(@P("异常ID") Long anomalyId) {
        try {
            var result = taskAnomalyClient.getInfo(anomalyId);
            if (result.getCode() == 200 && result.getData() != null) {
                return JSON.toJSONString(result.getData());
            }
            return "未找到异常报告 anomalyId=" + anomalyId;
        } catch (Exception e) {
            return "查询异常详情失败: " + e.getMessage();
        }
    }

    @Tool("查询投入品目录中的农药/杀菌剂/杀虫剂等植保产品列表。可通过分类ID筛选特定类别。返回产品名称、规格、厂家、安全标准等信息。用于病虫害诊断后推荐具体防治产品。")
    public String getPestControlProducts(@P("分类ID（可选，传入null查询所有）") Long categoryId) {
        try {
            var result = inputCatalogClient.list(categoryId);
            if (result.getCode() == 200 && result.getData() != null) {
                List<Map<String, Object>> data = result.getData();
                // 精简字段，只保留 LLM 需要的
                String simplified = JSON.toJSONString(data);
                if (simplified.length() > 8000) {
                    simplified = simplified.substring(0, 8000) + "...(已截断，共" + data.size() + "条)";
                }
                return simplified;
            }
            return "暂无产品数据";
        } catch (Exception e) {
            return "查询植保产品失败: " + e.getMessage();
        }
    }

    @Tool("查询指定地块的种植历史记录，包括当前和历史的种植计划。用于分析轮作情况，辅助病虫害判断（如前茬作物是否容易导致当前病虫害）。")
    public String getPlotPlantingHistory(@P("地块ID") Long plotId) {
        try {
            Result result = plantPlanClient.list(plotId, null);
            if (result.getCode() == 200 && result.getData() != null) {
                return JSON.toJSONString(result.getData());
            }
            return "该地块暂无种植记录";
        } catch (Exception e) {
            return "查询地块种植历史失败: " + e.getMessage();
        }
    }

    @Tool("查询某地块当前种植作物的常见病虫害信息。返回作物品种及其适宜条件和技术要点（含病虫害防治信息）。")
    public String getCropCommonDiseases(@P("地块ID（用于查找当前种植作物）") Long plotId) {
        try {
            // 通过地块找到当前执行中的种植计划，再找到作物
            Result plansResult = plantPlanClient.list(plotId, "2"); // status=2 执行中
            List<?> plans = (List<?>) plansResult.getData();
            if (plansResult.getCode() != 200 || plans == null || plans.isEmpty()) {
                return "该地块当前没有执行中的种植计划";
            }
            // 取第一个执行中的计划
            Map<String, Object> plan = (Map<String, Object>) plans.get(0);
            Long cropId = Long.valueOf(plan.get("cropId").toString());
            var cropResult = baseCropClient.getInfo(cropId);
            if (cropResult.getCode() == 200 && cropResult.getData() != null) {
                return "当前作物病虫害防治参考: " + JSON.toJSONString(cropResult.getData());
            }
            return "未能获取作物信息";
        } catch (Exception e) {
            return "查询作物病虫害信息失败: " + e.getMessage();
        }
    }

    // ========================
    // C. 投入品智能补货 Tools
    // ========================

    @Tool("查询所有投入品库存状态，包括库存数量、最低库存预警值、过期日期、单价等。同时返回库存统计数据（总量、低库存项数、过期项数）。")
    public String getInventoryStatus() {
        try {
            var listResult = inputInventoryClient.list();
            var statsResult = inputInventoryClient.stats();

            StringBuilder sb = new StringBuilder();
            if (statsResult.getCode() == 200 && statsResult.getData() != null) {
                sb.append("【库存统计】").append(JSON.toJSONString(statsResult.getData())).append("\n");
            }
            if (listResult.getCode() == 200 && listResult.getData() != null) {
                String raw = JSON.toJSONString(listResult.getData());
                // 精简，只保留关键字段
                if (raw.length() > 10000) {
                    raw = raw.substring(0, 10000) + "...(已截断)";
                }
                sb.append("【库存列表】").append(raw);
            }
            if (sb.length() == 0) {
                return "暂无库存数据";
            }
            return sb.toString();
        } catch (Exception e) {
            return "查询库存状态失败: " + e.getMessage();
        }
    }

    @Tool("查询指定种植计划的投入品使用记录，包括使用的产品名称、数量、使用时间、操作人等。用于分析消耗速率，辅助补货决策。")
    public String getInputUsageHistory(@P("种植计划ID") Long planId) {
        try {
            var result = inputUsageClient.list(planId);
            if (result.getCode() == 200 && result.getData() != null) {
                String raw = JSON.toJSONString(result.getData());
                if (raw.length() > 8000) {
                    raw = raw.substring(0, 8000) + "...(已截断)";
                }
                return raw;
            }
            return "暂无使用记录";
        } catch (Exception e) {
            return "查询使用记录失败: " + e.getMessage();
        }
    }

    @Tool("查询所有执行中的种植计划列表。包含计划名称、作物、地块、开始时间、预计结束时间、当前状态等。用于根据当前生产规模预估未来的投入品需求量。")
    public String getActivePlans() {
        try {
            // status=2 表示"执行中"(processing)
            Result result = plantPlanClient.list(null, "2");
            if (result.getCode() == 200 && result.getData() != null) {
                List<?> data = (List<?>) result.getData();
                String raw = JSON.toJSONString(data);
                if (raw.length() > 8000) {
                    raw = raw.substring(0, 8000) + "...(已截断，共" + data.size() + "个计划)";
                }
                return "执行中的种植计划: " + raw;
            }
            return "当前没有执行中的种植计划";
        } catch (Exception e) {
            return "查询执行中计划失败: " + e.getMessage();
        }
    }

    @Tool("查询投入品目录中指定产品的详细信息，包括产品名称、规格、单位、厂家、保质期、安全标准等。用于补货建议时确认产品规格。")
    public String getCatalogProductDetail(@P("目录产品ID") Long catalogId) {
        try {
            var result = inputCatalogClient.getInfo(catalogId);
            if (result.getCode() == 200 && result.getData() != null) {
                return JSON.toJSONString(result.getData());
            }
            return "未找到产品 catalogId=" + catalogId;
        } catch (Exception e) {
            return "查询产品详情失败: " + e.getMessage();
        }
    }

    // ========================
    // D. 种植计划创建 Tools
    // ========================

    @Tool("列出所有可用的空闲地块（status=0）。返回地块ID、名称、面积、土壤类型、肥力等级，用于帮助用户选择合适的地块创建种植计划。")
    public String listAvailablePlots() {
        try {
            Result result = basePlotClient.listAll("0"); // status=0 空闲
            if (result.getCode() == 200 && result.getData() != null) {
                String raw = JSON.toJSONString(result.getData());
                if (raw.length() > 8000) {
                    raw = raw.substring(0, 8000) + "...(已截断)";
                }
                return "空闲地块列表: " + raw;
            }
            return "暂无空闲地块数据";
        } catch (Exception e) {
            return "查询空闲地块失败: " + e.getMessage();
        }
    }

    @Tool("列出作物品种列表（包括普通作物cropType=0和种子档案cropType=1）。返回作物名称、品种、生长周期、类型。用于帮助用户选择合适的作物和种子来创建种植计划。")
    public String listCropVarieties() {
        try {
            Result result = baseCropClient.listAll();
            if (result.getCode() == 200 && result.getData() != null) {
                String raw = JSON.toJSONString(result.getData());
                if (raw.length() > 8000) {
                    raw = raw.substring(0, 8000) + "...(已截断)";
                }
                return "作物品种列表: " + raw;
            }
            return "暂无作物数据";
        } catch (Exception e) {
            return "查询作物品种失败: " + e.getMessage();
        }
    }

    // ========================
    // E. 写操作 Tools（Agent 确认后执行）
    // ========================

    @Tool("在用户确认所有信息后，创建种植计划。参数: planName(计划名称，必填)，plotId(地块ID，必填，需确保地块空闲)，cropId(普通作物ID，必填，cropType需为0)，seedCropId(种子档案ID，必填，cropType需为1)，season(季节:春播/夏播/秋播/冬播)，expectedArea(预计面积亩)，expectedYield(预计产量kg)，startTime(开始日期yyyy-MM-dd)，endTime(结束日期yyyy-MM-dd)，remark(备注)。创建成功返回计划ID。")
    public String createPlantingPlan(
            @P("计划名称") String planName,
            @P("地块ID") Long plotId,
            @P("普通作物ID") Long cropId,
            @P("种子档案ID") Long seedCropId,
            @P("季节") String season,
            @P("预计面积(亩)") Double expectedArea,
            @P("预计产量(kg)") Double expectedYield,
            @P("开始日期 yyyy-MM-dd") String startTime,
            @P("结束日期 yyyy-MM-dd") String endTime,
            @P("备注") String remark) {
        try {
            Map<String, Object> planData = new java.util.HashMap<>();
            planData.put("planName", planName);
            planData.put("plotId", plotId);
            planData.put("cropId", cropId);
            planData.put("seedCropId", seedCropId);
            if (season != null && !season.isBlank()) {
                planData.put("season", season);
            }
            if (expectedArea != null && expectedArea > 0) {
                planData.put("expectedArea", expectedArea);
            }
            if (expectedYield != null && expectedYield > 0) {
                planData.put("expectedYield", expectedYield);
            }
            if (startTime != null && !startTime.isBlank()) {
                planData.put("startTime", startTime);
            }
            if (endTime != null && !endTime.isBlank()) {
                planData.put("endTime", endTime);
            }
            if (remark != null && !remark.isBlank()) {
                planData.put("remark", remark);
            }

            var res = plantWriteClient.addPlan(planData);
            if (res.getCode() == 200) {
                return "✅ 种植计划创建成功！计划名称: " + planName
                        + ", 地块ID: " + plotId + ", 作物ID: " + cropId
                        + ", 季节: " + (season != null ? season : "未指定")
                        + ", 返回ID: " + res.getData();
            }
            return "❌ 创建计划失败: " + res.getMsg();
        } catch (Exception e) {
            return "创建种植计划失败: " + e.getMessage();
        }
    }

    @Tool("在用户确认后，批量创建农事任务。传入一个任务列表JSON数组字符串，每个任务包含: taskName(任务名称), taskType(任务类型如播种/施肥/灌溉/除草/喷药/采收), planId(种植计划ID), plotId(地块ID), priority(优先级1高2中3低), deadline(截止日期yyyy-MM-dd), qualityStandard(质量标准), remark(备注)。创建成功返回各任务ID。")
    public String createFarmingTasks(
            @P("任务列表JSON数组，例如[{\"taskName\":\"播种\",\"taskType\":\"播种\",\"planId\":1,\"plotId\":2,\"priority\":1,\"deadline\":\"2026-06-10\",\"qualityStandard\":\"行距60cm株距25cm\",\"remark\":\"使用精密播种机\"}]")
            String tasksJson) {
        try {
            List<Map> tasks = JSON.parseArray(tasksJson, Map.class);
            if (tasks == null || tasks.isEmpty()) {
                return "错误：任务列表为空";
            }
            StringBuilder result = new StringBuilder("创建结果:\n");
            int created = 0;
            for (Map task : tasks) {
                try {
                    var res = taskWriteClient.addTask(task);
                    if (res.getCode() == 200) {
                        created++;
                        result.append("  ✅ ").append(task.get("taskName"))
                              .append(" (类型=").append(task.get("taskType")).append(")")
                              .append(" 创建成功，返回ID=").append(res.getData()).append("\n");
                    } else {
                        result.append("  ❌ ").append(task.get("taskName"))
                              .append(" 创建失败: ").append(res.getMsg()).append("\n");
                    }
                } catch (Exception e) {
                    result.append("  ❌ ").append(task.get("taskName"))
                          .append(" 创建异常: ").append(e.getMessage()).append("\n");
                }
            }
            result.append("共创建 ").append(created).append("/").append(tasks.size()).append(" 个任务");
            return result.toString();
        } catch (Exception e) {
            return "创建任务失败，请检查JSON格式: " + e.getMessage();
        }
    }

    @Tool("在用户确认诊断结果后，将病虫害诊断结论和治疗方案写回异常报告。参数: anomalyId(异常ID), diagnosis(诊断结论，如'番茄早疫病'), treatmentPlan(治疗方案文本), recommendedProducts(推荐的产品名称列表，逗号分隔或JSON数组字符串)。")
    public String updateAnomalyWithDiagnosis(
            @P("异常报告ID") Long anomalyId,
            @P("诊断结论") String diagnosis,
            @P("治疗方案") String treatmentPlan,
            @P("推荐产品") String recommendedProducts) {
        try {
            Map<String, Object> updateData = new java.util.HashMap<>();
            updateData.put("anomalyId", anomalyId);
            // 将诊断信息追加到原 content 后面
            String contentUpdate = "\n\n【AI诊断】\n诊断结论: " + diagnosis
                    + "\n治疗方案: " + treatmentPlan
                    + "\n推荐产品: " + recommendedProducts;
            updateData.put("content", contentUpdate);
            // 标记为处理中
            updateData.put("status", "1");

            var res = taskWriteClient.updateAnomaly(updateData);
            if (res.getCode() == 200) {
                return "✅ 异常报告 #" + anomalyId + " 已更新诊断结果。诊断: " + diagnosis;
            }
            return "❌ 更新异常报告失败: " + res.getMsg();
        } catch (Exception e) {
            return "更新异常报告失败: " + e.getMessage();
        }
    }

    @Tool("在用户确认补货建议后，创建入库补货记录。参数: inventoryId(库存ID), quantity(补货数量), unitPrice(单价), supplierName(供应商名称), purpose(补货原因如'低库存预警补货')。这会直接增加对应库存的数量并生成入库流水。")
    public String createReplenishmentStockIn(
            @P("库存ID") Long inventoryId,
            @P("补货数量(数字)") Double quantity,
            @P("单价(可选)") Double unitPrice,
            @P("供应商名称(可选)") String supplierName,
            @P("补货原因") String purpose) {
        try {
            Map<String, Object> stockRecord = new java.util.HashMap<>();
            stockRecord.put("inventoryId", inventoryId);
            stockRecord.put("quantity", quantity);
            if (unitPrice != null && unitPrice > 0) {
                stockRecord.put("unitPrice", unitPrice);
            }
            stockRecord.put("purpose", purpose != null ? purpose : "AI智能补货建议");

            var res = inventoryWriteClient.stockIn(stockRecord);
            if (res.getCode() == 200) {
                return "✅ 已创建入库补货记录: 库存ID=" + inventoryId
                        + ", 数量=" + quantity
                        + (unitPrice != null ? ", 单价=" + unitPrice : "")
                        + (supplierName != null ? ", 供应商=" + supplierName : "")
                        + ", 原因=" + purpose;
            }
            return "❌ 创建补货记录失败: " + res.getMsg();
        } catch (Exception e) {
            return "创建补货记录失败: " + e.getMessage();
        }
    }
}
