<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="地块名称">
            <el-input v-model="searchForm.plotName" placeholder="请输入地块名称" clearable />
          </el-form-item>
          <el-form-item label="投入品">
            <el-input v-model="searchForm.inputName" placeholder="请输入投入品" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增领用</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="usageList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="plotName" label="地块名称" width="150" align="center" />
        <el-table-column prop="inputName" label="投入品" width="150" align="center" />
        <el-table-column prop="quantity" label="使用数量" width="100" align="center" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="usageTime" label="使用时间" width="180" align="center" />
        <el-table-column prop="remark" label="用途备注" min-width="200" align="center" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" title="新增领用记录" width="500px" append-to-body>
      <el-form ref="usageFormRef" :model="usageForm" :rules="usageRules" label-width="100px">
        <el-form-item label="选择地块" prop="plotId">
          <el-select v-model="usageForm.plotId" placeholder="请选择地块" style="width: 100%">
            <el-option v-for="item in plotOptions" :key="item.plotId" :label="item.plotName" :value="item.plotId" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择投入品" prop="catalogId">
          <el-select v-model="usageForm.catalogId" placeholder="请选择投入品" style="width: 100%">
            <el-option v-for="item in catalogOptions" :key="item.catalogId" :label="item.inputName" :value="item.catalogId" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用数量" prop="quantity">
          <el-input-number v-model="usageForm.quantity" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="usageForm.remark" type="textarea" placeholder="请输入用途备注" />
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
import { ElMessage } from 'element-plus'
import { listInput, addUsageRecord } from '@/api/input'
import { listPlot } from '@/api/base'

const loading = ref(false)
const total = ref(0)
const usageList = ref<any[]>([])
const plotOptions = ref<any[]>([])
const catalogOptions = ref<any[]>([])

const searchForm = reactive({
  plotName: '',
  inputName: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const usageFormRef = ref()
const usageForm = reactive({
  plotId: undefined,
  catalogId: undefined,
  quantity: 0,
  remark: ''
})

const usageRules = {
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  catalogId: [{ required: true, message: '请选择投入品', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  // Mocking list as backend might not have direct usage list yet
  setTimeout(() => {
    usageList.value = [
      { plotName: '一号地块', inputName: '尿素', quantity: 50, unit: 'kg', usageTime: '2024-03-18 10:00:00', remark: '追肥' },
      { plotName: '二号地块', inputName: '复合肥', quantity: 100, unit: 'kg', usageTime: '2024-03-18 14:00:00', remark: '底肥' }
    ]
    total.value = usageList.value.length
    loading.value = false
  }, 500)
}

const getOptions = () => {
  listPlot({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    plotOptions.value = Array.isArray(res) ? res : []
  })
  listInput({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    catalogOptions.value = Array.isArray(res) ? res : []
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.plotName = ''
  searchForm.inputName = ''
  handleSearch()
}

const handleAdd = () => {
  Object.assign(usageForm, {
    plotId: undefined,
    catalogId: undefined,
    quantity: 0,
    remark: ''
  })
  dialogVisible.value = true
}

const submitForm = () => {
  usageFormRef.value.validate((valid: boolean) => {
    if (valid) {
      addUsageRecord(usageForm).then(() => {
        ElMessage.success('录入成功')
        dialogVisible.value = false
        getList()
      })
    }
  })
}

onMounted(() => {
  getList()
  getOptions()
})
</script>