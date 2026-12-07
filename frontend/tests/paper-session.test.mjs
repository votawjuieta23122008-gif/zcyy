import test from 'node:test'
import assert from 'node:assert/strict'
import { getPaperQuestionIndex, groupPaperQuestionsByModule, getModuleEntryIndex } from '../src/practice/paper-session.js'

const questions = [{ id: 10 }, { id: 20 }, { id: 30 }]

test('跳题作答后恢复到第一道未提交题', () => {
  assert.equal(getPaperQuestionIndex(questions, { 20: 'B', 30: 'D' }), 0)
  assert.equal(getPaperQuestionIndex(questions, { 10: 'A', 30: 'D' }), 1)
})

test('重新打开同一试卷时保留当前题，全部作答后仍可回看', () => {
  const answers = { 10: 'A', 20: 'B', 30: 'D' }
  assert.equal(getPaperQuestionIndex(questions, answers, 20), 1)
  assert.equal(getPaperQuestionIndex(questions, answers), 0)
  assert.equal(getPaperQuestionIndex([], answers), 0)
})

test('试卷按题型的首次出现顺序分组，保留原卷题号', () => {
  const paper = [
    { id: 10, type: '言语理解' },
    { id: 20, type: '数量关系' },
    { id: 30, type: '言语理解' },
    { id: 40, type: '判断推理' },
    { id: 50, type: '资料分析' },
    { id: 60 }
  ]
  assert.deepEqual(groupPaperQuestionsByModule(paper), [
    { name: '言语理解', indexes: [0, 2] },
    { name: '数量关系', indexes: [1] },
    { name: '判断推理', indexes: [3] },
    { name: '资料分析', indexes: [4] },
    { name: '未分类', indexes: [5] }
  ])
})

test('切换模块时找本模块首个未答题，已答完的模块从首题回看', () => {
  const module = { name: '言语理解', indexes: [0, 2] }
  assert.equal(getModuleEntryIndex(module, questions, { 10: 'B' }), 2)
  assert.equal(getModuleEntryIndex(module, questions, { 10: 'B', 30: 'C' }), 0)
})
