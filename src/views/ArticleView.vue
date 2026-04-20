<template>
  <div class="page-stack" v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">{{ authStore.isAdmin ? '文章管理' : '文章中心' }}</h2>
        <div class="page-subtitle">
          {{ authStore.isAdmin
            ? '统一维护普法文章内容、分类、发布状态与热度数据，适用于后台内容治理。'
            : '浏览平台精选的普法文章，快速理解常见法律问题和知识专题。' }}
        </div>
      </div>
      <div class="toolbar-right">
        <el-button v-if="!authStore.isAdmin" @click="loadData">刷新列表</el-button>
        <el-button v-if="authStore.isAdmin" type="primary" @click="openDialog()">新增文章</el-button>
      </div>
    </div>

    <el-card class="page-card compact-card">
      <div class="toolbar filter-toolbar">
        <div class="toolbar-left grow">
          <el-input v-model.trim="query.keyword" clearable placeholder="搜索标题或摘要" />
          <el-select v-if="authStore.isAdmin" v-model="query.status" clearable placeholder="文章状态" style="width: 160px">
            <el-option label="草稿" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="已发布" :value="2" />
            <el-option label="已下架" :value="3" />
          </el-select>
        </div>
        <div class="toolbar-right">
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="primary" @click="loadData">查询</el-button>
        </div>
      </div>
    </el-card>

    <div v-if="authStore.isAdmin" class="stat-grid admin-stat-grid">
      <div v-for="item in adminStatCards" :key="item.label" class="stat-card">
        <div class="label">{{ item.label }}</div>
        <div class="value">{{ item.value }}</div>
        <div class="stat-desc">{{ item.desc }}</div>
      </div>
    </div>

    <el-card v-if="authStore.isAdmin" class="page-card">
      <template #header>
        <div class="table-card-header">
          <span>文章列表</span>
          <span class="section-tip">建议优先处理待审核与已下架内容，保持前台内容稳定可见。</span>
        </div>
      </template>
      <div class="table-wrap">
        <el-table :data="tableData" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
          <el-table-column prop="summary" label="摘要" min-width="260" show-overflow-tooltip />
          <el-table-column label="分类" width="150">
            <template #default="scope">{{ categoryName(scope.row.categoryId) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="scope">
              <el-tag :type="statusTagType(scope.row.status)">{{ statusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="viewCount" label="浏览量" width="96" />
          <el-table-column prop="likeCount" label="点赞数" width="96" />
          <el-table-column prop="publishAt" label="发布时间" min-width="168" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="scope">
              <el-button link type="primary" @click="readArticle(scope.row)">详情</el-button>
              <el-button link type="warning" @click="openDialog(scope.row)">编辑</el-button>
              <el-button link type="danger" @click="remove(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <div v-else class="article-grid">
      <article v-for="item in tableData" :key="item.id" class="article-card page-card">
        <div class="article-top">
          <div class="article-tags">
            <el-tag type="success">已发布</el-tag>
            <el-tag effect="plain">{{ categoryName(item.categoryId) }}</el-tag>
          </div>
          <span class="article-date">{{ item.publishAt || item.updatedAt || '未发布' }}</span>
        </div>
        <h3 class="article-title">{{ item.title }}</h3>
        <p class="article-summary">{{ item.summary || '暂无摘要，可点击查看完整正文。' }}</p>
        <div class="article-meta">
          <span>浏览 {{ item.viewCount || 0 }}</span>
          <span>点赞 {{ item.likeCount || 0 }}</span>
        </div>
        <div class="article-actions">
          <el-button link type="primary" @click="readArticle(item)">查看详情</el-button>
          <el-button link :type="item.liked ? 'warning' : 'success'" @click="like(item)">
            {{ item.liked ? '取消点赞' : '点赞文章' }}
          </el-button>
          <el-button link :type="isFavorited(item.id) ? 'warning' : 'primary'" @click="toggleFavorite(item)">
            {{ isFavorited(item.id) ? '取消收藏' : '收藏文章' }}
          </el-button>
        </div>
      </article>
      <el-empty v-if="!tableData.length" description="暂无文章数据" />
    </div>

    <el-dialog v-model="detailVisible" width="920px" title="文章详情">
      <div v-if="detailData" class="detail-wrap">
        <div class="detail-head">
          <div>
            <h2>{{ detailData.title }}</h2>
            <div class="detail-meta">浏览 {{ detailData.viewCount || 0 }} · 点赞 {{ detailData.likeCount || 0 }} · {{ detailData.publishAt || '未发布' }}</div>
          </div>
          <el-tag effect="plain">{{ categoryName(detailData.categoryId) }}</el-tag>
        </div>
        <div class="detail-summary">{{ detailData.summary || '暂无摘要' }}</div>
        <div class="detail-content">{{ detailData.content }}</div>
        <div v-if="!authStore.isAdmin" class="detail-actions">
          <el-button :type="detailData.liked ? 'warning' : 'success'" @click="like(detailData)">
            {{ detailData.liked ? '取消点赞' : '点赞这篇文章' }}
          </el-button>
          <el-button :type="isFavorited(detailData.id) ? 'warning' : 'primary'" @click="toggleFavorite(detailData)">
            {{ isFavorited(detailData.id) ? '取消收藏' : '收藏这篇文章' }}
          </el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑文章' : '新增文章'" width="760px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="文章分类">
          <el-select v-model="form.categoryId" placeholder="请选择文章分类" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.id" :label="item.label" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="创建人">
          <el-input :model-value="authStore.username" disabled />
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model.trim="form.title" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model.trim="form.summary" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="正文">
          <el-input v-model="form.content" type="textarea" :rows="9" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 180px">
            <el-option label="草稿" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="已发布" :value="2" />
            <el-option label="已下架" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteArticle, getArticleDetail, getArticlePage, likeArticle, saveArticle } from '@/api/article'
import { addFavorite, getFavoritePage, removeFavorite } from '@/api/favorite'
import { getCategoryTree } from '@/api/system'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 12, keyword: '', status: authStore.isAdmin ? null : 2 })
const tableData = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailData = ref(null)
const categoryOptions = ref([])
const favoriteIds = ref(new Set())

const defaultForm = () => ({
  id: null,
  categoryId: null,
  authorId: authStore.user?.id || null,
  title: '',
  summary: '',
  content: '',
  status: 2
})

const form = reactive(defaultForm())

const adminStatCards = computed(() => {
  const total = tableData.value.length
  const published = tableData.value.filter((item) => item.status === 2).length
  const pending = tableData.value.filter((item) => item.status === 1).length
  const views = tableData.value.reduce((sum, item) => sum + Number(item.viewCount || 0), 0)
  return [
    { label: '当前结果', value: total, desc: '符合筛选条件的文章数量。' },
    { label: '已发布', value: published, desc: '当前可在前台直接浏览的文章。' },
    { label: '待审核', value: pending, desc: '建议优先处理，避免内容积压。' },
    { label: '总浏览量', value: views, desc: '当前结果集累计阅读热度。' }
  ]
})

const statusText = (status) => ({ 0: '草稿', 1: '待审核', 2: '已发布', 3: '已下架' }[status] || '未知')
const statusTagType = (status) => (status === 2 ? 'success' : status === 1 ? 'warning' : status === 3 ? 'info' : '')
const categoryName = (categoryId) => categoryOptions.value.find((item) => item.id === categoryId)?.label || `分类 ${categoryId ?? '-'}`
const isFavorited = (articleId) => favoriteIds.value.has(articleId)

const syncFavoriteState = () => {
  tableData.value = tableData.value.map((item) => ({ ...item, favorited: isFavorited(item.id) }))
  if (detailData.value?.id) {
    detailData.value = { ...detailData.value, favorited: isFavorited(detailData.value.id) }
  }
}

const loadFavorites = async () => {
  if (authStore.isAdmin || !authStore.user?.id) {
    favoriteIds.value = new Set()
    syncFavoriteState()
    return
  }
  const res = await getFavoritePage({ pageNum: 1, pageSize: 1000, userId: authStore.user.id, targetType: 1 })
  favoriteIds.value = new Set((res.records || []).map((item) => item.targetId))
  syncFavoriteState()
}

const loadData = async () => {
  loading.value = true
  try {
    if (!authStore.isAdmin) query.status = 2
    const res = await getArticlePage(query)
    tableData.value = res.records || []
    syncFavoriteState()
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.keyword = ''
  query.status = authStore.isAdmin ? null : 2
  loadData()
}

const openDialog = (row) => {
  Object.assign(form, defaultForm(), row || {})
  if (!form.categoryId && categoryOptions.value.length) {
    form.categoryId = categoryOptions.value[0].id
  }
  dialogVisible.value = true
}

const submit = async () => {
  await saveArticle(form)
  ElMessage.success('文章保存成功')
  dialogVisible.value = false
  loadData()
}

const like = async (row) => {
  const data = await likeArticle(row.id)
  row.likeCount = data.likeCount
  row.liked = data.liked
  if (detailData.value?.id === row.id) {
    detailData.value.likeCount = data.likeCount
    detailData.value.liked = data.liked
  }
  ElMessage.success(data.liked ? '点赞成功' : '已取消点赞')
}

const toggleFavorite = async (row) => {
  if (!authStore.user?.id) {
    ElMessage.warning('请先登录')
    return
  }
  const favorited = isFavorited(row.id)
  const payload = { userId: authStore.user.id, targetType: 1, targetId: row.id }
  if (favorited) {
    await removeFavorite(payload)
    favoriteIds.value.delete(row.id)
  } else {
    await addFavorite(payload)
    favoriteIds.value.add(row.id)
  }
  favoriteIds.value = new Set(favoriteIds.value)
  syncFavoriteState()
  ElMessage.success(favorited ? '已取消收藏' : '收藏成功')
}

const readArticle = async (row) => {
  detailData.value = await getArticleDetail(row.id, true)
  detailData.value.favorited = isFavorited(row.id)
  detailVisible.value = true
  loadData()
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确认删除文章“${row.title}”吗？`, '提示', { type: 'warning' })
  await deleteArticle(row.id)
  ElMessage.success('删除成功')
  loadData()
}

const flattenCategories = (nodes, level = 0) => nodes.flatMap((node) => {
  const current = { id: node.id, label: `${level ? `${'— '.repeat(level)}` : ''}${node.name}` }
  return [current, ...flattenCategories(node.children || [], level + 1)]
})

const loadCategories = async () => {
  const tree = await getCategoryTree({ type: 1, enabled: 1 }).catch(() => [])
  categoryOptions.value = flattenCategories(tree || [])
  if (!form.categoryId && categoryOptions.value.length) {
    form.categoryId = categoryOptions.value[0].id
  }
}

onMounted(async () => {
  await Promise.all([loadData(), loadCategories(), loadFavorites()])
  syncFavoriteState()
})
</script>

<style scoped>
.grow {
  flex: 1;
}

.admin-stat-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.table-wrap {
  overflow-x: auto;
}

.article-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.article-card {
  padding: 20px;
  border-radius: 24px;
}

.article-top,
.article-actions,
.article-meta,
.article-tags,
.detail-head,
.detail-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.article-top,
.detail-head {
  justify-content: space-between;
  align-items: flex-start;
}

.article-date,
.article-meta,
.detail-meta,
.stat-desc {
  color: #64748b;
  font-size: 13px;
  line-height: 1.75;
}

.article-title,
.detail-wrap h2 {
  margin: 16px 0 10px;
  font-family: 'EB Garamond', serif;
  color: #0f172a;
}

.article-title {
  font-size: 28px;
  line-height: 1.15;
}

.article-summary,
.detail-summary,
.detail-content {
  color: #475569;
  line-height: 1.9;
}

.detail-summary {
  padding: 16px 18px;
  border-radius: 18px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
}

.detail-content {
  white-space: pre-wrap;
}

@media (max-width: 1280px) {
  .admin-stat-grid,
  .article-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .admin-stat-grid,
  .article-grid {
    grid-template-columns: 1fr;
  }
}
</style>
