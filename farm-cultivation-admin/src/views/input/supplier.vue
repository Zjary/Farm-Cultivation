<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="供应商名称">
            <el-input v-model="searchForm.supplierName" placeholder="请输入名称" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 120px">
              <el-option label="正常" value="0" />
              <el-option label="禁用" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
            <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增供应商</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="supplierList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="supplierName" label="供应商名称" min-width="150" align="center" />
        <el-table-column prop="contactPerson" label="联系人" width="100" align="center" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" align="center" />
        <el-table-column prop="address" label="地址" min-width="200" align="center" show-overflow-tooltip />
        <el-table-column prop="rating" label="评级" width="100" align="center">
          <template #default="scope">
            <el-rate v-model="scope.row.rating" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
              {{ scope.row.status === '0' ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" :icon="Edit" @click="handleEdit(scope.row)">修改</el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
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
      <el-form ref="supplierFormRef" :model="supplierForm" :rules="supplierRules" label-width="100px">
        <el-form-item label="供应商名称" prop="supplierName">
          <el-input v-model="supplierForm.supplierName" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="supplierForm.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="supplierForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="地址" prop="address">
          <el-input v-model="supplierForm.address" placeholder="请输入地址" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="供应商评级" prop="rating">
              <el-rate v-model="supplierForm.rating" show-score text-color="#ff9900" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="supplierForm.status">
                <el-radio value="0">正常</el-radio>
                <el-radio value="1">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="资质信息" prop="qualification">
          <el-input v-model="supplierForm.qualification" type="textarea" placeholder="请输入资质信息" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="supplierForm.remark" type="textarea" placeholder="请输入备注" />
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
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { listSupplier, getSupplier, addSupplier, updateSupplier, delSupplier } from '@/api/input'
import { normalizePageRows } from '@/utils/tablePaging'

const loading = ref(false)
const total = ref(0)
const supplierList = ref<any[]>([])

const searchForm = reactive({
  supplierName: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const supplierFormRef = ref()

const supplierForm = reactive({
  supplierId: undefined as number | undefined,
  supplierName: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  qualification: '',
  rating: 5,
  status: '0',
  remark: ''
})

const supplierRules = {
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listSupplier({ ...searchForm, ...queryParams }).then((res: any) => {
    const { rows, total: t } = normalizePageRows(res, queryParams)
    supplierList.value = rows
    total.value = t
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增供应商'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改供应商'
  resetForm()
  getSupplier(row.supplierId).then((res: any) => {
    const supplierData = Array.isArray(res) ? (res[0] || {}) : (res || {})
    Object.assign(supplierForm, supplierData || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(supplierForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除供应商 "${row.supplierName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delSupplier(row.supplierId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.supplierName = ''
  searchForm.status = ''
  handleSearch()
}

const resetForm = () => {
  Object.assign(supplierForm, {
    supplierId: undefined,
    supplierName: '',
    contactPerson: '',
    contactPhone: '',
    address: '',
    qualification: '',
    rating: 5,
    status: '0',
    remark: ''
  })
  if (supplierFormRef.value) supplierFormRef.value.clearValidate()
}

const submitForm = () => {
  supplierFormRef.value.validate((valid: boolean) => {
    if (valid) {
      if (isEdit.value) {
        updateSupplier(supplierForm).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
        })
      } else {
        addSupplier(supplierForm).then(() => {
          ElMessage.success('新增成功')
          dialogVisible.value = false
          getList()
        })
      }
    }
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

onMounted(() => {
  getList()
})
</script>