const BASE_URL = 'http://localhost:8080/api'

const request = (options) => {
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': uni.getStorageSync('token') || ''
      },
      success: (res) => {
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data)
          } else {
            uni.showToast({
              title: res.data.msg || '请求失败',
              icon: 'none'
            })
            reject(res.data)
          }
        } else {
          uni.showToast({ title: '网络错误', icon: 'none' })
          reject(res)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络连接失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

export const authApi = {
  login: (data) => request({ url: '/auth/login', method: 'POST', data }),
  getCaptcha: () => request({ url: '/auth/captcha', method: 'GET' })
}

export const dashboardApi = {
  getStats: () => request({ url: '/dashboard/stats', method: 'GET' })
}

export const studentApi = {
  getList: (params) => request({ url: '/students/list', method: 'GET', data: params }),
  getDetail: (id) => request({ url: `/students/${id}`, method: 'GET' }),
  add: (data) => request({ url: '/students', method: 'POST', data }),
  update: (data) => request({ url: '/students', method: 'PUT', data }),
  delete: (id) => request({ url: `/students/${id}`, method: 'DELETE' })
}

export const messageApi = {
  getList: (params) => request({ url: '/messages/list', method: 'GET', data: params }),
  markAsRead: (messageId) => request({ url: '/messages/read', method: 'POST', data: { messageId } }),
  markAllAsRead: () => request({ url: '/messages/read-all', method: 'POST' })
}

export const momentApi = {
  getList: (params) => request({ url: '/moments/list', method: 'GET', data: params }),
  like: (momentId, isLiked) => request({ url: `/moments/${momentId}/like`, method: 'POST', data: { isLiked } }),
  delete: (id) => request({ url: `/moments/${id}`, method: 'DELETE' })
}

export default request
