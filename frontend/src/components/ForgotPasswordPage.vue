<script setup>
import { ArrowLeft, ArrowUpRight, BookOpen, KeyRound, Mail, ShieldCheck, UserRound } from 'lucide-vue-next'

defineProps({
  form: { type: Object, required: true },
  sent: Boolean,
  loading: Boolean,
  countdown: Number,
  error: String,
  message: String,
})
const emit = defineEmits(['request', 'confirm', 'back', 'edit-account'])
</script>

<template>
  <div class="auth-screen reset-screen">
    <div class="auth-brand"><div class="brand-mark"><BookOpen :size="20" /></div><div><b>知行</b><span>高校公考备考平台</span></div></div>
    <main class="reset-card">
      <button class="reset-back" type="button" @click="emit('back')"><ArrowLeft :size="15" />返回登录</button>
      <span class="reset-icon"><KeyRound :size="23" /></span>
      <h1>找回密码</h1>
      <p class="reset-intro">验证码会发送到注册邮箱或管理员账号绑定的找回邮箱，有效期 10 分钟。</p>
      <form @submit.prevent="sent ? emit('confirm') : emit('request')">
        <fieldset class="reset-role-select">
          <legend>账号身份</legend>
          <label><input v-model="form.role" type="radio" value="STUDENT" :disabled="sent" /><UserRound :size="16" />用户端</label>
          <label><input v-model="form.role" type="radio" value="ADMIN" :disabled="sent" /><ShieldCheck :size="16" />管理员端</label>
        </fieldset>
        <label class="reset-field">注册邮箱或管理员账号
          <span><Mail :size="16" /><input v-model="form.account" :disabled="sent" required maxlength="190" :placeholder="form.role === 'ADMIN' ? '请输入管理员账号' : '请输入注册邮箱'" /></span>
        </label>
        <button v-if="sent" class="reset-edit" type="button" @click="emit('edit-account')">修改账号或身份</button>
        <template v-if="sent">
          <label class="reset-field">邮箱验证码
            <span><KeyRound :size="16" /><input v-model="form.code" required inputmode="numeric" pattern="[0-9]{6}" maxlength="6" autocomplete="one-time-code" placeholder="请输入 6 位验证码" /></span>
          </label>
          <button class="reset-resend" type="button" :disabled="loading || countdown > 0" @click="emit('request')">{{ countdown > 0 ? countdown + ' 秒后可重发' : '重新发送验证码' }}</button>
          <label class="reset-field">新密码
            <span><KeyRound :size="16" /><input v-model="form.newPassword" type="password" required minlength="8" maxlength="72" autocomplete="new-password" placeholder="至少 8 位" /></span>
          </label>
          <label class="reset-field">确认新密码
            <span><KeyRound :size="16" /><input v-model="form.confirmPassword" type="password" required minlength="8" maxlength="72" autocomplete="new-password" placeholder="再次输入新密码" /></span>
          </label>
        </template>
        <p v-if="error" class="reset-error">{{ error }}</p>
        <p v-if="message" class="reset-message">{{ message }}</p>
        <button class="reset-submit" type="submit" :disabled="loading">{{ loading ? '正在处理…' : sent ? '确认修改密码' : '发送验证码' }} <ArrowUpRight :size="16" /></button>
      </form>
      <small>管理员账号须先在账号设置中绑定找回邮箱。</small>
    </main>
    <footer class="auth-footer">© 2026 知行 · 面向高校的考公备考一体化服务平台</footer>
  </div>
</template>

<style scoped>
.reset-screen{justify-content:space-between}
.reset-card{width:min(430px,100%);margin:22px auto;padding:28px 34px;border:1px solid #e7ebf2;border-radius:16px;background:#fff;box-shadow:0 20px 60px #263b6610}
.reset-back{display:flex;align-items:center;gap:5px;border:0;background:none;color:#738197;font-size:14px;padding:0;margin-bottom:25px}
.reset-icon{display:grid;place-items:center;width:44px;height:44px;border-radius:11px;background:#edf2ff;color:#315ee8}
h1{font-size:23px;margin:15px 0 6px;color:#202b3c}
.reset-intro{font-size:14px;line-height:1.7;color:#8592a4;margin:0 0 22px}
.reset-role-select{display:flex;gap:16px;border:0;padding:0;margin:0 0 17px}
.reset-role-select legend,.reset-field{font-size:14px;color:#53627a;font-weight:600}
.reset-role-select legend{margin-bottom:8px}
.reset-role-select label{display:flex;align-items:center;gap:6px;font-size:14px;cursor:pointer}
.reset-role-select input{accent-color:#315ee8}
.reset-field{display:block;margin:13px 0}
.reset-field span{display:flex;align-items:center;gap:9px;height:42px;margin-top:7px;padding:0 11px;border:1px solid #dfe6f0;border-radius:8px;color:#9aa8ba}
.reset-field input{width:100%;border:0;outline:0;color:#253349;font-size:14px}
.reset-field input:disabled{background:#f7f9fc;color:#8190a4}
.reset-edit,.reset-resend{display:block;margin:3px 0 13px auto;border:0;background:none;color:#315ee8;font-size:13px}
.reset-resend:disabled{color:#9ba7b9;cursor:default}
.reset-error,.reset-message{font-size:14px;line-height:1.5}
.reset-error{color:#c94d4d}.reset-message{color:#27845d}
.reset-submit{display:flex;align-items:center;justify-content:center;gap:7px;width:100%;height:42px;margin-top:18px;border:0;border-radius:8px;background:#315ee8;color:#fff;font-size:14px;font-weight:700}
.reset-submit:disabled{opacity:.65;cursor:default}
.reset-card>small{display:block;margin-top:16px;font-size:13px;color:#9aa7b9;text-align:center}
@media(max-width:480px){.reset-card{padding:23px 20px}.reset-screen{justify-content:center}}
</style>
