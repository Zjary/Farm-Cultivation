<template>
  <div class="card-container">
    <el-card shadow="never">
      <!-- 搜索栏：支持按地块名称、地块编号或负责人进行过滤 -->
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="地块编号">
            <el-input v-model="searchForm.plotNo" placeholder="请输入地块编号" clearable />
          </el-form-item>
          <el-form-item label="位置">
            <el-input v-model="searchForm.location" placeholder="请输入位置" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 150px">
              <el-option label="空闲" value="0" />
              <el-option label="种植中" value="1" />
              <el-option label="休耕" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" v-hasPermi="['base:plot:add']" @click="handleAdd">新增地块</el-button>
          <el-button type="success" icon="Download" @click="handleExport">导出数据</el-button>
        </div>
      </div>

      <!-- 数据表格：展示地块基本信息、面积、土壤类型、当前状态等 -->
      <el-table
        v-loading="loading"
        :data="plotList"
        border
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="plotNo" label="地块编号" width="120" align="center" />
        <el-table-column prop="location" label="位置" min-width="150" align="center" />
        <el-table-column prop="area" label="面积(亩)" width="100" align="center" />
        <el-table-column prop="soilType" label="土壤类型" width="120" align="center" />
        <el-table-column prop="fertilityLevel" label="肥力等级" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '0' ? 'success' : scope.row.status === '1' ? 'warning' : 'info'">
              {{ scope.row.status === '0' ? '空闲' : scope.row.status === '1' ? '种植中' : '休耕' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" v-hasPermi="['base:plot:edit']" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" v-hasPermi="['base:plot:remove']" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件：支持跳转页码和切换每页显示条数 -->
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

    <!-- 新增/修改地块对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      append-to-body
    >
      <el-form ref="plotFormRef" :model="plotForm" :rules="plotRules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="地块编号" prop="plotNo">
              <el-input v-model="plotForm.plotNo" placeholder="请输入地块编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面积(亩)" prop="area">
              <el-input-number v-model="plotForm.area" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="土壤类型" prop="soilType">
              <el-select v-model="plotForm.soilType" placeholder="请选择土壤类型" style="width: 100%">
                <el-option label="黑土" value="黑土" />
                <el-option label="红壤" value="红壤" />
                <el-option label="沙质土" value="沙质土" />
                <el-option label="黏性土" value="黏性土" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="肥力等级" prop="fertilityLevel">
              <el-select v-model="plotForm.fertilityLevel" placeholder="请选择肥力等级" style="width: 100%">
                <el-option label="一级" value="一级" />
                <el-option label="二级" value="二级" />
                <el-option label="三级" value="三级" />
                <el-option label="四级" value="四级" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="位置" prop="location">
              <el-input v-model="plotForm.location" placeholder="请输入位置" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="plotForm.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="空闲" value="0" />
                <el-option label="种植中" value="1" />
                <el-option label="休耕" value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注说明" prop="remark">
          <el-input v-model="plotForm.remark" type="textarea" placeholder="请输入地块相关备注说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancel">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPlot, getPlot, addPlot, updatePlot, delPlot } from '@/api/base'

const loading = ref(false)
const total = ref(0)
const plotList = ref<any[]>([])

const searchForm = reactive({
  plotNo: '',
  location: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const plotFormRef = ref()

const plotForm = reactive({
  plotId: undefined,
  plotNo: '',
  location: '',
  area: 0,
  soilType: '',
  fertilityLevel: '',
  status: '0',
  remark: ''
})

const plotRules = {
  plotNo: [{ required: true, message: '请输入地块编号', trigger: 'blur' }],
  area: [{ required: true, message: '请输入面积', trigger: 'blur' }],
  soilType: [{ required: true, message: '请选择土壤类型', trigger: 'change' }],
  fertilityLevel: [{ required: true, message: '请选择肥力等级', trigger: 'change' }]
}

/**
 * 获取地块列表数据
 */
const getList = () => {
  loading.value = true
  listPlot({ ...searchForm, ...queryParams }).then((res: any) => {
    plotList.value = Array.isArray(res) ? res : []
    total.value = plotList.value.length
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.plotNo = ''
  searchForm.location = ''
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增地块'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改地块'
  resetForm()
  const plotId = row.plotId
  getPlot(plotId).then((res: any) => {
    const plotData = Array.isArray(res) ? (res[0] || {}) : (res || {})
    Object.assign(plotForm, plotData || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(plotForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除地块 "${row.plotName}" 吗？`, '系统提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delPlot(row.plotId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const handleExport = () => {
  ElMessage.info('正在导出地块数据，请稍候...')
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
  getList()
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNum = val
  getList()
}

const cancel = () => {
  dialogVisible.value = false
  resetForm()
}

const resetForm = () => {
  Object.assign(plotForm, {
    plotId: undefined,
    plotNo: '',
    location: '',
    area: 0,
    soilType: '',
    fertilityLevel: '',
    status: '0',
    remark: ''
  })
  if (plotFormRef.value) plotFormRef.value.clearValidate()
}

const submitForm = () => {
  plotFormRef.value.validate((valid: boolean) => {
    if (valid) {
      if (isEdit.value) {
        updatePlot(plotForm).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
        })
      } else {
        addPlot(plotForm).then(() => {
          ElMessage.success('新增成功')
          dialogVisible.value = false
          getList()
        })
      }
    }
  })
}

onMounted(() => {
  getList()
})
</script>