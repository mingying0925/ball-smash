import request from '@/utils/request'

/**
 * 教练相关API
 */

/**
 * 获取所有可见教练列表
 */
export function getCoaches() {
  return request({
    url: '/coaches',
    method: 'get'
  })
}

/**
 * 获取教练详情
 * @param {number} id 教练ID
 */
export function getCoachById(id) {
  return request({
    url: `/coaches/${id}`,
    method: 'get'
  })
}

/**
 * 获取教练数量
 */
export function getCoachCount() {
  return request({
    url: '/coaches/count',
    method: 'get'
  })
}
