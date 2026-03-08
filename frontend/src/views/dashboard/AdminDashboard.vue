<template>
  <div class="dashboard-container" v-loading="loading">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="banner-text">
          <h1 class="banner-title">平台概览</h1>
          <p class="banner-subtitle">实时掌握平台运营数据与趋势</p>
        </div>
        <div class="banner-decoration">
          <div class="deco-circle deco-1"></div>
          <div class="deco-circle deco-2"></div>
          <div class="deco-circle deco-3"></div>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :sm="12" :lg="6" v-for="(item, index) in cardData" :key="index">
        <div class="stat-card-wrapper" :style="{ animationDelay: `${index * 0.1}s` }">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-card-header">
              <span class="stat-label">{{ item.title }}</span>
              <div class="stat-icon-wrapper" :style="{ background: item.iconBg }">
                <el-icon :size="24" :style="{ color: item.iconColor }">
                  <component :is="item.icon" />
                </el-icon>
              </div>
            </div>
            <div class="stat-card-body">
              <div class="stat-value">
                <count-to :start-val="0" :end-val="item.value" :duration="1500" />
              </div>
              <div class="stat-trend" :class="item.trendClass">
                <el-icon v-if="item.trend"><ArrowUp /></el-icon>
                <el-icon v-else><ArrowDown /></el-icon>
                <span>{{ item.trendText }}</span>
              </div>
            </div>
            <div class="stat-card-footer">
              <div class="stat-progress">
                <el-progress
                  :percentage="item.progress"
                  :stroke-width="4"
                  :show-text="false"
                  :color="item.progressColor"
                />
              </div>
            </div>
          </el-card>
        </div>
      </el-col>
    </el-row>

    <!-- 趋势图表 -->
    <el-card shadow="never" class="chart-card">
      <template #header>
        <div class="chart-header">
          <div class="header-left">
            <span class="chart-title">投递趋势分析</span>
            <el-tag size="small" type="info">近 7 日数据</el-tag>
          </div>
          <div class="header-right">
            <el-radio-group v-model="chartType" size="small">
              <el-radio-button label="line">
                <el-icon><DataLine /></el-icon>
              </el-radio-button>
              <el-radio-button label="bar">
                <el-icon><Histogram /></el-icon>
              </el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>
      <div ref="chartRef" class="chart-container"></div>
    </el-card>

    <!-- 快捷操作 -->
    <el-card shadow="never" class="quick-actions-card">
      <template #header>
        <div class="quick-actions-header">
          <span class="card-title">快捷操作</span>
        </div>
      </template>
      <el-row :gutter="12">
        <el-col :xs="12" :sm="8" :md="6">
          <div class="quick-action-item" @click="$router.push('/admin/audit')">
            <div class="action-icon" style="background: linear-gradient(135deg, #1677FF 0%, #4096FF 100%);">
              <el-icon :size="24"><Stamp /></el-icon>
            </div>
            <span class="action-label">企业审核</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="quick-action-item" @click="$router.push('/admin/users')">
            <div class="action-icon" style="background: linear-gradient(135deg, #52C41A 0%, #73D13D 100%);">
              <el-icon :size="24"><User /></el-icon>
            </div>
            <span class="action-label">用户管理</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="quick-action-item" @click="$router.push('/admin/audit')">
            <div class="action-icon" style="background: linear-gradient(135deg, #FAAD14 0%, #FFC53D 100%);">
              <el-icon :size="24"><DocumentCopy /></el-icon>
            </div>
            <span class="action-label">简历处理</span>
          </div>
        </el-col>
        <el-col :xs="12" :sm="8" :md="6">
          <div class="quick-action-item" @click="$router.push('/admin/users')">
            <div class="action-icon" style="background: linear-gradient(135deg, #FF4D4F 0%, #FF7875 100%);">
              <el-icon :size="24"><Setting /></el-icon>
            </div>
            <span class="action-label">系统设置</span>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch, computed } from 'vue'
import * as echarts from 'echarts'
import {
  User,
  OfficeBuilding,
  Briefcase,
  DocumentCopy,
  ArrowUp,
  ArrowDown,
  DataLine,
  Histogram,
  Stamp,
  Setting
} from '@element-plus/icons-vue'
import { getAdminDashboard } from '@/api/dashboard'

// 简单的数字滚动组件
const CountTo = {
  props: ['endVal'],
  template: '<span>{{ displayValue }}</span>',
  setup(props) {
    const displayValue = ref(props.endVal)
    return { displayValue }
  }
}

const loading = ref(false)
const chartRef = ref(null)
const chartType = ref('line')
let myChart = null

// 获取 CSS 变量颜色
const getCssVar = (varName) => {
  return getComputedStyle(document.documentElement).getPropertyValue(varName).trim()
}

// 卡片数据配置
const cardData = ref([
  { title: '用户总数', value: 0, icon: User, iconColor: 'var(--color-primary)', iconBg: 'var(--color-primary-light-9)', trend: true, trendText: '+12.5%', trendClass: 'trend-up', progress: 75, progressColor: '#1677FF' },
  { title: '企业总数', value: 0, icon: OfficeBuilding, iconColor: 'var(--color-success)', iconBg: 'var(--color-success-light-9)', trend: true, trendText: '+8.2%', trendClass: 'trend-up', progress: 60, progressColor: '#52C41A' },
  { title: '招聘职位', value: 0, icon: Briefcase, iconColor: 'var(--color-warning)', iconBg: 'var(--color-warning-light-9)', trend: false, trendText: '-3.1%', trendClass: 'trend-down', progress: 45, progressColor: '#FAAD14' },
  { title: '累计投递', value: 0, icon: DocumentCopy, iconColor: 'var(--color-danger)', iconBg: 'var(--color-danger-light-9)', trend: true, trendText: '+22.8%', trendClass: 'trend-up', progress: 88, progressColor: '#FF4D4F' }
])

// 初始化图表
const initChart = (dates, values) => {
  if (!chartRef.value) return

  const isDark = document.documentElement.classList.contains('dark')
  const gridColor = isDark ? '#3D3F45' : '#E5E6EB'
  const textColor = getCssVar('--text-color-secondary')

  myChart = echarts.init(chartRef.value)

  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: getCssVar('--border-color-base'),
      borderWidth: 1,
      textStyle: { color: getCssVar('--text-color-primary') },
      formatter: '{b}<br/>投递量：{c}',
      extraCssText: 'box-shadow: 0 4px 16px rgba(0,0,0,0.12); border-radius: 8px;'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: chartType.value === 'bar' ? true : false,
      data: dates,
      axisLine: { lineStyle: { color: gridColor } },
      axisLabel: {
        color: textColor,
        margin: 16,
        fontSize: 12
      },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      splitLine: {
        lineStyle: {
          type: 'dashed',
          color: gridColor,
          width: 1
        }
      },
      axisLabel: {
        color: textColor,
        margin: 16
      },
      axisTick: { show: false }
    },
    series: [
      {
        name: '投递量',
        type: chartType.value === 'line' ? 'line' : 'bar',
        smooth: chartType.value === 'line',
        symbol: 'circle',
        symbolSize: chartType.value === 'line' ? 8 : 0,
        barWidth: '40%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: getCssVar('--color-primary') },
            { offset: 1, color: getCssVar('--color-primary-light-5') }
          ]),
          borderRadius: chartType.value === 'bar' ? [8, 8, 0, 0] : 0
        },
        lineStyle: {
          width: 3,
          color: getCssVar('--color-primary')
        },
        areaStyle: chartType.value === 'line' ? {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(22, 119, 255, 0.3)' },
            { offset: 1, color: 'rgba(22, 119, 255, 0.02)' }
          ])
        } : null,
        data: values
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
    const res = await getAdminDashboard()
    const data = res.data || {}

    // 更新卡片数据
    cardData.value[0].value = data.userCount || 0
    cardData.value[1].value = data.enterpriseCount || 0
    cardData.value[2].value = data.jobCount || 0
    cardData.value[3].value = data.applyCount || 0

    // 更新图表数据
    const dates = data.trend?.dates || getLast7Days()
    const values = data.trend?.values || [0, 0, 0, 0, 0, 0, 0]

    nextTick(() => {
      initChart(dates, values)
    })
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getLast7Days = () => {
  const dates = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    dates.push(`${d.getMonth() + 1}/${d.getDate()}`)
  }
  return dates
}

const handleResize = () => {
  myChart?.resize()
}

watch(() => chartType.value, () => {
  fetchData()
})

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
.dashboard-container {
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
  padding: 32px 24px;
  background: linear-gradient(135deg, #1677FF 0%, #4096FF 50%, #52C41A 100%);
  border-radius: var(--border-radius-large);
  overflow: hidden;
}

.banner-text {
  position: relative;
  z-index: 2;
}

.banner-title {
  font-size: 28px;
  font-weight: 700;
  color: #FFFFFF;
  margin: 0 0 8px 0;
  letter-spacing: 0.5px;
}

.banner-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0;
}

.banner-decoration {
  position: absolute;
  top: 0;
  right: 0;
  width: 200px;
  height: 100%;
  pointer-events: none;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.deco-1 {
  width: 120px;
  height: 120px;
  top: -40px;
  right: 20px;
}

.deco-2 {
  width: 80px;
  height: 80px;
  top: 40px;
  right: 80px;
}

.deco-3 {
  width: 60px;
  height: 60px;
  bottom: 20px;
  right: 40px;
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
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color-light);
}

.stat-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-color-secondary);
}

.stat-icon-wrapper {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius-medium);
  transition: transform 0.3s;
}

.stat-card:hover .stat-icon-wrapper {
  transform: scale(1.1) rotate(5deg);
}

.stat-card-body {
  padding: 20px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-color-primary);
  line-height: 1;
  margin-bottom: 8px;
  font-variant-numeric: tabular-nums;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 500;
}

.trend-up {
  color: var(--color-success);
}

.trend-down {
  color: var(--color-danger);
}

.stat-card-footer {
  padding: 0 20px 16px;
}

.stat-progress {
  height: 4px;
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
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color-primary);
}

.chart-container {
  height: 360px;
  width: 100%;
}

/* ==========================================================================
   快捷操作
   ========================================================================== */
.quick-actions-card {
  border: none;
  border-radius: var(--border-radius-large);
  background: var(--bg-color-container);
}

.quick-actions-header {
  display: flex;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color-primary);
}

.quick-action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 12px;
  border-radius: var(--border-radius-medium);
  cursor: pointer;
  transition: all 0.3s var(--transition-ease);
  gap: 12px;
}

.quick-action-item:hover {
  background: var(--bg-color-hover);
  transform: translateY(-2px);
}

.action-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius-medium);
  color: #FFFFFF;
  transition: transform 0.3s;
}

.quick-action-item:hover .action-icon {
  transform: scale(1.1);
}

.action-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-color-regular);
  text-align: center;
}

/* ==========================================================================
   响应式适配
   ========================================================================== */
@media (max-width: 768px) {
  .banner-title {
    font-size: 22px;
  }

  .stat-value {
    font-size: 26px;
  }

  .chart-container {
    height: 280px;
  }
}
</style>
