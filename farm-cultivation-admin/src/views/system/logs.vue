<template>
  <div class="card-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>系统操作日志</span>
          <el-button type="danger" icon="Delete" plain @click="handleClear">清空日志</el-button>
        </div>
      </template>
      
      <el-table :data="logList" border stripe style="width: 100%">
        <el-table-column prop="operId" label="日志编号" width="100" align="center" />
        <el-table-column prop="title" label="系统模块" width="120" align="center" />
        <el-table-column prop="businessType" label="操作类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getBusinessTypeType(scope.row.businessType)">
              {{ getBusinessTypeLabel(scope.row.businessType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operName" label="操作人员" width="120" align="center" />
        <el-table-column prop="operIp" label="操作地址" width="130" align="center" />
        <el-table-column prop="status" label="操作状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ scope.row.status === 0 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operTime" label="操作日期" min-width="160" align="center" />
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          layout="total, prev, pager, next"
          :total="total"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const total = ref(0)
const logList = ref<any[]>([])

const getList = () => {
  loading.value = true
  setTimeout(() => {
    logList.value = [
      { operId: 1001, title: '用户管理', businessType: 1, operName: 'admin', operIp: '127.0.0.1', status: 0, operTime: '2024-03-17 14:20:00' },
      { operId: 1002, title: '地块管理', businessType: 2, operName: 'admin', operIp: '127.0.0.1', status: 0, operTime: '2024-03-17 15:30:00' },
      { operId: 1003, title: '系统登录', businessType: 0, operName: 'admin', operIp: '127.0.0.1', status: 0, operTime: '2024-03-17 09:00:00' },
      { operId: 1004, title: '计划管理', businessType: 3, operName: 'zhangsan', operIp: '192.168.1.5', status: 1, operTime: '2024-03-17 11:15:00' }
    ]
    total.value = 4
    loading.value = false
  }, 500)
}

const getBusinessTypeLabel = (type: number) => {
  const map: any = { 0: '登录', 1: '新增', 2: '修改', 3: '删除', 4: '授权', 5: '导出' }
  return map[type] || '其他'
}

const getBusinessTypeType = (type: number) => {
  const map: any = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger', 4: 'primary', 5: 'warning' }
  return map[type] || 'info'
}

const handleClear = () => {
  ElMessageBox.confirm('是否确认清空所有操作日志数据？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('日志已清空')
    getList()
  })
}

const handleCurrentChange = () => {
  getList()
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
