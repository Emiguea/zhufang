import request from '../utils/request'

export function getRoomPage(params) {
  return request({
    url: '/room/page',
    method: 'get',
    params
  })
}

export function getRoomList(apartmentId) {
  return request({
    url: '/room/byApartment/' + apartmentId,
    method: 'get'
  })
}

export function getRoomDetail(id) {
  return request({
    url: '/room/' + id,
    method: 'get'
  })
}

export function getAvailableRooms() {
  return request({
    url: '/room/available',
    method: 'get'
  })
}