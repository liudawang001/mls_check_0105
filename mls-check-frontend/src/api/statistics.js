/**
 * 统计相关 API
 * 提供工作量统计功能的接口调用
 * 
 * @author MLS
 * @since 2025-11-26
 */
import request from './request'

/**
 * 获取工作量统计（按日期区间）
 * 
 * @param {Object} params - 查询参数
 * @param {string} params.startDate - 开始日期 (格式: yyyy-MM-dd)
 * @param {string} params.endDate - 结束日期 (格式: yyyy-MM-dd)
 * @param {number} [params.employeeId] - 员工ID（可选）
 * @returns {Promise} 统计数据列表
 */
export function getWorkloadStatistics(params) {
  return request({
    url: '/api/statistics/workload',
    method: 'get',
    params
  })
}

/**
 * 获取当日工作量统计
 * 
 * @returns {Promise} 当日统计数据列表
 */
export function getTodayStatistics() {
  return request({
    url: '/api/statistics/today',
    method: 'get'
  })
}

