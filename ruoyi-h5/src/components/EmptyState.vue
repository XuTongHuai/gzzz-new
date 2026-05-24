<template>
  <div class="student-empty-state">
    <div class="student-empty-state__icon">
      <i class="el-icon-document"></i>
    </div>
    <h2>{{ title }}</h2>
    <p v-if="description">{{ description }}</p>
    <el-button v-if="actionText" class="student-primary-button" @click="$emit('action')">
      {{ actionText }}
    </el-button>
  </div>
</template>

<script>
export default {
  name: 'EmptyState',
  props: {
    title: {
      type: String,
      required: true
    },
    description: {
      type: String,
      default: ''
    },
    actionText: {
      type: String,
      default: ''
    }
  }
}
</script>
