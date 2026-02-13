import request from '@/utils/request'

const apiBase = (import.meta.env.VITE_API_PATH ?? '/api/short-link/v1').replace(/\/$/, '')

export const userApi = {
  login(data) {
    return request({
      url: `${apiBase}/user/login`,
      method: 'post',
      data
    })
  },
  profile(username) {
    return request({
      url: `${apiBase}/user/profile`,
      method: 'get',
      params: { username }
    })
  },
  register(data) {
    return request({
      url: `${apiBase}/user/register`,
      method: 'post',
      data
    })
  },
  updateUser(data) {
    return request({
      url: `${apiBase}/user/update`,
      method: 'post',
      data
    })
  },
  updatePassword(data) {
    return request({
      url: `${apiBase}/user/password/update`,
      method: 'post',
      data
    })
  },
  logout(username, token) {
    return request({
      url: `${apiBase}/user/logout`,
      method: 'post',
      params: { username, token }
    })
  }
}

export const linkApi = {
  createShortLink(data) {
    return request({
      url: `${apiBase}/url/create`,
      method: 'post',
      data
    })
  },
  updateShortLink(data) {
    return request({
      url: `${apiBase}/url/update`,
      method: 'post',
      data
    })
  },
  deleteShortLink(fullShortUrl) {
    return request({
      url: `${apiBase}/url/delete`,
      method: 'get',
      params: { fullShortUrl }
    })
  },
  getShortLinkPage(params) {
    return request({
      url: `${apiBase}/url/list`,
      method: 'get',
      params
    })
  },
  getTitleByUrl(url) {
    return request({
      url: `${apiBase}/title`,
      method: 'get',
      params: { url }
    })
  },
  getDashboardStats(params) {
    return request({
      url: `${apiBase}/stats/dashboard`,
      method: 'get',
      params
    })
  },
  getTodayCharts(params) {
    return request({
      url: `${apiBase}/stats/charts/today`,
      method: 'get',
      params
    })
  }
}

export default {
  userApi,
  linkApi
}
