import request from './request'

export function getCategories() {
  return request.get('/categories')
}

export function createCategory(data) {
  return request.post('/categories', data)
}

export function updateCategory(id, data) {
  return request.put(`/categories/${id}`, data)
}

export function deleteCategory(id) {
  return request.delete(`/categories/${id}`)
}

export function createSubCategory(categoryId, data) {
  return request.post(`/categories/${categoryId}/sub-categories`, data)
}

export function updateSubCategory(id, data) {
  return request.put(`/categories/sub-categories/${id}`, data)
}

export function deleteSubCategory(id) {
  return request.delete(`/categories/sub-categories/${id}`)
}
