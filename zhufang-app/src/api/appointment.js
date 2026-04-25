import request from '../utils/request'

export function getMyAppointments() {
  return request({
    url: '/appointment/my',
    method: 'get'
  })
}

export function createAppointment(data) {
  return request({
    url: '/appointment',
    method: 'post',
    data
  })
}

export function getAppointmentDetail(id) {
  return request({
    url: '/appointment/' + id,
    method: 'get'
  })
}

export function cancelAppointment(id, reason) {
  return request({
    url: '/appointment/cancel/' + id,
    method: 'put',
    params: { reason }
  })
}