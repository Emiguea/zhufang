import request from '../utils/request'

export function getAppointmentPage(params) {
  return request({
    url: '/appointment/page',
    method: 'get',
    params
  })
}

export function getAppointmentDetail(id) {
  return request({
    url: '/appointment/' + id,
    method: 'get'
  })
}

export function confirmAppointment(id) {
  return request({
    url: '/appointment/confirm/' + id,
    method: 'put'
  })
}

export function completeAppointment(id) {
  return request({
    url: '/appointment/complete/' + id,
    method: 'put'
  })
}

export function cancelAppointment(id, reason) {
  return request({
    url: '/appointment/cancel/' + id,
    method: 'put',
    params: { reason }
  })
}