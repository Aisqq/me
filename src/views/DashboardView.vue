<template>
  <div class="dashboard-page" v-loading="loading">
    <section class="overview-hero authority-panel">
      <div>
        <div class="section-kicker">{{ authStore.isAdmin ? '后台工作台' : '学习工作台' }}</div>
        <h2>{{ authStore.isAdmin ? '用统一视图管理内容、用户与咨询服务' : '用清晰路径完成法律知识学习与实践' }}</h2>
        <p>
          {{ authStore.isAdmin
            ? '当前界面遵循 Trust & Authority 设计系统，优先展示关键指标、近期工单和搜索趋势，帮助你快速进入运营决策。'
            : '系统为你整理了文章、视频、练习、咨询四条主路径，让法律学习过程更连贯、更易追踪。' }}
        </p>
        <div class="hero-actions">
          <el-button type="primary" @click="goPage(authStore.isAdmin ? '/users' : '/articles')">
            {{ authStore.isAdmin ? '进入管理重点' : '开始学习' }}
          </el-button>
          <el-button @click="goPage('/search')">全站检索</el-button>
        </div>
      </div>

      <div class="hero-side authority-panel inner">
        <div class="side-title">{{ authStore.isAdmin ? '今日重点' : '今日建议' }}</div>
        <div v-for="item in focusItems" :key="item.title" class="focus-item">
          <div class="focus-icon"><AppIcon :name="item.icon" /></div>
          <div>
            <strong>{{ item.title }}</strong>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="stats-grid">
      <article v-for="item in statCards" :key="item.label" class="stat-card authority-panel">
        <div class="stat-icon"><AppIcon :name="item.icon" /></div>
        <div>
          <div class="stat-label">{{ item.label }}</div>
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-desc">{{ item.desc }}</div>
        </div>
      </article>
    </section>

    <section v-if="!authStore.isAdmin" class="path-grid">
      <button v-for="item in learningPaths" :key="item.title" type="button" class="path-card authority-panel" @click="goPage(item.path)">
        <div class="path-top">
          <span class="stat-icon small"><AppIcon :name="item.icon" /></span>
          <el-tag type="warning" effect="plain">{{ item.value }}</el-tag>
        </div>
        <h3>{{ item.title }}</h3>
        <p>{{ item.desc }}</p>
        <span class="path-link">立即进入 <AppIcon name="arrowRight" /></span>
      </button>
    </section>

    <section class="content-grid">
      <el-card class="page-card authority-card-block">
        <template #header>
          <div class="table-card-header">
            <span>{{ authStore.isAdmin ? '近期咨询工单' : '我的咨询进度' }}</span>
            <span class="section-tip">{{ authStore.isAdmin ? '优先关注待处理与处理中状态。' : '随时查看是否已有回复。' }}</span>
          </div>
        </template>

        <div class="record-list" v-if="consultList.length">
          <article v-for="item in consultList" :key="item.id" class="record-card">
            <div class="record-head">
              <strong>{{ item.question }}</strong>
              <el-tag :type="statusType(item.status)">{{ consultStatusText(item.status) }}</el-tag>
            </div>
            <div class="record-meta">创建时间：{{ item.createdAt }}</div>
          </article>
        </div>
        <el-empty v-else description="暂无咨询记录" />
      </el-card>

      <el-card class="page-card authority-card-block">
        <template #header>
          <div class="table-card-header">
            <span>{{ authStore.isAdmin ? '搜索趋势' : '最近搜索' }}</span>
            <span class="section-tip">帮助你快速回到最近关注的法律问题。</span>
          </div>
        </template>

        <div class="record-list" v-if="searchList.length">
          <article v-for="item in searchList" :key="item.id" class="record-card subtle">
            <div class="record-head">
              <strong>{{ item.keyword }}</strong>
              <span class="record-badge">{{ item.resultCount || 0 }} 条结果</span>
            </div>
            <div class="record-meta">耗时 {{ item.costMs || 0 }} ms · {{ item.createdAt }}</div>
          </article>
        </div>
        <el-empty v-else description="暂无搜索记录" />
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppIcon from '@/components/AppIcon.vue'
import { getConsultPage, getConsultStats } from '@/api/consult'
import { getFavoritePage } from '@/api/favorite'
import { getArticlePage } from '@/api/article'
import { getVideoPage } from '@/api/video'
import { getUserPage } from '@/api/system'
import { getExamPage } from '@/api/exam'
import request from '@/utils/request'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const router = useRouter()
const loading = ref(false)
const adminOverview = ref({ article: 0, video: 0, user: 0, exam: 0, consult: 0, timelyRate: 0 })
const userOverview = ref({ article: 0, video: 0, favorite: 0, exam: 0, consult: 0 })
const consultList = ref([])
const searchList = ref([])
const consultStatusMap = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已关闭' }

const statCards = computed(() => authStore.isAdmin
  ? [
      { label: '文章总量', value: adminOverview.value.article, desc: '当前可运营的文章内容。', icon: 'article' },
      { label: '视频课程', value: adminOverview.value.video, desc: '可供学习的视频资源。', icon: 'video' },
      { label: '平台用户', value: adminOverview.value.user, desc: '平台注册与管理用户。', icon: 'users' },
      { label: '咨询工单', value: adminOverview.value.consult, desc: '需要持续响应的服务工单。', icon: 'consult' },
      { label: '响应率', value: `${Number(adminOverview.value.timelyRate || 0).toFixed(1)}%`, desc: '24 小时内首次响应比例。', icon: 'chart' }
    ]
  : [
      { label: '可学文章', value: userOverview.value.article, desc: '适合建立法律知识框架。', icon: 'article' },
      { label: '视频课程', value: userOverview.value.video, desc: '快速理解案例与重点法条。', icon: 'video' },
      { label: '我的收藏', value: userOverview.value.favorite, desc: '沉淀个人重点内容。', icon: 'favorite' },
      { label: '考试记录', value: userOverview.value.exam, desc: '追踪学习成果。', icon: 'exam' },
      { label: '咨询次数', value: userOverview.value.consult, desc: '查看个人问题处理进展。', icon: 'consult' }
    ])

const focusItems = computed(() => {
  if (authStore.isAdmin) {
    const pending = consultList.value.filter((item) => item.status === 0).length
    return [
      { title: '待处理工单', desc: `当前列表中有 ${pending} 条待处理咨询，建议优先安排首次回复。`, icon: 'consult' },
      { title: '搜索热点', desc: searchList.value[0] ? `最近高频关键词为“${searchList.value[0].keyword}”。` : '暂未形成明显搜索热点。', icon: 'search' }
    ]
  }
  return [
    { title: '推荐路径', desc: '先阅读文章，再观看视频，随后进入题库练习。', icon: 'article' },
    { title: '遇到问题', desc: '可直接提交在线咨询，由平台管理员持续跟进。', icon: 'consult' }
  ]
})

const learningPaths = computed(() => [
  { title: '普法文章', value: `${userOverview.value.article} 篇`, desc: '从专题文章开始建立法律知识框架。', path: '/articles', icon: 'article' },
  { title: '视频课程', value: `${userOverview.value.video} 节`, desc: '通过案例讲解理解更复杂的问题。', path: '/videos', icon: 'video' },
  { title: '题库练习', value: `${userOverview.value.exam} 次记录`, desc: '刷题巩固记忆，形成测试闭环。', path: '/questions', icon: 'practice' },
  { title: '在线咨询', value: `${userOverview.value.consult} 次`, desc: '针对真实问题获得平台帮助。', path: '/consult', icon: 'consult' }
])

const goPage = (path) => router.push(path)
const consultStatusText = (status) => consultStatusMap[status] || '未知状态'
const statusType = (status) => (status === 0 ? 'warning' : status === 1 ? 'primary' : status === 2 ? 'success' : 'info')

const loadData = async () => {
  const userId = authStore.user?.id
  if (!userId) return
  loading.value = true
  try {
    if (authStore.isAdmin) {
      const tasks = [
        getArticlePage({ pageNum: 1, pageSize: 1 }),
        getVideoPage({ pageNum: 1, pageSize: 1 }),
        getUserPage({ pageNum: 1, pageSize: 1 }),
        authStore.isSuperAdmin ? getExamPage({ pageNum: 1, pageSize: 1, userId }) : Promise.resolve({ total: 0 }),
        getConsultPage({ pageNum: 1, pageSize: 5 }),
        getConsultStats(),
        request.get('/search/recent', { params: { userId, limit: 5 } })
      ]
      const [articleRes, videoRes, userRes, examRes, consultRes, consultStats, recentSearch] = await Promise.all(tasks)
      adminOverview.value = {
        article: articleRes.total || 0,
        video: videoRes.total || 0,
        user: userRes.total || 0,
        exam: examRes.total || 0,
        consult: consultStats.total || consultRes.total || 0,
        timelyRate: consultStats.timelyRate || 0
      }
      consultList.value = consultRes.records || []
      searchList.value = recentSearch || []
      return
    }

    const [articleRes, videoRes, favoriteRes, examRes, consultRes, recentSearch] = await Promise.all([
      getArticlePage({ pageNum: 1, pageSize: 1 }),
      getVideoPage({ pageNum: 1, pageSize: 1 }),
      getFavoritePage({ pageNum: 1, pageSize: 1, userId }),
      getExamPage({ pageNum: 1, pageSize: 1, userId }),
      getConsultPage({ pageNum: 1, pageSize: 5, userId }),
      request.get('/search/recent', { params: { userId, limit: 5 } })
    ])

    userOverview.value = {
      article: articleRes.total || 0,
      video: videoRes.total || 0,
      favorite: favoriteRes.total || 0,
      exam: examRes.total || 0,
      consult: consultRes.total || 0
    }
    consultList.value = consultRes.records || []
    searchList.value = recentSearch || []
  } catch (error) {
    ElMessage.error(error?.message || '加载首页数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.dashboard-page {
  display: grid;
  gap: 18px;
}

.authority-panel {
  border: 1px solid rgba(30, 58, 138, 0.08);
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 18px 42px rgba(15, 23, 42, 0.06);
}

.overview-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(320px, 0.8fr);
  gap: 18px;
  padding: 26px;
  border-radius: 28px;
}

.section-kicker {
  letter-spacing: 0.14em;
  text-transform: uppercase;
  font-size: 11px;
  color: #b45309;
}

.overview-hero h2 {
  margin: 12px 0;
  font-family: 'EB Garamond', serif;
  font-size: clamp(32px, 3vw, 44px);
  line-height: 1.12;
  color: #0f172a;
}

.overview-hero p,
.focus-item p,
.path-card p,
.stat-desc,
.record-meta {
  color: #475569;
  line-height: 1.8;
}

.hero-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 18px;
}

.hero-side.inner {
  padding: 20px;
  border-radius: 24px;
}

.side-title {
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}

.focus-item {
  display: grid;
  grid-template-columns: 42px minmax(0, 1fr);
  gap: 12px;
  margin-top: 16px;
}

.focus-item strong,
.path-card h3,
.record-head strong {
  color: #0f172a;
}

.focus-icon,
.stat-icon {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 14px;
  background: rgba(30, 58, 138, 0.08);
  color: #1e3a8a;
  font-size: 20px;
}

.stat-icon.small {
  width: 38px;
  height: 38px;
}

.stats-grid,
.path-grid,
.content-grid {
  display: grid;
  gap: 16px;
}

.stats-grid {
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
}

.stat-card {
  display: grid;
  grid-template-columns: 42px minmax(0, 1fr);
  gap: 14px;
  padding: 20px;
  border-radius: 22px;
}

.stat-label {
  color: #64748b;
  font-size: 13px;
}

.stat-value {
  margin-top: 6px;
  font-family: 'EB Garamond', serif;
  font-size: 34px;
  color: #0f172a;
}

.path-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.path-card {
  padding: 22px;
  border-radius: 24px;
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s ease, border-color 0.2s ease;
}

.path-card:hover {
  transform: translateY(-2px);
  border-color: rgba(180, 83, 9, 0.28);
}

.path-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.path-card h3 {
  margin: 16px 0 10px;
  font-size: 20px;
}

.path-link {
  display: inline-flex;
  gap: 8px;
  align-items: center;
  margin-top: 16px;
  color: #b45309;
  font-weight: 700;
}

.content-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.authority-card-block {
  border-radius: 24px;
}

.record-list {
  display: grid;
  gap: 12px;
}

.record-card {
  padding: 16px;
  border-radius: 18px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  background: linear-gradient(180deg, #ffffff, #f9fbfd);
}

.record-card.subtle {
  background: linear-gradient(180deg, #fffdf8, #ffffff);
}

.record-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.record-badge {
  color: #b45309;
  font-size: 13px;
}

@media (max-width: 1180px) {
  .overview-hero,
  .content-grid,
  .path-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .record-head,
  .hero-actions {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
