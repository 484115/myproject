import request from '@/utils/request'

/**
 * 获取疾病列表
 * 对应菜单: /sys/disease
 */
export function getDiseaseList() {
  return request({
    url: '/sys/disease/list',
    method: 'get'
  })
}

/**
 * 新增疾病
 */
export function addDisease(data) {
  return request({
    url: '/sys/disease/add',
    method: 'post',
    data
  })
}

/**
 * 更新疾病
 */
export function updateDisease(data) {
  return request({
    url: '/sys/disease/update',
    method: 'put',
    data
  })
}

/**
 * 删除疾病
 */
export function deleteDisease(id) {
  return request({
    url: `/sys/disease/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 获取疾病详情
 */
export function getDiseaseDetail(id) {
  return request({
    url: `/sys/disease/detail/${id}`,
    method: 'get'
  })
}

/**
 * 搜索疾病
 * 对应菜单: /sys/diseaseReport
 */
export function searchDiseases(params) {
  return request({
    url: '/sys/disease/search',
    method: 'get',
    params: {
      keyword: params.keyword,
      page: params.page,
      size: params.size
    }
  })
}
