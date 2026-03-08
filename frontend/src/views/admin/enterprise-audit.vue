<template>
  <div class="enterprise-audit-container">
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <div class="left-panel">
            <span class="title">企业资质审核</span>
            <el-input
              v-model="searchKeyword"
              placeholder="请输入企业名称搜索"
              class="search-input"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button :icon="Search" @click="handleSearch" />
              </template>
            </el-input>
          </div>
          <el-button :icon="Refresh" circle @click="fetchData" />
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />

        <el-table-column prop="name" label="企业名称" min-width="180" />

        <el-table-column prop="industry" label="行业类别" width="150" />

        <el-table-column prop="scale" label="人员规模" width="120" />

        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column prop="auditStatus" label="状态" width="100">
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, Picture, Search } from '@element-plus/icons-vue'
import { getEnterpriseAuditList } from '@/api/admin'

const router = useRouter()

// 数据状态
const loading = ref(false)
const tableData = ref([])
const searchKeyword = ref('')
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 弹窗状态
const licenseVisible = ref(false)
const currentLicenseUrl = ref('')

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
      pageSize: pagination.pageSize,
      name: searchKeyword.value || undefined // 传递搜索参数
    })

    const data = res.data
    if (data && Array.isArray(data.records)) {
      tableData.value = data.records
      pagination.total = data.total || 0
    } else if (Array.isArray(data)) {
      tableData.value = data
      pagination.total = data.length
    } else {
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error(error)
    tableData.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchData()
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

// 跳转到审核详情页
const handleAudit = (row) => {
  // 传递 row 数据到详情页，避免重复请求
  router.push({
    name: 'EnterpriseAuditForm',
    params: { id: row.id },
    state: { enterpriseData: JSON.parse(JSON.stringify(row)) }
  })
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
  background-color: var(--bg-color-container);
  border: none;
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

.left-panel {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title {
  font-size: 16px;
  font-weight: bold;
  color: var(--text-color-primary);
  white-space: nowrap;
}

.search-input {
  width: 250px;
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

.empty-text {
  color: var(--text-color-secondary);
}
</style>
