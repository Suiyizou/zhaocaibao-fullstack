<template>
  <div class="messages-container">
    <el-card shadow="never" class="messages-card">
      <template #header>
        <div class="messages-header">
          <h3>消息中心</h3>
          <div class="header-actions">
            <el-button type="primary" plain @click="markAllAsRead" :loading="markingAll">
              <el-icon><Check /></el-icon> 标记全部已读
            </el-button>
            <el-button @click="refresh">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading" class="messages-list">
        <el-empty v-if="messages.length === 0" description="暂无消息" />

        <div v-else class="message-items">
          <div
            v-for="msg in messages"
            :key="msg.id"
            :class="['message-item', { unread: msg.isRead === 0 }]"
            @click="toggleRead(msg)"
          >
            <div class="message-header">
              <span class="message-title">{{ msg.title }}</span>
              <span class="message-time">{{ formatTime(msg.createdTime) }}</span>
            </div>
            <div class="message-content">{{ msg.content }}</div>
            <div class="message-footer">
              <el-tag size="small" :type="getMessageTypeTag(msg.type)">{{ msg.typeText || msg.getTypeText?.() }}</el-tag>
              <el-button v-if="msg.isRead === 0" link type="primary" size="small" @click.stop="markAsRead(msg)">
                标记已读
              </el-button>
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
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Check, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getMessageList, markMessageAsRead, markAllMessagesAsRead, getUnreadCount } from '@/api/message'

const loading = ref(false)
const markingAll = ref(false)
const messages = ref([])

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  const diffDays = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (diffDays === 0) {
    // 今天
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays === 1) {
    return '昨天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays < 7) {
    return `${diffDays}天前`
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}

// 获取消息类型标签样式
const getMessageTypeTag = (type) => {
  const map = {
    1: 'info',    // 系统通知
    2: 'warning', // 面试通知
    3: 'success', // 录用通知
    4: 'primary'  // 状态变更通知
  }
  return map[type] || 'info'
}

// 获取消息列表
const fetchMessages = async () => {
  loading.value = true
  try {
    const res = await getMessageList({
      current: pagination.current,
      pageSize: pagination.pageSize
    })
    const data = res.data
    if (data && Array.isArray(data)) {
      messages.value = data
      pagination.total = data.length // 注意：后端目前没有分页，这里用长度
    } else {
      messages.value = []
      pagination.total = 0
    }
  } catch (error) {
    // 错误已由拦截器处理
    messages.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 标记单条消息为已读
const markAsRead = async (msg) => {
  if (msg.isRead === 1) return
  try {
    await markMessageAsRead({ id: msg.id })
    msg.isRead = 1
    ElMessage.success('已标记为已读')
    // 可以触发父组件更新未读数量
  } catch (error) {
    // 错误已由拦截器处理
  }
}

// 标记全部已读
const markAllAsRead = async () => {
  markingAll.value = true
  try {
    await markAllMessagesAsRead()
    // 更新本地所有消息状态
    messages.value.forEach(msg => {
      msg.isRead = 1
    })
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    markingAll.value = false
  }
}

// 点击消息切换已读状态
const toggleRead = async (msg) => {
  if (msg.isRead === 0) {
    await markAsRead(msg)
  }
}

// 刷新
const refresh = () => {
  pagination.current = 1
  fetchMessages()
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchMessages()
}

const handleCurrentChange = (val) => {
  pagination.current = val
  fetchMessages()
}

onMounted(() => {
  fetchMessages()
})
</script>

<style scoped>
.messages-container {
  max-width: 800px;
  margin: 0 auto;
}

.messages-card {
  box-shadow: 0 4px 12px 0 rgba(0,0,0,0.03);
  border: none;
}

.messages-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.messages-list {
  min-height: 400px;
}

.message-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-item {
  padding: 16px;
  border: 1px solid var(--border-color-lighter);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  background-color: white;
}

.message-item:hover {
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.message-item.unread {
  border-left: 4px solid var(--el-color-primary);
  background-color: rgba(var(--el-color-primary-rgb), 0.02);
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-title {
  font-weight: bold;
  font-size: 16px;
  color: var(--text-color-primary);
}

.message-time {
  font-size: 12px;
  color: var(--text-color-secondary);
}

.message-content {
  font-size: 14px;
  color: var(--text-color-regular);
  line-height: 1.6;
  margin-bottom: 12px;
  white-space: pre-wrap;
}

.message-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}
</style>