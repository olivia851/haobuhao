import request from './request'

export function getDimensions() {
  return request.get('/dimensions')
}

export function createDimension(data) {
  return request.post('/dimensions', data)
}

export function updateDimension(id, data) {
  return request.put(`/dimensions/${id}`, data)
}

export function deleteDimension(id) {
  return request.delete(`/dimensions/${id}`)
}
