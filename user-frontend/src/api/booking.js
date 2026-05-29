import request from '@/utils/request'

// 获取可用场地列表
export function getCourts() {
  return request({
    url: '/user/courts',
    method: 'get'
  })
}

// 获取指定日期的场地预约状态
export function getCourtStatus(date) {
  return request({
    url: '/user/courts/status',
    method: 'get',
    params: { date }
  })
}

// 获取可预约日期范围
export function getAvailableDates() {
  return request({
    url: '/user/available-dates',
    method: 'get'
  })
}

// 创建预约
export function createBooking(data) {
  return request({
    url: '/user/bookings',
    method: 'post',
    data
  })
}

// 取消预约
export function cancelBooking(id) {
  return request({
    url: `/user/bookings/${id}`,
    method: 'delete'
  })
}

// 获取我的预约列表
export function getMyBookings(status) {
  return request({
    url: '/user/bookings',
    method: 'get',
    params: { status }
  })
}

// 获取预约详情
export function getBookingDetail(id) {
  return request({
    url: `/user/bookings/${id}`,
    method: 'get'
  })
}
