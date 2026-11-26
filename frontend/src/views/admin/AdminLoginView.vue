<template>
  <div class="admin-login-page">
    <div class="grain" />
    <header class="admin-login-top">
      <BrandLogo light />
      <router-link to="/" class="back-link"><el-icon><ArrowLeft /></el-icon>返回用户端</router-link>
    </header>

    <div class="admin-login-layout">
      <section class="admin-editorial">
        <p class="eyebrow light">ADMIN CONSOLE · 管理端</p>
        <h1>把社区，<br /><em>照看得更好。</em></h1>
        <p class="editorial-desc">
          处理违规内容、维护商家信息、看护每一条真实评价。
          这里不生产内容，只守护一张干净的校园味觉地图。
        </p>

        <div class="editorial-features">
          <div class="feature-row">
            <span class="feature-no">01</span>
            <div>
              <strong>用户与内容治理</strong>
              <p>支持级联删除或匿名化保留，让处理有温度也有边界。</p>
            </div>
          </div>
          <div class="feature-row">
            <span class="feature-no">02</span>
            <div>
              <strong>商家与归属维护</strong>
              <p>新增商家、修正帖子归属，及时解除违规关联。</p>
            </div>
          </div>
          <div class="feature-row">
            <span class="feature-no">03</span>
            <div>
              <strong>数据与实时洞察</strong>
              <p>ECharts 看板、Excel 导出、实时评论通知。</p>
            </div>
          </div>
        </div>

        <div class="editorial-footer">
          <span><i class="dot" />COMMENT TOGETHER</span>
          <span>AUTHORIZED PERSONNEL ONLY</span>
        </div>
      </section>

      <section class="login-card-wrap">
        <div class="login-card">
          <div class="card-head">
            <span class="admin-chip"><el-icon><Lock /></el-icon>ADMIN ACCESS</span>
            <h2>管理员登录</h2>
            <p>仅限平台管理员账号访问。普通用户请从用户端登录。</p>
          </div>

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-position="top"
            size="large"
            @keyup.enter="submit"
          >
            <el-form-item label="管理员账号" prop="username">
              <el-input v-model="form.username" placeholder="请输入管理员用户名" autocomplete="username">
                <template #prefix><el-icon><UserFilled /></el-icon></template>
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
                <template #prefix><el-icon><Key /></el-icon></template>
              </el-input>
            </el-form-item>

            <button class="ct-btn admin-submit" type="button" :disabled="loading" @click="submit">
              <el-icon v-if="loading" class="is-loading"><Loading /></el-icon>
              <template v-else>进入管理后台 <el-icon><Right /></el-icon></template>
            </button>
          </el-form>

          <div class="demo-panel">
            <div class="demo-head">
              <span>演示管理员账号</span>
              <button type="button" @click="fillDemo">一键填入</button>
            </div>
            <code>admin <span>/</span> admin123</code>
          </div>

          <div class="card-note">
            <el-icon><Warning /></el-icon>
            <span>管理操作会被记录。请谨慎处理用户内容，尊重社区成员。</span>
          </div>

          <div class="card-footer">
            <router-link to="/login"><el-icon><Switch /></el-icon>用户登录</router-link>
            <router-link to="/"><el-icon><House /></el-icon>返回首页</router-link>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import BrandLogo from '@/components/BrandLogo.vue'
import { useAdminAuthStore } from '@/stores/adminAuth'

const route = useRoute()
const router = useRouter()
const adminAuth = useAdminAuthStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  if (loading.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const data = await adminAuth.login({
      username: form.username.trim(),
      password: form.password
    })
    ElMessage.success(`欢迎回来，${data.user.nickname}`)
    const redirect = typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/admin')
      ? route.query.redirect
      : '/admin'
    router.replace(redirect)
  } finally {
    loading.value = false
  }
}

function fillDemo() {
  form.username = 'admin'
  form.password = 'admin123'
}

onMounted(() => {
  if (adminAuth.isLoggedIn) {
    router.replace('/admin')
  }
})
</script>

<style scoped>
.admin-login-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  padding: 28px 40px 35px;
  background: #141a16;
  color: #f4eee2;
}

.admin-login-page::before {
  content: "";
  position: absolute;
  top: -35%;
  right: -12%;
  width: 800px;
  height: 800px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(194, 112, 59, 0.22), transparent 65%);
}

.admin-login-page::after {
  content: "";
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 600px;
  height: 600px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(73, 114, 94, 0.2), transparent 68%);
}

.grain {
  position: absolute;
  inset: 0;
  opacity: 0.25;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.018) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.018) 1px, transparent 1px);
  background-size: 56px 56px;
  pointer-events: none;
}

.admin-login-top {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 7px 12px;
  border: 1px solid rgba(244, 238, 226, 0.14);
  border-radius: 999px;
  color: rgba(244, 238, 226, 0.6);
  font-size: 10px;
  transition: all 0.2s ease;
}

.back-link:hover {
  border-color: rgba(244, 238, 226, 0.32);
  color: #fff;
}

.admin-login-layout {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 420px;
  gap: 90px;
  align-items: center;
  max-width: 1180px;
  min-height: calc(100vh - 95px);
  margin: 0 auto;
  padding: 30px 0;
}

.eyebrow.light {
  color: #d9a262;
}

.admin-editorial h1 {
  margin: 20px 0 18px;
  font-size: clamp(48px, 5vw, 72px);
  font-weight: 800;
  line-height: 1.06;
  letter-spacing: -0.055em;
}

.admin-editorial h1 em {
  color: #e7ba7d;
  font-family: var(--ct-font-serif);
  font-style: italic;
  font-weight: 600;
  letter-spacing: -0.045em;
}

.editorial-desc {
  max-width: 470px;
  margin: 0;
  color: rgba(244, 238, 226, 0.5);
  font-size: 12.5px;
  line-height: 1.9;
}

.editorial-features {
  max-width: 490px;
  margin-top: 38px;
  border-top: 1px solid rgba(244, 238, 226, 0.1);
}

.feature-row {
  display: flex;
  gap: 16px;
  padding: 15px 0;
  border-bottom: 1px solid rgba(244, 238, 226, 0.1);
}

.feature-no {
  flex: 0 0 auto;
  color: #c18d53;
  font-family: var(--ct-font-serif);
  font-size: 10px;
  font-style: italic;
}

.feature-row strong {
  color: rgba(244, 238, 226, 0.85);
  font-size: 11.5px;
  font-weight: 650;
}

.feature-row p {
  margin: 3px 0 0;
  color: rgba(244, 238, 226, 0.38);
  font-size: 9.5px;
  line-height: 1.7;
}

.editorial-footer {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 34px;
  color: rgba(244, 238, 226, 0.27);
  font-size: 7.5px;
  font-weight: 700;
  letter-spacing: 0.13em;
}

.editorial-footer span:first-child {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.editorial-footer .dot {
  width: 4px;
  height: 4px;
  background: #c69459;
}

.login-card-wrap {
  position: relative;
}

.login-card {
  position: relative;
  padding: 33px 31px 25px;
  border: 1px solid rgba(255, 250, 242, 0.5);
  border-radius: 24px;
  background: #fbf6ec;
  color: var(--ct-ink);
  box-shadow: 0 40px 90px rgba(0, 0, 0, 0.35);
}

.card-head {
  margin-bottom: 25px;
}

.admin-chip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 9px;
  border-radius: 999px;
  background: var(--ct-green-soft);
  color: var(--ct-green);
  font-size: 7.5px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.card-head h2 {
  margin: 12px 0 6px;
  font-size: 28px;
  font-weight: 850;
  letter-spacing: -0.045em;
}

.card-head p {
  margin: 0;
  color: var(--ct-muted);
  font-size: 10.5px;
  line-height: 1.7;
}

.login-card :deep(.el-form-item) {
  margin-bottom: 18px;
}

.login-card :deep(.el-form-item__label) {
  padding-bottom: 6px;
  font-size: 11px;
}

.login-card :deep(.el-input__wrapper) {
  min-height: 47px;
  border-radius: 10px;
}

.login-card :deep(.el-input__prefix) {
  color: var(--ct-muted);
}

.admin-submit {
  width: 100%;
  min-height: 48px;
  margin-top: 3px;
  background: var(--ct-green);
  box-shadow: 0 9px 22px rgba(36, 69, 59, 0.2);
}

.admin-submit:hover {
  background: var(--ct-green-deep);
}

.demo-panel {
  margin-top: 20px;
  padding: 11px 13px;
  border: 1px dashed var(--ct-line-strong);
  border-radius: 10px;
  background: var(--ct-gold-soft);
}

.demo-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #8b662c;
  font-size: 8.5px;
}

.demo-head button {
  padding: 2px 7px;
  border: 1px solid rgba(139, 102, 44, 0.2);
  border-radius: 99px;
  background: rgba(255, 253, 249, 0.6);
  color: #8b662c;
  font-size: 8px;
  cursor: pointer;
}

.demo-panel code {
  display: block;
  margin-top: 5px;
  color: #84632f;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.demo-panel code span {
  margin: 0 4px;
  opacity: 0.4;
}

.card-note {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin-top: 16px;
  color: var(--ct-muted);
  font-size: 8.5px;
  line-height: 1.6;
}

.card-note .el-icon {
  flex: 0 0 auto;
  margin-top: 2px;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 14px;
  border-top: 1px solid var(--ct-line);
}

.card-footer a {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--ct-muted);
  font-size: 9px;
  transition: color 0.2s ease;
}

.card-footer a:hover {
  color: var(--ct-primary);
}

@media (max-width: 1000px) {
  .admin-login-layout {
    grid-template-columns: 1fr;
    gap: 30px;
    max-width: 470px;
    padding: 40px 0;
  }

  .admin-editorial {
    display: none;
  }

  .admin-login-page {
    padding: 24px;
  }
}

@media (max-width: 520px) {
  .admin-login-page {
    padding: 18px;
  }

  .login-card {
    padding: 25px 21px 21px;
  }

  .admin-login-layout {
    min-height: calc(100vh - 80px);
  }
}
</style>
