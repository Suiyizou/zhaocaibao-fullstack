import request from '@/utils/request'

export function getEnterpriseAuditList(params) {
  const { current, pageSize, ...rest } = params
  return request({
    url: '/admin/audit/enterprise',
    method: 'get',
    params: {
      pageNum: current,
      pageSize,
      ...rest
    }
  })
}

export function auditEnterpriseAction(data) {
  return request({
    url: '/admin/audit/enterprise-action',
    method: 'post',
    data
  })
}

export function getUserList(params) {
  const { current, pageSize, ...rest } = params
  return request({
    url: '/admin/users',
    method: 'get',
    params: {
      pageNum: current,
      pageSize,
      ...rest
    }
  })
}

export function updateUserStatus(data) {
  return request({
    url: '/admin/users/status',
    method: 'put',
    data
  })
}
