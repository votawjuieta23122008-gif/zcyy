const API_BASE = import.meta.env.VITE_API_BASE || '/api'

export async function api(path, options = {}) {
  const headers = new Headers(options.headers || {})
  if (!(options.body instanceof FormData)) headers.set('Content-Type', 'application/json')
  const token = localStorage.getItem('gongkao_token')
  if (token) headers.set('Authorization', `Bearer ${token}`)
  let response
  try {
    response = await fetch(`${API_BASE}${path}`, { ...options, headers })
  } catch {
    throw new Error('无法连接后端，请确认 Spring Boot 服务已启动')
  }
  const result = await response.json().catch(() => ({}))
  if (response.status === 401 && !['/auth/login', '/auth/register'].includes(path)) {
    clearSession()
    window.dispatchEvent(new Event('gongkao:session-expired'))
  }
  if (!response.ok || result.code !== 0) throw new Error(result.message || `请求失败（${response.status}）`)
  return result.data
}

export function saveSession(token, user) {
  localStorage.setItem('gongkao_token', token)
  localStorage.setItem('gongkao_user', JSON.stringify(user))
}

export function clearSession() {
  localStorage.removeItem('gongkao_token')
  localStorage.removeItem('gongkao_user')
}
