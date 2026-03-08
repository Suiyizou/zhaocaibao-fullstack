<template>
  <div class="job-manage-container">
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <div class="left-panel">
            <span class="title">职位管理</span>
            <el-input
              v-model="searchKeyword"
              placeholder="搜索职位标题"
              class="search-input"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button :icon="Search" @click="handleSearch" />
              </template>
            </el-input>
          </div>
          <el-button type="primary" :icon="Plus" @click="handleCreate">发布新职位</el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="paginatedData"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="title" label="职位标题" min-width="180" />

        <el-table-column prop="category" label="类别" width="120" />

        <el-table-column label="薪资范围" width="150">
          <template #default="{ row }">
            {{ row.salaryMin }}k - {{ row.salaryMax }}k
          </template>
        </el-table-column>

        <el-table-column prop="city" label="城市" width="100" />

        <el-table-column prop="hotLevel" label="热度" width="100" sortable>
          <template #default="{ row }">
            <div class="hot-level">
              <el-icon color="#ff7d00"><StarFilled /></el-icon>
              <span>{{ row.hotLevel || 0 }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="招聘中"
              inactive-text="下架"
              inline-prompt
              :loading="row.statusLoading"
              @change="(val) => handleStatusChange(val, row)"
            />
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus, StarFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyPostedJobs, updateJobStatus } from '@/api/enterprise'

const router = useRouter()
const loading = ref(false)
const allJobs = ref([]) // 存储所有职位数据
const searchKeyword = ref('')
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString()
}

// 前端过滤和分页
const paginatedData = computed(() => {
  let filtered = allJobs.value

  // 1. 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(job =>
      job.title.toLowerCase().includes(keyword)
    )
  }

  // 更新总数
  pagination.total = filtered.length

  // 2. 分页切片
  const start = (pagination.current - 1) * pagination.pageSize
  const end = start + pagination.pageSize
  return filtered.slice(start, end)
})

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyPostedJobs()
    const data = res.data

    if (Array.isArray(data)) {
      allJobs.value = data.map(item => ({
        ...item,
        statusLoading: false
      }))
    } else {
      allJobs.value = []
    }
    // 重置分页到第一页
    pagination.current = 1
  } catch (error) {
    console.error(error)
    allJobs.value = []
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  // 搜索逻辑由 computed 属性自动处理
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
  // 分页逻辑由 computed 属性自动处理
}

const handleCurrentChange = (val) => {
  pagination.current = val
  // 分页逻辑由 computed 属性自动处理
}

// 发布新职位
const handleCreate = () => {
  router.push('/enterprise/jobs/post')
}

// 编辑职位
const handleEdit = (row) => {
  router.push(`/enterprise/jobs/post?id=${row.id}`)
}

// 状态切换
const handleStatusChange = async (newStatus, row) => {
  row.statusLoading = true
  try {
    await updateJobStatus({
      id: row.id,
      status: newStatus
    })
    ElMessage.success(newStatus === 1 ? '职位已上架' : '职位已下架')
  } catch (error) {
    row.status = newStatus === 1 ? 0 : 1 // 回滚
    console.error(error)
  } finally {
    row.statusLoading = false
  }
}

// 删除职位
const handleDelete = (row) => {
  ElMessageBox.confirm(
    '确定要删除该职位吗？删除后无法恢复。',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    // TODO: 调用删除接口，例如 /api/job/delete
    // await deleteJob(row.id)
    ElMessage.success('删除成功')
    // 模拟删除：从本地数组移除
    const index = allJobs.value.findIndex(item => item.id === row.id)
    if (index !== -1) {
      allJobs.value.splice(index, 1)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.job-manage-container {
  height: 100%;
}

.table-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.table-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.left-panel {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title {
  font-size: 16px;
  font-weight: bold;
  color: var(--text-color-primary);
  white-space: nowrap;
}

.search-input {
  width: 250px;
}

.pagination-container {
  margin-top: auto;
  padding-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.hot-level {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #ff7d00;
}
</style>
