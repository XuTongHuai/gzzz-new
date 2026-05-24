<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page">
      <StudentAppHeader title="学校" subtitle="浏览学校，登录后可收藏和报名" />

      <section class="student-card student-school-tools">
        <el-input
          v-model.trim="keyword"
          clearable
          prefix-icon="el-icon-search"
          placeholder="搜索学校名称"
        />
        <div class="student-school-tool-actions">
          <el-button class="student-primary-button" :loading="recommendLoading" @click="loadRecommend">
            智能推荐学校
          </el-button>
          <el-button class="student-secondary-button" :loading="listLoading" @click="loadSchools">
            全部学校
          </el-button>
        </div>
      </section>

      <div v-loading="loading" class="student-school-list">
        <SchoolCard
          v-for="school in filteredSchools"
          :key="school.schoolId"
          :school="school"
          :favorite="isFavorite(school)"
          :favorite-loading="favoriteLoadingId === school.schoolId"
          @open="goDetail"
          @favorite="toggleFavorite"
        />
        <section v-if="!loading && filteredSchools.length === 0" class="student-card">
          <EmptyState
            title="暂无学校信息"
            description="换个关键词试试，或查看全部学校。"
            action-text="查看全部学校"
            @action="loadSchools"
          />
        </section>
      </div>
    </div>
    <StudentBottomNav />
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import StudentBottomNav from '@/components/StudentBottomNav'
import SchoolCard from '@/components/SchoolCard'
import EmptyState from '@/components/EmptyState'
import { listH5Schools, recommendSchools } from '@/api/admission'
import { cancelFavoriteSchool, favoriteSchool, getStudentHome, listStudentFavorites } from '@/api/student'
import { getStudentToken } from '@/utils/auth'

export default {
  name: 'H5StudentSchools',
  components: { StudentAppHeader, StudentBottomNav, SchoolCard, EmptyState },
  data() {
    return {
      keyword: '',
      schools: [],
      favoriteIds: [],
      loading: false,
      listLoading: false,
      recommendLoading: false,
      favoriteLoadingId: null
    }
  },
  computed: {
    filteredSchools() {
      const keyword = this.keyword.trim()
      if (!keyword) {
        return this.schools
      }
      return this.schools.filter(school => (school.schoolName || school.name || '').indexOf(keyword) !== -1)
    }
  },
  created() {
    this.loadSchools()
    if (this.isLoggedIn()) {
      this.loadFavorites()
    }
  },
  methods: {
    isLoggedIn() {
      return !!getStudentToken()
    },
    loadSchools() {
      this.loading = true
      this.listLoading = true
      listH5Schools().then(response => {
        this.schools = this.normalizeList(response.data)
      }).finally(() => {
        this.loading = false
        this.listLoading = false
      })
    },
    loadRecommend() {
      this.loading = true
      this.recommendLoading = true
      const publicRecommend = () => recommendSchools({}).then(response => {
        this.schools = this.normalizeList(response.data)
      })
      const request = this.isLoggedIn()
        ? getStudentHome().then(response => {
          const data = response.data || {}
          const schools = data.recommendSchools || data.recommendedSchools || []
          if (schools.length) {
            this.schools = schools
            return
          }
          return publicRecommend()
        })
        : publicRecommend()

      request.finally(() => {
        this.loading = false
        this.recommendLoading = false
      })
    },
    loadFavorites() {
      listStudentFavorites().then(response => {
        this.favoriteIds = this.normalizeList(response.data)
          .map(item => item.schoolId || (item.school && item.school.schoolId))
          .filter(Boolean)
      })
    },
    normalizeList(data) {
      if (Array.isArray(data)) {
        return data
      }
      return (data && (data.rows || data.list || data.records)) || []
    },
    isFavorite(school) {
      return this.favoriteIds.indexOf(school.schoolId) !== -1
    },
    goDetail(school) {
      this.$router.push('/student/school/' + school.schoolId)
    },
    toggleFavorite(school) {
      if (this.favoriteLoadingId) {
        return
      }
      if (!this.isLoggedIn()) {
        this.$router.push({ path: '/student/login', query: { redirect: this.$route.fullPath } })
        return
      }

      const schoolId = school.schoolId
      const favorite = this.isFavorite(school)
      this.favoriteLoadingId = schoolId
      const request = favorite ? cancelFavoriteSchool(schoolId) : favoriteSchool(schoolId)
      request.then(() => {
        if (favorite) {
          this.favoriteIds = this.favoriteIds.filter(id => id !== schoolId)
          this.$message.success('已取消收藏')
          return
        }
        this.favoriteIds = this.favoriteIds.concat(schoolId)
        this.$message.success('已收藏')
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
.student-school-tools {
  display: grid;
  gap: 12px;
}

.student-school-tool-actions {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 10px;
}

.student-school-tool-actions .student-primary-button,
.student-school-tool-actions .student-secondary-button {
  min-width: 0;
  margin-top: 0;
}

.student-secondary-button {
  min-height: 44px;
  border-radius: var(--student-radius);
  font-weight: 700;
}

.student-school-list {
  display: grid;
  gap: 12px;
  margin-top: 12px;
}
</style>
