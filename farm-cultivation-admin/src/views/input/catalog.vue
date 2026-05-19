<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="投入品名称">
            <el-input v-model="searchForm.catalogName" placeholder="请输入名称" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 120px">
              <el-option label="启用" value="0" />
              <el-option label="停用" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增目录</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="catalogList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="catalogName" label="投入品名称" min-width="140" align="center" />
        <el-table-column prop="categoryName" label="所属分类" width="120" align="center" />
        <el-table-column prop="spec" label="规格" width="100" align="center" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="manufacturer" label="生产厂家" min-width="120" align="center" show-overflow-tooltip />
        <el-table-column prop="shelfLife" label="保质期(天)" width="110" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '0' ? 'success' : 'info'">
              {{ scope.row.status === '0' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)">修改</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" append-to-body>
      <el-form ref="catalogFormRef" :model="catalogForm" :rules="catalogRules" label-width="110px">
        <el-form-item label="投入品名称" prop="catalogName">
          <el-input v-model="catalogForm.catalogName" placeholder="请输入投入品名称" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="所属分类" prop="categoryId">
              <el-select v-model="catalogForm.categoryId" placeholder="请选择分类" style="width: 100%" clearable filterable>
                <el-option
                  v-for="item in categoryOptions"
                  :key="item.categoryId"
                  :label="item.categoryName"
                  :value="item.categoryId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="catalogForm.status">
                <el-radio value="0">启用</el-radio>
                <el-radio value="1">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="规格" prop="spec">
              <el-input v-model="catalogForm.spec" placeholder="规格型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="catalogForm.unit" placeholder="如：kg、袋" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="生产厂家" prop="manufacturer">
          <el-input v-model="catalogForm.manufacturer" placeholder="生产厂家" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="保质期(天)" prop="shelfLife">
              <el-input-number v-model="catalogForm.shelfLife" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="安全标准" prop="safetyStandard">
              <el-input v-model="catalogForm.safetyStandard" placeholder="如国标号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="catalogForm.remark" type="textarea" placeholder="备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCatalog, getCatalog, addCatalog, updateCatalog, delCatalog, listCategory } from '@/api/input'
import { normalizePageRows } from '@/utils/tablePaging'

const loading = ref(false)
const total = ref(0)
const catalogList = ref<any[]>([])
const categoryOptions = ref<any[]>([])

const searchForm = reactive({
  catalogName: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const catalogFormRef = ref()

const catalogForm = reactive({
  catalogId: undefined as number | undefined,
  catalogName: '',
  categoryId: undefined as number | undefined,
  spec: '',
  unit: '',
  manufacturer: '',
  shelfLife: undefined as number | undefined,
  safetyStandard: '',
  status: '0',
  remark: ''
})

const catalogRules = {
  catalogName: [{ required: true, message: '请输入投入品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const loadCategories = () => {
  listCategory({ status: '0' }).then((res: any) => {
    categoryOptions.value = Array.isArray(res) ? res : []
  })
}

const getList = () => {
  loading.value = true
  listCatalog({ ...searchForm, ...queryParams }).then((res: any) => {
    const { rows, total: t } = normalizePageRows(res, queryParams)
    catalogList.value = rows
    total.value = t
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
  searchForm.catalogName = ''
  searchForm.status = ''
  handleSearch()
}

const resetForm = () => {
  Object.assign(catalogForm, {
    catalogId: undefined,
    catalogName: '',
    categoryId: undefined,
    spec: '',
    unit: '',
    manufacturer: '',
    shelfLife: undefined,
    safetyStandard: '',
    status: '0',
    remark: ''
  })
  if (catalogFormRef.value) catalogFormRef.value.clearValidate()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增投入品目录'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改投入品目录'
  resetForm()
  getCatalog(row.catalogId).then((res: any) => {
    const data = res || {}
    Object.assign(catalogForm, data)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(catalogForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除目录「${row.catalogName}」吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    delCatalog(row.catalogId).then(() => {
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

const submitForm = () => {
  catalogFormRef.value.validate((valid: boolean) => {
    if (!valid) return
    const payload = { ...catalogForm }
    if (isEdit.value) {
      updateCatalog(payload).then(() => {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        getList()
      })
    } else {
      addCatalog(payload).then(() => {
        ElMessage.success('新增成功')
        dialogVisible.value = false
        getList()
      })
    }
  })
}

onMounted(() => {
  loadCategories()
  getList()
})
</script>
