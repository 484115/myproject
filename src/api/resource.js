// src/api/resource.js
import request from '@/utils/request'

// 获取资源列表
export function getResourceList() {
  return request({
    url: '/resource/list',
    method: 'get'
  })
}

// 新增资源 (通常是一个包含图片信息的对象)
export function addResource(data) {
  return request({
    url: '/resource/add',
    method: 'post',
    data
  })
}

// 删除资源 (根据 ID)
export function deleteResource(id) {
  return request({
    url: `/resource/delete/${id}`,
    method: 'delete'
  })
}