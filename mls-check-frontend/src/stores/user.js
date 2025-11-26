/**
 * 用户状态管理
 * 使用 Pinia 管理用户登录状态
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref(null)
  
  // 初始化：从本地存储恢复用户信息
  const storedInfo = localStorage.getItem('userInfo')
  if (storedInfo) {
    try {
      userInfo.value = JSON.parse(storedInfo)
    } catch (e) {
      localStorage.removeItem('userInfo')
    }
  }

  // 计算属性：是否已登录
  const isLoggedIn = computed(() => !!userInfo.value)

  // 计算属性：员工ID
  const employeeId = computed(() => userInfo.value?.employeeId)

  // 计算属性：员工姓名
  const employeeName = computed(() => userInfo.value?.name)

  // 计算属性：用户角色
  const role = computed(() => userInfo.value?.role)

  /**
   * 用户登录
   * @param {Object} credentials - 登录凭证
   * @param {string} credentials.loginAccount - 登录账号
   * @param {string} credentials.password - 密码
   */
  async function login(credentials) {
    const res = await loginApi(credentials)
    userInfo.value = res.data
    // 保存到本地存储
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    return res
  }

  /**
   * 退出登录
   */
  async function logout() {
    try {
      await logoutApi()
    } catch (e) {
      // 忽略退出登录的错误
    }
    // 清除用户信息
    userInfo.value = null
    localStorage.removeItem('userInfo')
    // 跳转到登录页
    router.push('/login')
  }

  /**
   * 设置用户信息
   * @param {Object} info - 用户信息
   */
  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  return {
    userInfo,
    isLoggedIn,
    employeeId,
    employeeName,
    role,
    login,
    logout,
    setUserInfo
  }
})

