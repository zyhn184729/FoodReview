import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

export function useRequireLogin() {
  const auth = useAuthStore()
  const route = useRoute()
  const router = useRouter()

  return function ensureLogin(message = '登录后才能继续操作', redirect = route.fullPath) {
    if (auth.isLoggedIn) return true
    ElMessage.warning(message)
    router.push({ name: 'login', query: { redirect } })
    return false
  }
}
