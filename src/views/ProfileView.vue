<template>
  <div class="page-stack" v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">个人中心</h2>
        <div class="page-subtitle">查看当前账号信息，并同步修改昵称、手机号和邮箱。</div>
      </div>
      <el-button type="primary" @click="loadProfile">刷新资料</el-button>
    </div>

    <div class="profile-grid">
      <el-card class="page-card">
        <template #header>
          <div class="table-card-header">
            <span>账号概览</span>
            <span class="section-tip">系统会根据角色自动控制可访问的模块。</span>
          </div>
        </template>

        <div class="profile-hero">
          <div class="profile-avatar">{{ avatarText }}</div>
          <div class="profile-copy">
            <h3>{{ profile.nickname || profile.username || '未命名用户' }}</h3>
            <div class="profile-meta">@{{ profile.username || '-' }}</div>
            <div class="profile-role-list">
              <el-tag v-for="role in profile.roles || []" :key="role.id || role.code" type="primary" effect="plain">
                {{ role.name || role.code }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="profile-info-grid">
          <div class="info-card">
            <span>邮箱</span>
            <strong>{{ profile.email || '-' }}</strong>
          </div>
          <div class="info-card">
            <span>手机号</span>
            <strong>{{ profile.phone || '-' }}</strong>
          </div>
          <div class="info-card">
            <span>账号状态</span>
            <strong>{{ statusText(profile.status) }}</strong>
          </div>
          <div class="info-card">
            <span>最近登录</span>
            <strong>{{ profile.lastLoginAt || '-' }}</strong>
          </div>
        </div>
      </el-card>

      <el-card class="page-card">
        <template #header>
          <div class="table-card-header">
            <span>编辑资料</span>
            <span class="section-tip">更新成功后会同步刷新本地登录态。</span>
          </div>
        </template>

        <el-form :model="form" label-width="90px">
          <el-form-item label="用户 ID">
            <el-input :model-value="form.id" disabled />
          </el-form-item>
          <el-form-item label="用户名">
            <el-input :model-value="profile.username" disabled />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" maxlength="20" show-word-limit />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="form.phone" placeholder="请输入 11 位手机号" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item>
            <el-button @click="resetForm">重置</el-button>
            <el-button type="primary" :loading="saving" @click="submit">保存修改</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserDetail, updateUserProfile } from '@/api/system'
import { useAuthStore } from '@/stores/auth'

const PHONE_REGEX = /^1[3-9]\d{9}$/

const authStore = useAuthStore()
const loading = ref(false)
const saving = ref(false)
const profile = ref({})
const form = reactive({
  id: authStore.user?.id || null,
  nickname: '',
  phone: '',
  email: ''
})

const avatarText = computed(() => {
  const text = profile.value.nickname || profile.value.username || '法'
  return String(text).slice(0, 1).toUpperCase()
})

const statusText = (status) => {
  if (status === 1) return '正常'
  if (status === 2) return '锁定'
  if (status === 3) return '禁用'
  return '未知'
}

const normalizePhoneValue = (value) => (value ?? '').trim()

const fillForm = (data = {}) => {
  form.id = data.id || authStore.user?.id || null
  form.nickname = data.nickname || ''
  form.phone = normalizePhoneValue(data.phone)
  form.email = data.email || ''
}

const loadProfile = async () => {
  if (!authStore.user?.id) return
  loading.value = true
  try {
    const data = await getUserDetail(authStore.user.id)
    profile.value = data || {}
    fillForm(data)
    authStore.setUserProfile(data)
  } finally {
    loading.value = false
  }
}

const resetForm = () => fillForm(profile.value)

const submit = async () => {
  form.phone = normalizePhoneValue(form.phone)
  if (!form.phone) {
    ElMessage.warning('手机号不能为空')
    return
  }
  if (!PHONE_REGEX.test(form.phone)) {
    ElMessage.warning('请输入正确的 11 位手机号')
    return
  }
  saving.value = true
  try {
    const data = await updateUserProfile({
      id: form.id,
      nickname: form.nickname,
      phone: form.phone,
      email: form.email
    })
    profile.value = data || {}
    fillForm(data)
    authStore.setUserProfile(data)
    ElMessage.success('个人资料更新成功')
  } finally {
    saving.value = false
  }
}

onMounted(loadProfile)
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: minmax(320px, 0.95fr) minmax(420px, 1.05fr);
  gap: 18px;
}

.profile-hero {
  display: flex;
  align-items: center;
  gap: 18px;
}

.profile-avatar {
  width: 76px;
  height: 76px;
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  font-weight: 800;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #06b6d4);
  box-shadow: 0 18px 30px rgba(37, 99, 235, 0.18);
}

.profile-copy h3 {
  margin: 0;
  font-size: 26px;
  color: #0f172a;
}

.profile-meta {
  margin-top: 8px;
  color: #64748b;
}

.profile-role-list {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.profile-info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin-top: 22px;
}

.info-card {
  padding: 16px;
  border-radius: 18px;
  background: linear-gradient(180deg, #fff, #f8fbff);
  border: 1px solid #e5eefb;
  display: grid;
  gap: 8px;
}

.info-card span {
  font-size: 12px;
  color: #64748b;
}

.info-card strong {
  color: #0f172a;
  line-height: 1.7;
}

@media (max-width: 1100px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .profile-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .profile-info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
