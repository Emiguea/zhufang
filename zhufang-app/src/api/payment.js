import request from '../utils/request'

export function getMyPayments() {
  return request({
    url: '/payment/my',
    method: 'get'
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