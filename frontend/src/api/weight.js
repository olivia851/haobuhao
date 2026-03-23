import request from './request'

export function getWeights() {
  return request.get('/weights')
}

export function updateWeights(data) {
  return request.put('/weights', data)
}

export function getWeightHistory(params) {
  return request.get('/weights/history', { params })
}
