<template>
  <div class="audit-form-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title">企业资质审核详情</span>
          <el-button @click="$router.back()">返回列表</el-button>
        </div>
      </template>

      <el-descriptions title="企业基本信息" :column="2" border class="mb-4">
        <el-descriptions-item label="企业名称">{{ enterpriseInfo.name }}</el-descriptions-item>
        <el-descriptions-item label="行业类别">{{ enterpriseInfo.industry }}</el-descriptions-item>
        <el-descriptions-item label="人员规模">{{ enterpriseInfo.scale }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDate(enterpriseInfo.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="getStatusType(enterpriseInfo.auditStatus)">
            {{ getStatusText(enterpriseInfo.auditStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <div class="license-section mb-4">
        <h3>营业执照</h3>
        <div class="license-wrapper">
          <el-image
            v-if="enterpriseInfo.licenseUrl"
            :src="enterpriseInfo.licenseUrl"
            fit="contain"
            :preview-src-list="[enterpriseInfo.licenseUrl]"
            class="license-img"
          />
          <el-empty v-else description="未上传营业执照" />
        </div>
      </div>

      <div class="audit-action-section" v-if="enterpriseInfo.auditStatus === 0">
        <h3>审核操作</h3>
        <el-form :model="auditForm" label-width="80px">
          <el-form-item label="审核意见">
            <el-input v-model="auditForm.reason" type="textarea" placeholder="请输入审核意见（选填）" />
          </el-form-item>
          <el-form-item>
            <el-button type="success" @click="handleAudit(1)" :loading="submitting">通过</el-button>
            <el-button type="danger" @click="handleAudit(2)" :loading="submitting">驳回</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { auditEnterpriseAction } from '@/api/admin'

const route = useRoute()
const router = useRouter()
const submitting = ref(false)

// 企业信息 (实际开发中应调用详情接口获取，这里暂时模拟或从 history.state 获取)
const enterpriseInfo = ref({
  id: route.params.id,
  name: '',
  industry: '',
  scale: '',
  createTime: '',
  auditStatus: 0,
  licenseUrl: ''
})

const auditForm = reactive({
  reason: ''
})

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || '未知'
}

// 提交审核
const handleAudit = (status) => {
  ElMessageBox.confirm(
    `确定要${status === 1 ? '通过' : '驳回'}该企业的申请吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: status === 1 ? 'success' : 'warning'
    }
  ).then(async () => {
    submitting.value = true
    try {
      await auditEnterpriseAction({
        id: enterpriseInfo.value.id,
        status: status,
        // reason: auditForm.reason // 如果后端支持审核意见字段
      })
      ElMessage.success('审核完成')
      router.back()
    } catch (error) {
      console.error(error)
    } finally {
      submitting.value = false
    }
  }).catch(() => {})
}

onMounted(() => {
  // 尝试从 history state 获取数据 (如果从列表页跳转过来)
  if (history.state && history.state.enterpriseData) {
    enterpriseInfo.value = history.state.enterpriseData
  } else {
    // TODO: 调用详情接口获取数据
    // fetchEnterpriseDetail(route.params.id)
    ElMessage.warning('请从列表页进入以查看完整数据')
  }
})
</script>

<style scoped>
.audit-form-container {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mb-4 {
  margin-bottom: 24px;
}

.license-wrapper {
  background: #f5f7fa;
  padding: 20px;
  text-align: center;
  border-radius: 4px;
}

.license-img {
  max-height: 400px;
  max-width: 100%;
}
</style>
