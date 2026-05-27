<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="菜单名称">
            <el-input v-model="searchForm.menuName" placeholder="请输入菜单名称" clearable />
          </el-form-item>
          <el-form-item label="菜单类型">
            <el-select v-model="searchForm.menuType" placeholder="请选择类型" clearable style="width: 120px">
              <el-option label="目录" value="M" />
              <el-option label="菜单" value="C" />
              <el-option label="按钮" value="F" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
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
          <!-- <el-button type="primary" icon="Plus" v-hasPermi="['system:menu:list']" @click="handleAdd(0)">新增根菜单</el-button> -->
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="menuTree"
        row-key="menuId"
        border
        default-expand-all
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="180" />
        <el-table-column prop="menuType" label="类型" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.menuType === 'M' ? 'primary' : scope.row.menuType === 'C' ? 'success' : 'info'">
              {{ scope.row.menuType === 'M' ? '目录' : scope.row.menuType === 'C' ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" min-width="180" show-overflow-tooltip />
        <el-table-column prop="perms" label="权限标识" min-width="150" show-overflow-tooltip />
        <el-table-column prop="orderNum" label="排序" width="80" align="center" />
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
        <el-table-column label="操作" min-width="280" fixed="right" align="center">
          <template #default="scope">
            <!-- <el-button link type="primary" icon="Plus" v-hasPermi="['system:menu:list']" @click="handleAdd(scope.row.menuId)">新增</el-button> -->
            <el-button link type="primary" icon="Edit" v-hasPermi="['system:menu:list']" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" v-hasPermi="['system:menu:list']" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" append-to-body>
      <el-form ref="menuFormRef" :model="menuForm" :rules="menuRules" label-width="100px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="menuForm.parentId"
            :data="parentMenuOptions"
            :props="{ label: 'label', children: 'children', value: 'id' }"
            check-strictly
            default-expand-all
            clearable
            placeholder="请选择上级菜单"
          />
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="menuForm.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="menuForm.menuType">
            <el-radio label="M">目录</el-radio>
            <el-radio label="C">菜单</el-radio>
            <el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由地址">
          <el-input v-model="menuForm.path" placeholder="请输入路由地址" />
        </el-form-item>
        <el-form-item label="组件路径" v-if="menuForm.menuType !== 'F'">
          <el-input v-model="menuForm.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="menuForm.perms" placeholder="须与前端路由 meta.perms 一致，如 plant:plan:list" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="menuForm.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="显示排序" prop="orderNum">
          <el-input-number v-model="menuForm.orderNum" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="显示状态">
          <el-radio-group v-model="menuForm.visible">
            <el-radio label="0">显示</el-radio>
            <el-radio label="1">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单状态">
          <el-radio-group v-model="menuForm.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="menuForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMenuForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addMenu, changeMenuStatus, delMenu, getAllMenus, getMenuById, updateMenu } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const menuTree = ref<any[]>([])
const flatMenus = ref<any[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const menuFormRef = ref()

const searchForm = reactive({
  menuName: '',
  menuType: '',
  status: ''
})

const menuForm = reactive({
  menuId: undefined as number | undefined,
  menuName: '',
  parentId: 0,
  orderNum: 0,
  path: '',
  component: '',
  isFrame: 1,
  menuType: 'C',
  visible: '0',
  status: '0',
  perms: '',
  icon: '',
  remark: ''
})

const menuRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  orderNum: [{ required: true, message: '请输入排序号', trigger: 'change' }]
}

const parentMenuOptions = computed(() => [
  { id: 0, label: '主目录', children: mapParentMenus(menuTree.value) }
])

function resetMenuForm(parentId = 0) {
  Object.assign(menuForm, {
    menuId: undefined,
    menuName: '',
    parentId,
    orderNum: 0,
    path: '',
    component: '',
    isFrame: 1,
    menuType: 'C',
    visible: '0',
    status: '0',
    perms: '',
    icon: '',
    remark: ''
  })
}

function buildTree(items: any[]) {
  const map = new Map<number, any>()
  const roots: any[] = []

  items.forEach((item) => {
    map.set(Number(item.menuId), { ...item, children: [] })
  })

  map.forEach((node) => {
    const parentId = Number(node.parentId || 0)
    if (parentId !== 0 && map.has(parentId)) {
      map.get(parentId).children.push(node)
    } else {
      roots.push(node)
    }
  })

  const sortTree = (nodes: any[]) => {
    nodes.sort((a, b) => Number(a.orderNum || 0) - Number(b.orderNum || 0))
    nodes.forEach((item) => sortTree(item.children || []))
  }
  sortTree(roots)
  return roots
}

function mapParentMenus(items: any[]): any[] {
  return items.map(item => ({
    id: item.menuId,
    label: item.menuName,
    children: mapParentMenus(item.children || [])
  }))
}

async function loadMenus() {
  loading.value = true
  try {
    const res = await getAllMenus()
    const list = Array.isArray(res) ? res : []
    flatMenus.value = list
    menuTree.value = buildTree(
      list.filter(item =>
        (!searchForm.menuName || String(item.menuName || '').includes(searchForm.menuName)) &&
        (!searchForm.menuType || item.menuType === searchForm.menuType) &&
        (!searchForm.status || item.status === searchForm.status)
      )
    )
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  loadMenus()
}

function resetSearch() {
  Object.assign(searchForm, {
    menuName: '',
    menuType: '',
    status: ''
  })
  loadMenus()
}

function handleAdd(parentId = 0) {
  isEdit.value = false
  dialogTitle.value = '新增菜单'
  resetMenuForm(parentId)
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑菜单'
  resetMenuForm(Number(row.parentId || 0))
  try {
    const res = await getMenuById(Number(row.menuId))
    Object.assign(menuForm, res || row)
  } catch (_error) {
    Object.assign(menuForm, row)
  }
  dialogVisible.value = true
}

function submitMenuForm() {
  menuFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return
    const payload = { ...menuForm }
    const request = isEdit.value ? updateMenu : addMenu
    await request(payload)
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    await loadMenus()
    await userStore.refreshPermissions()
  })
}

function handleDelete(row: any) {
  ElMessageBox.confirm(`确认删除菜单“${row.menuName}”吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await delMenu(row.menuId)
    ElMessage.success('删除成功')
    await loadMenus()
    await userStore.refreshPermissions()
  }).catch(() => {})
}

function handleStatusChange(row: any) {
  const text = row.status === '0' ? '启用' : '停用'
  ElMessageBox.confirm(`确认要${text}菜单“${row.menuName}”吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await changeMenuStatus({
      menuId: row.menuId,
      status: row.status
    })
    ElMessage.success(`${text}成功`)
    await userStore.refreshPermissions()
  }).catch(() => {
    row.status = row.status === '0' ? '1' : '0'
  })
}

onMounted(() => {
  loadMenus()
})
</script>

<style lang="scss" scoped>
.card-container {
  padding: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.table-actions {
  display: flex;
  align-items: flex-start;
}
</style>
