import request from '@/utils/request'

export default {
  // Login
  login(data) {
    return request({
      url: '/api/short-link/admin/v1/user/login',
      method: 'post',
      data
    })
  },
  profile(username) {
    return request({
      url: '/api/short-link/admin/v1/user/profile',
      method: 'get',
      params: { username }
    })
  },
  // Register
  register(data) {
    return request({
      url: '/api/short-link/admin/v1/user/register',
      method: 'post',
      data
    })
  },
  // Update User Info
  updateUser(data) {
    return request({
      url: '/api/short-link/admin/v1/user/update',
      method: 'post',
      data
    })
  },
  updatePassword(data) {
    return request({
      url: '/api/short-link/admin/v1/user/password/update',
      method: 'post',
      data
    })
  },
  // Logout
  logout(username, token) {
    return request({
      url: '/api/short-link/admin/v1/user/logout',
      method: 'post',
      params: { username, token }
    })
  }
}
