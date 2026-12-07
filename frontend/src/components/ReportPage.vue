<script setup>
import { computed, inject } from 'vue'
import { ArrowUpRight, Download } from 'lucide-vue-next'
import { getAnalysisCounts } from '../practice/paper-analysis'

const {
  active, paperResult, reportTotals, accuracy, weekTrend, maxTrendMinutes, report,
  practiceCategory, practiceSessions, exportReport
} = inject('platform')

defineEmits(['review'])
const counts = computed(() => getAnalysisCounts(paperResult.value))

function canReview(session) {
  return session.mode === 'PAPER' ? Boolean(session.finishedAt) : Number(session.totalCount) > 0
}
</script>
<template>
        <section  class="page-layout">
          <div class="page-toolbar"><div><h2>{{ active }}</h2><p>根据已完成任务和练习记录生成</p></div><button class="outline-button" @click="exportReport"><Download :size="15"/>导出 CSV</button></div>
          <article v-if="paperResult" class="panel paper-result">
            <div class="result-overview">
              <div>
                <h3>本次试卷结果 · 答对 {{ counts.correct }} / {{ counts.total }} 题</h3>
                <p v-if="paperResult.title" class="result-title">{{ paperResult.title }}</p>
                <div class="result-summary">
                  <span class="result-key">答错 {{ counts.wrong }} 题</span>
                  <span>未作答 {{ counts.unanswered }} 题</span>
                </div>
              </div>
              <button type="button" class="outline-button" @click="$emit('review', paperResult.sessionId)">查看解析</button>
            </div>
          </article>
          <div class="report-stats"><article class="panel"><span>已完成计划时间</span><b>{{ (Number(reportTotals.completedTaskMinutes || 0)/60).toFixed(1) }} 小时</b><small>按任务预计用时统计</small></article><article class="panel"><span>累计练习题数</span><b>{{ reportTotals.questionCount || 0 }} 题</b><small>提交答案后自动累计</small></article><article class="panel"><span>练习正确率</span><b>{{ accuracy }}%</b><small>答对 {{ reportTotals.correctCount || 0 }} 题</small></article><article class="panel"><span>完成任务</span><b>{{ reportTotals.completedTaskCount || 0 }} 项</b><small>计划任务共 {{ reportTotals.taskCount || 0 }} 项</small></article></div>
          <div class="report-columns"><article class="panel chart-panel"><div class="panel-head"><div><h3>近七日学习趋势</h3><p>已完成任务预计用时（分钟）</p></div></div><div class="bar-chart"><div v-for="day in weekTrend" :key="day.date"><span>{{ day.minutes }} 分钟</span><i :style="{height:Math.max(8,Math.round(day.minutes/maxTrendMinutes*100))+'%'}"></i><small>{{ day.label }}</small></div></div></article><article class="panel mastery-panel"><h3>模块练习正确率</h3><p v-if="!report.weakAreas?.length" class="empty-state">完成题库练习后即可查看模块分析。</p><div v-for="item in report.weakAreas" :key="item.categoryName" class="mastery-row"><span>{{ item.categoryName }}</span><div class="progress-track"><i :style="{width:item.accuracy+'%'}" :class="{weak:Number(item.accuracy)<60}"></i></div><b>{{ item.accuracy }}%</b></div></article></div>
          <article class="panel"><div class="panel-head"><div><h3>模块巩固建议</h3><p>依据实际答题正确率生成</p></div></div><p v-if="!report.weakAreas?.length" class="empty-state">暂无练习记录，先去题库完成一道题。</p><div v-else class="weak-row"><div><b>{{ report.weakAreas[0].categoryName }}</b><small>已练习 {{ report.weakAreas[0].answered }} 题 · 正确率 {{ report.weakAreas[0].accuracy }}%</small></div><span class="tag" :class="Number(report.weakAreas[0].accuracy)<60?'red':'amber-tag'">{{ Number(report.weakAreas[0].accuracy)<60?'优先巩固':'继续巩固' }}</span><button @click="practiceCategory=report.weakAreas[0].categoryName;active='题库练习'">开始专项练习 <ArrowUpRight :size="14"/></button></div></article>
          <article v-if="active === '学习报告'" class="panel">
            <div class="panel-head"><div><h3>最近练习记录</h3><p>按开始时间排序，最多显示 50 次</p></div></div>
            <p v-if="!practiceSessions.length" class="empty-state">暂无练习记录。</p>
            <div v-else role="table" aria-label="最近练习记录">
              <div class="history-grid-row history-grid-header" role="row">
                <b role="columnheader">试卷或练习</b><b role="columnheader">成绩</b><b role="columnheader">开始时间</b><b role="columnheader">操作</b>
              </div>
              <div v-for="session in practiceSessions" :key="session.id" class="history-grid-row" role="row">
                <span class="history-title" role="cell">{{ session.paperTitle || (session.mode === 'PAPER' ? '试卷' : '专项练习') }}</span>
                <span class="history-score" role="cell">{{ session.correctCount }}/{{ session.totalCount }} 题正确</span>
                <span class="history-date" role="cell">{{ String(session.startedAt || '').slice(0, 16).replace('T', ' ') }}</span>
                <span class="history-action" role="cell">
                  <button v-if="canReview(session)" type="button" class="outline-button" @click="$emit('review', session.id)">
                    查看解析
                  </button>
                  <span v-else>{{ session.mode === 'PAPER' ? '未交卷' : '暂无解析' }}</span>
                </span>
              </div>
            </div>
          </article>
        </section>
</template>

<style scoped>
.result-overview, .result-summary { display: flex; flex-wrap: wrap; gap: 8px 16px; }
.result-overview { align-items: center; justify-content: space-between; }
.result-key { color: #b42318; font-weight: 700; }
.result-title { margin: 0 0 10px; color: #596980; }
.history-grid-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 8rem 10rem 6.5rem;
  align-items: center;
  gap: 8px 16px;
  padding: 10px 0;
  border-top: 1px solid #edf0f4;
  font-size: 14px;
}
.history-grid-header, .history-date, .history-action > span { color: #536278; font-size: 12px; }
.history-title { overflow-wrap: anywhere; }
.history-action > button { white-space: nowrap; }
@media (max-width: 680px) {
  .history-grid-header { display: none; }
  .history-grid-row { grid-template-columns: minmax(0, 1fr) auto; }
  .history-title { grid-column: 1 / -1; }
  .history-score { grid-column: 1; grid-row: 2; }
  .history-date { grid-column: 1; grid-row: 3; }
  .history-action { grid-column: 2; grid-row: 2 / span 2; }
}
</style>
