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

export function createApartment(data) {
  return request({
    url: '/apartment',
    method: 'post',
    data
  })
}

export function updateApartment(data) {
  return request({
    url: '/apartment',
    method: 'put',
    data
  })
}

export function updateApartmentStatus(id, status) {
  return request({
    url: '/apartment/status/' + id,
    method: 'put',
    params: { status }
  })
}

export function deleteApartment(id) {
  return request({
    url: '/apartment/' + id,
    method: 'delete'
  })
}