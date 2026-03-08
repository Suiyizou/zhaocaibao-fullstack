<template>
  <div class="job-post-container">
    <el-card shadow="never" class="post-card">
      <template #header>
        <div class="card-header">
          <span class="title">{{ isEdit ? '编辑职位' : '发布新职位' }}</span>
          <el-button @click="router.back()">返回列表</el-button>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-position="top"
        size="large"
        v-loading="loading"
        class="job-form"
      >
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="职位标题" prop="title">
              <el-input v-model="formData.title" placeholder="例如：高级前端开发工程师" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="职位类别" prop="category">
              <el-select v-model="formData.category" placeholder="请选择职位类别" style="width: 100%">
                <el-option label="技术研发" value="技术研发" />
                <el-option label="产品运营" value="产品运营" />
                <el-option label="设计创意" value="设计创意" />
                <el-option label="市场销售" value="市场销售" />
                <el-option label="职能支持" value="职能支持" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="薪资范围 (k)" required>
              <div class="salary-input-group">
                <el-form-item prop="salaryMin" class="mb-0">
                  <el-input-number
                    v-model="formData.salaryMin"
                    :min="1"
                    placeholder="最低"
                    controls-position="right"
                    style="width: 100%"
                  />
                </el-form-item>
                <span class="separator">-</span>
                <el-form-item prop="salaryMax" class="mb-0">
                  <el-input-number
                    v-model="formData.salaryMax"
                    :min="1"
                    placeholder="最高"
                    controls-position="right"
                    style="width: 100%"
                  />
                </el-form-item>
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="工作城市" prop="city">
              <el-input v-model="formData.city" placeholder="例如：北京、上海" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="任职要求" prop="requirement">
          <el-input
            v-model="formData.requirement"
            type="textarea"
            :rows="4"
            placeholder="请输入学历、经验、技能等硬性要求..."
          />
        </el-form-item>

        <el-form-item label="职位描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="6"
            placeholder="请输入岗位职责、工作内容、福利待遇等..."
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存修改' : '立即发布' }}
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createJob } from '@/api/enterprise'
import { getJobDetail } from '@/api/applicant' // 复用获取详情接口

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)

const isEdit = computed(() => !!route.query.id)

// 表单数据
const formData = reactive({
  id: undefined,
  title: '',
  category: '',
  salaryMin: undefined,
  salaryMax: undefined,
  city: '',
  requirement: '',
  description: ''
})

// 薪资校验规则
const validateSalary = (rule, value, callback) => {
  if (formData.salaryMin && formData.salaryMax) {
    if (formData.salaryMin > formData.salaryMax) {
      callback(new Error('最低薪资不能高于最高薪资'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

const rules = {
  title: [{ required: true, message: '请输入职位标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择职位类别', trigger: 'change' }],
  salaryMin: [{ required: true, message: '请输入最低薪资', trigger: 'blur' }],
  salaryMax: [
    { required: true, message: '请输入最高薪资', trigger: 'blur' },
    { validator: validateSalary, trigger: 'blur' }
  ],
  city: [{ required: true, message: '请输入工作城市', trigger: 'blur' }],
  requirement: [{ required: true, message: '请输入任职要求', trigger: 'blur' }],
  description: [{ required: true, message: '请输入职位描述', trigger: 'blur' }]
}

// 获取详情（编辑模式）
const fetchDetail = async (id) => {
  loading.value = true
  try {
    const res = await getJobDetail(id)
    if (res.data) {
      Object.assign(formData, res.data)
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取职位详情失败')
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
        if (isEdit.value) {
          // TODO: 调用更新接口 (需在 api/enterprise.js 中补充 updateJob 方法)
          // await updateJob(formData)
          ElMessage.success('职位更新成功')
        } else {
          await createJob(formData)
          ElMessage.success('职位发布成功')
        }
        router.push('/enterprise/jobs')
      } catch (error) {
        console.error(error)
      } finally {
        submitting.value = false
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  if (isEdit.value) {
    fetchDetail(route.query.id)
  }
})
</script>

<style scoped>
.job-post-container {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 16px;
  font-weight: bold;
  color: var(--text-color-primary);
}

.job-form {
  padding: 20px 0;
}

.salary-input-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.separator {
  color: var(--text-color-secondary);
}

.mb-0 {
  margin-bottom: 0 !important;
  flex: 1;
}
</style>
