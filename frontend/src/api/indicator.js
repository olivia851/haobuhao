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

export function downloadTemplate() {
  window.open('/api/indicator-data/template', '_blank')
}

export function importIndicatorData(systemId, periodId, file) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('systemId', systemId)
  formData.append('periodId', periodId)
  return request.post('/indicator-data/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function exportIndicatorData(params) {
  const query = new URLSearchParams(params).toString()
  window.open('/api/indicator-data/export?' + query, '_blank')
}
