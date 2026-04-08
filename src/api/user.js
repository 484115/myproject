import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export function getInfo(token) {
  return request({
    url: '/user/info',
    method: 'get',
    params: { token }
  })
}

export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}
export function getPatientsByDoctorId(doctorId) {
  return request({
    url: `/doctor/patients/${doctorId}`,
    method: 'get'
  })
}
export  function getTrainByDoctorId(doctorId)
{
  return request({
    url: `/doctor/training/${doctorId}`,
    method: 'get'
  })
}
export  function getProcessByDoctorId(doctorId)
{
  return request({
    url: `/doctor/progress/${doctorId}`,
    method: 'get'
  })
}
export  function getUserByDoctorId(doctorId)
{
  return request({
    url: `/doctor/user/${doctorId}`,
    method: 'get'
  })
}



