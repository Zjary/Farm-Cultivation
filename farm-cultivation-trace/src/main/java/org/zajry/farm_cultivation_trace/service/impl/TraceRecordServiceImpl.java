package org.zajry.farm_cultivation_trace.service.impl;

import com.alibaba.fastjson.JSON;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.example.client.FileRecordClient;
import org.zajry.example.client.HarvestRecordClient;
import org.zajry.example.client.TaskAnomalyClient;
import org.zajry.example.client.TaskExecutionClient;
import org.zajry.example.client.InputUsageClient;
import org.zajry.example.client.PlantPlanClient;
import org.zajry.example.client.TaskInfoClient;
import org.zajry.example.client.TaskInspectionClient;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import org.zajry.farm_cultivation_trace.domain.TraceGenerateResult;
import org.zajry.farm_cultivation_trace.domain.TraceReport;
import org.zajry.farm_cultivation_trace.domain.TraceRecord;
import org.zajry.farm_cultivation_trace.mapper.TraceReportMapper;
import org.zajry.farm_cultivation_trace.mapper.TraceRecordMapper;
import org.zajry.farm_cultivation_trace.service.ITraceRecordService;

import org.zajry.farm_cultivation_trace.util.QRCodeUtils;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 溯源明细Service业务层处理
 */
@Service
public class TraceRecordServiceImpl implements ITraceRecordService {
    @Autowired
    private TraceRecordMapper traceRecordMapper;

    @Autowired
    private TraceReportMapper traceReportMapper;

    @Autowired
    private PlantPlanClient plantPlanClient;

    @Autowired
    private InputUsageClient inputUsageClient;

    @Autowired
    private TaskInfoClient taskInfoClient;

    @Autowired
    private TaskExecutionClient taskExecutionClient;

    @Autowired
    private TaskInspectionClient taskInspectionClient;

    @Autowired
    private TaskAnomalyClient taskAnomalyClient;

    @Autowired
    private FileRecordClient fileRecordClient;

    @Autowired
    private HarvestRecordClient harvestRecordClient;

    private final String uploadDir = "D:/develop/java/FarmCultivation/uploads/";

    @Value("${trace.public-page-base-url:}")
    private String tracePublicPageBaseUrl;

    @Override
    public TraceRecord selectTraceRecordById(Long traceId) {
        return traceRecordMapper.selectTraceRecordById(traceId);
    }

    @Override
    public TraceRecord selectTraceRecordByNo(String traceNo) {
        return traceRecordMapper.selectTraceRecordByNo(traceNo);
    }

    @Override
    public List<TraceRecord> selectTraceRecordList(TraceRecord traceRecord) {
        return traceRecordMapper.selectTraceRecordList(traceRecord);
    }

    @Override
    public int insertTraceRecord(TraceRecord traceRecord) {
        return traceRecordMapper.insertTraceRecord(traceRecord);
    }

    @Override
    public int updateTraceRecord(TraceRecord traceRecord) {
        return traceRecordMapper.updateTraceRecord(traceRecord);
    }

    @Override
    public int deleteTraceRecordById(Long traceId) {
        return traceRecordMapper.deleteTraceRecordById(traceId);
    }

    @Override
    @Transactional
    public TraceGenerateResult generateTraceData(Long planId) {
        PlantPlan plan = getPlan(planId);
        List<Map<String, Object>> harvestRecords = getCompletedHarvestRecords(planId);
        Map<String, Object> latestHarvest = harvestRecords.get(0);
        Map<String, Object> traceMap = new HashMap<>();
        List<InputUsageRecord> inputUsages = getResultList(inputUsageClient.list(planId));
        List<TaskInfo> tasks = getResultList(taskInfoClient.list(planId));
        List<Map<String, Object>> taskDetails = buildTaskDetails(tasks);

        traceMap.put("plan", plan);
        traceMap.put("seedInfo", buildSeedInfo(plan));
        traceMap.put("planAttachments", getBizFiles("plant_plan", planId));
        traceMap.put("inputUsages", inputUsages);
        traceMap.put("inputUsageAttachments", buildInputUsageAttachments(inputUsages));
        traceMap.put("tasks", tasks);
        traceMap.put("taskDetails", taskDetails);
        traceMap.put("harvestRecords", harvestRecords);
        traceMap.put("harvestInfo", latestHarvest);
        traceMap.put("harvestAttachments", buildHarvestAttachments(harvestRecords));
        traceMap.put("relatedAttachments", buildRelatedAttachments(planId, inputUsages, taskDetails, harvestRecords));

        String traceNo = buildTraceNo();
        traceMap.put("traceNo", traceNo);
        traceMap.put("standardSections", buildStandardSections(plan, traceMap));

        TraceRecord record = new TraceRecord();
        record.setTraceNo(traceNo);
        record.setPlanId(plan.getPlanId());
        record.setCropId(plan.getCropId() == null ? 0L : plan.getCropId());
        record.setCropName(resolveCropName(plan));
        record.setPlotId(plan.getPlotId() == null ? 0L : plan.getPlotId());
        record.setStartTime(plan.getStartTime());
        record.setEndTime(parseDate(latestHarvest.get("harvestDate"), plan.getEndTime()));
        record.setTraceData(JSON.toJSONString(traceMap));
        record.setRemark("根据种植计划自动生成");
        traceRecordMapper.insertTraceRecord(record);

        TraceGenerateResult result = new TraceGenerateResult();
        result.setTraceId(record.getTraceId());
        result.setTraceNo(traceNo);

        Map<String, Object> qrFile = archiveGeneratedFile(generateQrFile(traceNo, resolveQrContent(traceNo)), "trace_qrcode", record.getTraceId(), "qrcode");
        result.setQrFileId(toLong(qrFile.get("fileId")));
        result.setQrFileUrl((String) qrFile.get("fileUrl"));

        Map<String, Object> reportFile = archiveGeneratedFile(generateReportFile(record, plan, traceMap), "trace_pdf", record.getTraceId(), "report");
        result.setReportFileId(toLong(reportFile.get("fileId")));
        result.setReportFileUrl((String) reportFile.get("fileUrl"));

        TraceReport report = new TraceReport();
        report.setTraceId(record.getTraceId());
        report.setReportName("溯源报告-" + traceNo + ".pdf");
        report.setReportUrl(result.getReportFileUrl());
        report.setCreateBy("system");
        traceReportMapper.insertTraceReport(report);

        Map<String, Object> traceFiles = new HashMap<>();
        traceFiles.put("qrcode", qrFile);
        traceFiles.put("report", reportFile);
        traceMap.put("traceFiles", traceFiles);
        traceMap.put("qrFileId", result.getQrFileId());
        traceMap.put("reportFileId", result.getReportFileId());
        traceMap.put("standardSections", buildStandardSections(plan, traceMap));
        record.setTraceData(JSON.toJSONString(traceMap));
        traceRecordMapper.updateTraceRecord(record);
        generateReportFile(record, plan, traceMap);

        return result;
    }

    private PlantPlan getPlan(Long planId) {
        Result<PlantPlan> planResult = plantPlanClient.getInfo(planId);
        if (planResult == null || planResult.getCode() == null || planResult.getCode() != 200 || planResult.getData() == null) {
            throw new IllegalArgumentException("种植计划不存在，无法生成溯源记录");
        }
        return planResult.getData();
    }

    private String buildTraceNo() {
        return "TRACE-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private String resolveCropName(PlantPlan plan) {
        if (plan.getCrop() != null && plan.getCrop().getCropName() != null) {
            return plan.getCrop().getCropName();
        }
        return plan.getPlanName() == null ? "未命名产品" : plan.getPlanName();
    }

    private List<Map<String, Object>> getCompletedHarvestRecords(Long planId) {
        List<Map<String, Object>> harvestRecords = getMapListData(harvestRecordClient.listByPlan(planId, "1"));
        if (harvestRecords.isEmpty()) {
            throw new IllegalArgumentException("当前计划尚未完成采收，暂不能生成最终溯源");
        }
        return harvestRecords;
    }

    private Map<String, Object> buildSeedInfo(PlantPlan plan) {
        Map<String, Object> seedInfo = new HashMap<>();
        if (plan.getSeedCrop() != null) {
            seedInfo.put("cropId", plan.getSeedCrop().getCropId());
            seedInfo.put("seedName", plan.getSeedCrop().getCropName());
            seedInfo.put("varietyName", plan.getSeedCrop().getVariety());
            seedInfo.put("seedBatchNo", plan.getSeedCrop().getSeedBatchNo());
            seedInfo.put("supplierName", plan.getSeedCrop().getSupplierName());
            seedInfo.put("sourceType", plan.getSeedCrop().getSourceType());
            seedInfo.put("purchaseDate", plan.getSeedCrop().getPurchaseDate());
            seedInfo.put("purchaseQuantity", plan.getSeedCrop().getPurchaseQuantity());
            seedInfo.put("unit", plan.getSeedCrop().getUnit());
            seedInfo.put("certificateNo", plan.getSeedCrop().getCertificateNo());
            seedInfo.put("quarantineNo", plan.getSeedCrop().getQuarantineNo());
        }
        return seedInfo;
    }

    private Map<String, Object> buildStandardSections(PlantPlan plan, Map<String, Object> traceMap) {
        Map<String, Object> sections = new HashMap<>();
        Map<String, Object> productInfo = new HashMap<>();
        productInfo.put("productName", resolveCropName(plan));
        productInfo.put("planName", plan.getPlanName());
        productInfo.put("planNo", plan.getPlanNo());
        productInfo.put("traceNo", traceMap.get("traceNo"));
        productInfo.put("productionDate", plan.getStartTime());
        productInfo.put("harvestDate", asMap(traceMap.get("harvestInfo")).get("harvestDate"));
        sections.put("productInfo", productInfo);

        sections.put("originInfo", plan.getPlot() == null ? "暂未采集" : plan.getPlot());
        sections.put("seedInfo", traceMap.get("seedInfo"));
        sections.put("farmingRecords", traceMap.get("taskDetails"));
        sections.put("inputUsageRecords", traceMap.get("inputUsages"));
        sections.put("inputManagementRecords", traceMap.get("inputUsageAttachments"));
        sections.put("harvestProcessInfo", traceMap.get("harvestInfo"));
        sections.put("qualityInfo", buildQualityInfo(traceMap));
        sections.put("logisticsInfo", "暂未采集");
        sections.put("attachments", traceMap.get("relatedAttachments"));
        sections.put("traceFiles", traceMap.get("traceFiles"));
        return sections;
    }

    private List<Map<String, Object>> buildTaskDetails(List<TaskInfo> tasks) {
        List<Map<String, Object>> details = new ArrayList<>();
        for (TaskInfo task : tasks) {
            Long taskId = task.getTaskId();
            Map<String, Object> detail = new HashMap<>();
            detail.put("task", task);
            detail.put("executions", taskId == null ? new ArrayList<>() : getMapListData(taskExecutionClient.list(taskId)));
            detail.put("inspections", taskId == null ? new ArrayList<>() : getMapListData(taskInspectionClient.list(taskId)));
            detail.put("anomalies", taskId == null ? new ArrayList<>() : getMapListData(taskAnomalyClient.list(taskId)));

            Map<String, Object> attachments = new HashMap<>();
            attachments.put("task", taskId == null ? new ArrayList<>() : getBizFiles("task_info", taskId));
            attachments.put("execution", taskId == null ? new ArrayList<>() : getBizFiles("task_execution_image", taskId));
            attachments.put("inspection", taskId == null ? new ArrayList<>() : getBizFiles("task_acceptance_attachment", taskId));
            attachments.put("anomaly", taskId == null ? new ArrayList<>() : getBizFiles("task_anomaly_attachment", taskId));
            detail.put("attachments", attachments);
            details.add(detail);
        }
        return details;
    }

    private List<Map<String, Object>> buildInputUsageAttachments(List<InputUsageRecord> inputUsages) {
        List<Map<String, Object>> attachments = new ArrayList<>();
        for (InputUsageRecord usage : inputUsages) {
            if (usage.getUsageId() == null) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("usageId", usage.getUsageId());
            item.put("catalogName", usage.getCatalogName());
            item.put("usageTime", usage.getUsageTime());
            item.put("operatorName", usage.getOperatorName());
            item.put("attachments", getBizFiles("input_usage", usage.getUsageId()));
            attachments.add(item);
        }
        return attachments;
    }

    private List<Map<String, Object>> buildHarvestAttachments(List<Map<String, Object>> harvestRecords) {
        List<Map<String, Object>> attachments = new ArrayList<>();
        for (Map<String, Object> harvest : harvestRecords) {
            Long harvestId = toLong(harvest.get("harvestId"));
            if (harvestId == null) {
                continue;
            }
            Map<String, Object> item = new HashMap<>(harvest);
            item.put("attachments", getBizFiles("harvest_image", harvestId));
            attachments.add(item);
        }
        return attachments;
    }

    private Map<String, Object> buildRelatedAttachments(Long planId, List<InputUsageRecord> inputUsages, List<Map<String, Object>> taskDetails, List<Map<String, Object>> harvestRecords) {
        Map<String, Object> attachments = new HashMap<>();
        attachments.put("plan", getBizFiles("plant_plan", planId));

        List<Map<String, Object>> taskFiles = new ArrayList<>();
        List<Map<String, Object>> executionFiles = new ArrayList<>();
        List<Map<String, Object>> inspectionFiles = new ArrayList<>();
        List<Map<String, Object>> anomalyFiles = new ArrayList<>();
        for (Map<String, Object> detail : taskDetails) {
            Map<String, Object> detailAttachments = asMap(detail.get("attachments"));
            taskFiles.addAll(asMapList(detailAttachments.get("task")));
            executionFiles.addAll(asMapList(detailAttachments.get("execution")));
            inspectionFiles.addAll(asMapList(detailAttachments.get("inspection")));
            anomalyFiles.addAll(asMapList(detailAttachments.get("anomaly")));
        }
        attachments.put("task", taskFiles);
        attachments.put("execution", executionFiles);
        attachments.put("inspection", inspectionFiles);
        attachments.put("anomaly", anomalyFiles);

        List<Map<String, Object>> inputFiles = new ArrayList<>();
        for (InputUsageRecord usage : inputUsages) {
            if (usage.getUsageId() != null) {
                inputFiles.addAll(getBizFiles("input_usage", usage.getUsageId()));
            }
        }
        attachments.put("inputUsage", inputFiles);
        List<Map<String, Object>> harvestFiles = new ArrayList<>();
        List<Map<String, Object>> harvestRecordFiles = new ArrayList<>();
        for (Map<String, Object> harvest : harvestRecords) {
            Long harvestId = toLong(harvest.get("harvestId"));
            if (harvestId != null) {
                harvestFiles.addAll(getBizFiles("harvest_image", harvestId));
                harvestRecordFiles.addAll(getBizFiles("harvest_record", harvestId));
            }
        }
        attachments.put("harvest", harvestFiles);
        attachments.put("harvestRecord", harvestRecordFiles);
        return attachments;
    }

    private Map<String, Object> buildQualityInfo(Map<String, Object> traceMap) {
        Map<String, Object> qualityInfo = new HashMap<>();
        List<Map<String, Object>> inspections = new ArrayList<>();
        List<Map<String, Object>> anomalies = new ArrayList<>();
        for (Map<String, Object> detail : asMapList(traceMap.get("taskDetails"))) {
            inspections.addAll(asMapList(detail.get("inspections")));
            anomalies.addAll(asMapList(detail.get("anomalies")));
        }
        qualityInfo.put("inspections", inspections);
        qualityInfo.put("anomalies", anomalies);
        qualityInfo.put("qualityReports", new ArrayList<>());
        return qualityInfo;
    }

    private File generateQrFile(String traceNo, String qrContent) {
        try {
            ensureUploadDir();
            String fileName = "trace_qrcode_" + traceNo + ".png";
            File file = new File(uploadDir + fileName);
            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                QRCodeUtils.writeQRCodeImage(qrContent, 300, 300, outputStream);
            }
            return file;
        } catch (Exception e) {
            throw new IllegalStateException("二维码生成失败: " + e.getMessage(), e);
        }
    }

    private String resolveQrContent(String traceNo) {
        String previewUrl = buildTracePreviewUrl(traceNo);
        return previewUrl.isEmpty() ? traceNo : previewUrl;
    }

    private String buildTracePreviewUrl(String traceNo) {
        String baseUrl = normalizePublicPageBaseUrl(tracePublicPageBaseUrl);
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + "/trace/public?traceNo=" + URLEncoder.encode(traceNo, java.nio.charset.StandardCharsets.UTF_8);
    }

    private String normalizePublicPageBaseUrl(String configuredBaseUrl) {
        String baseUrl = configuredBaseUrl == null ? "" : configuredBaseUrl.trim();
        if (baseUrl.isEmpty()) {
            return "http://192.168.0.199:3000";
        }
        String normalized = baseUrl.toLowerCase();
        if (normalized.contains("127.0.0.1") || normalized.contains("localhost")) {
            return "http://192.168.0.199:3000";
        }
        return baseUrl;
    }

    private File generateReportFile(TraceRecord record, PlantPlan plan, Map<String, Object> traceMap) {
        try {
            ensureUploadDir();
            String fileName = "trace_report_" + record.getTraceNo() + ".pdf";
            File file = new File(uploadDir + fileName);
            writeDetailedPdf(file, buildReportLines(record, plan, traceMap));
            return file;
        } catch (Exception e) {
            throw new IllegalStateException("报告生成失败: " + e.getMessage(), e);
        }
    }

    private List<String> buildReportLines(TraceRecord record, PlantPlan plan, Map<String, Object> traceMap) {
        Map<String, Object> sections = toMap(traceMap.get("standardSections"));
        Map<String, Object> productInfo = toMap(sections.get("productInfo"));
        Map<String, Object> originInfo = resolveOriginInfoForReport(plan, sections);
        Map<String, Object> seedInfo = toMap(traceMap.get("seedInfo"));
        Map<String, Object> harvestInfo = toMap(traceMap.get("harvestInfo"));
        Map<String, Object> traceFiles = toMap(traceMap.get("traceFiles"));
        Map<String, Object> relatedAttachments = toMap(traceMap.get("relatedAttachments"));
        List<Map<String, Object>> taskDetails = toMapList(traceMap.get("taskDetails"));
        List<Map<String, Object>> inputUsages = toMapList(traceMap.get("inputUsages"));
        List<Map<String, Object>> inputUsageAttachments = toMapList(traceMap.get("inputUsageAttachments"));
        List<Map<String, Object>> harvestAttachments = toMapList(traceMap.get("harvestAttachments"));

        List<String> lines = new ArrayList<>();
        lines.add("农产品溯源报告");
        lines.add("生成时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        lines.add("");

        addSectionTitle(lines, "产品基础信息");
        addField(lines, "溯源码", firstMeaningful(productInfo.get("traceNo"), record.getTraceNo()));
        addField(lines, "产品名称", firstMeaningful(productInfo.get("productName"), record.getCropName()));
        addField(lines, "计划名称", firstMeaningful(productInfo.get("planName"), plan.getPlanName()));
        addField(lines, "计划编号", firstMeaningful(productInfo.get("planNo"), plan.getPlanNo()));
        addField(lines, "生产日期", formatDateTime(firstMeaningful(productInfo.get("productionDate"), record.getStartTime())));
        addField(lines, "采收日期", formatDateTime(firstMeaningful(productInfo.get("harvestDate"), record.getEndTime())));
        lines.add("");

        addSectionTitle(lines, "产地环境信息");
        addField(lines, "地块名称", firstMeaningful(originInfo.get("location"), originInfo.get("plotName"), originInfo.get("plotNo")));
        addField(lines, "地块编号", originInfo.get("plotNo"));
        addField(lines, "经纬度", formatCoordinate(originInfo.get("longitude"), originInfo.get("latitude")));
        addField(lines, "备注", firstMeaningful(originInfo.get("remark")));
        addField(lines, "计划附件", joinFileNames(toMapList(traceMap.get("planAttachments"))));
        lines.add("");

        addSectionTitle(lines, "种子档案信息");
        addField(lines, "种子名称", firstMeaningful(seedInfo.get("seedName"), seedInfo.get("cropName")));
        addField(lines, "品种", firstMeaningful(seedInfo.get("varietyName"), seedInfo.get("variety")));
        addField(lines, "种子批次", seedInfo.get("seedBatchNo"));
        addField(lines, "供应商", seedInfo.get("supplierName"));
        addField(lines, "来源类型", seedInfo.get("sourceType"));
        addField(lines, "采购日期", formatDateTime(seedInfo.get("purchaseDate")));
        addField(lines, "合格证号", seedInfo.get("certificateNo"));
        addField(lines, "检疫证明", seedInfo.get("quarantineNo"));
        lines.add("");

        addSectionTitle(lines, "农事操作信息");
        if (taskDetails.isEmpty()) {
            lines.add("暂无农事操作记录");
        } else {
            for (int i = 0; i < taskDetails.size(); i++) {
                Map<String, Object> detail = toMap(taskDetails.get(i));
                Map<String, Object> task = toMap(detail.get("task"));
                lines.add((i + 1) + ". " + displayValue(firstMeaningful(task.get("taskName"), "未命名任务")) + " [" + taskStatusLabel(objectToString(task.get("status"))) + "]");
                addIndentedField(lines, "任务编号", task.get("taskNo"));
                addIndentedField(lines, "任务类型", task.get("taskType"));
                addIndentedField(lines, "执行人", task.get("executorName"));
                addIndentedField(lines, "截止时间", formatDateTime(task.get("deadline")));
                addIndentedField(lines, "质量标准", task.get("qualityStandard"));
                addListSection(lines, "执行反馈", buildExecutionLines(toMapList(detail.get("executions"))));
                addListSection(lines, "验收记录", buildInspectionLines(toMapList(detail.get("inspections"))));
                addListSection(lines, "异常记录", buildAnomalyLines(toMapList(detail.get("anomalies"))));
                Map<String, Object> attachments = toMap(detail.get("attachments"));
                addListSection(lines, "任务相关附件", buildTaskAttachmentLines(attachments));
                lines.add("");
            }
        }

        addSectionTitle(lines, "投入品使用记录");
        if (inputUsages.isEmpty()) {
            lines.add("暂无投入品使用记录");
        } else {
            for (int i = 0; i < inputUsages.size(); i++) {
                Map<String, Object> usage = toMap(inputUsages.get(i));
                lines.add((i + 1) + ". " + displayValue(firstMeaningful(usage.get("catalogName"), "投入品使用记录")));
                addIndentedField(lines, "用量", joinQuantity(usage.get("usageQuantity"), usage.get("unit")));
                addIndentedField(lines, "使用时间", formatDateTime(usage.get("usageTime")));
                addIndentedField(lines, "操作人", usage.get("operatorName"));
                addIndentedField(lines, "关联任务", usage.get("taskId"));
            }
        }
        addListSection(lines, "投入品附件", buildInputAttachmentLines(inputUsageAttachments));
        lines.add("");

        addSectionTitle(lines, "采收信息");
        addField(lines, "采收日期", formatDateTime(harvestInfo.get("harvestDate")));
        addField(lines, "采收人", harvestInfo.get("harvesterName"));
        addField(lines, "采收数量", joinQuantity(harvestInfo.get("harvestQuantity"), firstMeaningful(harvestInfo.get("unit"), "kg")));
        addField(lines, "采收批次", harvestInfo.get("batchNo"));
        addField(lines, "质量状态", harvestInfo.get("qualityStatus"));
        addField(lines, "关联种子批次", firstMeaningful(harvestInfo.get("seedBatchNo"), seedInfo.get("seedBatchNo")));
        addListSection(lines, "采收图片", buildHarvestAttachmentLines(harvestAttachments));
        lines.add("");

        addSectionTitle(lines, "质量与相关附件");
        lines.add("质量信息优先展示验收记录、异常记录和已归档附件，暂未采集的标准字段不做伪造。");
        lines.add("计划附件：" + joinFileNames(toMapList(relatedAttachments.get("plan"))));
        lines.add("任务附件：" + joinFileNames(toMapList(relatedAttachments.get("task"))));
        lines.add("执行附件：" + joinFileNames(toMapList(relatedAttachments.get("execution"))));
        lines.add("验收附件：" + joinFileNames(toMapList(relatedAttachments.get("inspection"))));
        lines.add("异常附件：" + joinFileNames(toMapList(relatedAttachments.get("anomaly"))));
        lines.add("投入品附件：" + joinFileNames(toMapList(relatedAttachments.get("inputUsage"))));
        lines.add("采收记录附件：" + joinFileNames(toMapList(relatedAttachments.get("harvestRecord"))));
        lines.add("采收图片：" + joinFileNames(toMapList(relatedAttachments.get("harvest"))));
        lines.add("");

        addSectionTitle(lines, "溯源产物");
        addField(lines, "溯源报告", extractFileDisplayName(traceFiles.get("report")));
        addField(lines, "溯源二维码", extractFileDisplayName(traceFiles.get("qrcode")));
        addField(lines, "记录生成时间", formatDateTime(record.getCreateTime()));
        return lines;
    }

    private void writeDetailedPdf(File file, List<String> lines) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDFont font = loadReportFont(document);
            PdfPageState state = createPdfPage(document);
            boolean firstTaskHeader = true;
            for (String line : lines) {
                String text = line == null ? "" : line;
                if (text.isEmpty()) {
                    state.y -= 8f;
                    continue;
                }
                if ("农产品溯源报告".equals(text)) {
                    state = writeCenteredText(document, state, font, text, 18f, new Color(32, 56, 100), 28f);
                    continue;
                }
                if (text.startsWith("生成时间：")) {
                    state = writeCenteredText(document, state, font, text, 10f, new Color(120, 120, 120), 18f);
                    state.y -= 6f;
                    continue;
                }
                if (isSectionTitle(text)) {
                    state = drawSectionHeader(document, state, font, text.substring(1, text.length() - 1), 12.5f);
                    continue;
                }
                if (isTaskHeader(text)) {
                    if (!firstTaskHeader) {
                        state = drawSeparator(document, state, new Color(220, 225, 232));
                    }
                    firstTaskHeader = false;
                    state = drawTaskHeader(document, state, font, text, 11.5f);
                    continue;
                }
                if (isSubsectionTitle(text)) {
                    state = writeWrappedText(document, state, font, trimLeadingSpaces(text), 11f, 12f, new Color(70, 70, 70), 17f);
                    continue;
                }

                int indentLevel = detectIndentLevel(text);
                float indent = indentLevel == 2 ? 18f : (indentLevel >= 4 ? 32f : 0f);
                float fontSize = indentLevel >= 4 ? 9.8f : 10.3f;
                Color color = indentLevel >= 4 ? new Color(80, 80, 80) : Color.DARK_GRAY;
                state = writeWrappedText(document, state, font, trimLeadingSpaces(text), fontSize, indent, color, 16f);
            }
            closePdfPage(state);
            document.save(file);
        }
    }

    private PdfPageState createPdfPage(PDDocument document) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        PDPageContentStream stream = new PDPageContentStream(document, page);
        return new PdfPageState(page, stream, page.getMediaBox().getHeight() - 42f);
    }

    private PdfPageState ensurePageSpace(PDDocument document, PdfPageState state, float requiredHeight) throws IOException {
        if (state.y - requiredHeight >= 42f) {
            return state;
        }
        closePdfPage(state);
        return createPdfPage(document);
    }

    private void closePdfPage(PdfPageState state) throws IOException {
        if (state != null && state.stream != null) {
            state.stream.close();
        }
    }

    private PdfPageState writeCenteredText(PDDocument document, PdfPageState state, PDFont font, String text, float fontSize, Color color, float spacingAfter) throws IOException {
        state = ensurePageSpace(document, state, fontSize + spacingAfter + 8f);
        float pageWidth = state.page.getMediaBox().getWidth();
        float textWidth = font.getStringWidth(text) / 1000 * fontSize;
        float x = (pageWidth - textWidth) / 2;
        beginText(state.stream, font, fontSize, color, x, state.y);
        state.stream.showText(text);
        state.stream.endText();
        state.y -= spacingAfter;
        return state;
    }

    private PdfPageState drawSectionHeader(PDDocument document, PdfPageState state, PDFont font, String title, float fontSize) throws IOException {
        state = ensurePageSpace(document, state, 32f);
        float x = 42f;
        float y = state.y - 18f;
        float width = state.page.getMediaBox().getWidth() - 84f;
        state.stream.setNonStrokingColor(new Color(242, 246, 252));
        state.stream.addRect(x, y, width, 20f);
        state.stream.fill();
        beginText(state.stream, font, fontSize, new Color(48, 49, 51), x + 10f, state.y - 4f);
        state.stream.showText(title);
        state.stream.endText();
        state.y -= 28f;
        return state;
    }

    private PdfPageState drawTaskHeader(PDDocument document, PdfPageState state, PDFont font, String text, float fontSize) throws IOException {
        state = ensurePageSpace(document, state, 26f);
        float x = 42f;
        float y = state.y - 16f;
        float width = state.page.getMediaBox().getWidth() - 84f;
        state.stream.setNonStrokingColor(new Color(250, 250, 250));
        state.stream.addRect(x, y, width, 18f);
        state.stream.fill();
        beginText(state.stream, font, fontSize, new Color(64, 64, 64), x + 8f, state.y - 3f);
        state.stream.showText(text);
        state.stream.endText();
        state.y -= 24f;
        return state;
    }

    private PdfPageState drawSeparator(PDDocument document, PdfPageState state, Color color) throws IOException {
        state = ensurePageSpace(document, state, 12f);
        state.stream.setStrokingColor(color);
        state.stream.moveTo(42f, state.y - 3f);
        state.stream.lineTo(state.page.getMediaBox().getWidth() - 42f, state.y - 3f);
        state.stream.stroke();
        state.y -= 10f;
        return state;
    }

    private PdfPageState writeWrappedText(PDDocument document, PdfPageState state, PDFont font, String text, float fontSize, float indent, Color color, float leading) throws IOException {
        float maxWidth = state.page.getMediaBox().getWidth() - 84f - indent;
        List<String> wrappedLines = wrapText(displayValue(text), font, fontSize, maxWidth);
        state = ensurePageSpace(document, state, wrappedLines.size() * leading + 4f);
        for (String wrappedLine : wrappedLines) {
            beginText(state.stream, font, fontSize, color, 42f + indent, state.y);
            if (!wrappedLine.isEmpty()) {
                state.stream.showText(wrappedLine);
            }
            state.stream.endText();
            state.y -= leading;
        }
        return state;
    }

    private void beginText(PDPageContentStream stream, PDFont font, float fontSize, Color color, float x, float y) throws IOException {
        stream.beginText();
        stream.setFont(font, fontSize);
        stream.setNonStrokingColor(color);
        stream.newLineAtOffset(x, y);
    }

    private PDFont loadReportFont(PDDocument document) throws IOException {
        List<String> candidates = Arrays.asList(
                "C:/Windows/Fonts/simhei.ttf",
                "C:/Windows/Fonts/msyh.ttf",
                "C:/Windows/Fonts/simkai.ttf",
                "C:/Windows/Fonts/simfang.ttf",
                "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc",
                "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
        );
        for (String path : candidates) {
            File fontFile = new File(path);
            if (fontFile.exists() && fontFile.isFile()) {
                try {
                    return PDType0Font.load(document, fontFile);
                } catch (IOException ignored) {
                    // continue trying the next available system font
                }
            }
        }
        throw new IllegalStateException("未找到可用的报告字体，请在服务器安装中文字体后重试");
    }

    private List<String> wrapText(String text, PDFont font, float fontSize, float maxWidth) throws IOException {
        List<String> lines = new ArrayList<>();
        String source = nullToEmpty(text);
        if (source.isEmpty()) {
            lines.add("");
            return lines;
        }

        StringBuilder currentLine = new StringBuilder();
        for (char ch : source.toCharArray()) {
            String candidate = currentLine.toString() + ch;
            float candidateWidth = font.getStringWidth(candidate) / 1000 * fontSize;
            if (candidateWidth > maxWidth && currentLine.length() > 0) {
                lines.add(currentLine.toString());
                currentLine.setLength(0);
                if (!Character.isWhitespace(ch)) {
                    currentLine.append(ch);
                }
            } else {
                currentLine.append(ch);
            }
        }
        if (currentLine.length() > 0 || lines.isEmpty()) {
            lines.add(currentLine.toString());
        }
        return lines;
    }

    private boolean isSectionTitle(String text) {
        return text.startsWith("【") && text.endsWith("】");
    }

    private boolean isTaskHeader(String text) {
        return text.matches("\\d+\\. .*\\[.*\\]");
    }

    private boolean isSubsectionTitle(String text) {
        return text.startsWith("  ") && !text.startsWith("    ") && text.endsWith("：");
    }

    private int detectIndentLevel(String text) {
        int count = 0;
        while (count < text.length() && text.charAt(count) == ' ') {
            count++;
        }
        return count;
    }

    private String trimLeadingSpaces(String text) {
        return text.replaceFirst("^\\s+", "");
    }

    private static class PdfPageState {
        private final PDPage page;
        private final PDPageContentStream stream;
        private float y;

        private PdfPageState(PDPage page, PDPageContentStream stream, float y) {
            this.page = page;
            this.stream = stream;
            this.y = y;
        }
    }

    private Map<String, Object> resolveOriginInfoForReport(PlantPlan plan, Map<String, Object> sections) {
        Map<String, Object> originInfo = toMap(sections.get("originInfo"));
        if (!originInfo.isEmpty()) {
            return originInfo;
        }
        return plan.getPlot() == null ? new HashMap<>() : toMap(plan.getPlot());
    }

    private void addSectionTitle(List<String> lines, String title) {
        lines.add("【" + title + "】");
    }

    private void addField(List<String> lines, String label, Object value) {
        lines.add(label + "：" + displayValue(value));
    }

    private void addIndentedField(List<String> lines, String label, Object value) {
        lines.add("  " + label + "：" + displayValue(value));
    }

    private void addListSection(List<String> lines, String title, List<String> contentLines) {
        lines.add("  " + title + "：");
        if (contentLines.isEmpty()) {
            lines.add("    暂无记录");
            return;
        }
        for (String line : contentLines) {
            lines.add("    " + displayValue(line));
        }
    }

    private List<String> buildExecutionLines(List<Map<String, Object>> executions) {
        List<String> lines = new ArrayList<>();
        if (executions.isEmpty()) {
            lines.add("暂无执行反馈");
            return lines;
        }
        for (int i = 0; i < executions.size(); i++) {
            Map<String, Object> execution = toMap(executions.get(i));
            lines.add((i + 1) + ". 签到时间：" + formatDateTime(execution.get("signinTime"))
                    + "；开始时间：" + formatDateTime(execution.get("startTime"))
                    + "；结束时间：" + formatDateTime(execution.get("endTime"))
                    + "；天气：" + displayValue(execution.get("weather"))
                    + "；执行内容：" + displayValue(execution.get("content")));
        }
        return lines;
    }

    private List<String> buildInspectionLines(List<Map<String, Object>> inspections) {
        List<String> lines = new ArrayList<>();
        if (inspections.isEmpty()) {
            lines.add("暂无验收记录");
            return lines;
        }
        for (int i = 0; i < inspections.size(); i++) {
            Map<String, Object> inspection = toMap(inspections.get(i));
            lines.add((i + 1) + ". 验收人：" + displayValue(inspection.get("inspectorName"))
                    + "；评分：" + displayValue(inspection.get("score"))
                    + "；结果：" + inspectionStatusLabel(inspection.get("status"))
                    + "；验收时间：" + formatDateTime(inspection.get("inspectionTime"))
                    + "；意见：" + displayValue(inspection.get("inspectionOpinion")));
        }
        return lines;
    }

    private List<String> buildAnomalyLines(List<Map<String, Object>> anomalies) {
        List<String> lines = new ArrayList<>();
        if (anomalies.isEmpty()) {
            lines.add("暂无异常记录");
            return lines;
        }
        for (int i = 0; i < anomalies.size(); i++) {
            Map<String, Object> anomaly = toMap(anomalies.get(i));
            lines.add((i + 1) + ". 异常类型：" + displayValue(anomaly.get("type"))
                    + "；上报人：" + displayValue(anomaly.get("reporterName"))
                    + "；状态：" + anomalyStatusLabel(objectToString(anomaly.get("status")))
                    + "；上报时间：" + formatDateTime(anomaly.get("createTime"))
                    + "；描述：" + displayValue(anomaly.get("content")));
        }
        return lines;
    }

    private List<String> buildTaskAttachmentLines(Map<String, Object> attachments) {
        List<String> lines = new ArrayList<>();
        lines.add("任务附件：" + joinFileNames(toMapList(attachments.get("task"))));
        lines.add("执行附件：" + joinFileNames(toMapList(attachments.get("execution"))));
        lines.add("验收附件：" + joinFileNames(toMapList(attachments.get("inspection"))));
        lines.add("异常附件：" + joinFileNames(toMapList(attachments.get("anomaly"))));
        return lines;
    }

    private List<String> buildInputAttachmentLines(List<Map<String, Object>> attachments) {
        List<String> lines = new ArrayList<>();
        if (attachments.isEmpty()) {
            lines.add("暂无附件");
            return lines;
        }
        for (int i = 0; i < attachments.size(); i++) {
            Map<String, Object> item = toMap(attachments.get(i));
            lines.add((i + 1) + ". " + displayValue(firstMeaningful(item.get("catalogName"), "投入品使用记录"))
                    + "；使用时间：" + formatDateTime(item.get("usageTime"))
                    + "；操作人：" + displayValue(item.get("operatorName"))
                    + "；附件：" + joinFileNames(toMapList(item.get("attachments"))));
        }
        return lines;
    }

    private List<String> buildHarvestAttachmentLines(List<Map<String, Object>> attachments) {
        List<String> lines = new ArrayList<>();
        if (attachments.isEmpty()) {
            lines.add("暂无附件");
            return lines;
        }
        for (int i = 0; i < attachments.size(); i++) {
            Map<String, Object> item = toMap(attachments.get(i));
            lines.add((i + 1) + ". 采收日期：" + formatDateTime(item.get("harvestDate"))
                    + "；采收人：" + displayValue(item.get("harvesterName"))
                    + "；附件：" + joinFileNames(toMapList(item.get("attachments"))));
        }
        return lines;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(Object value) {
        if (value == null) {
            return new HashMap<>();
        }
        if (value instanceof Map<?, ?>) {
            return (Map<String, Object>) value;
        }
        return JSON.parseObject(JSON.toJSONString(value), Map.class);
    }

    private List<Map<String, Object>> toMapList(Object value) {
        if (value == null) {
            return new ArrayList<>();
        }
        if (value instanceof List<?>) {
            List<?> list = (List<?>) value;
            List<Map<String, Object>> result = new ArrayList<>();
            for (Object item : list) {
                result.add(toMap(item));
            }
            return result;
        }
        return new ArrayList<>();
    }

    private Object firstMeaningful(Object... values) {
        for (Object value : values) {
            String text = normalizeValue(value);
            if (!text.isEmpty() && !"-".equals(text) && !"暂未采集".equals(text) && !"null".equalsIgnoreCase(text)) {
                return value;
            }
        }
        return null;
    }

    private String formatDateTime(Object value) {
        if (value == null) {
            return "暂未采集";
        }
        String text = objectToString(value).trim();
        if (text.isEmpty()) {
            return "暂未采集";
        }
        return text.replace("T", " ");
    }

    private String formatCoordinate(Object longitude, Object latitude) {
        String lon = normalizeValue(longitude);
        String lat = normalizeValue(latitude);
        if (lon.isEmpty() && lat.isEmpty()) {
            return "暂未采集";
        }
        return (lon.isEmpty() ? "-" : lon) + ", " + (lat.isEmpty() ? "-" : lat);
    }

    private String joinQuantity(Object quantity, Object unit) {
        String quantityText = normalizeValue(quantity);
        if (quantityText.isEmpty()) {
            return "暂未采集";
        }
        String unitText = normalizeValue(unit);
        return unitText.isEmpty() ? quantityText : quantityText + " " + unitText;
    }

    private String joinFileNames(List<Map<String, Object>> files) {
        if (files.isEmpty()) {
            return "暂无附件";
        }
        List<String> names = new ArrayList<>();
        for (Map<String, Object> file : files) {
            String name = extractFileDisplayName(file);
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        return names.isEmpty() ? "暂无附件" : String.join("、", names);
    }

    private String extractFileDisplayName(Object fileValue) {
        Map<String, Object> file = toMap(fileValue);
        String originalName = normalizeValue(file.get("originalName"));
        if (!originalName.isEmpty()) {
            return originalName;
        }
        String fileName = normalizeValue(file.get("fileName"));
        if (!fileName.isEmpty()) {
            return fileName;
        }
        String fileUrl = normalizeValue(file.get("fileUrl"));
        if (fileUrl.isEmpty()) {
            return "暂未生成";
        }
        String[] parts = fileUrl.split("/");
        return parts.length == 0 ? "暂未生成" : parts[parts.length - 1];
    }

    private String displayValue(Object value) {
        String text = normalizeValue(value);
        return text.isEmpty() ? "暂未采集" : text;
    }

    private String normalizeValue(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private String inspectionStatusLabel(Object value) {
        return "0".equals(normalizeValue(value)) ? "通过" : "不通过";
    }

    private String taskStatusLabel(String status) {
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("0", "待领取");
        statusMap.put("1", "执行中");
        statusMap.put("2", "已完成");
        statusMap.put("3", "已逾期");
        statusMap.put("4", "待验证");
        statusMap.put("5", "验收不通过");
        return statusMap.getOrDefault(normalizeValue(status), "未知");
    }

    private String anomalyStatusLabel(String status) {
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("0", "待处理");
        statusMap.put("1", "处理中");
        statusMap.put("2", "已处理");
        return statusMap.getOrDefault(normalizeValue(status), "未知");
    }

    private Map<String, Object> archiveGeneratedFile(File file, String bizType, Long traceId, String bizSubType) {
        Map<String, Object> record = new HashMap<>();
        record.put("fileName", file.getName());
        record.put("originalName", file.getName());
        record.put("filePath", file.getAbsolutePath());
        record.put("fileUrl", "/file/file/download/" + file.getName());
        record.put("fileExt", extensionWithoutDot(file.getName()));
        record.put("fileSize", file.length());
        record.put("contentType", "trace_qrcode".equals(bizType) ? "image/png" : "application/pdf");
        record.put("bizType", bizType);
        record.put("uploadUserName", "system");
        record.put("status", "0");
        record.put("delFlag", "0");

        Result<Map<String, Object>> result = fileRecordClient.archive(record, traceId, bizSubType);
        if (result == null || result.getCode() == null || result.getCode() != 200 || result.getData() == null) {
            throw new IllegalStateException(result == null ? "附件归档失败" : result.getMsg());
        }
        return result.getData();
    }

    private <T> List<T> getResultList(Result<List<T>> result) {
        if (result == null || result.getCode() == null || result.getCode() != 200 || result.getData() == null) {
            return new ArrayList<>();
        }
        return result.getData();
    }

    private List<Map<String, Object>> getMapListData(Result<List<Map<String, Object>>> result) {
        if (result == null || result.getCode() == null || result.getCode() != 200 || result.getData() == null) {
            return new ArrayList<>();
        }
        return result.getData();
    }

    private List<Map<String, Object>> getBizFiles(String bizType, Long bizId) {
        if (bizId == null) {
            return new ArrayList<>();
        }
        return getMapListData(fileRecordClient.listBizFiles(bizType, bizId));
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> asMapList(Object value) {
        if (value instanceof List<?>) {
            return (List<Map<String, Object>>) value;
        }
        return new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object value) {
        if (value instanceof Map<?, ?>) {
            return (Map<String, Object>) value;
        }
        return new HashMap<>();
    }

    private void ensureUploadDir() {
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.valueOf(value.toString());
    }

    private String extensionWithoutDot(String fileName) {
        int index = fileName.lastIndexOf(".");
        return index >= 0 ? fileName.substring(index + 1).toUpperCase() : "";
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String objectToString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private Date parseDate(Object value, Date defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Date) {
            return (Date) value;
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(value.toString().replace("T", " "));
        } catch (Exception ignored) {
            return defaultValue;
        }
    }
}
