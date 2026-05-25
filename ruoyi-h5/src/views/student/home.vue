<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader
        title="赣州升学助手"
        :subtitle="hasToken ? homeSubtitle : '浏览学校，登录后可收藏和报名'"
      >
        <template slot="right">
          <button class="student-avatar" type="button" @click="goQuickAction({ path: '/student/profile' })">
            {{ avatarText }}
          </button>
        </template>
      </StudentAppHeader>

      <section v-if="hasToken" class="student-home-hero">
        <h2>{{ studentName }}，先把选校方向定下来</h2>
        <p>{{ leadSchoolName ? '你的报名线索已生成，后续可在报名进度中查看跟进状态。' : '系统会按分数、区县和学校信息，为你整理可重点关注的职专。' }}</p>
        <div class="student-home-stats">
          <div>
            <strong>{{ scoreText }}</strong>
            <span>中考分数</span>
          </div>
          <div>
            <strong>{{ profilePercent }}</strong>
            <span>资料完整</span>
          </div>
          <div>
            <strong>{{ recommendSchools.length }}</strong>
            <span>推荐学校</span>
          </div>
        </div>
      </section>

      <section v-else class="student-card student-guest-card">
        <EmptyState
          title="欢迎使用赣州升学助手"
          description="登录或注册后可以完善资料、收藏学校并提交报名。"
          action-text="登录账号"
          @action="goLogin"
        />
        <div class="student-anonymous-actions">
          <el-button class="student-primary-button" @click="goRegister">注册账号</el-button>
          <el-button class="student-secondary-button" @click="$router.push('/student/schools')">先看学校</el-button>
        </div>
      </section>

      <section v-if="hasToken" class="student-status-grid">
        <article class="student-status-card">
          <div class="student-status-card__head">
            <div>
              <span>报名状态</span>
              <h3>{{ leadSchoolName ? '已提交报名' : '暂未报名' }}</h3>
            </div>
            <strong :class="leadSchoolName ? 'is-success' : 'is-warn'">
              {{ leadSchoolName ? '已锁定' : '待选择' }}
            </strong>
          </div>
          <p>{{ leadSummary }}</p>
        </article>

        <article class="student-status-card">
          <div class="student-status-card__head">
            <div>
              <span>推荐关系</span>
              <h3>{{ referrerText }}</h3>
            </div>
            <strong :class="studentInfo.referrerId || studentInfo.referrerName ? 'is-success' : 'is-warn'">
              {{ studentInfo.referrerId || studentInfo.referrerName ? '已绑定' : '未绑定' }}
            </strong>
          </div>
          <p>{{ studentInfo.referrerId || studentInfo.referrerName ? '推荐关系已锁定，后续如需调整由管理员处理。' : '可以通过推荐人的推广链接或推荐码完成绑定。' }}</p>
        </article>
      </section>

      <section class="student-card student-quick-card">
        <h2 class="student-section-title">快捷入口</h2>
        <div class="student-home-actions">
          <button v-for="item in quickActions" :key="item.path" type="button" @click="goQuickAction(item)">
            <i :class="item.icon"></i>
            <span>{{ item.label }}</span>
          </button>
        </div>
      </section>

      <section class="student-home-list">
        <div class="student-section-head">
          <h2 class="student-section-title">{{ hasToken ? '适合你的学校' : '热门学校' }}</h2>
          <button type="button" @click="$router.push('/student/schools')">全部学校</button>
        </div>
        <SchoolCard
          v-for="school in recommendSchools"
          :key="school.schoolId"
          :school="school"
          :show-favorite="false"
          @open="goSchool"
        />
        <section v-if="hasToken && !loading && recommendSchools.length === 0" class="student-card">
          <EmptyState
            title="暂无推荐学校"
            description="完善分数、区县等资料后，系统会展示更合适的学校。"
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
        { label: '完善资料', path: '/student/profile', icon: 'el-icon-user' },
        { label: '报名进度', path: '/student/lead', icon: 'el-icon-document-checked' },
        { label: '我的收藏', path: '/student/favorites', icon: 'el-icon-star-off' },
        { label: '学校库', path: '/student/schools', icon: 'el-icon-school' }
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
    avatarText() {
      return this.studentName ? this.studentName.slice(0, 1) : '我'
    },
    homeSubtitle() {
      const district = this.studentInfo.district || '赣州'
      return district + ' · 今日为你整理学校信息'
    },
    scoreText() {
      return this.studentInfo.examScore || this.studentInfo.score || '--'
    },
    profilePercent() {
      const fields = ['studentName', 'examScore', 'district', 'graduateSchool', 'parentPhone']
      const done = fields.filter(field => this.studentInfo[field]).length
      return Math.round((done / fields.length) * 100) + '%'
    },
    referrerText() {
      return this.studentInfo.referrerName || (this.studentInfo.referrerId ? '已绑定推荐人' : '暂未绑定')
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
      return '选择心仪学校后提交报名，将生成报名线索并进入后续跟进。'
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
.student-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border: 0;
  border-radius: 50%;
  background: var(--student-primary-strong);
  color: #fff;
  font-weight: 900;
}

.student-home-hero {
  position: relative;
  overflow: hidden;
  margin-bottom: 12px;
  padding: 16px;
  border-radius: var(--student-radius);
  background: #173f34;
  color: #fff;
}

.student-home-hero::after {
  content: "";
  position: absolute;
  right: -38px;
  top: -46px;
  width: 124px;
  height: 124px;
  border: 18px solid rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.student-home-hero > * {
  position: relative;
  z-index: 1;
}

.student-home-hero h2 {
  max-width: 300px;
  margin: 0;
  color: #fff;
  font-size: 21px;
  line-height: 1.28;
  font-weight: 900;
  letter-spacing: 0;
}

.student-home-hero p {
  max-width: 310px;
  margin: 8px 0 0;
  color: rgba(255, 255, 255, 0.78);
  font-size: 13px;
  line-height: 1.6;
}

.student-home-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
  margin-top: 14px;
}

.student-home-stats div {
  min-width: 0;
  padding: 10px;
  border-radius: var(--student-radius);
  background: rgba(255, 255, 255, 0.12);
}

.student-home-stats strong,
.student-home-stats span {
  display: block;
}

.student-home-stats strong {
  overflow: hidden;
  color: #fff;
  font-size: 18px;
  line-height: 1;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.student-home-stats span {
  margin-top: 6px;
  color: rgba(255, 255, 255, 0.72);
  font-size: 11px;
}

.student-status-grid {
  display: grid;
  gap: 10px;
}

.student-status-card {
  padding: 13px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  box-shadow: 0 8px 18px rgba(24, 35, 50, 0.05);
}

.student-status-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.student-status-card span {
  color: var(--student-subtle);
  font-size: 12px;
}

.student-status-card h3 {
  margin: 5px 0 0;
  color: var(--student-text);
  font-size: 16px;
  line-height: 1.35;
  font-weight: 900;
}

.student-status-card strong {
  flex: 0 0 auto;
  min-height: 26px;
  padding: 5px 9px;
  border-radius: 999px;
  font-size: 12px;
  line-height: 1.35;
}

.student-status-card strong.is-success {
  background: var(--student-surface-soft);
  color: var(--student-primary-strong);
}

.student-status-card strong.is-warn {
  background: var(--student-amber-soft);
  color: #8a5417;
}

.student-status-card p {
  margin: 8px 0 0;
  color: var(--student-text-muted);
  font-size: 13px;
  line-height: 1.55;
}

.student-quick-card {
  box-shadow: none;
}

.student-home-actions {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
  margin-top: 12px;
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
  min-height: 66px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px 4px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  color: var(--student-primary);
}

.student-home-actions i {
  font-size: 21px;
}

.student-home-actions span {
  max-width: 100%;
  overflow: hidden;
  color: var(--student-text);
  font-size: 11px;
  font-weight: 800;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.student-home-list {
  display: grid;
  gap: 10px;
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

.student-anonymous-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.student-anonymous-actions .student-primary-button,
.student-anonymous-actions .student-secondary-button {
  min-width: 0;
  margin-top: 10px;
}
</style>
