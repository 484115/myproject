import request from '@/utils/request'

export function getProgressByUser() {
  return request({
    url: `/rehab-progress/user`,
    method: 'get'
  })
}

export function getProgressById(id) {
  return request({
    url: `/rehab-progress/${id}`,
    method: 'get'
  })
}
export function getProgressByUserId(userId) {
  return request({
    url: `/rehab-progress/user/${userId}`,
    method: 'get'
  })
}
export function addProgress(data) {
  return request({
    url: '/rehab-progress/add',
    method: 'post',
    data
  })
}

export function updateProgress(data) {
  return request({
    url: '/rehab-progress/update',
    method: 'put',
    data
  })
}

export function deleteProgress(id) {
  return request({
    url: `/rehab-progress/delete/${id}`,
    method: 'delete'
  })
}
