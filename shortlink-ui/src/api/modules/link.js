import request from '@/utils/request'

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
  }
}
