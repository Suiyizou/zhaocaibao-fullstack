import request from '@/utils/request'

export function getMessageList(params) {
  // 后端目前没有分页，忽略分页参数
  const { current, pageSize, ...rest } = params || {}
  return request({
    url: '/message/list',
    method: 'get',
    params: rest
  })
}

export function getUnreadCount() {
  return request({
    url: '/message/unread-count',
    method: 'get'
  })
}

export function markMessageAsRead(data) {
  return request({
    url: `/message/read/${data.id}`,
    method: 'post'
  })
}

export function markAllMessagesAsRead() {
  return request({
    url: '/message/read-all',
    method: 'post'
  })
}