<template>
  <el-menu
    :default-active="activeMenu"
    class="sidebar-menu"
    :collapse="isCollapse"
    background-color="transparent"
    :text-color="menuTextColor"
    :active-text-color="menuActiveTextColor"
    :collapse-transition="true"
  >
    <div class="menu-wrapper">
      <el-menu-item
        v-for="item in menuItems"
        :key="item.path"
        :index="item.path"
        class="menu-item"
        @click="handleMenuClick(item.path)"
      >
        <div class="menu-item-content">
          <div class="menu-icon-wrapper">
            <el-icon class="menu-icon"><component :is="item.icon" /></el-icon>
          </div>
          <span class="menu-title">{{ item.title }}</span>
          <div class="menu-indicator"></div>
        </div>
      </el-menu-item>

      <div class="flex-grow" />

      <el-menu-item
        index="/user-center"
        class="menu-item user-center-item"
        @click="handleMenuClick('/user-center')"
      >
        <div class="menu-item-content">
          <div class="menu-icon-wrapper">
            <el-icon class="menu-icon"><User /></el-icon>
          </div>
          <span class="menu-title">个人中心</span>
          <div class="menu-indicator"></div>
        </div>
      </el-menu-item>
    </div>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Odometer,
  Stamp,
  User,
  DataLine,
  OfficeBuilding,
  Briefcase,
  DocumentCopy,
  Search,
  Document,
  Tickets,
  ChatDotRound
} from '@element-plus/icons-vue'

const props = defineProps({
  isCollapse: {
    type: Boolean,
    default: false
  }
})

const route = useRoute()
const router = useRouter()
const role = localStorage.getItem('role') || 'APPLICANT'

// 菜单点击处理
const handleMenuClick = (path) => {
  router.push(path).catch(err => {
    if (err.name !== 'NavigationDuplicated') {
      console.error('路由跳转失败:', err)
    }
  })
}

// 菜单配置
const menuMap = {
  ADMIN: [
    { path: '/admin/dashboard', title: '首页概览', icon: Odometer },
    { path: '/admin/audit', title: '企业审核', icon: Stamp },
    { path: '/admin/users', title: '用户管理', icon: User }
  ],
  ENTERPRISE: [
    { path: '/enterprise/dashboard', title: '招聘看板', icon: DataLine },
    { path: '/enterprise/profile', title: '企业资料', icon: OfficeBuilding },
    { path: '/enterprise/jobs', title: '职位管理', icon: Briefcase },
    { path: '/enterprise/candidates', title: '简历处理', icon: DocumentCopy },
    { path: '/chat', title: '在线聊天', icon: ChatDotRound },
    { path: '/messages', title: '系统消息', icon: Stamp }
  ],
  APPLICANT: [
    { path: '/applicant/jobs', title: '职位大厅', icon: Search },
    { path: '/applicant/resume', title: '我的简历', icon: Document },
    { path: '/applicant/resume-editor', title: '编辑简历', icon: Document },
    { path: '/applicant/applications', title: '投递记录', icon: Tickets },
    { path: '/chat', title: '在线聊天', icon: ChatDotRound },
    { path: '/messages', title: '系统消息', icon: Stamp }
  ]
}

const menuItems = computed(() => menuMap[role] || [])

// 当前激活菜单（支持子路由高亮父级菜单）
const activeMenu = computed(() => {
  const path = route.path
  if (path.includes('/enterprise/jobs')) return '/enterprise/jobs'
  if (path.includes('/admin/audit')) return '/admin/audit'
  if (path === '/chat') return '/chat'
  if (path === '/messages') return '/messages'
  return path
})

// 使用 CSS 变量
const menuTextColor = 'var(--menu-text)'
const menuActiveTextColor = 'var(--menu-active-text)'
</script>

<style scoped>
/* ==========================================================================
   侧边栏菜单容器 - 简约风格
   ========================================================================== */
.sidebar-menu {
  border-right: none;
  display: flex;
  flex-direction: column;
  height: 100%;
  background: transparent;
  padding: 8px;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}

/* 移除菜单右侧边框 */
.sidebar-menu :deep(.el-menu) {
  border-right: none;
}

/* ==========================================================================
   菜单项基础样式
   ========================================================================== */
.menu-item {
  margin: 4px 0;
  border-radius: 6px;
  height: 44px;
  transition: all 0.2s ease;
  position: relative;
}

.menu-item :deep(.el-menu-item) {
  border-radius: 6px;
  height: 44px;
  display: flex;
  align-items: center;
}

/* ==========================================================================
   菜单项内容布局
   ========================================================================== */
.menu-item-content {
  display: flex;
  align-items: center;
  width: 100%;
  height: 100%;
  position: relative;
}

/* ==========================================================================
   图标包装器 - 简约风格
   ========================================================================== */
.menu-icon-wrapper {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  flex-shrink: 0;
  margin-right: 12px;
  transition: all 0.2s;
}

.menu-item:hover .menu-icon-wrapper {
  background: rgba(22, 119, 255, 0.1);
}

.menu-item.is-active .menu-icon-wrapper {
  background: #1677FF;
}

.menu-icon {
  font-size: 18px;
  color: var(--menu-text);
  transition: all 0.2s;
}

.menu-item:hover .menu-icon {
  color: #1677FF;
}

.menu-item.is-active .menu-icon {
  color: #FFFFFF;
}

/* ==========================================================================
   菜单标题
   ========================================================================== */
.menu-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-color-regular);
  transition: all 0.2s;
  white-space: nowrap;
  flex: 1;
}

.menu-item:hover .menu-title {
  color: var(--text-color-primary);
  font-weight: 600;
}

.menu-item.is-active .menu-title {
  color: var(--text-color-primary);
  font-weight: 600;
}

/* ==========================================================================
   悬停背景效果 - 简约
   ========================================================================== */
.menu-item:hover {
  background: rgba(22, 119, 255, 0.08);
}

.menu-item.is-active {
  background: rgba(22, 119, 255, 0.1);
}

/* ==========================================================================
   个人中心特殊样式
   ========================================================================== */
.user-center-item {
  margin-top: auto;
  border-top: 1px solid var(--border-color-light, var(--border-color-base));
  padding-top: 12px;
}

/* ==========================================================================
   折叠状态样式
   ========================================================================== */
.el-menu--collapse .menu-item {
  margin: 4px 4px;
}

.el-menu--collapse .menu-icon-wrapper {
  margin-right: 0;
}

.el-menu--collapse .menu-title,
.el-menu--collapse .menu-indicator {
  display: none;
}

/* ==========================================================================
   弹性占位
   ========================================================================== */
.flex-grow {
  flex: 1;
  min-height: 8px;
}
</style>
