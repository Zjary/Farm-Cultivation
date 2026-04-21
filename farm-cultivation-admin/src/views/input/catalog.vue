<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="投入品名称">
            <el-input v-model="searchForm.inputName" placeholder="请输入名称" clearable />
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
        <el-table-column prop="inputName" label="投入品名称" min-width="150" align="center" />
        <el-table-column prop="category" label="分类" width="120" align="center" />
        <el-table-column prop="unit" label="单位" width="100" align="center" />
        <el-table-column prop="remark" label="备注" min-width="200" align="center" show-overflow-tooltip />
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
      <el-form ref="catalogFormRef" :model="catalogForm" :rules="catalogRules" label-width="100px">
        <el-form-item label="投入品名称" prop="inputName">
          <el-input v-model="catalogForm.inputName" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-input v-model="catalogForm.category" placeholder="请输入分类" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="catalogForm.unit" placeholder="如：kg, L, 袋" />
        </el-form-item>
        <el-form-item label="备注说明" prop="remark">
          <el-input v-model="catalogForm.remark" type="textarea" placeholder="请输入备注说明" />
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
import { listInput, getInput, addInput, updateInput, delInput } from '@/api/input'

const loading = ref(false)
const total = ref(0)
const catalogList = ref<any[]>([])

const searchForm = reactive({
  inputName: ''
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
  catalogId: undefined,
  inputName: '',
  category: '',
  unit: '',
  remark: ''
})

const catalogRules = {
  inputName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listInput({ ...searchForm, ...queryParams }).then((res: any) => {
    catalogList.value = Array.isArray(res) ? res : []
    total.value = catalogList.value.length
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
  searchForm.inputName = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增目录'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改目录'
  resetForm()
  getInput(row.catalogId).then((res: any) => {
    const catalogData = Array.isArray(res) ? (res[0] || {}) : (res || {})
    Object.assign(catalogForm, catalogData || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(catalogForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除目录 "${row.inputName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delInput(row.catalogId).then(() => {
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
  Object.assign(catalogForm, {
    catalogId: undefined,
    inputName: '',
    category: '',
    unit: '',
    remark: ''
  })
  if (catalogFormRef.value) catalogFormRef.value.clearValidate()
}

const submitForm = () => {
  catalogFormRef.value.validate((valid: boolean) => {
    if (valid) {
      if (isEdit.value) {
        updateInput(catalogForm).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
        })
      } else {
        addInput(catalogForm).then(() => {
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