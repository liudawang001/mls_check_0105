/**
 * 工作记录状态管理
 * 使用 Pinia 管理工作记录数据
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { 
  getWorkRecordList, 
  getTodayRecords, 
  createWorkRecord, 
  updateWorkRecord, 
  deleteWorkRecord 
} from '@/api/workRecord'
import { getAllParams } from '@/api/systemParam'

export const useWorkRecordStore = defineStore('workRecord', () => {
  // 当前选择的日期
  const currentDate = ref(new Date())
  
  // 工作记录列表
  const recordList = ref([])
  
  // 加载状态
  const loading = ref(false)

  // 系统参数（下拉框选项）
  const systemParams = ref({
    difficulty: [],
    pattern_type: [],
    order_type: [],
    process_type: []
  })

  // 计算属性：普通任务列表（is_other_work = 0）
  const taskList = computed(() => {
    return recordList.value.filter(item => item.isOtherWork === 0)
  })

  // 计算属性：其他任务列表（is_other_work = 1）
  const otherWorkList = computed(() => {
    return recordList.value.filter(item => item.isOtherWork === 1)
  })

  /**
   * 获取当天工作记录
   * @param {number} employeeId - 员工ID
   */
  async function fetchTodayRecords(employeeId) {
    loading.value = true
    try {
      const res = await getTodayRecords(employeeId)
      recordList.value = res.data || []
    } finally {
      loading.value = false
    }
  }

  /**
   * 根据日期获取工作记录
   * @param {number} employeeId - 员工ID
   * @param {string} dateStr - 日期字符串 (yyyy-MM-dd)
   */
  async function fetchRecordsByDate(employeeId, dateStr) {
    loading.value = true
    try {
      const res = await getWorkRecordList(employeeId, dateStr)
      recordList.value = res.data || []
    } finally {
      loading.value = false
    }
  }

  /**
   * 加载系统参数（下拉框选项）
   */
  async function loadSystemParams() {
    try {
      const res = await getAllParams()
      if (res.data) {
        systemParams.value = {
          difficulty: res.data.difficulty || [],
          pattern_type: res.data.pattern_type || [],
          order_type: res.data.order_type || [],
          process_type: res.data.process_type || []
        }
      }
    } catch (e) {
      console.error('加载系统参数失败:', e)
    }
  }

  /**
   * 新增工作记录
   * @param {FormData} formData - 表单数据
   */
  async function addRecord(formData) {
    const res = await createWorkRecord(formData)
    return res
  }

  /**
   * 修改工作记录
   * @param {number} id - 记录ID
   * @param {FormData} formData - 表单数据
   */
  async function editRecord(id, formData) {
    const res = await updateWorkRecord(id, formData)
    return res
  }

  /**
   * 删除工作记录
   * @param {number} id - 记录ID
   */
  async function removeRecord(id) {
    const res = await deleteWorkRecord(id)
    return res
  }

  /**
   * 设置当前日期
   * @param {Date} date - 日期对象
   */
  function setCurrentDate(date) {
    currentDate.value = date
  }

  return {
    currentDate,
    recordList,
    loading,
    systemParams,
    taskList,
    otherWorkList,
    fetchTodayRecords,
    fetchRecordsByDate,
    loadSystemParams,
    addRecord,
    editRecord,
    removeRecord,
    setCurrentDate
  }
})

