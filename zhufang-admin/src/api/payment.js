import request from '../utils/request'

export function getPaymentPage(params) {
  return request({
    url: '/payment/page',
    method: 'get',
    params
  })
}

export function getPaymentsByContract(contractId) {
  return request({
    url: '/payment/byContract/' + contractId,
    method: 'get'
  })
}

export function payRent(id, paymentMethod) {
  return request({
    url: '/payment/pay/' + id,
    method: 'put',
    params: { paymentMethod }
  })
}