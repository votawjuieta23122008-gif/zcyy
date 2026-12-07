export function getAnswerStatus(item) {
  if (!item.selectedAnswer) return 'unanswered'
  return item.selectedAnswer === item.answer ? 'correct' : 'wrong'
}

export function getAnalysisCounts(result) {
  const details = result?.details ?? []
  const total = result?.totalCount ?? details.length
  const answered = result?.answeredCount ?? details.filter((item) => item.selectedAnswer).length
  const correct = result?.correctCount ?? details.filter((item) => getAnswerStatus(item) === 'correct').length
  return {
    total,
    correct,
    wrong: Math.max(0, answered - correct),
    unanswered: Math.max(0, total - answered),
  }
}
