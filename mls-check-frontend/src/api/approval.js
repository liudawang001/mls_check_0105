/**
 * 审核相关 API
 * 提供日报审核功能的接口调用
 * 
 * @author MLS
 * @since 2025-11-26
 */
import request from './request'

/**
 * 获取指定日期的日报列表
 * 
 * @param {Object} params - 查询参数
 * @param {string} params.workDate - 工作日期 (格式: yyyy-MM-dd)
 * @param {number} [params.employeeId] - 员工ID（可选）
 * @param {number} [params.isApproved] - 审核状态（可选：0-未审核，1-已审核）
 * @returns {Promise} 日报列表
 */
export function getDailyReports(params) {
  return request({
    url: '/api/approval/daily-reports',
    method: 'get',
    params
  })
}

/**
 * 批量审核日报
 * 
 * @param {Object} data - 审核数据
 * @param {number[]} data.recordIds - 记录ID数组
 * @param {number} data.approverId - 审核人ID
 * @returns {Promise} 审核结果
 */
export function batchApprove(data) {
  return request({
    url: '/api/approval/approve',
    method: 'post',
    data
  })
}

/**
 * 取消审核（撤销审核）
 * 
 * @param {Object} data - 数据
 * @param {number[]} data.recordIds - 记录ID数组
 * @returns {Promise} 操作结果
 */
export function cancelApproval(data) {
  return request({
    url: '/api/approval/cancel',
    method: 'post',
    data
  })
}

