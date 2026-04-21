<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="任务名称">
            <el-input v-model="searchForm.taskName" placeholder="请输入任务名称" clearable />
          </el-form-item>
          <el-form-item label="任务类型">
            <el-select v-model="searchForm.taskType" placeholder="全部类型" clearable style="width: 150px">
              <el-option label="播种" value="播种" />
              <el-option label="施肥" value="施肥" />
              <el-option label="除草" value="除草" />
              <el-option label="喷药" value="喷药" />
              <el-option label="收割" value="收割" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">发布任务</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="taskList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="taskName" label="任务名称" min-width="150" align="center" />
        <el-table-column prop="taskType" label="任务类型" width="120" align="center" />
        <el-table-column prop="plotName" label="关联地块" width="150" align="center" />
        <el-table-column prop="executor" label="执行人" width="120" align="center" />
        <el-table-column prop="startTime" label="开始时间" width="160" align="center" />
        <el-table-column prop="endTime" label="结束时间" width="160" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="success" v-if="scope.row.status === '0'" icon="VideoPlay" @click="handleStatusChange(scope.row, '1')">执行</el-button>
            <el-button link type="warning" v-if="scope.row.status === '1'" icon="CircleCheck" @click="handleStatusChange(scope.row, '2')">巡检</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" append-to-body>
      <el-form ref="taskFormRef" :model="taskForm" :rules="taskRules" label-width="100px">
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="taskForm.taskName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="任务类型" prop="taskType">
              <el-select v-model="taskForm.taskType" placeholder="选择类型" style="width: 100%">
                <el-option label="播种" value="播种" />
                <el-option label="施肥" value="施肥" />
                <el-option label="除草" value="除草" />
                <el-option label="喷药" value="喷药" />
                <el-option label="收割" value="收割" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联地块" prop="plotId">
              <el-select v-model="taskForm.plotId" placeholder="选择地块" style="width: 100%">
                <el-option v-for="item in plotOptions" :key="item.plotId" :label="item.plotName" :value="item.plotId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="执行人" prop="executorId">
              <el-select v-model="taskForm.executorId" placeholder="选择执行人" style="width: 100%">
                <el-option v-for="item in userOptions" :key="item.userId" :label="item.nickName" :value="item.userId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联计划" prop="planId">
              <el-select v-model="taskForm.planId" placeholder="选择计划" style="width: 100%">
                <el-option v-for="item in planOptions" :key="item.planId" :label="item.planName" :value="item.planId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="任务周期" prop="dateRange">
          <el-date-picker
            v-model="taskForm.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="任务描述" prop="remark">
          <el-input v-model="taskForm.remark" type="textarea" placeholder="详细说明任务要求" />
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
import { listTask, getTask, addTask, updateTask, delTask } from '@/api/task'
import { listPlot } from '@/api/base'
import { listUser } from '@/api/user'
import { listPlan } from '@/api/plant'

const loading = ref(false)
const total = ref(0)
const taskList = ref<any[]>([])
const plotOptions = ref<any[]>([])
const userOptions = ref<any[]>([])
const planOptions = ref<any[]>([])

const searchForm = reactive({
  taskName: '',
  taskType: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const taskFormRef = ref()

const taskForm = reactive({
  taskId: undefined,
  taskName: '',
  taskType: '',
  plotId: undefined,
  planId: undefined,
  executorId: undefined,
  dateRange: [],
  remark: '',
  status: '0'
})

const taskRules = {
  taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  taskType: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  executorId: [{ required: true, message: '请选择执行人', trigger: 'change' }]
}

// const getList = () => {
//   loading.value = true
//   listTask({ ...searchForm, ...queryParams }).then((res: any) => {
//     taskList.value = res.data || res.rows || []
//     total.value = res.total || taskList.value.length
//     loading.value = false
//   }).catch(() => {
//     loading.value = false
//   })
// }

const getList = () => {
  loading.value = true
  listTask({ ...searchForm, ...queryParams }).then((res: any) => {
    // 直接使用返回的数组
    taskList.value = Array.isArray(res) ? res : []
    total.value = taskList.value.length
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

// const getOptions = () => {
//   listPlot({ pageNum: 1, pageSize: 100 }).then((res: any) => {
//     plotOptions.value = res.data || res.rows || []
//   })
//   listUser({ pageNum: 1, pageSize: 100 }).then((res: any) => {
//     userOptions.value = res.data || res.rows || []
//   })
//   listPlan({ pageNum: 1, pageSize: 100 }).then((res: any) => {
//     planOptions.value = res.data || res.rows || []
//   })
// }

const getOptions = () => {
  listPlot({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    plotOptions.value = Array.isArray(res) ? res : []
  })
  listUser({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    userOptions.value = Array.isArray(res) ? res : []
  })
  listPlan({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    planOptions.value = Array.isArray(res) ? res : []
  })
}

const getStatusLabel = (status: string) => {
  const map: any = { '0': '待执行', '1': '进行中', '2': '已巡检', '3': '已完成', '4': '异常' }
  return map[status] || '未知'
}

const getStatusType = (status: string) => {
  const map: any = { '0': 'info', '1': 'primary', '2': 'warning', '3': 'success', '4': 'danger' }
  return map[status] || 'info'
}

const handleStatusChange = (row: any, status: string) => {
  const action = status === '1' ? '开始执行' : '进行巡检'
  ElMessageBox.confirm(`确定要对任务 "${row.taskName}" ${action}吗？`, '系统提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    updateTask({ ...row, status }).then(() => {
      ElMessage.success(`${action}操作成功`)
      getList()
    })
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.taskName = ''
  searchForm.taskType = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '发布任务'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改任务'
  resetForm()
  getTask(row.taskId).then((res: any) => {
    Object.assign(taskForm, res.data || row)
    if (taskForm.startTime && taskForm.endTime) {
      taskForm.dateRange = [taskForm.startTime, taskForm.endTime]
    }
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(taskForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除任务 "${row.taskName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delTask(row.taskId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
  getList()
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNum = val
  getList()
}

const resetForm = () => {
  Object.assign(taskForm, {
    taskId: undefined,
    taskName: '',
    taskType: '',
    plotId: undefined,
    planId: undefined,
    executorId: undefined,
    dateRange: [],
    remark: '',
    status: '0'
  })
  if (taskFormRef.value) taskFormRef.value.clearValidate()
}

const submitForm = () => {
  taskFormRef.value.validate((valid: boolean) => {
    if (valid) {
      const data = { ...taskForm }
      if (data.dateRange && data.dateRange.length === 2) {
        data.startTime = data.dateRange[0]
        data.endTime = data.dateRange[1]
      }
      if (isEdit.value) {
        updateTask(data).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
        })
      } else {
        addTask(data).then(() => {
          ElMessage.success('发布成功')
          dialogVisible.value = false
          getList()
        })
      }
    }
  })
}

onMounted(() => {
  getList()
  getOptions()
})
</script>
