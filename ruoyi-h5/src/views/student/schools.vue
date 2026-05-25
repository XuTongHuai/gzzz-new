<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page">
      <StudentAppHeader title="学校库" subtitle="按区县、分数、住宿筛选">
        <template slot="right">
          <button class="student-school-filter" type="button" aria-label="筛选">
            <i class="el-icon-s-operation"></i>
          </button>
        </template>
      </StudentAppHeader>

      <section class="student-school-tools">
        <el-input
          v-model.trim="keyword"
          clearable
          prefix-icon="el-icon-search"
          placeholder="搜索学校或专业方向"
        />
        <div class="student-school-tabs">
          <button type="button" class="is-active" @click="loadRecommend">推荐优先</button>
          <button type="button" @click="keyword = '章贡'">章贡区</button>
          <button type="button" @click="keyword = '南康'">南康区</button>
          <button type="button" @click="loadSchools">全部学校</button>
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
      return this.schools.filter(school => {
        const text = [
          school.schoolName,
          school.name,
          school.district,
          school.hotMajors,
          school.summary,
          school.intro,
          school.introduction
        ].filter(Boolean).join(' ')
        return text.indexOf(keyword) !== -1
      })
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
.student-school-filter {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  color: var(--student-primary);
}

.student-school-tools {
  display: grid;
  gap: 10px;
  margin-bottom: 12px;
}

.student-school-tools ::v-deep .el-input__inner {
  height: 44px;
  border-color: var(--student-border);
  border-radius: var(--student-radius);
}

.student-school-tabs {
  display: flex;
  gap: 7px;
  overflow-x: auto;
  padding-bottom: 2px;
  scrollbar-width: none;
}

.student-school-tabs button {
  flex: 0 0 auto;
  min-height: 34px;
  padding: 0 12px;
  border: 1px solid var(--student-border);
  border-radius: 999px;
  background: #fff;
  color: var(--student-text-muted);
  font-size: 12px;
  font-weight: 800;
}

.student-school-tabs button.is-active {
  border-color: rgba(35, 123, 90, 0.42);
  background: var(--student-surface-soft);
  color: var(--student-primary-strong);
}

.student-school-list {
  display: grid;
  gap: 10px;
}
</style>
