<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader title="收藏学校" subtitle="集中查看你关注的学校" />

      <div v-if="favorites.length" class="student-school-list">
        <SchoolCard
          v-for="school in favorites"
          :key="school.schoolId"
          :school="school"
          favorite
          :favorite-loading="favoriteLoadingId === school.schoolId"
          @open="goDetail"
          @favorite="removeFavorite"
        />
      </div>

      <section v-else-if="!loading" class="student-card">
        <EmptyState
          title="还没有收藏学校"
          description="浏览学校列表时，可以把感兴趣的学校先收藏起来。"
          action-text="去看学校"
          @action="$router.push('/student/schools')"
        />
      </section>
    </div>
    <StudentBottomNav />
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import StudentBottomNav from '@/components/StudentBottomNav'
import SchoolCard from '@/components/SchoolCard'
import EmptyState from '@/components/EmptyState'
import { cancelFavoriteSchool, listStudentFavorites } from '@/api/student'

export default {
  name: 'StudentFavorites',
  components: { StudentAppHeader, StudentBottomNav, SchoolCard, EmptyState },
  data() {
    return {
      loading: false,
      favoriteLoadingId: null,
      favorites: []
    }
  },
  created() {
    this.loadFavorites()
  },
  methods: {
    loadFavorites() {
      this.loading = true
      listStudentFavorites().then(response => {
        this.favorites = this.normalizeList(response.data)
      }).finally(() => {
        this.loading = false
      })
    },
    normalizeList(data) {
      if (Array.isArray(data)) {
        return data
      }
      return (data && (data.rows || data.list || data.records)) || []
    },
    goDetail(school) {
      this.$router.push('/student/school/' + school.schoolId)
    },
    removeFavorite(school) {
      if (this.favoriteLoadingId) {
        return
      }

      const schoolId = school.schoolId
      this.favoriteLoadingId = schoolId
      cancelFavoriteSchool(schoolId).then(() => {
        this.favorites = this.favorites.filter(item => item.schoolId !== schoolId)
        this.$message.success('已取消收藏')
      }).finally(() => {
        if (this.favoriteLoadingId === schoolId) {
          this.favoriteLoadingId = null
        }
      })
    }
  }
}
</script>

<style scoped>
.student-school-list {
  display: grid;
  gap: 12px;
}
</style>
