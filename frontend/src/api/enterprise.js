import request from '@/utils/request'

export function getEnterpriseProfile() {
  return request({
    url: '/enterprise/my',
    method: 'get'
  })
}

export function updateEnterpriseProfile(data) {
  return request({
    url: '/enterprise/update',
    method: 'post',
    data
  })
}

export function createJob(data) {
  return request({
    url: '/job/create',
    method: 'post',
    data
  })
}

export function updateJobStatus(data) {
  return request({
    url: '/job/status',
    method: 'put',
    data
  })
}

// 新增：获取我发布的职位
export function getMyPostedJobs() {
  return request({
    url: '/job/my-posted',
    method: 'get'
  })
}

export function getAppList(params) {
  const { current, pageSize, ...rest } = params
  return request({
    url: '/enterprise/app-list',
    method: 'get',
    params: {
      pageNum: current,
      pageSize,
      ...rest
    }
  })
}

export function updateAppStatus(data) {
  return request({
    url: '/enterprise/app-status',
    method: 'post',
    data
  })
}

export function initiateInterview(data) {
  return request({
    url: '/enterprise/interview',
    method: 'post',
    data
  })
}

export function feedbackInterview(data) {
  return request({
    url: '/enterprise/interview-feedback',
    method: 'post',
    data
  })
}

export function sendOffer(data) {
  return request({
    url: '/enterprise/offer-apply',
    method: 'post',
    data
  })
}

// 获取企业发布的职位列表
export function getMyJobs() {
  return request({
    url: '/enterprise/my-jobs',
    method: 'get'
  })
}

// 获取简历详情（用于企业端查看）
export function getResumeDetail(id) {
  return request({
    url: `/resume/${id}`,
    method: 'get'
  })
}

/**
 * 导出 PDF 简历（企业端查看求职者简历）- 通过 resumeId（兼容旧接口）
 */
export function exportResumePdf(resumeId) {
  return request({
    url: '/resume/export-pdf-by-id',
    method: 'post',
    data: { resumeId }
  })
}

/**
 * 获取 PDF 简历（通过求职者 userId）- 新接口
 */
export function getResumePdfByUserId(userId) {
  return request({
    url: '/resume/pdf-by-user-id',
    method: 'post',
    params: { userId }
  })
}
