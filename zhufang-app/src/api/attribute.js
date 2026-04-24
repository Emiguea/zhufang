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