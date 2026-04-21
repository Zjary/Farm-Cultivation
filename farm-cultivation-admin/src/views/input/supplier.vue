<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="供应商名称">
            <el-input v-model="searchForm.supplierName" placeholder="请输入名称" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table v-loading="loading" :data="supplierList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="supplierName" label="供应商名称" min-width="150" align="center" />
        <el-table-column prop="contact" label="联系人" width="120" align="center" />
        <el-table-column prop="phone" label="联系电话" width="150" align="center" />
        <el-table-column prop="address" label="地址" min-width="200" align="center" show-overflow-tooltip />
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
import { ref, reactive, onMounted } from 'vue'
import { listSupplier } from '@/api/input'

const loading = ref(false)
const total = ref(0)
const supplierList = ref<any[]>([])

const searchForm = reactive({
  supplierName: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const getList = () => {
  loading.value = true
  listSupplier({ ...searchForm, ...queryParams }).then((res: any) => {
    supplierList.value = Array.isArray(res) ? res : []
    total.value = supplierList.value.length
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
  searchForm.supplierName = ''
  handleSearch()
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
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