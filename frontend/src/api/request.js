import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      console.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
  },
  error => {
    console.error('网络错误:', error)
    return Promise.reject(error)
  }
)

export const authApi = {
  login: data => request.post('/auth/login', data),
  register: data => request.post('/auth/register', data),
  getCaptcha: () => request.get('/auth/captcha')
}

export const dashboardApi = {
  getStats: () => request.get('/dashboard/stats')
}

export const studentApi = {
  getList: params => request.get('/students/list', { params }),
  getDetail: id => request.get(`/students/${id}`),
  add: data => request.post('/students', data),
  update: data => request.put('/students', data),
  delete: id => request.delete(`/students/${id}`)
}

export const messageApi = {
  getList: params => request.get('/messages/list', { params }),
  markAsRead: messageId => request.post('/messages/read', { messageId }),
  markAllAsRead: () => request.post('/messages/read-all')
}

export const momentApi = {
  getList: params => request.get('/moments/list', { params }),
  like: (momentId, isLiked) => request.post(`/moments/${momentId}/like`, { isLiked }),
  delete: id => request.delete(`/moments/${id}`)
}

export default request
