<script setup>
import { ref, computed, nextTick, onMounted, onUnmounted } from 'vue'
import { Bell, X } from 'lucide-vue-next'
import { api } from '../api/client'

const emit = defineEmits(['navigate', 'practice-unread'])
const open = ref(false)
const notices = ref([])
const error = ref('')
const detailError = ref('')
const detailDialog = ref(null)
const selectedNotice = ref(null)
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
  selectedNotice.value = item
  detailError.value = ''
  await nextTick()
  detailDialog.value.showModal()
  if (item.read) return

  try {
    await api(`/notices/${item.id}/read`, { method: 'POST' })
    item.read = true
    emit('practice-unread', notices.value.some(n => !n.read && n.target === '题库练习'))
  } catch (e) {
    if (selectedNotice.value === item) detailError.value = e.message
  }
}
function followNotice() {
  const target = selectedNotice.value.target
  detailDialog.value.close()
  open.value = false
  emit('navigate', target)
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
      <button v-for="item in notices" :key="item.id" type="button" class="notification-item" :class="{ unread: !item.read }" aria-haspopup="dialog" @click="select(item)">
        <span class="notification-item-title"><i v-if="!item.read"></i>{{ item.title }}</span>
        <small>{{ item.body }}</small><em>{{ String(item.publishedAt || '').slice(0, 10) }} · {{ item.target }}</em>
      </button>
    </div>
    <dialog ref="detailDialog" class="notice-detail" aria-labelledby="notice-detail-title" @close="selectedNotice = null">
      <div v-if="selectedNotice" class="notice-detail-content">
        <header class="notice-detail-header">
          <div>
            <h2 id="notice-detail-title">{{ selectedNotice.title }}</h2>
            <p>{{ String(selectedNotice.publishedAt || '').slice(0, 10) }} · {{ selectedNotice.target }}</p>
          </div>
          <button type="button" class="icon-button" aria-label="关闭通知详情" autofocus @click="detailDialog.close()">
            <X :size="20" aria-hidden="true" />
          </button>
        </header>
        <div class="notice-detail-body">{{ selectedNotice.body }}</div>
        <footer v-if="selectedNotice.target || detailError" class="notice-detail-footer">
          <p v-if="detailError" role="status" class="notice-detail-error">{{ detailError }}</p>
          <button v-if="selectedNotice.target" type="button" class="outline-button" @click="followNotice">前往{{ selectedNotice.target }}</button>
        </footer>
      </div>
    </dialog>
  </div>
</template>

<style scoped>
.notification-panel { max-height: 65dvh; overflow: auto; }
.notification-item small {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  overflow-wrap: anywhere;
}
.notice-detail {
  width: min(660px, calc(100% - 24px));
  max-width: none;
  padding: 0;
  border: 1px solid #e8edf5;
  border-radius: 14px;
  color: inherit;
  box-shadow: 0 16px 45px #24344c40;
}
.notice-detail::backdrop { background: #13223d66; }
.notice-detail-content { display: flex; flex-direction: column; max-height: 85dvh; }
.notice-detail-header, .notice-detail-footer { flex-shrink: 0; padding: 14px 20px; }
.notice-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  border-bottom: 1px solid #edf0f4;
}
.notice-detail-header h2 { margin: 0; font-size: 20px; overflow-wrap: anywhere; }
.notice-detail-header p { margin: 6px 0 0; font-size: 13px; color: #647187; }
.notice-detail-body {
  min-height: 0;
  overflow: auto;
  overflow-wrap: anywhere;
  white-space: pre-wrap;
  padding: 18px 20px;
  font-size: 15px;
  line-height: 1.7;
}
.notice-detail-footer { display: flex; align-items: center; justify-content: flex-end; gap: 12px; border-top: 1px solid #edf0f4; }
.notice-detail-error { margin: 0; color: #9d3838; }
</style>
