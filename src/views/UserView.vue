<template>
  <div class="page-stack" v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">用户管理</h2>
        <div class="page-subtitle">集中查看账号状态、联系方式与角色归属，便于后台巡检与权限治理。</div>
      </div>
      <div class="header-side-note">共 {{ tableData.length }} 条当前结果</div>
    </div>

    <div class="stat-grid manage-stat-grid">
      <div v-for="item in statCards" :key="item.label" class="stat-card">
        <div class="label">{{ item.label }}</div>
        <div class="value">{{ item.value }}</div>
        <div class="stat-desc">{{ item.desc }}</div>
      </div>
    </div>

    <el-card class="page-card compact-card">
      <div class="toolbar filter-toolbar">
        <div class="toolbar-left grow">
          <el-input v-model.trim="query.keyword" clearable placeholder="搜索用户名、昵称、邮箱或手机号" />
          <el-select v-model="query.status" clearable placeholder="用户状态" style="width: 150px">
            <el-option label="正常" :value="1" />
            <el-option label="锁定" :value="2" />
            <el-option label="禁用" :value="3" />
          </el-select>
        </div>
        <div class="toolbar-right">
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="primary" @click="loadData">查询</el-button>
        </div>
      </div>
    </el-card>

    <el-card class="page-card">
      <template #header>
        <div class="table-card-header">
          <span>账号列表</span>
          <span class="section-tip">管理员不能修改超级管理员或其他管理员状态，相关账号会自动锁定操作按钮。</span>
        </div>
      </template>
      <div class="table-wrap">
        <el-table :data="tableData" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" min-width="140" />
          <el-table-column prop="nickname" label="昵称" min-width="140" />
          <el-table-column label="角色" min-width="180">
            <template #default="scope">
              <div class="role-tag-list">
                <el-tag v-for="role in roleNamesOf(scope.row)" :key="role" size="small" effect="plain">{{ role }}</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="150" />
          <el-table-column prop="email" label="邮箱" min-width="220" />
          <el-table-column label="状态" width="110">
            <template #default="scope">
              <el-tag :type="statusTagType(scope.row.status)">{{ statusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="scope">
              <el-tooltip :disabled="!isProtectedUser(scope.row)" :content="statusDisabledReason(scope.row)" placement="top">
                <span class="action-wrap"><el-button link type="warning" :disabled="isProtectedUser(scope.row)" @click="changeStatus(scope.row, 2)">锁定</el-button></span>
              </el-tooltip>
              <el-tooltip :disabled="!isProtectedUser(scope.row)" :content="statusDisabledReason(scope.row)" placement="top">
                <span class="action-wrap"><el-button link type="success" :disabled="isProtectedUser(scope.row)" @click="changeStatus(scope.row, 1)">恢复</el-button></span>
              </el-tooltip>
              <el-tooltip :disabled="!isProtectedUser(scope.row)" :content="statusDisabledReason(scope.row)" placement="top">
                <span class="action-wrap"><el-button link type="danger" :disabled="isProtectedUser(scope.row)" @click="changeStatus(scope.row, 3)">禁用</el-button></span>
              </el-tooltip>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserPage, updateUserStatus } from '@/api/system'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: null })
const tableData = ref([])

const statCards = computed(() => {
  const total = tableData.value.length
  const normal = tableData.value.filter((item) => item.status === 1).length
  const locked = tableData.value.filter((item) => item.status === 2).length
  const disabled = tableData.value.filter((item) => item.status === 3).length
  return [
    { label: '当前结果', value: total, desc: '符合筛选条件的用户数量。' },
    { label: '正常账号', value: normal, desc: '可正常登录和使用平台。' },
    { label: '锁定账号', value: locked, desc: '通常用于临时风险控制。' },
    { label: '禁用账号', value: disabled, desc: '已被长期停用。' }
  ]
})

const roleCodesOf = (row) => (row.roles || []).map((item) => item.code)
const roleNamesOf = (row) => (row.roles || []).map((item) => item.name || item.code)

const isProtectedUser = (row) => {
  const roleCodes = roleCodesOf(row)
  if (authStore.isSuperAdmin) return false
  if (authStore.isPureAdmin) return roleCodes.includes('SUPER_ADMIN') || roleCodes.includes('ADMIN')
  return true
}

const statusDisabledReason = (row) => {
  if (!isProtectedUser(row)) return ''
  return '管理员不能修改超级管理员或其他管理员状态'
}

const statusText = (status) => {
  if (status === 1) return '正常'
  if (status === 2) return '锁定'
  return '禁用'
}

const statusTagType = (status) => {
  if (status === 1) return 'success'
  if (status === 2) return 'warning'
  return 'danger'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUserPage(query)
    tableData.value = res.records || []
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.keyword = ''
  query.status = null
  loadData()
}

const changeStatus = async (row, status) => {
  if (isProtectedUser(row)) {
    ElMessage.warning(statusDisabledReason(row))
    return
  }
  await updateUserStatus({
    id: row.id,
    status,
    lockedUntil: status === 2 ? '2026-12-31 23:59:59' : null
  })
  ElMessage.success('用户状态更新成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.header-side-note,
.stat-desc {
  color: #64748b;
  font-size: 13px;
  line-height: 1.75;
}

.manage-stat-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.grow {
  flex: 1;
}

.table-wrap {
  overflow-x: auto;
}

.role-tag-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.action-wrap {
  display: inline-flex;
}

@media (max-width: 1280px) {
  .manage-stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .manage-stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
