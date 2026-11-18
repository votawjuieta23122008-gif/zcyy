import test from 'node:test'
import assert from 'node:assert/strict'
import {
  getGuestDestination,
  getAuthenticatedDestination,
  getRoleDestination,
  getPostAuthDestination,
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
