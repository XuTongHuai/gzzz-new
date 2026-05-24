<template>
  <div class="student-shell student-school-detail-shell">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader title="学校详情" subtitle="了解学校信息，确认后可提交报名" back />

      <section class="student-card student-school-detail">
        <div class="student-school-detail__cover">
          <img v-if="school.coverImage" :src="school.coverImage" :alt="schoolName">
          <span v-else>{{ schoolName }}</span>
        </div>
        <h2>{{ schoolName }}</h2>
        <div class="student-school-detail__meta">
          <span>{{ school.district || '区县待完善' }}</span>
          <span>参考分 {{ school.scoreMin || '不限' }}</span>
          <span>{{ formatTuition(school) }}</span>
          <span>{{ lodgingText(school.lodging) }}</span>
        </div>
      </section>

      <section class="student-card">
        <h2 class="student-section-title">学校介绍</h2>
        <p class="student-detail-text">
          {{ school.introduction || school.intro || school.summary || '学校介绍正在完善中，可以先提交报名，由招生老师进一步介绍。' }}
        </p>
      </section>

      <section class="student-card">
        <h2 class="student-section-title">招生专业</h2>
        <div v-if="majors.length === 0" class="student-detail-empty">专业信息正在完善中</div>
        <div v-for="major in majors" :key="major.majorId || major.majorName" class="student-major-item">
          <div class="student-major-item__head">
            <strong>{{ major.majorName }}</strong>
            <span v-if="major.hotFlag === '1' || major.hotFlag === 1">热门</span>
          </div>
          <div class="student-major-item__direction">{{ major.majorDirection || '方向待完善' }}</div>
          <p>{{ major.introduction || major.intro || '专业介绍正在完善中。' }}</p>
        </div>
      </section>
    </div>

    <div class="student-detail-action-bar">
      <el-button class="student-secondary-button" :loading="favoriteLoading" @click="toggleFavorite">
        <i :class="favorite ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
        {{ favorite ? '已收藏' : '收藏' }}
      </el-button>
      <el-button class="student-primary-button" :loading="applyLoading" @click="handleApply">
        立即报名
      </el-button>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import { getH5School } from '@/api/admission'
import { applyStudentSchool, cancelFavoriteSchool, favoriteSchool, listStudentFavorites } from '@/api/student'
import { getStudentToken } from '@/utils/auth'

export default {
  name: 'H5StudentSchoolDetail',
  components: { StudentAppHeader },
  data() {
    return {
      loading: false,
      applyLoading: false,
      favoriteLoading: false,
      favorite: false,
      school: {}
    }
  },
  computed: {
    schoolName() {
      return this.school.schoolName || this.school.name || '学校详情'
    },
    majors() {
      return this.school.majors || this.school.majorList || []
    }
  },
  created() {
    this.getDetail()
    if (this.isLoggedIn()) {
      this.loadFavoriteState()
    }
  },
  methods: {
    isLoggedIn() {
      return !!getStudentToken()
    },
    getDetail() {
      this.loading = true
      getH5School(this.$route.params.schoolId).then(response => {
        this.school = response.data || {}
      }).finally(() => {
        this.loading = false
      })
    },
    loadFavoriteState() {
      listStudentFavorites().then(response => {
        const favorites = this.normalizeList(response.data)
        const schoolId = Number(this.$route.params.schoolId)
        this.favorite = favorites.some(item => Number(item.schoolId || (item.school && item.school.schoolId)) === schoolId)
      })
    },
    normalizeList(data) {
      if (Array.isArray(data)) {
        return data
      }
      return (data && (data.rows || data.list || data.records)) || []
    },
    requireLogin() {
      if (this.isLoggedIn()) {
        return false
      }
      this.$router.push({ path: '/student/login', query: { redirect: this.$route.fullPath } })
      return true
    },
    toggleFavorite() {
      if (this.favoriteLoading) {
        return
      }
      if (this.requireLogin()) {
        return
      }

      this.favoriteLoading = true
      const schoolId = this.school.schoolId || this.$route.params.schoolId
      const request = this.favorite ? cancelFavoriteSchool(schoolId) : favoriteSchool(schoolId)
      request.then(() => {
        this.favorite = !this.favorite
        this.$message.success(this.favorite ? '已收藏' : '已取消收藏')
      }).finally(() => {
        this.favoriteLoading = false
      })
    },
    handleApply() {
      if (this.applyLoading) {
        return
      }
      if (this.requireLogin()) {
        return
      }

      this.applyLoading = true
      this.$confirm(
        '确认报名该学校吗？提交后将生成报名线索，已有有效报名时不能重复报名其他学校。',
        '确认报名',
        {
          confirmButtonText: '确认报名',
          cancelButtonText: '再看看',
          type: 'warning'
        }
      ).then(() => {
        return applyStudentSchool({ schoolId: this.school.schoolId || this.$route.params.schoolId })
      }).then(() => {
        this.$router.push('/student/success')
      }).catch(() => {
      }).finally(() => {
        this.applyLoading = false
      })
    },
    formatTuition(school) {
      if (school.tuitionMin && school.tuitionMax) {
        return school.tuitionMin + '-' + school.tuitionMax + '元'
      }
      if (school.tuitionMin) {
        return school.tuitionMin + '元起'
      }
      return '学费待咨询'
    },
    lodgingText(value) {
      if (value === '1' || value === 1) {
        return '可住校'
      }
      if (value === '2' || value === 2) {
        return '不住校'
      }
      return '住宿待确认'
    }
  }
}
</script>

<style scoped>
.student-school-detail-shell {
  padding-bottom: calc(78px + env(safe-area-inset-bottom));
}

.student-school-detail__cover {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  aspect-ratio: 16 / 8;
  overflow: hidden;
  border-radius: var(--student-radius);
  background: linear-gradient(135deg, var(--student-primary) 0%, var(--student-secondary) 100%);
  color: #fff;
  font-size: 20px;
  font-weight: 800;
  text-align: center;
}

.student-school-detail__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.student-school-detail h2,
.student-section-title {
  margin: 14px 0 0;
  color: var(--student-text);
  font-size: 19px;
  line-height: 1.35;
  font-weight: 800;
}

.student-section-title {
  margin-top: 0;
  font-size: 17px;
}

.student-school-detail__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.student-school-detail__meta span {
  min-height: 28px;
  padding: 5px 10px;
  border-radius: var(--student-radius);
  background: var(--student-surface-soft);
  color: var(--student-primary);
  font-size: 12px;
  font-weight: 700;
}

.student-detail-text,
.student-major-item p,
.student-detail-empty {
  margin: 10px 0 0;
  color: var(--student-text-muted);
  font-size: 14px;
  line-height: 1.7;
}

.student-major-item {
  padding: 13px 0;
  border-top: 1px solid var(--student-border);
}

.student-major-item:first-of-type {
  border-top: 0;
}

.student-major-item__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.student-major-item__head strong {
  min-width: 0;
  color: var(--student-text);
  font-size: 16px;
  line-height: 1.4;
}

.student-major-item__head span {
  flex: 0 0 auto;
  padding: 4px 8px;
  border-radius: var(--student-radius);
  background: #fff7ed;
  color: var(--student-accent-orange);
  font-size: 12px;
  font-weight: 800;
}

.student-major-item__direction {
  margin-top: 6px;
  color: var(--student-primary);
  font-size: 13px;
  font-weight: 800;
}

.student-detail-action-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 30;
  display: grid;
  grid-template-columns: 112px minmax(0, 1fr);
  gap: 10px;
  padding: 10px 16px calc(10px + env(safe-area-inset-bottom));
  border-top: 1px solid var(--student-border);
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(12px);
}

.student-detail-action-bar .student-primary-button,
.student-detail-action-bar .student-secondary-button {
  min-width: 0;
  margin-top: 0;
}

.student-secondary-button {
  min-height: 44px;
  border-radius: var(--student-radius);
  font-weight: 700;
}
</style>
