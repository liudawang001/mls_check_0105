/**
 * 员工相关 API
 * 提供员工信息查询和管理功能的接口调用
 *
 * @author MLS
 * @since 2025-11-26
 */
import request from './request'

/**
 * 获取员工列表
 *
 * @param {Object} params - 查询参数
 * @param {number} [params.isActive] - 是否启用（可选：1-启用，0-禁用）
 * @returns {Promise} 员工列表
 */
export function getEmployeeList(params) {
  return request({
    url: '/api/employees/list',
    method: 'get',
    params
  })
}

/**
 * 新增员工
 *
 * @param {Object} data - 员工信息
 * @param {string} data.name - 姓名
 * @param {string} data.loginAccount - 登录账号
 * @param {string} data.password - 密码
 * @param {string} data.role - 角色（employee/manager/admin）
 * @param {string} [data.remark] - 备注
 * @param {number} [data.isActive] - 是否启用（1-启用，0-禁用）
 * @returns {Promise} 员工ID
 */
export function createEmployee(data) {
  return request({
    url: '/api/employees',
    method: 'post',
    data
  })
}

/**
 * 修改员工信息
 *
 * @param {Object} data - 员工信息
 * @param {number} data.employeeId - 员工ID
 * @param {string} data.name - 姓名
 * @param {string} data.loginAccount - 登录账号
 * @param {string} [data.password] - 密码（可选，不填则不修改）
 * @param {string} data.role - 角色（employee/manager/admin）
 * @param {string} [data.remark] - 备注
 * @param {number} data.isActive - 是否启用（1-启用，0-禁用）
 * @returns {Promise} 是否成功
 */
export function updateEmployee(data) {
  return request({
    url: '/api/employees',
    method: 'put',
    data
  })
}

/**
 * 删除员工（逻辑删除）
 *
 * @param {number} employeeId - 员工ID
 * @returns {Promise} 是否成功
 */
export function deleteEmployee(employeeId) {
  return request({
    url: `/api/employees/${employeeId}`,
    method: 'delete'
  })
}

