<script setup>
import { ref, computed, watch, onMounted, onUnmounted, provide } from 'vue'
import { api, saveSession, clearSession } from './api/client'
import { getPaperQuestionIndex, groupPaperQuestionsByModule } from './practice/paper-session'
import {
  getAnalysisSessionId,
  getGuestDestination,
  getRoleDestination,
  getPostAuthDestination,
  pageRoute,
  paperAnalysisPath
} from './auth/routes'
import NotificationBell from './components/NotificationBell.vue'
import PlatformSearch from './components/PlatformSearch.vue'
import AuthPage from './components/AuthPage.vue'
import ForgotPasswordPage from './components/ForgotPasswordPage.vue'
import ProfilePage from './components/ProfilePage.vue'
import AdminProfilePage from './components/AdminProfilePage.vue'
import CommunityPage from './components/CommunityPage.vue'
import ResourcesPage from './components/ResourcesPage.vue'
import PapersPage from './components/PapersPage.vue'
import ReportPage from './components/ReportPage.vue'
import PaperAnalysisPage from './components/PaperAnalysisPage.vue'
import PlanPage from './components/PlanPage.vue'
import PracticePage from './components/PracticePage.vue'
import DashboardPage from './components/DashboardPage.vue'
import AdminWorkbench from './components/AdminWorkbench.vue'
import AiAssistant from './components/AiAssistant.vue'
import {
  LayoutDashboard,
  BookOpen,
  CalendarDays,
  ChartNoAxesColumnIncreasing,
  FileText,
  MessageCircle,
  Bell,
  ChevronDown,
  ChevronRight,
  ArrowUpRight,
  Clock3,
  Flame,
  CircleCheck,
  Target,
  Sparkles,
  Play,
  Bookmark,
  Menu,
  X,
  GraduationCap,
  ClipboardList,
  Users,
  Shield,
  Plus,
  Check,
  Filter,
  Download,
  UserRound,
  BarChart3,
  KeyRound,
  LogOut,
  Camera,
  Mail,
  Phone
} from 'lucide-vue-next'

const active = ref('备考总览')
const authStatus = ref(localStorage.getItem('gongkao_token') ? 'checking' : 'guest')
const authVisible = computed(() => authStatus.value === 'guest')
const authMode = ref(
  window.location.pathname === '/register'
    ? '注册'
    : window.location.pathname === '/forgot-password'
      ? '找回密码'
      : '登录'
)
const authError = ref('')
const authCheckError = ref('')
const authNotice = ref('')
const authLoading = ref(false)
const resetForm = ref({
  account: '',
  role: 'STUDENT',
  code: '',
  newPassword: '',
  confirmPassword: ''
})
const resetSent = ref(false)
const resetLoading = ref(false)
const resetMessage = ref('')
const resetCountdown = ref(0)
let resetTimer = null
const pageError = ref('')
const currentUser = ref({
  name: '',
  email: '',
  phone: '',
  school: '',
  major: '',
  recoveryEmail: '',
  examTarget: '',
  targetArea: '',
  targetDate: '',
  dailyGoal: '3 小时',
  role: 'STUDENT'
})
const authForm = ref({
  name: '',
  email: '',
  password: '',
  confirmPassword: '',
  role: 'STUDENT',
  agree: true
})
const centerTab = ref('个人资料')
const showPasswordForm = ref(false)
const passwordForm = ref({ oldPassword: '', newPassword: '', recoveryPassword: '' })
const mobileOpen = ref(false)
const showChat = ref(false)
const chatInput = ref('')
const messages = ref([
  { role: 'ai', text: '你好！我是知行备考助手，可以帮你解析题目、梳理考点或制定复习计划。' }
])
const resourceItems = ref([])
const communityPosts = ref([])
const papers = ref([])
const favoriteResourceIds = ref([])
const showPostForm = ref(false)
const postForm = ref({ title: '', body: '', category: '行测讨论' })
const replyToPost = ref(null)
const replyText = ref('')
const visibleReplies = ref([])
const selectedPaper = ref(null)
const examInProgress = computed(() => Boolean(selectedPaper.value))
const isExamFullscreen = ref(Boolean(document.fullscreenElement))
const canEnterExamFullscreen = Boolean(document.fullscreenEnabled)
let ownsExamFullscreen = false
let paperStarting = false
let examChannel = null
const paperCategory = ref('全部')
const paperYear = ref('全部年份')
const resourceCategory = ref('全部')
const showResourceFavorites = ref(false)
const communityCategory = ref('全部')
const userRole = computed(() => (currentUser.value.role === 'ADMIN' ? '管理员端' : '用户端'))
const isAdmin = computed(() => currentUser.value.role === 'ADMIN')
const nav = computed(() =>
  currentUser.value.role !== 'ADMIN'
    ? [
        {
          items: [
            { name: '备考总览', icon: LayoutDashboard },
            { name: '题库练习', icon: BookOpen },
            { name: '备考计划', icon: CalendarDays },
            { name: '学习报告', icon: ChartNoAxesColumnIncreasing }
          ]
        },
        {
          group: '备考资源',
          items: [
            { name: '真题试卷', icon: FileText },
            { name: '资料课程', icon: GraduationCap },
            { name: '答疑交流', icon: MessageCircle }
          ]
        }
      ]
    : [
        {
          group: '工作台',
          items: [
            { name: '管理总览', icon: LayoutDashboard },
            { name: '用户学情', icon: ChartNoAxesColumnIncreasing }
          ]
        },
        {
          group: '内容管理',
          items: [
            { name: '题库管理', icon: BookOpen },
            { name: '资料管理', icon: GraduationCap },
            { name: '内容审核', icon: Shield }
          ]
        },
        {
          group: '平台运营',
          items: [
            { name: '用户管理', icon: Users },
            { name: '通知管理', icon: Bell }
          ]
        }
      ]
)
const questionIndex = ref(0)
const practiceUnread = ref(false)
const practiceSelectedAnswer = ref('')
const saved = ref([])
const practiceKeyword = ref('')
const resourceKeyword = ref('')
const currentSearchKeyword = computed(() => {
  if (active.value === '题库练习' && !selectedPaper.value) return practiceKeyword.value
  return active.value === '资料课程' ? resourceKeyword.value : ''
})
const category = ref('全部')
const practiceCategory = ref('全部')
const practicePage = ref(1)
const practiceTotal = ref(0)
const practiceSessions = ref([])
const paperRemainingSeconds = ref(0)
const paperDeadline = ref(0)
const paperFinishing = ref(false)
const paperResult = ref(null)
const analysisSessionId = ref(null)
const paperAnswers = ref({})
const paperDrafts = ref({})
const answerSubmitting = ref(false)
const paperTimeText = computed(
  () =>
    `${String(Math.floor(paperRemainingSeconds.value / 60)).padStart(2, '0')}:${String(paperRemainingSeconds.value % 60).padStart(2, '0')}`
)
let paperClock = null
const tab = ref('全部')
const questions = ref([])
const paperModules = computed(() => selectedPaper.value ? groupPaperQuestionsByModule(questions.value) : [])
const currentPaperModule = computed(() => paperModules.value.find((module) => module.indexes.includes(questionIndex.value)))
const paperModuleIndex = computed(() => currentPaperModule.value?.indexes.indexOf(questionIndex.value) ?? -1)
const nextPaperQuestionIndex = computed(() => currentPaperModule.value?.indexes[paperModuleIndex.value + 1])
let practiceRequestId = 0
let resourceRequestId = 0
const selectedAnswer = computed({
  get() {
    if (!selectedPaper.value) return practiceSelectedAnswer.value
    const id = questions.value[questionIndex.value]?.id
    return paperAnswers.value[id] ?? paperDrafts.value[id] ?? ''
  },
  set(answer) {
    if (!selectedPaper.value) {
      practiceSelectedAnswer.value = answer
      return
    }
    const id = questions.value[questionIndex.value]?.id
    if (id != null && !paperAnswers.value[id]) paperDrafts.value[id] = answer
  }
})
const practiceDone = ref(false)
const practiceSessionId = ref(null)
const answerResult = ref(null)
const tasks = ref([])
const plans = ref([])
const report = ref({ totals: {}, trend: [], weakAreas: [] })
const showTaskForm = ref(false)
const taskForm = ref({ title: '', subject: '行测', taskDate: localDate(), estimatedMinutes: 30 })
const questionCategories = ref([])
const questionFavorites = ref([])
const wrongMarked = ref([])
const activePlan = computed(() => plans.value[0] || null)
const completedTasks = computed(() => tasks.value.filter((task) => task.done).length)
const taskProgress = computed(() =>
  tasks.value.length ? Math.round((completedTasks.value / tasks.value.length) * 100) : 0
)
const reportTotals = computed(() => report.value.totals || {})
const accuracy = computed(() =>
  Number(reportTotals.value.questionCount)
    ? Math.round(
        (Number(reportTotals.value.correctCount) / Number(reportTotals.value.questionCount)) * 100
      )
    : 0
)
const weekTrend = computed(() =>
  Array.from({ length: 7 }, (_, index) => {
    const day = new Date()
    day.setDate(day.getDate() - 6 + index)
    const date = localDate(day)
    const record =
      report.value.trend?.find((item) => String(item.recordDate).slice(0, 10) === date) || {}
    return {
      date,
      label: ['日', '一', '二', '三', '四', '五', '六'][day.getDay()],
      minutes: Number(record.durationMinutes || 0) + Number(record.completedTaskMinutes || 0),
      questions: Number(record.questionCount || 0)
    }
  })
)
const maxTrendMinutes = computed(() => Math.max(1, ...weekTrend.value.map((day) => day.minutes)))
const filteredPapers = computed(() =>
  papers.value.filter(
    (item) =>
      (paperCategory.value === '全部' || item.examType === paperCategory.value) &&
      (paperYear.value === '全部年份' || String(item.examYear) === paperYear.value)
  )
)
const filteredResources = computed(() =>
  resourceItems.value.filter(
    (item) =>
      (resourceCategory.value === '全部' || item.subject === resourceCategory.value) &&
      (!showResourceFavorites.value || favoriteResourceIds.value.includes(item.id))
  )
)
const filteredPosts = computed(() =>
  communityPosts.value.filter(
    (item) => communityCategory.value === '全部' || item.category === communityCategory.value
  )
)
const daysUntilTarget = computed(() =>
  currentUser.value.targetDate
    ? Math.max(
        0,
        Math.ceil((new Date(`${currentUser.value.targetDate}T00:00:00`) - new Date()) / 86400000)
      )
    : null
)
const todayText = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long'
})
function localDate(date = new Date()) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
async function sendChat() {
  if (!chatInput.value.trim()) return
  const question = chatInput.value.trim()
  messages.value.push({ role: 'user', text: question })
  chatInput.value = ''
  try {
    const result = await api('/ai/chat', {
      method: 'POST',
      body: JSON.stringify({ message: question })
    })
    messages.value.push({ role: 'ai', text: result.reply })
  } catch (error) {
    messages.value.push({ role: 'ai', text: error.message })
  }
}
function nextQuestion() {
  if (!questions.value.length) return
  questionIndex.value = (questionIndex.value + 1) % questions.value.length
  selectedAnswer.value = ''
  practiceDone.value = false
  answerResult.value = null
}

function goToPaperQuestion(index) {
  if (!selectedPaper.value || !Number.isInteger(index) || index < 0 || index >= questions.value.length) return
  questionIndex.value = index
  window.scrollTo(0, 0)
}
function toggleSaved(item) {
  saved.value.includes(item)
    ? (saved.value = saved.value.filter((x) => x !== item))
    : saved.value.push(item)
}
function actionToast(text) {
  window.alert(text)
}
function showGuestRoute() {
  const destination = getGuestDestination(window.location.pathname, window.location.search)
  if (destination !== window.location.pathname) window.history.replaceState({}, '', destination)
  authMode.value =
    window.location.pathname === '/register'
      ? '注册'
      : window.location.pathname === '/forgot-password'
        ? '找回密码'
        : '登录'
  authStatus.value = 'guest'
}
function showAuthenticatedRoute() {
  const role = currentUser.value.role
  const requested = window.location.pathname
  const route = getRoleDestination(requested, role, { examInProgress: examInProgress.value })
  if (route.path !== window.location.pathname) window.history.replaceState({}, '', route.path)
  analysisSessionId.value = route.page === '逐题解析' ? getAnalysisSessionId(window.location.search) : null
  const changed = active.value !== route.page
  active.value = route.page
  authStatus.value = 'authenticated'
  if (!changed) loadPageData(route.page)
}
function openPaperAnalysis(sessionId) {
  const path = paperAnalysisPath(sessionId)
  if (path === '/reports' || examInProgress.value) return
  analysisSessionId.value = String(sessionId)
  window.history.pushState({}, '', path)
  active.value = '逐题解析'
  window.scrollTo(0, 0)
}
function switchAuthMode(mode) {
  if (mode === '找回密码') {
    resetForm.value = {
      account: authForm.value.email,
      role: authForm.value.role,
      code: '',
      newPassword: '',
      confirmPassword: ''
    }
    resetSent.value = false
    resetCountdown.value = 0
  }
  if (authMode.value === '找回密码' && mode === '登录') {
    authForm.value.email = resetForm.value.account
    authForm.value.role = resetForm.value.role
  }
  if (authMode.value === '找回密码' && mode !== '找回密码') {
    clearInterval(resetTimer)
    resetCountdown.value = 0
  }
  const redirect = getPostAuthDestination(window.location.search)
  const query = redirect === '/dashboard' ? '' : `?redirect=${encodeURIComponent(redirect)}`
  const path = mode === '注册' ? 'register' : mode === '找回密码' ? 'forgot-password' : 'login'
  window.history.pushState({}, '', `/${path}${query}`)
  authMode.value = mode
  authError.value = ''
  authNotice.value = ''
  resetMessage.value = ''
}
function startResetCountdown() {
  clearInterval(resetTimer)
  resetCountdown.value = 60
  resetTimer = setInterval(() => {
    resetCountdown.value--
    if (resetCountdown.value <= 0) clearInterval(resetTimer)
  }, 1000)
}
async function requestResetCode() {
  authError.value = ''
  resetMessage.value = ''
  if (!resetForm.value.account.trim()) {
    authError.value = '请输入注册邮箱或管理员账号'
    return
  }
  resetLoading.value = true
  try {
    await api('/auth/password-reset/request', {
      method: 'POST',
      body: JSON.stringify({ account: resetForm.value.account.trim(), role: resetForm.value.role })
    })
    resetSent.value = true
    resetMessage.value = '如果账号可找回，验证码已发送至绑定邮箱。'
    startResetCountdown()
  } catch (error) {
    authError.value = error.message
  } finally {
    resetLoading.value = false
  }
}
async function confirmResetPassword() {
  authError.value = ''
  resetMessage.value = ''
  if (resetForm.value.newPassword !== resetForm.value.confirmPassword) {
    authError.value = '两次输入的新密码不一致'
    return
  }
  resetLoading.value = true
  try {
    await api('/auth/password-reset/confirm', {
      method: 'POST',
      body: JSON.stringify({
        account: resetForm.value.account.trim(),
        role: resetForm.value.role,
        code: resetForm.value.code.trim(),
        newPassword: resetForm.value.newPassword
      })
    })
    const account = resetForm.value.account.trim()
    const role = resetForm.value.role
    switchAuthMode('登录')
    authForm.value.email = account
    authForm.value.role = role
    resetForm.value = {
      account: '',
      role: 'STUDENT',
      code: '',
      newPassword: '',
      confirmPassword: ''
    }
    resetSent.value = false
    clearInterval(resetTimer)
    resetCountdown.value = 0
    authNotice.value = '密码修改成功，请使用新密码登录。'
  } catch (error) {
    authError.value = error.message
  } finally {
    resetLoading.value = false
  }
}
function editResetAccount() {
  resetSent.value = false
  resetForm.value.code = ''
  resetMessage.value = ''
  authError.value = ''
  clearInterval(resetTimer)
  resetCountdown.value = 0
}
function handleLocationChange() {
  if (authStatus.value === 'guest') {
    showGuestRoute()
  } else if (authStatus.value === 'authenticated') {
    if (!examInProgress.value) {
      showAuthenticatedRoute()
      return
    }
    const examPath = pageRoute('题库练习')
    if (window.location.pathname !== examPath) window.history.pushState({}, '', examPath)
  }
}

async function enterAuthenticatedApp() {
  authStatus.value = 'checking'
  authCheckError.value = ''
  try {
    if (currentUser.value.role === 'STUDENT') await resumePaper()
    if (authStatus.value !== 'checking') return
    showAuthenticatedRoute()
    if (examInProgress.value && paperRemainingSeconds.value === 0) await finishPaper()
  } catch (error) {
    if (authStatus.value === 'checking') authCheckError.value = error.message
  }
}
async function submitAuth() {
  authError.value = ''
  authNotice.value = ''
  if (!authForm.value.email || !authForm.value.password) {
    authError.value = '请填写邮箱和密码'
    return
  }
  if (authMode.value === '注册') {
    if (!authForm.value.name.trim()) {
      authError.value = '请填写姓名'
      return
    }
    if (authForm.value.password.length < 6) {
      authError.value = '密码至少需要 6 位'
      return
    }
    if (authForm.value.password !== authForm.value.confirmPassword) {
      authError.value = '两次输入的密码不一致'
      return
    }
    if (!authForm.value.agree) {
      authError.value = '请先阅读并同意服务条款'
      return
    }
  }
  authLoading.value = true
  try {
    const path = authMode.value === '登录' ? '/auth/login' : '/auth/register'
    const payload =
      authMode.value === '登录'
        ? {
            email: authForm.value.email,
            password: authForm.value.password,
            role: authForm.value.role
          }
        : {
            email: authForm.value.email,
            password: authForm.value.password,
            name: authForm.value.name.trim()
          }
    const result = await api(path, { method: 'POST', body: JSON.stringify(payload) })
    saveSession(result.token, result.user)
    currentUser.value = { ...currentUser.value, ...result.user }
    window.history.replaceState({}, '', getPostAuthDestination(window.location.search))
    await enterAuthenticatedApp()
    authForm.value.password = ''
    authForm.value.confirmPassword = ''
  } catch (error) {
    authError.value = error.message
  } finally {
    authLoading.value = false
  }
}
async function loadPracticeQuestions() {
  const requestId = ++practiceRequestId
  const paper = selectedPaper.value
  const paperSessionId = paper ? practiceSessionId.value : null
  try {
    pageError.value = ''
    if (!paper && !questionCategories.value.length)
      questionCategories.value = await api('/questions/categories?practiceOnly=true')
    const selected = questionCategories.value.find((item) => item.name === practiceCategory.value)
    if (!paper && !selected && practiceCategory.value !== '全部') {
      practiceCategory.value = '全部'
      return
    }
    const params = new URLSearchParams({ page: practicePage.value, size: 20 })
    if (selected) params.set('categoryId', selected.id)
    if (practiceKeyword.value) params.set('keyword', practiceKeyword.value)
    const result = paper
      ? await api(`/papers/${paper.id}/questions`)
      : await api(`/questions?${params}`)
    const marks = await api('/users/me/question-marks')
    if (requestId !== practiceRequestId || active.value !== '题库练习' ||
      paperSessionId !== (selectedPaper.value ? practiceSessionId.value : null)) return
    practiceTotal.value = paper ? result.records.length : result.total
    questionFavorites.value = marks
      .filter((item) => item.markType === 'FAVORITE')
      .map((item) => item.questionId)
    wrongMarked.value = marks
      .filter((item) => item.markType === 'WRONG')
      .map((item) => item.questionId)
    const currentQuestionId = paper ? questions.value[questionIndex.value]?.id : undefined
    questions.value = (result.records || []).map((item) => ({
      id: item.id,
      type: item.categoryName,
      stem: item.stem,
      options: [item.optionA, item.optionB, item.optionC, item.optionD],
      answer: '',
      explain: ''
    }))
    questionIndex.value = paper
      ? getPaperQuestionIndex(questions.value, paperAnswers.value, currentQuestionId)
      : 0
    practiceSelectedAnswer.value = ''
    practiceDone.value = false
    if (!paper) practiceSessionId.value = null
    answerResult.value = null
    if (!paper) await loadReport()
  } catch (error) {
    if (requestId === practiceRequestId && active.value === '题库练习') pageError.value = error.message
  }
}
async function loadDashboard() {
  try {
    pageError.value = ''
    const [today, planList, summary] = await Promise.all([
      api('/plans/today'),
      api('/plans'),
      api('/reports/summary')
    ])
    tasks.value = today.map((item) => ({
      id: item.id,
      title: item.title,
      meta: item.subject || '备考任务',
      time: `约 ${item.estimatedMinutes} 分钟`,
      done: Boolean(item.completed)
    }))
    plans.value = planList
    report.value = summary
  } catch (error) {
    pageError.value = error.message
  }
}
async function loadReport() {
  try {
    report.value = await api('/reports/summary')
  } catch (error) {
    pageError.value = error.message
  }
}
async function loadPracticeSessions() {
  try {
    practiceSessions.value = await api('/practice/sessions')
  } catch (error) {
    pageError.value = error.message
  }
}
function changePracticePage(page) {
  practicePage.value = page
  loadPracticeQuestions()
}
async function loadPlan() {
  await loadDashboard()
}
async function loadPapers() {
  try {
    papers.value = await api('/papers?page=1&size=100')
    pageError.value = ''
  } catch (error) {
    pageError.value = error.message
  }
}
async function loadResources() {
  const requestId = ++resourceRequestId
  const params = new URLSearchParams()
  if (resourceKeyword.value) params.set('keyword', resourceKeyword.value)
  try {
    const [items, favorites] = await Promise.all([
      api(params.size ? `/resources?${params}` : '/resources'),
      api('/users/me/resource-favorites')
    ])
    if (requestId !== resourceRequestId || active.value !== '资料课程') return
    resourceItems.value = items
    favoriteResourceIds.value = favorites
    pageError.value = ''
  } catch (error) {
    if (requestId === resourceRequestId && active.value === '资料课程') pageError.value = error.message
  }
}
function applySearch(page, keyword) {
  const alreadyOnPage = active.value === page
  if (page === '题库练习') {
    const categoryChanged = practiceCategory.value !== '全部'
    practiceKeyword.value = keyword
    practiceCategory.value = '全部'
    practicePage.value = 1
    questions.value = []
    practiceTotal.value = 0
    if (alreadyOnPage && !categoryChanged) loadPracticeQuestions()
  } else {
    resourceKeyword.value = keyword
    resourceCategory.value = '全部'
    showResourceFavorites.value = false
    resourceItems.value = []
    if (alreadyOnPage) loadResources()
  }
  active.value = page
}
function clearSearchFilter() {
  if (active.value === '题库练习') {
    practiceKeyword.value = ''
    practicePage.value = 1
    questions.value = []
    practiceTotal.value = 0
    loadPracticeQuestions()
  } else {
    resourceKeyword.value = ''
    resourceItems.value = []
    loadResources()
  }
}
async function loadPosts() {
  try {
    communityPosts.value = await api('/community/posts?page=1&size=100')
    pageError.value = ''
  } catch (error) {
    pageError.value = error.message
  }
}
function setPaperDeadline(startedAt, duration) {
  paperDeadline.value =
    new Date(
      typeof startedAt === 'number' ? startedAt : String(startedAt).replace(' ', 'T')
    ).getTime() +
    Number(duration) * 60000
  paperRemainingSeconds.value = Math.max(0, Math.ceil((paperDeadline.value - Date.now()) / 1000))
}

async function enterExamFullscreen() {
  if (!canEnterExamFullscreen || document.fullscreenElement) return
  try {
    await document.documentElement.requestFullscreen()
    ownsExamFullscreen = document.fullscreenElement === document.documentElement
    if (!examInProgress.value && !paperStarting) exitExamFullscreen()
  } catch {
    // The full-page exam layout also works when the browser declines fullscreen.
  }
}

function updateExamFullscreen() {
  isExamFullscreen.value = Boolean(document.fullscreenElement)
}

function exitExamFullscreen() {
  if (!ownsExamFullscreen) return
  ownsExamFullscreen = false
  if (document.fullscreenElement === document.documentElement) document.exitFullscreen().catch(() => {})
}

async function startPaper(paper) {
  if (paperStarting || examInProgress.value) return
  paperStarting = true
  const fullscreen = enterExamFullscreen()
  try {
    const started = await api(`/practice/papers/${paper.id}/start`, { method: 'POST' })
    if (authStatus.value !== 'authenticated') return
    paperResult.value = null
    openPaperSession(paper, started)
    if (active.value === '题库练习') loadPracticeQuestions()
    else active.value = '题库练习'
    notifyExamTabs('started', started.sessionId)
  } catch (error) {
    pageError.value = error.message
  } finally {
    paperStarting = false
    if (!examInProgress.value) {
      await fullscreen
      exitExamFullscreen()
    }
  }
}

function openPaperSession(paper, session) {
  practiceSessionId.value = session.sessionId
  paperAnswers.value = Object.fromEntries((session.answers ?? []).map(({ questionId, selectedAnswer }) => [questionId, selectedAnswer]))
  paperDrafts.value = {}
  questions.value = []
  questionIndex.value = 0
  setPaperDeadline(session.startedAt, session.durationMinutes)
  mobileOpen.value = false
  showChat.value = false
  selectedPaper.value = paper
}

async function resumePaper() {
  const ongoing = await api('/practice/papers/active')
  if (authStatus.value !== 'checking') return
  if (!ongoing.sessionId) {
    if (examInProgress.value) clearPaperSession()
    return
  }
  openPaperSession({
    id: ongoing.paperId,
    title: ongoing.title,
    durationMinutes: ongoing.durationMinutes
  }, ongoing)
}

function clearPaperSession() {
  selectedPaper.value = null
  practiceSessionId.value = null
  paperDeadline.value = 0
  paperRemainingSeconds.value = 0
  paperAnswers.value = {}
  paperDrafts.value = {}
  exitExamFullscreen()
}

function notifyExamTabs(type, sessionId) {
  examChannel?.postMessage({ type, sessionId, account: currentUser.value.email })
}

function handleExamTabChange({ data }) {
  if (authStatus.value !== 'authenticated' || currentUser.value.role !== 'STUDENT' ||
      !data || data.account !== currentUser.value.email) return
  if (data.type === 'started' && (!examInProgress.value || practiceSessionId.value !== data.sessionId)) {
    enterAuthenticatedApp()
  }
  if (data.type === 'finished' && examInProgress.value && practiceSessionId.value === data.sessionId) {
    clearPaperSession()
    active.value = '学习报告'
  }
}

async function finishPaper() {
  if (!selectedPaper.value || paperFinishing.value || answerSubmitting.value) return
  const sessionId = practiceSessionId.value
  paperFinishing.value = true
  try {
    const result = await api(`/practice/sessions/${sessionId}/finish`, {
      method: 'POST'
    })
    if (practiceSessionId.value !== sessionId || !examInProgress.value) return
    paperResult.value = result
    clearPaperSession()
    notifyExamTabs('finished', sessionId)
    active.value = '学习报告'
  } catch (error) {
    pageError.value = error.message
  } finally {
    paperFinishing.value = false
  }
}
function leavePaper() {
  finishPaper()
}
async function toggleResourceFavorite(item) {
  try {
    const result = await api(`/resources/${item.id}/favorite`, { method: 'POST' })
    favoriteResourceIds.value = result.favorited
      ? [...favoriteResourceIds.value, item.id]
      : favoriteResourceIds.value.filter((id) => id !== item.id)
    pageError.value = ''
  } catch (error) {
    pageError.value = error.message
  }
}
async function openResource(item) {
  try {
    const url = item.fileUrl
    if (/^https?:\/\//.test(url)) {
      window.open(url, '_blank', 'noopener,noreferrer')
      return
    }
    if (!/^\/api\/uploads\/[a-f0-9-]{36}\.(pdf|docx|pptx|mp4|png|jpg|jpeg)$/.test(url))
      throw new Error('资料链接无效')
    const response = await fetch(url, {
      headers: { Authorization: `Bearer ${localStorage.getItem('gongkao_token')}` }
    })
    if (!response.ok) throw new Error('资料下载失败')
    const blobUrl = URL.createObjectURL(await response.blob())
    const link = document.createElement('a')
    link.href = blobUrl
    link.download = item.title
    link.click()
    setTimeout(() => URL.revokeObjectURL(blobUrl), 60000)
  } catch (error) {
    pageError.value = error.message
  }
}
async function publishPost() {
  try {
    await api('/community/posts', { method: 'POST', body: JSON.stringify(postForm.value) })
    postForm.value = { title: '', body: '', category: '行测讨论' }
    showPostForm.value = false
    await loadPosts()
    actionToast('问题已提交审核，审核通过后会出现在交流区')
  } catch (error) {
    pageError.value = error.message
  }
}
async function showReplies(post) {
  try {
    if (replyToPost.value === post.id) {
      replyToPost.value = null
      return
    }
    visibleReplies.value = await api(`/community/posts/${post.id}/replies`)
    replyToPost.value = post.id
    pageError.value = ''
  } catch (error) {
    pageError.value = error.message
  }
}
async function sendReply(post) {
  if (!replyText.value.trim()) return
  try {
    await api(`/community/posts/${post.id}/replies`, {
      method: 'POST',
      body: JSON.stringify({ body: replyText.value.trim() })
    })
    replyText.value = ''
    replyToPost.value = null
    await loadPosts()
  } catch (error) {
    pageError.value = error.message
  }
}
async function submitAnswer() {
  const question = questions.value[questionIndex.value]
  const answer = selectedAnswer.value
  const paper = selectedPaper.value
  if (!question || !answer || answerSubmitting.value || paperFinishing.value || (paper && paperAnswers.value[question.id])) return
  const sessionId = practiceSessionId.value
  answerSubmitting.value = true
  try {
    pageError.value = ''
    const result = await api('/practice/answer', {
      method: 'POST',
      body: JSON.stringify({
        sessionId,
        paperId: paper?.id,
        questionId: question.id,
        selectedAnswer: answer
      })
    })
    if (paper) {
      if (practiceSessionId.value !== sessionId || !selectedPaper.value) return
      paperAnswers.value[question.id] = answer
      delete paperDrafts.value[question.id]
      if (questions.value[questionIndex.value]?.id === question.id && nextPaperQuestionIndex.value != null) {
        goToPaperQuestion(nextPaperQuestionIndex.value)
      }
      return
    }
    if (selectedPaper.value || questions.value[questionIndex.value] !== question) return
    practiceSessionId.value = result.sessionId
    answerResult.value = result
    question.answer = result.answer
    question.explain = result.explanation
    practiceDone.value = true
    await loadReport()
  } catch (error) {
    pageError.value = error.message
  } finally {
    answerSubmitting.value = false
  }
}
async function markQuestion(type) {
  const question = questions.value[questionIndex.value]
  if (!question) return
  const list = type === 'FAVORITE' ? questionFavorites : wrongMarked
  const marked = list.value.includes(question.id)
  try {
    if (marked) await api(`/users/me/question-marks/${question.id}/${type}`, { method: 'DELETE' })
    else await api(`/questions/${question.id}/marks/${type}`, { method: 'POST' })
    list.value = marked
      ? list.value.filter((id) => id !== question.id)
      : [...list.value, question.id]
    pageError.value = ''
  } catch (error) {
    pageError.value = error.message
  }
}
async function saveProfile() {
  try {
    const body = {
      name: currentUser.value.name,
      phone: currentUser.value.phone,
      school: currentUser.value.school,
      major: currentUser.value.major
    }
    if (isAdmin.value) {
      body.recoveryEmail = currentUser.value.recoveryEmail
      body.currentPassword = passwordForm.value.recoveryPassword
    }
    const result = await api('/users/me', { method: 'PUT', body: JSON.stringify(body) })
    currentUser.value = { ...currentUser.value, ...result }
    passwordForm.value.recoveryPassword = ''
    pageError.value = ''
    window.alert('个人资料已保存')
  } catch (error) {
    pageError.value = error.message
  }
}
async function saveGoal() {
  try {
    const result = await api('/users/me', {
      method: 'PUT',
      body: JSON.stringify({
        examTarget: currentUser.value.examTarget,
        targetArea: currentUser.value.targetArea,
        targetDate: currentUser.value.targetDate,
        dailyGoal: currentUser.value.dailyGoal
      })
    })
    currentUser.value = { ...currentUser.value, ...result }
    pageError.value = ''
    window.alert('备考目标已更新')
  } catch (error) {
    pageError.value = error.message
  }
}
async function changePassword() {
  try {
    await api('/users/me/password', {
      method: 'PUT',
      body: JSON.stringify({
        oldPassword: passwordForm.value.oldPassword,
        newPassword: passwordForm.value.newPassword
      })
    })
    const previousRole = currentUser.value.role
    logout()
    authForm.value.role = previousRole
    authNotice.value = '密码已更新，请重新登录。'
  } catch (error) {
    pageError.value = error.message
  }
}
async function toggleTask(task) {
  const next = !task.done
  try {
    await api(`/plans/tasks/${task.id}`, {
      method: 'PATCH',
      body: JSON.stringify({ completed: next })
    })
    task.done = next
    await loadReport()
  } catch (error) {
    pageError.value = error.message
  }
}
async function createTask() {
  if (!activePlan.value) {
    pageError.value = '请先创建备考计划'
    return
  }
  if (!taskForm.value.title.trim()) {
    pageError.value = '请填写任务名称'
    return
  }
  try {
    await api(`/plans/${activePlan.value.id}/tasks`, {
      method: 'POST',
      body: JSON.stringify({ ...taskForm.value, title: taskForm.value.title.trim() })
    })
    showTaskForm.value = false
    taskForm.value = { title: '', subject: '行测', taskDate: localDate(), estimatedMinutes: 30 }
    await loadDashboard()
  } catch (error) {
    pageError.value = error.message
  }
}
function exportReport() {
  const rows = [
    ['指标', '数值'],
    ['已完成任务预计分钟', reportTotals.value.completedTaskMinutes || 0],
    ['累计练习题数', reportTotals.value.questionCount || 0],
    ['累计答对题数', reportTotals.value.correctCount || 0],
    ['练习正确率', `${accuracy.value}%`],
    ['已完成任务数', reportTotals.value.completedTaskCount || 0],
    ['模块', '练习题数', '正确率'],
    ...(report.value.weakAreas || []).map((item) => [
      item.categoryName,
      item.answered,
      `${item.accuracy}%`
    ])
  ]
  const csv =
    '\uFEFF' +
    rows
      .map((row) => row.map((value) => `"${String(value).replaceAll('"', '""')}"`).join(','))
      .join('\r\n')
  const link = document.createElement('a')
  link.href = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }))
  link.download = `学习报告-${localDate()}.csv`
  link.click()
  URL.revokeObjectURL(link.href)
}
function logout() {
  clearSession()
  showGuestRoute()
  authError.value = ''
  active.value = '备考总览'
  mobileOpen.value = false
  showChat.value = false
  practiceUnread.value = false
  practiceKeyword.value = ''
  resourceKeyword.value = ''
  clearPaperSession()
  paperResult.value = null
  currentUser.value = {
    name: '',
    email: '',
    phone: '',
    school: '',
    major: '',
    recoveryEmail: '',
    examTarget: '',
    targetArea: '',
    targetDate: '',
    dailyGoal: '3 小时',
    role: 'STUDENT'
  }
  questions.value = []
  tasks.value = []
  plans.value = []
  report.value = { totals: {}, trend: [], weakAreas: [] }
  authForm.value = {
    name: '',
    email: '',
    password: '',
    confirmPassword: '',
    role: 'STUDENT',
    agree: true
  }
  passwordForm.value = { oldPassword: '', newPassword: '', recoveryPassword: '' }
}
function handleSessionExpired() {
  logout()
  authError.value = '登录已失效，请重新登录'
}
onMounted(async () => {
  paperClock = setInterval(() => {
    if (selectedPaper.value && paperDeadline.value) {
      paperRemainingSeconds.value = Math.max(
        0,
        Math.ceil((paperDeadline.value - Date.now()) / 1000)
      )
      if (paperRemainingSeconds.value === 0) finishPaper()
    }
  }, 1000)
  window.addEventListener('gongkao:session-expired', handleSessionExpired)
  window.addEventListener('popstate', handleLocationChange)
  document.addEventListener('fullscreenchange', updateExamFullscreen)
  if (typeof BroadcastChannel !== 'undefined') {
    examChannel = new BroadcastChannel('gongkao-paper-session')
    examChannel.addEventListener('message', handleExamTabChange)
  }
  if (!localStorage.getItem('gongkao_token')) {
    showGuestRoute()
    return
  }
  try {
    const user = await api('/auth/me')
    currentUser.value = { ...currentUser.value, ...user }
    localStorage.setItem('gongkao_user', JSON.stringify(user))
    await enterAuthenticatedApp()
  } catch {
    if (authStatus.value !== 'guest') handleSessionExpired()
  }
})
onUnmounted(() => {
  clearInterval(paperClock)
  clearInterval(resetTimer)
  window.removeEventListener('gongkao:session-expired', handleSessionExpired)
  window.removeEventListener('popstate', handleLocationChange)
  document.removeEventListener('fullscreenchange', updateExamFullscreen)
  examChannel?.close()
})
function loadPageData(value) {
  if (value === '备考总览' || value === '备考计划') loadDashboard()
  if (value === '学习报告' || (value === '个人中心' && !isAdmin.value)) {
    loadReport()
    if (value === '学习报告') loadPracticeSessions()
  }
  if (value === '题库练习') loadPracticeQuestions()
  if (value === '真题试卷') loadPapers()
  if (value === '资料课程') loadResources()
  if (value === '答疑交流') loadPosts()
}
watch([active, practiceCategory], ([value, currentCategory], [previousPage, previousCategory]) => {
  if (authStatus.value !== 'authenticated') return
  const categoryChanged = currentCategory !== previousCategory
  if (categoryChanged) practicePage.value = 1
  if (value === previousPage) {
    if (categoryChanged && value === '题库练习' && !selectedPaper.value) loadPracticeQuestions()
    return
  }
  const route = getRoleDestination(pageRoute(value), currentUser.value.role, { examInProgress: examInProgress.value })
  if (route.page !== value) {
    active.value = route.page
    return
  }
  if (window.location.pathname !== route.path) window.history.pushState({}, '', route.path)
  pageError.value = ''
  loadPageData(value)
})
provide('platform', {
  active,
  authStatus,
  authVisible,
  authMode,
  authError,
  authLoading,
  pageError,
  currentUser,
  authForm,
  centerTab,
  showPasswordForm,
  passwordForm,
  mobileOpen,
  showChat,
  chatInput,
  messages,
  resourceItems,
  communityPosts,
  papers,
  favoriteResourceIds,
  showPostForm,
  postForm,
  replyToPost,
  replyText,
  visibleReplies,
  selectedPaper,
  paperCategory,
  paperYear,
  resourceCategory,
  showResourceFavorites,
  communityCategory,
  userRole,
  questionIndex,
  practiceUnread,
  selectedAnswer,
  saved,
  category,
  practiceCategory,
  practicePage,
  practiceTotal,
  practiceSessions,
  paperRemainingSeconds,
  paperDeadline,
  paperFinishing,
  canEnterExamFullscreen,
  isExamFullscreen,
  enterExamFullscreen,
  paperAnswers,
  paperModules,
  currentPaperModule,
  paperModuleIndex,
  nextPaperQuestionIndex,
  answerSubmitting,
  paperResult,
  paperTimeText,
  tab,
  questions,
  practiceDone,
  practiceSessionId,
  answerResult,
  tasks,
  plans,
  report,
  showTaskForm,
  taskForm,
  questionCategories,
  questionFavorites,
  wrongMarked,
  activePlan,
  completedTasks,
  taskProgress,
  reportTotals,
  accuracy,
  weekTrend,
  maxTrendMinutes,
  filteredPapers,
  filteredResources,
  filteredPosts,
  daysUntilTarget,
  todayText,
  localDate,
  sendChat,
  nextQuestion,
  goToPaperQuestion,
  toggleSaved,
  actionToast,
  showGuestRoute,
  showAuthenticatedRoute,
  switchAuthMode,
  handleLocationChange,
  submitAuth,
  loadPracticeQuestions,
  loadDashboard,
  loadReport,
  loadPracticeSessions,
  changePracticePage,
  loadPlan,
  loadPapers,
  loadResources,
  loadPosts,
  startPaper,
  finishPaper,
  leavePaper,
  toggleResourceFavorite,
  openResource,
  publishPost,
  showReplies,
  sendReply,
  submitAnswer,
  markQuestion,
  saveProfile,
  saveGoal,
  changePassword,
  toggleTask,
  createTask,
  exportReport,
  logout,
  handleSessionExpired,
  loadPageData
})
</script>

<template>
  <div v-if="authStatus==='checking'" class="auth-screen auth-checking">
    <div class="brand-mark"><BookOpen :size="24" /></div>
    <b>{{ authCheckError ? '无法确认考试状态' : '正在验证登录和考试状态…' }}</b>
    <p v-if="authCheckError" class="auth-error" role="alert">{{ authCheckError }}</p>
    <button v-if="authCheckError" type="button" class="outline-button" @click="enterAuthenticatedApp">重试</button>
  </div>
  <AuthPage v-else-if="authVisible && authMode!=='找回密码'" :mode="authMode" :form="authForm" :error="authError" :notice="authNotice" @submit="submitAuth" @switch="switchAuthMode" @forgot="switchAuthMode('找回密码')" />
  <ForgotPasswordPage v-else-if="authVisible" :form="resetForm" :sent="resetSent" :loading="resetLoading" :countdown="resetCountdown" :error="authError" :message="resetMessage" @request="requestResetCode" @confirm="confirmResetPassword" @back="switchAuthMode('登录')" @edit-account="editResetAccount" />
  <div v-else class="app-shell" :class="{ 'admin-shell': isAdmin, 'exam-shell': examInProgress }">
    <aside v-if="!examInProgress" class="sidebar" :class="{ 'sidebar-open': mobileOpen }">
      <div class="brand"><div class="brand-mark"><component :is="isAdmin ? Shield : BookOpen" :size="20" /></div><div><b>知行</b><span>{{ isAdmin ? '平台管理后台' : '高校公考备考平台' }}</span></div><button class="close-mobile" @click="mobileOpen=false"><X /></button></div>
      <div class="workspace static"><div class="campus-icon"><component :is="isAdmin ? Shield : GraduationCap" :size="19" /></div><div><strong>{{ isAdmin ? '管理员工作台' : `${currentUser.school || '高校平台'} · ${userRole}` }}</strong><small>{{ isAdmin ? '内容与用户管理' : '当前账号权限' }}</small></div></div>
      <nav v-for="section in nav" :key="section.items[0].name" class="nav-group">
        <div v-if="section.group" class="group-title">{{ section.group }}</div>
        <button v-for="item in section.items" :key="item.name" class="nav-item" :class="{ selected: active === item.name }" @click="active = item.name; mobileOpen = false">
          <component :is="item.icon" :size="18" />
          <span>{{ item.name }}</span>
          <span v-if="item.name === '题库练习' && practiceUnread" class="nav-dot"></span>
        </button>
      </nav>
      <div class="sidebar-spacer"></div><div v-if="currentUser.role!=='ADMIN'" class="side-tip"><div class="tip-icon"><Sparkles :size="17" /></div><b>让备考更有方向</b><p>坚持完成每日计划，离目标再近一点。</p><button @click="active='备考计划'">查看我的计划 <ArrowUpRight :size="14" /></button></div>
      <button v-if="isAdmin" class="profile admin-profile-link" @click="active='账号设置'"><div class="avatar">{{ currentUser.name?.slice(0,1) || '管' }}</div><div class="profile-text"><b>{{ currentUser.name }}</b><small>平台管理员 · 账号设置</small></div><ChevronRight :size="16" /></button>
      <button v-else type="button" class="profile user-profile-link" @click="active = '个人中心'; mobileOpen = false">
        <span class="avatar" aria-hidden="true">{{ currentUser.name?.slice(0, 1) || '学' }}</span>
        <span class="profile-text"><b>{{ currentUser.name }}</b><small>备考进行中</small></span>
        <ChevronRight :size="16" aria-hidden="true" />
      </button>
    </aside>
    <div v-if="!examInProgress && mobileOpen" class="scrim" @click="mobileOpen=false"></div>
    <main class="main-area">
      <header v-if="!examInProgress" class="topbar">
        <button class="mobile-menu" @click="mobileOpen = true"><Menu /></button>
        <div class="breadcrumbs">
          <b>{{ isAdmin ? '管理后台' : active }}</b>
        </div>
        <div class="top-actions">
          <PlatformSearch v-if="!isAdmin" @select="applySearch" />
          <NotificationBell v-if="!isAdmin" @navigate="active = $event" @practice-unread="practiceUnread = $event" />
          <span v-if="isAdmin" class="admin-header-role"><Shield :size="14" />管理员</span>
          <button class="top-avatar" :aria-label="isAdmin ? '打开账号设置' : '打开个人中心'" @click="active = isAdmin ? '账号设置' : '个人中心'">{{ currentUser.name?.slice(0, 1) || '管' }}</button>
        </div>
      </header>
      <div class="content">
        <section v-if="!isAdmin && !examInProgress && active === '备考总览'" class="welcome-row">
          <div>
            <h1>早上好，{{ currentUser.name }}</h1>
            <p>把每一次练习，都变成进步。</p>
          </div>
          <button class="date-pill"><CalendarDays :size="16"/> {{ todayText }}</button>
        </section>
        <div v-if="pageError" class="page-error">{{ pageError }} <button @click="pageError=''">关闭</button></div>
        <div v-if="currentSearchKeyword" class="search-filter">
          <span>搜索：{{ currentSearchKeyword }}</span>
          <button type="button" class="outline-button" @click="clearSearchFilter">清除搜索筛选</button>
        </div>
        <PracticePage v-if="examInProgress || active==='题库练习'" />
        <DashboardPage v-else-if="active==='备考总览'" />
        <PlanPage v-else-if="active==='备考计划'" />
        <ReportPage v-else-if="active==='学习报告'" @review="openPaperAnalysis" />
        <PaperAnalysisPage v-else-if="active==='逐题解析'" :session-id="analysisSessionId" @back="active='学习报告'" />
        <PapersPage v-else-if="active==='真题试卷'" />
        <ResourcesPage v-else-if="active==='资料课程'" />
        <CommunityPage v-else-if="active==='答疑交流'" />
        <AdminProfilePage v-else-if="isAdmin && active==='账号设置'" :current-user="currentUser" :password-form="passwordForm" :show-password-form="showPasswordForm" @logout="logout" @save-profile="saveProfile" @change-password="changePassword" @toggle-password="showPasswordForm=!showPasswordForm" />
        <ProfilePage v-else-if="active==='个人中心'" :current-user="currentUser" :report-totals="reportTotals" :accuracy="accuracy" :user-role="userRole" :password-form="passwordForm" :show-password-form="showPasswordForm" @logout="logout" @save-profile="saveProfile" @save-goal="saveGoal" @change-password="changePassword" @toggle-password="showPasswordForm=!showPasswordForm" />
        <AdminWorkbench v-else-if="['用户学情','题库管理','资料管理','通知管理','用户管理','内容审核','管理总览'].includes(active)" :page="active" @navigate="active=$event" />
        <footer v-if="!examInProgress">{{ isAdmin ? '知行 · 平台管理后台' : '知行 · 面向高校的考公备考一体化服务平台' }} <span v-if="!isAdmin">让每一份努力，都有迹可循。</span></footer>
      </div>
    </main>
    <AiAssistant
      v-if="!isAdmin && !examInProgress"
      v-model:open="showChat"
      v-model:input="chatInput"
      :messages="messages"
      @send="sendChat"
    />
  </div>
</template>

<style scoped>
.search-filter {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
  color: #536074;
  font-size: 13px;
}
.search-filter span { min-width: 0; overflow-wrap: anywhere; }
.search-filter button { flex-shrink: 0; }
</style>
