import request from '@/utils/request'

export function getEnterpriseFunnel() {
  return request({
    url: '/stats/enterprise/funnel',
    method: 'get'
  })
}

export function getAdminDashboard() {
  return request({
    url: '/stats/admin/dashboard',
    method: 'get'
  })
}
