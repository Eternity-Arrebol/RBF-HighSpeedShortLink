import request from '@/utils/request'

const publicBase = import.meta.env.VITE_API_PATH_PUBLIC ?? '/api/short-link'

export default {
  // Create Short Link
  createShortLink(data) {
    return request({
      url: '/v1/url/create',
      method: 'post',
      data
    })
  },
  // Update Short Link
  updateShortLink(data) {
    return request({
      url: '/v1/url/update',
      method: 'post',
      data
    })
  },
  // Delete Short Link
  deleteShortLink(fullShortUrl) {
    return request({
      url: '/v1/url/delete',
      method: 'get',
      params: { fullShortUrl }
    })
  },
  // List Short Links
  getShortLinkPage(params) {
    return request({
      url: '/v1/url/list',
      method: 'get',
      params
    })
  },
  // Get Title by URL
  getTitleByUrl(url) {
    return request({
      url: `${publicBase}/v1/title`,
      method: 'get',
      params: { url }
    })
  },
  getDashboardStats(params) {
    return request({
      url: '/v1/stats/dashboard',
      method: 'get',
      params
    })
  },
  getTodayCharts(params) {
    return request({
      url: '/v1/stats/charts/today',
      method: 'get',
      params
    })
  }
}
