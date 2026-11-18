<script setup>
import { Check, KeyRound, LogOut, ShieldCheck, UserRound } from 'lucide-vue-next'

defineProps({
  currentUser: { type: Object, required: true },
  passwordForm: { type: Object, required: true },
  showPasswordForm: Boolean,
})
const emit = defineEmits(['logout', 'save-profile', 'change-password', 'toggle-password'])
</script>

<template>
  <section class="page-layout admin-account-page">
    <div class="page-toolbar">
      <div><h2>管理员账号</h2><p>维护后台账号资料与登录安全</p></div>
      <button class="outline-button" @click="emit('logout')"><LogOut :size="15" />退出登录</button>
    </div>
    <div class="admin-account-grid">
      <aside class="panel admin-account-card">
        <div class="admin-account-avatar"><ShieldCheck :size="28" /></div>
        <span class="admin-account-badge">平台管理员</span>
        <h3>{{ currentUser.name }}</h3>
        <p>{{ currentUser.email }}</p>
        <div class="admin-account-note"><ShieldCheck :size="15" />可管理平台用户、题库、资料与通知</div>
      </aside>
      <div class="admin-account-forms">
        <form class="panel admin-account-form" @submit.prevent="emit('save-profile')">
          <div class="admin-account-form-head"><UserRound :size="18" /><div><h3>基本资料</h3><p>更新后台展示的账号信息</p></div></div>
          <label>姓名<input v-model="currentUser.name" required maxlength="80" /></label>
          <label>联系电话<input v-model="currentUser.phone" type="tel" maxlength="24" placeholder="选填" /></label>
          <label>找回邮箱<input v-model="currentUser.recoveryEmail" type="email" maxlength="190" placeholder="用于接收密码重置验证码" /></label>
          <label>当前密码<input v-model="passwordForm.recoveryPassword" type="password" autocomplete="current-password" placeholder="新增或修改找回邮箱时填写" /></label>
          <button class="primary-button" type="submit"><Check :size="15" />保存资料</button>
        </form>
        <div class="panel admin-account-form">
          <div class="admin-account-form-head"><KeyRound :size="18" /><div><h3>账号安全</h3><p>定期更换管理员登录密码</p></div></div>
          <div class="admin-account-security"><span><KeyRound :size="16" />登录密码</span><button type="button" @click="emit('toggle-password')">{{ showPasswordForm ? '取消修改' : '修改密码' }}</button></div>
          <form v-if="showPasswordForm" class="admin-password-form" @submit.prevent="emit('change-password')">
            <input v-model="passwordForm.oldPassword" type="password" required autocomplete="current-password" placeholder="原密码" />
            <input v-model="passwordForm.newPassword" type="password" required minlength="8" autocomplete="new-password" placeholder="新密码（至少 8 位）" />
            <button class="primary-button" type="submit">确认修改</button>
          </form>
        </div>
      </div>
    </div>
  </section>
</template>
