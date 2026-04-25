import request from '../utils/request'

export function getContractPage(params) {
  return request({
    url: '/lease/page',
    method: 'get',
    params
  })
}

export function getContractDetail(id) {
  return request({
    url: '/lease/' + id,
    method: 'get'
  })
}

export function generateContractNo() {
  return request({
    url: '/lease/generateNo',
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

export function approveContract(id, auditRemark) {
  return request({
    url: '/lease/approve/' + id,
    method: 'put',
    params: { auditRemark }
  })
}

export function rejectContract(id, auditRemark) {
  return request({
    url: '/lease/reject/' + id,
    method: 'put',
    params: { auditRemark }
  })
}

export function approveTermination(id, auditRemark) {
  return request({
    url: '/lease/terminate/approve/' + id,
    method: 'put',
    params: { auditRemark }
  })
}

export function completeContract(id) {
  return request({
    url: '/lease/complete/' + id,
    method: 'put'
  })
}