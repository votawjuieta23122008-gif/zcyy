<script setup>
import { computed, inject, ref, watch } from 'vue'
import { ArrowUpRight, Bookmark, ChartNoAxesColumnIncreasing, Check, Plus, Sparkles } from 'lucide-vue-next'
import { getModuleEntryIndex } from '../practice/paper-session'
import QuestionContent from './QuestionContent.vue'

const {
  active, selectedPaper, paperTimeText, paperFinishing, paperAnswers, answerSubmitting,
  canEnterExamFullscreen, isExamFullscreen, enterExamFullscreen,
  paperModules, currentPaperModule, paperModuleIndex, nextPaperQuestionIndex,
  questionIndex, questions, selectedAnswer, practiceDone, answerResult,
  questionFavorites, wrongMarked, questionCategories, practiceCategory, practicePage, practiceTotal,
  reportTotals, accuracy, leavePaper, nextQuestion, goToPaperQuestion, changePracticePage, markQuestion, submitAnswer
} = inject('platform')

const showWholePaper = ref(false)
const question = computed(() => questions.value[questionIndex.value])
const paperBusy = computed(() => answerSubmitting.value || paperFinishing.value)
const submitted = computed(() => Boolean(selectedPaper.value && paperAnswers.value[question.value?.id]))
const previousPaperQuestionIndex = computed(() => currentPaperModule.value?.indexes[paperModuleIndex.value - 1])
const nextPaperModule = computed(() => {
  const index = paperModules.value.indexOf(currentPaperModule.value)
  return index < 0 ? undefined : paperModules.value[index + 1]
})
const moduleProgress = computed(() => Object.fromEntries(paperModules.value.map((module) => [
  module.name,
  module.indexes.filter((index) => paperAnswers.value[questions.value[index].id]).length
])))
const optionLabels = ['A', 'B', 'C', 'D']

watch(() => selectedPaper.value?.id, () => { showWholePaper.value = false })

function toggleWholePaper() {
  showWholePaper.value = !showWholePaper.value
  window.scrollTo(0, 0)
}

function openPaperQuestion(index) {
  showWholePaper.value = false
  goToPaperQuestion(index)
}

function openPaperModule(module) {
  if (module === currentPaperModule.value) return
  openPaperQuestion(getModuleEntryIndex(module, questions.value, paperAnswers.value))
}
</script>

<template>
  <section class="page-layout">
    <div class="page-toolbar" :class="{ 'exam-toolbar': selectedPaper }">
      <div>
        <h2>{{ selectedPaper?.title || '题库练习' }}</h2>
        <p>{{ selectedPaper ? '考试模式 · 交卷后恢复站内导航' : '从真实题库选择模块，答题结果会计入学习报告' }}</p>
      </div>
      <div v-if="selectedPaper" class="toolbar-actions">
        <span class="paper-timer">剩余 {{ paperTimeText }}</span>
        <button v-if="canEnterExamFullscreen && !isExamFullscreen" type="button" class="outline-button" @click="enterExamFullscreen">进入全屏</button>
        <button type="button" class="outline-button" :disabled="!questions.length || paperBusy" :aria-expanded="showWholePaper" @click="toggleWholePaper">
          {{ showWholePaper ? '返回当前题' : '查看全卷' }}
        </button>
        <button type="button" class="outline-button" :disabled="paperBusy" @click="leavePaper">交卷</button>
      </div>
      <button v-else type="button" class="outline-button" @click="active = '学习报告'">
        <ChartNoAxesColumnIncreasing :size="16" />练习记录
      </button>
    </div>

    <div v-if="!selectedPaper" class="category-tabs">
      <button :class="{ active: practiceCategory === '全部' }" @click="practiceCategory = '全部'">全部</button>
      <button v-for="item in questionCategories" :key="item.id" :class="{ active: practiceCategory === item.name }" @click="practiceCategory = item.name">
        {{ item.name }}
      </button>
    </div>
    <nav v-else-if="paperModules.length && !showWholePaper" class="paper-module-tabs" aria-label="试卷模块">
      <button
        v-for="module in paperModules" :key="module.name" type="button"
        :aria-pressed="module === currentPaperModule"
        :disabled="paperBusy" @click="openPaperModule(module)"
      >
        <b>{{ module.name }}</b>
        <span>{{ moduleProgress[module.name] }} / {{ module.indexes.length }} 已提交</span>
      </button>
    </nav>

    <section v-if="selectedPaper && showWholePaper" class="panel paper-overview" aria-label="全卷预览">
      <div class="paper-overview-header">
        <h3>全卷预览</h3>
        <span>已提交 {{ Object.keys(paperAnswers).length }} / {{ questions.length }} 题</span>
      </div>
      <section v-for="module in paperModules" :key="module.name" class="paper-module-card" :aria-label="module.name">
        <div class="paper-overview-header">
          <h4>{{ module.name }}</h4>
          <span>{{ moduleProgress[module.name] }} / {{ module.indexes.length }} 已提交</span>
        </div>
        <div class="paper-question-grid">
          <button
            v-for="index in module.indexes" :key="questions[index].id" type="button"
            :class="{ answered: paperAnswers[questions[index].id] }"
            :aria-label="`前往第 ${index + 1} 题，${paperAnswers[questions[index].id] ? '已提交' : '未提交'}`"
            :aria-current="index === questionIndex ? 'true' : undefined"
            :disabled="paperBusy" @click="openPaperQuestion(index)"
          >{{ index + 1 }}</button>
        </div>
      </section>
      <article v-for="(item, index) in questions" :key="item.id" class="paper-preview-question">
        <div class="paper-overview-header">
          <h4>第 {{ index + 1 }} 题 · {{ item.type }}</h4>
          <button type="button" class="outline-button" :disabled="paperBusy" @click="openPaperQuestion(index)">
            {{ paperAnswers[item.id] ? `回看已选 ${paperAnswers[item.id]}` : '前往作答' }}
          </button>
        </div>
        <QuestionContent :text="item.stem" lazy />
        <ul class="paper-preview-options">
          <li v-for="(option, i) in item.options" :key="i">
            <b>{{ optionLabels[i] }}.</b><QuestionContent :text="option" lazy />
          </li>
        </ul>
      </article>
    </section>

    <div v-else-if="question" class="practice-layout">
      <article class="panel question-card">
        <div class="question-meta">
          <span class="tag blue-tag">{{ question.type }}</span>
          <span>{{ selectedPaper ? '试卷题号' : '练习进度' }} {{ questionIndex + 1 }} / {{ questions.length }}</span>
          <span v-if="currentPaperModule">模块进度 {{ paperModuleIndex + 1 }} / {{ currentPaperModule.indexes.length }}</span>
          <button @click="markQuestion('FAVORITE')">
            <Bookmark :size="15" />{{ questionFavorites.includes(question.id) ? '已收藏' : '收藏题目' }}
          </button>
        </div>
        <h3><QuestionContent :text="question.stem" /></h3>
        <button
          v-for="(option, i) in question.options" :key="i" type="button" class="answer-option"
          :class="{
            chosen: selectedAnswer === optionLabels[i],
            correct: practiceDone && optionLabels[i] === question.answer,
            wrong: practiceDone && selectedAnswer === optionLabels[i] && selectedAnswer !== question.answer
          }"
          :disabled="paperBusy || submitted"
          @click="!practiceDone && (selectedAnswer = optionLabels[i])"
        >
          <b>{{ optionLabels[i] }}</b>
          <QuestionContent :text="option" />
          <Check v-if="practiceDone && optionLabels[i] === question.answer" :size="17" />
        </button>
        <div v-if="practiceDone" class="explanation">
          <b>{{ answerResult?.correct ? '回答正确' : '参考解析' }}</b>
          <p><QuestionContent :text="question.explain" /></p>
        </div>
        <div v-if="selectedPaper" class="question-footer paper-question-navigation">
          <button type="button" class="outline-button" @click="markQuestion('WRONG')">
            <Plus :size="15" />{{ wrongMarked.includes(question.id) ? '已加入错题本' : '加入错题本' }}
          </button>
          <button type="button" class="outline-button" :disabled="paperBusy || previousPaperQuestionIndex == null" @click="goToPaperQuestion(previousPaperQuestionIndex)">上一题</button>
          <button v-if="nextPaperQuestionIndex != null" type="button" class="outline-button" :disabled="paperBusy" @click="goToPaperQuestion(nextPaperQuestionIndex)">下一题</button>
          <button v-else-if="nextPaperModule" type="button" class="outline-button" :disabled="paperBusy" @click="openPaperModule(nextPaperModule)">下一模块</button>
          <button type="button" class="primary-button" :disabled="paperBusy || submitted || !selectedAnswer" @click="submitAnswer">
            {{ submitted ? '已提交' : '提交答案' }}
          </button>
        </div>
        <div v-else class="question-footer">
          <button class="outline-button" @click="markQuestion('WRONG')">
            <Plus :size="15" />{{ wrongMarked.includes(question.id) ? '已加入错题本' : '加入错题本' }}
          </button>
          <button class="primary-button" :disabled="answerSubmitting || (!selectedAnswer && !practiceDone)" @click="practiceDone ? nextQuestion() : submitAnswer()">
            {{ practiceDone ? '下一题' : '提交答案' }} <ArrowUpRight :size="15" />
          </button>
        </div>
      </article>
      <aside v-if="selectedPaper" class="panel practice-aside">
        <h3>作答进度</h3>
        <div class="aside-stat"><b>{{ Object.keys(paperAnswers).length }} / {{ questions.length }}</b><small>已提交题数</small></div>
        <p>可以跳过题目，稍后从全卷预览返回作答。</p>
      </aside>
      <aside v-else class="panel practice-aside">
        <h3>练习概况</h3>
        <div class="aside-stat"><b>{{ reportTotals.questionCount || 0 }}</b><small>累计练习题数</small></div>
        <div class="aside-stat"><b>{{ accuracy }}%</b><small>累计正确率</small></div>
        <hr />
        <p><Sparkles :size="16" />坚持每日练习，系统会根据答题情况整理薄弱知识点。</p>
        <button class="text-link" @click="active = '学习报告'">查看学习报告 <ArrowUpRight :size="14" /></button>
      </aside>
    </div>
    <p v-else class="panel empty-state">{{ selectedPaper ? '暂无可显示的试卷题目。' : '当前模块暂无题目，请选择其他分类。' }}</p>

    <div v-if="!selectedPaper && practiceTotal > 20" class="practice-pager">
      <button class="outline-button" :disabled="practicePage === 1" @click="changePracticePage(practicePage - 1)">上一页</button>
      <span>第 {{ practicePage }} / {{ Math.ceil(practiceTotal / 20) }} 页，共 {{ practiceTotal }} 题</span>
      <button class="outline-button" :disabled="practicePage * 20 >= practiceTotal" @click="changePracticePage(practicePage + 1)">下一页</button>
    </div>
  </section>
</template>

<style scoped>
.paper-overview { padding: 20px; min-width: 0; }
.paper-overview-header { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.paper-overview-header h3, .paper-overview-header h4 { margin: 0; }
.paper-module-tabs { display: flex; flex-wrap: wrap; gap: 8px; }
.paper-module-tabs button { display: grid; gap: 4px; padding: 8px 12px; border: 1px solid #d9e2ef; border-radius: 8px; background: #fff; color: #34455f; text-align: left; }
.paper-module-tabs button[aria-pressed='true'] { border-color: #315ee8; background: #edf2ff; color: #234cc4; }
.paper-module-tabs span, .paper-module-card .paper-overview-header span { font-size: 12px; }
.paper-module-card { margin-top: 16px; }
.paper-module-card .paper-question-grid { margin: 8px 0 12px; }
.paper-question-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(42px, 1fr)); gap: 6px; margin: 16px 0; }
.paper-question-grid button { border: 1px solid #d9e2ef; border-radius: 6px; background: #fff; min-height: 36px; color: #34455f; }
.paper-question-grid button.answered { background: #eaf2ff; color: #234cc4; }
.paper-question-grid button[aria-current] { border-color: #315ee8; font-weight: 700; }
.paper-preview-question { border-top: 1px solid #e8edf4; padding: 16px 0; }
.paper-preview-question > .question-content { margin-top: 10px; }
.paper-preview-options { padding: 0; list-style: none; }
.paper-preview-options li { display: flex; align-items: flex-start; gap: 8px; margin-block: 8px; }
.paper-question-navigation { justify-content: flex-end; flex-wrap: wrap; gap: 8px; }
.answer-option:disabled { cursor: default; }
.exam-toolbar {
  position: sticky;
  top: 0;
  z-index: 2;
  padding: 12px 0;
  background: #f5f7fb;
  border-bottom: 1px solid #e6edf6;
}
.exam-toolbar .toolbar-actions { flex-wrap: wrap; justify-content: flex-end; align-items: center; }
@media (max-width: 620px) {
  .exam-toolbar { flex-wrap: wrap; }
  .exam-toolbar .toolbar-actions { flex-direction: row; justify-content: flex-start; }
}
</style>
