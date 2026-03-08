<template>
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="aside">
      <div class="logo-container" :class="{ 'collapsed': isCollapse }">
        <SystemLogo :size="28" />
      </div>

      <!-- 引入动态菜单组件 -->
      <SidebarMenu :is-collapse="isCollapse" />
    </el-aside>

    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon
            class="trigger-icon"
            @click="toggleCollapse"
          >
            <component :is="isCollapse ? Expand : Fold" />
          </el-icon>
          <!-- 面包屑导航 -->
          <div class="breadcrumb-wrapper" v-if="!isCollapse && currentRoute">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item>{{ currentRoute.meta?.title || '首页' }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
        </div>

        <div class="header-right">
          <!-- 消息通知按钮 -->
          <el-badge
            v-if="showMessageBadge"
            :value="unreadCount"
            :max="99"
            class="message-badge"
            @click="goToMessages"
          >
            <el-button circle class="icon-btn">
              <el-icon :size="18"><Bell /></el-icon>
            </el-button>
          </el-badge>

          <el-dropdown trigger="click" @command="handleCommand">
            <div class="avatar-wrapper">
              <div class="avatar-ring"></div>
              <el-avatar :size="36" :src="userAvatar" class="user-avatar" />
              <span class="username">{{ roleText }}</span>
              <el-icon class="dropdown-icon"><CaretBottom /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="custom-dropdown">
                <el-dropdown-item command="user-center">
                  <el-icon><User /></el-icon>
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item divided>
                  <div class="dropdown-item-content">
                    <el-icon><Moon /></el-icon>
                    <span>深色模式</span>
                    <el-switch
                      v-model="isDark"
                      @change="toggleDark"
                      @click.stop
                      size="small"
                    />
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="main-content">
        <div class="content-wrapper">
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Fold,
  Expand,
  CaretBottom,
  Bell,
  User,
  Moon,
  SwitchButton
} from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import SidebarMenu from '@/components/SidebarMenu.vue'
import { getUserInfo } from '@/api/user'
import { getUnreadCount } from '@/api/message'

const router = useRouter()
const route = useRoute()
const isCollapse = ref(false)
const role = localStorage.getItem('role')
const userAvatar = ref('')
const unreadCount = ref(0)

const currentRoute = computed(() => route)

const roleText = computed(() => {
  const map = {
    ADMIN: '管理员',
    ENTERPRISE: '企业用户',
    APPLICANT: '求职者'
  }
  return map[role] || '用户'
})

// 是否显示消息角标 (管理员不需要)
const showMessageBadge = computed(() => {
  return role !== 'ADMIN'
})

// 跳转到消息页面
const goToMessages = () => {
  router.push('/messages')
}

// 深色模式
const isDark = ref(false)
const toggleDark = (val) => {
  if (val) {
    document.documentElement.classList.add('dark')
    localStorage.setItem('theme-dark', 'true')
  } else {
    document.documentElement.classList.remove('dark')
    localStorage.setItem('theme-dark', 'false')
  }
}

// 切换侧边栏折叠状态
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 处理下拉菜单命令
const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      router.push('/login')
      ElMessage.success('已退出登录')
    })
  } else if (command === 'user-center') {
    router.push('/user-center')
  }
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.data) {
      const avatar = res.data.avatar
      if (avatar) {
        if (avatar.startsWith('http') || avatar.startsWith('/uploads')) {
          userAvatar.value = avatar.startsWith('/') ? `http://localhost:8080${avatar}` : avatar
        } else {
          userAvatar.value = `http://localhost:8080/uploads/${avatar}`
        }
      }
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

// 加载未读消息数
const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch (error) {
    console.error('加载未读消息失败:', error)
  }
}

// 初始化主题
onMounted(() => {
  const savedDark = localStorage.getItem('theme-dark')
  isDark.value = savedDark === 'true'
  toggleDark(isDark.value)
  loadUserInfo()
  if (showMessageBadge.value) {
    loadUnreadCount()
    const timer = setInterval(loadUnreadCount, 30000)
  }
})
</script>

<style scoped>
/* ==========================================================================
   主布局容器
   ========================================================================== */
.main-layout {
  height: 100vh;
  width: 100%;
  background: #f5f7fa;
  overflow: hidden;
}

/* ==========================================================================
   侧边栏样式 - 简约风格
   ========================================================================== */
.aside {
  background: #ffffff;
  transition: width 0.3s ease;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #e4e7ed;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.03);
  position: relative;
  z-index: 10;
}

.logo-container {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
  flex-shrink: 0;
  border-bottom: 1px solid #e4e7ed;
  background: #ffffff;
  transition: all 0.3s ease;
}

.logo-container.collapsed {
  padding: 0;
}

/* ==========================================================================
   顶部导航栏样式 - 简约风格
   ========================================================================== */
.header {
  background: #ffffff;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.03);
  z-index: 9;
  transition: all 0.3s;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.trigger-icon {
  font-size: 20px;
  cursor: pointer;
  color: #909399;
  padding: 8px;
  border-radius: 6px;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.trigger-icon:hover {
  color: #1677FF;
  background: #f5f7fa;
}

.breadcrumb-wrapper {
  margin-left: 12px;
}

/* ==========================================================================
   右侧用户区域
   ========================================================================== */
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.message-badge {
  cursor: pointer;
  display: flex;
  align-items: center;
}

.message-badge :deep(.el-badge__content) {
  border: 2px solid #ffffff;
  box-shadow: 0 2px 8px rgba(255, 77, 79, 0.2);
}

.icon-btn {
  border: none;
  background: transparent;
  box-shadow: none;
  color: #909399;
  transition: all 0.2s;
}

.icon-btn:hover {
  color: #1677FF;
  background: #f5f7fa;
}

/* ==========================================================================
   用户头像区域 - 简约风格
   ========================================================================== */
.avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px 6px 6px;
  border-radius: 20px;
  transition: all 0.2s;
  position: relative;
}

.avatar-wrapper:hover {
  background: #f5f7fa;
}

.avatar-ring {
  display: none;
}

.user-avatar {
  border: 2px solid #e4e7ed;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  transition: color 0.2s;
}

.avatar-wrapper:hover .username {
  color: #1677FF;
}

.dropdown-icon {
  font-size: 14px;
  color: #909399;
  transition: transform 0.2s;
}

.avatar-wrapper:hover .dropdown-icon {
  transform: rotate(180deg);
  color: #1677FF;
}

/* ==========================================================================
   下拉菜单自定义样式
   ========================================================================== */
.custom-dropdown {
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: 1px solid #e4e7ed;
  overflow: hidden;
}

.custom-dropdown :deep(.el-dropdown-menu__item) {
  padding: 10px 16px;
  transition: all 0.2s;
}

.custom-dropdown :deep(.el-dropdown-menu__item:hover) {
  background: #f5f7fa;
}

.dropdown-item-content {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
}

/* ==========================================================================
   内容区域样式
   ========================================================================== */
.main-content {
  padding: 0;
  overflow: hidden;
  background: #f5f7fa;
}

.content-wrapper {
  height: 100%;
  padding: 20px;
  overflow-y: auto;
  background: #f5f7fa;
}

/* 滚动条美化 */
.content-wrapper::-webkit-scrollbar {
  width: 6px;
}

.content-wrapper::-webkit-scrollbar-track {
  background: transparent;
}

.content-wrapper::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
  transition: background 0.3s;
}

.content-wrapper::-webkit-scrollbar-thumb:hover {
  background: #c0c4cc;
}

/* ==========================================================================
   路由切换动画
   ========================================================================== */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.25s ease;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
