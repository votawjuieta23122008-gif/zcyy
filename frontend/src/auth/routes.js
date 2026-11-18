const pageByPath = Object.freeze({
  '/dashboard': '备考总览',
  '/practice': '题库练习',
  '/plans': '备考计划',
  '/reports': '学习报告',
  '/papers': '真题试卷',
  '/resources': '资料课程',
  '/community': '答疑交流',
  '/profile': '个人中心',
  '/settings': '个人设置',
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

export function pageRoute(page) {
  return pathByPage[page] || '/dashboard'
}

export function getRoleDestination(pathname, role) {
  const home = role === 'ADMIN' ? '/admin/dashboard' : '/dashboard'
  const destination = getAuthenticatedDestination(pathname)
  if (role === 'ADMIN' && destination.path.startsWith('/admin/')) return destination
  if (role === 'STUDENT' && !destination.path.startsWith('/admin/')) return destination
  return getAuthenticatedDestination(home)
}

export function getGuestDestination(pathname) {
  if (pathname === '/login' || pathname === '/register' || pathname === '/forgot-password') return pathname
  if (pathname !== '/dashboard' && Object.hasOwn(pageByPath, pathname)) {
    return `/login?redirect=${encodeURIComponent(pathname)}`
  }
  return '/login'
}

export function getAuthenticatedDestination(pathname) {
  const path = Object.hasOwn(pageByPath, pathname) ? pathname : '/dashboard'
  return { path, page: pageByPath[path] }
}

export function getPostAuthDestination(search) {
  const requested = new URLSearchParams(search).get('redirect')
  return requested && Object.hasOwn(pageByPath, requested) ? requested : '/dashboard'
}
