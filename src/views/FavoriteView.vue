<template>
  <div class="page-stack" v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">我的收藏</h2>
        <div class="page-subtitle">统一查看当前账号收藏的文章与视频，便于回顾重点内容并延续学习进度。</div>
      </div>
    </div>

    <el-card class="page-card compact-card">
      <div class="toolbar filter-toolbar">
        <div class="toolbar-left">
          <el-select v-model="query.targetType" clearable placeholder="收藏类型" style="width: 160px">
            <el-option label="文章" :value="1" />
            <el-option label="视频" :value="2" />
          </el-select>
        </div>
        <div class="toolbar-right">
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="primary" @click="loadData">查询</el-button>
        </div>
      </div>
    </el-card>

    <div class="stat-grid manage-stat-grid">
      <div v-for="item in statCards" :key="item.label" class="stat-card">
        <div class="label">{{ item.label }}</div>
        <div class="value">{{ item.value }}</div>
        <div class="stat-desc">{{ item.desc }}</div>
      </div>
    </div>

    <div class="favorite-list">
      <article v-for="item in tableData" :key="item.id" class="favorite-card page-card">
        <div class="favorite-head">
          <div class="favorite-tags">
            <el-tag :type="item.targetType === 1 ? 'success' : 'primary'">{{ item.targetType === 1 ? '文章' : '视频' }}</el-tag>
            <el-tag size="small" :type="isAvailable(item) ? 'success' : 'info'">{{ availabilityText(item) }}</el-tag>
          </div>
          <span class="favorite-time">{{ item.createdAt }}</span>
        </div>

        <div v-if="item.targetType === 2 && item.coverUrl" class="favorite-cover">
          <img :src="item.coverUrl" alt="cover" />
        </div>

        <h3 class="favorite-title">{{ item.targetTitle || '内容已删除或当前不可用' }}</h3>
        <p class="favorite-summary">{{ item.targetSummary || '暂无摘要' }}</p>
        <div class="favorite-actions">
          <el-button link type="primary" :disabled="!isAvailable(item)" @click="openFavorite(item)">
            {{ item.targetType === 1 ? '查看文章' : '观看视频' }}
          </el-button>
          <el-button link type="danger" @click="remove(item)">取消收藏</el-button>
        </div>
      </article>
    </div>

    <el-empty v-if="!tableData.length" description="暂无收藏内容" />

    <el-dialog v-model="articleVisible" width="920px" title="文章详情">
      <div v-if="articleDetail" class="detail-wrap">
        <h2>{{ articleDetail.title }}</h2>
        <div class="detail-meta">浏览 {{ articleDetail.viewCount || 0 }} · 点赞 {{ articleDetail.likeCount || 0 }} · {{ articleDetail.publishAt || '未发布' }}</div>
        <div class="detail-summary">{{ articleDetail.summary || '暂无摘要' }}</div>
        <div class="detail-content">{{ articleDetail.content }}</div>
      </div>
    </el-dialog>

    <el-dialog v-model="playerVisible" width="980px" destroy-on-close @closed="handlePlayerClosed">
      <template #header>
        <div class="player-head">
          <div>
            <div class="player-title">{{ videoDetail?.title || '视频播放' }}</div>
            <div class="player-subtitle">{{ videoDetail?.description || '观看视频并自动记录学习进度。' }}</div>
          </div>
          <el-tag v-if="progressInfo">已记录 {{ progressInfo.progressSec }} 秒</el-tag>
        </div>
      </template>

      <div v-if="videoDetail" class="player-wrap">
        <video
          ref="videoRef"
          class="player-video"
          :src="videoDetail.videoUrl"
          controls
          playsinline
          preload="metadata"
          @loadedmetadata="handleLoadedMetadata"
          @timeupdate="handleTimeUpdate"
        ></video>

        <div class="player-info">
          <div class="info-item"><span>播放量</span><b>{{ videoDetail.playCount || 0 }}</b></div>
          <div class="info-item"><span>时长</span><b>{{ videoDetail.durationSec || 0 }} 秒</b></div>
          <div class="info-item"><span>当前进度</span><b>{{ currentPlaySecond }} 秒</b></div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleDetail } from '@/api/article'
import { getFavoritePage, removeFavorite } from '@/api/favorite'
import { getVideoDetail, getVideoProgress, saveVideoProgress } from '@/api/video'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 12, userId: authStore.user?.id, targetType: null })
const tableData = ref([])

const articleVisible = ref(false)
const articleDetail = ref(null)
const playerVisible = ref(false)
const videoDetail = ref(null)
const progressInfo = ref(null)
const videoRef = ref(null)
const currentPlaySecond = ref(0)
const lastSavedSecond = ref(0)

const statCards = computed(() => {
  const total = tableData.value.length
  const articles = tableData.value.filter((item) => item.targetType === 1).length
  const videos = tableData.value.filter((item) => item.targetType === 2).length
  return [
    { label: '当前收藏', value: total, desc: '当前筛选结果下的收藏数量。' },
    { label: '收藏文章', value: articles, desc: '便于回顾重点普法文章。' },
    { label: '收藏视频', value: videos, desc: '便于继续观看重点课程。' }
  ]
})

const isAvailable = (item) => {
  if (item.targetType === 1) return item.targetStatus === 2
  if (item.targetType === 2) return item.targetStatus === 1
  return false
}

const availabilityText = (item) => {
  if (item.targetType === 1) {
    if (item.targetStatus === 2) return '可查看'
    if (item.targetStatus === 3) return '已下架'
    if (item.targetStatus === 1) return '待审核'
    if (item.targetStatus === 0) return '草稿'
    return '不可用'
  }
  if (item.targetType === 2) {
    if (item.targetStatus === 1) return '可观看'
    if (item.targetStatus === 2) return '已下架'
  }
  return '不可用'
}

const loadData = async () => {
  loading.value = true
  try {
    query.userId = authStore.user?.id
    const res = await getFavoritePage(query)
    tableData.value = res.records || []
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.targetType = null
  loadData()
}

const openFavorite = async (row) => {
  if (!isAvailable(row)) {
    ElMessage.warning('该内容当前不可直接查看')
    return
  }
  if (row.targetType === 1) {
    articleDetail.value = await getArticleDetail(row.targetId, true)
    articleVisible.value = true
    loadData()
    return
  }

  videoDetail.value = await getVideoDetail(row.targetId, true)
  progressInfo.value = authStore.user?.id
    ? await getVideoProgress({ userId: authStore.user.id, videoId: row.targetId }).catch(() => null)
    : null
  currentPlaySecond.value = progressInfo.value?.progressSec || 0
  lastSavedSecond.value = currentPlaySecond.value
  playerVisible.value = true
  await nextTick()
  if (videoRef.value) videoRef.value.load()
  loadData()
}

const handleLoadedMetadata = async () => {
  if (!videoRef.value) return
  const startSecond = progressInfo.value?.progressSec || 0
  if (startSecond > 0 && startSecond < Math.floor(videoRef.value.duration || 0)) {
    videoRef.value.currentTime = startSecond
  }
  try {
    await videoRef.value.play()
  } catch (error) {
    // ignore autoplay restriction
  }
}

const persistProgress = async (force = false) => {
  if (!authStore.user?.id || !videoDetail.value?.id || !videoRef.value) return
  const sec = Math.floor(videoRef.value.currentTime || 0)
  currentPlaySecond.value = sec
  if (!force && Math.abs(sec - lastSavedSecond.value) < 5) return
  await saveVideoProgress({ userId: authStore.user.id, videoId: videoDetail.value.id, progressSec: sec })
  lastSavedSecond.value = sec
  progressInfo.value = { ...(progressInfo.value || {}), progressSec: sec }
}

const handleTimeUpdate = () => {
  persistProgress(false)
}

const handlePlayerClosed = async () => {
  try {
    await persistProgress(true)
  } catch (error) {
    // ignore save error when closing player
  }
  if (videoRef.value) videoRef.value.pause()
}

const remove = async (row) => {
  await removeFavorite({ userId: authStore.user.id, targetType: row.targetType, targetId: row.targetId })
  ElMessage.success('已取消收藏')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.manage-stat-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.favorite-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.favorite-card {
  padding: 20px;
  border-radius: 24px;
}

.favorite-head,
.favorite-tags,
.favorite-actions,
.player-head {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.favorite-head,
.player-head {
  justify-content: space-between;
  align-items: flex-start;
}

.favorite-time,
.detail-meta,
.player-subtitle,
.stat-desc {
  color: #64748b;
  font-size: 13px;
  line-height: 1.75;
}

.favorite-cover {
  margin-top: 16px;
  height: 190px;
  overflow: hidden;
  border-radius: 18px;
  background: #eff6ff;
}

.favorite-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.favorite-title,
.detail-wrap h2,
.player-title {
  margin: 16px 0 10px;
  font-family: 'EB Garamond', serif;
  color: #0f172a;
}

.favorite-title {
  font-size: 28px;
  line-height: 1.15;
}

.favorite-summary,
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

.player-wrap {
  display: grid;
  gap: 16px;
}

.player-video {
  width: 100%;
  max-height: 560px;
  border-radius: 20px;
  background: #000;
}

.player-info {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.info-item {
  padding: 14px 16px;
  border-radius: 16px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
  display: grid;
  gap: 8px;
}

.info-item span {
  color: #64748b;
  font-size: 12px;
}

.info-item b {
  color: #0f172a;
  font-size: 18px;
}

@media (max-width: 1280px) {
  .favorite-list,
  .manage-stat-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .player-info {
    grid-template-columns: 1fr;
  }
}
</style>
