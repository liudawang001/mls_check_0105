/**
 * 系统参数相关 API
 * 用于获取下拉框选项数据
 */
import request from './request'

/**
 * 根据类型获取参数列表
 * @param {string} paramType - 参数类型 (difficulty/pattern_type/order_type/process_type)
 * @returns {Promise} 参数列表
 */
export function getParamsByType(paramType) {
  return request({
    url: '/api/system-params/list',
    method: 'get',
    params: { paramType }
  })
}

/**
 * 获取所有参数（按类型分组）
 * @returns {Promise} 所有参数，按类型分组的Map
 */
export function getAllParams() {
  return request({
    url: '/api/system-params/all',
    method: 'get'
  })
}

/**
 * 获取难度选项
 * @returns {Promise} 难度选项列表
 */
export function getDifficultyOptions() {
  return getParamsByType('difficulty')
}

/**
 * 获取花型类型选项
 * @returns {Promise} 花型类型选项列表
 */
export function getPatternTypeOptions() {
  return getParamsByType('pattern_type')
}

/**
 * 获取理单人员选项
 * @returns {Promise} 理单人员选项列表
 */
export function getOrderTypeOptions() {
  return getParamsByType('order_type')
}

/**
 * 获取工艺类型选项
 * @returns {Promise} 工艺类型选项列表
 */
export function getProcessTypeOptions() {
  return getParamsByType('process_type')
}

/**
 * 新增系统参数
 * @param {Object} data - 参数数据
 * @returns {Promise}
 */
export function addSystemParam(data) {
  return request({
    url: '/api/system-params',
    method: 'post',
    data
  })
}

/**
 * 修改系统参数
 * @param {Object} data - 参数数据
 * @returns {Promise}
 */
export function updateSystemParam(data) {
  return request({
    url: '/api/system-params',
    method: 'put',
    data
  })
}

/**
 * 删除系统参数
 * @param {number} id - 参数ID
 * @returns {Promise}
 */
export function deleteSystemParam(id) {
  return request({
    url: `/api/system-params/${id}`,
    method: 'delete'
  })
}
