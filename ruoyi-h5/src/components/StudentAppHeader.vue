<template>
  <header class="student-app-header">
    <button
      v-if="back"
      class="student-app-header__back"
      type="button"
      aria-label="返回"
      @click="handleBack"
    >
      <i class="el-icon-arrow-left"></i>
    </button>
    <div class="student-app-header__content">
      <h1>{{ title }}</h1>
      <p v-if="subtitle">{{ subtitle }}</p>
    </div>
    <div v-if="$slots.right || rightText" class="student-app-header__right">
      <slot name="right">
        <button class="student-app-header__action" type="button" @click="$emit('right-click')">
          {{ rightText }}
        </button>
      </slot>
    </div>
  </header>
</template>

<script>
export default {
  name: 'StudentAppHeader',
  props: {
    title: {
      type: String,
      required: true
    },
    subtitle: {
      type: String,
      default: ''
    },
    back: {
      type: Boolean,
      default: false
    },
    rightText: {
      type: String,
      default: ''
    },
    fallbackPath: {
      type: String,
      default: '/student/home'
    }
  },
  methods: {
    handleBack() {
      if (window.history.length > 1) {
        this.$router.back()
        return
      }
      this.$router.push(this.fallbackPath)
    }
  }
}
</script>
