<template>
  <div class="enterprise-dashboard" v-loading="loading">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="banner-text">
          <h1 class="banner-title">招聘看板</h1>
          <p class="banner-subtitle">实时追踪招聘进度与转化效果</p>
        </div>
        <el-button type="primary" @click="$router.push('/enterprise/jobs/post')">
          <el-icon style="margin-right: 6px;"><Plus /></el-icon>
          发布职位
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :sm="8" v-for="(item, index) in statItems" :key="index">
        <div class="stat-card-wrapper" :style="{ animationDelay: `${index * 0.1}s` }">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-card-header">
              <span class="stat-label">{{ item.title }}</span>
              <el-tag :type="item.tagType" size="small">{{ item.tagText }}</el-tag>
            </div>
            <div class="stat-card-body">
              <div class="stat-icon-wrapper" :style="{ background: item.iconBg }">
                <el-icon :size="28" :style="{ color: item.iconColor }">
                  <component :is="item.icon" />
                </el-icon>
              </div>
              <div class="stat-value">
                <count-to :start-val="0" :end-val="item.value" :duration="1500" />
              </div>
              <div class="stat-trend" :class="item.trendClass">
                <span>{{ item.trendText }}</span>
                <el-icon><component :is="item.trendIcon" /></el-icon>
              </div>
            </div>
          </el-card>
        </div>
      </el-col>
    </el-row>

    <!-- 转化漏斗 -->
    <el-card shadow="never" class="chart-card">
      <template #header>
        <div class="chart-header">
          <div class="header-left">
            <span class="chart-title">
              <el-icon style="vertical-align: middle; margin-right: 8px;"><TrendCharts /></el-icon>
              招聘转化漏斗
            </span>
          </div>
          <el-tooltip content="展示从简历投递到最终录用的转化情况" placement="top">
            <el-icon class="info-icon"><QuestionFilled /></el-icon>
          </el-tooltip>
        </div>
      </template>
      <div ref="chartRef" class="chart-container"></div>
    </el-card>

    <!-- 待办事项 -->
    <el-card shadow="never" class="todo-card">
      <template #header>
        <div class="todo-header">
          <span class="card-title">待办事项</span>
          <el-link type="primary" @click="$router.push('/enterprise/candidates')">
            查看全部
            <el-icon><ArrowRight /></el-icon>
          </el-link>
        </div>
      </template>
      <div class="todo-list">
        <div v-for="(todo, index) in todoList" :key="index" class="todo-item">
          <div class="todo-icon" :style="{ background: todo.iconBg }">
            <el-icon :size="20" :style="{ color: todo.iconColor }">
              <component :is="todo.icon" />
            </el-icon>
          </div>
          <div class="todo-content">
            <div class="todo-title">{{ todo.title }}</div>
            <div class="todo-desc">{{ todo.desc }}</div>
          </div>
          <div class="todo-action">
            <el-button size="small" type="primary" plain @click="todo.action()">
              处理
            </el-button>
          </div>
        </div>
        <el-empty v-if="todoList.length === 0" description="暂无待办事项" :image-size="80" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import {
  DocumentCopy,
  ChatLineSquare,
  UserFilled,
  TrendCharts,
  QuestionFilled,
  ArrowRight,
  Plus,
  Bell,
  VideoPlay,
  Check
} from '@element-plus/icons-vue'
import { getEnterpriseFunnel } from '@/api/dashboard'

const router = useRouter()
const loading = ref(false)
const chartRef = ref(null)
let myChart = null

// 简单的数字滚动组件
const CountTo = {
  props: ['endVal'],
  template: '<span>{{ displayValue }}</span>',
  setup(props) {
    const displayValue = ref(props.endVal)
    return { displayValue }
  }
}

// 统计卡片数据
const statItems = ref([
  {
    title: '今日收到简历',
    value: 0,
    icon: DocumentCopy,
    iconColor: 'var(--color-primary)',
    iconBg: 'var(--color-primary-light-9)',
    tagType: 'primary',
    tagText: '实时',
    trendText: '较昨日',
    trendClass: 'trend-up',
    trendIcon: 'ArrowUp'
  },
  {
    title: '待处理面试',
    value: 0,
    icon: ChatLineSquare,
    iconColor: 'var(--color-warning)',
    iconBg: 'var(--color-warning-light-9)',
    tagType: 'warning',
    tagText: '待办',
    trendText: '需尽快处理',
    trendClass: 'trend-notice',
    trendIcon: 'Bell'
  },
  {
    title: '已入职人数',
    value: 0,
    icon: UserFilled,
    iconColor: 'var(--color-success)',
    iconBg: 'var(--color-success-light-9)',
    tagType: 'success',
    tagText: '累计',
    trendText: '本月新增',
    trendClass: 'trend-up',
    trendIcon: 'Check'
  }
])

// 待办事项列表
const todoList = ref([
  {
    title: '待面试 3 人',
    desc: '张明 - 前端开发工程师，待安排面试时间',
    icon: VideoPlay,
    iconColor: 'var(--color-primary)',
    iconBg: 'var(--color-primary-light-9)',
    action: () => router.push('/enterprise/candidates')
  },
  {
    title: '新简历 5 份',
    desc: '今日收到 5 份新简历，请及时处理',
    icon: DocumentCopy,
    iconColor: 'var(--color-success)',
    iconBg: 'var(--color-success-light-9)',
    action: () => router.push('/enterprise/candidates')
  }
])

// 获取 CSS 变量颜色
const getCssVar = (varName) => {
  return getComputedStyle(document.documentElement).getPropertyValue(varName).trim()
}

// 初始化图表
const initChart = (funnelData) => {
  if (!chartRef.value) return

  const isDark = document.documentElement.classList.contains('dark')
  const bgColor = isDark ? '#1F2024' : '#FFFFFF'
  const textColor = getCssVar('--text-color-regular')

  myChart = echarts.init(chartRef.value)

  // 找出最大值作为基准
  const maxValue = Math.max(...funnelData.map(item => item.value), 1)

  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      backgroundColor: bgColor,
      borderColor: getCssVar('--border-color-base'),
      borderWidth: 1,
      textStyle: { color: getCssVar('--text-color-primary'), fontSize: 13 },
      formatter: '{b}<br/>{c}人',
      extraCssText: 'box-shadow: 0 4px 16px rgba(0,0,0,0.12); border-radius: 12px; padding: 12px 16px;'
    },
    legend: {
      data: ['简历投递', '初筛通过', '面试中', '录用'],
      bottom: 16,
      textStyle: { color: textColor, fontSize: 13 },
      itemWidth: 16,
      itemHeight: 16
    },
    series: [
      {
        name: '招聘漏斗',
        type: 'funnel',
        left: '15%',
        top: 40,
        bottom: 80,
        width: '70%',
        min: 0,
        max: maxValue,
        minSize: '0%',
        maxSize: '100%',
        sort: 'descending',
        gap: 4,
        label: {
          show: true,
          position: 'inside',
          formatter: '{b}\n{c}人',
          fontSize: 13,
          color: '#fff'
        },
        itemStyle: {
          borderColor: bgColor,
          borderWidth: 2,
          borderRadius: 8
        },
        emphasis: {
          label: { fontSize: 14, fontWeight: 600 },
          itemStyle: {
            shadowBlur: 20,
            shadowColor: 'rgba(0,0,0,0.2)'
          }
        },
        data: funnelData
      }
    ],
    animationDuration: 1500,
    animationEasing: 'cubicOut'
  }

  myChart.setOption(option)
}

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getEnterpriseFunnel()
    const data = res.data || {}

    // 更新统计卡片
    statItems.value[0].value = data.todayResumeCount || 0
    statItems.value[1].value = data.pendingInterviewCount || 0
    statItems.value[2].value = data.hiredCount || 0

    // 构造漏斗数据
    const funnelRaw = data.funnel || {}
    const funnelData = [
      { value: funnelRaw.applied || 0, name: '简历投递', itemStyle: { color: getCssVar('--color-primary') } },
      { value: funnelRaw.passed || 0, name: '初筛通过', itemStyle: { color: getCssVar('--color-primary-light-3') } },
      { value: funnelRaw.interviewing || 0, name: '面试中', itemStyle: { color: getCssVar('--color-success') } },
      { value: funnelRaw.hired || 0, name: '录用', itemStyle: { color: getCssVar('--color-warning') } }
    ]

    // 如果所有数据都是 0，给一个最小值避免图表显示异常
    const allZero = funnelData.every(item => item.value === 0)
    if (allZero) {
      funnelData.forEach(item => { item.value = 0 })
    }

    nextTick(() => {
      initChart(funnelData)
    })
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 响应式调整
const handleResize = () => {
  myChart?.resize()
}

// 监听深色模式切换
watch(() => document.documentElement.classList.contains('dark'), () => {
  myChart?.dispose()
  fetchData()
})

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  myChart?.dispose()
})
</script>

<style scoped>
/* ==========================================================================
   容器与布局
   ========================================================================== */
.enterprise-dashboard {
  padding: 0 0 24px 0;
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* ==========================================================================
   欢迎横幅
   ========================================================================== */
.welcome-banner {
  margin-bottom: 24px;
  border-radius: var(--border-radius-large);
  overflow: hidden;
}

.banner-content {
  position: relative;
  padding: 28px 24px;
  background: linear-gradient(135deg, #52C41A 0%, #73D13D 50%, #1677FF 100%);
  border-radius: var(--border-radius-large);
  overflow: hidden;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.banner-text {
  position: relative;
  z-index: 2;
}

.banner-title {
  font-size: 26px;
  font-weight: 700;
  color: #FFFFFF;
  margin: 0 0 6px 0;
  letter-spacing: 0.5px;
}

.banner-subtitle {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0;
}

/* ==========================================================================
   统计卡片
   ========================================================================== */
.stat-row {
  margin-bottom: 16px;
}

.stat-card-wrapper {
  animation: slideUp 0.5s ease-out backwards;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stat-card {
  border: none;
  border-radius: var(--border-radius-large);
  background: var(--bg-color-container);
  transition: all 0.3s var(--transition-ease);
  overflow: hidden;
  height: 100%;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--box-shadow-medium);
}

.stat-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  border-bottom: 1px solid var(--border-color-light);
}

.stat-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-color-secondary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-card-body {
  padding: 20px;
  position: relative;
}

.stat-icon-wrapper {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius-medium);
  transition: transform 0.3s var(--transition-ease);
}

.stat-card:hover .stat-icon-wrapper {
  transform: scale(1.1) rotate(8deg);
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: var(--text-color-primary);
  line-height: 1;
  margin-bottom: 12px;
  font-variant-numeric: tabular-nums;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
}

.trend-up {
  color: var(--color-success);
}

.trend-notice {
  color: var(--color-warning);
}

/* ==========================================================================
   图表卡片
   ========================================================================== */
.chart-card {
  margin-bottom: 16px;
  border: none;
  border-radius: var(--border-radius-large);
  background: var(--bg-color-container);
}

.chart-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color-primary);
  display: flex;
  align-items: center;
}

.info-icon {
  color: var(--text-color-secondary);
  cursor: help;
  font-size: 18px;
  transition: color 0.2s;
}

.info-icon:hover {
  color: var(--color-primary);
}

.chart-container {
  height: 420px;
  width: 100%;
}

/* ==========================================================================
   待办事项卡片
   ========================================================================== */
.todo-card {
  border: none;
  border-radius: var(--border-radius-large);
  background: var(--bg-color-container);
}

.todo-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color-primary);
}

.todo-list {
  padding: 8px 0;
}

.todo-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-radius: var(--border-radius-medium);
  transition: all 0.2s var(--transition-ease);
  gap: 16px;
}

.todo-item:hover {
  background: var(--bg-color-hover);
}

.todo-icon {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius-medium);
  flex-shrink: 0;
  transition: transform 0.2s;
}

.todo-item:hover .todo-icon {
  transform: scale(1.08);
}

.todo-content {
  flex: 1;
  min-width: 0;
}

.todo-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-color-primary);
  margin-bottom: 4px;
}

.todo-desc {
  font-size: 13px;
  color: var(--text-color-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.todo-action {
  flex-shrink: 0;
}

/* ==========================================================================
   响应式适配
   ========================================================================== */
@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .banner-title {
    font-size: 20px;
  }

  .stat-value {
    font-size: 28px;
  }

  .chart-container {
    height: 320px;
  }
}
</style>
