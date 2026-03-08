<template>
  <div class="resume-process-container">
    <el-card shadow="never" class="table-card">
      <!-- 筛选区域 -->
      <template #header>
        <div class="filter-header">
          <div class="filter-group">
            <el-select v-model="filters.jobId" placeholder="筛选职位" clearable @change="handleSearch" class="filter-select">
              <!-- 假设职位列表从 API 获取，这里先用静态数据模拟 -->
              <el-option v-for="job in jobOptions" :key="job.id" :label="job.title" :value="job.id" />
            </el-select>
            <el-select v-model="filters.status" placeholder="筛选状态" clearable @change="handleSearch" class="filter-select">
              <el-option label="已投递" :value="1" />
              <el-option label="初筛通过" :value="2" />
              <el-option label="初筛不通过" :value="3" />
              <el-option label="待面试" :value="4" />
              <el-option label="面试中" :value="5" />
              <el-option label="面试通过" :value="6" />
              <el-option label="面试不通过" :value="7" />
              <el-option label="已发 offer" :value="8" />
              <el-option label="已拒绝" :value="9" />
              <el-option label="已录用" :value="10" />
              <el-option label="已取消" :value="11" />
            </el-select>
          </div>
          <el-button :icon="Refresh" circle @click="fetchData" />
        </div>
      </template>

      <!-- 数据表格 -->
      <el-table v-loading="loading" :data="tableData" style="width: 100%" stripe>
        <el-table-column prop="applicantName" label="应聘者" width="120" />
        <el-table-column prop="jobTitle" label="投递职位" min-width="180" />
        <el-table-column prop="eduLevel" label="学历" width="100" />
        <el-table-column prop="workExp" label="工作年限" width="100" />
        <el-table-column prop="createTime" label="投递时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewResume(row)">查看简历</el-button>
            <!-- 已投递状态 -->
            <el-button v-if="row.status === 1" link type="success" :loading="row.statusLoading" @click="handleUpdateStatus(row, 2)">通过初筛</el-button>
            <el-button v-if="row.status === 1" link type="danger" :loading="row.statusLoading" @click="handleUpdateStatus(row, 3)">初筛不通过</el-button>
            <!-- 初筛通过状态 -->
            <el-button v-if="row.status === 2" link type="primary" @click="handleScheduleInterview(row)">安排面试</el-button>
            <el-button v-if="row.status === 2" link type="danger" :loading="row.statusLoading" @click="handleUpdateStatus(row, 9)">拒绝</el-button>
            <!-- 待面试状态 -->
            <el-button v-if="row.status === 4" link type="warning" @click="handleUpdateStatus(row, 5)">开始面试</el-button>
            <el-button v-if="row.status === 4" link type="danger" :loading="row.statusLoading" @click="handleUpdateStatus(row, 11)">取消</el-button>
            <!-- 面试中状态 -->
            <el-button v-if="row.status === 5" link type="success" @click="handleInterviewResult(row, 6)">面试通过</el-button>
            <el-button v-if="row.status === 5" link type="danger" @click="handleInterviewResult(row, 7)">面试不通过</el-button>
            <!-- 面试通过状态 -->
            <el-button v-if="row.status === 6" link type="success" @click="handleSendOffer(row)">发 offer</el-button>
            <el-button v-if="row.status === 6" link type="danger" :loading="row.statusLoading" @click="handleUpdateStatus(row, 9)">拒绝</el-button>
            <!-- 已发 offer 状态 -->
            <el-button v-if="row.status === 8" link type="success" :loading="row.statusLoading" @click="handleUpdateStatus(row, 10)">录用</el-button>
            <el-button v-if="row.status === 8" link type="danger" :loading="row.statusLoading" @click="handleUpdateStatus(row, 9)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 简历预览弹窗 - PDF 格式 -->
    <el-dialog v-model="resumeVisible" title="简历预览" width="900px" top="5vh" :close-on-click-modal="false">
      <div v-if="currentRecord" class="resume-preview-content" v-loading="resumeLoading">
        <!-- 优先显示 PDF 预览 -->
        <div v-if="pdfUrl" class="pdf-preview-container">
          <iframe :src="pdfUrl" frameborder="0" width="100%" height="600px"></iframe>
        </div>
        <!-- 如果没有 PDF，则显示文本格式备用 -->
        <div v-else-if="resumeDetail.realName" class="text-resume-preview">
          <h3>{{ resumeDetail.realName || currentRecord.applicantName }}</h3>
          <p>投递职位：{{ currentRecord.jobTitle }}</p>
          <el-divider />
          <h4>基础信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="学历">{{ resumeDetail.eduLevel || currentRecord.eduLevel || '-' }}</el-descriptions-item>
            <el-descriptions-item label="工作年限">{{ resumeDetail.experienceYear || currentRecord.workExp || '-' }}年</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ resumeDetail.phone || currentRecord.phone || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ resumeDetail.email || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="现居地">{{ resumeDetail.currentCity || '-' }}</el-descriptions-item>
            <el-descriptions-item label="求职状态">{{ resumeDetail.jobStatus === '1' ? '在职看机会' : resumeDetail.jobStatus === '2' ? '离职 - 随时到岗' : '-' }}</el-descriptions-item>
          </el-descriptions>

          <h4>期望职位</h4>
          <p>{{ resumeDetail.expectJobs || '未填写' }}</p>

          <h4>工作经历</h4>
          <p>{{ resumeDetail.workExperience || '未填写' }}</p>

          <h4>项目经历</h4>
          <p>{{ resumeDetail.projectExperience || '未填写' }}</p>

          <h4>教育经历</h4>
          <p>{{ resumeDetail.educationDetail || '未填写' }}</p>

          <h4>专业技能</h4>
          <p>{{ resumeDetail.skills || '未填写' }}</p>

          <h4>自我介绍</h4>
          <p>{{ resumeDetail.selfDescription || '未填写' }}</p>

          <div v-if="resumeDetail.attachmentUrl">
            <h4>附件简历</h4>
            <el-link type="primary" :href="resourceBaseUrl + '/uploads/' + resumeDetail.attachmentUrl" target="_blank">
              <el-icon><Link /></el-icon> 下载附件简历
            </el-link>
          </div>
        </div>
        <el-empty v-else description="暂无简历内容" />
      </div>
      <template #footer>
        <el-button @click="resumeVisible = false">关闭</el-button>
        <el-button type="primary" @click="downloadPdf" :disabled="!pdfUrl">下载 PDF</el-button>
      </template>
    </el-dialog>

    <!-- 安排面试弹窗 -->
    <el-dialog v-model="interviewVisible" title="安排面试" width="500px">
      <el-form ref="interviewFormRef" :model="interviewForm" :rules="interviewRules" label-position="top">
        <el-form-item label="面试时间" prop="interviewTime">
          <el-date-picker v-model="interviewForm.interviewTime" type="datetime" placeholder="选择面试时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="面试地点" prop="interviewPlace">
          <el-input v-model="interviewForm.interviewPlace" placeholder="请输入面试地点或视频会议链接" />
        </el-form-item>
        <el-form-item label="面试官" prop="interviewerName">
          <el-input v-model="interviewForm.interviewerName" placeholder="请输入面试官姓名/职位" />
        </el-form-item>
        <el-form-item label="面试类型" prop="interviewType">
          <el-radio-group v-model="interviewForm.interviewType">
            <el-radio label="线下面试">线下面试</el-radio>
            <el-radio label="远程面试">远程面试</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="interviewVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInterview" :loading="interviewSubmitting">确认并发起</el-button>
      </template>
    </el-dialog>

    <!-- 发 offer 弹窗 -->
    <el-dialog v-model="offerVisible" title="发送录用 Offer" width="500px">
      <el-form ref="offerFormRef" :model="offerForm" :rules="offerRules" label-position="top">
        <el-form-item label="薪资待遇" prop="salary">
          <el-input v-model="offerForm.salary" placeholder="例如：15k-20k，13 薪，五险一金" />
        </el-form-item>
        <el-form-item label="入职日期" prop="onboardDate">
          <el-date-picker v-model="offerForm.onboardDate" type="date" placeholder="选择入职日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="工作地点" prop="workLocation">
          <el-input v-model="offerForm.workLocation" placeholder="请输入工作地点" />
        </el-form-item>
        <el-form-item label="备注说明">
          <el-input v-model="offerForm.remarks" type="textarea" :rows="3" placeholder="可填写其他福利、注意事项等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="offerVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOffer" :loading="offerSubmitting">确认发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Refresh, Link, View } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getAppList, updateAppStatus, initiateInterview, feedbackInterview, sendOffer, getMyJobs, getResumeDetail, getResumePdfByUserId } from '@/api/enterprise'

const resourceBaseUrl = import.meta.env.VITE_RESOURCE_URL || 'http://localhost:8080'
const loading = ref(false)
const tableData = ref([])
const filters = reactive({ jobId: '', status: '' })
const jobOptions = ref([]) // 职位选项
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })

// 弹窗状态
const resumeVisible = ref(false)
const resumeLoading = ref(false)
const resumeDetail = ref({})
const interviewVisible = ref(false)
const currentRecord = ref(null)
const pdfUrl = ref('') // PDF 预览地址

// 面试表单
const interviewFormRef = ref(null)
const interviewSubmitting = ref(false)
const interviewForm = reactive({
  appRecordId: null,
  interviewTime: '',
  interviewPlace: '',
  interviewerName: '',
  interviewType: '线下面试'
})
const interviewRules = {
  interviewTime: [{ required: true, message: '请选择面试时间', trigger: 'change' }],
  interviewPlace: [{ required: true, message: '请输入面试地点', trigger: 'blur' }],
  interviewerName: [{ required: true, message: '请输入面试官姓名', trigger: 'blur' }]
}

// offer 表单
const offerFormRef = ref(null)
const offerSubmitting = ref(false)
const offerVisible = ref(false)
const offerForm = reactive({
  appRecordId: null,
  salary: '',
  onboardDate: '',
  workLocation: '',
  remarks: ''
})
const offerRules = {
  salary: [{ required: true, message: '请输入薪资待遇', trigger: 'blur' }],
  onboardDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }],
  workLocation: [{ required: true, message: '请输入工作地点', trigger: 'blur' }]
}

// 状态映射（与后端 ApplicationStatus 保持一致）
const getStatusType = (status) => {
  const map = {
    1: 'primary',   // 已投递/待筛选
    2: 'success',   // 初筛通过
    3: 'info',      // 初筛不通过
    4: 'warning',   // 待面试
    5: 'warning',   // 面试中
    6: 'success',   // 面试通过
    7: 'info',      // 面试不通过
    8: 'success',   // 已发 offer
    9: 'danger',    // 已拒绝
    10: 'success',  // 已录用
    11: 'info'      // 已取消
  }
  return map[status] || 'info'
}
const getStatusText = (status) => {
  const map = {
    1: '已投递',
    2: '初筛通过',
    3: '初筛不通过',
    4: '待面试',
    5: '面试中',
    6: '面试通过',
    7: '面试不通过',
    8: '已发 offer',
    9: '已拒绝',
    10: '已录用',
    11: '已取消'
  }
  return map[status] || '未知'
}

const formatDate = (dateStr) => dateStr ? new Date(dateStr).toLocaleString() : '-'

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAppList({
      current: pagination.current,
      pageSize: pagination.pageSize,
      ...filters
    })
    const data = res.data
    if (data && Array.isArray(data.records)) {
      tableData.value = data.records.map(item => ({ ...item, statusLoading: false }))
      pagination.total = data.total || 0
    } else {
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    loading.value = false
  }
}

// 获取职位列表（用于筛选）
const fetchJobOptions = async () => {
  try {
    const res = await getMyJobs()
    jobOptions.value = res.data || []
  } catch (error) {
    console.error('获取职位列表失败:', error)
    jobOptions.value = []
  }
}

// 交互处理
const handleSearch = () => {
  pagination.current = 1
  fetchData()
}
const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchData()
}
const handleCurrentChange = (val) => {
  pagination.current = val
  fetchData()
}

const handleViewResume = async (row) => {
  currentRecord.value = row
  resumeVisible.value = true
  resumeLoading.value = true
  pdfUrl.value = '' // 重置 PDF 地址
  try {
    // 获取 PDF 简历地址 - 使用 userId 而不是 resumeId
    try {
      const pdfRes = await getResumePdfByUserId(row.applicantId)
      if (pdfRes.data && pdfRes.data.pdfUrl) {
        pdfUrl.value = resourceBaseUrl + pdfRes.data.pdfUrl
      }
    } catch (e) {
      console.warn('获取 PDF 失败，将显示文本格式简历')
      pdfUrl.value = ''
    }

    // 获取完整简历详情（备用）- 使用 userId
    const res = await getResumeDetail(row.applicantId)
    resumeDetail.value = res.data || {}
  } catch (error) {
    console.error('加载简历详情失败:', error)
    resumeDetail.value = {}
  } finally {
    resumeLoading.value = false
  }
}

// 下载 PDF
const downloadPdf = () => {
  if (pdfUrl.value) {
    const link = document.createElement('a')
    link.href = pdfUrl.value
    link.download = '简历.pdf'
    link.target = '_blank'
    link.click()
  }
}

const handleUpdateStatus = async (row, status) => {
  row.statusLoading = true
  try {
    await updateAppStatus({ id: row.id, status })
    ElMessage.success('操作成功')
    fetchData()
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    // 在这里不设置 false，让 fetchData 刷新后统一处理
  }
}

const handleInterviewResult = async (row, status) => {
  // 面试结果反馈：映射状态值（6->3 面试通过，7->4 面试不通过）
  let feedbackStatus = status === 6 ? 3 : 4
  row.statusLoading = true
  try {
    await feedbackInterview({
      appRecordId: row.id,
      feedback: '', // 暂时为空
      status: feedbackStatus
    })
    ElMessage.success('操作成功')
    fetchData()
  } catch (error) {
    // 错误已由拦截器处理
  } finally {
    // 在这里不设置 false，让 fetchData 刷新后统一处理
  }
}

const handleScheduleInterview = (row) => {
  currentRecord.value = row
  interviewForm.appRecordId = row.id
  interviewVisible.value = true
}

const submitInterview = async () => {
  if (!interviewFormRef.value) return
  await interviewFormRef.value.validate(async (valid) => {
    if (valid) {
      interviewSubmitting.value = true
      try {
        await initiateInterview(interviewForm)
        ElMessage.success('面试邀请已发起')
        interviewVisible.value = false
        fetchData()
      } catch (error) {
        // 错误已由拦截器处理
      } finally {
        interviewSubmitting.value = false
      }
    }
  })
}

const handleSendOffer = (row) => {
  currentRecord.value = row
  offerForm.appRecordId = row.id
  offerForm.salary = ''
  offerForm.onboardDate = ''
  offerForm.workLocation = ''
  offerForm.remarks = ''
  offerVisible.value = true
}

const submitOffer = async () => {
  if (!offerFormRef.value) return
  await offerFormRef.value.validate(async (valid) => {
    if (valid) {
      offerSubmitting.value = true
      try {
        // 构建 offer 详情
        const offerDetails = `薪资：${offerForm.salary}\n入职日期：${offerForm.onboardDate}\n工作地点：${offerForm.workLocation}\n备注：${offerForm.remarks || '无'}`
        await sendOffer({
          appRecordId: offerForm.appRecordId,
          offerDetails
        })
        ElMessage.success('Offer 已发送')
        offerVisible.value = false
        fetchData()
      } catch (error) {
        // 错误已由拦截器处理
      } finally {
        offerSubmitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchData()
  fetchJobOptions()
})
</script>

<style scoped>
.resume-process-container {
  height: 100%;
}
.table-card {
  box-shadow: 0 4px 12px 0 rgba(0,0,0,0.03);
  border: none;
}
.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filter-group {
  display: flex;
  gap: 16px;
}
.filter-select {
  width: 150px;
}
.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}
.resume-preview-content {
  line-height: 1.8;
  max-height: 65vh;
  overflow-y: auto;
  padding-right: 10px;
}

/* PDF 预览容器 */
.pdf-preview-container {
  width: 100%;
  height: 600px;
  border-radius: 4px;
  overflow: hidden;
}

.pdf-preview-container iframe {
  display: block;
}

/* 文本简历预览样式 */
.text-resume-preview {
  padding: 10px;
}

.text-resume-preview h3 {
  color: #1677FF;
  font-size: 20px;
  margin-bottom: 10px;
}

.text-resume-preview h4 {
  color: #4096FF;
  font-size: 16px;
  margin-top: 16px;
  margin-bottom: 10px;
}

.text-resume-preview p {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
}
</style>
