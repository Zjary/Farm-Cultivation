<template>
  <div class="card-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="header-title">
            <el-icon><Menu /></el-icon>
            用户菜单权限管理
          </span>
          <el-button @click="goBack" icon="ArrowLeft">返回</el-button>
        </div>
      </template>

      <div class="user-info">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="用户ID">{{ userInfo.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ userInfo.nickname }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="menu-permission-container">
        <div class="permission-header">
          <h3>菜单权限配置</h3>
          <p class="hint">权限来自角色：保存后会把所选菜单同步到该用户关联的<strong>每一个</strong>角色。</p>
          <div class="header-actions">
            <el-button type="primary" icon="Check" @click="handleSave" :loading="saving">保存权限</el-button>
            <el-button icon="Refresh" @click="loadData">刷新</el-button>
          </div>
        </div>

        <el-tree
          v-if="menuTreeData.length"
          :key="treeRenderKey"
          ref="menuTreeRef"
          :data="menuTreeData"
          :props="treeProps"
          node-key="id"
          show-checkbox
          default-expand-all
          class="menu-tree"
        >
          <template #default="{ node, data }">
            <span class="custom-tree-node">
              <span class="node-label">{{ node.label }}</span>
              <el-tag v-if="data.menuType === 'M'" size="small" type="primary" class="node-tag">目录</el-tag>
              <el-tag v-else-if="data.menuType === 'C'" size="small" type="success" class="node-tag">菜单</el-tag>
              <el-tag v-else-if="data.menuType === 'F'" size="small" type="info" class="node-tag">按钮</el-tag>
            </span>
          </template>
        </el-tree>
        <el-empty v-else-if="!loading" description="暂无菜单数据" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Menu } from '@element-plus/icons-vue'
import { getMenuTreeselect, getUserCheckedMenuIds, updateUserMenuPermissions } from '@/api/user'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const menuTreeRef = ref()
const menuTreeData = ref<any[]>([])
const treeRenderKey = ref(0)

const userInfo = reactive({
  userId: 0,
  username: '',
  nickname: ''
})

const treeProps = {
  children: 'children',
  label: 'label'
}

function mapMenuNodes(menus: any[]): any[] {
  if (!menus || !menus.length) return []
  return menus.map((m) => ({
    id: m.menuId,
    label: m.menuName,
    menuType: m.menuType,
    children: mapMenuNodes(m.children || [])
  }))
}

function unwrapArray(res: any): any[] {
  if (Array.isArray(res)) return res
  if (res && Array.isArray(res.data)) return res.data
  return []
}

function resolveUserId(): number | undefined {
  const p = route.params.userId
  if (p != null && p !== '') {
    const n = Number(p)
    if (!Number.isNaN(n) && n > 0) return n
  }
  const fromStore = Number(userStore.userId) || parseInt(localStorage.getItem('userId') || '0', 10)
  if (!Number.isNaN(fromStore) && fromStore > 0) return fromStore
  return undefined
}

const loadData = async () => {
  const userId = resolveUserId()
  if (!userId) {
    ElMessage.error('用户ID无效，请从用户列表点击「菜单权限」进入')
    router.push('/user/index')
    return
  }

  userInfo.userId = userId
  userInfo.username = (route.query.username as string) || userStore.name || ''
  userInfo.nickname = (route.query.nickname as string) || ''

  loading.value = true
  try {
    const [treeRes, checkedRes] = await Promise.all([getMenuTreeselect(), getUserCheckedMenuIds(userId)])
    const roots = unwrapArray(treeRes)
    menuTreeData.value = mapMenuNodes(roots)
    const checked = unwrapArray(checkedRes).map((x: any) => (typeof x === 'number' ? x : Number(x))).filter((n: number) => !Number.isNaN(n))

    treeRenderKey.value++
    await nextTick()
    menuTreeRef.value?.setCheckedKeys(checked)
  } catch (e) {
    console.error(e)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSave = () => {
  if (!menuTreeRef.value) return
  const checkedKeys = menuTreeRef.value.getCheckedKeys() as number[]
  const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys() as number[]
  const allCheckedKeys = [...new Set([...checkedKeys, ...halfCheckedKeys])]

  saving.value = true
  updateUserMenuPermissions({
    userId: userInfo.userId,
    menuIds: allCheckedKeys
  })
    .then(async () => {
      ElMessage.success('保存成功')
      if (userInfo.userId === userStore.userId) {
        await userStore.refreshPermissions()
      }
    })
    .catch(() => {
      ElMessage.error('保存失败')
    })
    .finally(() => {
      saving.value = false
    })
}

const goBack = () => {
  router.push('/user/index')
}

watch(
  () => route.params.userId,
  () => {
    loadData()
  }
)

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.card-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
}

.user-info {
  margin-bottom: 20px;
}

.menu-permission-container {
  margin-top: 20px;
}

.permission-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;

  h3 {
    margin: 0 0 8px;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }

  .hint {
    margin: 0 0 12px;
    font-size: 13px;
    color: #909399;
  }
}

.header-actions {
  display: flex;
  gap: 10px;
}

.menu-tree {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
  background-color: #fafafa;
}

.custom-tree-node {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.node-label {
  flex: 1;
}

.node-tag {
  margin-left: 8px;
}
</style>
