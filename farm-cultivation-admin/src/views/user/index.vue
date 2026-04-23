<template>
  <div class="card-container">
    <el-card shadow="never">
      <!-- 搜索表单 -->
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="用户名">
            <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="searchForm.nickname" placeholder="请输入昵称" clearable />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="用户状态" clearable style="width: 120px">
              <el-option label="正常" value="0" />
              <el-option label="停用" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
          
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" v-hasPermi="['system:user:add']" @click="handleAdd">新增用户</el-button>
          <el-button type="danger" icon="Delete" :disabled="!selectedRows.length" v-hasPermi="['system:user:remove']" @click="handleBatchDelete">批量删除</el-button>
        </div>
      </div>

      <!-- 用户列表表格 -->
      <el-table
        v-loading="loading"
        :data="userList"
        @selection-change="handleSelectionChange"
        border
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="userId" label="用户ID" width="80" align="center" />
        <el-table-column prop="username" label="用户名" width="120" align="center" />
        <el-table-column prop="nickname" label="昵称" width="120" align="center" />
        <el-table-column prop="phone" label="手机号" width="130" align="center" />
        <el-table-column prop="email" label="邮箱" min-width="160" align="center" />
        <el-table-column prop="loginDate" label="最后登录时间" width="160" align="center" />
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
        <el-table-column prop="remark" label="备注" min-width="120" align="center" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              active-value="0"
              inactive-value="1"
              @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" v-hasPermi="['system:user:edit']" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="success" icon="Menu" @click="handleMenuPermission(scope.row)">菜单权限</el-button>
            <el-button link type="danger" icon="Delete" v-hasPermi="['system:user:remove']" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 用户新增/修改对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      append-to-body
    >
      <el-form ref="userFormRef" :model="userForm" :rules="userRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="userForm.remark" type="textarea" placeholder="请输入备注" />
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listUser, getUser, addUser, updateUser, delUser, updateUserStatus } from '@/api/user'

const router = useRouter()

const loading = ref(false)
const total = ref(0)
const userList = ref<any[]>([])
const selectedRows = ref<any[]>([])

const searchForm = reactive({
  username: '',
  nickname: '',
  phone: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const userFormRef = ref()
const userForm = reactive({
  userId: undefined,
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: '',
  status: '0',
  remark: ''
})

const userRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ]
}

const getList = () => {
  loading.value = true
  listUser({ ...searchForm, ...queryParams }).then((res: any) => {
    console.log('用户列表API返回数据:', res)
    const data = Array.isArray(res) ? res : (res.data || res.rows || [])
    userList.value = Array.isArray(data) ? data : []
    total.value = userList.value.length
    console.log('处理后的用户列表:', userList.value)
    loading.value = false
  }).catch((error) => {
    console.error('获取用户列表失败:', error)
    loading.value = false
  })
}

const handleStatusChange = (row: any) => {
  let text = row.status === "0" ? "启用" : "停用"
  ElMessageBox.confirm(`确认要${text}"${row.username}"用户吗？`, "系统提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(() => {
    updateUserStatus(row.userId, row.status).then(() => {
      ElMessage.success(text + "成功")
    })
  }).catch(() => {
    row.status = row.status === "0" ? "1" : "0"
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.username = ''
  searchForm.nickname = ''
  searchForm.phone = ''
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增用户'
  Object.assign(userForm, { userId: undefined, username: '', password: '', nickname: '', phone: '', email: '', status: '0', remark: '' })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '编辑用户'
  getUser(row.userId).then((res: any) => {
    const userData = res.data || res || row
    Object.assign(userForm, {
      userId: userData.userId,
      username: userData.username,
      nickname: userData.nickname,
      phone: userData.phone,
      email: userData.email,
      status: userData.status,
      remark: userData.remark
    })
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(userForm, {
      userId: row.userId,
      username: row.username,
      nickname: row.nickname,
      phone: row.phone,
      email: row.email,
      status: row.status,
      remark: row.remark
    })
    dialogVisible.value = true
  })
}

const handleMenuPermission = (row: any) => {
  console.log('点击菜单权限按钮，row数据:', JSON.stringify(row, null, 2))
  console.log('row.userId:', row.userId)
  console.log('row.userId类型:', typeof row.userId)
  
  router.push({
    name: 'UserMenuPermission',
    params: { userId: row.userId },
    query: { username: row.username, nickname: row.nickname }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除用户 "${row.username}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delUser(row.userId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const handleBatchDelete = () => {
  const userIds = selectedRows.value.map(item => item.userId)
  ElMessageBox.confirm(`确定要批量删除选中的 ${userIds.length} 个用户吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delUser(userIds.join(',')).then(() => {
      ElMessage.success('批量删除成功')
      getList()
    })
  })
}

const handleSelectionChange = (selection: any[]) => {
  selectedRows.value = selection
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
  getList()
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNum = val
  getList()
}

const submitForm = () => {
  userFormRef.value.validate((valid: boolean) => {
    if (valid) {
      if (isEdit.value) {
        updateUser(userForm).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
        })
      } else {
        addUser(userForm).then(() => {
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

<style lang="scss" scoped>
.card-container {
  padding: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.demo-form-inline {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.table-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>