<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="角色名称">
            <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable />
          </el-form-item>
          <el-form-item label="角色标识">
            <el-input v-model="searchForm.roleKey" placeholder="请输入角色标识" clearable />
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
          <el-button type="primary" icon="Plus" v-hasPermi="['system:role:list']" @click="handleAdd">新增角色</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="roleList" border>
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="roleName" label="角色名称" min-width="160" align="center" />
        <el-table-column prop="roleKey" label="角色标识" min-width="160" align="center" />
        <el-table-column prop="roleSort" label="排序" width="90" align="center" />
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
        <el-table-column prop="remark" label="备注" min-width="180" align="center" show-overflow-tooltip />
        <el-table-column label="操作" min-width="260" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" v-hasPermi="['system:role:list']" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="success" icon="Menu" v-hasPermi="['system:role:list']" @click="handleAssignMenus(scope.row)">分配菜单</el-button>
            <el-button link type="danger" icon="Delete" v-hasPermi="['system:role:list']" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" append-to-body>
      <el-form ref="roleFormRef" :model="roleForm" :rules="roleRules" label-width="90px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="roleForm.roleKey" placeholder="请输入角色标识" />
        </el-form-item>
        <el-form-item label="显示顺序" prop="roleSort">
          <el-input-number v-model="roleForm.roleSort" :min="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="roleForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoleForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="menuDialogVisible" :title="`${currentRoleName} - 菜单权限`" width="560px" append-to-body>
      <el-tree
        v-if="menuTreeData.length"
        ref="menuTreeRef"
        :data="menuTreeData"
        :props="treeProps"
        node-key="id"
        show-checkbox
        default-expand-all
        class="menu-tree"
      />
      <el-empty v-else description="暂无菜单数据" />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoleMenus">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addRole, assignRoleMenus, changeRoleStatus, delRole, getRole, getMenuTreeselect, getRoleMenuTreeselect, listRole, updateRole } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const roleList = ref<any[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const roleFormRef = ref()
const menuTreeRef = ref()
const menuDialogVisible = ref(false)
const currentRoleId = ref<number | null>(null)
const currentRoleName = ref('')
const menuTreeData = ref<any[]>([])

const searchForm = reactive({
  roleName: '',
  roleKey: '',
  status: ''
})

const roleForm = reactive({
  roleId: undefined as number | undefined,
  roleName: '',
  roleKey: '',
  roleSort: 1,
  status: '0',
  remark: ''
})

const treeProps = {
  children: 'children',
  label: 'label'
}

const roleRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }],
  roleSort: [{ required: true, message: '请输入显示顺序', trigger: 'change' }]
}

function resetRoleForm() {
  Object.assign(roleForm, {
    roleId: undefined,
    roleName: '',
    roleKey: '',
    roleSort: 1,
    status: '0',
    remark: ''
  })
}

function mapMenuNodes(menus: any[]): any[] {
  return (menus || []).map((item) => ({
    id: item.menuId || item.id,
    label: item.menuName || item.label,
    children: mapMenuNodes(item.children || [])
  }))
}

async function loadRoles() {
  loading.value = true
  try {
    const res = await listRole({ ...searchForm })
    roleList.value = Array.isArray(res) ? res : []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  loadRoles()
}

function resetSearch() {
  Object.assign(searchForm, {
    roleName: '',
    roleKey: '',
    status: ''
  })
  loadRoles()
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增角色'
  resetRoleForm()
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑角色'
  resetRoleForm()
  try {
    const res = await getRole(row.roleId)
    Object.assign(roleForm, res || row)
  } catch (_error) {
    Object.assign(roleForm, row)
  }
  dialogVisible.value = true
}

function submitRoleForm() {
  roleFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return
    const request = isEdit.value ? updateRole : addRole
    await request({ ...roleForm })
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    loadRoles()
  })
}

function handleDelete(row: any) {
  ElMessageBox.confirm(`确认删除角色“${row.roleName}”吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await delRole(row.roleId)
    ElMessage.success('删除成功')
    loadRoles()
  }).catch(() => {})
}

function handleStatusChange(row: any) {
  const text = row.status === '0' ? '启用' : '停用'
  ElMessageBox.confirm(`确认要${text}角色“${row.roleName}”吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await changeRoleStatus({
      roleId: row.roleId,
      status: row.status
    })
    ElMessage.success(`${text}成功`)
  }).catch(() => {
    row.status = row.status === '0' ? '1' : '0'
  })
}

async function handleAssignMenus(row: any) {
  currentRoleId.value = Number(row.roleId)
  currentRoleName.value = row.roleName || ''
  menuDialogVisible.value = true

  const [treeRes, checkedTreeRes] = await Promise.all([
    getMenuTreeselect(),
    getRoleMenuTreeselect(row.roleId)
  ])

  menuTreeData.value = mapMenuNodes(Array.isArray(treeRes) ? treeRes : [])
  const checkedIds = collectMenuIds(Array.isArray(checkedTreeRes) ? checkedTreeRes : [])

  await nextTick()
  menuTreeRef.value?.setCheckedKeys(checkedIds)
}

function collectMenuIds(menus: any[]): number[] {
  return menus.flatMap((item) => {
    const currentId = Number(item.menuId || item.id)
    const children = collectMenuIds(item.children || [])
    return Number.isNaN(currentId) ? children : [currentId, ...children]
  })
}

async function submitRoleMenus() {
  if (!currentRoleId.value || !menuTreeRef.value) return
  const checked = menuTreeRef.value.getCheckedKeys() as number[]
  const halfChecked = menuTreeRef.value.getHalfCheckedKeys() as number[]
  const menuIds = Array.from(new Set([...checked, ...halfChecked]))
  await assignRoleMenus(currentRoleId.value, menuIds)
  await userStore.refreshPermissions()
  ElMessage.success('角色菜单分配成功')
  menuDialogVisible.value = false
}

onMounted(() => {
  loadRoles()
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

.menu-tree {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 16px;
  max-height: 480px;
  overflow: auto;
}
</style>
