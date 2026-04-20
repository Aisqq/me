<template>
  <div class="page-stack" v-loading="loading">
    <section class="hero-panel page-card">
      <div>
        <div class="hero-kicker">Practice Center</div>
        <h2 class="page-title">题库练习</h2>
        <div class="page-subtitle">按题型与难度筛选重点题目，先完成知识预热，再进入考试，更容易形成稳定的学习节奏。</div>
      </div>
      <div class="hero-actions">
        <el-button type="primary" @click="loadData">刷新题库</el-button>
        <el-button @click="resetQuery">清空筛选</el-button>
        <el-button plain @click="goExam">去在线考试</el-button>
      </div>
    </section>

    <el-card class="page-card compact-card">
      <div class="toolbar filter-toolbar">
        <div class="toolbar-left grow">
          <el-select v-model="query.type" clearable placeholder="题目类型" style="width: 160px">
            <el-option label="单选题" :value="1" />
            <el-option label="多选题" :value="2" />
            <el-option label="判断题" :value="3" />
          </el-select>
          <el-select v-model="query.difficulty" clearable placeholder="难度" style="width: 160px">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </div>
        <div class="toolbar-right">
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="primary" @click="loadData">查询</el-button>
        </div>
      </div>
      <div class="filter-summary">
        <el-tag v-for="item in filterTags" :key="item" round>{{ item }}</el-tag>
        <span v-if="!filterTags.length" class="filter-summary-empty">当前未设置筛选条件，将展示全部可练习题目。</span>
      </div>
    </el-card>

    <div class="stat-grid manage-stat-grid">
      <div v-for="item in statCards" :key="item.label" class="stat-card">
        <div class="label">{{ item.label }}</div>
        <div class="value">{{ item.value }}</div>
        <div class="stat-desc">{{ item.desc }}</div>
      </div>
    </div>

    <section class="question-content-grid">
      <el-card class="page-card">
        <template #header>
          <div class="table-card-header">
            <span>题目列表</span>
            <span class="section-tip">建议先浏览题干和难度，再进入详情查看答案与解析。</span>
          </div>
        </template>
        <div class="table-wrap">
          <el-table :data="tableData" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="stem" label="题干" min-width="320" show-overflow-tooltip />
            <el-table-column label="题型" width="110">
              <template #default="scope">{{ typeText(scope.row.type) }}</template>
            </el-table-column>
            <el-table-column label="难度" width="110">
              <template #default="scope">{{ difficultyText(scope.row.difficulty) }}</template>
            </el-table-column>
            <el-table-column prop="score" label="分值" width="90" />
            <el-table-column label="解析" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.analysis ? 'success' : 'info'" effect="plain">
                  {{ scope.row.analysis ? '已提供' : '暂无' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="scope">
                <el-button link type="primary" @click="showDetail(scope.row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>

      <div class="question-side-stack">
        <el-card class="page-card compact-card">
          <template #header>
            <div class="table-card-header">
              <span>当前筛选分析</span>
              <span class="section-tip">帮助你快速判断本轮练习重心。</span>
            </div>
          </template>
          <div class="summary-list">
            <div v-for="item in summaryCards" :key="item.label" class="summary-item">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
              <small>{{ item.desc }}</small>
            </div>
          </div>
        </el-card>

        <el-card class="page-card compact-card">
          <template #header>
            <div class="table-card-header">
              <span>学习建议</span>
              <span class="section-tip">练习后可直接进入考试检验掌握情况。</span>
            </div>
          </template>
          <div class="roadmap-list">
            <div v-for="item in roadmapItems" :key="item.step" class="roadmap-item">
              <div class="roadmap-step">{{ item.step }}</div>
              <div>
                <div class="roadmap-title">{{ item.title }}</div>
                <div class="roadmap-desc">{{ item.desc }}</div>
              </div>
            </div>
          </div>
          <el-button type="primary" class="full-btn" @click="goExam">开始模拟考试</el-button>
        </el-card>
      </div>
    </section>

    <el-dialog v-model="detailVisible" width="760px" title="题目详情">
      <div v-if="detailData" class="detail-wrap">
        <div class="detail-header">
          <h3 class="detail-title">{{ detailData.stem }}</h3>
          <div class="detail-tags">
            <el-tag>{{ typeText(detailData.type) }}</el-tag>
            <el-tag type="warning">{{ difficultyText(detailData.difficulty) }}</el-tag>
            <el-tag type="success">{{ detailData.score || 0 }} 分</el-tag>
          </div>
        </div>

        <div class="detail-section">
          <div class="detail-label">选项内容</div>
          <div v-if="detailOptions.length" class="detail-option-list">
            <div v-for="option in detailOptions" :key="option.label" class="detail-option-item">
              <span class="detail-option-label">{{ option.label }}</span>
              <span class="detail-option-content">{{ option.content }}</span>
            </div>
          </div>
          <pre v-else class="question-json">{{ detailData.optionsJson || '暂无选项数据' }}</pre>
        </div>

        <div class="detail-section result-section">
          <div class="detail-label">参考答案</div>
          <div class="answer-chip-row">
            <el-tag v-for="item in detailAnswerList" :key="item" type="success" effect="dark">{{ item }}</el-tag>
            <span v-if="!detailAnswerList.length" class="detail-muted">暂无答案</span>
          </div>
          <div class="analysis-box"><b>解析：</b>{{ detailData.analysis || '暂无解析' }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getQuestionPage } from '@/api/question'

const router = useRouter()
const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 10, type: null, difficulty: null })
const tableData = ref([])
const detailVisible = ref(false)
const detailData = ref(null)

const roadmapItems = [
  { step: '01', title: '筛选题目', desc: '按题型和难度锁定本轮要训练的知识范围。' },
  { step: '02', title: '查看解析', desc: '通过详情页理解答案依据与易错点。' },
  { step: '03', title: '进入考试', desc: '把本轮练习内容转为正式测试，检查吸收情况。' }
]

const statCards = computed(() => {
  const total = tableData.value.length
  const single = tableData.value.filter((item) => item.type === 1).length
  const multiple = tableData.value.filter((item) => item.type === 2).length
  const judge = tableData.value.filter((item) => item.type === 3).length
  return [
    { label: '当前题目', value: total, desc: '符合当前筛选条件的题目数量。' },
    { label: '单选题', value: single, desc: '适合快速验证基础知识点。' },
    { label: '多选题', value: multiple, desc: '适合提升综合判断能力。' },
    { label: '判断题', value: judge, desc: '适合巩固关键法条概念。' }
  ]
})

const summaryCards = computed(() => {
  const totalScore = tableData.value.reduce((sum, item) => sum + Number(item.score || 0), 0)
  const hardCount = tableData.value.filter((item) => item.difficulty === 3).length
  const withAnalysisCount = tableData.value.filter((item) => !!item.analysis).length
  return [
    { label: '平均分值', value: tableData.value.length ? `${(totalScore / tableData.value.length).toFixed(1)} 分` : '0 分', desc: '用于估算本轮题目的整体强度。' },
    { label: '困难题占比', value: tableData.value.length ? `${Math.round((hardCount / tableData.value.length) * 100)}%` : '0%', desc: '占比越高，越建议先做预热练习。' },
    { label: '含解析题目', value: `${withAnalysisCount} 题`, desc: '优先查看带解析的题目，可提升复盘效率。' }
  ]
})

const filterTags = computed(() => {
  const tags = []
  if (query.type) tags.push(`题型：${typeText(query.type)}`)
  if (query.difficulty) tags.push(`难度：${difficultyText(query.difficulty)}`)
  return tags
})

const detailOptions = computed(() => parseOptions(detailData.value?.optionsJson))
const detailAnswerList = computed(() => String(detailData.value?.answer || '').split(',').filter(Boolean))

const typeText = (type) => ({ 1: '单选题', 2: '多选题', 3: '判断题' }[type] || '未知')
const difficultyText = (difficulty) => ({ 1: '简单', 2: '中等', 3: '困难' }[difficulty] || '未知')

const parseOptions = (optionsJson) => {
  if (!optionsJson) return []
  if (Array.isArray(optionsJson)) return optionsJson.map((item, index) => normalizeOption(item, index))
  try {
    const parsed = JSON.parse(optionsJson)
    if (Array.isArray(parsed)) return parsed.map((item, index) => normalizeOption(item, index))
    if (parsed && typeof parsed === 'object') {
      return Object.entries(parsed).map(([label, content]) => ({ label, content: String(content || '') }))
    }
  } catch (error) {
    return []
  }
  return []
}

const normalizeOption = (item, index) => {
  if (typeof item === 'string') {
    return { label: String.fromCharCode(65 + index), content: item }
  }
  return {
    label: item?.label || item?.key || String.fromCharCode(65 + index),
    content: item?.content || item?.value || item?.text || ''
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getQuestionPage(query)
    tableData.value = res.records || []
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.type = null
  query.difficulty = null
  loadData()
}

const showDetail = (row) => {
  detailData.value = row
  detailVisible.value = true
}

const goExam = () => router.push('/exams')

onMounted(loadData)
</script>

<style scoped>
.hero-panel {
  padding: 24px;
}

.hero-kicker {
  letter-spacing: 0.14em;
  text-transform: uppercase;
  font-size: 11px;
  color: #b45309;
}

.hero-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 18px;
}

.grow {
  flex: 1;
}

.filter-summary {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 14px;
}

.filter-summary-empty,
.stat-desc,
.roadmap-desc,
.summary-item small {
  color: #64748b;
  font-size: 13px;
  line-height: 1.75;
}

.manage-stat-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.question-content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) 320px;
  gap: 18px;
  align-items: start;
}

.table-wrap {
  overflow-x: auto;
}

.question-side-stack,
.summary-list,
.roadmap-list {
  display: grid;
  gap: 16px;
}

.summary-item {
  padding: 16px;
  border-radius: 18px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
  display: grid;
  gap: 8px;
}

.summary-item span {
  color: #64748b;
}

.summary-item strong {
  font-size: 22px;
  color: #0f172a;
}

.roadmap-item {
  display: grid;
  grid-template-columns: 46px minmax(0, 1fr);
  gap: 12px;
  align-items: start;
}

.roadmap-step {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  border-radius: 16px;
  background: rgba(30, 58, 138, 0.08);
  color: #1e3a8a;
  font-weight: 800;
}

.roadmap-title,
.detail-title {
  color: #0f172a;
  font-weight: 700;
}

.full-btn {
  width: 100%;
}

.detail-wrap {
  color: #334155;
  line-height: 1.8;
}

.detail-header {
  display: grid;
  gap: 12px;
}

.detail-title {
  margin: 0;
  font-size: 22px;
}

.detail-tags,
.answer-chip-row {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.detail-section + .detail-section {
  margin-top: 20px;
}

.detail-label {
  margin-bottom: 12px;
  font-size: 13px;
  font-weight: 700;
  color: #475569;
}

.detail-option-list {
  display: grid;
  gap: 12px;
}

.detail-option-item {
  display: grid;
  grid-template-columns: 36px minmax(0, 1fr);
  gap: 12px;
  padding: 14px 16px;
  border-radius: 16px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
}

.detail-option-label {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: rgba(30, 58, 138, 0.08);
  color: #1e3a8a;
  font-weight: 800;
}

.question-json,
.analysis-box {
  padding: 14px 16px;
  border-radius: 14px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
  white-space: pre-wrap;
  word-break: break-word;
}

.detail-muted {
  color: #94a3b8;
}

@media (max-width: 1280px) {
  .manage-stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .question-content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .manage-stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
