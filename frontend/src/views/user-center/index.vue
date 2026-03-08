<template>
  <div class="user-center-container">
    <el-row :gutter="24">
      <!-- 左侧个人卡片 -->
      <el-col :xs="24" :sm="8">
        <el-card shadow="hover" class="profile-card">
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader"
              action="/api/common/upload"
              :show-file-list="false"
              :headers="uploadHeaders"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
            >
              <el-avatar :size="120" :src="fullAvatarUrl" />
              <div class="avatar-edit-mask">
                <el-icon><CameraFilled /></el-icon>
              </div>
            </el-upload>
            <h3 class="nickname">{{ userInfo.nickname || '未设置昵称' }}</h3>
            <el-tag :type="getRoleType(userInfo.role)">{{ getRoleText(userInfo.role) }}</el-tag>
          </div>
          <div class="completeness-section">
            <div class="section-title">资料完整度</div>
            <el-progress :percentage="profileCompleteness" :color="progressColor" />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧详情页签 -->
      <el-col :xs="24" :sm="16">
        <el-card shadow="hover" class="detail-card">
          <template #header>
            <div class="card-header">
              <span>详细信息</span>
              <el-button type="primary" link @click="isEdit = !isEdit">
                {{ isEdit ? '取消' : '修改资料' }}
              </el-button>
            </div>
          </template>
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基础信息" name="basic">
              <el-alert
                v-if="userInfo.role === 'APPLICANT'"
                type="info"
                show-icon
                :closable="false"
                class="mb-4"
                description="联系方式（电话、邮箱）请在「我的简历」页面完善，企业可在「企业资料」页面编辑。"
              />
              <el-form :model="userInfo" label-width="100px" class="basic-form">
                <el-form-item label="用户名">
                  <span v-if="!isEdit">{{ userInfo.username }}</span>
                  <el-input v-else v-model="userInfo.username" disabled />
                </el-form-item>
                <el-form-item label="昵称">
                  <span v-if="!isEdit">{{ userInfo.nickname }}</span>
                  <el-input v-else v-model="userInfo.nickname" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <span v-if="!isEdit">{{ userInfo.email || '-' }}</span>
                  <el-input v-else v-model="userInfo.email" />
                </el-form-item>

                <!-- 应聘者字段 -->
                <template v-if="userInfo.role === 'APPLICANT'">
                  <el-form-item label="真实姓名">
                    <span v-if="!isEdit">{{ userInfo.realName || '-' }}</span>
                    <el-input v-else v-model="userInfo.realName" />
                  </el-form-item>
                  <el-form-item label="最高学历">
                    <span v-if="!isEdit">{{ userInfo.eduLevel || '-' }}</span>
                    <el-input v-else v-model="userInfo.eduLevel" />
                  </el-form-item>
                </template>

                <!-- 企业字段 -->
                <template v-if="userInfo.role === 'ENTERPRISE'">
                  <el-form-item label="企业名称">
                    <span v-if="!isEdit">{{ userInfo.enterpriseName || '-' }}</span>
                    <el-input v-else v-model="userInfo.enterpriseName" />
                  </el-form-item>
                  <el-form-item label="所属行业">
                    <span v-if="!isEdit">{{ userInfo.industry || '-' }}</span>
                    <el-input v-else v-model="userInfo.industry" />
                  </el-form-item>
                  <el-form-item label="审核状态">
                    <el-tag :type="getAuditStatusType(userInfo.auditStatus)">
                      {{ getAuditStatusText(userInfo.auditStatus) }}
                    </el-tag>
                  </el-form-item>
                </template>

                <el-form-item v-if="isEdit">
                  <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="业务概览" name="overview">
              <div class="overview-cards">
                <!-- 应聘者卡片 -->
                <template v-if="userInfo.role === 'APPLICANT'">
                  <div class="overview-card" @click="navigateTo('/applicant/applications')">
                    <div class="card-value">{{ userInfo.appliedCount || 0 }}</div>
                    <div class="card-label">累计投递</div>
                  </div>
                  <div class="overview-card" @click="navigateTo('/applicant/resume-editor')">
                    <div class="card-value">
                      <el-icon :size="32"><Document /></el-icon>
                    </div>
                    <div class="card-label">编辑简历</div>
                  </div>
                </template>
                <!-- 企业卡片 -->
                <template v-if="userInfo.role === 'ENTERPRISE'">
                  <div class="overview-card" @click="navigateTo('/enterprise/jobs')">
                    <div class="card-value">{{ userInfo.activeJobsCount || 0 }}</div>
                    <div class="card-label">在招职位</div>
                  </div>
                  <div class="overview-card" @click="navigateTo('/enterprise/candidates')">
                    <div class="card-value">{{ userInfo.pendingResumeCount || 0 }}</div>
                    <div class="card-label">待处理简历</div>
                  </div>
                </template>
                <!-- 管理员卡片 -->
                <template v-if="userInfo.role === 'ADMIN'">
                  <div class="overview-card" @click="navigateTo('/admin/users')">
                    <div class="card-value">-</div>
                    <div class="card-label">用户管理</div>
                  </div>
                  <div class="overview-card" @click="navigateTo('/admin/audit')">
                    <div class="card-value">-</div>
                    <div class="card-label">企业审核</div>
                  </div>
                </template>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { CameraFilled, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getUserCenter, updateUserProfile } from '@/api/user'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const isEdit = ref(false)
const activeTab = ref('basic')
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const resourceBaseUrl = import.meta.env.VITE_RESOURCE_URL

const userInfo = reactive({
  id: null,
  username: '',
  nickname: '',
  role: '',
  avatar: '',
  email: '',
  phone: '',
  realName: '',
  eduLevel: '',
  appliedCount: 0,
  enterpriseName: null,
  industry: null,
  auditStatus: null
})

const uploadHeaders = computed(() => ({ token: localStorage.getItem('token') }))

// 拼接完整的头像 URL
const fullAvatarUrl = computed(() => {
  if (!userInfo.avatar) return defaultAvatar
  if (userInfo.avatar.startsWith('http')) return userInfo.avatar
  if (userInfo.avatar.startsWith('/uploads')) return `${resourceBaseUrl}${userInfo.avatar}`
  return `${resourceBaseUrl}/uploads/${userInfo.avatar}`
})

// 角色映射
const getRoleType = (role) => ({ ADMIN: 'danger', ENTERPRISE: 'primary', APPLICANT: 'success' }[role] || 'info')
const getRoleText = (role) => ({ ADMIN: '管理员', ENTERPRISE: '招聘方', APPLICANT: '求职者' }[role] || '未知')
const getAuditStatusType = (status) => ({ 0: 'warning', 1: 'success', 2: 'danger' }[status] || 'info')
const getAuditStatusText = (status) => ({ 0: '待审核', 1: '已通过', 2: '已驳回' }[status] || '未知')

// 资料完整度 - 根据不同角色计算不同项数
const profileCompleteness = computed(() => {
  const role = userInfo.role
  let filled = 0
  let total = 0

  if (role === 'APPLICANT') {
    // 求职者：昵称、邮箱、手机、真实姓名、学历（共 5 项）
    if (userInfo.nickname) filled++
    if (userInfo.email) filled++
    if (userInfo.phone) filled++
    if (userInfo.realName) filled++
    if (userInfo.eduLevel) filled++
    total = 5
  } else if (role === 'ENTERPRISE') {
    // 企业用户：昵称、邮箱、企业名、行业（共 4 项）
    if (userInfo.nickname) filled++
    if (userInfo.email) filled++
    if (userInfo.enterpriseName) filled++
    if (userInfo.industry) filled++
    total = 4
  } else {
    // 管理员：昵称、邮箱（共 2 项）
    if (userInfo.nickname) filled++
    if (userInfo.email) filled++
    total = 2
  }

  return total > 0 ? Math.round((filled / total) * 100) : 0
})

const progressColor = computed(() => {
  const p = profileCompleteness.value
  if (p < 60) return '#f56c6c'
  if (p < 100) return '#e6a23c'
  return '#67c23a'
})

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUserCenter()
    if (res.data) {
      const data = res.data
      // 逐个字段赋值，确保响应式更新
      userInfo.id = data.id || null
      userInfo.username = data.username || ''
      userInfo.nickname = data.nickname || ''
      userInfo.role = data.role || ''
      userInfo.avatar = data.avatar || ''
      userInfo.email = data.email || ''
      userInfo.phone = data.phone || ''
      userInfo.realName = data.realName || ''
      userInfo.eduLevel = data.eduLevel || ''
      userInfo.appliedCount = data.appliedCount || 0
      userInfo.enterpriseName = data.enterpriseName || null
      userInfo.industry = data.industry || null
      userInfo.auditStatus = data.auditStatus || null
    }
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    loading.value = false
  }
}

// 头像上传
const beforeAvatarUpload = (rawFile) => {
  const isJPGOrPNG = ['image/jpeg', 'image/png'].includes(rawFile.type)
  const isLt2M = rawFile.size / 1024 / 1024 < 2
  if (!isJPGOrPNG) ElMessage.error('头像只能是 JPG/PNG 格式!')
  if (!isLt2M) ElMessage.error('头像大小不能超过 2MB!')
  return isJPGOrPNG && isLt2M
}

const handleAvatarSuccess = (res) => {
  if (res.code === 200) {
    userInfo.avatar = res.data // 保存相对路径
    ElMessage.success('头像上传成功')
    handleSave() // 触发保存
  }
}

// 保存修改
const handleSave = async () => {
  saving.value = true
  try {
    // 只发送后端期望的字段
    const submitData = {
      id: userInfo.id,
      nickname: userInfo.nickname,
      avatar: userInfo.avatar,
      email: userInfo.email,
      realName: userInfo.realName,
      eduLevel: userInfo.eduLevel,
      enterpriseName: userInfo.enterpriseName,
      industry: userInfo.industry
    }
    await updateUserProfile(submitData)
    ElMessage.success('资料保存成功')
    isEdit.value = false
    fetchData()
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    saving.value = false
  }
}

const navigateTo = (path) => router.push(path)

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.user-center-container {
  background: var(--bg-gradient);
  padding: 24px;
  min-height: calc(100vh - 112px);
  transition: background 0.3s;
}

.profile-card, .detail-card {
  background-color: var(--bg-color-container);
  border: none;
  transition: background-color 0.3s, box-shadow 0.3s;
}

.profile-card {
  text-align: center;
  padding: 20px;
}

.avatar-uploader {
  position: relative;
  display: inline-block;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid var(--bg-color-container);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.avatar-edit-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.4);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-uploader:hover .avatar-edit-mask {
  opacity: 1;
}

.nickname {
  margin: 16px 0 8px;
  font-size: 20px;
  font-weight: bold;
  color: var(--text-color-primary);
}

.completeness-section {
  margin-top: 24px;
  text-align: left;
}

.section-title {
  font-size: 14px;
  color: var(--text-color-regular);
  margin-bottom: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: var(--text-color-primary);
}

.basic-form {
  padding: 20px;
}

.mb-4 {
  margin-bottom: 16px;
}

.basic-form .el-form-item {
  align-items: center;
}

.basic-form span {
  color: var(--text-color-regular);
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 20px;
  padding: 20px;
}

.overview-card {
  background: var(--bg-color-page);
  border-radius: 8px;
  padding: 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.overview-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--el-box-shadow-light);
}

.card-value {
  font-size: 32px;
  font-weight: bold;
  color: var(--color-primary);
  margin-bottom: 8px;
}

.card-label {
  font-size: 14px;
  color: var(--text-color-regular);
}
</style>
