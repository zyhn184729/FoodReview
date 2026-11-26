<template>
  <AuthLayout
    panel-kicker="JOIN THE TABLE"
    panel-title="加入这张餐桌"
    panel-description="注册只需要半分钟，之后就可以记录你的每一次真实体验。"
    image="/images/posts/salad-bowl.jpg"
    heading="认真吃饭的人，都值得被好好记录。"
    description="从食堂到外卖，从踩雷到封神，每一次真实评价都会让校园味觉地图更完整一点。"
    quote="我们相信，真实比精致更有力量。"
    quote-author="矿大外卖你知我知"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      class="auth-form"
    >
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="3-20 位字母、数字或下划线" autocomplete="username" clearable>
          <template #prefix><el-icon><User /></el-icon></template>
        </el-input>
      </el-form-item>

      <el-form-item label="昵称" prop="nickname">
        <el-input v-model="form.nickname" placeholder="大家会这样称呼你（可选）" maxlength="20">
          <template #prefix><el-icon><Avatar /></el-icon></template>
        </el-input>
      </el-form-item>

      <div class="password-row">
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="至少 6 位"
            autocomplete="new-password"
            show-password
          >
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="再输入一次"
            autocomplete="new-password"
            show-password
            @keyup.enter="submit"
          >
            <template #prefix><el-icon><Key /></el-icon></template>
          </el-input>
        </el-form-item>
      </div>

      <div class="security-block">
        <div class="security-heading">
          <span>账号找回</span>
          <small>忘记密码时，通过密保问题验证身份</small>
        </div>

        <el-form-item label="密保问题" prop="securityQuestion">
          <el-radio-group
            v-model="form.securityQuestion"
            class="security-options"
            @change="onSecurityQuestionChange"
          >
            <el-radio value="STUDENT_ID" border>你的学号</el-radio>
            <el-radio value="CUSTOM" border>自定义密保码</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item :label="securityCodeLabel" prop="securityCode">
          <el-input
            v-model="form.securityCode"
            type="password"
            maxlength="32"
            show-password
            :placeholder="securityCodePlaceholder"
            autocomplete="off"
          >
            <template #prefix><el-icon><Key /></el-icon></template>
          </el-input>
          <p class="security-hint">{{ securityCodeHint }}</p>
        </el-form-item>
      </div>

      <div class="agreement">
        <el-icon><CircleCheckFilled /></el-icon>
        注册即代表你愿意遵守真实、友善、不广告的社区公约。
      </div>

      <button class="ct-btn auth-submit" type="button" :disabled="loading" @click="submit">
        <el-icon v-if="loading" class="is-loading"><Loading /></el-icon>
        <template v-else>创建账号 <el-icon><Right /></el-icon></template>
      </button>

      <div class="auth-switch">
        已经有账号了？<router-link :to="loginLink">直接登录</router-link>
      </div>
    </el-form>
  </AuthLayout>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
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
const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  securityQuestion: 'STUDENT_ID',
  securityCode: ''
})

const securityCodeLabel = computed(() => (
  form.securityQuestion === 'STUDENT_ID' ? '学号' : '自定义密保码'
))

const securityCodePlaceholder = computed(() => (
  form.securityQuestion === 'STUDENT_ID'
    ? '请输入你的学号（4-20 位数字）'
    : '设置 4-32 位自定义密保码'
))

const securityCodeHint = computed(() => (
  form.securityQuestion === 'STUDENT_ID'
    ? '请使用本人学号，忘记密码时需输入同一学号验证身份。'
    : '请设置容易记住、且不易被他人猜到的密保码，切勿与登录密码相同。'
))

function onSecurityQuestionChange() {
  form.securityCode = ''
  formRef.value?.clearValidate?.('securityCode')
}

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validateSecurityCode = (rule, value, callback) => {
  const code = (value || '').trim()
  if (!code) {
    callback(new Error('请输入密保码'))
  } else if (code.length < 4 || code.length > 32) {
    callback(new Error('密保码长度需为 4-32 位'))
  } else if (form.securityQuestion === 'STUDENT_ID' && !/^\d{4,20}$/.test(code)) {
    callback(new Error('学号需为 4-20 位数字'))
  } else if (form.securityQuestion === 'CUSTOM' && /\s/.test(code)) {
    callback(new Error('自定义密保码不能包含空格'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{3,20}$/, message: '用户名需为 3-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  nickname: [
    { max: 20, message: '昵称最多 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirm, trigger: 'blur' }
  ],
  securityQuestion: [
    { required: true, message: '请选择密保问题', trigger: 'change' }
  ],
  securityCode: [
    { validator: validateSecurityCode, trigger: 'blur' }
  ]
}

const loginLink = computed(() => ({
  name: 'login',
  query: route.query.redirect ? { redirect: route.query.redirect } : {}
}))

async function submit() {
  if (loading.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const data = await authApi.register({
      username: form.username.trim(),
      nickname: form.nickname.trim() || undefined,
      password: form.password,
      securityQuestion: form.securityQuestion,
      securityCode: form.securityCode.trim()
    })
    auth.setAuth(data)
    ElMessage.success('账号创建成功，欢迎加入社区')
    const redirect = typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/')
      ? route.query.redirect
      : '/'
    router.replace(redirect)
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
  margin-bottom: 17px;
}

.auth-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  font-size: 12px;
}

.auth-form :deep(.el-input__wrapper) {
  min-height: 47px;
  border-radius: 11px;
  padding-left: 14px;
}

.auth-form :deep(.el-input__prefix) {
  color: var(--ct-muted);
  font-size: 15px;
}

.password-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.security-block {
  margin: 2px 0 16px;
  padding: 12px 13px 3px;
  border: 1px dashed var(--ct-line-strong);
  border-radius: 12px;
  background: rgba(251, 248, 241, 0.82);
}

.security-heading {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 10px;
}

.security-heading span {
  color: var(--ct-ink);
  font-size: 11.5px;
  font-weight: 750;
}

.security-heading small {
  color: var(--ct-muted);
  font-size: 8.5px;
  text-align: right;
}

.security-block :deep(.el-form-item) {
  margin-bottom: 12px;
}

.security-block :deep(.el-form-item__label) {
  padding-bottom: 5px;
  font-size: 10.5px;
}

.security-block :deep(.el-input__wrapper) {
  min-height: 41px;
}

.security-options {
  display: flex;
  width: 100%;
  gap: 8px;
}

.security-options :deep(.el-radio.is-bordered) {
  flex: 1;
  height: 38px;
  margin-right: 0;
  border-radius: 9px;
  background: rgba(255, 253, 249, 0.8);
}

.security-options :deep(.el-radio.is-bordered.is-checked) {
  border-color: var(--ct-primary);
  background: var(--ct-primary-soft);
}

.security-options :deep(.el-radio__label) {
  padding-left: 5px;
  font-size: 10.5px;
}

.security-hint {
  margin: 5px 0 0;
  color: var(--ct-muted);
  font-size: 8.5px;
  line-height: 1.55;
}

.agreement {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin: 3px 0 18px;
  color: var(--ct-muted);
  font-size: 9.5px;
  line-height: 1.6;
}

.agreement .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
  color: var(--ct-green);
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

@media (max-width: 520px) {
  .password-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
