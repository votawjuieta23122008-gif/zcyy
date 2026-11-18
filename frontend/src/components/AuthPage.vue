<script setup>
import { BookOpen, Sparkles, Check, KeyRound, UserRound, Mail, ArrowUpRight, GraduationCap, ShieldCheck } from 'lucide-vue-next'

const props = defineProps({ mode: String, form: Object, error: String, notice: String })
const emit = defineEmits(['submit', 'switch', 'forgot'])
function submitAuth() { emit('submit') }
function switchAuthMode(value) { emit('switch', value) }
function actionToast(message) { window.alert(message) }
</script>

<template>
  <div class="auth-screen">
    <div class="auth-brand">
      <div class="brand-mark"><BookOpen :size="20" /></div>
      <div><b>知行</b><span>高校公考备考平台</span></div>
    </div>
    <div class="auth-layout">
      <section class="auth-intro">
        <div class="auth-orbit orbit-one"></div>
        <div class="auth-orbit orbit-two"></div>
        <div class="auth-intro-copy">
          <span class="auth-kicker"><Sparkles :size="14" /> 让备考更有方向</span>
          <h1>每一份努力<br />都离目标更近一步</h1>
          <p>为高校学子打造的一体化公考备考空间<br />规划、练习、复盘，陪你稳步前行。</p>
          <div class="auth-feature"><span><Check :size="14" /></span>个性化备考计划</div>
          <div class="auth-feature"><span><Check :size="14" /></span>行测申论一站式练习</div>
          <div class="auth-feature"><span><Check :size="14" /></span>学习进度清晰可见</div>
        </div>
        <div class="auth-illustration">
          <div class="auth-blob"></div><div class="auth-book book-a"></div>
          <div class="auth-book book-b"></div><div class="auth-book book-c"></div>
          <div class="auth-spark">✦</div>
        </div>
      </section>
      <section class="auth-form-wrap">
        <form class="auth-form" @submit.prevent="submitAuth">
          <div class="auth-mobile-brand"><div class="brand-mark"><BookOpen :size="18" /></div><b>知行</b></div>
          <div class="auth-heading">
            <span class="auth-form-icon"><KeyRound :size="19" /></span>
            <h2>{{ mode === '登录' ? '欢迎回来' : '创建你的账号' }}</h2>
            <p>{{ mode === '注册' ? '注册用户账号，开启个性化备考旅程' : form.role === 'ADMIN' ? '登录管理员端，管理平台内容' : '登录用户端，继续你的备考计划' }}</p>
          </div>
          <fieldset v-if="mode === '登录'" class="auth-role-select">
            <legend>选择登录身份</legend>
            <div class="auth-role-options">
              <label :class="{ selected: form.role === 'STUDENT' }">
                <input v-model="form.role" type="radio" name="login-role" value="STUDENT" />
                <UserRound :size="17" /><span><b>用户端</b><small>备考学习与练习</small></span>
              </label>
              <label :class="{ selected: form.role === 'ADMIN' }">
                <input v-model="form.role" type="radio" name="login-role" value="ADMIN" />
                <ShieldCheck :size="17" /><span><b>管理员端</b><small>平台内容与用户管理</small></span>
              </label>
            </div>
          </fieldset>
          <label v-if="mode === '注册'" class="auth-field">
            <span>姓名</span><div><UserRound :size="16" /><input v-model="form.name" placeholder="请输入姓名" autocomplete="name" /></div>
          </label>
          <label class="auth-field">
            <span>{{ mode === '登录' && form.role === 'ADMIN' ? '管理员账号或邮箱' : '邮箱' }}</span>
            <div><Mail :size="16" /><input v-model="form.email" :type="mode === '注册' ? 'email' : 'text'" :placeholder="mode === '登录' && form.role === 'ADMIN' ? '请输入管理员账号或邮箱' : '请输入邮箱'" autocomplete="username" /></div>
          </label>
          <label class="auth-field">
            <span>密码</span><div><KeyRound :size="16" /><input v-model="form.password" type="password" placeholder="请输入密码" autocomplete="current-password" /></div>
          </label>
          <label v-if="mode === '注册'" class="auth-field">
            <span>确认密码</span><div><KeyRound :size="16" /><input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" autocomplete="new-password" /></div>
          </label>
          <div v-if="mode === '登录'" class="auth-options">
            <label><input type="checkbox" checked />记住我</label>
            <button type="button" @click="emit('forgot')">忘记密码？</button>
          </div>
          <label v-else class="auth-agree">
            <input v-model="form.agree" type="checkbox" />我已阅读并同意
            <a href="#" @click.prevent="actionToast('服务条款页面待补充')">《用户服务协议》</a> 与
            <a href="#" @click.prevent="actionToast('隐私政策页面待补充')">《隐私政策》</a>
          </label>
          <p v-if="error" class="auth-error">{{ error }}</p>
          <p v-if="notice" class="auth-notice">{{ notice }}</p>
          <button class="auth-submit" type="submit">
            {{ mode === '注册' ? '注册并开始备考' : form.role === 'ADMIN' ? '登录管理员端' : '登录用户端' }}
            <ArrowUpRight :size="16" />
          </button>
          <p class="auth-switch">
            {{ mode === '登录' ? '还没有用户账号？' : '已经有账号？' }}
            <button type="button" @click="switchAuthMode(mode === '登录' ? '注册' : '登录')">{{ mode === '登录' ? '立即注册' : '返回登录' }}</button>
          </p>
          <template v-if="mode === '登录' && form.role === 'STUDENT'">
            <div class="auth-separator"><span></span>高校统一身份认证<span></span></div>
            <button type="button" class="sso-button" @click="actionToast('高校统一身份认证接口待接入')"><GraduationCap :size="16" />使用校园账号登录</button>
          </template>
          <small class="auth-note">{{ mode === '登录' ? '请按账号实际身份选择入口。' : '注册账号默认进入用户端。' }}</small>
        </form>
      </section>
    </div>
    <footer class="auth-footer">© 2026 知行 · 面向高校的考公备考一体化服务平台</footer>
  </div>
</template>

<style scoped>
.auth-role-select{border:0;margin:0 0 15px;padding:0;min-width:0}
.auth-role-select legend{font-size:10px;color:#586579;font-weight:600;margin-bottom:8px;padding:0}
.auth-role-options{display:grid;grid-template-columns:1fr 1fr;gap:8px}
.auth-role-options label{display:flex;align-items:center;gap:7px;min-height:56px;padding:9px;border:1px solid #e3e9f2;border-radius:9px;color:#718097;cursor:pointer;transition:background .15s,border-color .15s,box-shadow .15s}
.auth-role-options label.selected{border-color:#4267de;background:#f1f5ff;color:#315ee8;box-shadow:0 0 0 2px #4267de12}
.auth-role-options label:focus-within{outline:2px solid #315ee8;outline-offset:2px}
.auth-role-options input{position:absolute;opacity:0;width:1px;height:1px}
.auth-role-options span{display:flex;flex-direction:column;gap:3px;min-width:0}
.auth-role-options b{font-size:11px;color:#263b62}
.auth-role-options small{font-size:8px;color:#8a98aa;line-height:1.3}
.auth-notice{font-size:10px;color:#23835b;margin:8px 0}
@media(max-width:420px){.auth-role-options label{min-height:54px;padding:7px;gap:5px}.auth-role-options small{font-size:7px}}
</style>
