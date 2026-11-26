<template>
  <div class="user-shell">
    <header class="site-header" :class="{ scrolled }">
      <div class="header-inner container">
        <router-link to="/" class="brand-link" aria-label="返回首页">
          <BrandLogo />
        </router-link>

        <nav class="main-nav" aria-label="主导航">
          <router-link to="/" class="nav-item" :class="{ active: activeTab === 'home' }">
            推荐
            <span class="nav-dot" />
          </router-link>
          <router-link to="/merchants" class="nav-item" :class="{ active: activeTab === 'merchants' }">
            商家
            <span class="nav-dot" />
          </router-link>
        </nav>

        <div class="header-actions">
          <button class="write-action" type="button" @click="goWrite">
            <el-icon><EditPen /></el-icon>
            <span>写评价</span>
          </button>

          <template v-if="auth.isLoggedIn">
            <div class="user-cluster">
              <router-link to="/profile" class="avatar-link" title="进入个人中心">
                <UserAvatar :name="auth.nickname" :src="auth.user?.avatar" :size="36" ring />
              </router-link>
              <el-dropdown trigger="click" placement="bottom-end" @command="onCommand">
                <button class="user-menu-trigger" type="button" title="账号菜单">
                  <span class="user-name">{{ auth.nickname }}</span>
                  <el-icon class="caret"><ArrowDown /></el-icon>
                </button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">
                      <el-icon><User /></el-icon>个人中心
                    </el-dropdown-item>
                    <el-dropdown-item command="write">
                      <el-icon><EditPen /></el-icon>写一条评价
                    </el-dropdown-item>
                    <el-dropdown-item divided command="logout">
                      <el-icon><SwitchButton /></el-icon>退出登录
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
          <template v-else>
            <router-link :to="loginLink" class="login-link">登录</router-link>
            <router-link to="/register" class="join-btn">加入社区</router-link>
            <router-link :to="loginLink" class="mobile-login">登录</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="layout-main">
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="footer-inner container">
        <div class="footer-brand">
          <BrandLogo />
          <p>矿大人的真实外卖点评社区。<br />只记录味道，不贩卖焦虑。</p>
          <span class="footer-badge">
            <span class="dot" />纯 UGC · 无交易闭环
          </span>
        </div>

        <div class="footer-col">
          <h4>探索</h4>
          <router-link to="/">推荐食评</router-link>
          <router-link to="/merchants">商家图鉴</router-link>
          <router-link to="/write">写评价</router-link>
        </div>

        <div class="footer-col">
          <h4>我的</h4>
          <router-link :to="auth.isLoggedIn ? '/profile' : loginLink">个人中心</router-link>
          <router-link :to="auth.isLoggedIn ? '/profile' : loginLink">我的评论</router-link>
        </div>

        <div class="footer-col">
          <h4>管理</h4>
          <span>用户协议</span>
          <span>社区公约</span>
        </div>
      </div>
      <div class="footer-bottom container">
        <span>© 2026 矿大外卖你知我知 · CommentTogether</span>
        <span>Made for CUMT · 好好吃饭，认真生活</span>
      </div>
    </footer>

    <nav class="mobile-nav" aria-label="移动端导航">
      <router-link to="/" class="mobile-item" :class="{ active: activeTab === 'home' }">
        <el-icon><House /></el-icon><span>推荐</span>
      </router-link>
      <router-link to="/merchants" class="mobile-item" :class="{ active: activeTab === 'merchants' }">
        <el-icon><Shop /></el-icon><span>商家</span>
      </router-link>
      <button type="button" class="mobile-publish" @click="goWrite">
        <el-icon><Plus /></el-icon>
      </button>
      <button type="button" class="mobile-item" :class="{ active: activeTab === 'profile' }" @click="goProfile">
        <el-icon><User /></el-icon><span>我的</span>
      </button>
      <button type="button" class="mobile-item" @click="onMobileLogout">
        <el-icon><SwitchButton /></el-icon><span>退出</span>
      </button>
    </nav>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import BrandLogo from '@/components/BrandLogo.vue'
import UserAvatar from '@/components/UserAvatar.vue'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const scrolled = ref(false)

const activeTab = computed(() => {
  if (route.name === 'home') return 'home'
  if (route.name === 'merchants' || route.name === 'merchant-detail') return 'merchants'
  if (route.name === 'profile') return 'profile'
  return ''
})

const loginLink = computed(() => ({
  name: 'login',
  query: { redirect: route.fullPath === '/login' ? '/' : route.fullPath }
}))

function goWrite() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('登录后即可分享你的真实评价')
    router.push({ name: 'login', query: { redirect: '/write' } })
    return
  }
  router.push({ name: 'write' })
}

function goProfile() {
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: '/profile' } })
    return
  }
  router.push({ name: 'profile' })
}

async function onCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'write') {
    goWrite()
  } else if (command === 'logout') {
    await auth.logout()
    ElMessage.success('已退出登录，欢迎下次再来')
    router.push('/')
  }
}

async function onMobileLogout() {
  if (!auth.isLoggedIn) {
    ElMessage.warning('当前未登录')
    router.push({ name: 'login', query: { redirect: '/' } })
    return
  }
  try {
    await ElMessageBox.confirm('你要退出登录吗', '退出登录', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  await auth.logout()
  ElMessage.success('已退出登录，欢迎下次再来')
  router.push('/')
}

function handleScroll() {
  scrolled.value = window.scrollY > 12
}

onMounted(() => {
  handleScroll()
  window.addEventListener('scroll', handleScroll, { passive: true })
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.user-shell {
  min-height: 100vh;
}

.site-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  height: var(--ct-nav-height);
  transition: background 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
  border-bottom: 1px solid transparent;
}

.site-header.scrolled {
  background: rgba(249, 245, 237, 0.86);
  border-bottom-color: var(--ct-line);
  box-shadow: 0 8px 30px rgba(62, 46, 25, 0.06);
  backdrop-filter: blur(16px) saturate(1.4);
}

.header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  gap: 26px;
}

.brand-link {
  flex: 0 0 auto;
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 5px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: rgba(255, 253, 249, 0.58);
  backdrop-filter: blur(10px);
}

.nav-item {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 82px;
  height: 38px;
  border-radius: 999px;
  color: var(--ct-muted);
  font-size: 14px;
  font-weight: 700;
  transition: all 0.23s ease;
}

.nav-item:hover {
  color: var(--ct-ink);
}

.nav-item.active {
  background: var(--ct-ink);
  color: #fffaf2;
  box-shadow: 0 6px 16px rgba(39, 34, 27, 0.17);
}

.nav-dot {
  position: absolute;
  bottom: 5px;
  left: 50%;
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--ct-primary);
  transform: translateX(-50%) scale(0);
  transition: transform 0.2s ease;
}

.nav-item.active .nav-dot {
  transform: translateX(-50%) scale(1);
  background: #efa05d;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.write-action {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 40px;
  padding: 0 15px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: transparent;
  color: var(--ct-ink-soft);
  font-size: 13px;
  font-weight: 650;
  cursor: pointer;
  transition: all 0.2s ease;
}

.write-action:hover {
  border-color: var(--ct-primary);
  background: var(--ct-primary-soft);
  color: var(--ct-primary-deep);
}

.login-link {
  color: var(--ct-ink-soft);
  font-size: 13.5px;
  font-weight: 650;
  transition: color 0.2s ease;
}

.mobile-login {
  display: none;
}

.login-link:hover {
  color: var(--ct-primary);
}

.join-btn {
  display: inline-flex;
  align-items: center;
  height: 39px;
  padding: 0 17px;
  border-radius: 999px;
  background: var(--ct-ink);
  color: #fffaf2;
  font-size: 12.5px;
  font-weight: 700;
  transition: all 0.2s ease;
}

.join-btn:hover {
  background: var(--ct-primary);
  transform: translateY(-1px);
}

.user-cluster {
  display: flex;
  align-items: center;
  gap: 3px;
}

.avatar-link {
  display: inline-flex;
  border-radius: 50%;
  transition: transform 0.2s ease;
}

.avatar-link:hover {
  transform: translateY(-1px);
}

.user-menu-trigger {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 34px;
  padding: 0 5px;
  border: 0;
  border-radius: 999px;
  background: transparent;
  cursor: pointer;
  transition: background 0.2s ease;
}

.user-menu-trigger:hover {
  background: rgba(255, 253, 249, 0.85);
}

.user-name {
  max-width: 72px;
  overflow: hidden;
  color: var(--ct-ink-soft);
  font-size: 12.5px;
  font-weight: 650;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.caret {
  color: var(--ct-muted);
  font-size: 11px;
}

.layout-main {
  min-height: 70vh;
}

.site-footer {
  position: relative;
  padding: 52px 0 26px;
  background: #242019;
  color: rgba(255, 249, 239, 0.72);
  overflow: hidden;
}

.site-footer::before {
  content: "";
  position: absolute;
  top: -130px;
  right: 8%;
  width: 400px;
  height: 280px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(226, 91, 53, 0.15), transparent 68%);
  pointer-events: none;
}

.footer-inner {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 48px;
  position: relative;
}

.footer-brand p {
  margin: 18px 0;
  color: rgba(255, 249, 239, 0.54);
  font-size: 12.5px;
  line-height: 1.9;
}

.footer-badge {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 5px 11px;
  border: 1px solid rgba(255, 249, 239, 0.14);
  border-radius: 999px;
  color: rgba(255, 249, 239, 0.55);
  font-size: 10px;
  letter-spacing: 0.04em;
}

.footer-badge .dot {
  color: #79b28f;
  background: #79b28f;
  animation: pulse-dot 2.2s infinite;
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: 11px;
  padding-top: 6px;
}

.footer-col h4 {
  margin: 0 0 5px;
  color: #fff9ef;
  font-size: 12px;
  font-weight: 750;
  letter-spacing: 0.08em;
}

.footer-col a,
.footer-col span {
  color: rgba(255, 249, 239, 0.54);
  font-size: 12px;
  transition: color 0.2s ease;
}

.footer-col a:hover {
  color: #f1aa7e;
}

.footer-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 44px;
  padding-top: 19px;
  border-top: 1px solid rgba(255, 249, 239, 0.09);
  color: rgba(255, 249, 239, 0.35);
  font-size: 10.5px;
  letter-spacing: 0.02em;
}

.mobile-nav {
  display: none;
}

@media (max-width: 960px) {
  .write-action span,
  .user-name {
    display: none;
  }

  .write-action {
    width: 40px;
    padding: 0;
    justify-content: center;
    border-radius: 50%;
  }

  .footer-inner {
    grid-template-columns: 1.6fr 1fr 1fr;
    gap: 32px;
  }

  .footer-col:last-child {
    display: none;
  }
}

@media (max-width: 760px) {
  .site-header {
    height: 64px;
    background: rgba(249, 245, 237, 0.9);
    backdrop-filter: blur(14px);
    border-bottom-color: var(--ct-line);
  }

  .header-inner {
    gap: 10px;
  }

  .main-nav,
  .write-action,
  .login-link,
  .join-btn {
    display: none;
  }

  .user-menu-trigger {
    height: 30px;
    padding: 0 2px;
  }

  .mobile-login {
    display: inline-flex;
    align-items: center;
    height: 32px;
    padding: 0 13px;
    border-radius: 999px;
    background: var(--ct-ink);
    color: #fff9ef;
    font-size: 11px;
    font-weight: 650;
  }

  .header-actions {
    gap: 8px;
  }

  .site-footer {
    padding: 38px 0 94px;
  }

  .footer-inner {
    grid-template-columns: 1fr 1fr;
    gap: 26px;
  }

  .footer-brand {
    grid-column: 1 / -1;
  }

  .footer-brand p {
    margin: 13px 0;
  }

  .footer-bottom {
    flex-direction: column;
    align-items: flex-start;
    gap: 7px;
    margin-top: 30px;
  }

  .mobile-nav {
    position: fixed;
    left: 12px;
    right: 12px;
    bottom: max(10px, env(safe-area-inset-bottom));
    z-index: 110;
    display: flex;
    align-items: center;
    justify-content: space-around;
    height: 64px;
    padding: 0 8px;
    border: 1px solid rgba(58, 45, 27, 0.12);
    border-radius: 20px;
    background: rgba(255, 252, 246, 0.94);
    box-shadow: 0 12px 36px rgba(47, 36, 19, 0.16);
    backdrop-filter: blur(18px);
  }

  .mobile-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 3px;
    width: 54px;
    height: 50px;
    border: 0;
    background: transparent;
    color: var(--ct-muted);
    font-size: 9.5px;
    font-weight: 600;
    cursor: pointer;
  }

  .mobile-item .el-icon {
    font-size: 19px;
  }

  .mobile-item.active {
    color: var(--ct-primary);
  }

  .mobile-publish {
    display: grid;
    place-items: center;
    width: 50px;
    height: 50px;
    margin-top: -23px;
    border: 4px solid rgba(255, 252, 246, 0.95);
    border-radius: 50%;
    background: var(--ct-primary);
    color: #fff;
    font-size: 22px;
    box-shadow: 0 8px 22px rgba(200, 70, 35, 0.34);
    cursor: pointer;
  }
}
</style>
