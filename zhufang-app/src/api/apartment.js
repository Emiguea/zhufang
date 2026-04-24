import request from '../utils/request'

export function getApartmentPage(params) {
  return request({
    url: '/apartment/page',
    method: 'get',
    params
  })
}

export function getApartmentList() {
  return request({
    url: '/apartment/available',
    method: 'get'
  })
}

export function getApartmentDetail(id) {
  return request({
    url: '/apartment/' + id,
    method: 'get'
  })
}