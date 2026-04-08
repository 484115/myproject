import request from '@/utils/request'

export function getFamilyMembers(params) {
  return request({
    url: '/family/members',
    method: 'get',
    params
  })
}

export function getFamilyAddress() {
  return request({
    url: '/family/address',
    method: 'get'
  })
}

export function addFamilyMember(data) {
  return request({
    url: '/family/member',
    method: 'post',
    data
  })
}

export function updateFamilyAddress(data) {
  return request({
    url: '/family/address',
    method: 'put',
    data
  })
}

export function deleteFamilyMember(memberId) {
  return request({
    url: `/family/member/${memberId}`,
    method: 'delete'
  })
}
export function updateFamilyMember(data) {
  return request({
    url: '/family/member',
    method: 'put',
    data
  })
}
