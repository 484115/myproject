import request from '@/utils/request'

// 获取板块列表
export function getCategories(params) {
  return request({
    url: '/forum/categories',
    method: 'get',
    params
  })
}

// 获取最新帖子
export function getLatestTopics(params) {
  return request({
    url: '/forum/topics',
    method: 'get',
    params
  })
}

// 获取板块下的帖子
export function getTopicsByCategory(categoryId, params) {
  return request({
    url: `/forum/categories/${categoryId}/topics`,
    method: 'get',
    params
  })
}

// 获取帖子详情
export function getTopicDetail(id) {
  return request({
    url: `/forum/topics/${id}`,
    method: 'get'
  })
}

// 创建帖子
export function createTopic(data) {
  return request({
    url: '/forum/topics',
    method: 'post',
    data
  })
}

// 获取帖子回复
export function getRepliesByTopic(topicId, params) {
  return request({
    url: `/forum/topics/${topicId}/replies`,
    method: 'get',
    params
  })
}

// 创建回复
export function createReply(topicId, data) {
  return request({
    url: `/forum/topics/${topicId}/replies`,
    method: 'post',
    data
  })
}
//我的帖子
// export function getMyTopics(params) {
//   return request({
//     url: '/forum/mytopics',
//     method: 'get',
//     params
//   })
// }
export function getMyTopics(params) {
  return request({
    url: '/forum/mytopics',
    method: 'get',
    params
  })
}
//删除帖子
export function deleteTopics(id) {
  return request({
    url: `/forum/topics/${id}`,
    method: 'delete'
  })
}
