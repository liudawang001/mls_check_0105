/**
 * 工作记录相关 API
 */
import request from './request'

/**
 * 获取工作记录列表
 * @param {number} employeeId - 员工ID
 * @param {string} workDate - 工作日期 (yyyy-MM-dd)
 * @returns {Promise} 工作记录列表
 */
export function getWorkRecordList(employeeId, workDate) {
  return request({
    url: '/api/work-records/list',
    method: 'get',
    params: { employeeId, workDate }
  })
}

/**
 * 获取当天工作记录
 * @param {number} employeeId - 员工ID
 * @returns {Promise} 当天工作记录列表
 */
export function getTodayRecords(employeeId) {
  return request({
    url: '/api/work-records/today',
    method: 'get',
    params: { employeeId }
  })
}

/**
 * 获取工作记录详情
 * @param {number} id - 记录ID
 * @returns {Promise} 工作记录详情
 */
export function getWorkRecordById(id) {
  return request({
    url: `/api/work-records/${id}`,
    method: 'get'
  })
}

/**
 * 新增工作记录（带图片上传）
 * @param {FormData} formData - 表单数据（包含图片文件）
 * @returns {Promise} 新增结果
 */
export function createWorkRecord(formData) {
  return request({
    url: '/api/work-records',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 修改工作记录
 * @param {number} id - 记录ID
 * @param {FormData} formData - 表单数据
 * @returns {Promise} 修改结果
 */
export function updateWorkRecord(id, formData) {
  return request({
    url: `/api/work-records/${id}`,
    method: 'put',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 删除工作记录
 * @param {number} id - 记录ID
 * @returns {Promise} 删除结果
 */
export function deleteWorkRecord(id) {
  return request({
    url: `/api/work-records/${id}`,
    method: 'delete'
  })
}

