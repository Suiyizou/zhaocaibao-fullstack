import { createRouter, createWebHistory, RouterView } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/auth/Login.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/auth/Register.vue'),
      meta: { title: '注册' }
    },
    {
      path: '/',
      component: () => import('../layout/MainLayout.vue'),
      redirect: '/login',
      children: [
        // 个人中心 (所有角色通用)
        {
          path: 'user-center',
          name: 'UserCenter',
          component: () => import('../views/user-center/index.vue'),
          meta: { title: '个人中心', requiresAuth: true }
        },
        // 管理员模块
        {
          path: 'admin',
          component: RouterView,
          meta: { requiresAuth: true, roles: ['ADMIN'] },
          children: [
            {
              path: 'dashboard',
              name: 'AdminDashboard',
              component: () => import('../views/dashboard/AdminDashboard.vue'),
              meta: { title: '平台概览', roles: ['ADMIN'] }
            },
            {
              path: 'audit',
              name: 'EnterpriseAudit',
              component: () => import('../views/admin/enterprise-audit.vue'),
              meta: { title: '企业审核', roles: ['ADMIN'] }
            },
            {
              path: 'audit/:id',
              name: 'EnterpriseAuditForm',
              component: () => import('../views/admin/audit/audit-form.vue'),
              meta: { title: '审核详情', roles: ['ADMIN'] }
            },
            {
              path: 'users',
              name: 'UserManage',
              component: () => import('../views/admin/user-manage/index.vue'),
              meta: { title: '用户管理', roles: ['ADMIN'] }
            }
          ]
        },
        // 企业模块
        {
          path: 'enterprise',
          component: RouterView,
          meta: { requiresAuth: true, roles: ['ENTERPRISE'] },
          children: [
            {
              path: 'dashboard',
              name: 'EnterpriseDashboard',
              component: () => import('../views/dashboard/EnterpriseDashboard.vue'),
              meta: { title: '招聘看板', roles: ['ENTERPRISE'] }
            },
            {
              path: 'profile',
              name: 'EnterpriseProfile',
              component: () => import('../views/enterprise/profile/index.vue'),
              meta: { title: '企业资料', roles: ['ENTERPRISE'] }
            },
            {
              path: 'jobs',
              name: 'JobManage',
              component: () => import('../views/enterprise/job-manage/index.vue'),
              meta: { title: '职位管理', roles: ['ENTERPRISE'] }
            },
            {
              path: 'jobs/post',
              name: 'JobPost',
              component: () => import('../views/enterprise/job-manage/post.vue'),
              meta: { title: '发布职位', roles: ['ENTERPRISE'] }
            },
            {
              path: 'candidates',
              name: 'CandidateProcess',
              component: () => import('../views/enterprise/resume-process/index.vue'),
              meta: { title: '简历处理', roles: ['ENTERPRISE'] }
            }
          ]
        },
        // 消息中心 (所有角色通用)
        {
          path: 'messages',
          name: 'MyMessages',
          component: () => import('../views/applicant/messages/index.vue'),
          meta: { title: '系统消息', requiresAuth: true, roles: ['ENTERPRISE', 'APPLICANT'] }
        },
        // 在线聊天 (所有角色通用)
        {
          path: 'chat',
          name: 'Chat',
          component: () => import('../views/chat/index.vue'),
          meta: { title: '在线聊天', requiresAuth: true, roles: ['ENTERPRISE', 'APPLICANT'] }
        },
        // 应聘者模块
        {
          path: 'applicant',
          component: RouterView,
          meta: { requiresAuth: true, roles: ['APPLICANT'] },
          children: [
            {
              path: 'jobs',
              name: 'JobList',
              component: () => import('../views/applicant/job-list/index.vue'),
              meta: { title: '职位大厅', roles: ['APPLICANT'] }
            },
            {
              path: 'job/:id',
              name: 'JobDetail',
              component: () => import('../views/applicant/job-detail/index.vue'),
              meta: { title: '职位详情', roles: ['APPLICANT'] }
            },
            {
              path: 'resume',
              name: 'MyResume',
              component: () => import('../views/applicant/resume/index.vue'),
              meta: { title: '我的简历', roles: ['APPLICANT'] }
            },
            {
              path: 'resume-editor',
              name: 'ResumeEditor',
              component: () => import('../views/applicant/resume-editor/index.vue'),
              meta: { title: '编辑简历', roles: ['APPLICANT'] }
            },
            {
              path: 'applications',
              name: 'MyApplications',
              component: () => import('../views/applicant/my-apply/index.vue'),
              meta: { title: '投递记录', roles: ['APPLICANT'] }
            }
          ]
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('../views/exception/404.vue')
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userRole = localStorage.getItem('role') 

  // 检查是否需要登录
  // 注意：to.meta 会合并父路由的 meta，所以子路由也会有 requiresAuth
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      next('/login')
      return
    }
    
    // 检查角色权限
    // 获取当前路由需要的角色（优先取最具体的子路由配置，如果子路由没配则取父路由）
    const requiredRoles = to.meta.roles
    if (requiredRoles && (!userRole || !requiredRoles.includes(userRole))) {
      // 无权限，跳转到登录或403
      // 这里简单处理为跳转登录，实际可以跳转到 403 页面
      next('/login') 
      return
    }
  }

  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 招才宝`
  }
  next()
})

export default router
