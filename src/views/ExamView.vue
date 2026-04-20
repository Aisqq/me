<template>
  <div class="exam-page">
    <section class="hero-panel page-card">
      <div>
        <div class="hero-kicker">Exam Center</div>
        <h2 class="page-title">在线考试</h2>
        <div class="page-subtitle">先选择分类生成试卷，再通过答题卡掌握进度；提交后可立刻查看成绩、正确答案与解析。</div>
      </div>
      <div class="hero-metrics">
        <div class="hero-metric"><span>历史考试</span><strong>{{ list.length }}</strong></div>
        <div class="hero-metric"><span>平均成绩</span><strong>{{ averageScoreText }}</strong></div>
        <div class="hero-metric"><span>当前进度</span><strong>{{ detail.exam ? `${progressPercent}%` : '未开始' }}</strong></div>
      </div>
    </section>

    <div class="exam-top-grid">
      <el-card class="page-card start-card">
        <template #header>
          <div class="table-card-header">
            <span>开始新考试</span>
            <span class="section-tip">选择题库分类和题量后生成一套新的试卷。</span>
          </div>
        </template>

        <el-form :model="generateForm" label-width="88px" class="generate-form">
          <el-form-item label="当前用户">
            <el-input :model-value="String(generateForm.userId || '')" disabled />
          </el-form-item>
          <el-form-item label="练习分类">
            <el-select v-model="generateForm.categoryId" placeholder="请选择题库分类" style="width: 100%">
              <el-option v-for="item in categoryOptions" :key="item.id" :label="item.label" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="题目数量">
            <el-input-number v-model="generateForm.questionCount" :min="1" :max="50" style="width: 100%" />
            <div class="quick-count-row">
              <el-tag
                v-for="count in quickCounts"
                :key="count"
                class="count-chip"
                :effect="generateForm.questionCount === count ? 'dark' : 'plain'"
                @click="generateForm.questionCount = count"
              >
                {{ count }} 题
              </el-tag>
            </div>
          </el-form-item>
          <div class="generate-summary">
            <div class="generate-summary-item">
              <span>当前分类</span>
              <strong>{{ generateCategoryName || '请选择分类' }}</strong>
            </div>
            <div class="generate-summary-item">
              <span>预计题量</span>
              <strong>{{ generateForm.questionCount || 0 }} 题</strong>
            </div>
          </div>
          <el-button type="primary" size="large" class="full-btn" :disabled="!generateForm.categoryId" @click="generate">
            开始考试
          </el-button>
        </el-form>
      </el-card>

      <el-card class="page-card history-card">
        <template #header>
          <div class="table-card-header">
            <span>我的考试记录</span>
            <el-button text @click="loadList">刷新</el-button>
          </div>
        </template>

        <div class="history-list">
          <div
            v-for="item in list"
            :key="item.id"
            class="history-item"
            :class="{ active: detail.exam?.id === item.id }"
            @click="loadDetail(item.id)"
          >
            <div class="history-main">
              <div class="history-title">考试 #{{ item.id }}</div>
              <div class="history-meta">{{ item.createdAt || item.startAt }} · {{ statusText(item.status) }}</div>
            </div>
            <div class="history-side">
              <el-tag :type="statusTag(item.status)">{{ statusText(item.status) }}</el-tag>
              <div class="history-score">{{ item.score ?? 0 }} 分</div>
            </div>
          </div>
          <el-empty v-if="!list.length" description="暂无考试记录" />
        </div>
      </el-card>
    </div>

    <el-card class="page-card exam-workspace">
      <template #header>
        <div class="workspace-head">
          <div>
            <div class="workspace-title">{{ detail.exam ? `试卷 #${detail.exam.id}` : '尚未进入考试' }}</div>
            <div class="workspace-subtitle">
              {{ detail.exam
                ? (isSubmitted ? '本场考试已完成，可复盘答案和解析。' : '请按顺序答题，未答题目可通过右侧答题卡快速定位。')
                : '请先生成新试卷，或从右上方历史考试中选择一场。' }}
            </div>
          </div>
          <div v-if="detail.exam" class="workspace-stats">
            <div class="workspace-stat"><span class="stat-label">答题进度</span><span class="stat-value">{{ answeredCount }}/{{ questionCount }}</span></div>
            <div class="workspace-stat"><span class="stat-label">完成率</span><span class="stat-value">{{ progressPercent }}%</span></div>
            <div class="workspace-stat"><span class="stat-label">用时</span><span class="stat-value">{{ timerText }}</span></div>
            <div v-if="isSubmitted" class="workspace-stat"><span class="stat-label">成绩</span><span class="stat-value">{{ detail.exam.score }}/{{ detail.exam.totalScore }}</span></div>
          </div>
        </div>
      </template>

      <el-empty v-if="!detail.exam" description="请先生成或选择一场考试" />

      <div v-else class="exam-layout">
        <div class="question-panel">
          <div class="progress-strip">
            <div class="progress-strip-bar"><div class="progress-strip-inner" :style="{ width: `${progressPercent}%` }"></div></div>
            <span>{{ progressPercent }}%</span>
          </div>

          <div class="question-topbar">
            <div class="question-order">第 {{ currentIndex + 1 }} 题 / 共 {{ questionCount }} 题</div>
            <div class="question-badges">
              <el-tag>{{ currentQuestionTypeLabel }}</el-tag>
              <el-tag type="warning">{{ currentQuestion?.qScore || 0 }} 分</el-tag>
              <el-tag :type="currentQuestionAnswered ? 'success' : 'info'">{{ currentQuestionAnswered ? '已作答' : '未作答' }}</el-tag>
              <el-tag v-if="isSubmitted" :type="currentQuestion?.correct === 1 ? 'success' : 'danger'">
                {{ currentQuestion?.correct === 1 ? '回答正确' : '回答错误' }}
              </el-tag>
            </div>
          </div>

          <div v-if="currentQuestion" class="question-card">
            <div class="question-help">
              <span>{{ questionHelperText }}</span>
              <strong>{{ selectedCategoryName || '当前分类' }}</strong>
            </div>
            <div class="question-stem">{{ currentQuestion.stem }}</div>

            <div class="option-list">
              <label
                v-for="option in questionOptions(currentQuestion)"
                :key="option.label"
                class="option-item"
                :class="{ selected: optionSelected(currentQuestion, option.label), disabled: isSubmitted }"
              >
                <input
                  :type="questionType(currentQuestion) === 'multiple' ? 'checkbox' : 'radio'"
                  :name="`question-${currentQuestion.questionId}`"
                  :value="option.label"
                  :checked="optionSelected(currentQuestion, option.label)"
                  :disabled="isSubmitted"
                  @change="handleOptionChange(currentQuestion, option.label)"
                />
                <span class="option-label">{{ option.label }}</span>
                <span class="option-content">{{ option.content }}</span>
              </label>
            </div>

            <div v-if="isSubmitted" class="answer-result">
              <div><b>你的答案：</b>{{ displayUserAnswer(currentQuestion) || '未作答' }}</div>
              <div><b>正确答案：</b>{{ currentQuestion.answer }}</div>
              <div><b>解析：</b>{{ currentQuestion.analysis || '暂无解析' }}</div>
            </div>
          </div>

          <div class="question-actions">
            <el-button @click="prevQuestion" :disabled="currentIndex === 0">上一题</el-button>
            <el-button @click="nextQuestion" :disabled="currentIndex === questionCount - 1">下一题</el-button>
            <el-button type="success" @click="submit" :disabled="isSubmitted">提交试卷</el-button>
          </div>
        </div>

        <div class="answer-sheet">
          <div class="sheet-card summary-card">
            <div class="sheet-title">考试概览</div>
            <div class="summary-grid">
              <div><span>总分</span><b>{{ detail.exam.totalScore }}</b></div>
              <div><span>及格线</span><b>{{ detail.exam.passScore }}</b></div>
              <div><span>已答</span><b>{{ answeredCount }}</b></div>
              <div><span>剩余</span><b>{{ unansweredCount }}</b></div>
            </div>
          </div>

          <div class="sheet-card">
            <div class="sheet-title">答题卡</div>
            <div class="legend-row">
              <span class="legend-item"><i class="legend-dot active"></i>当前题</span>
              <span class="legend-item"><i class="legend-dot done"></i>已作答</span>
              <span v-if="isSubmitted" class="legend-item"><i class="legend-dot correct"></i>正确</span>
              <span v-if="isSubmitted" class="legend-item"><i class="legend-dot wrong"></i>错误</span>
            </div>
            <div class="sheet-grid">
              <button v-for="(item, index) in detail.items" :key="item.questionId" class="sheet-btn" :class="sheetButtonClass(item, index)" @click="currentIndex = index">
                {{ index + 1 }}
              </button>
            </div>
          </div>

          <div class="sheet-card guide-card">
            <div class="sheet-title">考试提示</div>
            <div class="guide-list">
              <div v-for="item in examGuides" :key="item.title" class="guide-item">
                <strong>{{ item.title }}</strong>
                <span>{{ item.desc }}</span>
              </div>
            </div>
          </div>

          <div v-if="isSubmitted" class="sheet-card result-card">
            <div class="sheet-title">成绩结果</div>
            <div class="result-score">{{ detail.exam.score }} / {{ detail.exam.totalScore }}</div>
            <div class="result-subtitle">正确率 {{ accuracyText }}</div>
            <el-tag :type="detail.exam.passed === 1 ? 'success' : 'danger'" size="large">
              {{ detail.exam.passed === 1 ? '考试通过' : '未通过' }}
            </el-tag>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { generateExam, getExamDetail, getExamPage, submitExam } from '@/api/exam'
import { getCategoryTree } from '@/api/system'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const quickCounts = [5, 10, 20]
const examGuides = [
  { title: '先完成容易题', desc: '优先拿稳基础分，再回头处理犹豫题目。' },
  { title: '善用答题卡', desc: '右侧答题卡可快速跳转到未作答或需复查的题目。' },
  { title: '提交前检查', desc: '如果还有未答题，系统会在提交前再次提醒。' }
]

const generateForm = reactive({ userId: authStore.user?.id, categoryId: null, questionCount: 5 })
const query = reactive({ userId: authStore.user?.id, pageNum: 1, pageSize: 10 })
const list = ref([])
const detail = ref({ exam: null, items: [] })
const categoryOptions = ref([])
const currentIndex = ref(0)
const answers = reactive({})
const timerText = ref('00:00:00')
let timer = null

const questionCount = computed(() => detail.value.items?.length || 0)
const isSubmitted = computed(() => detail.value.exam?.status !== 0)
const currentQuestion = computed(() => detail.value.items?.[currentIndex.value] || null)
const answeredCount = computed(() =>
  (detail.value.items || []).filter((item) => {
    const value = answers[item.questionId]
    return Array.isArray(value) ? value.length > 0 : !!value
  }).length
)
const unansweredCount = computed(() => Math.max(0, questionCount.value - answeredCount.value))
const progressPercent = computed(() => (questionCount.value ? Math.round((answeredCount.value / questionCount.value) * 100) : 0))
const currentQuestionAnswered = computed(() => {
  if (!currentQuestion.value) return false
  const value = answers[currentQuestion.value.questionId]
  return Array.isArray(value) ? value.length > 0 : !!value
})
const currentQuestionTypeLabel = computed(() => {
  const type = questionType(currentQuestion.value)
  if (type === 'multiple') return '多选题'
  if (type === 'judge') return '判断题'
  return '单选题'
})
const questionHelperText = computed(() => (isSubmitted.value ? '考试已提交，当前题目可查看正确答案与解析。' : '请选择最符合题意的答案，作答结果会实时记录。'))
const activeCategoryId = computed(() => detail.value.exam?.categoryId || generateForm.categoryId)
const generateCategoryName = computed(() => categoryOptions.value.find((item) => item.id === generateForm.categoryId)?.label || '')
const selectedCategoryName = computed(() => categoryOptions.value.find((item) => item.id === activeCategoryId.value)?.label || '')
const averageScoreText = computed(() => {
  const submittedList = list.value.filter((item) => item.status === 1 && item.score != null)
  if (!submittedList.length) return '0 分'
  const average = submittedList.reduce((sum, item) => sum + Number(item.score || 0), 0) / submittedList.length
  return `${average.toFixed(1)} 分`
})
const accuracyText = computed(() => {
  if (!isSubmitted.value || !questionCount.value) return '0%'
  const correctCount = (detail.value.items || []).filter((item) => item.correct === 1).length
  return `${Math.round((correctCount / questionCount.value) * 100)}%`
})

const statusText = (status) => ['进行中', '已提交', '已超时'][status] || '未知'
const statusTag = (status) => (status === 0 ? 'warning' : status === 1 ? 'success' : 'info')

const parseOptions = (optionsJson) => {
  if (!optionsJson) return []
  if (Array.isArray(optionsJson)) return optionsJson
  try {
    return JSON.parse(optionsJson)
  } catch (error) {
    return []
  }
}

const questionOptions = (item) => parseOptions(item?.optionsJson)

const questionType = (item) => {
  if (!item) return 'single'
  const options = questionOptions(item)
  const labels = options.map((option) => option.label)
  if (labels.includes('T') && labels.includes('F')) return 'judge'
  if ((item.answer || '').includes(',')) return 'multiple'
  return 'single'
}

const normalizeAnswer = (item, rawAnswer) => {
  if (questionType(item) === 'multiple') {
    if (!rawAnswer) return []
    if (Array.isArray(rawAnswer)) return rawAnswer
    return String(rawAnswer).split(',').filter(Boolean)
  }
  return rawAnswer || ''
}

const fillAnswers = () => {
  Object.keys(answers).forEach((key) => delete answers[key])
  ;(detail.value.items || []).forEach((item) => {
    answers[item.questionId] = normalizeAnswer(item, item.userAnswer)
  })
}

const optionSelected = (item, label) => {
  const value = answers[item.questionId]
  return Array.isArray(value) ? value.includes(label) : value === label
}

const setSingleAnswer = (item, value) => {
  answers[item.questionId] = value
}

const toggleMultipleAnswer = (item, value) => {
  const current = new Set(Array.isArray(answers[item.questionId]) ? answers[item.questionId] : [])
  if (current.has(value)) current.delete(value)
  else current.add(value)
  answers[item.questionId] = Array.from(current).sort()
}

const handleOptionChange = (item, value) => {
  if (questionType(item) === 'multiple') {
    toggleMultipleAnswer(item, value)
    return
  }
  setSingleAnswer(item, value)
}

const displayUserAnswer = (item) => {
  const value = answers[item.questionId]
  return Array.isArray(value) ? value.join(',') : value
}

const formatAnswer = (item) => {
  const value = answers[item.questionId]
  return Array.isArray(value) ? value.slice().sort().join(',') : value || ''
}

const sheetButtonClass = (item, index) => ({
  active: currentIndex.value === index,
  done: Array.isArray(answers[item.questionId]) ? answers[item.questionId].length > 0 : !!answers[item.questionId],
  correct: isSubmitted.value && item.correct === 1,
  wrong: isSubmitted.value && item.correct === 0
})

const flattenCategories = (nodes, level = 0) => nodes.flatMap((node) => {
  const current = { id: node.id, label: `${level ? `${'— '.repeat(level)}` : ''}${node.name}` }
  return [current, ...flattenCategories(node.children || [], level + 1)]
})

const loadCategories = async () => {
  const tree = await getCategoryTree({ type: 3, enabled: 1 }).catch(() => [])
  categoryOptions.value = flattenCategories(tree || [])
  if (!generateForm.categoryId && categoryOptions.value.length) {
    generateForm.categoryId = categoryOptions.value[0].id
  }
}

const loadList = async () => {
  query.userId = authStore.user?.id
  const res = await getExamPage(query)
  list.value = res.records || []
}

const resetTimer = () => {
  if (timer) clearInterval(timer)
  if (!detail.value.exam?.startAt) {
    timerText.value = '00:00:00'
    return
  }

  const updateTimer = () => {
    const start = new Date(detail.value.exam.startAt.replace(' ', 'T'))
    const end = detail.value.exam.submitAt ? new Date(detail.value.exam.submitAt.replace(' ', 'T')) : new Date()
    const diff = Math.max(0, Math.floor((end.getTime() - start.getTime()) / 1000))
    const hh = String(Math.floor(diff / 3600)).padStart(2, '0')
    const mm = String(Math.floor((diff % 3600) / 60)).padStart(2, '0')
    const ss = String(diff % 60).padStart(2, '0')
    timerText.value = `${hh}:${mm}:${ss}`
  }

  updateTimer()
  if (!isSubmitted.value) timer = setInterval(updateTimer, 1000)
}

const loadDetail = async (id) => {
  detail.value = await getExamDetail(id)
  currentIndex.value = 0
  fillAnswers()
  resetTimer()
}

const generate = async () => {
  generateForm.userId = authStore.user?.id
  if (!generateForm.categoryId) {
    ElMessage.warning('请先选择题库分类')
    return
  }
  detail.value = await generateExam(generateForm)
  currentIndex.value = 0
  fillAnswers()
  resetTimer()
  ElMessage.success('考试已生成，请开始作答')
  await loadList()
}

const prevQuestion = () => {
  if (currentIndex.value > 0) currentIndex.value -= 1
}

const nextQuestion = () => {
  if (currentIndex.value < questionCount.value - 1) currentIndex.value += 1
}

const submit = async () => {
  if (!detail.value.exam) return
  const confirmMessage = unansweredCount.value
    ? `当前还有 ${unansweredCount.value} 题未作答，确定现在提交试卷吗？`
    : '确定提交试卷吗？提交后将立即统计成绩。'
  await ElMessageBox.confirm(confirmMessage, '提交确认', { type: 'warning' })
  const payload = {
    examId: detail.value.exam.id,
    answers: (detail.value.items || []).map((item) => ({ questionId: item.questionId, answer: formatAnswer(item) }))
  }
  detail.value = await submitExam(payload)
  fillAnswers()
  resetTimer()
  ElMessage.success('考试提交成功')
  await loadList()
}

onMounted(async () => {
  await Promise.all([loadCategories(), loadList()])
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.exam-page {
  display: grid;
  gap: 18px;
}

.hero-panel {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(280px, 0.8fr);
  gap: 18px;
  padding: 24px;
}

.hero-kicker {
  letter-spacing: 0.14em;
  text-transform: uppercase;
  font-size: 11px;
  color: #b45309;
}

.hero-metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.hero-metric {
  padding: 18px;
  border-radius: 20px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
  display: grid;
  gap: 10px;
}

.hero-metric span,
.history-meta,
.workspace-subtitle,
.stat-label,
.question-help,
.guide-item span,
.result-subtitle {
  font-size: 12px;
  color: #64748b;
}

.hero-metric strong,
.result-score {
  font-family: 'EB Garamond', serif;
  font-size: 32px;
  color: #0f172a;
}

.exam-top-grid {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 16px;
}

.generate-form :deep(.el-input-number) {
  width: 100%;
}

.quick-count-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 12px;
}

.count-chip {
  cursor: pointer;
}

.generate-summary {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.generate-summary-item,
.workspace-stat,
.summary-grid > div,
.sheet-card {
  padding: 14px;
  border-radius: 16px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
}

.generate-summary-item,
.summary-grid > div,
.workspace-stat {
  display: grid;
  gap: 8px;
}

.generate-summary-item strong,
.summary-grid b,
.stat-value {
  color: #0f172a;
  font-weight: 700;
}

.full-btn {
  width: 100%;
}

.history-list {
  display: grid;
  gap: 12px;
  max-height: 360px;
  overflow: auto;
}

.history-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  border-radius: 16px;
  border: 1px solid rgba(15, 23, 42, 0.06);
  background: #f8fafc;
  cursor: pointer;
  transition: 0.2s ease;
}

.history-item:hover {
  transform: translateY(-1px);
}

.history-item.active {
  border-color: rgba(180, 83, 9, 0.3);
  background: #fffaf5;
}

.history-title,
.workspace-title,
.question-order,
.sheet-title,
.guide-item strong {
  color: #0f172a;
  font-weight: 700;
}

.history-side,
.answer-sheet,
.guide-list {
  display: grid;
  gap: 8px;
}

.history-score {
  color: #1e3a8a;
  font-weight: 700;
}

.workspace-head,
.question-topbar,
.question-actions,
.legend-row,
.question-badges {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.workspace-head,
.question-topbar {
  justify-content: space-between;
  align-items: center;
}

.workspace-stats,
.summary-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.exam-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 18px;
}

.question-panel {
  display: grid;
  gap: 16px;
}

.progress-strip {
  display: flex;
  align-items: center;
  gap: 12px;
}

.progress-strip-bar {
  flex: 1;
  height: 10px;
  border-radius: 999px;
  background: #e5eefb;
  overflow: hidden;
}

.progress-strip-inner {
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #1e3a8a, #b45309);
}

.progress-strip span {
  font-size: 13px;
  font-weight: 700;
  color: #1e3a8a;
}

.question-card {
  padding: 24px;
  border-radius: 24px;
  background: linear-gradient(180deg, #ffffff, #f8fafc);
  border: 1px solid rgba(15, 23, 42, 0.06);
}

.question-help {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.question-help strong {
  color: #1e3a8a;
}

.question-stem {
  margin: 16px 0 20px;
  font-size: 24px;
  line-height: 1.7;
  font-weight: 700;
  color: #0f172a;
}

.option-list {
  display: grid;
  gap: 12px;
}

.option-item {
  display: grid;
  grid-template-columns: 20px 32px 1fr;
  gap: 12px;
  align-items: center;
  padding: 16px 18px;
  border-radius: 18px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  background: #fff;
  cursor: pointer;
  transition: 0.2s ease;
}

.option-item:hover {
  border-color: rgba(30, 58, 138, 0.24);
}

.option-item.selected {
  border-color: #1e3a8a;
  background: #f8fafc;
}

.option-item.disabled {
  cursor: default;
}

.option-item input {
  margin: 0;
}

.option-label {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(30, 58, 138, 0.08);
  color: #1e3a8a;
  font-weight: 800;
}

.option-content,
.answer-result {
  line-height: 1.8;
  color: #334155;
}

.answer-result {
  margin-top: 18px;
  padding: 16px 18px;
  border-radius: 16px;
  background: #f8fafc;
  border: 1px dashed rgba(180, 83, 9, 0.3);
  display: grid;
  gap: 10px;
}

.question-actions {
  justify-content: flex-end;
}

.sheet-title {
  margin-bottom: 14px;
}

.legend-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #64748b;
  font-size: 12px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}

.legend-dot.active { background: #1e3a8a; }
.legend-dot.done { background: #0ea5e9; }
.legend-dot.correct { background: #16a34a; }
.legend-dot.wrong { background: #dc2626; }

.sheet-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
}

.sheet-btn {
  height: 42px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  border-radius: 12px;
  background: #fff;
  cursor: pointer;
  font-weight: 700;
  color: #475569;
}

.sheet-btn.active {
  background: #1e3a8a;
  color: #fff;
  border-color: #1e3a8a;
}

.sheet-btn.done {
  background: #e0f2fe;
  color: #0369a1;
}

.sheet-btn.correct {
  background: #dcfce7;
  color: #166534;
  border-color: #86efac;
}

.sheet-btn.wrong {
  background: #fee2e2;
  color: #b91c1c;
  border-color: #fca5a5;
}

.result-card {
  text-align: center;
}

@media (max-width: 1200px) {
  .hero-panel,
  .exam-top-grid,
  .exam-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .hero-metrics,
  .generate-summary,
  .summary-grid,
  .sheet-grid,
  .workspace-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .workspace-head,
  .question-actions {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
