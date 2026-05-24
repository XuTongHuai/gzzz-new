<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader title="招生服务" :subtitle="hasToken ? '查看报名进度和推荐学校' : '浏览学校，登录后可收藏和报名'" />

      <section v-if="hasToken" class="student-card student-home-hero">
        <p class="student-home-hero__eyebrow">你好，{{ studentName }}</p>
        <h2>{{ leadSchoolName ? '已提交报名' : '还没有提交报名' }}</h2>
        <p>{{ leadSummary }}</p>
        <div class="student-home-stats">
          <div>
            <strong>{{ favoriteCount }}</strong>
            <span>收藏学校</span>
          </div>
          <div>
            <strong>{{ recommendSchools.length }}</strong>
            <span>推荐学校</span>
          </div>
        </div>
      </section>

      <section v-else class="student-card">
        <EmptyState
          title="欢迎使用招生服务"
          description="登录或注册后可以完善资料、收藏学校并提交报名。"
          action-text="登录账号"
          @action="goLogin"
        />
        <div class="student-anonymous-actions">
          <el-button class="student-secondary-button" @click="goRegister">
            注册账号
          </el-button>
          <el-button class="student-secondary-button" @click="$router.push('/student/schools')">
            先浏览学校
          </el-button>
        </div>
      </section>

      <section class="student-card">
        <h2 class="student-section-title">快捷入口</h2>
        <div class="student-home-actions">
          <button v-for="item in quickActions" :key="item.path" type="button" @click="goQuickAction(item)">
            <i :class="item.icon"></i>
            <span>{{ item.label }}</span>
          </button>
        </div>
      </section>

      <section v-if="hasToken" class="student-home-list">
        <div class="student-section-head">
          <h2 class="student-section-title">推荐学校</h2>
          <button type="button" @click="$router.push('/student/schools')">全部学校</button>
        </div>
        <SchoolCard
          v-for="school in recommendSchools"
          :key="school.schoolId"
          :school="school"
          :show-favorite="false"
          @open="goSchool"
        />
        <section v-if="!loading && recommendSchools.length === 0" class="student-card">
          <EmptyState
            title="暂无推荐学校"
            description="完善个人资料后，系统会为你展示更合适的学校。"
            action-text="完善资料"
            @action="$router.push('/student/profile')"
          />
        </section>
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
import { getStudentHome } from '@/api/student'
import { getStudentInfo, getStudentToken } from '@/utils/auth'

export default {
  name: 'StudentHome',
  components: { StudentAppHeader, StudentBottomNav, SchoolCard, EmptyState },
  data() {
    return {
      loading: false,
      home: {},
      quickActions: [
        { label: '个人资料', path: '/student/profile', icon: 'el-icon-user' },
        { label: '报名进度', path: '/student/lead', icon: 'el-icon-document-checked' },
        { label: '收藏学校', path: '/student/favorites', icon: 'el-icon-star-off' },
        { label: '全部学校', path: '/student/schools', icon: 'el-icon-school' }
      ]
    }
  },
  computed: {
    hasToken() {
      return !!getStudentToken()
    },
    studentInfo() {
      return this.home.student || this.home.studentInfo || getStudentInfo() || {}
    },
    studentName() {
      return this.studentInfo.studentName || this.studentInfo.name || '同学'
    },
    lead() {
      return this.home.lead || this.home.studentLead || null
    },
    leadSchoolName() {
      return this.lead && (this.lead.schoolName || (this.lead.school && this.lead.school.schoolName))
    },
    leadSummary() {
      if (this.leadSchoolName) {
        return '报名学校：' + this.leadSchoolName
      }
      return '可以先浏览学校，选择心仪学校后提交报名。'
    },
    favoriteCount() {
      return this.home.favoriteCount || this.home.favoritesCount || 0
    },
    recommendSchools() {
      const schools = this.home.recommendSchools || this.home.recommendedSchools || []
      return schools.slice(0, 3)
    }
  },
  created() {
    if (this.hasToken) {
      this.loadHome()
    }
  },
  methods: {
    loadHome() {
      this.loading = true
      getStudentHome().then(response => {
        this.home = response.data || {}
      }).finally(() => {
        this.loading = false
      })
    },
    goLogin() {
      this.$router.push({ path: '/student/login', query: this.authQuery() })
    },
    goRegister() {
      this.$router.push({ path: '/student/register', query: this.authQuery() })
    },
    goQuickAction(item) {
      if (!this.hasToken && item.path !== '/student/schools') {
        this.$router.push({ path: '/student/login', query: this.authQuery(item.path) })
        return
      }
      this.$router.push(item.path)
    },
    goSchool(school) {
      this.$router.push('/student/school/' + school.schoolId)
    },
    authQuery(redirect) {
      const query = {}
      if (this.$route.query.code) {
        query.code = this.$route.query.code
      }
      if (redirect) {
        query.redirect = redirect
      }
      return query
    }
  }
}
</script>

<style scoped>
.student-home-hero__eyebrow {
  margin: 0 0 6px;
  color: var(--student-primary);
  font-size: 13px;
  font-weight: 800;
}

.student-home-hero h2,
.student-section-title {
  margin: 0;
  color: var(--student-text);
  font-size: 18px;
  line-height: 1.4;
  font-weight: 800;
}

.student-home-hero p {
  margin: 8px 0 0;
  color: var(--student-text-muted);
  font-size: 14px;
  line-height: 1.7;
}

.student-home-stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 14px;
}

.student-home-stats div {
  padding: 12px;
  border-radius: var(--student-radius);
  background: var(--student-surface-soft);
}

.student-home-stats strong,
.student-home-stats span {
  display: block;
}

.student-home-stats strong {
  color: var(--student-primary);
  font-size: 22px;
  line-height: 1;
}

.student-home-stats span {
  margin-top: 6px;
  color: var(--student-text-muted);
  font-size: 13px;
}

.student-home-actions {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
  margin-top: 14px;
}

.student-home-actions button,
.student-section-head button {
  border: 0;
  background: transparent;
  color: inherit;
  cursor: pointer;
  font: inherit;
}

.student-home-actions button {
  display: flex;
  min-width: 0;
  min-height: 72px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 7px;
  padding: 8px 4px;
  border-radius: var(--student-radius);
  background: var(--student-surface-soft);
  color: var(--student-primary);
}

.student-home-actions i {
  font-size: 22px;
}

.student-home-actions span {
  max-width: 100%;
  overflow: hidden;
  color: var(--student-text);
  font-size: 12px;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.student-home-list {
  display: grid;
  gap: 12px;
  margin-top: 12px;
}

.student-section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.student-section-head button {
  flex: 0 0 auto;
  color: var(--student-primary);
  font-size: 13px;
  font-weight: 800;
}

.student-secondary-button {
  width: 100%;
  min-height: 44px;
  margin-top: 10px;
  border-radius: var(--student-radius);
  font-weight: 700;
}

.student-anonymous-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.student-anonymous-actions .student-secondary-button {
  min-width: 0;
}
</style>
