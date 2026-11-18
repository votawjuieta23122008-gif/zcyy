<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Bell } from 'lucide-vue-next'
import { api } from '../api/client'

const emit = defineEmits(['navigate', 'practice-unread'])
const open = ref(false)
const notices = ref([])
const error = ref('')
const unreadCount = computed(() => notices.value.filter(item => !item.read).length)
async function refresh() {
  try {
    notices.value = await api('/notices')
    error.value = ''
    emit('practice-unread', notices.value.some(item => !item.read && item.target === '题库练习'))
  } catch (e) { error.value = e.message }
}
async function toggle() { open.value = !open.value; if (open.value) await refresh() }
async function select(item) {
  try {
    if (!item.read) await api(`/notices/${item.id}/read`, { method: 'POST' })
    item.read = true
    emit('practice-unread', notices.value.some(n => !n.read && n.target === '题库练习'))
    open.value = false
    emit('navigate', item.target)
  } catch (e) { error.value = e.message }
}
onMounted(() => { refresh(); window.addEventListener('focus', refresh) })
onUnmounted(() => window.removeEventListener('focus', refresh))
</script>

<template>
  <div class="notification-wrap">
    <button class="icon-button notification" aria-label="通知" :aria-expanded="open" @click="toggle"><Bell :size="19"/><i v-if="unreadCount"></i></button>
    <div v-if="open" class="notification-panel">
      <div class="notification-heading"><b>通知</b><span>{{ unreadCount }} 条未读</span></div>
      <p v-if="error" class="empty-state">{{ error }}</p>
      <p v-else-if="!notices.length" class="empty-state">暂无通知</p>
      <button v-for="item in notices" :key="item.id" class="notification-item" :class="{ unread: !item.read }" @click="select(item)">
        <span class="notification-item-title"><i v-if="!item.read"></i>{{ item.title }}</span>
        <small>{{ item.body }}</small><em>{{ String(item.publishedAt || '').slice(0, 10) }} · {{ item.target }}</em>
      </button>
    </div>
  </div>
</template>
