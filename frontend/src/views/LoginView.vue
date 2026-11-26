<template>
  <AuthLayout
    panel-kicker="WELCOME BACK"
    panel-title="欢迎回来"
    panel-description="登录后继续记录你的校园味觉地图。"
    image="/images/posts/noodle-bowl.jpg"
    heading="一碗热汤面，也能成为今天的小确幸。"
    description="这里没有复杂的规则，只有真实的吃、真诚的写，以及一群认真对待每一餐的矿大同学。"
    quote="外卖会凉，但认真写下的评价会一直有用。"
    quote-author="矿大食评人"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      class="auth-form"
      @keyup.enter="submit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="username" clearable @keyup.enter="submit">
          <template #prefix><el-icon><User /></el-icon></template>
        </el-input>
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          autocomplete="current-password"
          show-password
          @keyup.enter="submit"
        >
          <template #prefix><el-icon><Lock /></el-icon></template>
        </el-input>
      </el-form-item>

      <div v-if="loginError" class="login-error" role="alert">
        <el-icon><WarningFilled /></el-icon>
        <span>{{ loginError }}</span>
      </div>

      <div class="form-extra" style="display:flex;justify-content:flex-end;">
       <!--  <span class="keep-login"><el-icon><CircleCheck /></el-icon>登录状态保持 7 天</span> -->
        <router-link :to="{ name: 'forgot-password' }" class="forgot">忘记密码？</router-link>
      </div>

      <button class="ct-btn auth-submit" type="button" :disabled="loading" @click="submit">
        <el-icon v-if="loading" class="is-loading"><Loading /></el-icon>
        <template v-else>登录 <el-icon><Right /></el-icon></template>
      </button>

      <div class="auth-switch">
        还没有账号？<router-link :to="registerLink">注册一个</router-link>
      </div>

    
    </el-form>
  </AuthLayout>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthLayout from '@/components/AuthLayout.vue'
import { authApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const formRef = ref(null)
const loading = ref(false)
const loginError = ref('')
const form = reactive({ username: '', password: '' })

watch(
  () => [form.username, form.password],
  () => { loginError.value = '' }
)

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const redirect = computed(() => {
  const value = route.query.redirect
  return typeof value === 'string' && value.startsWith('/') ? value : '/'
})

const registerLink = computed(() => ({
  name: 'register',
  query: route.query.redirect ? { redirect: route.query.redirect } : {}
}))

function safeRedirect() {
  const target = redirect.value
  router.replace(target.startsWith('/') ? target : '/')
}

async function submit() {
  if (loading.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  loginError.value = ''
  try {
    const data = await authApi.login({
      username: form.username.trim(),
      password: form.password
    })
    auth.setAuth(data)
    ElMessage.success(`欢迎回来，${data.user.nickname}`)
    safeRedirect()
  } catch (error) {
    loginError.value = error?.message || '用户名或密码错误'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-form {
  margin-top: 4px;
}

.auth-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.auth-form :deep(.el-form-item__label) {
  padding-bottom: 7px;
  font-size: 12px;
}

.auth-form :deep(.el-input__wrapper) {
  min-height: 49px;
  border-radius: 11px;
  padding-left: 14px;
}

.auth-form :deep(.el-input__prefix) {
  color: var(--ct-muted);
  font-size: 15px;
}

.login-error {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: -3px 0 14px;
  padding: 9px 12px;
  border: 1px solid rgba(199, 68, 43, 0.18);
  border-radius: 9px;
  background: #fdf0eb;
  color: var(--ct-danger);
  font-size: 11px;
  line-height: 1.5;
  animation: login-error-in 0.22s ease both;
}

.login-error .el-icon {
  flex: 0 0 auto;
  font-size: 13px;
}

@keyframes login-error-in {
  from { opacity: 0; transform: translateY(-4px); }
  to { opacity: 1; transform: translateY(0); }
}

.form-extra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -2px 0 20px;
  font-size: 10.5px;
}

.keep-login {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--ct-muted);
}

.keep-login .el-icon {
  color: var(--ct-green);
}

.forgot {
  color: var(--ct-muted);
  cursor: pointer;
  transition: color 0.2s ease;
}

.forgot:hover {
  color: var(--ct-primary);
}

.auth-submit {
  width: 100%;
  min-height: 49px;
  margin-bottom: 17px;
}

.auth-switch {
  color: var(--ct-muted);
  font-size: 11.5px;
  text-align: center;
}

.auth-switch a {
  margin-left: 3px;
  color: var(--ct-primary-deep);
  font-weight: 750;
}

.auth-switch a:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.demo-hint {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 17px;
  padding: 11px 13px;
  border: 1px dashed var(--ct-line-strong);
  border-radius: 12px;
  background: var(--ct-gold-soft);
}

.demo-hint div {
  display: flex;
  flex-direction: column;
  line-height: 1.5;
}

.demo-hint strong {
  color: #8d652a;
  font-size: 10.5px;
}

.demo-hint span {
  color: #a17c45;
  font-family: var(--ct-font-serif);
  font-size: 11px;
  letter-spacing: 0.03em;
}

.demo-hint button {
  padding: 5px 10px;
  border: 1px solid rgba(151, 108, 43, 0.24);
  border-radius: 999px;
  background: rgba(255, 253, 249, 0.6);
  color: #8d652a;
  font-size: 9.5px;
  font-weight: 650;
  cursor: pointer;
}

.auth-divider {
  position: relative;
  margin: 22px 0 15px;
  text-align: center;
}

.auth-divider::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: var(--ct-line);
}

.auth-divider span {
  position: relative;
  padding: 0 10px;
  background: var(--ct-bg);
  color: var(--ct-muted);
  font-size: 9px;
}

.admin-entry {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 11px 14px;
  border: 1px solid var(--ct-line);
  border-radius: 11px;
  background: rgba(255, 253, 249, 0.55);
  color: var(--ct-ink-soft);
  font-size: 11px;
  font-weight: 650;
  transition: all 0.2s ease;
}

.admin-entry:hover {
  border-color: var(--ct-green);
  color: var(--ct-green);
  background: var(--ct-green-soft);
}

.admin-entry .arrow {
  margin-left: auto;
  color: var(--ct-muted);
}
</style>
