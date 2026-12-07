<script setup>
import { computed, ref, watch } from 'vue'
import { api } from '../api/client'
import { getAnalysisCounts, getAnswerStatus } from '../practice/paper-analysis'
import { groupPaperQuestionsByModule } from '../practice/paper-session'
import QuestionContent from './QuestionContent.vue'

const props = defineProps({ sessionId: String })
defineEmits(['back'])

const result = ref(null)
const loading = ref(false)
const error = ref('')
const retry = ref(0)
const filter = ref('all')
const currentIndex = ref(-1)
const chooserOpen = ref(false)
const optionLabels = ['A', 'B', 'C', 'D']
const statusLabels = { correct: '答对', wrong: '答错', unanswered: '未作答' }

const questions = computed(() => (result.value?.details ?? []).map((item, index) => ({
  ...item,
  type: item.categoryName?.trim() || '未分类',
  questionNumber: item.questionNumber ?? index + 1,
  status: getAnswerStatus(item),
})))
const counts = computed(() => getAnalysisCounts(result.value))
const filters = computed(() => [
  { value: 'all', label: '全部', count: counts.value.total },
  { value: 'wrong', label: '错题', count: counts.value.wrong },
  { value: 'unanswered', label: '未作答', count: counts.value.unanswered },
])
const visibleIndexes = computed(() => questions.value.flatMap((item, index) =>
  filter.value === 'all' || item.status === filter.value ? [index] : []
))
const modules = computed(() => {
  const visible = new Set(visibleIndexes.value)
  return groupPaperQuestionsByModule(questions.value)
    .map(({ name, indexes }) => ({ name, indexes: indexes.filter((index) => visible.has(index)) }))
    .filter(({ indexes }) => indexes.length)
})
const current = computed(() => questions.value[currentIndex.value])
const position = computed(() => visibleIndexes.value.indexOf(currentIndex.value))

function selectFilter(value) {
  filter.value = value
  if (position.value < 0) currentIndex.value = visibleIndexes.value[0] ?? -1
}

function selectQuestion(index) {
  currentIndex.value = index
  chooserOpen.value = false
}

watch([() => props.sessionId, retry], async ([sessionId], _, onCleanup) => {
  const controller = new AbortController()
  onCleanup(() => controller.abort())
  result.value = null
  currentIndex.value = -1
  filter.value = 'all'
  chooserOpen.value = false
  error.value = ''
  loading.value = Boolean(sessionId)
  if (!sessionId) return

  try {
    const analysis = await api(`/practice/sessions/${sessionId}/analysis`, { signal: controller.signal })
    if (controller.signal.aborted) return
    result.value = analysis
    currentIndex.value = visibleIndexes.value[0] ?? -1
  } catch (requestError) {
    if (!controller.signal.aborted) error.value = requestError.message
  } finally {
    if (!controller.signal.aborted) loading.value = false
  }
}, { immediate: true })
</script>

<template>
  <section class="review-page">
    <button class="outline-button review-back" type="button" @click="$emit('back')">返回学习报告</button>
    <p v-if="loading" class="panel" role="status">正在加载解析…</p>
    <div v-else-if="error" class="panel">
      <p role="alert">{{ error }}</p>
      <button class="outline-button" type="button" @click="retry++">重新加载</button>
    </div>
    <p v-else-if="!result" class="panel">请从学习报告选择一条练习记录查看解析。</p>
    <template v-else>
      <header class="panel review-overview">
        <h2>{{ result.title }}</h2>
        <p>共 {{ counts.total }} 题 · 答对 {{ counts.correct }} 题 · <strong>答错 {{ counts.wrong }} 题</strong> · 未作答 {{ counts.unanswered }} 题</p>
      </header>
      <div class="panel review-controls">
        <div class="review-filters" role="group" aria-label="筛选题目">
          <button v-for="option in filters" :key="option.value" class="outline-button" type="button"
            :aria-pressed="filter === option.value" @click="selectFilter(option.value)">
            {{ option.label }} {{ option.count }}
          </button>
        </div>
        <button class="outline-button chooser-toggle" type="button" :aria-expanded="chooserOpen"
          aria-controls="review-question-chooser" @click="chooserOpen = !chooserOpen">
          {{ chooserOpen ? '收起题号' : '选题' }}
        </button>
      </div>
      <div class="review-grid">
        <nav id="review-question-chooser" class="panel review-chooser" :class="{ 'is-open': chooserOpen }" aria-label="按模块选题">
          <h3>按模块选题</h3>
          <p v-if="!modules.length">暂无符合条件的题目。</p>
          <section v-for="module in modules" :key="module.name" class="review-module">
            <h4>{{ module.name }}</h4>
            <div class="review-numbers">
              <button v-for="index in module.indexes" :key="index" type="button"
                :class="questions[index].status" :aria-current="index === currentIndex ? 'true' : undefined"
                :aria-label="`第 ${questions[index].questionNumber} 题，${statusLabels[questions[index].status]}`"
                @click="selectQuestion(index)">
                {{ questions[index].questionNumber }}
              </button>
            </div>
          </section>
        </nav>
        <section class="panel review-main" aria-label="题目解析">
          <div class="review-pagination" v-if="current">
            <button class="outline-button" type="button" :disabled="position <= 0"
              @click="selectQuestion(visibleIndexes[position - 1])">上一题</button>
            <span>{{ position + 1 }} / {{ visibleIndexes.length }}</span>
            <button class="outline-button" type="button" :disabled="position >= visibleIndexes.length - 1"
              @click="selectQuestion(visibleIndexes[position + 1])">下一题</button>
          </div>
          <article v-if="current" :key="currentIndex" class="review-question">
            <h3>第 {{ current.questionNumber }} 题 <span>{{ current.type }}</span></h3>
            <QuestionContent :text="current.stem" lazy />
            <ul class="review-options" aria-label="题目选项">
              <template v-for="label in optionLabels" :key="label">
                <li v-if="current['option' + label]" :class="{ 'correct-option': label === current.answer }">
                  <b>{{ label }}.</b><QuestionContent :text="current['option' + label]" lazy />
                </li>
              </template>
            </ul>
            <div class="review-answers">
              <span :class="{ 'wrong-answer': current.status === 'wrong' }">你的答案：{{ current.selectedAnswer || '未作答' }}<template v-if="current.selectedAnswer">（{{ statusLabels[current.status] }}）</template></span>
              <strong>正确答案：{{ current.answer }}</strong>
            </div>
            <h4>解析</h4>
            <QuestionContent v-if="current.explanation?.trim()" :text="current.explanation" highlight-analysis lazy />
            <p v-else>暂无解析。</p>
          </article>
          <p v-else class="empty-state">暂无符合条件的题目。</p>
        </section>
      </div>
    </template>
  </section>
</template>

<style scoped>
.review-page { display: grid; gap: 14px; min-width: 0; }
.review-back { justify-self: start; }
.review-overview h2 { margin: 0; font-size: clamp(1.15rem, 2vw, 1.45rem); overflow-wrap: anywhere; }
.review-overview p { margin: 8px 0 0; }
.review-overview strong, .review-answers strong, .wrong-answer, .correct-option { color: #b42318; font-weight: 700; }
.review-controls, .review-filters, .review-pagination, .review-answers {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}
.review-controls { justify-content: space-between; }
.review-pagination { justify-content: space-between; border-bottom: 1px solid #e9edf3; padding-bottom: 12px; }
.review-pagination button:disabled { opacity: .5; cursor: default; }
.review-filters button[aria-pressed='true'] { border-color: #315ee8; color: #264fc7; background: #edf2ff; }
.review-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(15rem, 24%);
  grid-template-areas: 'question chooser';
  align-items: start;
  gap: 14px;
}
.review-main { grid-area: question; min-width: 0; overflow-wrap: anywhere; }
.review-chooser {
  grid-area: chooser;
  position: sticky;
  top: 16px;
  max-height: min(65vh, 34rem);
  overflow-y: auto;
}
.review-chooser h3 { margin: 0 0 12px; }
.review-module h4 { margin: 14px 0 8px; font-size: .9rem; }
.review-numbers { display: grid; grid-template-columns: repeat(auto-fill, minmax(34px, 1fr)); gap: 5px; }
.review-numbers button {
  min-height: 32px;
  padding: 4px 0;
  border: 1px solid #dce3ed;
  border-radius: 6px;
  background: #f5f7fb;
  font-size: .83rem;
}
.review-numbers .correct { background: #e8f6ee; color: #176545; }
.review-numbers .wrong { background: #fef0ef; color: #a31711; }
.review-numbers [aria-current='true'] { outline: 2px solid #315ee8; outline-offset: -2px; }
.review-question { margin-top: 16px; line-height: 1.65; }
.review-question h3 { margin: 0 0 12px; }
.review-question h3 span { color: #596980; font-weight: 500; font-size: .875rem; margin-left: 8px; }
.review-question h4 { margin: 16px 0 6px; }
.review-options { list-style: none; margin: 12px 0; padding: 0; }
.review-options li { display: flex; align-items: flex-start; gap: 8px; padding: 5px 0; }
.review-options li > :last-child { min-width: 0; }
.review-answers { gap: 8px 20px; background: #f6f8fc; border-radius: 8px; padding: 10px 12px; }
.chooser-toggle { display: none; }
@media (max-width: 960px) {
  .review-grid { grid-template-columns: minmax(0, 1fr); grid-template-areas: 'chooser' 'question'; }
  .review-chooser { display: none; position: static; max-height: 42vh; }
  .review-chooser.is-open, .chooser-toggle { display: inline-flex; }
  .review-chooser.is-open { display: block; }
}
</style>
