import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const user = sessionStorage.getItem('user')
  if (user) {
    const u = JSON.parse(user)
    config.headers['X-User-Id'] = u.userId
    config.headers['X-Username'] = u.username
  }
  return config
})

request.interceptors.response.use(
  response => {
    const data = response.data
    if (data.code && data.code !== 200) {
      return Promise.reject({ response: { data } })
    }
    return data
  },
  error => {
    return Promise.reject(error)
  }
)

export default request
