import test from 'node:test'
import assert from 'node:assert/strict'
import { getAnalysisCounts, getAnswerStatus } from '../src/practice/paper-analysis.js'

test('解析区分答错和未作答，并保留原始成绩统计', () => {
  const wrong = { selectedAnswer: 'B', answer: 'A' }
  const correct = { selectedAnswer: 'C', answer: 'C' }
  const unanswered = { answer: 'D' }
  assert.equal(getAnswerStatus(wrong), 'wrong')
  assert.equal(getAnswerStatus(correct), 'correct')
  assert.equal(getAnswerStatus(unanswered), 'unanswered')
  assert.deepEqual(getAnalysisCounts({ totalCount: 3, correctCount: 1, details: [wrong, correct, unanswered] }), {
    total: 3, correct: 1, wrong: 1, unanswered: 1
  })
})
