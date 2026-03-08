<template>
  <div class="login-container">
    <!-- 左侧网站介绍区 - 70% -->
    <div class="left-panel">
      <!-- 背景纹理 -->
      <div class="bg-decoration">
        <div class="bg-wave wave-1"></div>
        <div class="bg-wave wave-2"></div>
        <div class="bg-geo geo-1"></div>
        <div class="bg-geo geo-2"></div>
        <div class="bg-geo geo-3"></div>
      </div>

      <div class="brand-content">
        <!-- 品牌 Logo -->
        <div class="brand-logo-wrapper">
          <SystemLogo :size="56" class="brand-logo" />
        </div>

        <!-- 简约内容区 -->
        <div class="content-section">
          <div class="content-row">
            <div class="icon-box">
              <el-icon :size="20"><User /></el-icon>
            </div>
            <div class="content-text">
              <h3>海量职位</h3>
              <p>互联网 / 金融 / 制造 · 全行业覆盖</p>
            </div>
          </div>
          <div class="divider"></div>
          <div class="content-row">
            <div class="icon-box">
              <el-icon :size="20"><Briefcase /></el-icon>
            </div>
            <div class="content-text">
              <h3>企业直招</h3>
              <p>无中间环节 · 高效透明</p>
            </div>
          </div>
          <div class="divider"></div>
          <div class="content-row">
            <div class="icon-box">
              <el-icon :size="20"><TrendCharts /></el-icon>
            </div>
            <div class="content-text">
              <h3>智能匹配</h3>
              <p>AI 算法 · 精准推荐</p>
            </div>
          </div>
        </div>

        <!-- 底部装饰 -->
        <div class="bottom-decoration">
          <div class="stat-item">
            <span class="stat-num">100,000+</span>
            <span class="stat-desc">POSITIONS</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-num">50,000+</span>
            <span class="stat-desc">ENTERPRISES</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录框 - 30% -->
    <div class="right-panel">
      <div class="right-bg-decoration">
        <div class="right-wave"></div>
      </div>

      <div class="login-card">
        <div class="login-header">
          <h2 class="login-title">欢迎登录</h2>
          <p class="login-subtitle">WELCOME BACK</p>
        </div>

        <!-- 登录表单 -->
        <div class="form-container">
          <transition name="fade" mode="out-in">
            <div :key="isLogin ? 'login' : 'register'" class="form-content">
              <el-form
                ref="formRef"
                :model="formData"
                :rules="rules"
                label-position="top"
                size="large"
                class="auth-form"
              >
                <el-form-item label="用户名" prop="username">
                  <el-input
                    v-model="formData.username"
                    placeholder="请输入用户名/手机号"
                    :prefix-icon="User"
                    class="auth-input"
                  />
                </el-form-item>

                <el-form-item label="密码" prop="password">
                  <el-input
                    v-model="formData.password"
                    type="password"
                    placeholder="请输入密码"
                    show-password
                    :prefix-icon="Lock"
                    class="auth-input"
                  />
                </el-form-item>

                <!-- 注册特有字段 -->
                <template v-if="!isLogin">
                  <el-form-item label="确认密码" prop="confirmPassword">
                    <el-input
                      v-model="formData.confirmPassword"
                      type="password"
                      placeholder="请再次输入密码"
                      show-password
                      :prefix-icon="Lock"
                      class="auth-input"
                    />
                  </el-form-item>

                  <el-form-item label="角色选择" prop="role">
                    <el-radio-group v-model="formData.role" class="role-group">
                      <el-radio-button label="APPLICANT" class="role-btn">
                        <el-icon><User /></el-icon>
                        求职者
                      </el-radio-button>
                      <el-radio-button label="ENTERPRISE" class="role-btn">
                        <el-icon><OfficeBuilding /></el-icon>
                        招聘方
                      </el-radio-button>
                    </el-radio-group>
                  </el-form-item>
                </template>

                <!-- 登录特有功能 -->
                <div v-if="isLogin" class="form-actions">
                  <el-checkbox v-model="rememberMe" class="remember-checkbox">
                    <span>记住我</span>
                  </el-checkbox>
                  <el-link type="primary" class="forgot-link">
                    忘记密码？
                  </el-link>
                </div>

                <el-button
                  type="primary"
                  class="submit-btn"
                  @click="handleSubmit"
                  :loading="loading"
                  native-type="submit"
                >
                  <span>{{ isLogin ? '立即登录' : '立即注册' }}</span>
                  <el-icon v-if="!loading"><ArrowRight /></el-icon>
                </el-button>

                <div class="switch-mode">
                  <span>{{ isLogin ? '还没有账号？' : '已有账号？' }}</span>
                  <el-link type="primary" class="switch-link" @click="toggleMode">
                    {{ isLogin ? '去注册' : '去登录' }}
                  </el-link>
                </div>
              </el-form>
            </div>
          </transition>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  User,
  Lock,
  ArrowRight,
  OfficeBuilding,
  Briefcase,
  TrendCharts
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { login, register } from '@/api/user'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const isLogin = ref(true)
const rememberMe = ref(false)

// 表单数据
const formData = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  role: 'APPLICANT'
})

// 校验规则
const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== formData.password) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const rules = computed(() => {
  const baseRules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
  }

  if (!isLogin.value) {
    return {
      ...baseRules,
      confirmPassword: [{ validator: validatePass2, trigger: 'blur' }],
      role: [{ required: true, message: '请选择角色', trigger: 'change' }]
    }
  }

  return baseRules
})

// 切换模式
const toggleMode = () => {
  isLogin.value = !isLogin.value
  formRef.value?.resetFields()
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isLogin.value) {
          const res = await login({
            username: formData.username,
            password: formData.password
          })

          const { token, role } = res.data

          localStorage.setItem('token', token)
          if (role) localStorage.setItem('role', role)

          // 获取用户信息（包含 avatar）
          try {
            const { getUserCenter } = await import('@/api/user')
            const userRes = await getUserCenter()
            if (userRes.data && userRes.data.avatar) {
              localStorage.setItem('userAvatar', userRes.data.avatar)
            }
          } catch (e) {
            console.log('获取用户信息失败:', e)
          }

          ElMessage.success('登录成功')

          setTimeout(() => {
            if (role === 'ADMIN') {
              router.push('/admin/dashboard')
            } else if (role === 'ENTERPRISE') {
              router.push('/enterprise/dashboard')
            } else {
              router.push('/applicant/jobs')
            }
          }, 500)

        } else {
          await register({
            username: formData.username,
            password: formData.password,
            role: formData.role
          })

          ElMessage.success('注册成功，请登录')
          isLogin.value = true
          formData.password = ''
          formData.confirmPassword = ''
        }
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
/* ==========================================================================
   容器布局
   ========================================================================== */
.login-container {
  display: flex;
  height: 100vh;
  width: 100%;
  overflow: hidden;
}

/* ==========================================================================
   左侧面板 - 70% 渐变蓝紫背景
   ========================================================================== */
.left-panel {
  flex: 0 0 70%;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 80px;
  background: linear-gradient(145deg, #1e3a5f 0%, #2d5a87 25%, #3d6ba3 50%, #4a7bc4 75%, #6b8fd1 100%);
  overflow: hidden;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.bg-wave {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255,255,255,0.08) 0%, transparent 70%);
  animation: floatWave 8s ease-in-out infinite;
}

.wave-1 {
  width: 500px;
  height: 500px;
  top: -150px;
  right: -100px;
}

.wave-2 {
  width: 400px;
  height: 400px;
  bottom: -100px;
  left: -100px;
  animation-delay: -4s;
}

@keyframes floatWave {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(20px, -20px) scale(1.05); }
}

.bg-geo {
  position: absolute;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
}

.geo-1 {
  width: 120px;
  height: 120px;
  top: 15%;
  left: 10%;
  transform: rotate(45deg);
}

.geo-2 {
  width: 80px;
  height: 80px;
  bottom: 25%;
  right: 15%;
  border-radius: 50%;
}

.geo-3 {
  width: 60px;
  height: 60px;
  top: 60%;
  left: 25%;
  transform: rotate(30deg);
  border-radius: 8px;
}

.brand-content {
  position: relative;
  z-index: 10;
  color: #FFFFFF;
  max-width: 500px;
  text-align: center;
}

/* Logo 组合 */
.brand-logo-wrapper {
  margin-bottom: 40px;
  display: flex;
  justify-content: center;
}

.brand-logo {
  filter: brightness(0) invert(1) drop-shadow(0 4px 12px rgba(0,0,0,0.2));
}

/* 内容区 - 半透明白色卡片 */
.content-section {
  background: rgba(255, 255, 255, 0.12);
  border-radius: 16px;
  padding: 24px 28px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.18);
  margin-bottom: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.content-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.icon-box {
  width: 42px;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(255,255,255,0.25) 0%, rgba(255,255,255,0.15) 100%);
  border-radius: 10px;
  flex-shrink: 0;
  color: #1a3a5c;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.content-text {
  flex: 1;
  text-align: left;
}

.content-text h3 {
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 3px 0;
  color: #FFFFFF;
  letter-spacing: 0.5px;
}

.content-text p {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
  font-weight: 300;
}

.divider {
  height: 1px;
  background: linear-gradient(90deg, rgba(255,255,255,0.2) 0%, rgba(255,255,255,0.08) 100%);
  margin: 14px 0;
}

/* 底部统计 */
.bottom-decoration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 40px;
  padding: 20px 32px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.12);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.stat-num {
  font-size: 22px;
  font-weight: 700;
  color: #FFFFFF;
  letter-spacing: 1px;
}

.stat-desc {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.7);
  letter-spacing: 2px;
  text-transform: uppercase;
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: linear-gradient(180deg, transparent 0%, rgba(255,255,255,0.4) 50%, transparent 100%);
}

/* ==========================================================================
   右侧登录区域 - 浅灰背景 + 圆角卡片
   ========================================================================== */
.right-panel {
  flex: 0 0 30%;
  min-width: 440px;
  background: linear-gradient(180deg, #f8f9fa 0%, #eef1f5 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 48px;
  position: relative;
  border-left: 1px solid #e4e7ed;
}

.right-bg-decoration {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.right-wave {
  position: absolute;
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  background: radial-gradient(circle, rgba(22,119,255,0.04) 0%, transparent 70%);
  border-radius: 50%;
}

.login-card {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 400px;
  background: #FFFFFF;
  border-radius: 16px;
  padding: 40px 36px;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.08),
              0 4px 16px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(22, 119, 255, 0.08);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.login-title {
  font-size: 22px;
  font-weight: 600;
  color: #1F2329;
  margin: 0 0 8px 0;
  letter-spacing: 0.5px;
}

.login-subtitle {
  font-size: 11px;
  color: #909399;
  margin: 0;
  letter-spacing: 3px;
  text-transform: uppercase;
}

.form-container {
  width: 100%;
}

.form-header {
  margin-bottom: 28px;
  text-align: center;
}

.auth-form {
  margin-top: 24px;
}

.auth-input {
  width: 100%;
  margin-bottom: 16px;
}

.auth-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 12px 16px;
  background: #f8f9fa;
  box-shadow: 0 0 0 1px #e4e7ed inset;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.auth-input :deep(.el-input__wrapper:hover) {
  background: #f0f2f5;
  box-shadow: 0 0 0 1px #1677FF inset;
}

.auth-input :deep(.el-input__wrapper.is-focus) {
  background: #FFFFFF;
  box-shadow:
    0 0 0 2px rgba(22, 119, 255, 0.12) inset,
    0 0 0 1px #1677FF inset,
    0 2px 12px rgba(22, 119, 255, 0.15);
}

.auth-input :deep(.el-input__inner) {
  font-size: 14px;
  color: #1F2329;
}

/* 角色选择 */
.role-group {
  width: 100%;
  display: flex;
  gap: 0;
  margin-top: 8px;
}

.role-btn {
  flex: 1;
}

.role-btn :deep(.el-radio-button__inner) {
  width: 100%;
  text-align: center;
  padding: 11px 20px;
  border-radius: 8px;
  transition: all 0.25s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  background: #f8f9fa;
  border: 1px solid #e4e7ed;
}

.role-btn :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #1677FF 0%, #4096FF 100%);
  border-color: #1677FF;
  color: #FFFFFF;
  box-shadow: 0 4px 12px rgba(22, 119, 255, 0.3);
}

/* 表单操作 */
.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 12px 0 20px 0;
}

.remember-checkbox :deep(.el-checkbox__label) {
  font-size: 13px;
  color: #606266;
}

.forgot-link {
  font-size: 13px;
  font-weight: 500;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 10px;
  background: linear-gradient(135deg, #1677FF 0%, #4096FF 100%);
  border: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 4px 16px rgba(22, 119, 255, 0.25);
}

.submit-btn:hover:not(:disabled) {
  box-shadow: 0 8px 28px rgba(22, 119, 255, 0.4);
  transform: translateY(-2px);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(22, 119, 255, 0.2);
}

/* 切换模式 */
.switch-mode {
  text-align: center;
  font-size: 13px;
  color: #909399;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f0f2f5;
}

.switch-link {
  font-weight: 600;
  margin-left: 4px;
  color: #1677FF;
}

/* 动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateX(16px);
}

/* 响应式 */
@media (max-width: 1200px) {
  .left-panel {
    padding: 40px 50px;
  }

  .stat-num {
    font-size: 18px;
  }
}

@media (max-width: 992px) {
  .left-panel {
    display: none;
  }

  .right-panel {
    flex: 1;
    min-width: auto;
    padding: 32px 24px;
  }

  .login-card {
    padding: 32px 28px;
  }
}
</style>
