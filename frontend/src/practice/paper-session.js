export function getPaperQuestionIndex(questions, answers, currentQuestionId) {
  const current = questions.findIndex((question) => question.id === currentQuestionId)
  if (current >= 0) return current
  return Math.max(0, questions.findIndex((question) => !answers[question.id]))
}

export function groupPaperQuestionsByModule(questions) {
  const groups = new Map()
  questions.forEach((question, index) => {
    const name = question.type?.trim() || '未分类'
    if (!groups.has(name)) groups.set(name, { name, indexes: [] })
    groups.get(name).indexes.push(index)
  })
  return [...groups.values()]
}

export function getModuleEntryIndex(module, questions, answers) {
  return module.indexes.find((index) => !answers[questions[index].id]) ?? module.indexes[0]
}
