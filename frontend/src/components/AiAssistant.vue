<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { Maximize2, Minimize2, Send, Sparkles, X } from 'lucide-vue-next'

defineProps({ messages: { type: Array, required: true } })
const open = defineModel('open', { type: Boolean, required: true })
const input = defineModel('input', { type: String, required: true })
const emit = defineEmits(['send'])

const edge = 8
const panelGap = 10
const dragThreshold = 5
const launcher = ref(null)
const bounds = ref(null)
const position = ref(null)
const dragging = ref(false)
const expanded = ref(false)
const resizeLabel = computed(() => expanded.value ? '还原聊天窗口' : '放大聊天窗口')
const viewport = ref({ width: 0, height: 0 })
let gesture = null
let observer = null

function clamp(value, max) {
  return Math.min(Math.max(value, edge), Math.max(max, edge))
}

function keepLauncherInView({ x, y }) {
  return {
    x: clamp(x, viewport.value.width - bounds.value.width - edge),
    y: clamp(y, viewport.value.height - bounds.value.height - edge)
  }
}

function measureLayout() {
  viewport.value = {
    width: document.documentElement.clientWidth,
    height: window.innerHeight
  }
  bounds.value = launcher.value.getBoundingClientRect()
  if (position.value) position.value = keepLauncherInView(position.value)
}

const launcherStyle = computed(() => position.value && {
  left: `${position.value.x}px`,
  top: `${position.value.y}px`,
  right: 'auto',
  bottom: 'auto'
})

const panelStyle = computed(() => {
  if (!bounds.value) return undefined
  const { width, height } = viewport.value
  const { x, y } = position.value || bounds.value
  const buttonBottom = y + bounds.value.height
  const above = y - panelGap - edge
  const below = height - buttonBottom - panelGap - edge
  const opensAbove = above >= 405 || above >= below
  const panelWidth = Math.min(322, Math.max(0, width - 2 * edge))
  const panelHeight = Math.min(405, Math.max(0, opensAbove ? above : below))

  return {
    left: `${clamp(x + bounds.value.width - panelWidth, width - panelWidth - edge)}px`,
    top: `${opensAbove ? y - panelGap - panelHeight : buttonBottom + panelGap}px`,
    width: `${panelWidth}px`,
    height: `${panelHeight}px`,
    right: 'auto',
    bottom: 'auto'
  }
})

function startDrag(event) {
  if (!event.isPrimary || event.button !== 0) return
  measureLayout()
  const { x, y } = bounds.value
  gesture = { id: event.pointerId, x, y, pointerX: event.clientX, pointerY: event.clientY }
  launcher.value.setPointerCapture(event.pointerId)
}

function moveLauncher(event) {
  if (gesture?.id !== event.pointerId) return
  const dx = event.clientX - gesture.pointerX
  const dy = event.clientY - gesture.pointerY
  if (!dragging.value && Math.hypot(dx, dy) < dragThreshold) return
  dragging.value = true
  position.value = keepLauncherInView({ x: gesture.x + dx, y: gesture.y + dy })
}

function endDrag(event) {
  if (gesture?.id !== event.pointerId) return
  if (event.type === 'pointerup' && !dragging.value) open.value = !open.value
  dragging.value = false
  gesture = null
}

function toggleChat(event) {
  if (event.detail === 0) open.value = !open.value
}

onMounted(() => {
  measureLayout()
  window.addEventListener('resize', measureLayout)
  observer = new ResizeObserver(measureLayout)
  observer.observe(launcher.value)
})

onUnmounted(() => {
  window.removeEventListener('resize', measureLayout)
  observer?.disconnect()
})
</script>

<template>
  <button
    ref="launcher"
    type="button"
    class="ai-fab"
    :class="{ dragging }"
    :style="launcherStyle"
    :aria-expanded="open"
    aria-controls="ai-chat-panel"
    title="点击打开聊天，拖动可移动位置"
    @pointerdown="startDrag"
    @pointermove="moveLauncher"
    @pointerup="endDrag"
    @pointercancel="endDrag"
    @lostpointercapture="endDrag"
    @click="toggleChat"
  >
    <Sparkles :size="19" aria-hidden="true" />
    <span>AI 备考助手</span>
  </button>

  <aside
    v-if="open"
    id="ai-chat-panel"
    class="chat-panel"
    :class="{ 'chat-panel-expanded': expanded }"
    :style="expanded ? undefined : panelStyle"
    aria-label="知行 AI 助手"
  >
    <div class="chat-head">
      <div class="ai-orb"><Sparkles :size="17" aria-hidden="true" /></div>
      <div><b>知行 AI 助手</b><small><i></i> 备考答疑随时在</small></div>
      <button type="button" :aria-label="resizeLabel" :title="resizeLabel" @click="expanded = !expanded">
        <Minimize2 v-if="expanded" :size="18" aria-hidden="true" />
        <Maximize2 v-else :size="18" aria-hidden="true" />
      </button>
      <button type="button" aria-label="关闭聊天" @click="open = false"><X :size="18" /></button>
    </div>
    <div class="chat-messages">
      <div v-for="(message, index) in messages" :key="index" class="message" :class="message.role">{{ message.text }}</div>
      <div v-if="messages.length === 1" class="suggestions">
        <button type="button" @click="input = '帮我分析一下资料分析的增长率题型'">增长率题型怎么学？</button>
        <button type="button" @click="input = '帮我制定一周行测复习计划'">制定一周复习计划</button>
      </div>
    </div>
    <form class="chat-compose" @submit.prevent="emit('send')">
      <input v-model="input" placeholder="输入你的问题…" />
      <button type="submit" aria-label="发送"><Send :size="17" /></button>
    </form>
  </aside>
</template>

<style scoped>
.ai-fab { cursor: grab; touch-action: none; user-select: none; }
.ai-fab.dragging { cursor: grabbing; }
.chat-panel-expanded {
  inset: 0;
  margin: auto;
  width: min(760px, calc(100% - 24px));
  height: min(720px, calc(100dvh - 24px));
}
.chat-head, .chat-compose { flex-shrink: 0; }
.chat-head button {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  padding: 0;
  border-radius: 7px;
}
.chat-head button:hover, .chat-head button:focus-visible {
  background: #edf2ff;
  color: #4267de;
}
.chat-messages { min-height: 0; }
</style>
