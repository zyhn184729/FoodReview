<template>
  <div class="profile-page page-main">
    <div class="container profile-container">
      <section class="profile-hero fade-up">
        <div class="hero-bg" />
        <div class="hero-overlay" />
        <div class="profile-hero-inner">
          <div class="avatar-wrap">
            <UserAvatar :name="auth.nickname" :src="auth.user?.avatar" :size="92" ring />
            <button class="avatar-edit" type="button" title="更换头像" @click="triggerAvatar">
              <el-icon v-if="avatarUploading" class="is-loading"><Loading /></el-icon>
              <el-icon v-else><Camera /></el-icon>
            </button>
            <input ref="avatarInput" type="file" accept="image/jpeg,image/png,image/webp,image/gif" hidden @change="onAvatarChange" />
          </div>

          <div class="profile-identity">
            <div class="identity-top">
              <h1>{{ auth.nickname }}</h1>
              <span class="member-badge"><el-icon><Medal /></el-icon>矿大食评人</span>
            </div>
            <p class="identity-meta">
              <span>UID {{ auth.uid }}</span>
              <span class="sep">·</span>
              <span>{{ joinText }}</span>
              <span class="sep">·</span>
              <span>认真吃饭第 {{ joinDays }} 天</span>
            </p>
            <p class="identity-quote">“把吃过的每一顿，都写进校园味觉地图。”</p>
          </div>

          <div class="hero-stats">
            <div class="hero-stat">
              <strong>{{ postsTotal }}</strong>
              <span>篇帖子</span>
            </div>
            <div class="hero-stat">
              <strong>{{ myComments.length }}</strong>
              <span>条评论</span>
            </div>
            <div class="hero-stat">
              <strong>{{ joinDays }}</strong>
              <span>天陪伴</span>
            </div>
          </div>
        </div>
      </section>

      <div class="profile-layout">
        <main class="content-column">
          <div class="tab-bar">
            <button
              class="tab-item"
              :class="{ active: activeTab === 'posts' }"
              type="button"
              @click="activeTab = 'posts'"
            >
              我的帖子
              <span>{{ postsTotal }}</span>
            </button>
            <button
              class="tab-item"
              :class="{ active: activeTab === 'comments' }"
              type="button"
              @click="activeTab = 'comments'"
            >
              我的评论
              <span>{{ myComments.length }}</span>
            </button>
            <router-link to="/write" class="new-post-link">
              <el-icon><Plus /></el-icon>写新评价
            </router-link>
          </div>

          <div v-if="loading" class="profile-loading">
            <div v-for="index in 3" :key="index" class="row-skeleton shimmer" />
          </div>

          <template v-else-if="activeTab === 'posts'">
            <div v-if="myPosts.length" class="my-list">
              <div v-for="post in myPosts" :key="post.pid" class="my-post-row">
                <router-link :to="`/posts/${post.pid}`" class="row-main">
                  <span class="row-cover" :class="{ 'cover-fallback': !post.images?.[0] }">
                    <img v-if="post.images?.[0]" :src="post.images[0]" :alt="post.title" />
                  </span>
                  <span class="row-content">
                    <span class="row-top">
                      <span class="row-title">{{ post.title }}</span>
                      <span class="row-rating"><el-icon><StarFilled /></el-icon>{{ Number(post.rating).toFixed(1) }}</span>
                    </span>
                    <span class="row-meta">
                      <span v-if="post.merchantName">{{ post.merchantName }}</span>
                      <span>{{ timeAgo(post.createdAt) }}</span>
                      <span>{{ post.commentCount || 0 }} 条评论</span>
                    </span>
                    <span class="row-excerpt">{{ excerpt(post.content, 50) }}</span>
                  </span>
                  <span class="row-arrow"><el-icon><Right /></el-icon></span>
                </router-link>
                <div class="row-actions">
                  <router-link class="row-edit" :to="`/posts/${post.pid}/edit`">修改</router-link>
                  <button class="row-delete" type="button" @click.stop="deletePost(post)">删除</button>
                </div>
              </div>
            </div>
            <EmptyState
              v-else
              icon="EditPen"
              title="还没有发布过帖子"
              description="第一次记录，从今天这顿饭开始。"
            >
              <router-link to="/write" class="ct-btn is-sm">去写第一条</router-link>
            </EmptyState>
          </template>

          <template v-else>
            <div v-if="myComments.length" class="my-list">
              <div v-for="comment in myComments" :key="comment.cid" class="my-comment-row">
                <router-link :to="`/posts/${comment.pid}`" class="comment-row-main">
                  <span class="comment-quote"><el-icon><ChatLineSquare /></el-icon></span>
                  <span class="comment-row-content">
                    <span class="comment-row-text">{{ comment.content }}</span>
                    <span class="comment-row-meta">
                      评论于《{{ comment.postTitle }}》
                      <span>·</span>
                      {{ timeAgo(comment.createdAt) }}
                    </span>
                  </span>
                  <span class="row-arrow"><el-icon><Right /></el-icon></span>
                </router-link>
                <button class="row-delete" type="button" @click.stop="deleteComment(comment)">删除</button>
              </div>
            </div>
            <EmptyState
              v-else
              icon="ChatDotSquare"
              title="还没有发表过评论"
              description="看到有共鸣的食评，留下你的想法吧。"
            >
              <router-link to="/" class="ct-btn is-sm">去逛逛推荐</router-link>
            </EmptyState>
          </template>
        </main>

        <aside class="settings-column">
          <div class="settings-card surface-card">
            <div class="settings-head">
              <span class="settings-icon"><el-icon><Setting /></el-icon></span>
              <div>
                <h3>账号设置</h3>
                <p>管理你的公开资料与账号安全。</p>
              </div>
            </div>

            <div class="setting-block">
              <label>昵称</label>
              <div class="inline-edit">
                <el-input v-model="nicknameDraft" maxlength="20" placeholder="输入新昵称" />
                <button
                  class="save-mini"
                  type="button"
                  :disabled="savingNickname || !nicknameDraft.trim() || nicknameDraft.trim() === auth.nickname"
                  @click="saveNickname"
                >
                  {{ savingNickname ? '保存中' : '保存' }}
                </button>
              </div>
              <p class="setting-hint">昵称会显示在你发布的所有帖子和评论上。</p>
            </div>

            <div class="setting-block">
              <label>头像</label>
              <button class="avatar-setting" type="button" @click="triggerAvatar">
                <UserAvatar :name="auth.nickname" :src="auth.user?.avatar" :size="44" />
                <span>{{ avatarUploading ? '正在上传…' : '上传新头像' }}</span>
                <el-icon><Upload /></el-icon>
              </button>
              <p class="setting-hint">建议使用正方形图片，支持 JPG / PNG / WEBP。</p>
            </div>

            <div class="setting-block">
              <label>账号安全</label>
              <button class="setting-row-btn" type="button" @click="openPasswordDialog">
                <span><el-icon><Lock /></el-icon>修改登录密码</span>
                <el-icon><Right /></el-icon>
              </button>
              <button class="setting-row-btn" type="button" @click="showAccountInfo = !showAccountInfo">
                <span><el-icon><Postcard /></el-icon>账号信息</span>
                <el-icon><ArrowDown /></el-icon>
              </button>
              <div v-if="showAccountInfo" class="account-info">
                <div><span>用户名</span><strong>{{ auth.user?.username }}</strong></div>
                <div><span>UID</span><strong>{{ auth.uid }}</strong></div>
                <div><span>注册时间</span><strong>{{ formatDate(auth.user?.createdAt) }}</strong></div>
              </div>
            </div>

            <button class="logout-btn" type="button" @click="logout">
              <el-icon><SwitchButton /></el-icon>退出登录
            </button>
          </div>

          <div class="profile-note">
            <el-icon><Sunny /></el-icon>
            <p>今天也要好好吃饭。<br />你的每一次真诚分享，都在让校园味觉地图更完整。</p>
          </div>
        </aside>
      </div>
    </div>

    <el-dialog v-model="passwordDialog" title="修改登录密码" width="430px" :close-on-click-modal="false">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top">
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="6-32 位新密码" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialog = false">取消</el-button>
        <el-button type="primary" :loading="changingPassword" @click="changePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'
import UserAvatar from '@/components/UserAvatar.vue'
import EmptyState from '@/components/EmptyState.vue'
import { meApi, postApi, uploadApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { excerpt, formatDate, timeAgo } from '@/utils/format'

const router = useRouter()
const auth = useAuthStore()

const activeTab = ref('posts')
const loading = ref(true)
const myPosts = ref([])
const myComments = ref([])
const postsTotal = ref(0)
const nicknameDraft = ref(auth.nickname)
const savingNickname = ref(false)
const avatarUploading = ref(false)
const avatarInput = ref(null)
const showAccountInfo = ref(false)

const passwordDialog = ref(false)
const passwordFormRef = ref(null)
const changingPassword = ref(false)
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const joinDays = computed(() => {
  const created = auth.user?.createdAt
  if (!created) return 1
  return Math.max(1, dayjs().diff(dayjs(created), 'day') + 1)
})

const joinText = computed(() => `${formatDate(auth.user?.createdAt)} 加入`)

const validatePasswordConfirm = (rule, value, callback) => {
  if (!value) callback(new Error('请再次输入新密码'))
  else if (value !== passwordForm.newPassword) callback(new Error('两次输入的新密码不一致'))
  else callback()
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validatePasswordConfirm, trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const [postData, commentData, me] = await Promise.all([
      meApi.posts({ page: 1, size: 50 }),
      meApi.comments(),
      auth.fetchMe()
    ])
    myPosts.value = postData.list
    postsTotal.value = postData.total
    myComments.value = commentData
    if (me) {
      nicknameDraft.value = me.nickname
    }
  } finally {
    loading.value = false
  }
}

async function saveNickname() {
  if (savingNickname.value) return
  savingNickname.value = true
  try {
    const user = await meApi.profile({
      nickname: nicknameDraft.value.trim(),
      avatar: auth.user?.avatar || null
    })
    auth.setUser(user)
    ElMessage.success('昵称已更新')
  } finally {
    savingNickname.value = false
  }
}

function triggerAvatar() {
  if (avatarUploading.value) return
  avatarInput.value?.click()
}

async function onAvatarChange(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('头像不能超过 10MB')
    return
  }
  avatarUploading.value = true
  try {
    const uploaded = await uploadApi.upload(file)
    const user = await meApi.profile({
      nickname: auth.nickname,
      avatar: uploaded.url
    })
    auth.setUser(user)
    ElMessage.success('头像已更新')
  } finally {
    avatarUploading.value = false
  }
}

function openPasswordDialog() {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialog.value = true
}

async function changePassword() {
  try {
    await passwordFormRef.value.validate()
  } catch {
    return
  }
  changingPassword.value = true
  try {
    await meApi.password({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    passwordDialog.value = false
    ElMessage.success('密码修改成功，请记住新密码')
  } finally {
    changingPassword.value = false
  }
}

async function deletePost(post) {
  try {
    await ElMessageBox.confirm('删除后帖子和评论将不再展示，确定继续吗？', '删除帖子', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  await postApi.remove(post.pid)
  myPosts.value = myPosts.value.filter((item) => item.pid !== post.pid)
  postsTotal.value = Math.max(0, postsTotal.value - 1)
  ElMessage.success('帖子已删除')
}

async function deleteComment(comment) {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '删除评论', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  await postApi.deleteComment(comment.cid)
  myComments.value = myComments.value.filter((item) => item.cid !== comment.cid)
  ElMessage.success('评论已删除')
}

async function logout() {
  await auth.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(loadData)
</script>

<style scoped>
.profile-page {
  overflow: hidden;
}

.profile-container {
  max-width: 1120px;
}

.profile-hero {
  position: relative;
  min-height: 260px;
  overflow: hidden;
  border-radius: 26px;
  background: #2c4b40;
  box-shadow: var(--ct-shadow-md);
}

.hero-bg {
  position: absolute;
  inset: 0;
  background-image: url('/images/posts/salad-close.jpg');
  background-size: cover;
  background-position: center 38%;
  opacity: 0.42;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgba(25, 42, 35, 0.94) 0%, rgba(31, 50, 42, 0.78) 50%, rgba(32, 44, 36, 0.35) 100%),
    radial-gradient(circle at 88% 20%, rgba(224, 167, 92, 0.3), transparent 44%);
}

.profile-hero-inner {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 22px;
  min-height: 260px;
  padding: 36px 37px;
  color: #f9f2e6;
}

.avatar-wrap {
  position: relative;
  flex: 0 0 auto;
}

.avatar-edit {
  position: absolute;
  right: -2px;
  bottom: 0;
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border: 2px solid #2d4b40;
  border-radius: 50%;
  background: #f3e8d7;
  color: var(--ct-ink);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.avatar-edit:hover {
  background: var(--ct-primary);
  color: #fff;
}

.profile-identity {
  min-width: 0;
}

.identity-top {
  display: flex;
  align-items: center;
  gap: 11px;
  flex-wrap: wrap;
}

.identity-top h1 {
  margin: 0;
  font-size: 31px;
  font-weight: 850;
  line-height: 1.2;
  letter-spacing: -0.04em;
}

.member-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 9px;
  border: 1px solid rgba(242, 223, 190, 0.22);
  border-radius: 999px;
  background: rgba(242, 223, 190, 0.1);
  color: #eac38a;
  font-size: 9px;
  font-weight: 650;
}

.identity-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin: 8px 0 12px;
  color: rgba(249, 242, 230, 0.55);
  font-size: 10px;
}

.identity-meta .sep {
  opacity: 0.4;
}

.identity-quote {
  margin: 0;
  color: rgba(249, 242, 230, 0.64);
  font-family: var(--ct-font-serif);
  font-size: 11.5px;
  font-style: italic;
}

.hero-stats {
  display: flex;
  align-items: center;
  gap: 0;
  margin-left: auto;
  border: 1px solid rgba(249, 242, 230, 0.16);
  border-radius: 16px;
  background: rgba(249, 242, 230, 0.07);
  backdrop-filter: blur(10px);
}

.hero-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 82px;
  padding: 14px 16px;
  border-right: 1px solid rgba(249, 242, 230, 0.12);
}

.hero-stat:last-child {
  border-right: 0;
}

.hero-stat strong {
  color: #f4cf98;
  font-family: var(--ct-font-serif);
  font-size: 25px;
  font-weight: 700;
  line-height: 1;
}

.hero-stat span {
  margin-top: 5px;
  color: rgba(249, 242, 230, 0.5);
  font-size: 8.5px;
}

.profile-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 316px;
  gap: 27px;
  align-items: start;
  margin-top: 28px;
}

.tab-bar {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 5px;
  margin-bottom: 16px;
  border: 1px solid var(--ct-line);
  border-radius: 999px;
  background: rgba(255, 253, 249, 0.7);
  width: fit-content;
}

.tab-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 37px;
  padding: 0 15px;
  border: 0;
  border-radius: 999px;
  background: transparent;
  color: var(--ct-muted);
  font-size: 12px;
  font-weight: 650;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-item span {
  display: grid;
  place-items: center;
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  border-radius: 99px;
  background: var(--ct-bg-deep);
  color: var(--ct-muted);
  font-size: 8.5px;
}

.tab-item.active {
  background: var(--ct-ink);
  color: #fff9ef;
  box-shadow: 0 5px 14px rgba(39, 34, 27, 0.15);
}

.tab-item.active span {
  background: rgba(255, 249, 239, 0.16);
  color: #f4d7b2;
}

.new-post-link {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  margin-left: 7px;
  padding: 0 12px;
  color: var(--ct-primary-deep);
  font-size: 10.5px;
  font-weight: 650;
}

.my-list {
  overflow: hidden;
  border: 1px solid var(--ct-line);
  border-radius: var(--ct-radius);
  background: rgba(255, 253, 249, 0.8);
}

.my-post-row,
.my-comment-row {
  display: flex;
  align-items: stretch;
  border-bottom: 1px solid var(--ct-line);
  transition: background 0.2s ease;
}

.my-post-row:last-child,
.my-comment-row:last-child {
  border-bottom: 0;
}

.my-post-row:hover,
.my-comment-row:hover {
  background: rgba(255, 253, 249, 0.92);
}

.row-main,
.comment-row-main {
  display: flex;
  align-items: center;
  gap: 14px;
  flex: 1;
  min-width: 0;
  padding: 14px 16px;
}

.row-cover {
  flex: 0 0 auto;
  width: 94px;
  height: 70px;
  overflow: hidden;
  border-radius: 10px;
  background: var(--ct-bg-deep);
}

.row-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.row-content {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.row-top {
  display: flex;
  align-items: center;
  gap: 8px;
}

.row-title {
  overflow: hidden;
  font-size: 13.5px;
  font-weight: 750;
  letter-spacing: -0.02em;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.row-rating {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  flex: 0 0 auto;
  color: #b47a22;
  font-size: 10px;
  font-weight: 750;
}

.row-meta {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-top: 4px;
  color: var(--ct-muted);
  font-size: 9px;
}

.row-meta span + span::before {
  content: "·";
  margin-right: 9px;
}

.row-excerpt {
  margin-top: 6px;
  overflow: hidden;
  color: var(--ct-muted);
  font-size: 10.5px;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.row-arrow {
  flex: 0 0 auto;
  color: #b8ac99;
  font-size: 11px;
}

.row-actions {
  display: flex;
  align-items: center;
  gap: 2px;
  flex: 0 0 auto;
  align-self: center;
  margin-right: 15px;
}

.row-edit,
.row-delete {
  flex: 0 0 auto;
  padding: 4px 8px;
  border: 1px solid transparent;
  border-radius: 999px;
  background: transparent;
  color: #b8ac99;
  font-size: 9px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.row-edit:hover {
  border-color: rgba(226, 91, 53, 0.2);
  background: rgba(226, 91, 53, 0.06);
  color: var(--ct-primary-deep);
}

.row-delete:hover {
  border-color: rgba(199, 68, 43, 0.2);
  background: rgba(199, 68, 43, 0.07);
  color: var(--ct-danger);
}

.comment-row-main {
  gap: 12px;
}

.comment-quote {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: var(--ct-green-soft);
  color: var(--ct-green);
  font-size: 15px;
}

.comment-row-content {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.comment-row-text {
  font-size: 12px;
  color: var(--ct-ink-soft);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.comment-row-meta {
  margin-top: 5px;
  color: var(--ct-muted);
  font-size: 9px;
}

.comment-row-meta span {
  margin: 0 3px;
}

.profile-loading {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.row-skeleton {
  height: 96px;
  border-radius: 14px;
  background: #eee6da;
}

.shimmer {
  position: relative;
  overflow: hidden;
}

.shimmer::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.5), transparent);
  transform: translateX(-100%);
  animation: shimmer 1.6s infinite;
}

@keyframes shimmer {
  100% { transform: translateX(100%); }
}

.settings-column {
  position: sticky;
  top: calc(var(--ct-nav-height) + 20px);
}

.settings-card {
  padding: 22px 20px 18px;
}

.settings-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 17px;
  border-bottom: 1px solid var(--ct-line);
}

.settings-icon {
  display: grid;
  place-items: center;
  width: 35px;
  height: 35px;
  border-radius: 11px;
  background: var(--ct-gold-soft);
  color: #a37831;
  font-size: 16px;
}

.settings-head h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 800;
}

.settings-head p {
  margin: 2px 0 0;
  color: var(--ct-muted);
  font-size: 9px;
}

.setting-block {
  padding: 16px 0;
  border-bottom: 1px solid var(--ct-line);
}

.setting-block > label {
  display: block;
  margin-bottom: 8px;
  color: var(--ct-ink-soft);
  font-size: 10.5px;
  font-weight: 700;
}

.inline-edit {
  display: flex;
  gap: 7px;
}

.inline-edit :deep(.el-input__wrapper) {
  min-height: 35px;
  padding: 1px 10px;
}

.inline-edit :deep(.el-input__inner) {
  font-size: 11px;
}

.save-mini {
  flex: 0 0 auto;
  padding: 0 11px;
  border: 0;
  border-radius: 8px;
  background: var(--ct-ink);
  color: #fff9ef;
  font-size: 10px;
  font-weight: 650;
  cursor: pointer;
  transition: background 0.2s ease;
}

.save-mini:hover:not(:disabled) {
  background: var(--ct-primary);
}

.save-mini:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.setting-hint {
  margin: 6px 0 0;
  color: var(--ct-muted);
  font-size: 8.5px;
  line-height: 1.6;
}

.avatar-setting {
  display: flex;
  align-items: center;
  gap: 9px;
  width: 100%;
  padding: 7px 9px;
  border: 1px solid var(--ct-line);
  border-radius: 10px;
  background: var(--ct-surface-soft);
  color: var(--ct-ink-soft);
  font-size: 10.5px;
  cursor: pointer;
  transition: border-color 0.2s ease;
}

.avatar-setting:hover {
  border-color: var(--ct-primary);
}

.avatar-setting .el-icon:last-child {
  margin-left: auto;
  color: var(--ct-muted);
}

.setting-row-btn {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding: 8px 0;
  border: 0;
  background: transparent;
  color: var(--ct-ink-soft);
  font-size: 10.5px;
  cursor: pointer;
}

.setting-row-btn > span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.setting-row-btn > .el-icon {
  color: var(--ct-muted);
  font-size: 10px;
}

.setting-row-btn:hover {
  color: var(--ct-primary);
}

.account-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-top: 5px;
  padding: 9px 11px;
  border-radius: 9px;
  background: var(--ct-surface-soft);
}

.account-info div {
  display: flex;
  justify-content: space-between;
  color: var(--ct-muted);
  font-size: 8.5px;
}

.account-info strong {
  color: var(--ct-ink-soft);
  font-weight: 600;
}

.logout-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  width: 100%;
  margin-top: 15px;
  padding: 9px;
  border: 1px solid var(--ct-line);
  border-radius: 9px;
  background: transparent;
  color: var(--ct-muted);
  font-size: 10.5px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.logout-btn:hover {
  border-color: rgba(199, 68, 43, 0.24);
  background: rgba(199, 68, 43, 0.05);
  color: var(--ct-danger);
}

.profile-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 15px;
  padding: 14px 16px;
  border-radius: 13px;
  background: var(--ct-gold-soft);
  color: #906a2f;
}

.profile-note .el-icon {
  margin-top: 2px;
  color: #c18a30;
}

.profile-note p {
  margin: 0;
  font-size: 9px;
  line-height: 1.8;
}

@media (max-width: 980px) {
  .profile-layout {
    grid-template-columns: 1fr;
  }

  .settings-column {
    position: static;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 14px;
  }

  .profile-note {
    margin-top: 0;
    align-self: start;
  }
}

@media (max-width: 760px) {
  .profile-hero {
    min-height: auto;
  }

  .profile-hero-inner {
    flex-wrap: wrap;
    min-height: auto;
    padding: 26px 22px;
    gap: 15px;
  }

  .profile-identity {
    flex: 1;
  }

  .identity-top h1 {
    font-size: 26px;
  }

  .identity-quote {
    display: none;
  }

  .hero-stats {
    width: 100%;
    margin-left: 0;
    margin-top: 8px;
  }

  .hero-stat {
    flex: 1;
  }

  .tab-bar {
    width: 100%;
  }

  .tab-item {
    flex: 1;
    justify-content: center;
  }

  .new-post-link {
    flex: 0 0 auto;
    padding: 0 7px;
  }

  .row-cover {
    width: 67px;
    height: 58px;
  }

  .row-excerpt {
    display: none;
  }

  .row-actions {
    margin-right: 9px;
  }

  .settings-column {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .avatar-wrap :deep(.user-avatar) {
    width: 70px !important;
    height: 70px !important;
  }

  .identity-meta {
    gap: 4px;
  }

  .identity-meta span:nth-child(5),
  .identity-meta span:nth-child(6) {
    display: none;
  }

  .row-main {
    gap: 10px;
    padding: 11px;
  }

  .row-title {
    font-size: 12px;
  }

  .row-meta span:first-child {
    display: none;
  }

  .comment-row-main {
    padding: 12px 11px;
  }
}
</style>
