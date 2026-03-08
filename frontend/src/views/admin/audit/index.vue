<template>
  <div class="enterprise-audit-container">
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="title">企业资质审核</span>
          <el-button :icon="Refresh" circle @click="fetchData" />
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="name" label="企业名称" min-width="180" />

        <el-table-column prop="industry" label="行业类别" width="150" />

        <el-table-column prop="scale" label="人员规模" width="120" />

        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column prop="auditStatus" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.auditStatus)">
              {{ getStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              @click="handleViewLicense(row)"
            >
              查看执照
            </el-button>
            <el-button
              v-if="row.auditStatus === 0"
              link
              type="primary"
              @click="handleAudit(row)"
            >
              审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 营业执照预览弹窗 -->
    <el-dialog v-model="licenseVisible" title="营业执照预览" width="500px">
      <div class="license-preview">
        <el-image
          v-if="currentLicenseUrl"
          :src="currentLicenseUrl"
          fit="contain"
          :preview-src-list="[currentLicenseUrl]"
        >
          <template #error>
            <div class="image-slot">
              <el-icon><Picture /></el-icon>
              <span>暂无执照图片</span>
            </div>
          </template>
        </el-image>
        <div v-else class="empty-text">未上传营业执照</div>
      </div>
    </el-dialog>

    <!-- 审核操作弹窗 -->
    <el-dialog v-model="auditVisible" title="企业审核" width="400px">
      <div class="audit-content">
        <p>正在审核企业：<strong>{{ currentEnterprise?.name }}</strong></p>
        <p class="audit-tip">请确认该企业的资质信息是否真实有效。</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="auditVisible = false">取消</el-button>
          <el-button type="danger" @click="submitAudit(2)" :loading="auditLoading">驳回</el-button>
          <el-button type="success" @click="submitAudit(1)" :loading="auditLoading">通过</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Refresh, Picture } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getEnterpriseAuditList, auditEnterpriseAction } from '@/api/admin'

// 数据状态
const loading = ref(false)
const tableData = ref([])
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 弹窗状态
const licenseVisible = ref(false)
const currentLicenseUrl = ref('')
const auditVisible = ref(false)
const currentEnterprise = ref(null)
const auditLoading = ref(false)

// 获取状态样式
const getStatusType = (status) => {
  const map = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return map[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    0: '待审核',
    1: '已通过',
    2: '已驳回'
  }
  return map[status] || '未知'
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getEnterpriseAuditList({
      current: pagination.current,
      pageSize: pagination.pageSize
    })
    // 假设后端返回结构: { data: { list: [], total: 0 } }
    // 如果直接返回数组或结构不同，请根据实际接口调整
    if (res.data && res.data.list) {
      tableData.value = res.data.list
      pagination.total = res.data.total
    } else {
      // 兼容另一种常见结构: { data: [] }
      tableData.value = Array.isArray(res.data) ? res.data : []
      pagination.total = res.data.length || 0
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 分页处理
const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchData()
}

const handleCurrentChange = (val) => {
  pagination.current = val
  fetchData()
}

// 查看执照
const handleViewLicense = (row) => {
  currentLicenseUrl.value = row.licenseUrl
  licenseVisible.value = true
}

// 打开审核弹窗
const handleAudit = (row) => {
  currentEnterprise.value = row
  auditVisible.value = true
}

// 提交审核结果
const submitAudit = async (status) => {
  if (!currentEnterprise.value) return

  auditLoading.value = true
  try {
    await auditEnterpriseAction({
      id: currentEnterprise.value.id,
      status: status
    })
    ElMessage.success(status === 1 ? '审核通过' : '已驳回')
    auditVisible.value = false
    fetchData() // 刷新列表
  } catch (error) {
    console.error(error)
  } finally {
    auditLoading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.enterprise-audit-container {
  height: 100%;
}

.table-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.table-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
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

.pagination-container {
  margin-top: auto;
  padding-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.license-preview {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;
  background-color: var(--bg-color-page);
  border-radius: 4px;
}

.image-slot {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: var(--text-color-secondary);
  font-size: 14px;
}

.image-slot .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.audit-content {
  padding: 10px 0;
  font-size: 14px;
}

.audit-tip {
  color: var(--text-color-secondary);
  margin-top: 8px;
}

.empty-text {
  color: var(--text-color-secondary);
}
</style>
