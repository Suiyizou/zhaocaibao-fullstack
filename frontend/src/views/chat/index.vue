<template>
  <div class="chat-container">
    <el-card shadow="never" class="chat-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <h3>{{ chatTitle }}</h3>
            <el-tag :type="isConnected ? 'success' : 'danger'" size="small">
              {{ isConnected ? '已连接' : '未连接' }}
            </el-tag>
          </div>
          <div class="header-right">
            <el-button @click="refresh" :disabled="!isConnected" circle>
              <el-icon><Refresh /></el-icon>
            </el-button>
          </div>
        </div>
      </template>

      <el-empty v-if="!currentUserId" description="请先登录" />

      <div v-else class="chat-content">
        <!-- 聊天主区域 -->
        <div class="chat-main">
          <!-- 左侧聊天列表 -->
          <div class="chat-list-panel" v-if="showChatList">
            <div class="panel-header">
              <span>消息列表</span>
              <el-button link type="primary" @click="toggleChatList">
                <el-icon><Close /></el-icon>
              </el-button>
            </div>

            <!-- 标签页切换 -->
            <el-tabs v-model="activeTab" class="chat-tabs" @tab-change="handleTabChange">
              <el-tab-pane label="消息" name="messages"></el-tab-pane>
              <el-tab-pane label="联系人" name="contacts"></el-tab-pane>
            </el-tabs>

            <el-scrollbar class="chat-list">
              <!-- 消息列表 -->
              <template v-if="activeTab === 'messages'">
                <div
                  v-for="chat in chatList"
                  :key="`${chat.userId}-${chat.jobId}`"
                  :class="['chat-item', { active: currentChat?.userId === chat.userId && currentChat?.jobId === chat.jobId }]"
                  @click="selectChat(chat)"
                >
                  <div class="chat-avatar">
                    <!-- 根据 avatarType 显示不同的头像 -->
                    <el-avatar v-if="chat.avatarType === 'applicant'" :size="48" :src="getAvatarUrl(chat.applicantAvatar)">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                    <el-avatar v-else :size="48" :src="getAvatarUrl(chat.enterpriseLogo)">
                      <el-icon><OfficeBuilding /></el-icon>
                    </el-avatar>
                  </div>
                  <div class="chat-info">
                    <div class="chat-top">
                      <!-- 根据 avatarType 显示不同的名称 -->
                      <span class="chat-name">{{ chat.avatarType === 'applicant' ? chat.applicantName : chat.enterpriseName }}</span>
                      <span class="chat-time">{{ formatTime(chat.lastMessageTime) }}</span>
                    </div>
                    <div class="chat-bottom">
                      <span class="chat-job">{{ chat.jobTitle }}</span>
                      <span :class="['chat-preview', { unread: chat.unreadCount > 0 }]">
                        {{ chat.lastMessage }}
                        <el-tag v-if="chat.unreadCount > 0" type="danger" size="small" round>
                          {{ chat.unreadCount }}
                        </el-tag>
                      </span>
                    </div>
                  </div>
                </div>
                <el-empty v-if="chatList.length === 0" description="暂无消息" :image-size="60" />
              </template>

              <!-- 联系人列表 -->
              <template v-else-if="activeTab === 'contacts'">
                <!-- 企业用户视角：显示求职者列表 -->
                <div
                  v-if="userRole === 'ENTERPRISE'"
                  v-for="contact in contactList"
                  :key="contact.userId"
                  class="chat-item"
                  @click="startChat(contact)"
                >
                  <div class="chat-avatar">
                    <el-avatar :size="48" :src="getAvatarUrl(contact.userAvatar)">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                  </div>
                  <div class="chat-info">
                    <div class="chat-top">
                      <span class="chat-name">{{ contact.userName }}</span>
                    </div>
                    <div class="chat-bottom">
                      <span class="chat-job">{{ contact.jobTitle }}</span>
                      <span class="chat-preview">点击开始聊天</span>
                    </div>
                  </div>
                </div>
                <!-- 求职者视角：显示企业列表 -->
                <template v-else>
                  <div
                    v-for="contact in contactList"
                    :key="contact.enterpriseId"
                    class="chat-item"
                    @click="startChat(contact)"
                  >
                    <div class="chat-avatar">
                      <el-avatar :size="48" :src="getAvatarUrl(contact.enterpriseLogo)">
                        <el-icon><OfficeBuilding /></el-icon>
                      </el-avatar>
                    </div>
                    <div class="chat-info">
                      <div class="chat-top">
                        <span class="chat-name">{{ contact.enterpriseName }}</span>
                      </div>
                      <div class="chat-bottom">
                        <span class="chat-job">{{ contact.jobTitle }}</span>
                        <span class="chat-preview">点击开始聊天</span>
                      </div>
                    </div>
                  </div>
                </template>
                <el-empty v-if="contactList.length === 0" description="暂无联系人，先去投递简历吧" :image-size="60" />
              </template>
            </el-scrollbar>
          </div>

          <!-- 右侧聊天窗口 -->
          <div class="chat-window">
            <!-- 未选择聊天时的提示 -->
            <el-empty v-if="!currentChat" description="选择一个聊天开始对话" :image-size="100">
              <el-button type="primary" @click="toggleChatList" v-if="!showChatList">
                查看消息列表
              </el-button>
            </el-empty>

            <!-- 聊天窗口 -->
            <template v-else>
              <!-- 聊天头部 -->
              <div class="window-header">
                <div class="window-left">
                  <el-button link @click="toggleChatList" v-if="!showChatList">
                    <el-icon><List /></el-icon>
                  </el-button>
                  <div class="window-info">
                    <!-- 根据 avatarType 显示不同的头像 -->
                    <el-avatar v-if="currentChat.avatarType === 'applicant'" :size="36" :src="getAvatarUrl(currentChat.applicantAvatar)">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                    <el-avatar v-else :size="36" :src="getAvatarUrl(currentChat.enterpriseLogo)">
                      <el-icon><OfficeBuilding /></el-icon>
                    </el-avatar>
                    <div class="window-text">
                      <!-- 根据 avatarType 显示不同的名称 -->
                      <span class="window-name">{{ currentChat.avatarType === 'applicant' ? currentChat.applicantName : currentChat.enterpriseName }}</span>
                      <span class="window-status" :class="{ online: currentChat.online }">
                        {{ currentChat.online ? '在线' : '离线' }}
                      </span>
                    </div>
                  </div>
                </div>
                <div class="window-right">
                  <el-tooltip content="职位详情">
                    <el-button link type="primary" @click="viewJob">
                      <el-icon><Document /></el-icon>
                    </el-button>
                  </el-tooltip>
                </div>
              </div>

              <!-- 消息列表 -->
              <el-scrollbar ref="messageScroll" class="message-list">
                <div v-for="msg in messages" :key="msg.id" :class="['message-item', getMessageClass(msg)]">
                  <!-- 对方消息 -->
                  <div class="message-avatar" v-if="msg.type === 'RECEIVER_MSG'">
                    <el-avatar v-if="currentChat?.avatarType === 'applicant'" :size="40" :src="getAvatarUrl(currentChat?.applicantAvatar)">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                    <el-avatar v-else :size="40" :src="getAvatarUrl(currentChat?.enterpriseLogo)">
                      <el-icon><OfficeBuilding /></el-icon>
                    </el-avatar>
                  </div>
                  <div class="message-content" v-if="msg.type === 'RECEIVER_MSG' || msg.type === 'SEND_MSG'">
                    <div class="message-sender" v-if="msg.type === 'RECEIVER_MSG'">
                      {{ msg.senderName || (currentChat?.avatarType === 'applicant' ? currentChat?.applicantName : currentChat?.enterpriseName) }}
                    </div>
                    <div class="message-bubble">
                      {{ msg.content }}
                    </div>
                    <div class="message-meta">
                      <span>{{ formatMessageTime(msg.sendTime || msg.createTime) }}</span>
                      <el-icon v-if="msg.type === 'SEND_MSG' && msg.isRead" class="read-icon">
                        <Select />
                      </el-icon>
                    </div>
                  </div>
                  <!-- 自己发送的消息 -->
                  <div class="message-avatar" v-if="msg.type === 'SEND_MSG'">
                    <el-avatar :size="40" :src="getAvatarUrl(userAvatar) || defaultAvatar">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                  </div>
                  <!-- 系统消息 -->
                  <div v-if="msg.type === 'JOIN_MSG' || msg.type === 'LEAVE_MSG'" class="message-content system-message-content">
                    <div class="message-bubble">
                      <span class="system-msg">{{ msg.content }}</span>
                    </div>
                  </div>
                </div>
              </el-scrollbar>

              <!-- 输入区域 -->
              <div class="input-area">
                <div class="input-tools">
                  <el-tooltip content="发送简历">
                    <el-button link size="small">
                      <el-icon><Document /></el-icon>
                    </el-button>
                  </el-tooltip>
                  <el-tooltip content="发送图片">
                    <el-button link size="small">
                      <el-icon><Picture /></el-icon>
                    </el-button>
                  </el-tooltip>
                </div>
                <div class="input-wrapper">
                  <el-input
                    v-model="messageInput"
                    placeholder="输入消息..."
                    :rows="3"
                    type="textarea"
                    @keydown.enter.exact.prevent="sendMessage"
                    resize="none"
                  />
                  <el-button type="primary" @click="sendMessage" :disabled="!messageInput.trim()" round>
                    发送
                  </el-button>
                </div>
              </div>
            </template>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh,
  Close,
  List,
  OfficeBuilding,
  Document,
  Picture,
  User,
  Select
} from '@element-plus/icons-vue'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'

// 兼容处理：SockJS 挂载到 window 供@stomp/stompjs 使用
window.SockJS = SockJS

const route = useRoute()
const router = useRouter()

// 用户信息
const currentUserId = ref(null)
const userAvatar = ref(null)
const userRole = ref(null)  // 用户角色：APPLICANT-求职者，ENTERPRISE-企业用户

// 默认头像
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b9d39891901524e712178ee14d608.png'

// WebSocket 连接
const stompClient = ref(null)
const isConnected = ref(false)
const heartbeatInterval = ref(null)  // 心跳定时器

// 聊天数据
const showChatList = ref(true)
const chatList = ref([])
const currentChat = ref(null)
const messages = ref([])
const messageInput = ref('')

// 联系人列表
const contactList = ref([])
const activeTab = ref('messages') // 当前激活的标签页：messages-消息，contacts-联系人

// 在线用户集合
const onlineUsers = ref(new Set())

// 聊天标题
const chatTitle = computed(() => {
  if (!currentChat.value) return '在线聊天'
  // 根据 avatarType 显示不同的名称
  return currentChat.value.avatarType === 'applicant'
    ? currentChat.value.applicantName
    : currentChat.value.enterpriseName
})

// 获取当前用户 ID 和角色
const loadCurrentUser = () => {
  const token = localStorage.getItem('token')
  if (!token) {
    router.push('/login')
    return false
  }
  try {
    const payload = JSON.parse(atob(token.split('.')[1]))
    currentUserId.value = payload.sub
    userRole.value = payload.role || payload.roles || ''  // 获取用户角色

    // 优先从 localStorage 获取 avatar（因为 token 中不包含 avatar）
    userAvatar.value = localStorage.getItem('userAvatar') || null

    console.log('当前用户信息:', {
      userId: currentUserId.value,
      role: userRole.value,
      avatar: userAvatar.value
    })
    return true
  } catch (e) {
    console.error('Token 解析失败:', e)
    router.push('/login')
    return false
  }
}

// 获取完整的头像 URL
const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  // 如果已经是完整 URL，直接返回
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    console.log('头像 URL（完整）:', avatar)
    return avatar
  }
  // 否则拼接基础 URL
  const baseUrl = import.meta.env.VITE_RESOURCE_URL || 'http://localhost:8080'
  const fullUrl = `${baseUrl}${avatar}`
  console.log('头像 URL（拼接）:', fullUrl, '原始:', avatar)
  return fullUrl
}

// 初始化 WebSocket 连接
const initWebSocket = () => {
  const token = localStorage.getItem('token')
  // 修复：使用正确的环境变量或直接使用默认值
  const baseUrl = import.meta.env.VITE_RESOURCE_URL || 'http://localhost:8080'

  console.log('WebSocket 连接地址:', `${baseUrl}/ws-chat`)
  console.log('Token:', token ? token.substring(0, 20) + '...' : '无')
  console.log('用户角色:', userRole.value)

  // 使用 URL 参数传递 token，确保 SockJS XHR 轮询也能传递
  const wsUrl = `${baseUrl}/ws-chat?token=${encodeURIComponent(token || '')}`
  console.log('WebSocket URL:', wsUrl.replace(token?.substring(0, 20) || '', '***'))

  stompClient.value = new Client({
    brokerURL: wsUrl,
    connectHeaders: {
      token: token || ''
    },
    debug: (str) => {
      console.log('STOMP Debug:', str)
    },
    reconnectDelay: 3000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000
  })

  stompClient.value.onConnect = (frame) => {
    console.log('WebSocket 已连接', frame)
    console.log('STOMP Session ID:', stompClient.value?.configuration?.connectHeaders?.['heart-beat'])
    isConnected.value = true

    // 订阅个人消息队列
    const msgSub = stompClient.value.subscribe('/user/queue/messages', (message) => {
      console.log('=== 收到个人消息:', message.body)
      const body = JSON.parse(message.body)
      onMessageReceived(body)
    })
    console.log('=== 已订阅 /user/queue/messages, subscription id:', msgSub.id)

    // 订阅消息已读通知
    const readSub = stompClient.value.subscribe('/user/queue/messages-read', (message) => {
      console.log('=== 收到消息已读通知:', message.body)
      const body = JSON.parse(message.body)
      onMessagesRead(body)
    })
    console.log('=== 已订阅 /user/queue/messages-read, subscription id:', readSub.id)

    // 订阅在线状态广播
    const onlineSub = stompClient.value.subscribe('/topic/online-status', (message) => {
      console.log('=== 收到在线状态变化:', message.body)
      const body = JSON.parse(message.body)
      onOnlineStatusChange(body)
    })
    console.log('=== 已订阅 /topic/online-status, subscription id:', onlineSub.id)

    // 加载聊天列表
    console.log('=== 准备加载聊天列表...')
    loadChatList()

    // 发送心跳
    startHeartbeat()
  }

  stompClient.value.onStompError = (frame) => {
    console.error('STOMP 错误:', frame)
    isConnected.value = false
    ElMessage.error('聊天服务连接失败')
  }

  stompClient.value.onWebSocketError = (error) => {
    console.error('WebSocket 错误:', error)
    isConnected.value = false
  }

  stompClient.value.onDisconnect = () => {
    console.log('WebSocket 已断开')
    isConnected.value = false
  }

  stompClient.value.activate()
}

// 处理接收到的消息
const onMessageReceived = (message) => {
  console.log('收到消息:', message)

  // 根据发送者 ID 判断消息类型（注意类型转换）
  const isSelf = String(message.senderId) === String(currentUserId.value)
  if (isSelf) {
    message.type = 'SEND_MSG'  // 自己发送的消息
  } else {
    message.type = 'RECEIVER_MSG'  // 对方发送的消息
  }

  // 如果是当前聊天窗口，添加到消息列表
  if (currentChat.value && message.jobId === currentChat.value.jobId) {
    // 检查是否已存在（避免重复添加）
    const exists = messages.value.some(msg => msg.id === message.id)
    if (!exists) {
      messages.value.push(message)
      scrollToBottom()
    }
  }

  // 更新聊天列表
  updateChatList(message)
}

// 处理消息已读
const onMessagesRead = (data) => {
  console.log('消息已读:', data)
  messages.value.forEach(msg => {
    if (msg.senderId === data.senderId && msg.jobId === data.jobId) {
      msg.isRead = true
    }
  })
}

// 处理在线状态变化
const onOnlineStatusChange = (data) => {
  console.log('在线状态变化:', data)
  if (data.online) {
    onlineUsers.value.add(data.userId)
  } else {
    onlineUsers.value.delete(data.userId)
  }
  // 更新聊天列表中的在线状态
  chatList.value.forEach(chat => {
    if (chat.userId === data.userId) {
      chat.online = data.online
    }
  })
  // 更新当前聊天的在线状态
  if (currentChat.value && currentChat.value.userId === data.userId) {
    currentChat.value.online = data.online
  }
}

// 发送心跳
const startHeartbeat = () => {
  // 清除之前的定时器
  if (heartbeatInterval.value) {
    clearInterval(heartbeatInterval.value)
  }
  // 每 30 秒发送一次心跳
  heartbeatInterval.value = setInterval(() => {
    if (stompClient.value && stompClient.value.connected) {
      stompClient.value.publish({
        destination: '/app/chat/heartbeat',
        body: JSON.stringify({
          userId: currentUserId.value,
          timestamp: Date.now()
        })
      })
      console.log('心跳发送成功')
    }
  }, 30000)
}

// 聊天列表订阅
const chatListSubscription = ref(null)

// 加载聊天列表
const loadChatList = () => {
  if (!stompClient.value || !stompClient.value.connected) {
    console.error('WebSocket 未连接，无法加载聊天列表')
    return
  }

  console.log('=== [CHAT LIST] 开始加载聊天列表...')

  // 取消之前的订阅
  if (chatListSubscription.value) {
    chatListSubscription.value.unsubscribe()
  }

  // 订阅聊天列表响应 (后端使用 convertAndSendToUser 或 @SendToUser，会发送到 /user/{userId}/queue/my-chats)
  chatListSubscription.value = stompClient.value.subscribe('/user/queue/my-chats', (message) => {
    console.log('=== [CHAT LIST] 收到聊天列表消息:', message.body)
    const data = JSON.parse(message.body)
    console.log('=== [CHAT LIST] 解析后的数据:', data)
    if (data.chats) {
      chatList.value = data.chats.map(chat => ({
        userId: chat.userId,  // 对方用户 ID
        jobId: chat.jobId,
        enterpriseId: chat.enterpriseId,
        enterpriseName: chat.enterpriseName,
        enterpriseLogo: chat.enterpriseLogo || '',
        jobTitle: chat.jobTitle,
        lastMessage: chat.lastMessage,
        lastMessageTime: chat.lastMessageTime,
        unreadCount: chat.unreadCount,
        online: chat.online,
        avatarType: chat.avatarType || 'enterprise',  // 头像类型：enterprise-企业，applicant-求职者
        applicantId: chat.applicantId,
        applicantName: chat.applicantName,
        applicantAvatar: chat.applicantAvatar
      }))
      // 初始化在线用户集合
      chatList.value.forEach(chat => {
        if (chat.online) {
          onlineUsers.value.add(chat.userId)
        }
      })
      console.log('聊天列表已加载:', chatList.value.length, '条记录')
    }
  })

  console.log('=== [CHAT LIST] 订阅已创建，准备发送请求...')

  // 发送请求
  stompClient.value.publish({
    destination: '/app/chat/my-chats',
    body: JSON.stringify({ userId: currentUserId.value })
  })
  console.log('=== [CHAT LIST] 请求已发送到 /app/chat/my-chats')
}

// 加载联系人列表
const loadContactList = () => {
  if (!stompClient.value || !stompClient.value.connected) {
    console.error('WebSocket 未连接，无法加载联系人列表')
    return
  }

  console.log('=== 开始加载联系人列表...')
  console.log('当前用户 ID:', currentUserId.value)
  console.log('当前用户角色:', userRole.value)

  // 订阅联系人列表响应（后端使用 convertAndSendToUser，会发送到 /user/{userId}/queue/contacts）
  const subscribeDest = `/user/queue/contacts`
  console.log('=== 订阅地址:', subscribeDest)

  // 先订阅（使用一次性的方式）
  const subscription = stompClient.value.subscribe(subscribeDest, (message) => {
    console.log('=== 收到联系人列表响应:', message.body)
    const data = JSON.parse(message.body)
    console.log('=== 解析后的数据:', data)
    if (Array.isArray(data)) {
      if (userRole.value === 'ENTERPRISE') {
        // 企业用户视角：联系人是求职者
        contactList.value = data.map(contact => ({
          userId: contact.userId,
          userName: contact.userName,
          userAvatar: contact.userAvatar || '',
          jobId: contact.jobId,
          jobTitle: contact.jobTitle
        }))
      } else {
        // 求职者视角：联系人是企业
        contactList.value = data.map(contact => ({
          enterpriseId: contact.enterpriseId,
          enterpriseName: contact.enterpriseName,
          enterpriseLogo: contact.enterpriseLogo || '',
          userId: contact.userId,
          jobId: contact.jobId,
          jobTitle: contact.jobTitle
        }))
      }
      console.log('=== 联系人列表已更新:', contactList.value.length, '条记录')
    } else {
      console.warn('=== 联系人数据不是数组:', data)
      contactList.value = []
    }
    // 取消订阅
    subscription.unsubscribe()
    console.log('=== 已取消订阅')
  })

  // 发送请求
  console.log('=== 发送联系人列表请求到 /app/chat/contacts')
  stompClient.value.publish({
    destination: '/app/chat/contacts',
    body: JSON.stringify({})
  })
}

// 开始聊天（从联系人列表）
const startChat = (contact) => {
  if (!stompClient.value || !stompClient.value.connected) return

  // 订阅会话创建响应
  const replyTo = `/user/queue/session-created`
  stompClient.value.subscribe(replyTo, (message) => {
    const session = JSON.parse(message.body)
    if (session) {
      // 根据用户角色创建不同的聊天对象
      let chat
      if (userRole.value === 'ENTERPRISE') {
        // 企业用户视角：聊天对象是求职者
        chat = {
          userId: contact.userId,  // 求职者用户 ID
          jobId: session.jobId || contact.jobId,
          avatarType: 'applicant',
          applicantId: contact.userId,
          applicantName: contact.userName,
          applicantAvatar: contact.userAvatar,
          enterpriseName: session.enterpriseName || '',
          enterpriseLogo: session.enterpriseLogo || '',
          jobTitle: contact.jobTitle,
          lastMessage: '',
          lastMessageTime: new Date().toISOString(),
          unreadCount: 0,
          online: false
        }
      } else {
        // 求职者视角：聊天对象是企业
        chat = {
          userId: contact.userId,  // 企业用户 ID
          jobId: contact.jobId,
          enterpriseId: contact.enterpriseId,
          enterpriseName: contact.enterpriseName,
          enterpriseLogo: contact.enterpriseLogo,
          avatarType: 'enterprise',
          jobTitle: contact.jobTitle,
          lastMessage: '',
          lastMessageTime: new Date().toISOString(),
          unreadCount: 0,
          online: false
        }
      }
      selectChat(chat)
    }
  })

  // 发送创建会话请求
  stompClient.value.publish({
    destination: '/app/chat/create-session',
    body: JSON.stringify({
      jobId: contact.jobId,
      enterpriseId: contact.enterpriseId || null
    })
  })
}

// 切换标签页
const handleTabChange = (tab) => {
  if (tab === 'contacts' && contactList.value.length === 0) {
    loadContactList()
  }
}

// 更新聊天列表
const updateChatList = (message) => {
  const index = chatList.value.findIndex(c => c.jobId === message.jobId)
  if (index >= 0) {
    chatList.value[index].lastMessage = message.content
    chatList.value[index].lastMessageTime = message.sendTime || message.createTime
    if (currentChat.value?.jobId !== message.jobId) {
      chatList.value[index].unreadCount++
    }
    const item = chatList.value.splice(index, 1)[0]
    chatList.value.unshift(item)
  } else {
    // 新聊天，需要根据用户角色确定 avatarType
    const isApplicantRole = userRole.value === 'APPLICANT'
    chatList.value.unshift({
      userId: message.senderId,  // 发送者用户 ID
      jobId: message.jobId,
      enterpriseId: message.enterpriseId || message.receiverId,
      enterpriseName: message.enterpriseName || '企业用户',
      enterpriseLogo: message.enterpriseLogo || '',
      jobTitle: message.jobTitle,
      lastMessage: message.content,
      lastMessageTime: message.sendTime || message.createTime,
      unreadCount: 1,
      online: false,
      avatarType: isApplicantRole ? 'enterprise' : 'applicant',
      applicantId: isApplicantRole ? null : message.senderId,
      applicantName: isApplicantRole ? null : message.senderName,
      applicantAvatar: isApplicantRole ? null : message.senderAvatar
    })
  }
}

// 选择聊天
const selectChat = (chat) => {
  currentChat.value = chat
  messages.value = []
  loadHistory(chat)
  chat.unreadCount = 0
  markAllAsRead(chat)

  // 发送加入聊天消息
  sendJoinMessage(chat)
}

// 发送加入聊天消息
const sendJoinMessage = (chat) => {
  if (!stompClient.value || !stompClient.value.connected) return

  stompClient.value.publish({
    destination: '/app/chat/join',
    body: JSON.stringify({
      jobId: chat.jobId,
      senderId: currentUserId.value
    })
  })
}

// 发送离开聊天消息
const sendLeaveMessage = (chat) => {
  if (!stompClient.value || !stompClient.value.connected) return

  stompClient.value.publish({
    destination: '/app/chat/leave',
    body: JSON.stringify({
      jobId: chat.jobId,
      senderId: currentUserId.value
    })
  })
}

// 加载历史消息
const loadHistory = (chat) => {
  if (!stompClient.value || !stompClient.value.connected) return

  const replyTo = `/user/queue/chat-history-${chat.jobId}`

  // 先取消之前的订阅（避免重复订阅）
  if (historySubscription.value) {
    historySubscription.value.unsubscribe()
  }

  // 订阅历史消息响应
  historySubscription.value = stompClient.value.subscribe(replyTo, (message) => {
    try {
      const history = JSON.parse(message.body)
      console.log('历史消息:', history)
      console.log('当前用户 ID:', currentUserId.value, '类型:', typeof currentUserId.value)

      // 处理历史消息，根据 senderId 判断是发送还是接收
      if (Array.isArray(history)) {
        messages.value = history.map(msg => {
          console.log('消息 senderId:', msg.senderId, '类型:', typeof msg.senderId)
          // 根据发送者 ID 判断消息类型（注意类型转换）
          const isSelf = String(msg.senderId) === String(currentUserId.value)
          if (isSelf) {
            msg.type = 'SEND_MSG'  // 自己发送的消息
          } else {
            msg.type = 'RECEIVER_MSG'  // 对方发送的消息
          }
          return msg
        })
        console.log('处理后的消息列表:', messages.value)
      } else {
        messages.value = []
      }

      nextTick(() => {
        scrollToBottom()
      })
    } catch (e) {
      console.error('解析历史消息失败:', e)
    }
  })

  // 发送请求
  stompClient.value.publish({
    destination: '/app/chat/history',
    body: JSON.stringify({
      userId1: currentUserId.value,
      userId2: chat.userId,  // 使用对方的用户 ID
      jobId: chat.jobId,
      replyTo: replyTo
    })
  })
}

// 历史消息订阅
const historySubscription = ref(null)

// 发送消息
const sendMessage = () => {
  if (!messageInput.value.trim() || !currentChat.value) return

  const message = {
    senderId: currentUserId.value,
    receiverId: currentChat.value.userId,  // 使用对方用户 ID
    jobId: currentChat.value.jobId,
    jobTitle: currentChat.value.jobTitle,
    content: messageInput.value.trim(),
    type: 'SEND_MSG'
  }

  stompClient.value.publish({
    destination: '/app/chat/send',
    body: JSON.stringify(message)
  })

  // 乐观更新 - 显示自己发送的消息
  messages.value.push({
    ...message,
    id: Date.now(),
    senderId: currentUserId.value,
    senderName: '我',
    sendTime: new Date().toISOString(),
    isRead: false,
    type: 'SEND_MSG'  // 确保类型正确
  })

  messageInput.value = ''
  scrollToBottom()
}

// 标记全部已读
const markAllAsRead = (chat) => {
  if (!stompClient.value || !stompClient.value.connected) return

  stompClient.value.publish({
    destination: '/app/chat/read',
    body: JSON.stringify({
      senderId: currentUserId.value,
      receiverId: chat.userId,  // 使用对方用户 ID
      jobId: chat.jobId
    })
  })
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    const scrollWrapper = document.querySelector('.message-list .el-scrollbar__wrap')
    if (scrollWrapper) {
      scrollWrapper.scrollTop = scrollWrapper.scrollHeight
    }
  })
}

// 切换聊天列表
const toggleChatList = () => {
  showChatList.value = !showChatList.value
}

// 刷新
const refresh = () => {
  if (currentChat.value) {
    loadHistory(currentChat.value)
  } else {
    loadChatList()
  }
}

// 查看职位
const viewJob = () => {
  if (currentChat.value) {
    router.push(`/job/detail/${currentChat.value.jobId}`)
  }
}

// 获取消息样式类
const getMessageClass = (msg) => {
  if (msg.type === 'JOIN_MSG' || msg.type === 'LEAVE_MSG') {
    return 'system-message'
  }
  return msg.type === 'SEND_MSG' ? 'message-sent' : 'message-received'
}

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const now = new Date()
  const diff = now - time

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  return `${time.getMonth() + 1}/${time.getDate()}`
}

// 格式化消息时间
const formatMessageTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const hours = time.getHours().toString().padStart(2, '0')
  const minutes = time.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
}

onMounted(async () => {
  if (loadCurrentUser()) {
    // 直接从 localStorage 获取 avatar（登录时已保存）
    console.log('用户头像 (localStorage):', userAvatar.value)

    setTimeout(() => {
      initWebSocket()
    }, 500)
  }

  // 检查是否有从职位详情页传来的参数
  checkJobParams()
})

// 检查职位参数并创建会话
const checkJobParams = () => {
  const jobId = route.query.jobId
  const jobTitle = route.query.jobTitle
  const enterpriseId = route.query.enterpriseId
  const enterpriseName = route.query.enterpriseName

  if (jobId && enterpriseId) {
    // 等待 WebSocket 连接后创建会话
    const checkInterval = setInterval(() => {
      if (stompClient.value && stompClient.value.connected) {
        clearInterval(checkInterval)
        createSessionFromJob(
          Number(jobId),
          jobTitle,
          Number(enterpriseId),
          enterpriseName
        )
      }
    }, 500)

    // 5 秒超时
    setTimeout(() => clearInterval(checkInterval), 5000)
  }
}

// 从职位信息创建会话
const createSessionFromJob = (jobId, jobTitle, enterpriseId, enterpriseName) => {
  // 订阅会话创建响应
  stompClient.value.subscribe('/user/queue/session-created', (message) => {
    const session = JSON.parse(message.body)
    if (session) {
      // 根据用户角色创建不同的聊天对象
      let chat
      if (userRole.value === 'ENTERPRISE') {
        // 企业用户视角：聊天对象是求职者
        chat = {
          userId: session.applicantId,  // 求职者用户 ID
          jobId: session.jobId,
          avatarType: 'applicant',
          applicantId: session.applicantId,
          applicantName: session.applicantName,
          applicantAvatar: session.applicantAvatar,
          enterpriseName: session.enterpriseName,
          enterpriseLogo: session.enterpriseLogo,
          jobTitle: jobTitle,
          lastMessage: '',
          lastMessageTime: new Date().toISOString(),
          unreadCount: 0,
          online: false
        }
      } else {
        // 求职者视角：聊天对象是企业
        chat = {
          userId: session.userId2,  // 企业用户 ID
          jobId: session.jobId,
          enterpriseId: enterpriseId,
          enterpriseName: enterpriseName,
          enterpriseLogo: '',
          avatarType: 'enterprise',
          jobTitle: jobTitle,
          lastMessage: '',
          lastMessageTime: new Date().toISOString(),
          unreadCount: 0,
          online: false
        }
      }
      selectChat(chat)
    }
  })

  // 发送创建会话请求
  stompClient.value.publish({
    destination: '/app/chat/create-session',
    body: JSON.stringify({
      jobId: jobId,
      enterpriseId: enterpriseId
    })
  })
}

onUnmounted(() => {
  // 发送离开聊天消息（如果当前正在聊天）
  if (currentChat.value && stompClient.value && stompClient.value.connected) {
    sendLeaveMessage(currentChat.value)
  }

  // 清除心跳定时器
  if (heartbeatInterval.value) {
    clearInterval(heartbeatInterval.value)
    heartbeatInterval.value = null
  }

  // 取消历史消息订阅
  if (historySubscription.value) {
    historySubscription.value.unsubscribe()
    historySubscription.value = null
  }

  // 取消聊天列表订阅
  if (chatListSubscription.value) {
    chatListSubscription.value.unsubscribe()
    chatListSubscription.value = null
  }

  // 断开 WebSocket 连接
  if (stompClient.value) {
    stompClient.value.deactivate()
    stompClient.value = null
  }
  delete window.SockJS
})
</script>

<style scoped>
.chat-container {
  padding: 24px;
  min-height: calc(100vh - 140px);
  background-color: var(--bg-color-page);
}

.chat-card {
  max-width: 1200px;
  margin: 0 auto;
  height: calc(100vh - 188px);
  min-height: 500px;
}

.chat-card :deep(.el-card__body) {
  padding: 0;
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h3 {
  margin: 0;
  font-size: 18px;
}

.chat-content {
  height: 100%;
}

.chat-main {
  display: flex;
  height: 100%;
}

.chat-list-panel {
  width: 320px;
  border-right: 1px solid var(--border-color-lighter);
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid var(--border-color-lighter);
  font-weight: 500;
}

/* 聊天标签页 */
.chat-tabs {
  padding: 0 16px;
  border-bottom: 1px solid var(--border-color-lighter);
}

.chat-tabs :deep(.el-tabs__header) {
  margin: 0;
}

.chat-tabs :deep(.el-tabs__item) {
  padding: 12px 0;
  font-size: 14px;
}

.chat-list {
  flex: 1;
}

.chat-item {
  display: flex;
  padding: 12px 16px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.chat-item:hover {
  background-color: var(--fill-color-light);
}

.chat-item.active {
  background-color: var(--color-primary-light-9);
}

.chat-avatar {
  margin-right: 12px;
}

.chat-info {
  flex: 1;
  min-width: 0;
}

.chat-top {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.chat-name {
  font-weight: 500;
  color: var(--text-color-primary);
}

.chat-time {
  font-size: 12px;
  color: var(--text-color-placeholder);
}

.chat-bottom {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.chat-job {
  font-size: 13px;
  color: var(--text-color-secondary);
}

.chat-preview {
  font-size: 13px;
  color: var(--text-color-placeholder);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-preview.unread {
  color: var(--text-color-primary);
  font-weight: 500;
}

.chat-window {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-color-page);
}

.window-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-color-lighter);
  background-color: var(--bg-color);
}

.window-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.window-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.window-text {
  display: flex;
  flex-direction: column;
}

.window-name {
  font-weight: 500;
  color: var(--text-color-primary);
}

.window-status {
  font-size: 12px;
  color: var(--text-color-placeholder);
}

.window-status.online {
  color: var(--color-success);
}

.message-list {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}

.message-item {
  display: flex;
  margin-bottom: 16px;
  gap: 10px;
}

.message-item.system-message {
  justify-content: center;
}

.message-sent {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 60%;
}

.message-item.system-message .message-content {
  max-width: 100%;
}

.system-message-content {
  display: flex;
  justify-content: center;
  width: 100%;
}

.message-sender {
  font-size: 12px;
  color: var(--text-color-secondary);
  margin-bottom: 4px;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 8px;
  word-wrap: break-word;
}

.message-received .message-bubble {
  background-color: var(--bg-color);
  border: 1px solid var(--border-color-lighter);
  border-top-left-radius: 4px;
}

.message-sent .message-bubble {
  background-color: var(--color-primary);
  color: #fff;
  border-top-right-radius: 4px;
}

.system-msg {
  color: var(--text-color-placeholder);
  font-size: 13px;
  background-color: var(--fill-color-light);
  padding: 6px 12px;
  border-radius: 12px;
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 4px;
  font-size: 11px;
  color: var(--text-color-placeholder);
}

.message-sent .message-meta {
  justify-content: flex-end;
}

.read-icon {
  font-size: 14px;
  color: var(--color-primary);
}

.input-area {
  padding: 16px;
  border-top: 1px solid var(--border-color-lighter);
  background-color: var(--bg-color);
}

.input-tools {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.input-wrapper :deep(.el-textarea) {
  flex: 1;
}

.input-wrapper :deep(.el-textarea__inner) {
  resize: none;
  border: 1px solid var(--border-color-lighter);
}

.input-wrapper .el-button {
  min-width: 80px;
}
</style>
