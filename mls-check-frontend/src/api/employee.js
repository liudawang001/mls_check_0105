/**
 * 员工相关 API
 * 提供员工信息查询功能的接口调用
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

