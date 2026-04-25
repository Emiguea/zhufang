import request from '../utils/request'

export function getMyFavorites() {
  return request({
    url: '/favorite/my',
    method: 'get'
  })
}

export function toggleFavorite(roomId, apartmentId) {
  return request({
    url: '/favorite/toggle',
    method: 'post',
    params: { roomId, apartmentId }
  })
}

export function checkFavorite(roomId) {
  return request({
    url: '/favorite/check',
    method: 'get',
    params: { roomId }
  })
}

export function removeFavorite(id) {
  return request({
    url: '/favorite/' + id,
    method: 'delete'
  })
}