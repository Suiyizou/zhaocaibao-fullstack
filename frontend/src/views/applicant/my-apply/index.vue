<template>
  <div class="applications-container">
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="title">我的投递记录</span>
          <el-button :icon="Refresh" circle @click="fetchData" />
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="jobTitle" label="职位名称" min-width="150" />
        <el-table-column prop="enterpriseName" label="企业名称" min-width="180" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resumeTitle" label="投递简历" min-width="150">
          <template #default="{ row }">
            {{ row.resumeTitle || '默认简历' }}
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="投递时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.applyTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              @click="viewJob(row.jobId)"
            >
              查看职位
            </el-button>
            <el-button
              v-if="row.status === 2"
              link
              type="success"
              @click="viewInterview(row)"
            >
              面试详情
            </el-button>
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getMyApplyList } from '@/api/applicant'

const router = useRouter()

// 数据状态
const loading = ref(false)
const tableData = ref([])
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 状态映射
const getStatusType = (status) => {
  const map = {
    1: '', // 待处理
    2: 'info', // 已查看
    3: 'warning', // 待面试
    4: 'primary', // 面试中
    5: 'success', // 拟录用
    6: 'success', // 已录用
    7: 'danger', // 不合适
    8: 'danger', // 已取消
    9: 'info' // 已过期
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    1: '待处理',
    2: '已查看',
    3: '待面试',
    4: '面试中',
    5: '拟录用',
    6: '已录用',
    7: '不合适',
    8: '已取消',
    9: '已过期'
  }
  return map[status] || '未知'
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = (date.getMonth() + 1).toString().padStart(2, '0')
  const d = date.getDate().toString().padStart(2, '0')
  const h = date.getHours().toString().padStart(2, '0')
  const min = date.getMinutes().toString().padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}`
}

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyApplyList()
    const data = res.data

    if (data && Array.isArray(data.records)) {
      tableData.value = data.records
      pagination.total = data.total || 0
    } else if (Array.isArray(data)) {
      tableData.value = data
      pagination.total = data.length
    } else {
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('加载投递记录失败:', error)
    ElMessage.error('加载投递记录失败')
    tableData.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 分页处理
const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchData()
}

const handleCurrentChange = (val) => {
  pagination.current = val
  fetchData()
}

// 查看职位
const viewJob = (jobId) => {
  router.push(`/applicant/job/${jobId}`)
}

// 查看面试详情
const viewInterview = (row) => {
  ElMessage.info('面试详情功能待开发')
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.applications-container {
  height: 100%;
}

.table-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-color-container);
  border: none;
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

.title {
  font-size: 16px;
  font-weight: bold;
  color: var(--text-color-primary);
}

.pagination-container {
  margin-top: auto;
  padding-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
