<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader title="我的" subtitle="资料、报名、账号安全" />

      <section class="student-profile-head">
        <div class="student-profile-main">
          <span class="student-profile-avatar">{{ avatarText }}</span>
          <div>
            <h2>{{ profile.studentName || '未填写姓名' }}</h2>
            <p>{{ profile.phoneMasked || maskPhone(profile.phone) || '手机号待完善' }} · {{ profile.district || '区县待完善' }}</p>
          </div>
        </div>
        <div class="student-profile-progress">
          <i :style="{ width: profilePercent }"></i>
        </div>
        <div class="student-profile-complete">
          <span>资料完整度</span>
          <strong>{{ profilePercent }}</strong>
        </div>
      </section>

      <section class="student-card student-profile-status">
        <div class="student-profile-status__head">
          <div>
            <span>报名状态</span>
            <h3>{{ leadSchoolName || '暂未提交报名' }}</h3>
          </div>
          <strong :class="leadSchoolName ? 'is-success' : 'is-warn'">
            {{ leadSchoolName ? '已报名' : '待选择' }}
          </strong>
        </div>
        <p>{{ leadSchoolName ? '可在报名进度中查看后续跟进状态。' : '选定学校后提交报名，将生成报名线索。' }}</p>
      </section>

      <section class="student-card student-profile-status">
        <div class="student-profile-status__head">
          <div>
            <span>推荐人</span>
            <h3>{{ profile.referrerName || '暂未绑定' }}</h3>
          </div>
          <strong :class="profile.referrerName ? 'is-success' : 'is-warn'">
            {{ profile.referrerName ? '已绑定' : '未绑定' }}
          </strong>
        </div>
        <p>{{ profile.referrerName ? '推荐关系已锁定，学生端不提供自行改绑入口。' : '可通过推荐人的推广链接或推荐码完成绑定。' }}</p>
      </section>

      <section class="student-menu-list">
        <button type="button" @click="$router.push('/student/profile/edit')">
          <i class="el-icon-edit-outline"></i>
          <span>基础资料</span>
          <strong>{{ profilePercent }}</strong>
          <i class="el-icon-arrow-right"></i>
        </button>
        <button type="button" @click="$router.push('/student/lead')">
          <i class="el-icon-document-checked"></i>
          <span>我的报名</span>
          <strong>{{ leadSchoolName ? '查看进度' : '未报名' }}</strong>
          <i class="el-icon-arrow-right"></i>
        </button>
        <button type="button" @click="$router.push('/student/favorites')">
          <i class="el-icon-star-off"></i>
          <span>我的收藏</span>
          <strong>查看学校</strong>
          <i class="el-icon-arrow-right"></i>
        </button>
        <button type="button" @click="goBindReferrer">
          <i class="el-icon-user"></i>
          <span>绑定推荐人</span>
          <strong>{{ profile.referrerName ? '已绑定' : '去绑定' }}</strong>
          <i class="el-icon-arrow-right"></i>
        </button>
      </section>

      <section class="student-menu-list">
        <button type="button" @click="goChangePassword">
          <i class="el-icon-lock"></i>
          <span>修改密码</span>
          <strong>验证码重置</strong>
          <i class="el-icon-arrow-right"></i>
        </button>
      </section>

      <el-button class="student-logout-button" :loading="logoutLoading" @click="showLogoutDialog = true">
        退出登录
      </el-button>
    </div>

    <div v-if="showLogoutDialog" class="student-logout-dialog" role="dialog" aria-modal="true" aria-labelledby="logoutDialogTitle">
      <div class="student-logout-dialog__panel">
        <div class="student-logout-dialog__icon">
          <i class="el-icon-switch-button"></i>
        </div>
        <h2 id="logoutDialogTitle">退出登录</h2>
        <p>确认退出当前学生账号吗？退出后仍可浏览学校，收藏和报名需要重新登录。</p>
        <div class="student-logout-dialog__actions">
          <button type="button" class="student-logout-dialog__cancel" :disabled="logoutLoading" @click="showLogoutDialog = false">
            取消
          </button>
          <button type="button" class="student-logout-dialog__confirm" :disabled="logoutLoading" @click="handleLogout">
            <i v-if="logoutLoading" class="el-icon-loading"></i>
            <span>{{ logoutLoading ? '退出中' : '退出登录' }}</span>
          </button>
        </div>
      </div>
    </div>
    <StudentBottomNav />
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import StudentBottomNav from '@/components/StudentBottomNav'
import { getStudentProfile, getStudentLead } from '@/api/student'
import { logoutStudent } from '@/api/studentAuth'
import { clearStudentAuth, getStudentInfo } from '@/utils/auth'

export default {
  name: 'StudentProfile',
  components: { StudentAppHeader, StudentBottomNav },
  data() {
    return {
      loading: false,
      logoutLoading: false,
      showLogoutDialog: false,
      profile: {},
      lead: null
    }
  },
  computed: {
    avatarText() {
      return this.profile.studentName ? this.profile.studentName.slice(0, 1) : '我'
    },
    profilePercent() {
      const fields = ['studentName', 'examScore', 'district', 'graduateSchool', 'parentPhone']
      const done = fields.filter(field => this.profile[field]).length
      return Math.round((done / fields.length) * 100) + '%'
    },
    leadSchoolName() {
      return this.lead && (this.lead.schoolName || (this.lead.school && this.lead.school.schoolName))
    }
  },
  created() {
    this.loadPage()
  },
  methods: {
    loadPage() {
      this.loading = true
      Promise.all([
        getStudentProfile(),
        getStudentLead().catch(() => ({ data: null }))
      ]).then(([profileResponse, leadResponse]) => {
        this.profile = profileResponse.data || getStudentInfo() || {}
        this.lead = leadResponse.data || null
      }).finally(() => {
        this.loading = false
      })
    },
    maskPhone(phone) {
      if (!phone || phone.length !== 11) {
        return ''
      }
      return phone.slice(0, 3) + '****' + phone.slice(7)
    },
    goChangePassword() {
      this.$router.push({
        path: '/student/forgot-password',
        query: {
          redirect: '/student/profile'
        }
      })
    },
    goBindReferrer() {
      if (this.profile.referrerName || this.profile.referrerId) {
        this.$message.info('推荐关系已绑定，学生端不提供自行改绑入口')
        return
      }
      this.$router.push({
        path: '/student/bind-referrer',
        query: { redirect: '/student/profile' }
      })
    },
    handleLogout() {
      if (this.logoutLoading) {
        return
      }
      this.logoutLoading = true
      logoutStudent().catch(() => {}).then(() => {
        clearStudentAuth()
        this.$router.replace('/student/login')
      }).catch(() => {
      }).finally(() => {
        this.showLogoutDialog = false
        this.logoutLoading = false
      })
    }
  }
}
</script>

<style scoped>
.student-profile-head {
  padding: 15px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  box-shadow: var(--student-shadow);
}

.student-profile-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.student-profile-avatar {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--student-secondary);
  color: #fff;
  font-weight: 900;
}

.student-profile-main h2 {
  margin: 0;
  color: var(--student-text);
  font-size: 18px;
  line-height: 1.35;
  font-weight: 900;
}

.student-profile-main p {
  margin: 4px 0 0;
  color: var(--student-text-muted);
  font-size: 12px;
}

.student-profile-progress {
  height: 7px;
  overflow: hidden;
  margin-top: 14px;
  border-radius: 999px;
  background: #edf1f5;
}

.student-profile-progress i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: var(--student-primary);
}

.student-profile-complete {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 9px;
  color: var(--student-text-muted);
  font-size: 12px;
}

.student-profile-complete strong {
  color: var(--student-primary-strong);
}

.student-profile-status__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.student-profile-status span {
  color: var(--student-subtle);
  font-size: 12px;
}

.student-profile-status h3 {
  margin: 5px 0 0;
  color: var(--student-text);
  font-size: 16px;
  line-height: 1.35;
  font-weight: 900;
}

.student-profile-status strong {
  flex: 0 0 auto;
  min-height: 26px;
  padding: 5px 9px;
  border-radius: 999px;
  font-size: 12px;
  line-height: 1.35;
}

.student-profile-status strong.is-success {
  background: var(--student-surface-soft);
  color: var(--student-primary-strong);
}

.student-profile-status strong.is-warn {
  background: var(--student-amber-soft);
  color: #8a5417;
}

.student-profile-status p {
  margin: 8px 0 0;
  color: var(--student-text-muted);
  font-size: 13px;
  line-height: 1.55;
}

.student-menu-list {
  overflow: hidden;
  margin-top: 12px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  box-shadow: 0 8px 18px rgba(24, 35, 50, 0.05);
}

.student-menu-list button {
  display: grid;
  grid-template-columns: 28px minmax(0, 1fr) auto 18px;
  align-items: center;
  gap: 8px;
  width: 100%;
  min-height: 52px;
  padding: 0 13px;
  border: 0;
  border-top: 1px solid var(--student-border);
  background: #fff;
  color: var(--student-text);
  text-align: left;
}

.student-menu-list button:first-child {
  border-top: 0;
}

.student-menu-list i:first-child {
  color: var(--student-primary);
  font-size: 18px;
}

.student-menu-list span {
  overflow: hidden;
  font-size: 14px;
  font-weight: 800;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.student-menu-list strong {
  color: var(--student-text-muted);
  font-size: 12px;
  font-weight: 700;
}

.student-menu-list .el-icon-arrow-right {
  color: var(--student-subtle);
}

.student-logout-button {
  width: 100%;
  min-height: 46px;
  margin-top: 16px;
  border-color: var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  color: #c94f4f;
  font-weight: 800;
}

.student-logout-dialog {
  position: fixed;
  inset: 0;
  z-index: 80;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: rgba(24, 35, 50, 0.42);
}

.student-logout-dialog__panel {
  width: 100%;
  max-width: 360px;
  padding: 20px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  box-shadow: 0 20px 48px rgba(24, 35, 50, 0.18);
  text-align: center;
}

.student-logout-dialog__icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  border-radius: 50%;
  background: #fff1f1;
  color: #c94f4f;
  font-size: 22px;
}

.student-logout-dialog__panel h2 {
  margin: 12px 0 0;
  color: var(--student-text);
  font-size: 18px;
  line-height: 1.35;
  font-weight: 900;
}

.student-logout-dialog__panel p {
  margin: 8px 0 0;
  color: var(--student-text-muted);
  font-size: 13px;
  line-height: 1.65;
}

.student-logout-dialog__actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 18px;
}

.student-logout-dialog__actions button {
  min-width: 0;
  min-height: 44px;
  border-radius: var(--student-radius);
  font-size: 14px;
  font-weight: 800;
}

.student-logout-dialog__actions button:disabled {
  opacity: 0.72;
}

.student-logout-dialog__cancel {
  border: 1px solid var(--student-border);
  background: #fff;
  color: var(--student-primary-strong);
}

.student-logout-dialog__confirm {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  border: 1px solid #ffd7d7;
  background: #fff1f1;
  color: #c94f4f;
}
</style>
