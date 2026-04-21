import { reactive } from 'vue'

const state = reactive({
  token: localStorage.getItem('token') || '',
  userInfo: (() => {
    try {
      const stored = localStorage.getItem('userInfo')
      return stored && stored !== 'undefined' ? JSON.parse(stored) : null
    } catch (e) {
      console.warn('解析用户信息失败:', e)
      return null
    }
  })(),
  isLoggedIn: !!localStorage.getItem('token')
})

export const useAuthStore = () => {
  const login = (token, userInfo) => {
    state.token = token
    state.userInfo = userInfo
    state.isLoggedIn = true

    localStorage.setItem('token', token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo))
  }

  const logout = () => {
    state.token = ''
    state.userInfo = null
    state.isLoggedIn = false

    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  const getUserInfo = () => {
    return state.userInfo
  }

  const getToken = () => {
    return state.token
  }

  const checkPermission = (permission) => {
    if (!state.userInfo) return false
    if (state.userInfo.permissions && state.userInfo.permissions.includes('*:*:*')) {
      return true
    }
    return state.userInfo.permissions?.includes(permission) || false
  }

  return {
    state,
    login,
    logout,
    getUserInfo,
    getToken,
    checkPermission
  }
}
