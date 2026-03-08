<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <!-- 左侧个人概览 -->
      <el-col :xs="24" :sm="8" :md="6" class="mb-4">
        <el-card shadow="hover" class="profile-card">
          <div class="avatar-section">
            <el-avatar :size="100" :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
            <h3 class="nickname">{{ userInfo.nickname || '未设置昵称' }}</h3>
            <p class="role-tag">求职者</p>
          </div>

          <div class="tags-section">
            <div class="section-title">个人标签</div>
            <div class="tags-wrapper">
              <el-tag
                v-for="(tag, index) in tagsList"
                :key="index"
                class="user-tag"
                effect="plain"
                :closable="isEdit"
                @close="removeTag(index)"
              >
                {{ tag }}
              </el-tag>
              <el-button v-if="isEdit" size="small" class="add-tag-btn" @click="addTag">+ 添加</el-button>
            </div>
          </div>

          <div class="action-section">
            <el-button type="primary" class="w-full" @click="toggleEdit">
              {{ isEdit ? '保存修改' : '编辑资料' }}
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧详细信息 -->
      <el-col :xs="24" :sm="16" :md="18">
        <el-card shadow="hover" class="detail-card">
          <el-tabs v-model="activeTab">
            <!-- 基础信息 Tab -->
            <el-tab-pane label="基础信息" name="basic">
              <el-form
                ref="basicFormRef"
                :model="resumeData"
                :disabled="!isEdit"
                label-position="top"
                class="basic-form"
              >
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="真实姓名">
                      <el-input v-model="resumeData.realName" placeholder="请输入姓名" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="性别">
                      <el-radio-group v-model="resumeData.gender">
                        <el-radio :label="1">男</el-radio>
                        <el-radio :label="0">女</el-radio>
                        <el-radio :label="2">保密</el-radio>
                      </el-radio-group>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="出生日期">
                      <el-date-picker
                        v-model="resumeData.birthday"
                        type="date"
                        placeholder="选择日期"
                        style="width: 100%"
                      />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="最高学历">
                      <el-select v-model="resumeData.eduLevel" placeholder="请选择" style="width: 100%">
                        <el-option label="大专" value="大专" />
                        <el-option label="本科" value="本科" />
                        <el-option label="硕士" value="硕士" />
                        <el-option label="博士" value="博士" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="联系电话">
                      <el-input v-model="resumeData.phone" placeholder="请输入手机号" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="个人邮箱">
                      <el-input v-model="resumeData.email" placeholder="请输入邮箱" />
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-form-item label="附件简历">
                  <el-upload
                    class="upload-demo"
                    action="/api/common/upload"
                    :headers="uploadHeaders"
                    :limit="1"
                    :on-success="handleUploadSuccess"
                    :before-upload="beforeUpload"
                    :file-list="fileList"
                    :disabled="!isEdit"
                    :on-remove="handleRemove"
                  >
                    <el-button type="primary" :disabled="!isEdit">点击上传 PDF</el-button>
                    <template #tip>
                      <div class="el-upload__tip">
                        仅支持 PDF 格式，大小不超过 5MB
                      </div>
                    </template>
                  </el-upload>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 详细履历 Tab -->
            <el-tab-pane label="详细履历" name="detail">
              <!-- 教育经历 -->
              <DynamicList
                v-model="resumeContent.education"
                title="教育经历"
                :is-edit="isEdit"
                :item-template="{ school: '', major: '', timeRange: [] }"
                empty-text="暂无教育经历"
              >
                <template #edit-item="{ item }">
                  <el-row :gutter="10">
                    <el-col :span="8"><el-input v-model="item.school" placeholder="学校名称" /></el-col>
                    <el-col :span="8"><el-input v-model="item.major" placeholder="专业" /></el-col>
                    <el-col :span="8">
                      <el-date-picker
                        v-model="item.timeRange"
                        type="monthrange"
                        range-separator="至"
                        start-placeholder="开始"
                        end-placeholder="结束"
                        style="width: 100%"
                        value-format="YYYY-MM"
                      />
                    </el-col>
                  </el-row>
                </template>
                <template #view-item="{ item }">
                  <div class="item-title">{{ item.school }} <span class="sub-text">| {{ item.major }}</span></div>
                  <div class="item-time">{{ formatTimeRange(item.timeRange) }}</div>
                </template>
              </DynamicList>

              <el-divider />

              <!-- 项目经验 -->
              <DynamicList
                v-model="resumeContent.projects"
                title="项目经验"
                :is-edit="isEdit"
                :item-template="{ name: '', role: '', description: '' }"
                empty-text="暂无项目经验"
              >
                <template #edit-item="{ item }">
                  <el-row :gutter="10" class="mb-2">
                    <el-col :span="12"><el-input v-model="item.name" placeholder="项目名称" /></el-col>
                    <el-col :span="12"><el-input v-model="item.role" placeholder="担任角色" /></el-col>
                  </el-row>
                  <el-input
                    v-model="item.description"
                    type="textarea"
                    :rows="3"
                    placeholder="项目描述..."
                  />
                </template>
                <template #view-item="{ item }">
                  <div class="item-title">{{ item.name }} <span class="sub-text">| {{ item.role }}</span></div>
                  <div class="item-desc">{{ item.description }}</div>
                </template>
              </DynamicList>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyResume, saveResume } from '@/api/applicant'
import { getUserInfo } from '@/api/user'
import DynamicList from '@/components/DynamicList.vue'

const isEdit = ref(false)
const activeTab = ref('basic')
const loading = ref(false)

// 用户基本信息
const userInfo = reactive({
  nickname: '',
  avatar: ''
})

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.data) {
      userInfo.nickname = res.data.nickname || ''
      userInfo.avatar = res.data.avatar || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

// 简历基础数据
const resumeData = reactive({
  id: undefined,
  realName: '',
  gender: 1, // 默认男
  birthday: '',
  eduLevel: '',
  phone: '',
  email: '',
  tags: '', // 逗号分隔字符串
  attachmentUrl: ''
})

// 简历详细内容（JSON结构）
const resumeContent = reactive({
  education: [],
  projects: []
})

// 文件列表（用于回显）
const fileList = computed(() => {
  if (resumeData.attachmentUrl) {
    const fileName = resumeData.attachmentUrl.split('/').pop()
    return [{ name: fileName, url: `/uploads/${resumeData.attachmentUrl}` }]
  }
  return []
})

const uploadHeaders = computed(() => ({
  token: localStorage.getItem('token')
}))

// 获取简历数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyResume()
    if (res.data) {
      // 填充基础数据
      Object.assign(resumeData, res.data)

      // 解析 JSON 内容
      if (res.data.contentJson) {
        try {
          const content = JSON.parse(res.data.contentJson)
          resumeContent.education = content.education || []
          resumeContent.projects = content.projects || []
        } catch (e) {
          console.error('JSON解析失败', e)
        }
      }
    }
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    loading.value = false
  }
}

// 切换编辑模式 / 保存
const toggleEdit = async () => {
  if (isEdit.value) {
    // 保存操作
    try {
      // 构造提交数据
      const submitData = {
        ...resumeData,
        contentJson: JSON.stringify(resumeContent)
      }

      await saveResume(submitData)
      ElMessage.success('保存成功')
      isEdit.value = false
    } catch (error) {
      // 错误已由拦截器处理
    }
  } else {
    isEdit.value = true
  }
}

// 标签管理
const addTag = () => {
  ElMessageBox.prompt('请输入标签名称', '添加标签', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      const tags = resumeData.tags ? resumeData.tags.split(',') : []
      tags.push(value)
      resumeData.tags = tags.join(',')
    }
  }).catch(() => {})
}

const removeTag = (index) => {
  const tags = resumeData.tags.split(',')
  tags.splice(index, 1)
  resumeData.tags = tags.join(',')
}

// 文件上传
const beforeUpload = (file) => {
  const isPDF = file.type === 'application/pdf'
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isPDF) ElMessage.error('只能上传 PDF 文件!')
  if (!isLt5M) ElMessage.error('文件大小不能超过 5MB!')
  return isPDF && isLt5M
}

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    resumeData.attachmentUrl = res.data // 假设后端返回 data 为图片 URL
    ElMessage.success('上传成功')
  } else {
    // 错误已由拦截器处理
  }
}

const handleRemove = () => {
  resumeData.attachmentUrl = ''
}

// 工具函数
const formatTimeRange = (range) => {
  if (!range || range.length < 2) return ''
  return `${range[0]} - ${range[1]}`
}

onMounted(() => {
  fetchData()
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  max-width: 1200px;
  margin: 0 auto;
}

.mb-4 {
  margin-bottom: 16px;
}

.w-full {
  width: 100%;
}

.profile-card {
  text-align: center;
}

.avatar-section {
  padding: 20px 0;
}

.nickname {
  margin: 10px 0 5px;
  font-size: 18px;
  color: var(--text-color-primary);
}

.role-tag {
  color: var(--text-color-secondary);
  font-size: 14px;
}

.tags-section {
  text-align: left;
  margin: 20px 0;
  padding: 0 10px;
}

.section-title {
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 10px;
  color: var(--text-color-regular);
}

.tags-wrapper {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-card {
  min-height: 500px;
}

.view-mode .item-title {
  font-size: 16px;
  font-weight: bold;
  color: var(--text-color-primary);
}

.view-mode .sub-text {
  font-size: 14px;
  font-weight: normal;
  color: var(--text-color-secondary);
  margin-left: 8px;
}

.view-mode .item-time {
  font-size: 13px;
  color: var(--text-color-secondary);
  margin-top: 4px;
}

.view-mode .item-desc {
  margin-top: 8px;
  font-size: 14px;
  color: var(--text-color-regular);
  line-height: 1.6;
  white-space: pre-wrap;
}

.mb-2 {
  margin-bottom: 8px;
}
</style>
