<template>
  <div class="card-container">
    <el-card shadow="never">
      <el-alert
        title="员工档案页已收口为只读档案视图，新增、编辑、删除请统一到“系统管理 -> 人员统一维护”中处理，避免员工与用户数据双写。"
        type="warning"
        :closable="false"
        show-icon
        class="page-alert"
      />

      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="员工姓名">
            <el-input v-model="searchForm.employeeName" placeholder="请输入员工姓名" clearable />
          </el-form-item>
          <el-form-item label="部门">
            <el-input v-model="searchForm.department" placeholder="请输入部门" clearable />
          </el-form-item>
          <el-form-item label="职位">
            <el-input v-model="searchForm.position" placeholder="请输入职位" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 120px">
              <el-option label="在职" value="0" />
              <el-option label="离职" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="User" v-hasPermi="['user:person:list']" @click="goToPersonPage">
            前往人员统一维护
          </el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="employeeList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="employeeId" label="员工ID" width="90" align="center" />
        <el-table-column prop="userId" label="关联用户ID" width="120" align="center" />
        <el-table-column prop="employeeName" label="姓名" min-width="100" align="center" />
        <el-table-column prop="gender" label="性别" width="90" align="center">
          <template #default="scope">
            {{ getGenderLabel(scope.row.gender) }}
          </template>
        </el-table-column>
        <el-table-column prop="entryDate" label="入职日期" width="120" align="center" />
        <el-table-column prop="department" label="部门" min-width="120" align="center" />
        <el-table-column prop="position" label="职位" min-width="120" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '0' ? 'success' : 'info'">
              {{ scope.row.status === '0' ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Position" v-hasPermi="['user:person:list']" @click="goToPersonPage(scope.row)">
              去统一维护
            </el-button>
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
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listEmployee } from '@/api/base'

const router = useRouter()
const loading = ref(false)
const total = ref(0)
const employeeList = ref<any[]>([])

const searchForm = reactive({
  employeeName: '',
  department: '',
  position: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const getGenderLabel = (gender: string) => {
  const genderMap: Record<string, string> = {
    '0': '男',
    '1': '女',
    '2': '未知'
  }
  return genderMap[gender] || '未知'
}

const getList = () => {
  loading.value = true
  listEmployee({ ...searchForm, ...queryParams }).then((res: any) => {
    employeeList.value = Array.isArray(res.rows) ? res.rows : []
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
  searchForm.employeeName = ''
  searchForm.department = ''
  searchForm.position = ''
  searchForm.status = ''
  handleSearch()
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

const goToPersonPage = (row?: any) => {
  router.push({
    path: '/user/person',
    query: row ? { userId: String(row.userId || ''), employeeName: row.employeeName || '' } : undefined
  })
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.page-alert {
  margin-bottom: 16px;
}
</style>
