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

export function createRoom(data) {
  return request({
    url: '/room',
    method: 'post',
    data
  })
}

export function updateRoom(data) {
  return request({
    url: '/room',
    method: 'put',
    data
  })
}

export function updateRoomStatus(id, status) {
  return request({
    url: '/room/status/' + id,
    method: 'put',
    params: { status }
  })
}

export function deleteRoom(id) {
  return request({
    url: '/room/' + id,
    method: 'delete'
  })
}