<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="类型">
            <el-select v-model="searchForm.cropType" placeholder="全部类型" clearable style="width: 150px">
              <el-option label="普通作物" value="0" />
              <el-option label="种子/种苗" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item label="作物名称">
            <el-input v-model="searchForm.cropName" placeholder="请输入作物名称" clearable />
          </el-form-item>
          <el-form-item label="品种">
            <el-input v-model="searchForm.variety" placeholder="请输入品种" clearable />
          </el-form-item>
          <el-form-item label="种子批次">
            <el-input v-model="searchForm.seedBatchNo" placeholder="请输入种子批次号" clearable />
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
          <el-button type="primary" icon="Plus" v-hasPermi="['base:crop:add']" @click="handleAdd">新增档案</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="cropList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="cropType" label="类型" width="110" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.cropType === '1' ? 'warning' : 'success'">
              {{ scope.row.cropType === '1' ? '种子/种苗' : '普通作物' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cropName" label="作物名称" min-width="120" align="center" />
        <el-table-column prop="variety" label="品种" min-width="120" align="center" />
        <el-table-column prop="seedBatchNo" label="种子批次" min-width="140" align="center" show-overflow-tooltip />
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
            <el-button link type="primary" icon="Edit" v-hasPermi="['base:crop:edit']" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" v-hasPermi="['base:crop:remove']" @click="handleDelete(scope.row)">删除</el-button>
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
        <el-form-item label="类型" prop="cropType">
          <el-radio-group v-model="cropForm.cropType">
            <el-radio value="0">普通作物</el-radio>
            <el-radio value="1">种子/种苗</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="作物名称" prop="cropName">
          <el-input v-model="cropForm.cropName" placeholder="请输入作物名称" />
        </el-form-item>
        <el-form-item label="品种" prop="variety">
          <el-input v-model="cropForm.variety" placeholder="请输入品种" />
        </el-form-item>
        <el-form-item label="生长周期" prop="growthCycle">
          <el-input-number v-model="cropForm.growthCycle" :min="1" style="width: 100%" />
        </el-form-item>
        <template v-if="cropForm.cropType === '1'">
          <el-form-item label="种子批次">
            <el-input v-model="cropForm.seedBatchNo" placeholder="请输入种子批次号" />
          </el-form-item>
          <el-form-item label="供应商">
            <el-input v-model="cropForm.supplierName" placeholder="请输入供应商名称" />
          </el-form-item>
          <el-row>
            <el-col :span="12">
              <el-form-item label="来源类型">
                <el-select v-model="cropForm.sourceType" placeholder="请选择来源" style="width: 100%">
                  <el-option label="采购" value="采购" />
                  <el-option label="自留" value="自留" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="采购日期">
                <el-date-picker v-model="cropForm.purchaseDate" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12">
              <el-form-item label="采购数量">
                <el-input-number v-model="cropForm.purchaseQuantity" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="单位">
                <el-input v-model="cropForm.unit" placeholder="如 kg、袋" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="合格证号">
            <el-input v-model="cropForm.certificateNo" placeholder="请输入合格证号" />
          </el-form-item>
          <el-form-item label="检疫证明">
            <el-input v-model="cropForm.quarantineNo" placeholder="请输入检疫证明编号" />
          </el-form-item>
        </template>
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
  cropType: '',
  cropName: '',
  variety: '',
  seedBatchNo: '',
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
  cropType: '0',
  cropName: '',
  variety: '',
  growthCycle: 90,
  seedBatchNo: '',
  supplierName: '',
  sourceType: '',
  purchaseDate: '',
  purchaseQuantity: undefined,
  unit: '',
  certificateNo: '',
  quarantineNo: '',
  suitableCondition: '',
  technicalPoints: '',
  status: '0',
  remark: ''
})

const cropRules = {
  cropType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  cropName: [{ required: true, message: '请输入作物名称', trigger: 'blur' }],
  variety: [{ required: true, message: '请输入品种', trigger: 'blur' }],
  growthCycle: [{ required: true, message: '请输入生长周期', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listCrop({ ...searchForm, ...queryParams }).then((res: any) => {
    cropList.value = Array.isArray(res.rows) ? res.rows : []
    total.value = Number(res.total || 0)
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
  searchForm.cropType = ''
  searchForm.seedBatchNo = ''
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增档案'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改档案'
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
  queryParams.pageNum = 1
  getList()
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNum = val
  getList()
}

const resetForm = () => {
  Object.assign(cropForm, {
    cropId: undefined,
    cropType: '0',
    cropName: '',
    variety: '',
    growthCycle: 90,
    seedBatchNo: '',
    supplierName: '',
    sourceType: '',
    purchaseDate: '',
    purchaseQuantity: undefined,
    unit: '',
    certificateNo: '',
    quarantineNo: '',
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