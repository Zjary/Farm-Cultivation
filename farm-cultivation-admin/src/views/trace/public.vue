<template>
  <div class="trace-public-page" v-loading="loading">
    <div class="page-shell">
      <el-card shadow="never" class="page-header-card">
        <div class="page-header">
          <div>
            <div class="page-title">农产品溯源详情</div>
            <div class="page-subtitle">扫码后可查看完整溯源信息</div>
          </div>
          <el-tag type="success" effect="light">{{ detailRecord?.traceNo || traceNo || '未获取到溯源码' }}</el-tag>
        </div>
      </el-card>

      <el-empty v-if="!loading && loadFailed" description="未获取到溯源详情，请确认二维码是否有效" />

      <div v-else class="detail-container">
        <el-card v-if="hasProductSection" shadow="never" class="detail-section">
          <template #header>产品基础信息</template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="溯源码">{{ detailProductInfo.traceNo || detailRecord?.traceNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="产品名称">{{ detailProductInfo.productName || detailRecord?.cropName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="计划名称">{{ detailProductInfo.planName || detailPlan.planName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="计划编号">{{ detailProductInfo.planNo || detailPlan.planNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="生产日期">{{ formatTime(detailProductInfo.productionDate || detailRecord?.startTime) }}</el-descriptions-item>
            <el-descriptions-item label="采收日期">{{ formatTime(detailProductInfo.harvestDate || detailRecord?.endTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card v-if="hasOriginSection" shadow="never" class="detail-section">
          <template #header>产地环境信息</template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="地块名称">{{ detailOriginInfo.location || detailOriginInfo.plotName || detailOriginInfo.plotNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="地块编号">{{ detailOriginInfo.plotNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="经纬度">{{ formatCoordinate(detailOriginInfo.longitude, detailOriginInfo.latitude) }}</el-descriptions-item>
            <el-descriptions-item label="备注">{{ detailOriginInfo.remark || '暂未采集' }}</el-descriptions-item>
          </el-descriptions>
          <template v-if="detailPlanAttachments.length">
            <div class="section-subtitle">计划附件</div>
            <div class="file-list">
              <el-button
                v-for="file in detailPlanAttachments"
                :key="file.fileId || file.fileName"
                link
                type="primary"
                @click="downloadFile(file)"
              >
                {{ file.originalName || file.fileName }}
              </el-button>
            </div>
          </template>
        </el-card>

        <el-card v-if="hasSeedSection" shadow="never" class="detail-section">
          <template #header>种子档案信息</template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="种子名称">{{ detailSeedInfo.seedName || detailSeedInfo.cropName || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="品种">{{ detailSeedInfo.varietyName || detailSeedInfo.variety || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="种子批次">{{ detailSeedInfo.seedBatchNo || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="供应商">{{ detailSeedInfo.supplierName || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="来源类型">{{ detailSeedInfo.sourceType || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="采购日期">{{ formatTime(detailSeedInfo.purchaseDate) }}</el-descriptions-item>
            <el-descriptions-item label="合格证号">{{ detailSeedInfo.certificateNo || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="检疫证明">{{ detailSeedInfo.quarantineNo || '暂未采集' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card shadow="never" class="detail-section">
          <template #header>农事操作信息</template>
          <div v-if="detailTaskDetails.length" class="task-detail-list">
            <el-card v-for="(item, index) in detailTaskDetails" :key="item.task?.taskId || index" shadow="never" class="nested-card">
              <template #header>
                <div class="nested-header">
                  <span>{{ item.task?.taskName || '未命名任务' }}</span>
                  <el-tag>{{ taskStatusLabel(item.task?.status) }}</el-tag>
                </div>
              </template>
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="任务编号">{{ item.task?.taskNo || '-' }}</el-descriptions-item>
                <el-descriptions-item label="任务类型">{{ item.task?.taskType || '-' }}</el-descriptions-item>
                <el-descriptions-item label="执行人">{{ item.task?.executorName || '暂未采集' }}</el-descriptions-item>
                <el-descriptions-item label="截止时间">{{ formatTime(item.task?.deadline) }}</el-descriptions-item>
                <el-descriptions-item label="质量标准" :span="2">{{ item.task?.qualityStandard || '暂未采集' }}</el-descriptions-item>
              </el-descriptions>

              <div class="section-subtitle">执行反馈</div>
              <el-table v-if="toArray(item.executions).length" :data="toArray(item.executions)" border size="small">
                <el-table-column prop="signinTime" label="签到时间" min-width="160" align="center" />
                <el-table-column prop="startTime" label="开始时间" min-width="160" align="center" />
                <el-table-column prop="endTime" label="结束时间" min-width="160" align="center" />
                <el-table-column prop="weather" label="天气" min-width="100" align="center" />
                <el-table-column prop="content" label="执行内容" min-width="220" show-overflow-tooltip />
              </el-table>
              <div v-else class="placeholder-block">暂无执行反馈</div>

              <div class="section-subtitle">验收记录</div>
              <el-table v-if="toArray(item.inspections).length" :data="toArray(item.inspections)" border size="small">
                <el-table-column prop="inspectorName" label="验收人" min-width="120" align="center" />
                <el-table-column prop="score" label="评分" width="90" align="center" />
                <el-table-column prop="status" label="结果" width="100" align="center">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
                      {{ scope.row.status === '0' ? '通过' : '不通过' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="inspectionTime" label="验收时间" min-width="160" align="center" />
                <el-table-column prop="inspectionOpinion" label="意见" min-width="220" show-overflow-tooltip />
              </el-table>
              <div v-else class="placeholder-block">暂无验收记录</div>

              <div class="section-subtitle">异常记录</div>
              <el-table v-if="toArray(item.anomalies).length" :data="toArray(item.anomalies)" border size="small">
                <el-table-column prop="type" label="异常类型" min-width="120" align="center" />
                <el-table-column prop="reporterName" label="上报人" min-width="120" align="center" />
                <el-table-column prop="status" label="状态" width="120" align="center">
                  <template #default="scope">
                    {{ anomalyStatusLabel(scope.row.status) }}
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="上报时间" min-width="160" align="center" />
                <el-table-column prop="content" label="描述" min-width="220" show-overflow-tooltip />
              </el-table>
              <div v-else class="placeholder-block">暂无异常记录</div>

              <div class="section-subtitle">任务相关附件</div>
              <div v-if="taskAttachmentGroups(item.attachments).length" class="attachment-groups">
                <div v-for="group in taskAttachmentGroups(item.attachments)" :key="group.key" class="attachment-group">
                  <div class="attachment-group-title">{{ group.label }}</div>
                  <div class="file-list">
                    <el-button
                      v-for="file in group.files"
                      :key="file.fileId || file.fileName"
                      link
                      type="primary"
                      @click="downloadFile(file)"
                    >
                      {{ file.originalName || file.fileName }}
                    </el-button>
                  </div>
                </div>
              </div>
              <div v-else class="placeholder-block">暂无附件</div>
            </el-card>
          </div>
          <el-empty v-else description="暂无农事操作记录" />
        </el-card>

        <el-card v-if="hasInputSection" shadow="never" class="detail-section">
          <template #header>投入品使用记录</template>
          <el-table v-if="detailInputUsages.length" :data="detailInputUsages" border>
            <el-table-column prop="catalogName" label="投入品名称" min-width="160" align="center" />
            <el-table-column prop="usageQuantity" label="用量" min-width="120" align="center" />
            <el-table-column prop="unit" label="单位" width="100" align="center" />
            <el-table-column prop="usageTime" label="使用时间" min-width="160" align="center" />
            <el-table-column prop="operatorName" label="操作人" min-width="120" align="center" />
            <el-table-column prop="taskId" label="关联任务" width="100" align="center" />
          </el-table>

          <template v-if="detailInputUsageAttachments.length">
            <div class="section-subtitle">投入品附件</div>
            <div class="input-attachment-list">
              <el-card
                v-for="item in detailInputUsageAttachments"
                :key="item.usageId"
                shadow="never"
                class="nested-card"
              >
                <div class="attachment-summary">
                  <span>{{ item.catalogName || '投入品使用记录' }}</span>
                  <span class="summary-text">使用时间：{{ formatTime(item.usageTime) }}</span>
                  <span class="summary-text">操作人：{{ item.operatorName || '暂未采集' }}</span>
                </div>
                <div v-if="toArray(item.attachments).length" class="file-list">
                  <el-button
                    v-for="file in toArray(item.attachments)"
                    :key="file.fileId || file.fileName"
                    link
                    type="primary"
                    @click="downloadFile(file)"
                  >
                    {{ file.originalName || file.fileName }}
                  </el-button>
                </div>
                <div v-else class="placeholder-block">暂无附件</div>
              </el-card>
            </div>
          </template>
        </el-card>

        <el-card v-if="hasHarvestSection" shadow="never" class="detail-section">
          <template #header>采收信息</template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="采收日期">{{ formatTime(detailHarvestInfo.harvestDate) }}</el-descriptions-item>
            <el-descriptions-item label="采收人">{{ detailHarvestInfo.harvesterName || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="采收数量">{{ harvestQuantityLabel(detailHarvestInfo) }}</el-descriptions-item>
            <el-descriptions-item label="采收批次">{{ detailHarvestInfo.batchNo || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="质量状态">{{ detailHarvestInfo.qualityStatus || '暂未采集' }}</el-descriptions-item>
            <el-descriptions-item label="关联种子批次">{{ detailHarvestInfo.seedBatchNo || detailSeedInfo.seedBatchNo || '暂未采集' }}</el-descriptions-item>
          </el-descriptions>
          <template v-if="detailHarvestAttachments.length">
            <div class="section-subtitle">采收图片</div>
            <div class="file-list">
              <el-button
                v-for="file in detailHarvestAttachments"
                :key="file.fileId || file.fileName"
                link
                type="primary"
                @click="downloadFile(file)"
              >
                {{ file.originalName || file.fileName }}
              </el-button>
            </div>
          </template>
        </el-card>

        <el-card shadow="never" class="detail-section">
          <template #header>质量与相关附件</template>
          <el-alert
            title="质量信息优先展示验收记录、异常记录和已归档附件，暂未采集的标准字段不做伪造。"
            type="info"
            :closable="false"
            show-icon
          />
          <div v-if="relatedAttachmentGroups.length" class="attachment-groups quality-groups">
            <div v-for="group in relatedAttachmentGroups" :key="group.key" class="attachment-group">
              <div class="attachment-group-title">{{ group.label }}</div>
              <div class="file-list">
                <el-button
                  v-for="file in group.files"
                  :key="file.fileId || file.fileName"
                  link
                  type="primary"
                  @click="downloadFile(file)"
                >
                  {{ file.originalName || file.fileName }}
                </el-button>
              </div>
            </div>
          </div>
          <div v-else class="placeholder-block quality-placeholder">暂无相关附件</div>
        </el-card>

        <el-card shadow="never" class="detail-section">
          <template #header>溯源产物</template>
          <div class="trace-output">
            <el-button
              type="primary"
              :disabled="!detailTraceFiles.report"
              @click="downloadFile(detailTraceFiles.report)"
            >
              下载溯源报告
            </el-button>
            <el-button
              type="success"
              :disabled="!detailTraceFiles.qrcode"
              @click="downloadFile(detailTraceFiles.qrcode)"
            >
              下载二维码
            </el-button>
            <span class="summary-text">记录生成时间：{{ formatTime(detailRecord?.createTime) }}</span>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getTraceDetail } from '@/api/trace'
import { getPlan, listHarvest } from '@/api/plant'
import { listUsageRecord } from '@/api/input'
import { listAnomaly, listExecution, listInspection, listTask } from '@/api/task'
import { getFileDownloadUrl, listBizFiles } from '@/api/file'

const route = useRoute()
const loading = ref(false)
const loadFailed = ref(false)
const traceNo = computed(() => String(route.query.traceNo || '').trim())
const detailRecord = ref<any | null>(null)
const detailTraceData = ref<Record<string, any>>({})

const toArray = (value: any) => Array.isArray(value) ? value : []

const buildLegacySections = (traceData: Record<string, any>) => {
  const planting = traceData?.planting || {}
  const harvest = traceData?.harvest || {}
  const hasLegacyData = Boolean(
    Object.keys(planting).length ||
    Object.keys(harvest).length ||
    toArray(traceData?.fertilizing).length ||
    toArray(traceData?.irrigation).length ||
    toArray(traceData?.weeding).length ||
    toArray(traceData?.pesticide).length
  )
  if (!hasLegacyData) {
    return {}
  }
  return {
    productInfo: {
      traceNo: detailRecord.value?.traceNo || '',
      productName: detailRecord.value?.cropName || '',
      planName: detailRecord.value?.planName || '',
      planNo: detailRecord.value?.planNo || '',
      productionDate: detailRecord.value?.startTime || '',
      harvestDate: detailRecord.value?.endTime || ''
    },
    seedInfo: traceData?.seedInfo || {},
    originInfo: traceData?.originInfo || traceData?.plan?.plot || {},
    harvestProcessInfo: traceData?.harvestInfo || {}
  }
}

const legacyTaskTypeMap: Record<string, string> = {
  planting: '播种',
  fertilizing: '施肥',
  irrigation: '灌溉',
  weeding: '除草',
  pesticide: '喷药',
  harvest: '采收'
}

const buildLegacyTaskDetails = (traceData: Record<string, any>) => {
  const groups = [
    { key: 'planting', items: traceData?.planting ? [traceData.planting] : [] },
    { key: 'fertilizing', items: toArray(traceData?.fertilizing) },
    { key: 'irrigation', items: toArray(traceData?.irrigation) },
    { key: 'weeding', items: toArray(traceData?.weeding) },
    { key: 'pesticide', items: toArray(traceData?.pesticide) },
    { key: 'harvest', items: traceData?.harvest ? [traceData.harvest] : [] }
  ]

  return groups.flatMap(group => group.items.map((item: any, index: number) => ({
    task: {
      taskName: `${legacyTaskTypeMap[group.key]}记录${group.items.length > 1 ? index + 1 : ''}`,
      taskType: legacyTaskTypeMap[group.key],
      executorName: item?.executor || '',
      deadline: item?.time || '',
      qualityStandard: item?.quantity || item?.yield || item?.water || item?.area || ''
    },
    executions: [{
      startTime: item?.time || '',
      endTime: item?.time || '',
      content: [
        item?.seed ? `种子：${item.seed}` : '',
        item?.fertilizer ? `投入品：${item.fertilizer}` : '',
        item?.pesticide ? `投入品：${item.pesticide}` : '',
        item?.quantity ? `数量：${item.quantity}` : '',
        item?.yield ? `产量：${item.yield}` : '',
        item?.water ? `用水：${item.water}` : '',
        item?.area ? `面积：${item.area}` : ''
      ].filter(Boolean).join('；')
    }],
    inspections: [],
    anomalies: [],
    attachments: {}
  })))
}

const parseTraceData = (traceData: string) => {
  try {
    return traceData ? JSON.parse(traceData) : {}
  } catch {
    return {}
  }
}

const hydrateTraceDetail = async (detail: any) => {
  const planId = Number(detail?.planId)
  const traceId = Number(detail?.traceId)
  if (!planId) return

  try {
    const [
      planResult,
      taskList,
      usagePage,
      harvestPage,
      planFiles,
      tracePdfFiles,
      traceQrFiles
    ] = await Promise.all([
      getPlan(planId).catch(() => null),
      listTask({ planId }).catch(() => []),
      listUsageRecord({ planId, pageNum: 1, pageSize: 500 }).catch(() => ({ rows: [] })),
      listHarvest({ planId, status: '1', pageNum: 1, pageSize: 100 }).catch(() => ({ rows: [] })),
      listBizFiles({ bizType: 'plant_plan', bizId: planId }).catch(() => []),
      traceId ? listBizFiles({ bizType: 'trace_pdf', bizId: traceId }).catch(() => []) : Promise.resolve([]),
      traceId ? listBizFiles({ bizType: 'trace_qrcode', bizId: traceId }).catch(() => []) : Promise.resolve([])
    ])

    const plan: any = planResult || null
    const tasks = Array.isArray(taskList) ? taskList : []
    const inputUsages = Array.isArray(usagePage?.rows) ? usagePage.rows : []
    const harvestRecords = Array.isArray(harvestPage?.rows) ? harvestPage.rows : []

    const taskDetails = await Promise.all(tasks.map(async (task: any) => {
      const taskId = Number(task?.taskId)
      const [executions, inspections, anomalies, taskFiles, executionFiles, inspectionFiles, anomalyFiles] = await Promise.all([
        listExecution({ taskId }).catch(() => []),
        listInspection({ taskId }).catch(() => []),
        listAnomaly({ taskId }).catch(() => []),
        listBizFiles({ bizType: 'task_info', bizId: taskId }).catch(() => []),
        listBizFiles({ bizType: 'task_execution_image', bizId: taskId }).catch(() => []),
        listBizFiles({ bizType: 'task_acceptance_attachment', bizId: taskId }).catch(() => []),
        listBizFiles({ bizType: 'task_anomaly_attachment', bizId: taskId }).catch(() => [])
      ])
      return {
        task,
        executions: toArray(executions),
        inspections: toArray(inspections),
        anomalies: toArray(anomalies),
        attachments: {
          task: toArray(taskFiles),
          execution: toArray(executionFiles),
          inspection: toArray(inspectionFiles),
          anomaly: toArray(anomalyFiles)
        }
      }
    }))

    const inputUsageAttachments = await Promise.all(inputUsages.map(async (usage: any) => ({
      usageId: usage?.usageId,
      catalogName: usage?.catalogName,
      usageTime: usage?.usageTime,
      operatorName: usage?.operatorName,
      attachments: toArray(await listBizFiles({ bizType: 'input_usage', bizId: usage?.usageId }).catch(() => []))
    })))

    const harvestAttachments = await Promise.all(harvestRecords.map(async (harvest: any) => ({
      ...harvest,
      attachments: toArray(await listBizFiles({ bizType: 'harvest_image', bizId: harvest?.harvestId }).catch(() => []))
    })))

    const relatedAttachments = {
      plan: toArray(planFiles),
      task: taskDetails.flatMap((item: any) => toArray(item.attachments?.task)),
      execution: taskDetails.flatMap((item: any) => toArray(item.attachments?.execution)),
      inspection: taskDetails.flatMap((item: any) => toArray(item.attachments?.inspection)),
      anomaly: taskDetails.flatMap((item: any) => toArray(item.attachments?.anomaly)),
      inputUsage: inputUsageAttachments.flatMap((item: any) => toArray(item.attachments)),
      harvestRecord: (await Promise.all(harvestRecords.map((harvest: any) =>
        listBizFiles({ bizType: 'harvest_record', bizId: harvest?.harvestId }).catch(() => [])
      ))).flatMap((item: any) => toArray(item)),
      harvest: harvestAttachments.flatMap((item: any) => toArray(item.attachments))
    }

    const latestHarvest = harvestRecords[0] || {}
    const nextTraceData: any = {
      ...detailTraceData.value,
      plan: plan || detailTraceData.value.plan || {},
      planAttachments: toArray(planFiles),
      tasks,
      taskDetails,
      inputUsages,
      inputUsageAttachments,
      harvestRecords,
      harvestInfo: latestHarvest,
      harvestAttachments,
      relatedAttachments,
      traceFiles: {
        ...detailTraceData.value.traceFiles,
        report: toArray(tracePdfFiles)[0] || detailTraceData.value?.traceFiles?.report,
        qrcode: toArray(traceQrFiles)[0] || detailTraceData.value?.traceFiles?.qrcode
      }
    }

    nextTraceData.standardSections = {
      ...(detailTraceData.value.standardSections || {}),
      productInfo: {
        ...(detailTraceData.value.standardSections?.productInfo || {}),
        traceNo: detail?.traceNo || detailTraceData.value.standardSections?.productInfo?.traceNo || '',
        productName: detail?.cropName || plan?.crop?.cropName || plan?.planName || '',
        planName: plan?.planName || detailTraceData.value.standardSections?.productInfo?.planName || '',
        planNo: plan?.planNo || detailTraceData.value.standardSections?.productInfo?.planNo || '',
        productionDate: plan?.startTime || detail?.startTime || '',
        harvestDate: latestHarvest?.harvestDate || detail?.endTime || ''
      },
      originInfo: plan?.plot || detailTraceData.value.standardSections?.originInfo || {},
      seedInfo: plan?.seedCrop ? {
        cropId: plan.seedCrop.cropId,
        seedName: plan.seedCrop.cropName,
        varietyName: plan.seedCrop.variety,
        seedBatchNo: plan.seedCrop.seedBatchNo,
        supplierName: plan.seedCrop.supplierName,
        sourceType: plan.seedCrop.sourceType,
        purchaseDate: plan.seedCrop.purchaseDate,
        purchaseQuantity: plan.seedCrop.purchaseQuantity,
        unit: plan.seedCrop.unit,
        certificateNo: plan.seedCrop.certificateNo,
        quarantineNo: plan.seedCrop.quarantineNo
      } : (detailTraceData.value.standardSections?.seedInfo || detailTraceData.value.seedInfo || {}),
      harvestProcessInfo: Object.keys(latestHarvest).length ? latestHarvest : (detailTraceData.value.standardSections?.harvestProcessInfo || detailTraceData.value.harvestInfo || {})
    }

    detailTraceData.value = nextTraceData
  } catch {
    // keep existing parsed trace data when live hydrate fails
  }
}

const detailSections = computed(() => {
  const sections = detailTraceData.value.standardSections
  if (sections && typeof sections === 'object' && Object.keys(sections).length) {
    return sections
  }
  return buildLegacySections(detailTraceData.value)
})
const detailPlan = computed(() => detailTraceData.value.plan || {})
const detailProductInfo = computed(() => detailSections.value.productInfo || {})
const detailSeedInfo = computed(() => {
  const seed = detailSections.value.seedInfo || detailTraceData.value.seedInfo
  return seed && typeof seed === 'object' ? seed : {}
})
const detailOriginInfo = computed(() => {
  const origin = detailSections.value.originInfo
  if (origin && typeof origin === 'object' && Object.keys(origin).length) {
    return origin
  }
  const plan = detailPlan.value
  return {
    plotName: plan?.plotName || plan?.plot?.plotName || plan?.plot?.location || '',
    plotNo: plan?.plot?.plotNo || '',
    longitude: plan?.plot?.longitude || '',
    latitude: plan?.plot?.latitude || '',
    remark: plan?.plot?.remark || ''
  }
})
const detailPlanAttachments = computed(() => toArray(detailTraceData.value.planAttachments))
const detailTaskDetails = computed(() => {
  const taskDetails = toArray(detailTraceData.value.taskDetails)
  if (taskDetails.length) return taskDetails
  const tasks = toArray(detailTraceData.value.tasks).map((task: any) => ({
    task,
    executions: [],
    inspections: [],
    anomalies: [],
    attachments: {}
  }))
  if (tasks.length) return tasks
  return buildLegacyTaskDetails(detailTraceData.value)
})
const detailInputUsages = computed(() => toArray(detailTraceData.value.inputUsages))
const detailInputUsageAttachments = computed(() => toArray(detailTraceData.value.inputUsageAttachments))
const detailHarvestInfo = computed(() => {
  const harvest = detailSections.value.harvestProcessInfo || detailTraceData.value.harvestInfo
  return harvest && typeof harvest === 'object' ? harvest : {}
})
const detailRelatedAttachments = computed(() => detailTraceData.value.relatedAttachments || {})
const detailHarvestAttachments = computed(() => toArray(detailRelatedAttachments.value.harvest))
const detailTraceFiles = computed(() => detailTraceData.value.traceFiles || {})

const hasMeaningfulValue = (value: any) => {
  if (value == null) return false
  if (typeof value === 'number') return true
  const text = String(value).trim()
  return text !== '' && text !== '-' && text !== '暂未采集'
}
const hasMeaningfulUsageRow = (item: any) => Boolean(
  hasMeaningfulValue(item?.catalogName) ||
  hasMeaningfulValue(item?.usageQuantity) ||
  hasMeaningfulValue(item?.unit) ||
  hasMeaningfulValue(item?.usageTime) ||
  hasMeaningfulValue(item?.operatorName) ||
  hasMeaningfulValue(item?.taskId)
)
const countNestedAttachmentFiles = (items: any[]) => toArray(items).reduce((count: number, item: any) => count + toArray(item?.attachments).length, 0)

const hasProductSection = computed(() => Boolean(
  hasMeaningfulValue(detailProductInfo.value?.traceNo || detailRecord.value?.traceNo) ||
  hasMeaningfulValue(detailProductInfo.value?.productName || detailRecord.value?.cropName) ||
  hasMeaningfulValue(detailProductInfo.value?.planName || detailPlan.value?.planName) ||
  hasMeaningfulValue(detailProductInfo.value?.planNo || detailPlan.value?.planNo) ||
  hasMeaningfulValue(detailProductInfo.value?.productionDate || detailRecord.value?.startTime) ||
  hasMeaningfulValue(detailProductInfo.value?.harvestDate || detailRecord.value?.endTime)
))
const hasSeedSection = computed(() => Boolean(
  hasMeaningfulValue(detailSeedInfo.value?.seedName || detailSeedInfo.value?.cropName) ||
  hasMeaningfulValue(detailSeedInfo.value?.varietyName || detailSeedInfo.value?.variety) ||
  hasMeaningfulValue(detailSeedInfo.value?.seedBatchNo) ||
  hasMeaningfulValue(detailSeedInfo.value?.supplierName) ||
  hasMeaningfulValue(detailSeedInfo.value?.sourceType) ||
  hasMeaningfulValue(detailSeedInfo.value?.purchaseDate) ||
  hasMeaningfulValue(detailSeedInfo.value?.certificateNo) ||
  hasMeaningfulValue(detailSeedInfo.value?.quarantineNo)
))
const hasOriginSection = computed(() => Boolean(
  detailOriginInfo.value?.location ||
  detailOriginInfo.value?.plotName ||
  detailOriginInfo.value?.plotNo ||
  detailOriginInfo.value?.longitude ||
  detailOriginInfo.value?.latitude ||
  detailOriginInfo.value?.remark ||
  detailPlanAttachments.value.length
))
const hasInputSection = computed(() => detailInputUsages.value.some(hasMeaningfulUsageRow) || countNestedAttachmentFiles(detailInputUsageAttachments.value) > 0)
const hasHarvestSection = computed(() => Boolean(
  detailHarvestInfo.value?.harvestDate ||
  detailHarvestInfo.value?.harvesterName ||
  detailHarvestInfo.value?.harvestQuantity != null ||
  detailHarvestInfo.value?.batchNo ||
  detailHarvestInfo.value?.qualityStatus ||
  detailHarvestInfo.value?.seedBatchNo ||
  detailHarvestAttachments.value.length
))
const relatedAttachmentGroups = computed(() => ([
  { key: 'plan', label: '计划附件', files: toArray(detailRelatedAttachments.value.plan) },
  { key: 'task', label: '任务附件', files: toArray(detailRelatedAttachments.value.task) },
  { key: 'execution', label: '执行附件', files: toArray(detailRelatedAttachments.value.execution) },
  { key: 'inspection', label: '验收附件', files: toArray(detailRelatedAttachments.value.inspection) },
  { key: 'anomaly', label: '异常附件', files: toArray(detailRelatedAttachments.value.anomaly) },
  { key: 'inputUsage', label: '投入品附件', files: toArray(detailRelatedAttachments.value.inputUsage) },
  { key: 'harvestRecord', label: '采收记录附件', files: toArray(detailRelatedAttachments.value.harvestRecord) },
  { key: 'harvest', label: '采收图片', files: toArray(detailRelatedAttachments.value.harvest) }
]).filter(group => group.files.length))

const taskAttachmentGroups = (attachments: Record<string, any>) => ([
  { key: 'task', label: '任务附件', files: toArray(attachments?.task) },
  { key: 'execution', label: '执行附件', files: toArray(attachments?.execution) },
  { key: 'inspection', label: '验收附件', files: toArray(attachments?.inspection) },
  { key: 'anomaly', label: '异常附件', files: toArray(attachments?.anomaly) }
]).filter(group => group.files.length)

const formatTime = (time: string) => time ? String(time).replace('T', ' ').slice(0, 19) : '暂未采集'
const formatCoordinate = (longitude: any, latitude: any) => {
  if (!longitude && !latitude) return '暂未采集'
  return `${longitude || '-'}, ${latitude || '-'}`
}
const harvestQuantityLabel = (harvest: any) => {
  if (!harvest || harvest.harvestQuantity == null || harvest.harvestQuantity === '') return '暂未采集'
  return `${harvest.harvestQuantity} ${harvest.unit || 'kg'}`
}
const taskStatusLabel = (status: string) => {
  const statusMap: Record<string, string> = {
    '0': '待领取',
    '1': '执行中',
    '2': '已完成',
    '3': '已逾期',
    '4': '待验证',
    '5': '验收不通过'
  }
  return statusMap[String(status)] || '未知'
}
const anomalyStatusLabel = (status: string) => {
  const statusMap: Record<string, string> = {
    '0': '待处理',
    '1': '处理中',
    '2': '已处理'
  }
  return statusMap[String(status)] || '未知'
}

const extractFileName = (file: any) => {
  const url = file?.fileUrl || file?.reportUrl || ''
  if (!url) return file?.fileName || ''
  return String(url).split('/').filter(Boolean).pop() || ''
}
const resolveDownloadUrl = (file: any) => {
  const rawUrl = String(file?.fileUrl || file?.reportUrl || '').trim()
  if (rawUrl) {
    if (/^https?:\/\//i.test(rawUrl)) return rawUrl
    if (rawUrl.startsWith('/')) {
      if (rawUrl.startsWith('/file/download/') || rawUrl.startsWith('/file/file/download/')) {
        const fileName = extractFileName(file)
        return fileName ? getFileDownloadUrl(fileName) : ''
      }
      const baseURL = import.meta.env.VITE_APP_BASE_API || '/api'
      return rawUrl.startsWith('/file/')
        ? `${baseURL.replace(/\/$/, '')}${rawUrl}`
        : rawUrl
    }
  }
  const fileName = extractFileName(file)
  return fileName ? getFileDownloadUrl(fileName) : ''
}
const downloadFile = (file: any) => {
  const downloadUrl = resolveDownloadUrl(file)
  if (!downloadUrl) {
    ElMessage.warning('文件信息不完整，无法下载')
    return
  }
  window.open(downloadUrl)
}

const loadDetail = async () => {
  if (!traceNo.value) {
    loadFailed.value = true
    return
  }
  loading.value = true
  loadFailed.value = false
  try {
    const detail: any = await getTraceDetail(traceNo.value)
    if (!detail) {
      loadFailed.value = true
      return
    }
    detailRecord.value = detail
    detailTraceData.value = parseTraceData(detail.traceData)
    await hydrateTraceDetail(detail)
  } catch {
    loadFailed.value = true
  } finally {
    loading.value = false
  }
}

onMounted(loadDetail)
</script>

<style scoped>
.trace-public-page {
  min-height: 100vh;
  padding: 24px 16px 40px;
  background: #f5f7fa;
}

.page-shell {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header-card {
  margin-bottom: 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.page-subtitle {
  margin-top: 6px;
  color: #909399;
  font-size: 13px;
}

.detail-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-section {
  border: 1px solid #ebeef5;
}

.section-subtitle {
  margin: 16px 0 12px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.task-detail-list,
.input-attachment-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.nested-card {
  background: #fafafa;
}

.nested-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.attachment-groups {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 12px;
}

.quality-groups {
  margin-top: 16px;
}

.attachment-group {
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background: #fff;
}

.attachment-group-title {
  margin-bottom: 10px;
  font-weight: 600;
}

.file-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.attachment-summary,
.trace-output {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.summary-text {
  color: #909399;
  font-size: 13px;
}

.placeholder-block {
  margin-top: 8px;
  padding: 10px 12px;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  color: #909399;
  font-size: 13px;
  background: #fafafa;
}

.quality-placeholder {
  margin-top: 16px;
}

@media (max-width: 768px) {
  .trace-public-page {
    padding: 12px 8px 24px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .page-title {
    font-size: 20px;
  }
}
</style>
