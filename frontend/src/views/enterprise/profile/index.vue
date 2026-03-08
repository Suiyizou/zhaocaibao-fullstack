<template>
  <div class="enterprise-profile-container">
    <el-card shadow="never" class="profile-card">
      <template #header>
        <div class="card-header">
          <span class="title">企业资质认证</span>
        </div>
      </template>

      <el-alert
        title="资料提交后需经管理员审核，审核期间无法发布职位。"
        type="warning"
        show-icon
        :closable="false"
        class="mb-4"
      />

      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-position="top"
        size="large"
        v-loading="loading"
      >
        <el-row :gutter="24">
          <!-- 左侧列 -->
          <el-col :xs="24" :sm="12">
            <el-form-item label="企业名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入企业全称" />
            </el-form-item>

            <el-form-item label="行业类别" prop="industry">
              <el-select v-model="formData.industry" placeholder="请选择行业" style="width: 100%">
                <el-option label="互联网/IT" value="互联网" />
                <el-option label="金融" value="金融" />
                <el-option label="制造业" value="制造业" />
                <el-option label="教育" value="教育" />
                <el-option label="医疗" value="医疗" />
                <el-option label="服务业" value="服务业" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>

            <el-form-item label="人员规模" prop="scale">
              <el-select v-model="formData.scale" placeholder="请选择规模" style="width: 100%">
                <el-option label="0-20人" value="0-20人" />
                <el-option label="20-99人" value="20-99人" />
                <el-option label="100-499人" value="100-499人" />
                <el-option label="500人以上" value="500人以上" />
              </el-select>
            </el-form-item>
          </el-col>

          <!-- 右侧列 -->
          <el-col :xs="24" :sm="12">
            <el-form-item label="企业 Logo" prop="logo">
              <el-upload
                class="avatar-uploader"
                action="/api/common/upload"
                :show-file-list="false"
                :headers="uploadHeaders"
                :on-success="handleLogoSuccess"
                :before-upload="beforeUpload"
              >
                <img v-if="formData.logo" :src="formData.logo" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
                <template #tip>
                  <div class="el-upload__tip">
                    建议尺寸 200x200，支持 JPG/PNG，不超过 2MB
                  </div>
                </template>
              </el-upload>
            </el-form-item>

            <el-form-item label="营业执照" prop="licenseUrl">
              <el-upload
                class="license-uploader"
                action="/api/common/upload"
                :show-file-list="false"
                :headers="uploadHeaders"
                :on-success="handleLicenseSuccess"
                :before-upload="beforeUpload"
              >
                <img v-if="formData.licenseUrl" :src="formData.licenseUrl" class="license-img" />
                <el-icon v-else class="license-uploader-icon"><Plus /></el-icon>
                <template #tip>
                  <div class="el-upload__tip">
                    请上传清晰的营业执照图片，支持 JPG/PNG，不超过 2MB
                  </div>
                </template>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 全宽列 -->
        <el-form-item label="公司介绍" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入公司简介、发展历程、企业文化等..."
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            提交审核
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getEnterpriseProfile, updateEnterpriseProfile } from '@/api/enterprise'

const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  name: '',
  industry: '',
  scale: '',
  description: '',
  logo: '',
  licenseUrl: ''
})

// 校验规则
const rules = {
  name: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  industry: [{ required: true, message: '请选择行业类别', trigger: 'change' }],
  scale: [{ required: true, message: '请选择人员规模', trigger: 'change' }],
  description: [{ required: true, message: '请输入公司介绍', trigger: 'blur' }],
  logo: [{ required: true, message: '请上传企业 Logo', trigger: 'change' }],
  licenseUrl: [{ required: true, message: '请上传营业执照', trigger: 'change' }]
}

// 上传请求头（携带 Token）
const uploadHeaders = computed(() => {
  return {
    token: localStorage.getItem('token')
  }
})

// 图片上传前校验
const beforeUpload = (rawFile) => {
  const isJPGOrPNG = rawFile.type === 'image/jpeg' || rawFile.type === 'image/png'
  const isLt2M = rawFile.size / 1024 / 1024 < 2

  if (!isJPGOrPNG) {
    ElMessage.error('上传图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

// Logo 上传成功
const handleLogoSuccess = (response) => {
  if (response.code === 200) {
    formData.logo = response.data // 假设后端返回 data 为图片 URL
    ElMessage.success('Logo 上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

// 执照上传成功
const handleLicenseSuccess = (response) => {
  if (response.code === 200) {
    formData.licenseUrl = response.data
    ElMessage.success('营业执照上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

// 获取企业资料
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getEnterpriseProfile()
    if (res.data) {
      Object.assign(formData, res.data)
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await updateEnterpriseProfile(formData)
        ElMessage.success('资料已提交，请等待管理员审核')
        // 刷新数据以获取最新状态（可选）
        fetchData()
      } catch (error) {
        console.error(error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.enterprise-profile-container {
  max-width: 1000px;
  margin: 0 auto;
}

.title {
  font-size: 16px;
  font-weight: bold;
  color: var(--text-color-primary);
}

.mb-4 {
  margin-bottom: 16px;
}

/* Logo 上传样式 */
.avatar-uploader .avatar {
  width: 120px;
  height: 120px;
  display: block;
  object-fit: cover;
  border-radius: 4px;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--border-color-base);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  text-align: center;
  line-height: 120px;
}

/* 执照上传样式 */
.license-uploader .license-img {
  width: 240px;
  height: 160px;
  display: block;
  object-fit: contain;
  background-color: #f5f7fa;
}

.license-uploader :deep(.el-upload) {
  border: 1px dashed var(--border-color-base);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.license-uploader :deep(.el-upload:hover) {
  border-color: var(--color-primary);
}

.license-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 240px;
  height: 160px;
  text-align: center;
  line-height: 160px;
}
</style>
