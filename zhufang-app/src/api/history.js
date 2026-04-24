import request from '../utils/request'

export function getMyHistory() {
  return request({
    url: '/history/my',
    method: 'get'
  })
}

export function addHistory(roomId, apartmentId) {
  return request({
    url: '/history',
    method: 'post',
    params: { roomId, apartmentId }
  })
}

export function clearHistory() {
  return request({
    url: '/history/clear',
    method: 'delete'
  })
}