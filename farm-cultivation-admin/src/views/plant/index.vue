<template>
  <div class="card-container">
    <el-card shadow="never">
      <!-- 种植计划管理：支持按计划名称、地块名称、作物种类搜索 -->
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="计划名称">
            <el-input v-model="searchForm.planName" placeholder="请输入计划名称" clearable />
          </el-form-item>
          <el-form-item label="计划状态">
            <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="待启动" value="0" />
              <el-option label="进行中" value="1" />
              <el-option label="已完成" value="2" />
              <el-option label="已中止" value="3" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">制定计划</el-button>
        </div>
      </div>

      <!-- 种植计划表格 -->
      <el-table
        v-loading="loading"
        :data="planList"
        border
        style="width: 100%"
      >
        <el-table-column prop="planCode" label="计划编号" width="120" align="center" />
        <el-table-column prop="planName" label="计划名称" min-width="180" align="center" />
        <el-table-column prop="cropName" label="种植作物" width="120" align="center" />
        <el-table-column prop="plotName" label="地块名称" width="120" align="center" />
        <el-table-column prop="startTime" label="计划开始" width="120" align="center" />
        <el-table-column prop="endTime" label="计划结束" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="success" v-if="scope.row.status === '0'" @click="handleStatusChange(scope.row, '1')">启动</el-button>
            <el-button link type="info" v-if="scope.row.status === '1'" @click="handleStatusChange(scope.row, '2')">完成</el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 制定/修改计划对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="650px"
      append-to-body
    >
      <el-form ref="planFormRef" :model="planForm" :rules="planRules" label-width="100px">
        <el-form-item label="计划名称" prop="planName">
          <el-input v-model="planForm.planName" placeholder="如：2024年春季红富士种植计划" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="选择地块" prop="plotId">
              <el-select v-model="planForm.plotId" placeholder="选择地块" style="width: 100%">
                <el-option label="一号试验田" value="1" />
                <el-option label="南坡果园" value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="种植作物" prop="cropId">
              <el-select v-model="planForm.cropId" placeholder="选择作物" style="width: 100%">
                <el-option label="红富士苹果" value="1" />
                <el-option label="阳光玫瑰葡萄" value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="计划周期" prop="dateRange">
          <el-date-picker
            v-model="planForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="预期产量" prop="expectedYield">
          <el-input v-model="planForm.expectedYield" placeholder="请输入预期产量">
            <template #append>吨</template>
          </el-input>
        </el-form-item>
        <el-form-item label="计划描述" prop="remark">
          <el-input v-model="planForm.remark" type="textarea" placeholder="详细说明种植计划的核心要求、标准等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPlan, delPlan, changePlanStatus } from '@/api/plant'

const loading = ref(false)
const total = ref(0)
const planList = ref<any[]>([])

const searchForm = reactive({
  planName: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const planFormRef = ref()
const planForm = reactive({
  planId: undefined,
  planName: '',
  plotId: '',
  cropId: '',
  dateRange: [],
  expectedYield: '',
  remark: '',
  status: '0'
})

const planRules = {
  planName: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  cropId: [{ required: true, message: '请选择作物', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择计划周期', trigger: 'change' }]
}

const getList = () => {
  loading.value = true
  listPlan({ ...searchForm, ...queryParams }).then((res: any) => {
    planList.value = Array.isArray(res) ? res : []
    total.value = planList.value.length
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const getStatusLabel = (status: string) => {
  const map: any = { '0': '待启动', '1': '进行中', '2': '已完成', '3': '已中止' }
  return map[status] || '未知'
}

const getStatusType = (status: string) => {
  const map: any = { '0': 'info', '1': 'success', '2': 'primary', '3': 'danger' }
  return map[status] || 'info'
}

const handleStatusChange = (row: any, status: string) => {
  const action = status === '1' ? '启动' : '完成'
  ElMessageBox.confirm(`确定要${action}该种植计划吗？`, '系统提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    changePlanStatus(row.planId, status).then(() => {
      ElMessage.success(`${action}成功`)
      getList()
    })
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleAdd = () => {
  dialogTitle.value = '制定种植计划'
  Object.assign(planForm, { planId: undefined, planName: '', plotId: '', cropId: '', dateRange: [], expectedYield: '', remark: '', status: '0' })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '修改种植计划'
  Object.assign(planForm, row, { dateRange: [row.startTime, row.endTime] })
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除计划 "${row.planName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delPlan(row.planId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const submitForm = () => {
  planFormRef.value.validate((valid: boolean) => {
    if (valid) {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      getList()
    }
  })
}

onMounted(() => {
  getList()
})
</script>