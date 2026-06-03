<template>
  <div class="card-container">
    <el-card shadow="never">
      <!-- 步骤条 -->
      <el-steps :active="activeStep" finish-status="success" align-center style="margin-bottom: 30px">
        <el-step title="基本信息" description="填写投入品基本信息" />
        <el-step title="选择供应商" description="关联供货供应商" />
        <el-step title="初始入库" description="可选，首次入库信息" />
      </el-steps>

      <!-- Step 1: 基本信息 -->
      <div v-show="activeStep === 0">
        <el-form ref="basicFormRef" :model="form" :rules="basicRules" label-width="110px" style="max-width: 680px; margin: 0 auto">
          <el-form-item label="投入品名称" prop="catalogName">
            <el-input v-model="form.catalogName" placeholder="请输入投入品名称" />
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="所属分类" prop="categoryId">
                <el-tree-select
                  v-model="form.categoryId"
                  :data="categoryTreeOptions"
                  :props="{ value: 'categoryId', label: 'categoryName', children: 'children' }"
                  value-key="categoryId"
                  placeholder="请选择分类"
                  check-strictly
                  clearable
                  filterable
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态" prop="status">
                <el-radio-group v-model="form.status">
                  <el-radio value="0">启用</el-radio>
                  <el-radio value="1">停用</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="规格">
                <el-input v-model="form.spec" placeholder="规格型号" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="单位">
                <el-input v-model="form.unit" placeholder="如：kg、袋、瓶" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="生产厂家">
            <el-input v-model="form.manufacturer" placeholder="生产厂家" />
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="保质期(天)">
                <el-input-number v-model="form.shelfLife" :min="0" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="安全标准">
                <el-input v-model="form.safetyStandard" placeholder="如国标号" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" placeholder="备注信息" />
          </el-form-item>
        </el-form>
      </div>

      <!-- Step 2: 选择供应商 -->
      <div v-show="activeStep === 1">
        <el-form ref="supplierFormRef" :model="form" :rules="supplierRules" label-width="110px" style="max-width: 600px; margin: 0 auto">
          <el-form-item label="供应商" prop="supplierIds">
            <el-select
              v-model="form.supplierIds"
              multiple
              filterable
              placeholder="请选择供应商（可多选）"
              style="width: 100%"
            >
              <el-option
                v-for="item in supplierOptions"
                :key="item.supplierId"
                :label="item.supplierName"
                :value="item.supplierId"
              />
            </el-select>
          </el-form-item>
          <div v-if="form.supplierIds && form.supplierIds.length > 0" style="color: #909399; font-size: 13px; margin-top: -10px">
            已选择 <strong>{{ form.supplierIds.length }}</strong> 个供应商
          </div>
        </el-form>
      </div>

      <!-- Step 3: 初始入库（可选） -->
      <div v-show="activeStep === 2">
        <el-form ref="stockFormRef" :model="form" :rules="stockRules" label-width="110px" style="max-width: 600px; margin: 0 auto">
          <el-form-item label="初始入库">
            <el-switch v-model="stockEnabled" active-text="需要" inactive-text="跳过" />
          </el-form-item>
          <template v-if="stockEnabled">
            <el-form-item label="批次号" prop="batchNo">
              <el-input v-model="form.batchNo" placeholder="请输入批次号" />
            </el-form-item>
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="数量" prop="quantity">
                  <el-input-number v-model="form.quantity" :min="0" :precision="2" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="单价">
                  <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="过期日期">
                  <el-date-picker
                    v-model="form.expiryDate"
                    type="date"
                    placeholder="选择过期日期"
                    style="width: 100%"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="预警阈值">
                  <el-input-number v-model="form.minStock" :min="0" :precision="2" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <div style="color: #909399; font-size: 12px; margin-top: -10px">预警阈值：库存低于该值时触发低库存预警</div>
          </template>
        </el-form>
      </div>

      <!-- 底部按钮 -->
      <div style="text-align: center; margin-top: 30px">
        <el-button v-if="activeStep > 0" @click="prevStep">上一步</el-button>
        <el-button v-if="activeStep < 2" type="primary" @click="nextStep">下一步</el-button>
        <el-button v-if="activeStep === 2" type="primary" :loading="submitting" @click="handleSubmit">
          提交
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listCategory } from '@/api/input'
import { listSupplier } from '@/api/input'
import { createProduct } from '@/api/input'

const router = useRouter()

const activeStep = ref(0)
const stockEnabled = ref(false)
const submitting = ref(false)

const basicFormRef = ref()
const supplierFormRef = ref()
const stockFormRef = ref()

const categoryTreeOptions = ref<any[]>([])
const supplierOptions = ref<any[]>([])

const form = reactive<any>({
  catalogName: '',
  categoryId: undefined,
  spec: '',
  unit: '',
  manufacturer: '',
  shelfLife: undefined,
  safetyStandard: '',
  status: '0',
  remark: '',
  supplierIds: [],
  batchNo: '',
  quantity: undefined,
  unitPrice: undefined,
  expiryDate: '',
  minStock: undefined
})

const basicRules = {
  catalogName: [{ required: true, message: '请输入投入品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const supplierRules = {
  supplierIds: [{ type: 'array', required: true, message: '请至少选择一个供应商', trigger: 'change' }]
}

const stockRules = {
  batchNo: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const buildCategoryTree = (data: any[], parentId: number): any[] => {
  const tree: any[] = []
  data.forEach((item: any) => {
    if (item.parentId === parentId) {
      const children = buildCategoryTree(data, item.categoryId)
      const node = { ...item }
      if (children.length > 0) {
        node.children = children
      }
      tree.push(node)
    }
  })
  return tree
}

const loadOptions = () => {
  listCategory({ status: '0' }).then((res: any) => {
    const list = Array.isArray(res) ? res : []
    categoryTreeOptions.value = buildCategoryTree(list, 0)
  })
  listSupplier({ status: '0', pageNum: 1, pageSize: 500 }).then((res: any) => {
    supplierOptions.value = Array.isArray(res) ? res : (res?.rows || [])
  })
}

const validateCurrentStep = (): Promise<boolean> => {
  if (activeStep.value === 0) {
    return basicFormRef.value ? basicFormRef.value.validate() : Promise.resolve(true)
  }
  if (activeStep.value === 1) {
    return supplierFormRef.value ? supplierFormRef.value.validate() : Promise.resolve(true)
  }
  if (activeStep.value === 2 && stockEnabled.value) {
    return stockFormRef.value ? stockFormRef.value.validate() : Promise.resolve(true)
  }
  return Promise.resolve(true)
}

const nextStep = async () => {
  try {
    await validateCurrentStep()
    activeStep.value++
  } catch {
    // validation failed, stay on current step
  }
}

const prevStep = () => {
  activeStep.value--
}

const buildSubmitPayload = () => {
  const payload: any = {
    catalogName: form.catalogName,
    categoryId: form.categoryId,
    spec: form.spec || undefined,
    unit: form.unit || undefined,
    manufacturer: form.manufacturer || undefined,
    shelfLife: form.shelfLife,
    safetyStandard: form.safetyStandard || undefined,
    status: form.status,
    remark: form.remark || undefined,
    supplierIds: form.supplierIds
  }
  if (stockEnabled.value) {
    payload.batchNo = form.batchNo
    payload.quantity = form.quantity
    payload.unitPrice = form.unitPrice
    payload.expiryDate = form.expiryDate || undefined
    payload.minStock = form.minStock
  }
  return payload
}

const handleSubmit = async () => {
  // 如果开启了入库，先校验 Step 3
  if (stockEnabled.value) {
    try {
      await validateCurrentStep()
    } catch {
      return
    }
  }

  submitting.value = true
  try {
    const payload = buildSubmitPayload()
    await createProduct(payload)
    ElMessage.success('投入品创建成功')
    router.push('/process/input-catalog')
  } catch {
    // error handled by request interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadOptions()
})
</script>
