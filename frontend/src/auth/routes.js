const pageByPath = Object.freeze({
  '/dashboard': '备考总览',
  '/practice': '题库练习',
  '/plans': '备考计划',
  '/reports': '学习报告',
  '/reports/analysis': '逐题解析',
  '/papers': '真题试卷',
  '/resources': '资料课程',
  '/community': '答疑交流',
  '/profile': '个人中心',
  '/admin/dashboard': '管理总览',
  '/admin/users': '用户管理',
  '/admin/review': '内容审核',
  '/admin/questions': '题库管理',
  '/admin/resources': '资料管理',
  '/admin/notices': '通知管理',
  '/admin/students': '用户学情',
  '/admin/account': '账号设置',
})

const pathByPage = Object.fromEntries(
  Object.entries(pageByPath).map(([path, page]) => [page, path]),
)

function resolvePagePath(pathname) {
  if (pathname === '/settings') return '/profile'
  return Object.hasOwn(pageByPath, pathname) ? pathname : undefined
}

export function pageRoute(page) {
  return pathByPage[page] || '/dashboard'
}

export function getRoleDestination(pathname, role, { examInProgress = false } = {}) {
  if (role === 'STUDENT' && examInProgress) return getAuthenticatedDestination('/practice')
  const home = role === 'ADMIN' ? '/admin/dashboard' : '/dashboard'
  const destination = getAuthenticatedDestination(pathname)
  if (role === 'ADMIN' && destination.path.startsWith('/admin/')) return destination
  if (role === 'STUDENT' && !destination.path.startsWith('/admin/')) return destination
  return getAuthenticatedDestination(home)
}

export function getAnalysisSessionId(search) {
  const sessionId = new URLSearchParams(search).get('session')
  return /^[1-9]\d{0,18}$/.test(sessionId ?? '') ? sessionId : null
}

export function paperAnalysisPath(sessionId) {
  const search = new URLSearchParams({ session: sessionId })
  return getAnalysisSessionId(search) ? `/reports/analysis?${search}` : '/reports'
}

export function getGuestDestination(pathname, search) {
  if (pathname === '/login' || pathname === '/register' || pathname === '/forgot-password') return pathname
  const path = pathname === '/reports/analysis'
    ? paperAnalysisPath(getAnalysisSessionId(search))
    : resolvePagePath(pathname)
  if (path && path !== '/dashboard') {
    return `/login?redirect=${encodeURIComponent(path)}`
  }
  return '/login'
}

export function getAuthenticatedDestination(pathname) {
  const path = resolvePagePath(pathname) ?? '/dashboard'
  return { path, page: pageByPath[path] }
}

export function getPostAuthDestination(search) {
  const requested = new URLSearchParams(search).get('redirect')
  const [path, query] = (requested ?? '').split('?')
  if (path === '/reports/analysis') return paperAnalysisPath(getAnalysisSessionId(query))
  return resolvePagePath(requested) ?? '/dashboard'
}
