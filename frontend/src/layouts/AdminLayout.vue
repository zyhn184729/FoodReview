<template>
  <div class="admin-shell">
    <div v-if="sidebarOpen" class="sidebar-backdrop" @click="sidebarOpen = false" />
    <aside class="admin-sidebar" :class="{ open: sidebarOpen }">
      <div class="sidebar-brand">
        <BrandLogo light compact />
        <span class="admin-console">ADMIN CONSOLE</span>
      </div>

      <div class="sidebar-section-label">运营管理</div>
      <nav class="admin-nav">
        <router-link
          v-for="item in navItems"
          :key="item.name"
          :to="{ name: item.name }"
          class="admin-nav-item"
          :class="{ active: route.name === item.name }"
          @click="sidebarOpen = false"
        >
          <span class="nav-icon"><el-icon><component :is="item.icon" /></el-icon></span>
          <span class="nav-label">{{ item.label }}</span>
          <span class="nav-active-dot" />
        </router-link>
      </nav>

      <div class="sidebar-spacer" />

      <div class="system-card">
        <div class="system-title">
          <span class="system-dot" />
          <span>系统运行中</span>
        </div>
        <div class="system-row"><span>在线用户</span><strong>{{ online || '—' }}</strong></div>
        <div class="system-row"><span>服务框架</span><strong>Spring Boot</strong></div>
        <div class="system-row"><span>数据库</span><strong>MySQL 8</strong></div>
      </div>

      <div class="sidebar-footer">
        <router-link to="/" class="sidebar-link"><el-icon><House /></el-icon>返回用户端</router-link>
        <button type="button" class="sidebar-link" @click="logout"><el-icon><SwitchButton /></el-icon>退出登录</button>
      </div>
    </aside>

    <div class="admin-body">
      <header class="admin-topbar">
        <button class="menu-toggle" type="button" @click="sidebarOpen = true">
          <el-icon><Menu /></el-icon>
        </button>
        <div class="topbar-breadcrumb">
          <span class="breadcrumb-root">管理后台</span>
          <el-icon><ArrowRight /></el-icon>
          <strong>{{ pageTitle }}</strong>
        </div>

        <div class="topbar-right">
          <span class="realtime-pill" :class="{ on: connected }">
            <i class="dot" />{{ connected ? `实时 · ${online || 1} 人在线` : '实时连接中' }}
          </span>
          <el-dropdown trigger="click" placement="bottom-end">
            <button class="admin-user" type="button">
              <span class="admin-avatar">管</span>
              <span class="admin-user-info">
                <strong>{{ adminAuth.nickname }}</strong>
                <small>平台管理员</small>
              </span>
              <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/')">
                  <el-icon><House /></el-icon>访问用户端
                </el-dropdown-item>
                <el-dropdown-item @click="router.push('/admin/login')">
                  <el-icon><RefreshRight /></el-icon>切换账号
                </el-dropdown-item>
                <el-dropdown-item divided @click="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import BrandLogo from '@/components/BrandLogo.vue'
import { useAdminAuthStore } from '@/stores/adminAuth'
import { useRealtime } from '@/composables/useRealtime'

const route = useRoute()
const router = useRouter()
const adminAuth = useAdminAuthStore()
const sidebarOpen = ref(false)
const isMobile = ref(window.innerWidth <= 1000)

const navItems = [
  { name: 'admin-dashboard', label: '数据看板', icon: 'DataAnalysis' },
  { name: 'admin-users', label: '用户管理', icon: 'User' },
  { name: 'admin-merchants', label: '商家管理', icon: 'Shop' },
  { name: 'admin-posts', label: '帖子管理', icon: 'Document' },
  { name: 'admin-comments', label: '评论管理', icon: 'ChatDotSquare' }
]

const pageTitle = computed(() => route.meta.title || '管理后台')
const { online, connected } = useRealtime()

function handleResize() {
  isMobile.value = window.innerWidth <= 1000
  if (!isMobile.value) sidebarOpen.value = false
}

async function logout() {
  await adminAuth.logout()
  ElMessage.success('已退出管理员账号')
  router.replace('/admin/login')
}

watch(() => route.fullPath, () => {
  sidebarOpen.value = false
})

onMounted(() => {
  window.addEventListener('resize', handleResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.admin-shell {
  display: flex;
  min-height: 100vh;
  background: #f3eee5;
}

.admin-sidebar {
  position: fixed;
  top: 0;
  bottom: 0;
  left: 0;
  z-index: 90;
  display: flex;
  flex-direction: column;
  width: 242px;
  padding: 25px 15px 18px;
  background:
    radial-gradient(400px 260px at 15% 0%, rgba(195, 122, 63, 0.14), transparent 62%),
    #171c18;
  color: #efe8db;
  transition: transform 0.3s cubic-bezier(0.2, 0.75, 0.3, 1);
}

.sidebar-brand {
  display: flex;
  flex-direction: column;
  gap: 9px;
  padding: 0 9px 26px;
}

.admin-console {
  color: rgba(239, 232, 219, 0.3);
  font-size: 7.5px;
  font-weight: 800;
  letter-spacing: 0.2em;
  padding-left: 53px;
}

.sidebar-section-label {
  padding: 0 13px 9px;
  color: rgba(239, 232, 219, 0.28);
  font-size: 7.5px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.admin-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.admin-nav-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 11px;
  height: 45px;
  padding: 0 13px;
  border-radius: 10px;
  color: rgba(239, 232, 219, 0.55);
  font-size: 12px;
  font-weight: 600;
  transition: all 0.22s ease;
}

.admin-nav-item:hover {
  background: rgba(255, 250, 240, 0.06);
  color: rgba(239, 232, 219, 0.9);
}

.admin-nav-item.active {
  background: rgba(236, 191, 128, 0.12);
  color: #f3d3a5;
  box-shadow: inset 0 0 0 1px rgba(236, 191, 128, 0.13);
}

.nav-icon {
  display: grid;
  place-items: center;
  width: 23px;
  height: 23px;
  border-radius: 7px;
  font-size: 14px;
}

.admin-nav-item.active .nav-icon {
  color: #e4b16b;
}

.nav-active-dot {
  position: absolute;
  right: 12px;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #e4b16b;
  opacity: 0;
  transform: scale(0.4);
  transition: all 0.2s ease;
}

.admin-nav-item.active .nav-active-dot {
  opacity: 1;
  transform: scale(1);
}

.sidebar-spacer {
  flex: 1;
}

.system-card {
  margin: 0 5px 16px;
  padding: 13px 13px 11px;
  border: 1px solid rgba(239, 232, 219, 0.09);
  border-radius: 12px;
  background: rgba(255, 250, 240, 0.035);
}

.system-title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
  color: rgba(239, 232, 219, 0.58);
  font-size: 8.5px;
}

.system-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #6fae86;
  box-shadow: 0 0 0 3px rgba(111, 174, 134, 0.1);
}

.system-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 3px 0;
  color: rgba(239, 232, 219, 0.28);
  font-size: 8px;
}

.system-row strong {
  color: rgba(239, 232, 219, 0.55);
  font-weight: 500;
}

.sidebar-footer {
  display: flex;
  flex-direction: column;
  gap: 1px;
  padding-top: 11px;
  border-top: 1px solid rgba(239, 232, 219, 0.08);
}

.sidebar-link {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: rgba(239, 232, 219, 0.4);
  font-size: 9.5px;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s ease;
}

.sidebar-link:hover {
  background: rgba(255, 250, 240, 0.06);
  color: rgba(239, 232, 219, 0.8);
}

.admin-body {
  flex: 1;
  min-width: 0;
  margin-left: 242px;
}

.admin-topbar {
  position: sticky;
  top: 0;
  z-index: 70;
  display: flex;
  align-items: center;
  gap: 17px;
  height: 68px;
  padding: 0 32px;
  border-bottom: 1px solid rgba(58, 45, 27, 0.08);
  background: rgba(247, 243, 235, 0.87);
  backdrop-filter: blur(16px) saturate(1.3);
}

.menu-toggle {
  display: none;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: 1px solid var(--ct-line);
  border-radius: 9px;
  background: var(--ct-surface);
  color: var(--ct-ink-soft);
  font-size: 16px;
  cursor: pointer;
}

.topbar-breadcrumb {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
  color: var(--ct-muted);
  font-size: 10px;
}

.breadcrumb-root {
  white-space: nowrap;
}

.topbar-breadcrumb .el-icon {
  font-size: 9px;
  opacity: 0.5;
}

.topbar-breadcrumb strong {
  overflow: hidden;
  color: var(--ct-ink);
  font-size: 11.5px;
  font-weight: 700;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-left: auto;
}

.realtime-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 11px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: rgba(255, 253, 249, 0.58);
  color: var(--ct-muted);
  font-size: 8.5px;
  white-space: nowrap;
}

.realtime-pill .dot {
  width: 5px;
  height: 5px;
  background: #b6aa98;
}

.realtime-pill.on {
  color: var(--ct-green);
}

.realtime-pill.on .dot {
  background: #57a27b;
  animation: pulse-dot 2s infinite;
}

.admin-user {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 5px;
  border: 0;
  border-radius: 9px;
  background: transparent;
  cursor: pointer;
  transition: background 0.2s ease;
}

.admin-user:hover {
  background: rgba(255, 253, 249, 0.7);
}

.admin-avatar {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: var(--ct-green);
  color: #f8f2e5;
  font-size: 12px;
  font-weight: 750;
}

.admin-user-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  line-height: 1.35;
}

.admin-user-info strong {
  font-size: 10.5px;
  font-weight: 700;
}

.admin-user-info small {
  color: var(--ct-muted);
  font-size: 8px;
}

.admin-user > .el-icon {
  color: var(--ct-muted);
  font-size: 9px;
}

.admin-main {
  width: min(1400px, 100%);
  margin: 0 auto;
  padding: 28px 32px 45px;
}

.sidebar-backdrop {
  display: none;
}

@media (max-width: 1000px) {
  .admin-sidebar {
    transform: translateX(-100%);
    box-shadow: 20px 0 60px rgba(0, 0, 0, 0.24);
  }

  .admin-sidebar.open {
    transform: translateX(0);
  }

  .admin-body {
    margin-left: 0;
  }

  .menu-toggle {
    display: inline-flex;
  }

  .sidebar-backdrop {
    display: block;
    position: fixed;
    inset: 0;
    z-index: 85;
    background: rgba(20, 17, 12, 0.38);
    backdrop-filter: blur(2px);
  }

  .admin-topbar {
    padding: 0 20px;
  }
}

@media (max-width: 700px) {
  .admin-topbar {
    height: 61px;
    padding: 0 15px;
  }

  .realtime-pill {
    display: none;
  }

  .admin-user-info {
    display: none;
  }

  .topbar-breadcrumb .breadcrumb-root,
  .topbar-breadcrumb .el-icon {
    display: none;
  }

  .admin-main {
    padding: 20px 15px 35px;
  }
}
</style>
