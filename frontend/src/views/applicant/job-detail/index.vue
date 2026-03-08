<template>
  <div class="job-detail-container">
    <!-- 骨架屏加载状态 -->
    <el-skeleton v-if="loading" :rows="10" animated class="skeleton-wrapper" />

    <div v-else class="content-wrapper">
      <!-- 顶部吸顶概览区 -->
      <div class="job-header">
        <div class="header-inner">
          <div class="header-left">
            <div class="title-row">
              <h1 class="job-title">{{ jobInfo.title }}</h1>
              <span class="salary">{{ jobInfo.salaryMin }}k - {{ jobInfo.salaryMax }}k</span>
            </div>
            <div class="tags-row">
              <span class="tag-item"><el-icon><Location /></el-icon> {{ jobInfo.city }}</span>
              <span class="divider">|</span>
              <span class="tag-item"><el-icon><Suitcase /></el-icon> {{ jobInfo.workExp || '经验不限' }}</span>
              <span class="divider">|</span>
              <span class="tag-item"><el-icon><Reading /></el-icon> {{ jobInfo.eduReq || '学历不限' }}</span>
            </div>
          </div>
          <div class="header-right">
            <div class="action-buttons">
              <el-button
                type="primary"
                size="large"
                class="apply-btn"
                :disabled="hasApplied"
                @click="handleApply"
              >
                {{ hasApplied ? '已投递' : '立即投递' }}
              </el-button>
              <el-button
                type="success"
                size="large"
                class="chat-btn"
                @click="handleChat"
              >
                <el-icon><ChatDotRound /></el-icon> 在线咨询
              </el-button>
              <div class="collect-btn" @click="toggleCollect">
                <el-icon :size="24" :color="isCollected ? '#ff7d00' : '#86909c'">
                  <StarFilled v-if="isCollected" />
                  <Star v-else />
                </el-icon>
                <span class="collect-text">{{ isCollected ? '已收藏' : '收藏' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 主体内容区 -->
      <div class="main-layout">
        <el-row :gutter="24">
          <!-- 左侧职位描述 -->
          <el-col :xs="24" :sm="24" :md="17" :lg="17">
            <el-card shadow="never" class="desc-card">
              <h3 class="section-title">职位描述</h3>
              <div class="rich-text" v-html="formatText(jobInfo.description)"></div>

              <el-divider />

              <h3 class="section-title">任职要求</h3>
              <div class="rich-text" v-html="formatText(jobInfo.requirement)"></div>
            </el-card>
          </el-col>

          <!-- 右侧企业信息 -->
          <el-col :xs="24" :sm="24" :md="7" :lg="7">
            <el-card shadow="hover" class="company-card">
              <div class="company-header">
                <img :src="jobInfo.enterpriseLogo || defaultLogo" class="company-logo" />
                <div class="company-info">
                  <h4 class="company-name">{{ jobInfo.enterpriseName }}</h4>
                  <p class="company-meta">{{ jobInfo.industry }} | {{ jobInfo.scale }}</p>
                </div>
              </div>
              <div class="company-desc">
                {{ jobInfo.enterpriseDesc || '暂无公司介绍' }}
              </div>
              <div class="company-footer">
                <el-link type="primary" :underline="false">查看该公司所有职位 <el-icon><ArrowRight /></el-icon></el-link>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 移动端底部悬浮条 -->
      <div class="mobile-footer-bar hidden-md-and-up">
        <el-button
          type="primary"
          class="mobile-apply-btn"
          :disabled="hasApplied"
          @click="handleApply"
        >
          {{ hasApplied ? '已投递' : '立即投递' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Suitcase, Reading, Star, StarFilled, ArrowRight, ChatDotRound } from '@element-plus/icons-vue'
import { getJobDetail, submitApply } from '@/api/applicant'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const jobInfo = ref({})
const hasApplied = ref(false)
const isCollected = ref(false) // 模拟收藏状态
const defaultLogo = 'https://cube.elemecdn.com/e/fd/0fc7d20532fdaf769a25683617711png.png'
const currentUserId = ref(null)

// 获取当前用户 ID
const loadCurrentUser = () => {
  const token = localStorage.getItem('token')
  if (!token) return false
  try {
    const payload = JSON.parse(atob(token.split('.')[1]))
    currentUserId.value = payload.sub
    return true
  } catch (e) {
    return false
  }
}

// 格式化文本换行
const formatText = (text) => {
  if (!text) return ''
  return text.replace(/\n/g, '<br/>')
}

// 获取详情
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getJobDetail(route.params.id)
    if (res.data) {
      jobInfo.value = res.data
      // 假设后端返回了是否已投递的状态，这里模拟一下
      // hasApplied.value = res.data.hasApplied
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 投递简历
const handleApply = () => {
  ElMessageBox.confirm(
    '确定要投递该职位吗？请确保您的简历已更新。',
    '投递确认',
    {
      confirmButtonText: '确认投递',
      cancelButtonText: '再想想',
      type: 'primary',
    }
  ).then(async () => {
    try {
      await submitApply({ jobId: jobInfo.value.id })
      ElMessage.success('投递成功！')
      hasApplied.value = true
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

// 收藏切换（模拟）
const toggleCollect = () => {
  isCollected.value = !isCollected.value
  ElMessage.success(isCollected.value ? '收藏成功' : '已取消收藏')
}

// 在线咨询 - 跳转到聊天页面
const handleChat = () => {
  console.log('点击在线咨询')
  console.log('jobInfo:', jobInfo.value)

  // 检查是否登录
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessageBox.confirm('请先登录', '提示', {
      confirmButtonText: '去登录',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      router.push('/login')
    })
    return
  }

  // 检查必要信息
  if (!jobInfo.value.id || !jobInfo.value.enterpriseId) {
    ElMessage.warning('职位信息不完整')
    return
  }

  console.log('跳转到聊天页面:', {
    jobId: jobInfo.value.id,
    jobTitle: jobInfo.value.title,
    enterpriseId: jobInfo.value.enterpriseId,
    enterpriseName: jobInfo.value.enterpriseName
  })

  // 跳转到聊天页面，带上职位和企业信息
  router.push({
    path: '/chat',
    query: {
      jobId: jobInfo.value.id,
      jobTitle: jobInfo.value.title,
      enterpriseId: jobInfo.value.enterpriseId,
      enterpriseName: jobInfo.value.enterpriseName
    }
  })
}

onMounted(() => {
  if (route.params.id) {
    fetchData()
  }
})
</script>

<style scoped>
.job-detail-container {
  background-color: var(--bg-color-page);
  min-height: 100vh;
  padding-bottom: 80px; /* 为移动端底部留空 */
}

.skeleton-wrapper {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 顶部吸顶概览区 */
.job-header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  //position: sticky;
  top: 64px; /* 假设全局导航栏高度为64px */
  z-index: 10;
  padding: 24px 0;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}

.job-title {
  font-size: 28px;
  font-weight: bold;
  color: var(--text-color-primary);
  margin: 0;
}

.salary {
  font-size: 24px;
  font-weight: bold;
  color: var(--color-success);
}

.tags-row {
  display: flex;
  align-items: center;
  color: var(--text-color-regular);
  font-size: 14px;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.divider {
  margin: 0 12px;
  color: var(--border-color-base);
}

.header-right {
  display: flex;
  align-items: center;
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 16px;
}

.apply-btn {
  width: 140px;
  font-size: 16px;
  font-weight: bold;
}

.chat-btn {
  width: 140px;
  font-size: 16px;
  font-weight: bold;
}

.collect-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  color: var(--text-color-secondary);
  font-size: 12px;
  gap: 4px;
}

.collect-btn:hover {
  opacity: 0.8;
}

/* 主体内容区 */
.main-layout {
  max-width: 1200px;
  margin: 24px auto;
  padding: 0 24px;
}

.desc-card {
  min-height: 400px;
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 16px;
  border-left: 4px solid var(--color-primary);
  padding-left: 12px;
  color: var(--text-color-primary);
}

.rich-text {
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-color-regular);
  white-space: pre-wrap;
  margin-bottom: 24px;
}

/* 企业卡片 */
.company-card {
  position: sticky;
  top: 180px; /* 随滚动悬浮 */
}

.company-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.company-logo {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  border: 1px solid var(--border-color-light);
  object-fit: cover;
}

.company-name {
  font-size: 16px;
  font-weight: bold;
  margin: 0 0 4px 0;
  color: var(--text-color-primary);
}

.company-meta {
  font-size: 13px;
  color: var(--text-color-secondary);
  margin: 0;
}

.company-desc {
  font-size: 14px;
  color: var(--text-color-regular);
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.company-footer {
  text-align: center;
  border-top: 1px solid var(--border-color-lighter);
  padding-top: 12px;
}

/* 移动端适配 */
.mobile-footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100%;
  background: #fff;
  padding: 12px 24px;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 100;
  display: flex;
  justify-content: center;
}

.mobile-apply-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}

@media (max-width: 768px) {
  .job-header {
    position: static;
    padding: 16px 0;
  }

  .header-inner {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-right {
    display: none; /* 移动端隐藏顶部按钮，使用底部悬浮条 */
  }

  .title-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .job-title {
    font-size: 22px;
  }

  .salary {
    font-size: 20px;
  }

  .main-layout {
    padding: 0 16px;
  }

  .company-card {
    position: static;
    margin-top: 24px;
  }
}

@media (min-width: 768px) {
  .hidden-md-and-up {
    display: none;
  }
}
</style>
