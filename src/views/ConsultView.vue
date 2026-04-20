<template>
  <div class="page-stack" v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">在线咨询</h2>
        <div class="page-subtitle">
          {{ authStore.isAdmin
            ? '集中处理咨询工单、分配处理人并持续跟进回复状态。'
            : '提交你的法律问题，并随时查看管理员回复与处理进度。' }}
        </div>
      </div>
      <el-button type="primary" @click="openCreate">{{ authStore.isAdmin ? '新建工单' : '发起咨询' }}</el-button>
    </div>

    <div class="stat-grid consult-stat-grid" :style="`grid-template-columns: repeat(${authStore.isAdmin ? 5 : 4}, minmax(0, 1fr));`">
      <div v-for="item in statCards" :key="item.label" class="stat-card">
        <div class="label">{{ item.label }}</div>
        <div class="value">{{ item.value }}</div>
        <div class="stat-desc">{{ item.desc }}</div>
      </div>
    </div>

    <el-card class="page-card compact-card">
      <div class="toolbar filter-toolbar">
        <div class="toolbar-left grow">
          <el-input v-model.trim="query.keyword" clearable placeholder="搜索问题内容" />
          <el-select v-model="query.status" clearable placeholder="工单状态" style="width: 150px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已关闭" :value="3" />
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
          <span>{{ authStore.isAdmin ? '咨询工单列表' : '我的咨询记录' }}</span>
          <span class="section-tip">{{ authStore.isAdmin ? '建议优先处理待处理和处理中工单。' : '可查看自己提交问题的当前处理状态。' }}</span>
        </div>
      </template>
      <div class="table-wrap">
        <el-table :data="tableData" stripe>
          <el-table-column prop="id" label="ID" width="90" />
          <el-table-column prop="question" label="问题描述" min-width="300" show-overflow-tooltip />
          <el-table-column prop="handlerId" label="处理人" width="100" />
          <el-table-column label="状态" width="110">
            <template #default="scope">
              <el-tag :type="statusType(scope.row.status)">{{ statusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="170" />
          <el-table-column label="操作" width="300" fixed="right">
            <template #default="scope">
              <el-button link type="primary" @click="showDetail(scope.row)">详情</el-button>
              <el-button v-if="authStore.isAdmin" link type="success" @click="assign(scope.row)">分配给我</el-button>
              <el-button link type="warning" @click="reply(scope.row)">回复</el-button>
              <el-button v-if="authStore.isAdmin" link type="danger" @click="finish(scope.row)">完成</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <el-dialog v-model="createVisible" title="创建咨询工单" width="560px">
      <el-form :model="createForm" label-width="90px">
        <el-form-item label="咨询分类">
          <el-select v-model="createForm.categoryId" placeholder="请选择咨询分类" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.id" :label="item.label" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="提交人">
          <el-input :model-value="authStore.username" disabled />
        </el-form-item>
        <el-form-item label="问题内容">
          <el-input v-model="createForm.question" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="工单详情" width="820px">
      <div v-if="detailData.ticket" class="detail-wrap">
        <div class="detail-ticket-card">
          <div class="detail-ticket-title">{{ detailData.ticket.question }}</div>
          <div class="detail-ticket-meta">
            <span>状态：{{ statusText(detailData.ticket.status) }}</span>
            <span>工单 ID：{{ detailData.ticket.id }}</span>
            <span>处理人：{{ detailData.ticket.handlerId || '未分配' }}</span>
          </div>
        </div>
        <el-timeline>
          <el-timeline-item v-for="msg in detailData.messages || []" :key="msg.id" :timestamp="msg.createdAt">
            <div class="timeline-author">{{ msg.senderType === 1 ? '用户' : '管理员' }} {{ msg.senderId }}</div>
            <div class="timeline-content">{{ msg.content }}</div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { assignConsult, createTicket, getConsultDetail, getConsultPage, getConsultStats, replyConsult, updateConsultStatus } from '@/api/consult'
import { getCategoryTree } from '@/api/system'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: null, userId: authStore.isAdmin ? null : authStore.user?.id })
const tableData = ref([])
const stats = ref({ total: 0, pending: 0, processing: 0, completed: 0, timelyRate: 0 })
const createVisible = ref(false)
const detailVisible = ref(false)
const categoryOptions = ref([])
const createForm = reactive({ userId: authStore.user?.id, categoryId: null, question: '' })
const detailData = ref({})

const statCards = computed(() => {
  if (authStore.isAdmin) {
    return [
      { label: '工单总数', value: stats.value.total || 0, desc: '当前平台咨询工单总量。' },
      { label: '待处理', value: stats.value.pending || 0, desc: '建议优先安排首次响应。' },
      { label: '处理中', value: stats.value.processing || 0, desc: '仍需持续跟进的工单。' },
      { label: '已完成', value: stats.value.completed || 0, desc: '已处理结束的咨询工单。' },
      { label: '24h 响应率', value: `${Number(stats.value.timelyRate || 0).toFixed(2)}%`, desc: '衡量后台服务效率的重要指标。' }
    ]
  }

  return [
    { label: '我的工单', value: stats.value.total || 0, desc: '我提交的全部咨询记录。' },
    { label: '待处理', value: stats.value.pending || 0, desc: '等待管理员开始处理。' },
    { label: '处理中', value: stats.value.processing || 0, desc: '管理员正在跟进中。' },
    { label: '已完成', value: stats.value.completed || 0, desc: '已得到完整回复或处理结束。' }
  ]
})

const statusText = (status) => ({ 0: '待处理', 1: '处理中', 2: '已完成', 3: '已关闭' }[status] || '未知')
const statusType = (status) => (status === 0 ? 'warning' : status === 1 ? 'primary' : status === 2 ? 'success' : 'info')

const loadData = async () => {
  loading.value = true
  try {
    query.userId = authStore.isAdmin ? null : authStore.user?.id
    const pageRes = await getConsultPage(query)
    tableData.value = pageRes.records || []

    if (authStore.isAdmin) {
      stats.value = await getConsultStats()
      return
    }

    const records = pageRes.records || []
    stats.value = {
      total: pageRes.total || 0,
      pending: records.filter((item) => item.status === 0).length,
      processing: records.filter((item) => item.status === 1).length,
      completed: records.filter((item) => item.status === 2).length,
      timelyRate: 0
    }
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.keyword = ''
  query.status = null
  loadData()
}

const openCreate = () => {
  createForm.userId = authStore.user?.id
  createForm.categoryId = categoryOptions.value[0]?.id || null
  createForm.question = ''
  createVisible.value = true
}

const submitCreate = async () => {
  await createTicket(createForm)
  ElMessage.success('工单创建成功')
  createVisible.value = false
  loadData()
}

const showDetail = async (row) => {
  detailData.value = await getConsultDetail(row.id)
  detailVisible.value = true
}

const assign = async (row) => {
  await assignConsult({ ticketId: row.id, handlerId: authStore.user.id })
  ElMessage.success('已分配给当前管理员')
  loadData()
}

const reply = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入回复内容', '回复工单', { inputType: 'textarea' })
  await replyConsult({
    ticketId: row.id,
    senderType: authStore.isAdmin ? 2 : 1,
    senderId: authStore.user.id,
    content: value
  })
  ElMessage.success('回复成功')
  loadData()
}

const finish = async (row) => {
  await updateConsultStatus(row.id, 2)
  ElMessage.success('已设为完成')
  loadData()
}

const flattenCategories = (nodes, level = 0) => nodes.flatMap((node) => {
  const current = { id: node.id, label: `${level ? `${'— '.repeat(level)}` : ''}${node.name}` }
  return [current, ...flattenCategories(node.children || [], level + 1)]
})

const loadCategories = async () => {
  const tree = await getCategoryTree({ type: 4, enabled: 1 }).catch(() => [])
  categoryOptions.value = flattenCategories(tree || [])
  if (!createForm.categoryId && categoryOptions.value.length) {
    createForm.categoryId = categoryOptions.value[0].id
  }
}

onMounted(async () => {
  await Promise.all([loadData(), loadCategories()])
})
</script>

<style scoped>
.grow {
  flex: 1;
}

.table-wrap {
  overflow-x: auto;
}

.stat-desc {
  color: #64748b;
  font-size: 12px;
  line-height: 1.75;
}

.detail-wrap {
  display: grid;
  gap: 18px;
}

.detail-ticket-card {
  padding: 18px;
  border-radius: 18px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
}

.detail-ticket-title,
.timeline-author {
  color: #0f172a;
  font-weight: 700;
}

.detail-ticket-title {
  font-size: 18px;
}

.detail-ticket-meta,
.timeline-content {
  margin-top: 8px;
  color: #475569;
  line-height: 1.8;
}

@media (max-width: 1280px) {
  .consult-stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr)) !important;
  }
}

@media (max-width: 768px) {
  .consult-stat-grid {
    grid-template-columns: 1fr !important;
  }
}
</style>
