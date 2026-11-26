<template>
  <span
    class="user-avatar"
    :class="{ ring }"
    :style="{ width: `${size}px`, height: `${size}px`, fontSize: `${Math.max(11, size * 0.36)}px` }"
  >
    <img v-if="src && !failed" :src="src" :alt="name" @error="failed = true" />
    <span v-else class="fallback" :style="avatarStyle(name)">{{ initialOf(name) }}</span>
    <i v-if="online" class="online-dot" />
  </span>
</template>

<script setup>
import { ref, watch } from 'vue'
import { avatarStyle, initialOf } from '@/utils/format'

const props = defineProps({
  name: { type: String, default: '食客' },
  src: { type: String, default: '' },
  size: { type: Number, default: 36 },
  ring: Boolean,
  online: Boolean
})

const failed = ref(false)
watch(() => props.src, () => { failed.value = false })
</script>

<style scoped>
.user-avatar {
  position: relative;
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  overflow: visible;
  background: #eee6d9;
}

.user-avatar.ring {
  box-shadow: 0 0 0 3px var(--ct-surface), 0 0 0 4px rgba(226, 91, 53, 0.22);
}

.user-avatar img,
.fallback {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}

.fallback {
  display: grid;
  place-items: center;
  color: #fffaf3;
  font-weight: 750;
  letter-spacing: 0.02em;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.16);
}

.online-dot {
  position: absolute;
  right: 0;
  bottom: 1px;
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #54a47c;
  border: 2px solid var(--ct-surface);
}
</style>
