import request from '@/utils/request'

export function getMyResume() {
  return request({
    url: '/resume/my',
    method: 'get'
  })
}

export function saveResume(data) {
  return request({
    url: '/resume/save',
    method: 'post',
    data
  })
}

export function getJobList(params) {
  // 转换分页参数 current -> pageNum
  const { current, pageSize, ...rest } = params
  return request({
    url: '/job/list',
    method: 'get',
    params: {
      pageNum: current,
      pageSize,
      ...rest
    }
  })
}

export function getJobDetail(id) {
  return request({
    url: `/job/${id}`,
    method: 'get'
  })
}

export function submitApply(data) {
  return request({
    url: '/apply/submit',
    method: 'post',
    data
  })
}

export function getMyApplyList() {
  return request({
    url: '/apply/my-list',
    method: 'get'
  })
}

export function confirmInterview(data) {
  return request({
    url: '/apply/interview-confirm',
    method: 'post',
    data
  })
}

/**
 * 导出 PDF 简历
 */
export function exportPdfResume() {
  return request({
    url: '/resume/export-pdf',
    method: 'post'
  })
}
