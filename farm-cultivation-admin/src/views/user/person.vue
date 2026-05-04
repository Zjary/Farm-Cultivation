<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="姓名">
            <el-input v-model="searchForm.realName" placeholder="请输入姓名" clearable />
          </el-form-item>
          <el-form-item label="用户名">
            <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
          </el-form-item>
          <el-form-item label="部门">
            <el-input v-model="searchForm.department" placeholder="请输入部门" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 120px">
              <el-option label="正常/在职" value="0" />
              <el-option label="停用/离职" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增人员</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="pagedPersonList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="personId" label="人员ID" width="90" align="center" />
        <el-table-column prop="realName" label="姓名" width="110" align="center" />
        <el-table-column prop="username" label="用户名" width="120" align="center" />
        <el-table-column prop="phone" label="手机号" width="130" align="center" />
        <el-table-column prop="department" label="部门" min-width="110" align="center" />
        <el-table-column prop="postName" label="岗位" min-width="110" align="center" />
        <el-table-column prop="userId" label="用户ID" width="90" align="center" />
        <el-table-column prop="employeeId" label="员工ID" width="90" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '0' ? 'success' : 'info'">
              {{ scope.row.status === '0' ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="success" icon="Menu" @click="handleMenuPermission(scope.row)">菜单权限</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="680px" append-to-body>
      <el-form ref="personFormRef" :model="personForm" :rules="personRules" label-width="96px">
        <el-divider content-position="left">基础信息</el-divider>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="personForm.realName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="personForm.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="personForm.gender">
                <el-radio value="0">男</el-radio>
                <el-radio value="1">女</el-radio>
                <el-radio value="2">未知</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期" prop="entryDate">
              <el-date-picker v-model="personForm.entryDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择入职日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门" prop="department">
              <el-input v-model="personForm.department" placeholder="请输入部门" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位" prop="postName">
              <el-input v-model="personForm.postName" placeholder="请输入岗位" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">账号信息</el-divider>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="personForm.username" placeholder="请输入用户名" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密码" prop="password">
              <el-input v-model="personForm.password" type="password" :placeholder="isEdit ? '留空则不修改密码' : '请输入密码'" autocomplete="new-password" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="personForm.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色" prop="roleIds">
              <el-select v-model="personForm.roleIds" multiple placeholder="请选择角色" style="width: 100%">
                <el-option v-for="role in roleOptions" :key="role.roleId" :label="role.roleName" :value="role.roleId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="personForm.status">
                <el-radio value="0">正常/在职</el-radio>
                <el-radio value="1">停用/离职</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="personForm.remark" type="textarea" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addPerson, delPerson, getPerson, listPerson, optionSelectRole, updatePerson } from '@/api/user'

const router = useRouter()
const loading = ref(false)
const total = ref(0)
const personList = ref<any[]>([])
const roleOptions = ref<any[]>([])

const searchForm = reactive({
  realName: '',
  username: '',
  phone: '',
  department: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const personFormRef = ref()

const createDefaultPersonForm = () => ({
  personId: undefined as number | undefined,
  userId: undefined as number | undefined,
  employeeId: undefined as number | undefined,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  gender: '2',
  entryDate: '',
  department: '',
  postName: '',
  roleIds: [] as number[],
  status: '0',
  remark: ''
})

const personForm = reactive(createDefaultPersonForm())

const personRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{
    validator: (_rule: any, value: string, callback: any) => {
      if (!isEdit.value && !value) {
        callback(new Error('请输入密码'))
        return
      }
      if (value && (value.length < 6 || value.length > 20)) {
        callback(new Error('密码长度在 6 到 20 个字符'))
        return
      }
      callback()
    },
    trigger: 'blur'
  }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}

const formatDateOnly = (value: any) => {
  if (!value) return ''
  if (typeof value === 'string') return value.slice(0, 10)
  if (value instanceof Date && !Number.isNaN(value.getTime())) {
    const year = value.getFullYear()
    const month = String(value.getMonth() + 1).padStart(2, '0')
    const day = String(value.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
  return ''
}

const normalizePerson = (person: any = {}) => ({
  ...person,
  realName: person.realName || person.nickname || '',
  postName: person.postName || person.position || '',
  gender: person.gender || '2',
  entryDate: formatDateOnly(person.entryDate),
  status: person.status || person.linkStatus || '0',
  roleIds: (person.roleIds || []).map(Number)
})

const pagedPersonList = computed(() => {
  const start = (queryParams.pageNum - 1) * queryParams.pageSize
  return personList.value.slice(start, start + queryParams.pageSize)
})

const getList = () => {
  loading.value = true
  listPerson({ ...searchForm }).then((res: any) => {
    const list = Array.isArray(res) ? res : []
    personList.value = list.map(normalizePerson)
    total.value = list.length
  }).finally(() => {
    loading.value = false
  })
}

const getRoleOptions = () => {
  optionSelectRole().then((res: any) => {
    roleOptions.value = Array.isArray(res) ? res : []
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  Object.assign(searchForm, { realName: '', username: '', phone: '', department: '', status: '' })
  handleSearch()
}

const resetForm = () => {
  Object.assign(personForm, createDefaultPersonForm())
  personFormRef.value?.clearValidate()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增人员'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '编辑人员'
  resetForm()
  const fallback = normalizePerson(row)
  
  if (row.personId) {
    getPerson(row.personId).then((res: any) => {
      const detail = normalizePerson(res || fallback)
      Object.assign(personForm, detail, { password: '' })
      dialogVisible.value = true
    }).catch(() => {
      Object.assign(personForm, fallback, { password: '' })
      dialogVisible.value = true
    })
  } else {
    Object.assign(personForm, fallback, { password: '' })
    dialogVisible.value = true
  }
}

const handleMenuPermission = (row: any) => {
  router.push({
    name: 'UserMenuPermission',
    params: { userId: row.userId },
    query: { username: row.username, nickname: row.realName || row.nickname }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除人员 "${row.realName || row.username}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delPerson(row.personId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNum = val
}

const submitForm = () => {
  personFormRef.value?.validate((valid: boolean) => {
    if (!valid) {
      return
    }
    const payload = {
      ...personForm,
      nickname: personForm.realName,
      password: personForm.password || undefined,
      entryDate: formatDateOnly(personForm.entryDate) || null
    }

    const request = isEdit.value ? updatePerson(payload) : addPerson(payload)
    request.then(() => {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      getList()
    })
  })
}

onMounted(() => {
  getRoleOptions()
  getList()
})
</script>