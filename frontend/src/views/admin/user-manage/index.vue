<template>
  <div class="user-manage-container">
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <div class="left-panel">
            <span class="title">用户管理</span>
            <el-input
              v-model="searchKeyword"
              placeholder="请输入用户名/昵称搜索"
              class="search-input"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button :icon="Search" @click="handleSearch" />
              </template>
            </el-input>

            <el-select
              v-model="searchRole"
              placeholder="角色筛选"
              clearable
              class="role-select"
              @change="handleSearch"
            >
              <el-option label="管理员" value="ADMIN" />
              <el-option label="求职者" value="APPLICANT" />
              <el-option label="招聘方" value="ENTERPRISE" />
            </el-select>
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

        <el-table-column prop="username" label="用户名" min-width="150" />

        <el-table-column prop="nickname" label="昵称" min-width="150">
          <template #default="{ row }">
            {{ row.nickname || '-' }}
          </template>
        </el-table-column>

        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">
              {{ getRoleText(row.role) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              :loading="row.statusLoading"
              :before-change="() => beforeStatusChange(row)"
              @change="(val) => handleStatusChange(val, row)"
            />
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              @click="handleResetPassword(row)"
            >
              重置密码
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, updateUserStatus } from '@/api/admin'

// 数据状态
const loading = ref(false)
const tableData = ref([])
const searchKeyword = ref('')
const searchRole = ref('')
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

// 角色映射
const getRoleType = (role) => {
  const map = {
    ADMIN: 'danger',
    ENTERPRISE: 'primary',
    APPLICANT: 'success'
  }
  return map[role] || 'info'
}

const getRoleText = (role) => {
  const map = {
    ADMIN: '管理员',
    ENTERPRISE: '招聘方',
    APPLICANT: '求职者'
  }
  return map[role] || role
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  // 简单格式化 YYYY-MM-DD HH:mm
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = (date.getMonth() + 1).toString().padStart(2, '0')
  const d = date.getDate().toString().padStart(2, '0')
  const h = date.getHours().toString().padStart(2, '0')
  const min = date.getMinutes().toString().padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}`
}

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUserList({
      current: pagination.current,
      pageSize: pagination.pageSize,
      username: searchKeyword.value || undefined,
      role: searchRole.value || undefined
    })

    const data = res.data

    if (data && Array.isArray(data.records)) {
      // 结构 1: { records: [], total: 0 }
      tableData.value = data.records.map(item => ({
        ...item,
        statusLoading: false
      }))
      pagination.total = data.total || 0
    } else if (Array.isArray(data)) {
      // 结构 2: [...]
      tableData.value = data.map(item => ({
        ...item,
        statusLoading: false
      }))
      pagination.total = data.length
    } else {
      // 空数据或异常结构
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

// 状态切换前的确认
const beforeStatusChange = (row) => {
  if (row.role === 'ADMIN') {
    ElMessage.warning('不能修改管理员状态')
    return false
  }
  return new Promise((resolve) => {
    const action = row.status === 1 ? '禁用' : '启用'
    ElMessageBox.confirm(
      `确定要${action}用户 "${row.username}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
      .then(() => resolve(true))
      .catch(() => resolve(false))
  })
}

// 状态切换处理
const handleStatusChange = async (newStatus, row) => {
  row.statusLoading = true
  try {
    await updateUserStatus({
      id: row.id,
      status: newStatus
    })
    ElMessage.success('状态更新成功')
  } catch (error) {
    // 失败时回滚状态
    row.status = newStatus === 1 ? 0 : 1
    console.error(error)
  } finally {
    row.statusLoading = false
  }
}

// 重置密码模拟
const handleResetPassword = (row) => {
  ElMessageBox.confirm(
    `确定要重置用户 "${row.username}" 的密码吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    // 模拟调用接口
    setTimeout(() => {
      ElMessage.success('密码已重置为 123456')
    }, 500)
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.user-manage-container {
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

.role-select {
  width: 120px;
}

.pagination-container {
  margin-top: auto;
  padding-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
