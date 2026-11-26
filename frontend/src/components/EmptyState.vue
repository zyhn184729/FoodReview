<template>
  <div class="empty-wrap">
    <div class="empty-icon">
      <el-icon><component :is="icon" /></el-icon>
    </div>
    <h3>{{ title }}</h3>
    <p>{{ description }}</p>
    <slot />
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, default: 'Dish' },
  title: { type: String, default: '这里还空空的' },
  description: { type: String, default: '换个条件看看，或者成为第一个分享的人。' }
})
</script>
