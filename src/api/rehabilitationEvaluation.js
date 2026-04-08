import request from '@/utils/request'

/**
 * 新增康复评估
 * @param {Object} data 康复评估数据
 */
export function addRehabilitationEvaluation(data) {
  return request({
    url: '/rehabilitationEvaluation/addEvaluation',
    method: 'post',
    data
  })
}

/**
 * 修改康复评估
 * @param {Object} data 康复评估数据
 */
export function updateRehabilitationEvaluation(data) {
  return request({
    url: '/rehabilitationEvaluation/updateEvaluation',
    method: 'put',
    data
  })
}

/**
 * 根据ID获取康复评估
 * @param {Number} id 康复评估ID
 */
export function getRehabilitationEvaluationById(id) {
  return request({
    url: `/rehabilitationEvaluation/getEvaluationById/${id}`,
    method: 'get'
  })
}

/**
 * 获取用户的康复评估列表
 * @param {Number} userId 用户ID
 */
export function getRehabilitationEvaluationsByUser(userId) {
  return request({
    url: `/rehabilitationEvaluation/getEvaluationsByUser/${userId}`,
    method: 'get'
  })
}

/**
 * 分页获取康复评估列表
 * @param {Object} params 查询参数 (包含 userId, pageNo, pageSize 等)
 */
export function getRehabilitationEvaluationList(params) {
  return request({
    url: '/rehabilitationEvaluation/getEvaluationList',
    method: 'get',
    params
  })
}

/**
 * 根据ID删除康复评估
 * @param {Number} id 康复评估ID
 */
export function deleteRehabilitationEvaluationById(id) {
  return request({
    url: `/rehabilitationEvaluation/deleteEvaluationById/${id}`,
    method: 'delete'
  })
}
