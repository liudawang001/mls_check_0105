/**
 * 认证相关 API
 */
import request from './request'

/**
 * 用户登录
 * @param {Object} data - 登录信息
 * @param {string} data.loginAccount - 登录账号
 * @param {string} data.password - 密码
 * @returns {Promise} 登录结果
 */
export function login(data) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data
  })
}

/**
 * 退出登录
 * @returns {Promise} 退出结果
 */
export function logout() {
  return request({
    url: '/api/auth/logout',
    method: 'post'
  })
}

/**
 * 获取当前用户信息
 * @param {number} employeeId - 员工ID
 * @returns {Promise} 用户信息
 */
export function getCurrentUser(employeeId) {
  return request({
    url: '/api/auth/current-user',
    method: 'get',
    params: { employeeId }
  })
}

