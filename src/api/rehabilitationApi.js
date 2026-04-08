import request from '@/utils/request'

export default {
  getTrainingList(pageNo, pageSize, userId) {
    return request({
      url: '/rehabilitation/trainings',
      method: 'get',
      params: {
        pageNo,
        pageSize,
        userId
      }
    })
  },

  getTrainingDetail(id) {
    return request({
      url: `/rehabilitation/trainings/${id}`,
      method: 'get'
    })
  },

  createTraining(training) {
    return request({
      url: '/rehabilitation/trainings',
      method: 'post',
      data: training
    })
  },

  updateTraining(id, training) {
    return request({
      url: `/rehabilitation/trainings/${id}`,
      method: 'put',
      data: training
    })
  },

  deleteTraining(id) {
    return request({
      url: `/rehabilitation/trainings/${id}`,
      method: 'delete'
    })
  },
  // 获取用户训练列表
  getUserTrainingList(pageNo, pageSize, userId) {
    return request({
      url: '/rehabilitation/user-trainings',
      method: 'get',
      params: {
        pageNo,
        pageSize,
        userId
      }
    })
  },

// 完成训练
  completeTraining(trainingId) {
    return request({
      url: `/rehabilitation/trainings/${trainingId}/complete`,
      method: 'put'
    })
  }
}
