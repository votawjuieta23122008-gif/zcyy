<script setup>
import { ref, watch } from 'vue'
import { api } from '../api/client'
import { ArrowUpRight, Bell, BookOpen, GraduationCap, ShieldCheck, Users } from 'lucide-vue-next'

const props = defineProps({ page: { type: String, required: true } })
const emit = defineEmits(['navigate'])
const dashboardCards = [
  { key: 'users', label: '用户账号', icon: Users, page: '用户管理' },
  { key: 'questions', label: '题库题目', icon: BookOpen, page: '题库管理' },
  { key: 'resources', label: '课程资料', icon: GraduationCap, page: '资料管理' },
  { key: 'pendingContent', label: '待审核帖子', icon: ShieldCheck, page: '内容审核' }
]
const rows = ref([])
const overview = ref({})
const categories = ref([])
const error = ref('')
const success = ref('')
const editingId = ref(null)
const question = ref(emptyQuestion())
const resource = ref(emptyResource())
const notice = ref({ title: '', body: '', target: '备考总览' })
function emptyQuestion() {
  return {
    categoryId: '',
    stem: '',
    optionA: '',
    optionB: '',
    optionC: '',
    optionD: '',
    answer: 'A',
    explanation: '',
    status: 'PUBLISHED'
  }
}
function emptyResource() {
  return {
    title: '',
    description: '',
    resourceType: 'DOCUMENT',
    subject: '行测',
    fileUrl: '',
    status: 'PUBLISHED'
  }
}
async function load() {
  error.value = ''
  try {
    if (props.page === '管理总览') overview.value = await api('/admin/overview')
    else if (props.page === '题库管理') {
      rows.value = await api('/admin/questions')
      categories.value = await api('/questions/categories')
    } else if (props.page === '资料管理') rows.value = await api('/admin/resources')
    else if (props.page === '用户管理') rows.value = await api('/admin/users')
    else if (props.page === '用户学情') rows.value = await api('/admin/students')
    else if (props.page === '内容审核') rows.value = await api('/admin/community/pending')
    else if (props.page === '通知管理') rows.value = await api('/admin/notices')
  } catch (e) {
    error.value = e.message
  }
}
watch(() => props.page, load, { immediate: true })
async function saveQuestion() {
  try {
    if (!question.value.categoryId) throw new Error('请选择题目分类')
    const path = editingId.value ? `/admin/questions/${editingId.value}` : '/admin/questions'
    await api(path, {
      method: editingId.value ? 'PUT' : 'POST',
      body: JSON.stringify(question.value)
    })
    question.value = emptyQuestion()
    editingId.value = null
    success.value = '题目已保存'
    await load()
  } catch (e) {
    error.value = e.message
  }
}
async function saveResource() {
  try {
    const path = editingId.value ? `/admin/resources/${editingId.value}` : '/admin/resources'
    await api(path, {
      method: editingId.value ? 'PUT' : 'POST',
      body: JSON.stringify(resource.value)
    })
    resource.value = emptyResource()
    editingId.value = null
    success.value = '资料已保存'
    await load()
  } catch (e) {
    error.value = e.message
  }
}
async function publishNotice() {
  try {
    await api('/admin/notices', { method: 'POST', body: JSON.stringify(notice.value) })
    notice.value = { title: '', body: '', target: '备考总览' }
    success.value = '通知已发布'
    error.value = ''
    await load()
  } catch (e) {
    error.value = e.message
  }
}
async function setEnabled(row) {
  try {
    await api(`/admin/users/${row.id}/enabled`, {
      method: 'PATCH',
      body: JSON.stringify({ enabled: !row.enabled })
    })
    await load()
  } catch (e) {
    error.value = e.message
  }
}
async function moderate(row, status) {
  try {
    await api(`/admin/community/posts/${row.id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status })
    })
    await load()
  } catch (e) {
    error.value = e.message
  }
}
function editQuestion(row) {
  editingId.value = row.id
  question.value = { ...row }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
function editResource(row) {
  editingId.value = row.id
  resource.value = { ...row }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
async function importQuestions(event) {
  const file = event.target.files?.[0]
  if (!file) return
  try {
    const items = JSON.parse(await file.text())
    if (!Array.isArray(items)) throw new Error('文件内容应为题目数组')
    const result = await api('/admin/questions/batch', {
      method: 'POST',
      body: JSON.stringify(items)
    })
    success.value = `已导入 ${result.imported} 道题`
    await load()
  } catch (e) {
    error.value = e.message
  }
  event.target.value = ''
}
async function uploadResourceFile(event) {
  const file = event.target.files?.[0]
  if (!file) return
  try {
    const form = new FormData()
    form.append('file', file)
    const result = await api('/admin/resources/upload', { method: 'POST', body: form })
    resource.value.fileUrl = result.url
    success.value = '文件已上传，请保存资料信息'
  } catch (e) {
    error.value = e.message
  }
}
</script>

<template>
  <section class="page-layout admin-workbench">
    <div class="page-toolbar"><div><h2>{{ page }}</h2><p>{{ page === '管理总览' ? '查看平台运营情况与待办事项' : '管理平台数据与内容' }}</p></div></div>
    <p v-if="error" class="page-error">{{ error }} <button @click="error=''">关闭</button></p>
    <p v-if="success" class="admin-success">{{ success }}</p>
    <div v-if="page === '管理总览'" class="admin-overview">
      <div class="admin-overview-hero">
        <div><span class="admin-eyebrow">管理工作台</span><h3>平台运营一览</h3><p>管理用户与学习内容，及时处理待审核帖子。</p></div>
        <button @click="emit('navigate', '内容审核')">查看待审核内容 <ArrowUpRight :size="15" /></button>
      </div>
      <div class="admin-metric-grid">
        <button v-for="card in dashboardCards" :key="card.key" class="admin-metric-card" @click="emit('navigate', card.page)">
          <span class="admin-metric-icon"><component :is="card.icon" :size="18" /></span>
          <span class="admin-metric-label">{{ card.label }}</span><strong>{{ overview[card.key] ?? '—' }}</strong>
          <span class="admin-metric-link">进入{{ card.page }} <ArrowUpRight :size="13" /></span>
        </button>
      </div>
      <div class="admin-shortcuts"><b>常用操作</b><button @click="emit('navigate', '题库管理')"><BookOpen :size="16" />维护题库</button><button @click="emit('navigate', '资料管理')"><GraduationCap :size="16" />管理资料</button><button @click="emit('navigate', '通知管理')"><Bell :size="16" />发布通知</button></div>
    </div>
    <template v-else-if="page==='题库管理'">
      <form class="panel admin-editor" @submit.prevent="saveQuestion"><h3>{{ editingId?'编辑题目':'新建题目' }}</h3><select v-model="question.categoryId" required><option value="" disabled>选择分类</option><option v-for="item in categories" :key="item.id" :value="item.id">{{ item.name }}</option></select><textarea v-model="question.stem" required placeholder="题干" rows="3"/><div class="admin-grid"><input v-for="key in ['optionA','optionB','optionC','optionD']" :key="key" v-model="question[key]" required :placeholder="key"/></div><textarea v-model="question.explanation" required placeholder="答案解析" rows="2"/><div class="admin-grid"><label>正确答案 <select v-model="question.answer"><option v-for="a in ['A','B','C','D']" :key="a">{{ a }}</option></select></label><label>状态 <select v-model="question.status"><option value="PUBLISHED">已发布</option><option value="HIDDEN">已下架</option></select></label></div><button class="primary-button" type="submit">保存题目</button></form>
      <div class="panel admin-editor"><label>批量导入 JSON 题目文件（每次最多 100 道）<input type="file" accept=".json,application/json" @change="importQuestions"/></label><small>字段：categoryId、stem、optionA～optionD、answer、explanation、status。</small></div>
      <article v-for="row in rows" :key="row.id" class="panel admin-list-row"><div><b>#{{ row.id }} {{ row.stem }}</b><small>{{ row.status==='PUBLISHED'?'已发布':'已下架' }} · 答案 {{ row.answer }}</small></div><button class="outline-button" @click="editQuestion(row)">编辑</button></article>
    </template>
    <template v-else-if="page==='资料管理'">
      <form class="panel admin-editor" @submit.prevent="saveResource"><h3>{{ editingId?'编辑资料':'新建资料' }}</h3><input v-model="resource.title" required placeholder="资料标题"/><textarea v-model="resource.description" required placeholder="资料简介" rows="2"/><div class="admin-grid"><input v-model="resource.subject" required placeholder="学科"/><input v-model="resource.fileUrl" placeholder="资料链接或上传后的路径"/><select v-model="resource.resourceType"><option value="DOCUMENT">文档</option><option value="VIDEO">视频</option></select><select v-model="resource.status"><option value="PUBLISHED">已发布</option><option value="HIDDEN">已下架</option></select></div><label>上传资料文件（最多 20 MB）<input type="file" accept=".pdf,.docx,.pptx,.mp4,.png,.jpg,.jpeg" @change="uploadResourceFile"/></label><button class="primary-button" type="submit">保存资料</button></form>
      <article v-for="row in rows" :key="row.id" class="panel admin-list-row"><div><b>{{ row.title }}</b><small>{{ row.subject }} · {{ row.status==='PUBLISHED'?'已发布':'已下架' }}</small></div><button class="outline-button" @click="editResource(row)">编辑</button></article>
    </template>
    <template v-else-if="page==='通知管理'"><form class="panel admin-editor" @submit.prevent="publishNotice"><h3>发布通知</h3><input v-model="notice.title" required maxlength="160" placeholder="通知标题"/><textarea v-model="notice.body" required maxlength="5000" rows="4" placeholder="通知内容"/><label>关联页面 <select v-model="notice.target"><option v-for="name in ['备考总览','题库练习','备考计划','学习报告','真题试卷','资料课程','答疑交流']" :key="name">{{ name }}</option></select></label><button class="primary-button" type="submit">发布通知</button></form><article v-for="row in rows" :key="row.id" class="panel admin-list-row"><div><b>{{ row.title }}</b><small>{{ row.body }} · {{ row.target }} · {{ String(row.publishedAt).slice(0, 10) }}</small></div></article></template>
    <template v-else-if="page==='用户管理'"><article v-for="row in rows" :key="row.id" class="panel admin-list-row"><div><b>{{ row.name }}（{{ row.email }}）</b><small>{{ row.role === 'ADMIN' ? '管理员' : '普通用户' }} · {{ row.enabled?'已启用':'已停用' }}</small></div><button class="outline-button" :disabled="row.email==='admin'" @click="setEnabled(row)">{{ row.enabled?'停用':'启用' }}</button></article><p v-if="!rows.length" class="panel empty-state">暂无用户账号</p></template>
    <template v-else-if="page==='用户学情'"><article v-for="row in rows" :key="row.id" class="panel admin-list-row"><div><b>{{ row.name }} · {{ row.school || '未填写高校' }}</b><small>{{ row.major || '未填写专业' }} · 练习 {{ row.questionCount }} 题 · 学习 {{ row.studyMinutes }} 分钟</small></div></article><p v-if="!rows.length" class="panel empty-state">暂无用户数据</p></template>
    <template v-else-if="page==='内容审核'"><p v-if="!rows.length" class="panel empty-state">暂无待审核内容</p><article v-for="row in rows" :key="row.id" class="panel admin-list-row"><div><b>{{ row.title }}</b><small>{{ row.author }} · {{ row.body }}</small></div><button class="outline-button" @click="moderate(row,'PUBLISHED')">通过</button><button class="outline-button" @click="moderate(row,'HIDDEN')">驳回</button></article></template>
  </section>
</template>
