import request from './request'

export function getRadarData(params) {
  return request.get('/scores/radar', { params })
}

export function getScoreDetail(params) {
  return request.get('/scores/detail', { params })
}

export function exportScores(params) {
  // 使用隐藏的iframe方式下载，避免页面闪烁
  const query = new URLSearchParams(params).toString()
  const url = '/api/scores/export?' + query
  
  // 创建隐藏的iframe
  const iframe = document.createElement('iframe')
  iframe.style.display = 'none'
  iframe.src = url
  document.body.appendChild(iframe)
  
  // 一段时间后移除iframe
  setTimeout(() => {
    document.body.removeChild(iframe)
  }, 1000)
}

export function getComparison(params) {
  return request.get('/scores/comparison', { params })
}
