<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="分类名称">
            <el-input v-model="searchForm.categoryName" placeholder="请输入分类名称" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 120px">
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
          <el-button type="primary" icon="Plus" @click="handleAdd">新增分类</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="categoryList" border style="width: 100%" row-key="categoryId" :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="categoryName" label="分类名称" min-width="200" align="left" />
        <el-table-column prop="orderNum" label="排序" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
              {{ scope.row.status === '0' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" append-to-body>
      <el-form ref="categoryFormRef" :model="categoryForm" :rules="categoryRules" label-width="100px">
        <el-form-item label="上级分类" prop="parentId">
          <el-tree-select
            v-model="categoryForm.parentId"
            :data="categoryTreeOptions"
            :props="{ value: 'categoryId', label: 'categoryName', children: 'children' }"
            value-key="categoryId"
            placeholder="选择上级分类"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="显示排序" prop="orderNum">
          <el-input-number v-model="categoryForm.orderNum" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="categoryForm.status">
            <el-radio value="0">启用</el-radio>
            <el-radio value="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="categoryForm.remark" type="textarea" placeholder="请输入备注" />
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
import { listCategory, getCategory, addCategory, updateCategory, delCategory } from '@/api/input'
import { normalizePageRows } from '@/utils/tablePaging'

const loading = ref(false)
const total = ref(0)
const categoryList = ref<any[]>([])
const categoryTreeOptions = ref<any[]>([])

const searchForm = reactive({
  categoryName: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const categoryFormRef = ref()

const categoryForm = reactive({
  categoryId: undefined as number | undefined,
  parentId: 0,
  categoryName: '',
  orderNum: 0,
  status: '0',
  remark: ''
})

const categoryRules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listCategory({ ...searchForm, ...queryParams }).then((res: any) => {
    const { rows, total: t } = normalizePageRows(res, queryParams)
    categoryList.value = rows
    total.value = t
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const getTreeOptions = () => {
  listCategory({ status: '0' }).then((res: any) => {
    const treeData = [{ categoryId: 0, categoryName: '主分类', children: [] as any[] }]
    if (Array.isArray(res)) {
      treeData[0].children = buildTree(res, 0)
    }
    categoryTreeOptions.value = treeData
  })
}

const buildTree = (data: any[], parentId: number): any[] => {
  const tree: any[] = []
  data.forEach(item => {
    if (item.parentId === parentId) {
      const children = buildTree(data, item.categoryId)
      if (children.length > 0) {
        item.children = children
      }
      tree.push(item)
    }
  })
  return tree
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.categoryName = ''
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增分类'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改分类'
  resetForm()
  getCategory(row.categoryId).then((res: any) => {
    const categoryData = Array.isArray(res) ? (res[0] || {}) : (res || {})
    Object.assign(categoryForm, categoryData || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(categoryForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除分类 "${row.categoryName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delCategory(row.categoryId).then(() => {
      ElMessage.success('删除成功')
      getList()
      getTreeOptions()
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
  Object.assign(categoryForm, {
    categoryId: undefined,
    parentId: 0,
    categoryName: '',
    orderNum: 0,
    status: '0',
    remark: ''
  })
  if (categoryFormRef.value) categoryFormRef.value.clearValidate()
}

const submitForm = () => {
  categoryFormRef.value.validate((valid: boolean) => {
    if (valid) {
      if (isEdit.value) {
        updateCategory(categoryForm).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
          getTreeOptions()
        })
      } else {
        addCategory(categoryForm).then(() => {
          ElMessage.success('新增成功')
          dialogVisible.value = false
          getList()
          getTreeOptions()
        })
      }
    }
  })
}

onMounted(() => {
  getList()
  getTreeOptions()
})
</script>
