import request from '@/utils/request'

/**
 * 获取用户基本信息（用于聊天）
 */
export function getUserBasicInfo(userId) {
  return request({
    url: `/user/basic/${userId}`,
    method: 'get'
  })
}

/**
 * 批量获取用户基本信息
 */
export function getUsersBasicInfo(userIds) {
  return request({
    url: '/user/basic/batch',
    method: 'post',
    data: userIds
  })
}
