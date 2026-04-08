import request from "@/utils/request";

// 获取康复计划列表
export function getRehabilitationPlans(params) {
  return request({
    url: '/rehabilitation/list',
    method: 'get',
    params
  });
}
//根据userId获取康复计划
export function getRehabilitationPlanByUserId(params) {
  return request({
    url: `/rehabilitation/user`,
    method: 'get',
    params
  });
}
// 新增康复计划
export function addRehabilitationPlan(data) {
  return request({
    url: '/rehabilitation/add',
    method: 'post',
    data
  });
}

// 更新康复计划
export function updateRehabilitationPlan(data) {
  return request({
    url: '/rehabilitation/update',
    method: 'put',
    data
  });
}

// 删除康复计划
export function deleteRehabilitationPlan(id) {
  return request({
    url: `/rehabilitation/${id}`,
    method: 'delete'
  });
}

// 获取今日计划
// 获取今日计划（带 userId 参数）
export function getTodayPlans(userId) {
  return request({
    url: `/rehabilitation/today/${userId}`,  // 使用模板字符串传递路径参数
    method: 'get'
  });
}

// 切换完成状态
export function togglePlanCompletion(data) {
  return request({
    url: '/rehabilitation/toggle-completion',
    method: 'post',
    data
  });
}
