<template>
  <AuthLayout
    panel-kicker="ACCOUNT RECOVERY"
    panel-title="找回密码"
    panel-description="通过注册时设置的密保问题验证身份，然后设置一个新密码。"
    image="/images/posts/bakery.jpg"
    heading="忘记密码，也别弄丢你的味觉地图。"
    description="密保问题是你留给自己的第二条路。验证通过后即可重设密码，继续记录下一顿值得分享的味道。"
    quote="认真设置的密保问题，会在需要的时候把你带回来。"
    quote-author="社区安全提示"
  >
    <div class="recovery-page">
      <div class="steps">
        <div class="step-item" :class="{ active: step === 1, done: step > 1 }">
          <span class="step-index">
            <el-icon v-if="step > 1"><Check /></el-icon>
            <template v-else>1</template>
          </span>
          <span>验证身份</span>
        </div>
        <span class="step-line" />
        <div class="step-item" :class="{ active: step === 2, done: step > 2 }">
          <span class="step-index">
            <el-icon v-if="step > 2"><Check /></el-icon>
            <template v-else>2</template>
          </span>
          <span>设置新密码</span>
        </div>
        <span class="step-line" />
        <div class="step-item" :class="{ active: step === 3, done: step > 3 }">
          <span class="step-index">3</span>
          <span>完成</span>
        </div>
      </div>

      <template v-if="step === 1">
        <div class="step-intro">
          <span class="intro-icon"><el-icon><Lock /></el-icon></span>
          <div>
            <strong>先确认这是你本人的账号</strong>
            <p>请输入用户名，并选择注册时设置的密保问题与密保码。</p>
          </div>
        </div>

        <el-form
          ref="verifyFormRef"
          :model="verifyForm"
          :rules="verifyRules"
          label-position="top"
          size="large"
          class="recovery-form"
          @keyup.enter="verifySecurity"
        >
          <el-form-item label="用户名" prop="username">
            <el-input v-model="verifyForm.username" placeholder="请输入注册时的用户名" autocomplete="username" clearable>
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item label="密保问题" prop="securityQuestion">
            <el-radio-group v-model="verifyForm.securityQuestion" class="security-options">
              <el-radio value="STUDENT_ID" border>你的学号</el-radio>
              <el-radio value="CUSTOM" border>自定义密保码</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item :label="securityCodeLabel" prop="securityCode">
            <el-input
              v-model="verifyForm.securityCode"
              type="password"
              maxlength="32"
              show-password
              :placeholder="securityCodePlaceholder"
              autocomplete="off"
            >
              <template #prefix><el-icon><Key /></el-icon></template>
            </el-input>
            <p class="form-hint">密保码不会展示在页面上，请确认输入正确。</p>
          </el-form-item>

          <div v-if="errorText" class="recovery-error" role="alert">
            <el-icon><WarningFilled /></el-icon>
            <span>{{ errorText }}</span>
          </div>

          <button class="ct-btn recovery-submit" type="button" :disabled="loading" @click="verifySecurity">
            <el-icon v-if="loading" class="is-loading"><Loading /></el-icon>
            <template v-else>验证身份 <el-icon><Right /></el-icon></template>
          </button>

          <div class="recovery-footer">
            <router-link :to="{ name: 'login' }"><el-icon><ArrowLeft /></el-icon>返回登录</router-link>
            <span>忘记密保码？请联系管理员</span>
          </div>
        </el-form>
      </template>

      <template v-else-if="step === 2">
        <div class="verify-success">
          <span class="success-icon"><el-icon><CircleCheckFilled /></el-icon></span>
          <div>
            <strong>身份验证通过</strong>
            <p>请设置一个不少于 6 位的新密码。</p>
          </div>
        </div>

        <el-form
          ref="resetFormRef"
          :model="resetForm"
          :rules="resetRules"
          label-position="top"
          size="large"
          class="recovery-form"
          @keyup.enter="resetPassword"
        >
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="resetForm.newPassword"
              type="password"
              show-password
              placeholder="请输入 6-32 位新密码"
              autocomplete="new-password"
            >
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input
              v-model="resetForm.confirmPassword"
              type="password"
              show-password
              placeholder="请再次输入新密码"
              autocomplete="new-password"
            >
              <template #prefix><el-icon><Key /></el-icon></template>
            </el-input>
          </el-form-item>

          <div v-if="errorText" class="recovery-error" role="alert">
            <el-icon><WarningFilled /></el-icon>
            <span>{{ errorText }}</span>
          </div>

          <button class="ct-btn recovery-submit" type="button" :disabled="loading" @click="resetPassword">
            <el-icon v-if="loading" class="is-loading"><Loading /></el-icon>
            <template v-else>确认修改密码 <el-icon><Check /></el-icon></template>
          </button>

          <div class="recovery-footer">
            <button type="button" class="text-button" @click="restart"><el-icon><RefreshLeft /></el-icon>重新验证密保</button>
            <router-link :to="{ name: 'login' }">返回登录</router-link>
          </div>
        </el-form>
      </template>

      <template v-else>
        <div class="recovery-complete">
          <div class="complete-mark"><el-icon><CircleCheckFilled /></el-icon></div>
          <h3>密码修改成功</h3>
          <p>请使用新密码重新登录。如果这不是你本人的操作，请立即联系管理员。</p>
          <router-link :to="{ name: 'login' }" class="ct-btn recovery-submit">
            返回登录 <el-icon><Right /></el-icon>
          </router-link>
        </div>
      </template>
    </div>
  </AuthLayout>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import AuthLayout from '@/components/AuthLayout.vue'
import { authApi } from '@/api'

const step = ref(1)
const loading = ref(false)
const errorText = ref('')
const resetToken = ref('')

const verifyFormRef = ref(null)
const resetFormRef = ref(null)

const verifyForm = reactive({
  username: '',
  securityQuestion: 'STUDENT_ID',
  securityCode: ''
})

const resetForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

watch(verifyForm, () => { errorText.value = '' }, { deep: true })
watch(resetForm, () => { errorText.value = '' }, { deep: true })

const securityCodeLabel = computed(() => (
  verifyForm.securityQuestion === 'STUDENT_ID' ? '学号' : '自定义密保码'
))

const securityCodePlaceholder = computed(() => (
  verifyForm.securityQuestion === 'STUDENT_ID'
    ? '请输入你的学号（4-20 位数字）'
    : '请输入注册时设置的自定义密保码'
))

const validateSecurityCode = (rule, value, callback) => {
  const code = (value || '').trim()
  if (!code) {
    callback(new Error('请输入密保码'))
  } else if (code.length < 4 || code.length > 32) {
    callback(new Error('密保码长度需为 4-32 位'))
  } else if (verifyForm.securityQuestion === 'STUDENT_ID' && !/^\d{4,20}$/.test(code)) {
    callback(new Error('学号需为 4-20 位数字'))
  } else {
    callback()
  }
}

const verifyRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  securityQuestion: [{ required: true, message: '请选择密保问题', trigger: 'change' }],
  securityCode: [{ validator: validateSecurityCode, trigger: 'blur' }]
}

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入新密码'))
  } else if (value !== resetForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '新密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validateConfirm, trigger: 'blur' }]
}

async function verifySecurity() {
  if (loading.value) return
  errorText.value = ''
  try {
    await verifyFormRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const data = await authApi.verifySecurity({
      username: verifyForm.username.trim(),
      securityQuestion: verifyForm.securityQuestion,
      securityCode: verifyForm.securityCode.trim()
    })
    resetToken.value = data.resetToken
    resetForm.newPassword = ''
    resetForm.confirmPassword = ''
    step.value = 2
  } catch (error) {
    errorText.value = error?.message || '用户名或密保码错误'
  } finally {
    loading.value = false
  }
}

async function resetPassword() {
  if (loading.value) return
  errorText.value = ''
  try {
    await resetFormRef.value.validate()
  } catch {
    return
  }
  if (!resetToken.value) {
    errorText.value = '身份验证已过期，请重新验证密保'
    return
  }
  loading.value = true
  try {
    await authApi.resetPassword({
      resetToken: resetToken.value,
      newPassword: resetForm.newPassword
    })
    resetToken.value = ''
    step.value = 3
  } catch (error) {
    errorText.value = error?.message || '密码修改失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function restart() {
  resetToken.value = ''
  resetForm.newPassword = ''
  resetForm.confirmPassword = ''
  errorText.value = ''
  step.value = 1
}
</script>

<style scoped>
.recovery-page {
  margin-top: -4px;
}

.steps {
  display: flex;
  align-items: center;
  margin-bottom: 22px;
}

.step-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--ct-muted);
  font-size: 9.5px;
  white-space: nowrap;
}

.step-index {
  display: grid;
  place-items: center;
  width: 21px;
  height: 21px;
  border: 1px solid var(--ct-line-strong);
  border-radius: 50%;
  font-size: 9px;
  font-weight: 700;
}

.step-item.active {
  color: var(--ct-primary-deep);
  font-weight: 700;
}

.step-item.active .step-index {
  border-color: var(--ct-primary);
  background: var(--ct-primary);
  color: #fffaf2;
}

.step-item.done {
  color: var(--ct-green);
}

.step-item.done .step-index {
  border-color: var(--ct-green);
  background: var(--ct-green-soft);
  color: var(--ct-green);
}

.step-line {
  flex: 1;
  height: 1px;
  margin: 0 8px;
  background: var(--ct-line);
}

.step-intro,
.verify-success {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 18px;
  padding: 12px 13px;
  border-radius: 11px;
  background: var(--ct-surface-soft);
}

.intro-icon,
.success-icon {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 31px;
  height: 31px;
  border-radius: 9px;
  background: var(--ct-gold-soft);
  color: #a4772f;
  font-size: 14px;
}

.success-icon {
  background: var(--ct-green-soft);
  color: var(--ct-green);
  font-size: 17px;
}

.step-intro strong,
.verify-success strong {
  font-size: 11px;
  font-weight: 750;
}

.step-intro p,
.verify-success p {
  margin: 3px 0 0;
  color: var(--ct-muted);
  font-size: 9.5px;
  line-height: 1.6;
}

.recovery-form {
  margin-top: 0;
}

.recovery-form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.recovery-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  font-size: 11.5px;
}

.recovery-form :deep(.el-input__wrapper) {
  min-height: 47px;
  border-radius: 11px;
  padding-left: 14px;
}

.recovery-form :deep(.el-input__prefix) {
  color: var(--ct-muted);
  font-size: 15px;
}

.security-options {
  display: flex;
  width: 100%;
  gap: 8px;
}

.security-options :deep(.el-radio.is-bordered) {
  flex: 1;
  height: 39px;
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

.form-hint {
  margin: 5px 0 0;
  color: var(--ct-muted);
  font-size: 8.5px;
  line-height: 1.5;
}

.recovery-error {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: -3px 0 14px;
  padding: 9px 12px;
  border: 1px solid rgba(199, 68, 43, 0.18);
  border-radius: 9px;
  background: #fdf0eb;
  color: var(--ct-danger);
  font-size: 10.5px;
  line-height: 1.5;
  animation: recovery-error-in 0.22s ease both;
}

.recovery-error .el-icon {
  flex: 0 0 auto;
  font-size: 13px;
}

@keyframes recovery-error-in {
  from { opacity: 0; transform: translateY(-4px); }
  to { opacity: 1; transform: translateY(0); }
}

.recovery-submit {
  width: 100%;
  min-height: 48px;
  margin-top: 2px;
}

.recovery-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 17px;
  color: var(--ct-muted);
  font-size: 9.5px;
}

.recovery-footer a,
.text-button {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--ct-muted);
  font-family: inherit;
  font-size: 9.5px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.recovery-footer a:hover,
.text-button:hover {
  color: var(--ct-primary);
}

.recovery-complete {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 14px 0 5px;
  text-align: center;
}

.complete-mark {
  display: grid;
  place-items: center;
  width: 66px;
  height: 66px;
  margin-bottom: 16px;
  border-radius: 22px;
  background: var(--ct-green-soft);
  color: var(--ct-green);
  font-size: 32px;
}

.recovery-complete h3 {
  margin: 0 0 7px;
  color: var(--ct-ink);
  font-size: 22px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.recovery-complete p {
  max-width: 330px;
  margin: 0 0 23px;
  color: var(--ct-muted);
  font-size: 10.5px;
  line-height: 1.75;
}

.recovery-complete .recovery-submit {
  width: auto;
  min-width: 170px;
  margin-top: 0;
}

@media (max-width: 520px) {
  .security-options {
    flex-direction: column;
  }

  .security-options :deep(.el-radio.is-bordered) {
    width: 100%;
  }

  .steps {
    margin-bottom: 18px;
  }

  .recovery-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
