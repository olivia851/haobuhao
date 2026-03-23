import request from './request'

export function getSystems() {
  return request.get('/systems')
}
