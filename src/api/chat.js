import request from '@/utils/request'

export default {
  getChatHistory(params) {
    return request({
      url: '/api/chat/history',
      method: 'get',
      params
    })
  },

  sendMessage(data) {
    return request({
      url: '/api/chat/send',
      method: 'post',
      data
    })
  }
}
