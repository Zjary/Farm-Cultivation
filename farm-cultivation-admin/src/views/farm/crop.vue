<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="作物名称">
            <el-input v-model="searchForm.cropName" placeholder="请输入作物名称" clearable />
          </el-form-item>
          <el-form-item label="品种">
            <el-input v-model="searchForm.variety" placeholder="请输入品种" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 150px">
              <el-option label="启用" value="0" />
              <el-option label="禁用" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增作物</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="cropList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="cropName" label="作物名称" min-width="120" align="center" />
        <el-table-column prop="variety" label="品种" min-width="120" align="center" />
        <el-table-column prop="growthCycle" label="生长周期(天)" width="120" align="center" />
        <el-table-column prop="suitableCondition" label="适宜条件" min-width="150" align="center" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
              {{ scope.row.status === '0' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" align="center" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" append-to-body>
      <el-form ref="cropFormRef" :model="cropForm" :rules="cropRules" label-width="100px">
        <el-form-item label="作物名称" prop="cropName">
          <el-input v-model="cropForm.cropName" placeholder="请输入作物名称" />
        </el-form-item>
        <el-form-item label="品种" prop="variety">
          <el-input v-model="cropForm.variety" placeholder="请输入品种" />
        </el-form-item>
        <el-form-item label="生长周期" prop="growthCycle">
          <el-input-number v-model="cropForm.growthCycle" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="适宜条件" prop="suitableCondition">
          <el-input v-model="cropForm.suitableCondition" type="textarea" placeholder="请输入适宜条件" />
        </el-form-item>
        <el-form-item label="技术要点" prop="technicalPoints">
          <el-input v-model="cropForm.technicalPoints" type="textarea" :rows="3" placeholder="请输入技术要点" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="cropForm.status">
            <el-radio value="0">启用</el-radio>
            <el-radio value="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="cropForm.remark" type="textarea" placeholder="请输入备注" />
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
import { listCrop, getCrop, addCrop, updateCrop, delCrop } from '@/api/base'

const loading = ref(false)
const total = ref(0)
const cropList = ref<any[]>([])

const searchForm = reactive({
  cropName: '',
  variety: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const cropFormRef = ref()

const cropForm = reactive({
  cropId: undefined,
  cropName: '',
  variety: '',
  growthCycle: 90,
  suitableCondition: '',
  technicalPoints: '',
  status: '0',
  remark: ''
})

const cropRules = {
  cropName: [{ required: true, message: '请输入作物名称', trigger: 'blur' }],
  variety: [{ required: true, message: '请输入品种', trigger: 'blur' }],
  growthCycle: [{ required: true, message: '请输入生长周期', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listCrop({ ...searchForm, ...queryParams }).then((res: any) => {
    cropList.value = Array.isArray(res) ? res : []
    total.value = cropList.value.length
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
  searchForm.cropName = ''
  searchForm.variety = ''
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增作物'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改作物'
  resetForm()
  getCrop(row.cropId).then((res: any) => {
    const cropData = Array.isArray(res) ? (res[0] || {}) : (res || {})
    Object.assign(cropForm, cropData || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(cropForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除作物 "${row.cropName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delCrop(row.cropId).then(() => {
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
  Object.assign(cropForm, {
    cropId: undefined,
    cropName: '',
    variety: '',
    growthCycle: 90,
    suitableCondition: '',
    technicalPoints: '',
    status: '0',
    remark: ''
  })
  if (cropFormRef.value) cropFormRef.value.clearValidate()
}

const submitForm = () => {
  cropFormRef.value.validate((valid: boolean) => {
    if (valid) {
      if (isEdit.value) {
        updateCrop(cropForm).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
        })
      } else {
        addCrop(cropForm).then(() => {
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