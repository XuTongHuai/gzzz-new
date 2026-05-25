<template>
  <nav class="student-bottom-nav referrer-bottom-nav" aria-label="介绍人端导航">
    <button
      v-for="item in items"
      :key="item.path"
      class="student-bottom-nav__item"
      :class="{ 'is-active': isActive(item) }"
      type="button"
      @click="go(item.path)"
    >
      <i :class="item.icon"></i>
      <span>{{ item.label }}</span>
    </button>
  </nav>
</template>

<script>
export default {
  name: 'ReferrerBottomNav',
  data() {
    return {
      items: [
        { label: '工作台', path: '/referrer/dashboard', icon: 'el-icon-s-data' },
        { label: '推广', path: '/referrer/promo', icon: 'el-icon-share' },
        { label: '学生', path: '/referrer/students', icon: 'el-icon-user' }
      ]
    }
  },
  methods: {
    isActive(item) {
      return this.$route.path === item.path || this.$route.path.indexOf(item.path + '/') === 0
    },
    go(path) {
      if (this.$route.path === path) {
        return
      }
      this.$router.push(path)
    }
  }
}
</script>
