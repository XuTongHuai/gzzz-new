<template>
  <nav class="student-bottom-nav" aria-label="学生端导航">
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
  name: 'StudentBottomNav',
  data() {
    return {
      items: [
        { label: '首页', path: '/student/home', icon: 'el-icon-s-home' },
        { label: '学校', path: '/student/schools', icon: 'el-icon-school' },
        { label: '收藏', path: '/student/favorites', icon: 'el-icon-star-off' },
        { label: '我的', path: '/student/profile', icon: 'el-icon-user' }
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
