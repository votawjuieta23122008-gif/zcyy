<script setup>
import { computed } from 'vue'

const props = defineProps({
  text: { type: String, default: '' },
  lazy: Boolean,
  highlightAnalysis: Boolean
})

const analysisHighlights = /((?:本题(?:主要)?考查|考点[：:])[^\n。！？；]{1,50}[。！？；]?|(?:(?:故|因此|所以|综上所述)[，,]?[ \t]*)?(?:本题的?)?(?:正确|参考)?答案[ \t]*(?:为|是|[：:])[ \t]*[A-DＡ-Ｄ](?:选项|项)?[。！？；]?|(?:故|因此|所以|本题|综上所述)[，,]?[ \t]*应?选(?:择)?[ \t]*[A-DＡ-Ｄ](?:选项|项)?[。！？；]?)/g

const blocks = computed(() => (props.text || '').split(/\n\s*\n/).filter(Boolean).map((part) => {
  const lines = part.split('\n')
  const isTable = lines.length > 2 && lines.every((line) => line.trim().startsWith('|'))
    && /^\s*\|(?:\s*:?-{3,}:?\s*\|)+\s*$/.test(lines[1])
  if (isTable) {
    const cells = (line) => line.trim().replace(/^\||\|$/g, '').split('|').map((cell) => cell.trim())
    return { header: cells(lines[0]), rows: lines.slice(2).map(cells) }
  }

  const inlineContent = /!\[([^\]\n]*)\]\((\/paper-assets\/[a-f0-9]{64}\.(?:png|jpe?g|webp))\)|<ins>([^<>]+)<\/ins>/g
  const segments = []
  function appendText(text) {
    if (!props.highlightAnalysis) {
      segments.push({ text })
      return
    }
    text.split(analysisHighlights).forEach((piece, index) => {
      if (piece) segments.push({ text: piece, highlighted: index % 2 === 1 })
    })
  }
  let last = 0
  for (const match of part.matchAll(inlineContent)) {
    if (match.index > last) appendText(part.slice(last, match.index))
    if (match[2]) segments.push({ alt: match[1] || '题目配图', src: match[2] })
    else segments.push({ underline: match[3] })
    last = match.index + match[0].length
  }
  if (part.length > last) appendText(part.slice(last))
  return { segments }
}))
</script>

<template>
  <span class="question-content">
    <span v-for="(block, index) in blocks" :key="index" class="question-content-block">
      <span v-if="block.header" class="question-table-scroll">
        <span class="question-table" role="table" aria-label="题目表格">
          <span class="question-table-row" role="row">
            <span v-for="(cell, cellIndex) in block.header" :key="cellIndex" role="columnheader">{{ cell }}</span>
          </span>
          <span v-for="(row, rowIndex) in block.rows" :key="rowIndex" class="question-table-row" role="row">
            <span v-for="(cell, cellIndex) in row" :key="cellIndex" role="cell">{{ cell }}</span>
          </span>
        </span>
      </span>
      <template v-else>
        <template v-for="(segment, segmentIndex) in block.segments" :key="segmentIndex">
          <img v-if="segment.src" :src="segment.src" :alt="segment.alt" :loading="lazy ? 'lazy' : undefined" />
          <ins v-else-if="segment.underline">{{ segment.underline }}</ins>
          <strong v-else-if="segment.highlighted" class="analysis-highlight">{{ segment.text }}</strong>
          <span v-else>{{ segment.text }}</span>
        </template>
      </template>
    </span>
  </span>
</template>

<style scoped>
.question-content {
  display: block;
  min-width: 0;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}
.question-content-block { display: block; }
.question-content-block + .question-content-block { margin-top: 0.55em; }
.question-content img { display: block; max-width: 100%; max-height: 30rem; object-fit: contain; }
.question-table-scroll { display: block; max-width: 100%; overflow-x: auto; }
.question-table { display: table; border-collapse: collapse; white-space: normal; }
.question-table-row { display: table-row; }
.question-table-row > span { display: table-cell; border: 1px solid #d9e2ef; padding: 0.35em 0.6em; }
.question-table-row > [role='columnheader'] { background: #f0f5fc; }
.analysis-highlight { color: #b42318; font-weight: 700; }
</style>
