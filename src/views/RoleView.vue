<template>
  <div class="page-stack" v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">角色管理</h2>
        <div class="page-subtitle">维护角色字典，并为指定用户分配角色集合，便于后台统一进行权限管理。</div>
      </div>
      <el-button type="primary" @click="openRoleDialog()">新增角色</el-button>
    </div>

    <div class="role-layout">
      <el-card class="page-card">
        <template #header>
          <div class="table-card-header">
            <span>角色列表</span>
            <span class="section-tip">编码建议使用大写英文与下划线，便于与后端权限表达式对齐。</span>
          </div>
        </template>

        <div class="stat-grid role-stat-grid">
          <div v-for="item in statCards" :key="item.label" class="stat-card simple-stat-card">
            <div class="label">{{ item.label }}</div>
            <div class="value">{{ item.value }}</div>
            <div class="stat-desc">{{ item.desc }}</div>
          </div>
        </div>

        <el-table :data="roleList" stripe>
          <el-table-column prop="id" label="ID" width="90" />
          <el-table-column prop="code" label="角色编码" min-width="180" />
          <el-table-column prop="name" label="角色名称" min-width="160" />
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button link type="primary" @click="openRoleDialog(scope.row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card class="page-card">
        <template #header>
          <div class="table-card-header">
            <span>用户角色分配</span>
            <span class="section-tip">选中用户后，可直接保存角色数组到后端。</span>
          </div>
        </template>

        <div class="toolbar filter-toolbar role-toolbar">
          <div class="toolbar-left grow">
            <el-input v-model.trim="userQuery.keyword" clearable placeholder="搜索用户名、昵称或邮箱" />
          </div>
          <div class="toolbar-right">
            <el-button @click="loadUsers">查询</el-button>
          </div>
        </div>

        <el-table :data="userList" stripe max-height="540">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" min-width="120" />
          <el-table-column prop="nickname" label="昵称" min-width="120" />
          <el-table-column label="当前角色" min-width="180">
            <template #default="scope">
              <div class="role-tag-list">
                <el-tag v-for="role in scope.row.roles || []" :key="role.id || role.code" size="small" effect="plain">
                  {{ role.name || role.code }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button link type="primary" @click="openAssignDialog(scope.row)">分配角色</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <el-dialog v-model="roleDialogVisible" :title="roleForm.id ? '编辑角色' : '新增角色'" width="520px">
      <el-form :model="roleForm" label-width="90px">
        <el-form-item label="角色编码">
          <el-input v-model.trim="roleForm.code" placeholder="例如 CONTENT_EDITOR" />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model.trim="roleForm.name" placeholder="例如 内容编辑" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingRole" @click="submitRole">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignDialogVisible" title="分配角色" width="560px">
      <el-form :model="assignForm" label-width="90px">
        <el-form-item label="目标用户">
          <el-input :model-value="assignTargetLabel" disabled />
        </el-form-item>
        <el-form-item label="角色集合">
          <el-select v-model="assignForm.roleIds" multiple collapse-tags collapse-tags-tooltip style="width: 100%">
            <el-option v-for="item in roleList" :key="item.id" :label="`${item.name} (${item.code})`" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingAssign" @click="submitAssign">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { assignRoles, getRoleList, getUserPage, saveRole } from '@/api/system'

const loading = ref(false)
const submittingRole = ref(false)
const submittingAssign = ref(false)
const roleList = ref([])
const userList = ref([])
const roleDialogVisible = ref(false)
const assignDialogVisible = ref(false)
const currentUser = ref(null)

const roleForm = reactive({ id: null, code: '', name: '' })
const userQuery = reactive({ pageNum: 1, pageSize: 20, keyword: '', status: null })
const assignForm = reactive({ userId: null, roleIds: [] })

const statCards = computed(() => [
  { label: '角色总数', value: roleList.value.length, desc: '当前系统中可管理的角色数量。' },
  { label: '管理员角色', value: roleList.value.filter((item) => /ADMIN/i.test(item.code || '')).length, desc: '编码中包含 ADMIN 的角色。' },
  { label: '用户样本', value: userList.value.length, desc: '当前筛选结果中的用户数量。' }
])

const assignTargetLabel = computed(() => {
  if (!currentUser.value) return ''
  return `${currentUser.value.username} / ${currentUser.value.nickname || '未设置昵称'}`
})

const resetRoleForm = () => {
  roleForm.id = null
  roleForm.code = ''
  roleForm.name = ''
}

const loadRoles = async () => {
  roleList.value = await getRoleList()
}

const loadUsers = async () => {
  const data = await getUserPage(userQuery)
  userList.value = data.records || []
}

const loadAll = async () => {
  loading.value = true
  try {
    await Promise.all([loadRoles(), loadUsers()])
  } finally {
    loading.value = false
  }
}

const openRoleDialog = (row) => {
  resetRoleForm()
  if (row) {
    roleForm.id = row.id
    roleForm.code = row.code
    roleForm.name = row.name
  }
  roleDialogVisible.value = true
}

const submitRole = async () => {
  submittingRole.value = true
  try {
    await saveRole({ id: roleForm.id, code: roleForm.code, name: roleForm.name })
    ElMessage.success('角色保存成功')
    roleDialogVisible.value = false
    await loadRoles()
  } finally {
    submittingRole.value = false
  }
}

const openAssignDialog = (row) => {
  currentUser.value = row
  assignForm.userId = row.id
  assignForm.roleIds = (row.roles || []).map((item) => item.id)
  assignDialogVisible.value = true
}

const submitAssign = async () => {
  submittingAssign.value = true
  try {
    await assignRoles({ userId: assignForm.userId, roleIds: assignForm.roleIds })
    ElMessage.success('角色分配成功')
    assignDialogVisible.value = false
    await loadUsers()
  } finally {
    submittingAssign.value = false
  }
}

onMounted(loadAll)
</script>

<style scoped>
.role-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.95fr) minmax(0, 1.05fr);
  gap: 18px;
}

.role-stat-grid {
  margin-bottom: 18px;
}

.role-tag-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.role-toolbar .grow {
  flex: 1;
}

.stat-desc {
  margin-top: 10px;
  color: #64748b;
  line-height: 1.75;
  font-size: 12px;
}

@media (max-width: 1180px) {
  .role-layout {
    grid-template-columns: 1fr;
  }
}
</style>
