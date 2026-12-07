<script setup>
import { nextTick, ref } from 'vue'
import { Search } from 'lucide-vue-next'
import { api } from '../api/client'

const emit = defineEmits(['select'])
const input = ref(null)
const query = ref('')
const mobileOpen = ref(false)
const panelOpen = ref(false)
const loading = ref(false)
const result = ref(null)
const error = ref('')
let requestId = 0

async function toggleMobileSearch() {
  if (mobileOpen.value) {
    closeSearch()
    return
  }
  mobileOpen.value = true
  await nextTick()
  input.value?.focus()
}

function closeSearch() {
  mobileOpen.value = false
  panelOpen.value = false
}

async function submit() {
  const keyword = query.value.trim()
  if (!keyword) {
    panelOpen.value = false
    return
  }

  const id = ++requestId
  panelOpen.value = true
  loading.value = true
  error.value = ''
  result.value = null

  try {
    const params = new URLSearchParams({ keyword })
    const [questions, resources] = await Promise.all([
      api(`/questions?page=1&size=1&${params}`),
      api(`/resources?${params}`)
    ])
    if (id === requestId) result.value = { keyword, questions: questions.total, resources: resources.length }
  } catch (e) {
    if (id === requestId) error.value = e.message
  } finally {
    if (id === requestId) loading.value = false
  }
}

function openResults(page) {
  emit('select', page, result.value.keyword)
  closeSearch()
}
</script>

<template>
  <div class="platform-search" @keydown.esc.stop="closeSearch">
    <button type="button" class="icon-button search-toggle" aria-label="打开搜索" :aria-expanded="mobileOpen" @click="toggleMobileSearch">
      <Search :size="18" aria-hidden="true" />
    </button>
    <div class="search-controls" :class="{ 'search-controls-open': mobileOpen }">
      <form class="platform-search-form" role="search" @submit.prevent="submit">
        <input ref="input" v-model="query" type="search" required aria-label="搜索题目、资料或课程" placeholder="搜索题目、资料或课程" />
        <button type="submit" class="icon-button" aria-label="搜索" title="搜索"><Search :size="17" aria-hidden="true" /></button>
      </form>
      <div v-if="panelOpen" class="search-results" aria-label="搜索结果">
        <p v-if="loading" role="status">正在搜索…</p>
        <p v-else-if="error" role="alert">{{ error }}</p>
        <p v-else-if="!result.questions && !result.resources" role="status">没有找到匹配的题目、资料或课程。</p>
        <template v-else>
          <p>“{{ result.keyword }}”的搜索结果</p>
          <button v-if="result.questions" type="button" @click="openResults('题库练习')">查看 {{ result.questions }} 道题目</button>
          <button v-if="result.resources" type="button" @click="openResults('资料课程')">查看 {{ result.resources }} 项资料或课程</button>
        </template>
      </div>
    </div>
  </div>
</template>

<style scoped>
.platform-search { position: relative; }
.search-toggle { display: none; }
.platform-search-form {
  display: flex;
  align-items: center;
  width: 223px;
  padding: 2px 5px 2px 11px;
  border: 1px solid #eff1f5;
  border-radius: 8px;
  background: #f7f8fa;
}
.platform-search-form input { flex: 1; min-width: 0; padding: 6px 0; border: 0; background: transparent; font-size: 13px; }
.platform-search-form button { display: grid; place-items: center; }
.search-results {
  position: absolute;
  z-index: 11;
  top: calc(100% + 6px);
  right: 0;
  width: max(100%, 230px);
  padding: 8px;
  border: 1px solid #e8edf5;
  border-radius: 10px;
  background: white;
  box-shadow: 0 12px 28px #24344c24;
  font-size: 13px;
}
.search-results p { margin: 0; padding: 6px 8px; color: #536074; overflow-wrap: anywhere; }
.search-results button { width: 100%; padding: 8px; border: 0; border-radius: 6px; background: transparent; color: #315ee8; text-align: left; }
.search-results button:hover, .search-results button:focus-visible { background: #edf2ff; }
@media (max-width: 760px) {
  .search-toggle { display: grid; place-items: center; }
  .search-controls { display: none; position: absolute; z-index: 11; top: calc(100% + 10px); right: 0; }
  .search-controls-open { display: block; }
}
</style>
