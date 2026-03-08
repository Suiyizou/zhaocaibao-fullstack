<template>
  <div class="job-list-container">
    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <div class="search-header">
        <span class="search-title">
          <el-icon><Search /></el-icon>
          找到理想工作
        </span>
        <span class="search-subtitle">海量职位，精准匹配，开启你的职业新篇章</span>
      </div>
      <div class="search-filters">
        <div class="filter-group filter-keyword">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索职位、公司名称"
            class="search-input"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <div class="filter-group filter-city">
          <el-select
            v-model="filters.city"
            placeholder="选择城市"
            clearable
            class="city-select"
            @change="handleSearch"
          >
            <el-option label="北京" value="北京" />
            <el-option label="上海" value="上海" />
            <el-option label="广州" value="广州" />
            <el-option label="深圳" value="深圳" />
            <el-option label="杭州" value="杭州" />
            <el-option label="成都" value="成都" />
            <el-option label="武汉" value="武汉" />
            <el-option label="西安" value="西安" />
          </el-select>
        </div>

        <el-button type="primary" class="search-btn" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </el-card>

    <!-- 结果统计 -->
    <div class="result-bar" v-if="!loading && jobList.length > 0">
      <span class="result-count">
        共找到 <strong>{{ pagination.total }}</strong> 个职位
      </span>
      <div class="result-sort">
        <span class="sort-label">排序：</span>
        <el-radio-group v-model="sortBy" size="small" @change="handleSearch">
          <el-radio-button label="default">综合</el-radio-button>
          <el-radio-button label="salary">薪资</el-radio-button>
          <el-radio-button label="latest">最新</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 快速筛选标签 -->
    <div class="quick-filters" v-if="!loading && jobList.length > 0">
      <el-tag
        v-for="tag in quickFilterTags"
        :key="tag.value"
        :type="activeFilter === tag.value ? 'primary' : 'info'"
        :effect="activeFilter === tag.value ? 'dark' : 'plain'"
        class="filter-tag"
        @click="activeFilter = tag.value; handleSearch()"
      >
        {{ tag.label }}
      </el-tag>
    </div>

    <!-- 职位列表 -->
    <div v-loading="loading" class="list-content">
      <el-empty
        v-if="jobList.length === 0 && !loading"
        description="暂无符合条件的职位"
        :image-size="120"
      >
        <el-button type="primary" @click="handleSearch">刷新列表</el-button>
      </el-empty>

      <div v-else class="job-list">
        <div
          v-for="job in jobList"
          :key="job.id"
          class="job-item-card"
          :style="{ animationDelay: `${jobList.indexOf(job) * 0.05}s` }"
          @click="viewDetail(job.id)"
        >
          <div class="job-card-main">
            <!-- 左侧：公司与职位信息 -->
            <div class="job-content">
              <div class="job-header">
                <img :src="job.enterpriseLogo || defaultLogo" class="company-logo" alt="公司 Logo" />
                <div class="company-info">
                  <span class="company-name">{{ job.enterpriseName }}</span>
                  <div class="company-meta">
                    <span v-if="job.enterpriseScale">{{ job.enterpriseScale }}</span>
                    <span v-if="job.enterpriseIndustry" class="meta-divider">|</span>
                    <span v-if="job.enterpriseIndustry">{{ job.enterpriseIndustry }}</span>
                  </div>
                </div>
              </div>

              <div class="job-info">
                <h3 class="job-title">{{ job.title }}</h3>
                <div class="job-salary">
                  {{ job.salaryMin }}k - {{ job.salaryMax }}k
                  <span v-if="job.salaryMonth" class="salary-period">/{{ job.salaryMonth }}薪</span>
                </div>
              </div>

              <div class="job-tags">
                <el-tag v-if="job.jobType" size="small" class="tag-primary">{{ job.jobType }}</el-tag>
                <el-tag v-if="job.experience" size="small" class="tag-info">{{ job.experience }}</el-tag>
                <el-tag v-if="job.education" size="small" class="tag-info">{{ job.education }}</el-tag>
                <template v-if="job.skills">
                  <el-tag
                    v-for="(skill, index) in job.skills.split(',').slice(0, 4)"
                    :key="index"
                    size="small"
                    class="tag-skill"
                  >
                    {{ skill.trim() }}
                  </el-tag>
                </template>
              </div>

              <div class="job-footer">
                <div class="job-meta">
                  <el-icon class="meta-icon"><Location /></el-icon>
                  <span>{{ job.city }} · {{ job.district || '' }}</span>
                  <el-icon class="meta-icon"><Clock /></el-icon>
                  <span>{{ formatDate(job.createTime) }}</span>
                </div>
              </div>
            </div>

            <!-- 右侧：操作按钮 -->
            <div class="job-actions">
              <div class="tag-row">
                <el-tag v-if="job.isHot === 1" type="warning" size="small" effect="dark" class="hot-tag">
                  <el-icon><Star /></el-icon>
                  热门
                </el-tag>
                <el-tag v-if="job.isUrgent === 1" type="danger" size="small" effect="dark" class="urgent-tag">
                  <el-icon><Lightning /></el-icon>
                  急招
                </el-tag>
              </div>
              <el-button
                type="primary"
                class="apply-btn"
                :class="{ 'applied': appliedJobIds.has(job.id) }"
                :disabled="appliedJobIds.has(job.id)"
                @click.stop="handleApply(job.id)"
              >
                <el-icon v-if="appliedJobIds.has(job.id)"><Check /></el-icon>
                <el-icon v-else><DocumentAdd /></el-icon>
                {{ appliedJobIds.has(job.id) ? '已投递' : '立即投递' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="pagination.total > 0" class="pagination-container">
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  Search,
  Star,
  Lightning,
  Location,
  Clock,
  DocumentAdd,
  Check
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getJobList, submitApply } from '@/api/applicant'

const router = useRouter()
const loading = ref(false)
const jobList = ref([])
const appliedJobIds = ref(new Set())
const sortBy = ref('default')
const activeFilter = ref('all')
const defaultLogo = 'https://cube.elemecdn.com/e/fd/0fc7d20532fdaf769a25683617711png.png'

// 快速筛选标签
const quickFilterTags = computed(() => [
  { label: '全部', value: 'all' },
  { label: '急招', value: 'urgent' },
  { label: '热门', value: 'hot' },
  { label: '今日发布', value: 'today' }
])

const filters = reactive({
  keyword: '',
  city: ''
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getJobList({
      current: pagination.current,
      pageSize: pagination.pageSize,
      keyword: filters.keyword || undefined,
      city: filters.city || undefined
    })

    const data = res.data
    if (data && Array.isArray(data.records)) {
      jobList.value = data.records
      pagination.total = data.total || 0

      // 标记已投递的职位
      const appliedIds = new Set()
      jobList.value.forEach(job => {
        if (job.hasApplied) appliedIds.add(job.id)
      })
      appliedJobIds.value = appliedIds
    } else {
      jobList.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('获取职位列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchData()
}

const handleCurrentChange = (val) => {
  pagination.current = val
  fetchData()
}

// 查看详情
const viewDetail = (jobId) => {
  router.push(`/applicant/job/${jobId}`)
}

// 投递简历
const handleApply = (jobId) => {
  ElMessageBox.confirm(
    '确定要投递该职位吗？',
    '投递确认',
    {
      confirmButtonText: '确认投递',
      cancelButtonText: '取消',
      type: 'primary',
    }
  ).then(async () => {
    try {
      await submitApply({ jobId })
      ElMessage.success('投递成功！')
      appliedJobIds.value.add(jobId)
      fetchData()
    } catch (error) {
      console.error('投递失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
/* ==========================================================================
   容器与布局
   ========================================================================== */
.job-list-container {
  max-width: 1400px;
  margin: 0 auto;
  padding-bottom: 24px;
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* ==========================================================================
   搜索卡片
   ========================================================================== */
.search-card {
  margin-bottom: 16px;
  border: none;
  border-radius: var(--border-radius-large);
  background: var(--bg-color-container);
}

.search-header {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.search-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-color-primary);
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-subtitle {
  font-size: 13px;
  color: var(--text-color-secondary);
}

.search-filters {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-group {
  flex: 1;
  min-width: 200px;
}

.filter-keyword {
  flex: 2;
  min-width: 280px;
}

.filter-city {
  flex: 1;
  max-width: 180px;
}

.search-input {
  width: 100%;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: var(--border-radius-base);
  box-shadow: 0 0 0 1px var(--border-color-base) inset;
  transition: all 0.2s;
}

.search-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--color-primary) inset;
}

.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px var(--color-primary-light-9) inset, 0 0 0 1px var(--color-primary) inset;
}

.city-select {
  width: 100%;
}

.search-btn {
  height: 40px;
  padding: 0 24px;
  border-radius: var(--border-radius-base);
  display: flex;
  align-items: center;
  gap: 6px;
}

/* ==========================================================================
   快速筛选标签
   ========================================================================== */
.quick-filters {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.filter-tag {
  cursor: pointer;
  padding: 6px 20px;
  font-size: 14px;
  border-radius: 16px;
  transition: all 0.2s;
}

.filter-tag:hover {
  transform: translateY(-1px);
}

/* ==========================================================================
   结果栏
   ========================================================================== */
.result-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  margin-bottom: 16px;
}

.result-count {
  font-size: 14px;
  color: var(--text-color-regular);
}

.result-count strong {
  color: var(--color-primary);
  font-weight: 600;
  font-size: 16px;
}

.result-sort {
  display: flex;
  align-items: center;
  gap: 16px;
}

.sort-label {
  font-size: 14px;
  color: var(--text-color-secondary);
  font-weight: 500;
}

.result-sort :deep(.el-radio-group) {
  display: flex;
  gap: 8px;
}

.result-sort :deep(.el-radio-button__inner) {
  padding: 8px 24px;
  font-size: 14px;
  border-radius: 20px;
  transition: all 0.2s;
}

.result-sort :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #1677FF;
  border-color: #1677FF;
  color: #FFFFFF;
  box-shadow: 0 2px 8px rgba(22, 119, 255, 0.3);
}

/* ==========================================================================
   职位列表 - 网格布局
   ========================================================================== */
.job-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.job-item-card {
  background: var(--bg-color-container);
  border-radius: var(--border-radius-large);
  padding: 0;
  cursor: pointer;
  transition: all 0.3s var(--transition-ease);
  border: 1px solid var(--border-color-light);
  animation: slideUp 0.4s ease-out backwards;
  overflow: hidden;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.job-item-card:hover {
  border-color: var(--color-primary-light-7);
  box-shadow:
    0 8px 24px rgba(22, 119, 255, 0.12),
    0 4px 12px rgba(0, 0, 0, 0.04);
  transform: translateY(-4px);
}

.job-card-main {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.job-content {
  flex: 1;
  padding: 20px;
}

/* 头部 */
.job-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.company-logo {
  width: 44px;
  height: 44px;
  border-radius: var(--border-radius-base);
  object-fit: cover;
  background: var(--bg-color-hover);
  flex-shrink: 0;
  border: 1px solid var(--border-color-light);
}

.company-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.company-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-color-primary);
}

.company-meta {
  font-size: 12px;
  color: var(--text-color-secondary);
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-divider {
  color: var(--border-color-base);
}

/* 职位信息 */
.job-info {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  gap: 16px;
}

.job-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-color-primary);
  margin: 0;
  flex: 1;
}

.job-salary {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-success);
  white-space: nowrap;
  flex-shrink: 0;
}

.salary-period {
  font-size: 13px;
  font-weight: 400;
  color: var(--text-color-secondary);
}

/* 标签 */
.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 14px;
}

.tag-primary {
  background: var(--color-primary-light-9);
  color: var(--color-primary);
  border-color: var(--color-primary-light-7);
}

.tag-info {
  background: var(--color-info-light-9, #f4f4f5);
  color: var(--color-info, #909399);
  border-color: var(--color-info-light-7, #e9e9eb);
}

.tag-skill {
  background: var(--bg-color-hover);
  color: var(--text-color-regular);
  border: 1px solid var(--border-color-base);
}

/* 底部 */
.job-footer {
  padding-top: 14px;
  border-top: 1px solid var(--border-color-light);
}

.job-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: var(--text-color-secondary);
  flex-wrap: wrap;
}

.meta-icon {
  font-size: 14px;
  color: var(--text-color-placeholder);
  display: flex;
  align-items: center;
}

/* 右侧操作区 */
.job-actions {
  padding: 12px 16px;
  background: var(--bg-color-page);
  border-top: 1px solid var(--border-color-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.tag-row {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  flex: 1;
  min-width: 0;
}

.hot-tag, .urgent-tag {
  flex-shrink: 0;
  padding: 4px 10px;
  font-size: 12px;
  font-weight: 500;
  border-radius: 4px;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  white-space: nowrap;
}

.hot-tag :deep(.el-tag__content),
.urgent-tag :deep(.el-tag__content) {
  font-size: 12px;
  padding: 0;
  display: inline-flex;
  align-items: center;
}

.hot-tag :deep(.el-icon),
.urgent-tag :deep(.el-icon) {
  font-size: 12px;
}

.apply-btn {
  height: 32px;
  padding: 0 16px;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s;
  font-size: 13px;
  flex-shrink: 0;
}

.apply-btn:not(.applied) {
  background: linear-gradient(135deg, #1677FF 0%, #4096FF 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(22, 119, 255, 0.2);
}

.apply-btn:not(.applied):hover {
  box-shadow: 0 4px 16px rgba(22, 119, 255, 0.3);
  transform: translateY(-1px);
}

.apply-btn.applied {
  background: var(--color-success-light-9);
  border-color: var(--color-success);
  color: var(--color-success);
}

/* ==========================================================================
   分页
   ========================================================================== */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--border-color-light);
}

/* ==========================================================================
   响应式适配
   ========================================================================== */
@media (max-width: 1200px) {
  .job-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 992px) {
  .job-list {
    grid-template-columns: 1fr;
  }

  .filter-keyword {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .job-item-card {
    border-radius: var(--border-radius-base);
  }

  .job-content {
    padding: 16px;
  }

  .job-actions {
    padding: 12px 16px;
    flex-direction: column;
    align-items: flex-start;
  }

  .apply-btn {
    width: 100%;
  }

  .job-info {
    flex-direction: column;
    gap: 8px;
  }

  .job-salary {
    font-size: 16px;
  }

  .search-filters {
    flex-direction: column;
  }

  .filter-city {
    max-width: none;
  }
}
</style>
