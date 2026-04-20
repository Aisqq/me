<template>
  <div class="login-shell">
    <section class="login-hero">
      <div class="hero-badge">法治学习服务平台</div>
      <h1>法律学习、考试与咨询，在一个平台里完成</h1>
      <p>
        这里为你提供文章学习、视频课程、在线考试与咨询服务，让法律知识获取、练习和问题反馈形成更顺畅的闭环。
      </p>
      <div class="hero-grid">
        <div class="hero-card">
          <strong>内容学习</strong>
          <span>文章、视频、收藏统一编排，降低用户理解成本。</span>
        </div>
        <div class="hero-card">
          <strong>练习闭环</strong>
          <span>题库、考试、成绩复盘与个人成长路径相互串联。</span>
        </div>
        <div class="hero-card">
          <strong>管理协同</strong>
          <span>管理员可进入用户、分类、角色等后台模块统一治理。</span>
        </div>
      </div>
    </section>

    <el-card class="login-card">
      <div class="card-head">
        <div>
          <div class="card-eyebrow">欢迎使用</div>
          <h2>欢迎进入平台</h2>
          <p>登录后可根据身份进入对应的学习或管理空间。</p>
        </div>
      </div>

      <el-tabs v-model="activeTab" class="auth-tabs">
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" label-position="top" @keyup.enter="handleLogin">
            <el-form-item label="账号">
              <el-input v-model.trim="loginForm.account" size="large" placeholder="请输入用户名或邮箱" clearable />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="loginForm.password" size="large" type="password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-button type="primary" class="full-btn" size="large" :loading="loginLoading" @click="handleLogin">立即登录</el-button>
          </el-form>

          <div class="quick-box">
            <div class="quick-title">演示账号</div>
            <div class="quick-users">
              <button v-for="item in quickUsers" :key="item.account" type="button" class="quick-user" @click="fillQuick(item)">
                <strong>{{ item.label }}</strong>
                <span>{{ item.account }}</span>
              </button>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" label-position="top" @keyup.enter="handleRegister">
            <el-form-item label="用户名">
              <el-input v-model.trim="registerForm.username" size="large" placeholder="4-20 位用户名" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="registerForm.password" size="large" type="password" show-password placeholder="6-32 位密码" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model.trim="registerForm.nickname" size="large" placeholder="选填" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model.trim="registerForm.phone" size="large" placeholder="请输入 11 位手机号" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model.trim="registerForm.email" size="large" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="邮箱验证码">
              <div class="code-row">
                <el-input v-model.trim="registerForm.emailCode" size="large" maxlength="6" placeholder="请输入 6 位验证码" />
                <el-button :loading="codeLoading" :disabled="codeLoading || countdown > 0" @click="handleSendCode">
                  {{ sendCodeButtonText }}
                </el-button>
              </div>
              <div class="code-tip">验证码将发送至注册邮箱，10 分钟内有效。</div>
            </el-form-item>
            <el-button type="primary" class="full-btn" size="large" :loading="registerLoading" @click="handleRegister">完成注册</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register, sendEmailCode } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const PHONE_REGEX = /^1[3-9]\d{9}$/

const router = useRouter()
const authStore = useAuthStore()
const activeTab = ref('login')
const loginLoading = ref(false)
const registerLoading = ref(false)
const codeLoading = ref(false)
const countdown = ref(0)

let countdownTimer = null

const loginForm = reactive({
  account: 'admin',
  password: 'password'
})

const registerForm = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: '',
  emailCode: ''
})

const quickUsers = [
  { label: '超级管理员', account: 'superadmin', password: 'password' },
  { label: '管理员', account: 'admin', password: 'password' },
  { label: '客服人员', account: 'service01', password: 'password' },
  { label: '普通用户 A', account: 'zhangsan', password: 'password' },
  { label: '普通用户 B', account: 'lisi', password: 'password' }
]

const sendCodeButtonText = computed(() => {
  if (codeLoading.value) return '发送中...'
  if (countdown.value > 0) return `${countdown.value}s 后重发`
  return '发送验证码'
})

const normalizePhoneValue = (value) => (value ?? '').trim()

const fillQuick = (item) => {
  loginForm.account = item.account
  loginForm.password = item.password
}

const startCountdown = (seconds = 60) => {
  clearCountdown()
  countdown.value = seconds
  countdownTimer = window.setInterval(() => {
    if (countdown.value <= 1) {
      clearCountdown()
      return
    }
    countdown.value -= 1
  }, 1000)
}

const clearCountdown = () => {
  if (countdownTimer) {
    window.clearInterval(countdownTimer)
    countdownTimer = null
  }
  countdown.value = 0
}

const validateRegisterForm = () => {
  if (!registerForm.username) {
    ElMessage.warning('请输入用户名')
    return false
  }
  if (registerForm.username.length < 4 || registerForm.username.length > 20) {
    ElMessage.warning('用户名长度需为 4-20 位')
    return false
  }
  if (!registerForm.password) {
    ElMessage.warning('请输入密码')
    return false
  }
  if (registerForm.password.length < 6 || registerForm.password.length > 32) {
    ElMessage.warning('密码长度需为 6-32 位')
    return false
  }
  registerForm.phone = normalizePhoneValue(registerForm.phone)
  if (!registerForm.phone) {
    ElMessage.warning('请输入手机号')
    return false
  }
  if (!PHONE_REGEX.test(registerForm.phone)) {
    ElMessage.warning('请输入正确的 11 位手机号')
    return false
  }
  if (!registerForm.email) {
    ElMessage.warning('请输入邮箱')
    return false
  }
  if (!EMAIL_REGEX.test(registerForm.email)) {
    ElMessage.warning('邮箱格式不正确')
    return false
  }
  if (!/^\d{6}$/.test(registerForm.emailCode)) {
    ElMessage.warning('请输入 6 位邮箱验证码')
    return false
  }
  return true
}

const handleLogin = async () => {
  loginLoading.value = true
  try {
    const data = await login(loginForm)
    authStore.setLogin(data)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (error) {
    ElMessage.error(error?.message || '登录失败，请检查账号或密码')
  } finally {
    loginLoading.value = false
  }
}

const handleSendCode = async () => {
  if (!registerForm.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }
  if (!EMAIL_REGEX.test(registerForm.email)) {
    ElMessage.warning('请输入正确的邮箱地址')
    return
  }
  codeLoading.value = true
  try {
    const data = await sendEmailCode({ email: registerForm.email })
    startCountdown(Number(data?.resendIntervalSeconds) || 60)
    ElMessage.success(`验证码已发送至 ${data?.email || registerForm.email}，请注意查收`)
  } finally {
    codeLoading.value = false
  }
}

const handleRegister = async () => {
  if (!validateRegisterForm()) return
  registerForm.phone = normalizePhoneValue(registerForm.phone)
  registerLoading.value = true
  try {
    await register(registerForm)
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    loginForm.account = registerForm.username
    loginForm.password = registerForm.password
    Object.assign(registerForm, {
      username: '',
      password: '',
      nickname: '',
      phone: '',
      email: '',
      emailCode: ''
    })
    clearCountdown()
  } finally {
    registerLoading.value = false
  }
}

onBeforeUnmount(() => {
  clearCountdown()
})
</script>

<style scoped>
.login-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(420px, 0.95fr);
  gap: 28px;
  padding: 32px;
  background:
    radial-gradient(circle at top left, rgba(30, 58, 138, 0.12), transparent 24%),
    radial-gradient(circle at right center, rgba(180, 83, 9, 0.12), transparent 20%),
    linear-gradient(180deg, #f8fafc 0%, #f3f6fb 100%);
}

.login-hero,
.login-card {
  border-radius: 32px;
  border: 1px solid rgba(30, 58, 138, 0.08);
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 22px 48px rgba(15, 23, 42, 0.08);
}

.login-hero {
  padding: 48px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hero-badge,
.card-eyebrow {
  letter-spacing: 0.14em;
  text-transform: uppercase;
  font-size: 12px;
  color: #b45309;
}

.login-hero h1,
.card-head h2 {
  margin: 14px 0 16px;
  font-family: 'EB Garamond', serif;
  line-height: 1.1;
  color: #0f172a;
}

.login-hero h1 {
  font-size: clamp(42px, 5vw, 64px);
}

.card-head h2 {
  font-size: 38px;
}

.login-hero p,
.card-head p {
  margin: 0;
  color: #475569;
  line-height: 1.9;
}

.hero-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-top: 28px;
}

.hero-card {
  padding: 20px;
  border-radius: 22px;
  background: linear-gradient(180deg, #ffffff, #f8fafc);
  border: 1px solid rgba(30, 58, 138, 0.08);
}

.hero-card strong {
  display: block;
  color: #0f172a;
}

.hero-card span {
  display: block;
  margin-top: 10px;
  color: #64748b;
  line-height: 1.75;
}

.login-card {
  padding: 20px 8px 8px;
}

.card-head {
  padding: 12px 20px 4px;
}

.auth-tabs {
  padding: 0 12px 12px;
}

.full-btn {
  width: 100%;
  margin-top: 8px;
}

.quick-box {
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid rgba(15, 23, 42, 0.08);
}

.quick-title {
  color: #0f172a;
  font-weight: 700;
}

.quick-users {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 12px;
}

.quick-user {
  padding: 14px;
  border: 1px solid rgba(30, 58, 138, 0.1);
  border-radius: 16px;
  background: linear-gradient(180deg, #fff, #f8fafc);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.2s ease, transform 0.2s ease;
}

.quick-user:hover {
  border-color: rgba(180, 83, 9, 0.4);
  transform: translateY(-1px);
}

.quick-user strong,
.quick-user span {
  display: block;
}

.quick-user span {
  margin-top: 6px;
  color: #64748b;
  font-size: 13px;
}

.code-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 12px;
  width: 100%;
}

.code-tip {
  margin-top: 8px;
  color: #64748b;
  font-size: 12px;
  line-height: 1.6;
}

@media (max-width: 1180px) {
  .login-shell {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .login-shell {
    padding: 16px;
  }

  .login-hero {
    padding: 28px;
  }

  .hero-grid,
  .quick-users,
  .code-row {
    grid-template-columns: 1fr;
  }
}
</style>
