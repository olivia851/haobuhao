import request from './request'

export function getRadarData(params) {
  return request.get('/scores/radar', { params })
}

export function getScoreDetail(params) {
  return request.get('/scores/detail', { params })
}

export function exportScores(params) {
  const query = new URLSearchParams(params).toString()
  window.open('/api/scores/export?' + query, '_blank')
}
