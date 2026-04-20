<template>
  <div v-if="authStore.isAdmin" class="shell shell-admin">
    <aside class="admin-sidebar">
      <div class="sidebar-brand" @click="router.push('/dashboard')">
        <div class="brand-mark">法</div>
        <div>
          <div class="brand-title">法治学习管理台</div>
          <div class="brand-subtitle">System Console</div>
        </div>
      </div>

      <div class="sidebar-profile authority-card">
        <div class="eyebrow">当前身份</div>
        <div class="profile-name">{{ authStore.username }}</div>
        <div class="profile-role">{{ authStore.primaryRole }}</div>
      </div>

      <nav class="sidebar-nav">
        <button
          v-for="item in visibleMenus"
          :key="item.path"
          type="button"
          class="nav-item"
          :class="{ active: activeMenu === item.path }"
          @click="router.push(item.path)"
        >
          <span class="nav-icon"><AppIcon :name="item.icon" /></span>
          <span class="nav-copy">
            <strong>{{ item.label }}</strong>
            <small>{{ item.description }}</small>
          </span>
        </button>
      </nav>

      <div class="sidebar-footer authority-card compact">
        <div class="eyebrow">快速操作</div>
        <div class="footer-actions">
          <el-button text @click="router.push('/profile')">个人中心</el-button>
          <el-button type="primary" @click="logout">退出登录</el-button>
        </div>
      </div>
    </aside>

    <div class="admin-content">
      <header class="admin-header authority-card">
        <div>
          <div class="eyebrow">{{ todayLabel }}</div>
          <h1>{{ currentMenu?.label || '平台总览' }}</h1>
          <p>{{ currentMenu?.description || '统一查看平台内容、学习服务与业务管理模块。' }}</p>
        </div>

        <div class="header-tools">
          <div class="header-search">
            <AppIcon name="search" />
            <input
              v-model.trim="portalKeyword"
              type="text"
              placeholder="搜索文章、视频、咨询或用户"
              @keyup.enter="goSearch()"
            />
            <button type="button" @click="goSearch()">检索</button>
          </div>
          <div class="header-metrics">
            <span class="metric-pill"><AppIcon name="shield" /> 安全权限可控</span>
            <span class="metric-pill"><AppIcon name="chart" /> 业务状态清晰</span>
          </div>
        </div>
      </header>

      <main class="content-area">
        <router-view />
      </main>
    </div>
  </div>

  <div v-else class="shell shell-user">
    <header class="portal-header authority-card">
      <div class="portal-brand" @click="router.push('/dashboard')">
        <div class="brand-mark">法</div>
        <div>
          <div class="brand-title">法治学习服务平台</div>
          <div class="brand-subtitle">Knowledge · Practice · Consult</div>
        </div>
      </div>

      <div class="portal-search">
        <AppIcon name="search" />
        <input
          v-model.trim="portalKeyword"
          type="text"
          placeholder="搜索法律知识、课程与问题"
          @keyup.enter="goSearch()"
        />
        <button type="button" @click="goSearch()">搜索</button>
      </div>

      <div class="portal-actions">
        <span class="metric-pill plain">{{ authStore.primaryRole }}</span>
        <el-button @click="router.push('/profile')">个人中心</el-button>
        <el-button type="primary" @click="logout">退出登录</el-button>
      </div>
    </header>

    <section class="portal-hero authority-card">
      <div>
        <div class="eyebrow">法治素养成长路径</div>
        <h1>在同一套平台里完成学习、练习、收藏与咨询</h1>
        <p>
          通过文章、视频、题库和在线答疑形成完整的法治学习闭环，让学习路径更清晰，使用体验更稳定。
        </p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="router.push('/articles')">开始学习</el-button>
          <el-button size="large" @click="router.push('/consult')">提交咨询</el-button>
        </div>
      </div>

      <div class="hero-matrix">
        <div class="hero-metric authority-card inner">
          <span>可用功能</span>
          <strong>{{ visibleMenus.length }}</strong>
          <small>根据身份自动开放</small>
        </div>
        <div class="hero-metric authority-card inner">
          <span>推荐顺序</span>
          <strong>学 / 练 / 问</strong>
          <small>先学习，再练习，最后咨询</small>
        </div>
      </div>
    </section>

    <nav class="portal-nav authority-card">
      <button
        v-for="item in visibleMenus"
        :key="item.path"
        type="button"
        class="portal-nav-item"
        :class="{ active: activeMenu === item.path }"
        @click="router.push(item.path)"
      >
        <span class="nav-icon"><AppIcon :name="item.icon" /></span>
        <span class="nav-copy">
          <strong>{{ item.label }}</strong>
          <small>{{ item.description }}</small>
        </span>
      </button>
    </nav>

    <main class="content-area content-area-user">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppIcon from '@/components/AppIcon.vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const menus = [
  { path: '/dashboard', label: '首页总览', icon: 'dashboard', description: '查看学习入口与平台概况' },
  { path: '/profile', label: '个人中心', icon: 'profile', description: '查看并维护当前登录账号资料' },
  { path: '/articles', label: '文章中心', icon: 'article', description: '浏览普法文章与专题内容' },
  { path: '/videos', label: '视频课堂', icon: 'video', description: '观看视频课程与案例讲解' },
  { path: '/favorites', label: '我的收藏', icon: 'favorite', description: '沉淀个人重点内容清单' },
  { path: '/consult', label: '在线咨询', icon: 'consult', description: '提交问题并跟进回复进度' },
  { path: '/questions', label: '题库练习', icon: 'practice', description: '按主题刷题巩固法律知识', practiceOnly: true },
  { path: '/exams', label: '在线考试', icon: 'exam', description: '用测试检验学习效果', practiceOnly: true },
  { path: '/users', label: '用户管理', icon: 'users', description: '维护平台用户与角色信息', adminOnly: true },
  { path: '/categories', label: '分类管理', icon: 'category', description: '整理栏目结构与内容分类', adminOnly: true },
  { path: '/roles', label: '角色管理', icon: 'role', description: '维护角色字典并分配权限', adminOnly: true }
]

const visibleMenus = computed(() => menus.filter((item) => {
  if (item.adminOnly && !authStore.isAdmin) return false
  if (item.practiceOnly && !authStore.canUsePractice) return false
  return true
}))
const activeMenu = computed(() => route.path)
const currentMenu = computed(() => menus.find((item) => item.path === route.path))
const portalKeyword = ref(route.query.keyword ? String(route.query.keyword) : '')
const todayLabel = new Intl.DateTimeFormat('zh-CN', { dateStyle: 'full' }).format(new Date())

const goSearch = (keyword = portalKeyword.value) => {
  const value = String(keyword || '').trim()
  router.push({ path: '/search', query: value ? { keyword: value } : {} })
}

const logout = () => {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.shell {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(180, 83, 9, 0.1), transparent 26%),
    linear-gradient(180deg, #f8fafc 0%, #f3f6fb 100%);
}

.shell-admin {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
}

.authority-card {
  border: 1px solid rgba(30, 58, 138, 0.08);
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 18px 42px rgba(15, 23, 42, 0.08);
  backdrop-filter: blur(12px);
}

.admin-sidebar {
  position: sticky;
  top: 0;
  display: grid;
  grid-template-rows: auto auto 1fr auto;
  gap: 18px;
  min-height: 100vh;
  padding: 24px;
  font-size: 14px;
  background: linear-gradient(180deg, #0f172a 0%, #13213d 100%);
}

.sidebar-brand,
.portal-brand {
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 54px;
  height: 54px;
  border-radius: 18px;
  background: linear-gradient(135deg, #1e3a8a, #b45309);
  color: #fff;
  font-family: 'EB Garamond', serif;
  font-size: 28px;
  font-weight: 700;
}

.brand-title {
  font-family: 'EB Garamond', serif;
  font-size: 28px;
  font-weight: 600;
  color: #fff;
}

.portal-brand .brand-title {
  color: #0f172a;
}

.brand-subtitle {
  margin-top: 4px;
  letter-spacing: 0.12em;
  font-size: 11px;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.64);
}

.portal-brand .brand-subtitle {
  color: #64748b;
}

.sidebar-profile,
.sidebar-footer {
  padding: 18px;
  border-radius: 24px;
  color: #0f172a;
}

.sidebar-footer.compact {
  background: rgba(255, 255, 255, 0.92);
}

.eyebrow {
  letter-spacing: 0.14em;
  text-transform: uppercase;
  font-size: 11px;
  color: #9ca3af;
}

.profile-name {
  margin-top: 10px;
  font-size: 20px;
  font-weight: 700;
}

.profile-role {
  margin-top: 6px;
  color: #475569;
}

.sidebar-nav,
.portal-nav {
  display: grid;
  gap: 10px;
}

.nav-item,
.portal-nav-item {
  display: grid;
  grid-template-columns: 42px minmax(0, 1fr);
  align-items: center;
  gap: 14px;
  width: 100%;
  font-size: 14px;
  line-height: 1.2;
  padding: 14px 16px;
  border: 1px solid transparent;
  border-radius: 20px;
  background: transparent;
  color: #cbd5e1;
  text-align: left;
  cursor: pointer;
  transition: background 0.2s ease, border-color 0.2s ease, transform 0.2s ease, color 0.2s ease;
}

.nav-item:hover,
.portal-nav-item:hover {
  transform: translateY(-1px);
}

.nav-item.active {
  background: linear-gradient(135deg, rgba(30, 58, 138, 0.9), rgba(180, 83, 9, 0.88));
  color: #fff;
}

.admin-sidebar .sidebar-nav {
  align-content: start;
}

.admin-sidebar .nav-item {
  grid-template-columns: 42px minmax(0, 1fr) !important;
  min-height: 70px;
  padding: 14px 16px !important;
  font-size: 14px !important;
  line-height: 1.2 !important;
  transform: none !important;
}

.admin-sidebar .nav-item:hover,
.admin-sidebar .nav-item:focus,
.admin-sidebar .nav-item:active {
  font-size: 14px !important;
}

.nav-icon {
  display: inline-grid;
  flex: 0 0 42px;
  place-items: center;
  width: 42px;
  height: 42px;
  min-width: 42px;
  min-height: 42px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.08);
  font-size: 20px;
  line-height: 1;
}

.nav-icon :deep(.app-icon) {
  width: 20px;
  height: 20px;
}

.admin-sidebar .nav-icon {
  width: 42px !important;
  height: 42px !important;
  min-width: 42px !important;
  min-height: 42px !important;
  font-size: 20px !important;
}

.admin-sidebar .nav-icon :deep(.app-icon) {
  width: 20px !important;
  height: 20px !important;
}

.nav-copy {
  display: grid;
  gap: 3px;
  min-width: 0;
}

.admin-sidebar .nav-copy {
  gap: 3px !important;
}

.nav-copy strong {
  font-size: 14px;
  line-height: 1.25;
}

.nav-copy small {
  font-size: 12px;
  line-height: 1.35;
  opacity: 0.78;
}

.admin-sidebar .nav-copy strong {
  font-size: 14px !important;
  line-height: 1.25 !important;
}

.admin-sidebar .nav-copy small {
  font-size: 12px !important;
  line-height: 1.35 !important;
}

.footer-actions {
  display: flex;
  gap: 10px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.admin-content,
.content-area,
.content-area-user {
  min-width: 0;
}

.admin-content {
  padding: 24px;
}

.admin-header,
.portal-header,
.portal-hero,
.portal-nav {
  border-radius: 28px;
}

.admin-header {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 520px);
  gap: 24px;
  padding: 24px 28px;
}

.admin-header h1,
.portal-hero h1 {
  margin: 8px 0 12px;
  font-family: 'EB Garamond', serif;
  font-size: clamp(32px, 4vw, 46px);
  line-height: 1.1;
  color: #0f172a;
}

.admin-header p,
.portal-hero p {
  margin: 0;
  max-width: 680px;
  color: #475569;
  line-height: 1.85;
}

.header-tools {
  display: grid;
  gap: 14px;
}

.header-search,
.portal-search {
  display: grid;
  grid-template-columns: 20px minmax(0, 1fr) auto;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  border-radius: 18px;
  background: #fff;
}

.header-search input,
.portal-search input {
  border: none;
  outline: none;
  background: transparent;
  font-size: 14px;
  color: #0f172a;
}

.header-search button,
.portal-search button {
  border: none;
  border-radius: 12px;
  padding: 10px 14px;
  background: #b45309;
  color: #fff;
  cursor: pointer;
}

.header-metrics,
.portal-actions,
.hero-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.metric-pill {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(30, 58, 138, 0.08);
  color: #1e3a8a;
  font-size: 13px;
}

.metric-pill.plain {
  background: rgba(180, 83, 9, 0.08);
  color: #b45309;
}

.content-area {
  margin-top: 24px;
}

.shell-user {
  padding: 24px;
}

.portal-header {
  display: grid;
  grid-template-columns: auto minmax(300px, 1fr) auto;
  gap: 18px;
  align-items: center;
  padding: 20px 24px;
}

.portal-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(300px, 0.8fr);
  gap: 18px;
  margin-top: 20px;
  padding: 28px;
}

.hero-matrix {
  display: grid;
  gap: 14px;
}

.hero-metric.inner {
  padding: 18px;
  border-radius: 22px;
}

.hero-metric span,
.hero-metric small {
  color: #64748b;
}

.hero-metric strong {
  display: block;
  margin: 8px 0 4px;
  font-family: 'EB Garamond', serif;
  font-size: 34px;
  color: #0f172a;
}

.portal-nav {
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  margin-top: 20px;
  padding: 16px;
}

.portal-nav-item {
  border-color: rgba(15, 23, 42, 0.06);
  background: rgba(248, 250, 252, 0.8);
  color: #0f172a;
}

.portal-nav-item.active {
  border-color: rgba(180, 83, 9, 0.22);
  background: linear-gradient(135deg, rgba(30, 58, 138, 0.92), rgba(180, 83, 9, 0.86));
  color: #fff;
}

.content-area-user {
  margin-top: 22px;
  max-width: 1440px;
}

@media (max-width: 1180px) {
  .shell-admin {
    grid-template-columns: 1fr;
  }

  .admin-sidebar {
    position: static;
    min-height: auto;
  }

  .admin-header,
  .portal-header,
  .portal-hero {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .admin-content,
  .shell-user,
  .admin-sidebar {
    padding: 16px;
  }

  .portal-nav {
    grid-template-columns: 1fr;
  }
}
</style>
