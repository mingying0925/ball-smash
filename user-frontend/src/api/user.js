import request from '@/utils/request'

// 用户注册
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

// 用户登录
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

// 退出登录
export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

// 更新用户信息
export function updateUserInfo(data) {
  return request({
    url: '/user/info',
    method: 'put',
    data
  })
}

// 修改密码
export function changePassword(data) {
  return request({
    url: '/user/password',
    method: 'put',
    data
  })
}

// 检查用户名是否可用
export function checkUsername(username) {
  return request({
    url: '/user/check-username',
    method: 'get',
    params: { username }
  })
}

// 检查手机号是否可用
export function checkPhone(phone) {
  return request({
    url: '/user/check-phone',
    method: 'get',
    params: { phone }
  })
}

export function deleteAccount(data) {
  return request({
    url: '/user/delete',
    method: 'delete',
    data
  })
}

export function clearAllUsersDev() {
  return request({
    url: '/user/dev/clear-all-users',
    method: 'delete'
  })
}
