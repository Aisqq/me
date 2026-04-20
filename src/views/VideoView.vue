<template>
  <div class="page-stack" v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">{{ authStore.isAdmin ? '视频管理' : '视频课堂' }}</h2>
        <div class="page-subtitle">
          {{ authStore.isAdmin
            ? '统一维护课程视频、封面、播放文件与上下架状态，支持直接上传资源文件。'
            : '观看法律课程视频，系统会自动记录学习进度，便于下次继续学习。' }}
        </div>
      </div>
      <div class="toolbar-right">
        <el-button v-if="!authStore.isAdmin" @click="loadData">刷新列表</el-button>
        <el-button v-if="authStore.isAdmin" type="primary" @click="openDialog()">新增视频</el-button>
      </div>
    </div>

    <el-card class="page-card compact-card">
      <div class="toolbar filter-toolbar">
        <div class="toolbar-left grow">
          <el-input v-model.trim="query.keyword" clearable placeholder="搜索视频标题" />
          <el-select v-if="authStore.isAdmin" v-model="query.status" clearable placeholder="视频状态" style="width: 160px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="2" />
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
          <span>视频资源列表</span>
          <span class="section-tip">建议优先检查已下架内容与高播放量课程，保证资源稳定可用。</span>
        </div>
      </template>
      <div class="table-wrap">
        <el-table :data="tableData" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
          <el-table-column prop="description" label="简介" min-width="240" show-overflow-tooltip />
          <el-table-column prop="durationSec" label="时长(秒)" width="110" />
          <el-table-column prop="playCount" label="播放量" width="96" />
          <el-table-column label="状态" width="100">
            <template #default="scope">
              <el-tag :type="statusTagType(scope.row.status)">{{ statusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="scope">
              <el-button link type="primary" @click="playVideo(scope.row)">播放</el-button>
              <el-button link type="warning" @click="openDialog(scope.row)">编辑</el-button>
              <el-button link type="danger" @click="remove(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <div v-else class="video-grid">
      <article v-for="item in tableData" :key="item.id" class="video-card page-card">
        <div class="video-cover clickable" @click="playVideo(item)">
          <img v-if="item.coverUrl" :src="item.coverUrl" alt="video cover" />
          <div v-else class="video-placeholder">VIDEO</div>
          <div class="play-mask">
            <div class="play-badge">播放课程</div>
          </div>
        </div>
        <div class="video-body">
          <div class="video-top">
            <el-tag type="success">上架中</el-tag>
            <span class="video-time">{{ item.durationSec || 0 }} 秒</span>
          </div>
          <h3 class="video-title">{{ item.title }}</h3>
          <p class="video-desc">{{ item.description || '暂无视频简介' }}</p>
          <div class="video-meta">
            <span>播放 {{ item.playCount || 0 }}</span>
            <span>{{ categoryName(item.categoryId) }}</span>
          </div>
          <div class="video-actions">
            <el-button link type="primary" @click="playVideo(item)">立即观看</el-button>
            <el-button link :type="isFavorited(item.id) ? 'warning' : 'primary'" @click="toggleFavorite(item)">
              {{ isFavorited(item.id) ? '取消收藏' : '收藏视频' }}
            </el-button>
            <el-button link type="success" @click="recordProgress(item)">记录进度</el-button>
          </div>
        </div>
      </article>
      <el-empty v-if="!tableData.length" description="暂无视频数据" />
    </div>

    <el-dialog v-model="playerVisible" width="980px" destroy-on-close @closed="handlePlayerClosed">
      <template #header>
        <div class="player-head">
          <div>
            <div class="player-title">{{ detailData?.title || '视频播放' }}</div>
            <div class="player-subtitle">{{ detailData?.description || '观看视频并自动记录学习进度。' }}</div>
          </div>
          <div class="player-head-actions">
            <el-tag v-if="progressInfo">已记录 {{ progressInfo.progressSec }} 秒</el-tag>
            <el-button
              v-if="detailData && !authStore.isAdmin"
              size="small"
              :type="isFavorited(detailData.id) ? 'warning' : 'primary'"
              @click="toggleFavorite(detailData)"
            >
              {{ isFavorited(detailData.id) ? '取消收藏' : '收藏视频' }}
            </el-button>
          </div>
        </div>
      </template>

      <div v-if="detailData" class="player-wrap">
        <video
          ref="videoRef"
          class="player-video"
          :src="detailData.videoUrl"
          controls
          playsinline
          preload="metadata"
          @loadedmetadata="handleLoadedMetadata"
          @timeupdate="handleTimeUpdate"
        ></video>

        <div class="player-info">
          <div class="info-item"><span>播放量</span><b>{{ detailData.playCount || 0 }}</b></div>
          <div class="info-item"><span>时长</span><b>{{ detailData.durationSec || 0 }} 秒</b></div>
          <div class="info-item"><span>当前进度</span><b>{{ currentPlaySecond }} 秒</b></div>
        </div>

        <div class="player-tips">
          <div>视频已改为文件直传模式，如无法播放请确认后台文件服务和上传资源是否正常。</div>
          <a :href="detailData.videoUrl" target="_blank" rel="noopener noreferrer">新窗口打开视频文件</a>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑视频' : '新增视频'" width="860px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="视频分类">
          <el-select v-model="form.categoryId" placeholder="请选择视频分类" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.id" :label="item.label" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上传者"><el-input :model-value="authStore.username" disabled /></el-form-item>
        <el-form-item label="标题"><el-input v-model.trim="form.title" /></el-form-item>
        <el-form-item label="简介"><el-input v-model.trim="form.description" type="textarea" :rows="3" /></el-form-item>

        <el-form-item label="封面上传">
          <div class="upload-section">
            <el-upload ref="coverUploadRef" class="upload-shell" :show-file-list="false" accept="image/*" :http-request="handleCoverUpload">
              <div class="upload-card cover-card">
                <img v-if="form.coverUrl" :src="form.coverUrl" alt="封面预览" class="cover-preview" />
                <div v-else class="upload-placeholder">
                  <strong>点击上传封面</strong>
                  <span>支持 jpg/png/webp/gif，建议比例 16:9</span>
                </div>
              </div>
            </el-upload>
            <div class="upload-actions">
              <div class="upload-file-name">{{ uploadState.cover.fileName || '未上传封面' }}</div>
              <el-progress v-if="uploadState.cover.uploading" :percentage="uploadState.cover.progress" />
              <div class="upload-button-row">
                <el-button size="small" @click="triggerCoverUpload">重新选择</el-button>
                <el-button v-if="form.coverUrl" size="small" type="danger" plain @click="clearCover">移除封面</el-button>
              </div>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="视频上传" required>
          <div class="upload-section">
            <el-upload ref="videoUploadRef" class="upload-shell" :show-file-list="false" accept="video/mp4,video/webm,video/ogg,video/x-m4v" :http-request="handleVideoUpload">
              <div class="upload-card video-upload-card">
                <div class="upload-placeholder">
                  <strong>{{ form.videoUrl ? '重新上传视频文件' : '点击上传视频文件' }}</strong>
                  <span>支持 mp4 / webm / ogg / m4v，后端会直接保存文件</span>
                </div>
              </div>
            </el-upload>
            <div class="upload-actions wide">
              <div class="upload-file-name">{{ uploadState.video.fileName || '未上传视频文件' }}</div>
              <div class="upload-file-meta" v-if="uploadState.video.size">
                <span>文件大小：{{ formatFileSize(uploadState.video.size) }}</span>
                <span>时长：{{ form.durationSec || 0 }} 秒</span>
              </div>
              <el-progress v-if="uploadState.video.uploading" :percentage="uploadState.video.progress" />
              <div class="upload-button-row">
                <el-button size="small" @click="triggerVideoUpload">选择视频</el-button>
                <el-button v-if="form.videoUrl" size="small" type="danger" plain @click="clearVideo">移除视频</el-button>
              </div>
              <video v-if="form.videoUrl" class="form-video-preview" :src="form.videoUrl" controls preload="metadata"></video>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="时长">
          <el-input-number v-model="form.durationSec" :min="0" />
          <span class="form-tip">上传视频后会自动识别，可按需微调</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 180px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" :disabled="isUploading" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addFavorite, getFavoritePage, removeFavorite } from '@/api/favorite'
import { getCategoryTree } from '@/api/system'
import {
  deleteVideo,
  getVideoDetail,
  getVideoPage,
  getVideoProgress,
  saveVideo,
  saveVideoProgress,
  uploadVideoCover,
  uploadVideoFile
} from '@/api/video'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const saving = ref(false)
const query = reactive({ pageNum: 1, pageSize: 12, keyword: '', status: authStore.isAdmin ? null : 1 })
const tableData = ref([])
const dialogVisible = ref(false)
const playerVisible = ref(false)
const detailData = ref(null)
const categoryOptions = ref([])
const progressInfo = ref(null)
const videoRef = ref(null)
const coverUploadRef = ref(null)
const videoUploadRef = ref(null)
const currentPlaySecond = ref(0)
const lastSavedSecond = ref(0)
const favoriteIds = ref(new Set())

const createAssetState = () => ({
  uploading: false,
  progress: 0,
  fileName: '',
  size: 0
})

const uploadState = reactive({
  cover: createAssetState(),
  video: createAssetState()
})

const defaultForm = () => ({
  id: null,
  categoryId: null,
  uploaderId: authStore.user?.id || null,
  title: '',
  description: '',
  coverUrl: '',
  videoUrl: '',
  durationSec: 0,
  status: 1
})

const form = reactive(defaultForm())

const adminStatCards = computed(() => {
  const total = tableData.value.length
  const online = tableData.value.filter((item) => item.status === 1).length
  const offline = tableData.value.filter((item) => item.status === 2).length
  const plays = tableData.value.reduce((sum, item) => sum + Number(item.playCount || 0), 0)
  return [
    { label: '当前结果', value: total, desc: '符合筛选条件的视频数量。' },
    { label: '上架视频', value: online, desc: '当前可供用户直接观看的资源。' },
    { label: '下架视频', value: offline, desc: '暂不可见或待处理的视频。' },
    { label: '总播放量', value: plays, desc: '当前结果集累计播放热度。' }
  ]
})

const isUploading = computed(() => uploadState.cover.uploading || uploadState.video.uploading)
const statusText = (status) => (status === 1 ? '上架' : '下架')
const statusTagType = (status) => (status === 1 ? 'success' : 'info')
const isFavorited = (videoId) => favoriteIds.value.has(videoId)
const categoryName = (categoryId) => categoryOptions.value.find((item) => item.id === categoryId)?.label || `分类 ${categoryId ?? '-'}`

const syncFavoriteState = () => {
  tableData.value = tableData.value.map((item) => ({ ...item, favorited: isFavorited(item.id) }))
  if (detailData.value?.id) {
    detailData.value = { ...detailData.value, favorited: isFavorited(detailData.value.id) }
  }
}

const resetAssetState = (type) => {
  Object.assign(uploadState[type], createAssetState())
}

const extractFileName = (url = '') => {
  if (!url) return ''
  const cleanUrl = url.split('?')[0]
  return decodeURIComponent(cleanUrl.substring(cleanUrl.lastIndexOf('/') + 1))
}

const hydrateUploadState = () => {
  resetAssetState('cover')
  resetAssetState('video')
  if (form.coverUrl) {
    uploadState.cover.fileName = extractFileName(form.coverUrl)
  }
  if (form.videoUrl) {
    uploadState.video.fileName = extractFileName(form.videoUrl)
  }
}

const formatFileSize = (size = 0) => {
  if (!size) return '0 B'
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  if (size < 1024 * 1024 * 1024) return `${(size / 1024 / 1024).toFixed(1)} MB`
  return `${(size / 1024 / 1024 / 1024).toFixed(1)} GB`
}

const getVideoDuration = (file) => new Promise((resolve) => {
  const tempUrl = URL.createObjectURL(file)
  const video = document.createElement('video')
  video.preload = 'metadata'
  video.onloadedmetadata = () => {
    const duration = Math.round(video.duration || 0)
    URL.revokeObjectURL(tempUrl)
    resolve(Number.isFinite(duration) ? duration : 0)
  }
  video.onerror = () => {
    URL.revokeObjectURL(tempUrl)
    resolve(0)
  }
  video.src = tempUrl
})

const loadFavorites = async () => {
  if (authStore.isAdmin || !authStore.user?.id) {
    favoriteIds.value = new Set()
    syncFavoriteState()
    return
  }
  const res = await getFavoritePage({ pageNum: 1, pageSize: 1000, userId: authStore.user.id, targetType: 2 })
  favoriteIds.value = new Set((res.records || []).map((item) => item.targetId))
  syncFavoriteState()
}

const loadData = async () => {
  loading.value = true
  try {
    if (!authStore.isAdmin) query.status = 1
    const res = await getVideoPage(query)
    tableData.value = res.records || []
    syncFavoriteState()
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.keyword = ''
  query.status = authStore.isAdmin ? null : 1
  loadData()
}

const openDialog = (row) => {
  Object.assign(form, defaultForm(), row || {})
  if (!form.categoryId && categoryOptions.value.length) {
    form.categoryId = categoryOptions.value[0].id
  }
  hydrateUploadState()
  dialogVisible.value = true
}

const submit = async () => {
  if (isUploading.value) {
    ElMessage.warning('文件上传中，请稍后再保存')
    return
  }
  if (!form.categoryId) {
    ElMessage.warning('请选择视频分类')
    return
  }
  if (!form.title) {
    ElMessage.warning('请输入视频标题')
    return
  }
  if (!form.videoUrl) {
    ElMessage.warning('请先上传视频文件')
    return
  }

  saving.value = true
  try {
    await saveVideo({ ...form })
    ElMessage.success('视频保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

const playVideo = async (row) => {
  detailData.value = await getVideoDetail(row.id, true)
  detailData.value.favorited = isFavorited(row.id)
  progressInfo.value = authStore.user?.id
    ? await getVideoProgress({ userId: authStore.user.id, videoId: row.id }).catch(() => null)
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
  if (!authStore.user?.id || !detailData.value?.id || !videoRef.value) return
  const sec = Math.floor(videoRef.value.currentTime || 0)
  currentPlaySecond.value = sec
  if (!force && Math.abs(sec - lastSavedSecond.value) < 5) return
  await saveVideoProgress({ userId: authStore.user.id, videoId: detailData.value.id, progressSec: sec })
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

const toggleFavorite = async (row) => {
  if (!authStore.user?.id) {
    ElMessage.warning('请先登录')
    return
  }
  const favorited = isFavorited(row.id)
  const payload = { userId: authStore.user.id, targetType: 2, targetId: row.id }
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

const recordProgress = async (row) => {
  if (!authStore.user?.id) {
    ElMessage.warning('请先登录')
    return
  }
  await saveVideoProgress({
    userId: authStore.user.id,
    videoId: row.id,
    progressSec: Math.max(60, Math.floor((row.durationSec || 600) / 2))
  })
  ElMessage.success('已记录学习进度')
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确认删除视频“${row.title}”吗？`, '提示', { type: 'warning' })
  await deleteVideo(row.id)
  ElMessage.success('删除成功')
  loadData()
}

const updateProgress = (type, event, onProgress) => {
  const percent = event?.total ? Math.round((event.loaded * 100) / event.total) : uploadState[type].progress
  uploadState[type].progress = percent
  onProgress?.({ percent })
}

const uploadAsset = async ({ file, onProgress, onSuccess, onError }, type, uploader, successMessage) => {
  uploadState[type].uploading = true
  uploadState[type].progress = 0
  uploadState[type].fileName = file.name
  uploadState[type].size = file.size
  try {
    const result = await uploader(file, (event) => updateProgress(type, event, onProgress))
    uploadState[type].progress = 100
    uploadState[type].fileName = result.originalName || file.name
    uploadState[type].size = result.size || file.size
    onSuccess?.(result)
    ElMessage.success(successMessage)
    return result
  } catch (error) {
    onError?.(error)
    throw error
  } finally {
    uploadState[type].uploading = false
  }
}

const handleCoverUpload = async (options) => {
  const file = options.file
  const isImage = file.type.startsWith('image/') || /\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(file.name)
  if (!isImage) {
    ElMessage.warning('请选择图片文件')
    options.onError?.(new Error('invalid image'))
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('封面图片不能超过 10MB')
    options.onError?.(new Error('image too large'))
    return
  }
  try {
    const result = await uploadAsset(options, 'cover', uploadVideoCover, '封面上传成功')
    form.coverUrl = result.url
  } catch (error) {
    // message already handled by interceptor
  }
}

const handleVideoUpload = async (options) => {
  const file = options.file
  const isVideo = file.type.startsWith('video/') || /\.(mp4|webm|ogg|m4v)$/i.test(file.name)
  if (!isVideo) {
    ElMessage.warning('请选择 mp4、webm、ogg 或 m4v 视频文件')
    options.onError?.(new Error('invalid video'))
    return
  }
  if (file.size > 200 * 1024 * 1024) {
    ElMessage.warning('视频文件不能超过 200MB')
    options.onError?.(new Error('video too large'))
    return
  }
  try {
    const [result, duration] = await Promise.all([
      uploadAsset(options, 'video', uploadVideoFile, '视频上传成功'),
      getVideoDuration(file)
    ])
    form.videoUrl = result.url
    form.durationSec = duration || form.durationSec || 0
  } catch (error) {
    // message already handled by interceptor
  }
}

const triggerUpload = (uploadRef) => {
  uploadRef?.$el?.querySelector('input')?.click()
}

const triggerCoverUpload = () => {
  triggerUpload(coverUploadRef.value)
}

const triggerVideoUpload = () => {
  triggerUpload(videoUploadRef.value)
}

const clearCover = () => {
  form.coverUrl = ''
  resetAssetState('cover')
}

const clearVideo = () => {
  form.videoUrl = ''
  form.durationSec = 0
  resetAssetState('video')
}

const flattenCategories = (nodes, level = 0) => nodes.flatMap((node) => {
  const current = { id: node.id, label: `${level ? `${'— '.repeat(level)}` : ''}${node.name}` }
  return [current, ...flattenCategories(node.children || [], level + 1)]
})

const loadCategories = async () => {
  const tree = await getCategoryTree({ type: 2, enabled: 1 }).catch(() => [])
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

.video-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.video-card {
  overflow: hidden;
  border-radius: 24px;
}

.video-cover {
  position: relative;
  height: 210px;
  overflow: hidden;
  background: linear-gradient(135deg, #e0e7ff, #dbeafe);
}

.video-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-cover.clickable {
  cursor: pointer;
}

.video-placeholder {
  height: 100%;
  display: grid;
  place-items: center;
  color: #1e3a8a;
  font-family: 'EB Garamond', serif;
  font-size: 30px;
}

.play-mask {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.06), rgba(15, 23, 42, 0.48));
  opacity: 0;
  transition: opacity 0.2s ease;
}

.video-cover:hover .play-mask {
  opacity: 1;
}

.play-badge {
  padding: 12px 16px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  color: #0f172a;
  font-weight: 700;
}

.video-body {
  padding: 20px;
}

.video-top,
.video-meta,
.video-actions,
.player-head,
.player-head-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.video-top,
.player-head {
  justify-content: space-between;
  align-items: flex-start;
}

.video-time,
.video-meta,
.player-subtitle,
.upload-file-meta,
.form-tip {
  color: #64748b;
  font-size: 13px;
}

.video-title,
.player-title {
  margin: 14px 0 10px;
  font-family: 'EB Garamond', serif;
  color: #0f172a;
}

.video-title {
  font-size: 28px;
  line-height: 1.15;
}

.video-desc,
.player-tips {
  color: #475569;
  line-height: 1.85;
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

.player-tips {
  padding: 14px 16px;
  border-radius: 16px;
  background: #fffaf5;
  border: 1px solid rgba(180, 83, 9, 0.16);
}

.player-tips a {
  color: #1e3a8a;
}

.upload-section {
  width: 100%;
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.upload-shell {
  flex: none;
}

.upload-card {
  border: 1px dashed rgba(30, 64, 175, 0.35);
  background: linear-gradient(180deg, #f8fbff, #f8fafc);
  border-radius: 20px;
  cursor: pointer;
  overflow: hidden;
}

.cover-card {
  width: 280px;
  height: 158px;
}

.video-upload-card {
  width: 280px;
  min-height: 158px;
  display: grid;
  place-items: center;
  padding: 20px;
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: grid;
  place-items: center;
  gap: 8px;
  padding: 18px;
  text-align: center;
  color: #475569;
}

.upload-placeholder strong {
  color: #0f172a;
}

.upload-actions {
  flex: 1;
  display: grid;
  gap: 12px;
  min-height: 158px;
  align-content: flex-start;
}

.upload-actions.wide {
  min-height: auto;
}

.upload-file-name {
  color: #0f172a;
  font-weight: 600;
  word-break: break-all;
}

.upload-file-meta,
.upload-button-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.form-video-preview {
  width: 100%;
  max-width: 420px;
  border-radius: 18px;
  background: #000;
}

@media (max-width: 1280px) {
  .admin-stat-grid,
  .video-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .upload-section {
    flex-direction: column;
  }

  .cover-card,
  .video-upload-card,
  .form-video-preview {
    width: 100%;
    max-width: none;
  }
}

@media (max-width: 768px) {
  .admin-stat-grid,
  .video-grid,
  .player-info {
    grid-template-columns: 1fr;
  }
}
</style>
