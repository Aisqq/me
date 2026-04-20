<template>
  <div class="page-stack" v-loading="loading">
    <div class="page-header">
      <div>
        <h2 class="page-title">分类管理</h2>
        <div class="page-subtitle">统一维护文章、视频、题库和咨询栏目，方便后台内容归档与检索。</div>
      </div>
      <el-button type="primary" @click="openDialog()">新增分类</el-button>
    </div>

    <div class="stat-grid manage-stat-grid">
      <div v-for="item in statCards" :key="item.label" class="stat-card">
        <div class="label">{{ item.label }}</div>
        <div class="value">{{ item.value }}</div>
        <div class="stat-desc">{{ item.desc }}</div>
      </div>
    </div>

    <el-card class="page-card compact-card">
      <div class="toolbar filter-toolbar">
        <div class="toolbar-left grow">
          <el-select v-model="query.type" clearable placeholder="分类类型" style="width: 150px">
            <el-option label="文章" :value="1" />
            <el-option label="视频" :value="2" />
            <el-option label="题库" :value="3" />
            <el-option label="咨询" :value="4" />
          </el-select>
          <el-input v-model.trim="query.keyword" clearable placeholder="搜索分类名称" />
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
          <span>分类列表</span>
          <span class="section-tip">建议保持命名统一、排序清晰，方便前台展示与后台维护。</span>
        </div>
      </template>
      <div class="table-wrap">
        <el-table :data="tableData" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="parentId" label="父级 ID" width="100" />
          <el-table-column label="类型" width="120">
            <template #default="scope">{{ typeText(scope.row.type) }}</template>
          </el-table-column>
          <el-table-column prop="name" label="分类名称" min-width="180" />
          <el-table-column prop="sortNo" label="排序" width="100" />
          <el-table-column label="启用状态" width="110">
            <template #default="scope">
              <el-tag :type="scope.row.enabled === 1 ? 'success' : 'info'">{{ scope.row.enabled === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
              <el-button link type="primary" @click="openDialog(scope.row)">编辑</el-button>
              <el-button link type="danger" @click="remove(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="父级 ID">
          <el-input-number v-model="form.parentId" :min="1" />
        </el-form-item>
        <el-form-item label="分类类型">
          <el-select v-model="form.type" style="width: 180px">
            <el-option label="文章" :value="1" />
            <el-option label="视频" :value="2" />
            <el-option label="题库" :value="3" />
            <el-option label="咨询" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类名称">
          <el-input v-model.trim="form.name" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sortNo" :min="0" />
        </el-form-item>
        <el-form-item label="是否启用">
          <el-switch v-model="enabledFlag" />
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
import { deleteCategory, getCategoryPage, saveCategory } from '@/api/system'

const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 20, type: null, keyword: '' })
const tableData = ref([])
const dialogVisible = ref(false)
const defaultForm = () => ({ id: null, parentId: null, type: 1, name: '', sortNo: 0, enabled: 1 })
const form = reactive(defaultForm())

const enabledFlag = computed({
  get: () => form.enabled === 1,
  set: (value) => {
    form.enabled = value ? 1 : 0
  }
})

const statCards = computed(() => {
  const total = tableData.value.length
  const article = tableData.value.filter((item) => item.type === 1).length
  const video = tableData.value.filter((item) => item.type === 2).length
  const enabled = tableData.value.filter((item) => item.enabled === 1).length
  return [
    { label: '当前分类', value: total, desc: '当前筛选结果下的分类数量。' },
    { label: '文章分类', value: article, desc: '用于文章内容归类与前台展示。' },
    { label: '视频分类', value: video, desc: '用于视频课程与专题分组。' },
    { label: '已启用', value: enabled, desc: '可在前台或业务流程中正常使用。' }
  ]
})

const typeText = (type) => ({ 1: '文章', 2: '视频', 3: '题库', 4: '咨询' }[type] || '未知')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCategoryPage(query)
    tableData.value = res.records || []
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.type = null
  query.keyword = ''
  loadData()
}

const openDialog = (row) => {
  Object.assign(form, defaultForm(), row || {})
  dialogVisible.value = true
}

const submit = async () => {
  await saveCategory(form)
  ElMessage.success('分类保存成功')
  dialogVisible.value = false
  loadData()
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确认删除分类“${row.name}”吗？`, '提示', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.manage-stat-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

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

@media (max-width: 1280px) {
  .manage-stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .manage-stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
