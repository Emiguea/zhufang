import request from '../utils/request'

export function getMyContracts() {
  return request({
    url: '/lease/my',
    method: 'get'
  })
}

export function getContractDetail(id) {
  return request({
    url: '/lease/' + id,
    method: 'get'
  })
}

export function createContract(data) {
  return request({
    url: '/lease',
    method: 'post',
    data
  })
}

export function renewContract(id, data) {
  return request({
    url: '/lease/renew/' + id,
    method: 'post',
    data
  })
}

export function applyTermination(id) {
  return request({
    url: '/lease/terminate/apply/' + id,
    method: 'put'
  })
}