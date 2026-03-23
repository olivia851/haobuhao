import request from './request'

export function getPeriods() {
  return request.get('/periods')
}
