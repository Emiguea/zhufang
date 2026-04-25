import request from '../utils/request'

export function getAttributeList() {
  return request({
    url: '/attribute/list',
    method: 'get'
  })
}

export function getAttributeByType(attrType) {
  return request({
    url: '/attribute/byType/' + attrType,
    method: 'get'
  })
}

export function createAttribute(data) {
  return request({
    url: '/attribute',
    method: 'post',
    data
  })
}

export function updateAttribute(data) {
  return request({
    url: '/attribute',
    method: 'put',
    data
  })
}

export function deleteAttribute(id) {
  return request({
    url: '/attribute/' + id,
    method: 'delete'
  })
}