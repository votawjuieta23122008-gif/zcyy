import test from 'node:test'
import assert from 'node:assert/strict'
import {
  getGuestDestination,
  getAuthenticatedDestination,
  getRoleDestination,
  getPostAuthDestination,
  getAnalysisSessionId,
  paperAnalysisPath,
  pageRoute,
} from '../src/auth/routes.js'

test('未登录访问业务网址时跳转登录并保留目标页', () => {
  assert.equal(getGuestDestination('/'), '/login')
  assert.equal(getGuestDestination('/practice'), '/login?redirect=%2Fpractice')
  assert.equal(getGuestDestination('/login'), '/login')
  assert.equal(getGuestDestination('/register'), '/register')
  assert.equal(getGuestDestination('/forgot-password'), '/forgot-password')
})

test('认证后登录页和未知网址回到备考总览', () => {
  assert.deepEqual(getAuthenticatedDestination('/login'), { path: '/dashboard', page: '备考总览' })
  assert.deepEqual(getAuthenticatedDestination('/not-found'), { path: '/dashboard', page: '备考总览' })
  assert.deepEqual(getAuthenticatedDestination('/practice'), { path: '/practice', page: '题库练习' })
})

test('登录后只返回受支持的本站页面', () => {
  assert.equal(getPostAuthDestination('?redirect=%2Fpractice'), '/practice')
  assert.equal(getPostAuthDestination('?redirect=https%3A%2F%2Fexample.com'), '/dashboard')
  assert.equal(getPostAuthDestination('?redirect=%2Fnot-found'), '/dashboard')
  assert.equal(pageRoute('个人中心'), '/profile')
  assert.equal(pageRoute('用户学情'), '/admin/students')
})

test('旧个人设置网址转到用户端个人中心', () => {
  assert.equal(getGuestDestination('/settings'), '/login?redirect=%2Fprofile')
  assert.equal(getPostAuthDestination('?redirect=%2Fsettings'), '/profile')
  assert.deepEqual(getRoleDestination('/settings', 'STUDENT'), { path: '/profile', page: '个人中心' })
  assert.deepEqual(getRoleDestination('/settings', 'ADMIN'), { path: '/admin/dashboard', page: '管理总览' })
})

test('用户端和管理员端只能进入各自页面，旧教师入口失效', () => {
  assert.deepEqual(getRoleDestination('/admin/questions', 'STUDENT'), { path: '/dashboard', page: '备考总览' })
  assert.deepEqual(getRoleDestination('/practice', 'ADMIN'), { path: '/admin/dashboard', page: '管理总览' })
  assert.deepEqual(getRoleDestination('/admin/questions', 'ADMIN'), { path: '/admin/questions', page: '题库管理' })
  assert.deepEqual(getRoleDestination('/teacher/dashboard', 'ADMIN'), { path: '/admin/dashboard', page: '管理总览' })
  assert.deepEqual(getRoleDestination('/profile', 'ADMIN'), { path: '/admin/dashboard', page: '管理总览' })
  assert.deepEqual(getRoleDestination('/admin/account', 'ADMIN'), { path: '/admin/account', page: '账号设置' })
  assert.deepEqual(getRoleDestination('/admin/account', 'STUDENT'), { path: '/dashboard', page: '备考总览' })
  assert.deepEqual(getRoleDestination('/admin/reports', 'ADMIN'), { path: '/admin/dashboard', page: '管理总览' })
})

test('用户在考试期间的站内访问统一回到试卷，交卷后恢复正常路由', () => {
  const exam = { examInProgress: true }
  for (const path of ['/dashboard', '/papers', '/reports', '/profile', '/admin/dashboard']) {
    assert.deepEqual(getRoleDestination(path, 'STUDENT', exam), { path: '/practice', page: '题库练习' })
  }
  assert.deepEqual(getRoleDestination('/reports', 'STUDENT', { examInProgress: false }), { path: '/reports', page: '学习报告' })
  assert.deepEqual(getRoleDestination('/admin/dashboard', 'ADMIN', exam), { path: '/admin/dashboard', page: '管理总览' })
})

test('逐题解析可通过场次链接恢复，并受考试和角色路由限制', () => {
  const path = paperAnalysisPath(135)
  assert.equal(path, '/reports/analysis?session=135')
  assert.equal(getAnalysisSessionId('?session=135'), '135')
  assert.equal(getAnalysisSessionId('?session=../135'), null)
  const login = getGuestDestination('/reports/analysis', '?session=135')
  assert.equal(getPostAuthDestination(login.slice('/login'.length)), path)
  assert.deepEqual(getRoleDestination('/reports/analysis', 'STUDENT'), { path: '/reports/analysis', page: '逐题解析' })
  assert.deepEqual(getRoleDestination('/reports/analysis', 'STUDENT', { examInProgress: true }), { path: '/practice', page: '题库练习' })
  assert.deepEqual(getRoleDestination('/reports/analysis', 'ADMIN'), { path: '/admin/dashboard', page: '管理总览' })
})
