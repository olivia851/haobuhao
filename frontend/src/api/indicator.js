import request from './request'

export function getIndicators(params) {
  return request.get('/indicators', { params })
}

export function getIndicatorData(params) {
  return request.get('/indicator-data', { params })
}

export function saveIndicatorData(data) {
  return request.post('/indicator-data', data)
}
