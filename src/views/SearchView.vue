<template>
  <div class="search-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">{{ texts.pageTitle }}</h2>
        <div class="page-subtitle">{{ pageSubtitle }}</div>
      </div>
      <div v-if="authStore.isAdmin" class="search-admin-actions">
        <el-button plain @click="loadRecent">{{ texts.refreshRecent }}</el-button>
        <el-button type="primary" :loading="rebuilding" @click="rebuildIndex">{{ texts.rebuildIndex }}</el-button>
      </div>
    </div>

    <el-card class="page-card search-panel-card">
      <div class="search-panel">
        <div class="search-panel-main">
          <div class="search-form-row">
            <el-input
              v-model="query.keyword"
              class="search-input"
              :placeholder="keywordPlaceholder"
              clearable
              @keyup.enter="searchNow"
            />
            <el-select v-model="query.limit" class="limit-select">
              <el-option :label="texts.limit10" :value="10" />
              <el-option :label="texts.limit20" :value="20" />
              <el-option :label="texts.limit30" :value="30" />
            </el-select>
            <el-button type="primary" :loading="loading" @click="searchNow">{{ texts.searchButton }}</el-button>
          </div>
          <div class="search-tips">
            <span>{{ texts.searchTips }}</span>
            <el-tag v-for="item in quickKeywords" :key="item" round class="quick-tag" @click="useKeyword(item)">{{ item }}</el-tag>
          </div>
        </div>
        <div class="search-panel-side">
          <div class="summary-chip">
            <span>{{ texts.scopeLabel }}</span>
            <strong>{{ result.totalCount || 0 }}</strong>
          </div>
        </div>
      </div>
    </el-card>

    <div class="stat-grid search-stat-grid">
      <div class="stat-card simple-stat-card" v-for="item in statCards" :key="item.label">
        <div class="label">{{ item.label }}</div>
        <div class="value">{{ item.value }}</div>
      </div>
    </div>

    <div class="search-body">
      <div class="search-main">
        <el-card class="page-card result-card">
          <div class="result-header">
            <div>
            <div class="result-title">
                {{ currentKeyword ? `${texts.resultTitlePrefix}“${currentKeyword}”` : texts.emptyStateTitle }}
              </div>
              <div class="result-subtitle">
                {{ currentKeyword ? `${texts.resultSubtitlePrefix}${result.costMs || 0} ms` : texts.emptyStateSubtitle }}
              </div>
            </div>
            <el-tabs v-model="activeTab" class="result-tabs">
              <el-tab-pane v-for="tab in visibleTabs" :key="tab.name" :label="tab.label" :name="tab.name" />
            </el-tabs>
          </div>

          <div v-loading="loading">
            <template v-if="currentKeyword && result.totalCount > 0">
              <div v-if="activeTab === 'all'" class="all-section-list">
                <section v-for="group in groupedResults" :key="group.key" class="result-section" v-show="group.items.length">
                  <div class="section-header">
                    <div>
                      <div class="section-title">{{ group.title }}</div>
                      <div class="section-subtitle">{{ texts.sectionCountPrefix + group.count + texts.sectionCountSuffix }}</div>
                    </div>
                    <el-button text type="primary" @click="activeTab = group.key">{{ texts.viewMore }}</el-button>
                  </div>
                  <div class="result-list">
                    <article v-for="item in group.previewItems" :key="`${group.key}-${item.id}`" class="result-item">
                      <div class="result-item-head">
                        <el-tag :type="group.tagType" round>{{ group.tagText }}</el-tag>
                        <span class="result-item-meta">{{ group.meta(item) }}</span>
                      </div>
                      <div class="result-item-title" v-html="highlight(group.titleOf(item))"></div>
                      <div class="result-item-desc" v-html="highlight(group.descOf(item))"></div>
                      <div class="result-item-actions">
                        <el-button text type="primary" @click="goModule(group.target)">{{ group.buttonText }}</el-button>
                      </div>
                    </article>
                  </div>
                </section>
              </div>

              <div v-else class="result-list">
                <article v-for="item in currentTabItems" :key="`${activeTab}-${item.id}`" class="result-item single-mode">
                  <div class="result-item-head">
                    <el-tag :type="tabConfig.tagType" round>{{ tabConfig.tagText }}</el-tag>
                    <span class="result-item-meta">{{ tabConfig.meta(item) }}</span>
                  </div>
                  <div class="result-item-title" v-html="highlight(tabConfig.titleOf(item))"></div>
                  <div class="result-item-desc" v-html="highlight(tabConfig.descOf(item))"></div>
                  <div class="result-item-actions">
                    <el-button text type="primary" @click="goModule(tabConfig.target)">{{ tabConfig.buttonText }}</el-button>
                  </div>
                </article>
              </div>
            </template>

            <div v-else class="search-empty-wrap">
              <el-empty :description="currentKeyword ? texts.noDataDesc : texts.emptyStateDesc" />
            </div>
          </div>
        </el-card>
      </div>

      <aside class="search-side">
        <el-card class="page-card side-card-block">
          <template #header>
            <div class="side-card-title">{{ texts.recentTitle }}</div>
          </template>
          <div class="recent-list" v-if="recentList.length">
            <button v-for="item in recentList" :key="item.id" class="recent-item" @click="useKeyword(item.keyword)">
              <div>
                <div class="recent-keyword">{{ item.keyword }}</div>
                <div class="recent-meta">{{ texts.resultCountPrefix + (item.resultCount || 0) + texts.costPrefix + (item.costMs || 0) + 'ms' }}</div>
              </div>
              <div class="recent-time">{{ item.createdAt }}</div>
            </button>
          </div>
          <el-empty v-else :description="texts.noRecent" />
        </el-card>

        <el-card class="page-card side-card-block">
          <template #header>
            <div class="side-card-title">{{ texts.jumpTitle }}</div>
          </template>
          <div class="jump-grid">
            <button v-for="item in quickNavItems" :key="item.path" class="jump-card" @click="goModule(item.path)">
              <span><AppIcon :name="item.icon" /></span>
              <strong>{{ item.label }}</strong>
            </button>
          </div>
        </el-card>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppIcon from '@/components/AppIcon.vue'
import { globalSearch, getRecentSearch, rebuildSearchIndex } from '@/api/search'
import { useAuthStore } from '@/stores/auth'

const texts = {
  pageTitle: '全站搜索',
  pageSubtitle: '可对文章、视频与题库内容进行统一检索。',
  refreshRecent: '刷新记录',
  rebuildIndex: '重建索引',
  keywordPlaceholder: '搜索文章、视频、题目关键词',
  limit10: '每类 10 条',
  limit20: '每类 20 条',
  limit30: '每类 30 条',
  searchButton: '开始搜索',
  searchTips: '快捷搜索：',
  scopeLabel: '本次命中',
  resultTitlePrefix: '关于',
  resultSubtitlePrefix: '已完成检索，耗时 ',
  emptyStateTitle: '输入关键词开始搜索',
  emptyStateSubtitle: '你可以先尝试下方快捷词，或在右侧查看最近搜索记录。',
  tabAll: '全部',
  tabArticle: '文章',
  tabVideo: '视频',
  tabQuestion: '题目',
  sectionCountPrefix: '共 ',
  sectionCountSuffix: ' 条命中',
  viewMore: '查看更多',
  noDataDesc: '未找到匹配内容，可以尝试更换关键词。',
  emptyStateDesc: '暂未发起搜索',
  recentTitle: '最近搜索',
  noRecent: '暂无搜索记录',
  jumpTitle: '快速进入功能区',
  examJump: '考试',
  resultCountPrefix: '结果 ',
  costPrefix: ' · 耗时 ',
  articleButton: '去文章页',
  videoButton: '去视频页',
  questionButton: '去题库页',
  questionType1: '单选题',
  questionType2: '多选题',
  questionType3: '判断题',
  diff1: '简单',
  diff2: '中等',
  diff3: '困难',
  needKeyword: '请先输入搜索关键词',
  rebuildSuccess: '检索索引已重建',
  articleTag: '文章',
  videoTag: '视频',
  questionTag: '题目',
  articleMetaView: '浏览 ',
  articleMetaLike: '点赞 ',
  articleMetaPublished: '发布：',
  videoMetaPlay: '播放 ',
  videoMetaDuration: '时长 ',
  questionMetaScore: '分值 ',
  allResultSummary: '总结果',
  costSummary: '耗时',
  articleSummary: '文章命中',
  videoSummary: '视频命中',
  questionSummary: '题目命中'
}

const quickKeywords = ['民法典', '劳动合同', '婚姻家庭', '消费者权益', '未成年人保护']

const authStore = useAuthStore()
const route = useRoute()
const router = useRouter()
const pageSubtitle = computed(() => (authStore.canUsePractice
  ? '可对文章、视频与题库内容进行统一检索。'
  : '可对文章与视频内容进行统一检索。'))
const keywordPlaceholder = computed(() => (authStore.canUsePractice
  ? '搜索文章、视频、题目关键词'
  : '搜索文章、视频关键词'))

const createDefaultResult = () => ({
  keyword: '',
  articleCount: 0,
  videoCount: 0,
  questionCount: 0,
  totalCount: 0,
  costMs: 0,
  articles: [],
  videos: [],
  questions: []
})

const query = reactive({ keyword: '', limit: 10 })
const loading = ref(false)
const rebuilding = ref(false)
const activeTab = ref('all')
const recentList = ref([])
const result = ref(createDefaultResult())

const currentKeyword = computed(() => result.value.keyword || query.keyword.trim())
const effectiveQuestionCount = computed(() => (authStore.canUsePractice ? result.value.questionCount || 0 : 0))
const effectiveTotalCount = computed(() => (result.value.articleCount || 0) + (result.value.videoCount || 0) + effectiveQuestionCount.value)

const statCards = computed(() => [
  { label: texts.allResultSummary, value: effectiveTotalCount.value },
  { label: texts.articleSummary, value: result.value.articleCount || 0 },
  { label: texts.videoSummary, value: result.value.videoCount || 0 },
  { label: texts.questionSummary, value: effectiveQuestionCount.value },
  { label: texts.costSummary, value: `${result.value.costMs || 0} ms` }
])

const visibleTabs = computed(() => {
  const tabs = [
    { name: 'all', label: texts.tabAll },
    { name: 'article', label: texts.tabArticle },
    { name: 'video', label: texts.tabVideo }
  ]
  if (authStore.canUsePractice) {
    tabs.push({ name: 'question', label: texts.tabQuestion })
  }
  return tabs
})

const quickNavItems = computed(() => {
  const items = [
    { path: '/articles', icon: 'article', label: texts.tabArticle },
    { path: '/videos', icon: 'video', label: texts.tabVideo }
  ]
  if (authStore.canUsePractice) {
    items.push(
      { path: '/questions', icon: 'practice', label: texts.tabQuestion },
      { path: '/exams', icon: 'exam', label: texts.examJump }
    )
  }
  return items
})

const questionTypeText = (type) => {
  if (type === 1) return texts.questionType1
  if (type === 2) return texts.questionType2
  return texts.questionType3
}

const difficultyText = (difficulty) => {
  if (difficulty === 1) return texts.diff1
  if (difficulty === 2) return texts.diff2
  return texts.diff3
}

const toText = (value) => String(value || '').replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim()
const clipText = (value, max = 120) => {
  const text = toText(value)
  return text.length > max ? `${text.slice(0, max)}...` : text
}

const articleMeta = (item) => `${texts.articleMetaView}${item.viewCount || 0} · ${texts.articleMetaLike}${item.likeCount || 0} · ${texts.articleMetaPublished}${item.publishAt || item.createdAt || '-'}`
const videoMeta = (item) => `${texts.videoMetaPlay}${item.playCount || 0} · ${texts.videoMetaDuration}${item.durationSec || 0}s`
const questionMeta = (item) => `${questionTypeText(item.type)} · ${difficultyText(item.difficulty)} · ${texts.questionMetaScore}${item.score || 0}`

const tabConfigMap = {
  article: {
    key: 'article',
    title: texts.tabArticle,
    tagText: texts.articleTag,
    tagType: 'success',
    target: '/articles',
    buttonText: texts.articleButton,
    items: () => result.value.articles || [],
    titleOf: (item) => item.title || '',
    descOf: (item) => clipText(item.summary || item.content || ''),
    meta: articleMeta
  },
  video: {
    key: 'video',
    title: texts.tabVideo,
    tagText: texts.videoTag,
    tagType: 'primary',
    target: '/videos',
    buttonText: texts.videoButton,
    items: () => result.value.videos || [],
    titleOf: (item) => item.title || '',
    descOf: (item) => clipText(item.description || ''),
    meta: videoMeta
  },
  question: {
    key: 'question',
    title: texts.tabQuestion,
    tagText: texts.questionTag,
    tagType: 'warning',
    target: '/questions',
    buttonText: texts.questionButton,
    items: () => result.value.questions || [],
    titleOf: (item) => clipText(item.stem || '', 80),
    descOf: (item) => clipText(item.analysis || item.answer || '', 140),
    meta: questionMeta
  }
}

const groupedResults = computed(() => ['article', 'video', 'question']
  .filter((key) => authStore.canUsePractice || key !== 'question')
  .map((key) => {
  const config = tabConfigMap[key]
  const items = config.items()
  return {
    ...config,
    count: items.length,
    items,
    previewItems: items.slice(0, 4)
  }
  }))

const tabConfig = computed(() => tabConfigMap[activeTab.value] || tabConfigMap.article)
const currentTabItems = computed(() => {
  if (activeTab.value === 'all') return []
  return tabConfig.value.items()
})

const escapeHtml = (value) => String(value || '')
  .replace(/&/g, '&amp;')
  .replace(/</g, '&lt;')
  .replace(/>/g, '&gt;')
  .replace(/"/g, '&quot;')
  .replace(/'/g, '&#39;')

const highlight = (value) => {
  const safe = escapeHtml(value)
  const keyword = currentKeyword.value.trim()
  if (!keyword) return safe
  const pattern = keyword.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
  return safe.replace(new RegExp(`(${pattern})`, 'ig'), '<mark>$1</mark>')
}

const loadRecent = async () => {
  if (!authStore.user?.id) {
    recentList.value = []
    return
  }
  recentList.value = await getRecentSearch(authStore.user.id, 8).catch(() => [])
}

const fetchSearch = async (keyword) => {
  loading.value = true
  try {
    const data = await globalSearch({ keyword, limit: query.limit, userId: authStore.user?.id })
    result.value = {
      ...createDefaultResult(),
      ...data,
      articles: data?.articles || [],
      videos: data?.videos || [],
      questions: data?.questions || []
    }
    await loadRecent()
  } finally {
    loading.value = false
  }
}

const syncRoute = () => {
  const nextQuery = {}
  if (query.keyword.trim()) nextQuery.keyword = query.keyword.trim()
  if (activeTab.value !== 'all') nextQuery.tab = activeTab.value
  router.replace({ path: '/search', query: nextQuery })
}

const searchNow = () => {
  if (!query.keyword.trim()) {
    ElMessage.warning(texts.needKeyword)
    return
  }
  syncRoute()
}

const useKeyword = (keyword) => {
  query.keyword = keyword
  searchNow()
}

const goModule = (path) => router.push(path)

const rebuildIndex = async () => {
  rebuilding.value = true
  try {
    await rebuildSearchIndex()
    ElMessage.success(texts.rebuildSuccess)
    if (query.keyword.trim()) await fetchSearch(query.keyword.trim())
  } finally {
    rebuilding.value = false
  }
}

watch(
  () => [route.query.keyword, route.query.tab],
  async () => {
    const nextKeyword = typeof route.query.keyword === 'string' ? route.query.keyword.trim() : ''
    const nextTab = typeof route.query.tab === 'string' ? route.query.tab : 'all'
    query.keyword = nextKeyword
    const allowedTabs = authStore.canUsePractice ? ['all', 'article', 'video', 'question'] : ['all', 'article', 'video']
    activeTab.value = allowedTabs.includes(nextTab) ? nextTab : 'all'
    if (nextKeyword) {
      await fetchSearch(nextKeyword)
    } else {
      result.value = createDefaultResult()
      await loadRecent()
    }
  },
  { immediate: true }
)

watch(activeTab, (value) => {
  const allowedTabs = authStore.canUsePractice ? ['all', 'article', 'video', 'question'] : ['all', 'article', 'video']
  if (!allowedTabs.includes(value)) return
  const currentRouteTab = typeof route.query.tab === 'string' ? route.query.tab : 'all'
  const keyword = typeof route.query.keyword === 'string' ? route.query.keyword.trim() : ''
  if (value === currentRouteTab) return
  const nextQuery = {}
  if (keyword) nextQuery.keyword = keyword
  if (value !== 'all') nextQuery.tab = value
  router.replace({ path: '/search', query: nextQuery })
})
</script>

<style scoped>
.search-page {
  display: grid;
  gap: 18px;
}

.search-panel-card {
  overflow: hidden;
}

.search-panel {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: center;
  flex-wrap: wrap;
}

.search-panel-main {
  flex: 1;
  min-width: 0;
}

.search-form-row {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.search-input {
  width: min(620px, 100%);
}

.limit-select {
  width: 140px;
}

.search-tips {
  margin-top: 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  color: #64748b;
}

.quick-tag {
  cursor: pointer;
}

.search-panel-side {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.summary-chip {
  min-width: 140px;
  padding: 14px 16px;
  border-radius: 16px;
  background: #f8fbff;
  border: 1px solid #e5eefb;
  display: grid;
  gap: 8px;
}

.summary-chip span {
  font-size: 12px;
  color: #64748b;
}

.summary-chip strong {
  font-size: 18px;
  color: #0f172a;
}

.search-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 18px;
  align-items: start;
}

.search-main,
.search-side {
  display: grid;
  gap: 18px;
}

.search-stat-grid {
  grid-template-columns: repeat(5, minmax(0, 1fr));
}

.simple-stat-card {
  padding-bottom: 18px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 8px;
}

.result-title {
  font-size: 22px;
  font-weight: 800;
  color: #0f172a;
}

.result-subtitle {
  margin-top: 8px;
  color: #64748b;
  font-size: 13px;
}

.result-tabs {
  margin-left: auto;
}

.all-section-list {
  display: grid;
  gap: 18px;
}

.result-section + .result-section {
  padding-top: 6px;
  border-top: 1px solid #eef2ff;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.section-title {
  font-size: 18px;
  font-weight: 800;
  color: #0f172a;
}

.section-subtitle {
  margin-top: 4px;
  color: #64748b;
  font-size: 13px;
}

.result-list {
  display: grid;
  gap: 14px;
}

.result-item {
  padding: 18px 20px;
  border-radius: 20px;
  background: linear-gradient(180deg, #ffffff, #f8fbff);
  border: 1px solid #e5eefb;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.04);
}

.result-item.single-mode {
  padding: 20px 22px;
}

.result-item-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.result-item-meta {
  color: #64748b;
  font-size: 12px;
}

.result-item-title {
  margin-top: 14px;
  font-size: 18px;
  font-weight: 800;
  color: #0f172a;
  line-height: 1.6;
}

.result-item-desc {
  margin-top: 10px;
  color: #475569;
  line-height: 1.9;
}

.result-item-actions {
  margin-top: 14px;
}

.search-empty-wrap {
  padding: 32px 0 20px;
}

.side-card-block {
  position: sticky;
  top: 16px;
}

.side-card-title {
  font-size: 16px;
  font-weight: 800;
  color: #0f172a;
}

.recent-list {
  display: grid;
  gap: 12px;
}

.recent-item {
  width: 100%;
  border: 1px solid #e5eefb;
  background: linear-gradient(180deg, #fff, #f8fbff);
  border-radius: 18px;
  padding: 14px 16px;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  text-align: left;
  cursor: pointer;
}

.recent-keyword {
  font-size: 15px;
  font-weight: 700;
  color: #0f172a;
}

.recent-meta,
.recent-time {
  margin-top: 6px;
  color: #64748b;
  font-size: 12px;
}

.jump-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.jump-card {
  border: 1px solid #dbeafe;
  background: linear-gradient(180deg, #fff, #f8fbff);
  border-radius: 18px;
  padding: 18px 14px;
  display: grid;
  gap: 10px;
  place-items: center;
  cursor: pointer;
  color: #2563eb;
}

.jump-card span {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  background: rgba(37, 99, 235, 0.1);
  font-size: 18px;
}

.jump-card strong {
  color: #0f172a;
}

.search-admin-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

:deep(mark) {
  background: rgba(250, 204, 21, 0.35);
  color: inherit;
  padding: 0 2px;
  border-radius: 4px;
}

@media (max-width: 1200px) {
  .search-body {
    grid-template-columns: 1fr;
  }

  .side-card-block {
    position: static;
  }

  .search-stat-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .search-stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .result-header {
    flex-direction: column;
  }
}

@media (max-width: 640px) {
  .search-form-row {
    flex-direction: column;
    align-items: stretch;
  }

  .search-input,
  .limit-select {
    width: 100%;
  }
}
</style>
