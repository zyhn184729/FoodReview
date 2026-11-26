<template>
  <router-link :to="{ name: 'post-detail', params: { pid: post.pid } }" class="post-card card-hover">
    <div class="post-cover" :class="{ 'cover-fallback': !cover || imageFailed }">
      <img
        v-if="cover && !imageFailed"
        :src="cover"
        :alt="post.title"
        loading="lazy"
        @error="imageFailed = true"
      />
      <div class="cover-shade" />
      <span v-if="post.merchantName" class="merchant-chip">
        <el-icon><Shop /></el-icon>{{ post.merchantName }}
      </span>
      <span v-if="post.featured" class="featured-mark">
        <el-icon><StarFilled /></el-icon>站长精选
      </span>
      <span class="rating-badge">
        <el-icon><StarFilled /></el-icon>{{ Number(post.rating || 0).toFixed(1) }}
      </span>
      <span v-if="post.images?.length > 1" class="photo-count">
        <el-icon><Picture /></el-icon>{{ post.images.length }}
      </span>
    </div>

    <div class="post-body">
      <div class="post-meta-top">
        <span class="time">{{ timeAgo(post.createdAt) }}</span>
        <span v-if="post.authorStatus === 'ANONYMIZED'" class="anon-tag">匿名</span>
      </div>
      <h3 class="post-title">{{ post.title }}</h3>
      <p class="post-excerpt">{{ excerpt(post.content, 58) }}</p>

      <div class="post-footer">
        <div class="author">
          <UserAvatar :name="post.authorName" :src="post.authorAvatar" :size="30" />
          <span class="author-name">{{ post.authorName }}</span>
        </div>
        <div class="metrics">
          <RatingStars :rating="post.rating" :size="11" :show-value="false" />
          <span class="comment-count">
            <el-icon><ChatDotRound /></el-icon>{{ post.commentCount || 0 }}
          </span>
        </div>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import UserAvatar from './UserAvatar.vue'
import RatingStars from './RatingStars.vue'
import { excerpt, timeAgo } from '@/utils/format'

const props = defineProps({
  post: { type: Object, required: true }
})

const imageFailed = ref(false)
const cover = computed(() => props.post.images?.[0] || '')
watch(() => props.post.pid, () => { imageFailed.value = false })
</script>

<style scoped>
.post-card {
  position: relative;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid var(--ct-line);
  border-radius: var(--ct-radius);
  background: rgba(255, 253, 249, 0.93);
  box-shadow: var(--ct-shadow-xs);
}

.post-cover {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: #e9dfd1;
}

.post-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.65s cubic-bezier(0.2, 0.75, 0.3, 1);
}

.post-card:hover .post-cover img {
  transform: scale(1.045);
}

.cover-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(22, 17, 10, 0.28) 0%, transparent 38%, rgba(22, 17, 10, 0.24) 100%);
  pointer-events: none;
}

.merchant-chip {
  position: absolute;
  top: 13px;
  left: 13px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  max-width: calc(100% - 120px);
  padding: 5px 10px;
  border-radius: 999px;
  background: rgba(255, 252, 245, 0.9);
  color: var(--ct-ink);
  font-size: 11.5px;
  font-weight: 700;
  backdrop-filter: blur(6px);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.merchant-chip .el-icon {
  color: var(--ct-primary);
  font-size: 12px;
}

.featured-mark {
  position: absolute;
  top: 13px;
  right: 13px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 5px 9px;
  border-radius: 999px;
  background: rgba(117, 80, 26, 0.82);
  color: #fff2cf;
  font-size: 10px;
  font-weight: 750;
  backdrop-filter: blur(7px);
}

.featured-mark .el-icon {
  color: #f3c364;
}

.rating-badge {
  position: absolute;
  right: 13px;
  bottom: 13px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(33, 27, 18, 0.72);
  color: #fff6e7;
  font-size: 12px;
  font-weight: 800;
  backdrop-filter: blur(8px);
}

.rating-badge .el-icon {
  color: #f0b64e;
}

.photo-count {
  position: absolute;
  left: 13px;
  bottom: 13px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 5px 9px;
  border-radius: 999px;
  background: rgba(33, 27, 18, 0.52);
  color: rgba(255, 250, 240, 0.9);
  font-size: 11px;
  font-weight: 650;
  backdrop-filter: blur(6px);
}

.post-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 18px 19px 17px;
}

.post-meta-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 7px;
  color: var(--ct-muted);
  font-size: 11.5px;
}

.anon-tag {
  padding: 1px 7px;
  border-radius: 99px;
  background: #eee8dd;
  font-size: 10px;
}

.post-title {
  margin: 0;
  color: var(--ct-ink);
  font-size: 18px;
  font-weight: 800;
  line-height: 1.42;
  letter-spacing: -0.025em;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.2s ease;
}

.post-card:hover .post-title {
  color: var(--ct-primary-deep);
}

.post-excerpt {
  margin: 8px 0 18px;
  color: var(--ct-muted);
  font-size: 13px;
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 14px;
  border-top: 1px solid var(--ct-line);
}

.author {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.author-name {
  max-width: 92px;
  overflow: hidden;
  color: var(--ct-ink-soft);
  font-size: 12px;
  font-weight: 650;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.metrics {
  display: flex;
  align-items: center;
  gap: 11px;
}

.comment-count {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: var(--ct-muted);
  font-size: 11.5px;
}

@media (max-width: 680px) {
  .post-cover {
    aspect-ratio: 1 / 1;
  }

  .merchant-chip {
    top: 8px;
    left: 8px;
    gap: 3px;
    max-width: calc(100% - 92px);
    padding: 3px 7px;
    font-size: 9px;
  }

  .featured-mark {
    top: 8px;
    right: 8px;
    gap: 3px;
    padding: 3px 6px;
    font-size: 8px;
  }

  .featured-mark .el-icon {
    font-size: 8px;
  }

  .merchant-chip .el-icon {
    font-size: 9px;
  }

  .rating-badge {
    right: 8px;
    bottom: 8px;
    gap: 2px;
    padding: 4px 7px;
    font-size: 10px;
  }

  .photo-count {
    left: 8px;
    bottom: 8px;
    padding: 3px 6px;
    font-size: 9px;
  }

  .post-body {
    padding: 11px 10px 10px;
  }

  .post-meta-top {
    gap: 5px;
    margin-bottom: 4px;
    font-size: 9px;
  }

  .anon-tag {
    padding: 1px 5px;
    font-size: 8px;
  }

  .post-title {
    font-size: 14px;
    line-height: 1.4;
    letter-spacing: -0.02em;
  }

  .post-excerpt {
    margin: 5px 0 10px;
    font-size: 10.5px;
    line-height: 1.55;
  }

  .post-footer {
    gap: 5px;
    padding-top: 9px;
  }

  .author {
    gap: 5px;
  }

  .author :deep(.user-avatar) {
    width: 24px !important;
    height: 24px !important;
    font-size: 9px !important;
  }

  .author-name {
    max-width: 50px;
    font-size: 9.5px;
  }

  .metrics {
    gap: 4px;
  }

  .metrics :deep(.rating-stars) {
    display: none;
  }

  .comment-count {
    gap: 2px;
    font-size: 9.5px;
  }
}

@media (max-width: 360px) {
  .post-excerpt {
    display: none;
  }

  .author-name {
    max-width: 38px;
  }
}
</style>
