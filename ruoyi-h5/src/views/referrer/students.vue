<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader
        title="学生线索"
        subtitle="报名、推送、入学状态"
        back
        fallback-path="/referrer/dashboard"
      />

      <section class="referrer-student-filter">
        <button
          v-for="item in filters"
          :key="item.value"
          type="button"
          :class="{ 'is-active': activeFilter === item.value }"
          @click="activeFilter = item.value"
        >
          {{ item.label }}
        </button>
      </section>

      <section v-if="filteredStudents.length === 0" class="student-card student-empty-state">
        <span class="student-empty-state__icon"><i class="el-icon-user"></i></span>
        <h2>暂无学生线索</h2>
        <p>分享推广链接后，学生注册绑定会出现在这里。</p>
      </section>

      <section
        v-for="student in filteredStudents"
        :key="student.studentId"
        class="student-card referrer-student-card"
      >
        <div class="referrer-student-head">
          <div>
            <h2>{{ student.studentName || '未命名学生' }}</h2>
            <p>{{ student.phoneMasked || '-' }} · {{ student.district || '区县待完善' }}</p>
          </div>
          <strong :class="statusClass(student.studentStatus, student.leadStatus)">
            {{ statusText(student.studentStatus, student.leadStatus) }}
          </strong>
        </div>

        <div class="referrer-progress">
          <i :style="{ width: progressWidth(student.studentStatus, student.leadStatus) }"></i>
        </div>

        <div class="referrer-student-meta">
          <span>分数</span>
          <strong>{{ student.examScore || '-' }}</strong>
          <span>报名学校</span>
          <strong>{{ student.schoolName || '暂未报名' }}</strong>
          <span>报名时间</span>
          <strong>{{ student.applyTime || '-' }}</strong>
          <span>入学时间</span>
          <strong>{{ student.enrollTime || '-' }}</strong>
          <span>佣金</span>
          <strong>{{ commissionText(student) }}</strong>
          <span>毕业学校</span>
          <strong>{{ student.graduateSchool || '-' }}</strong>
        </div>
      </section>
    </div>

    <ReferrerBottomNav />
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import ReferrerBottomNav from '@/components/ReferrerBottomNav'
import { listReferrerStudents } from '@/api/admission'

export default {
  name: 'H5ReferrerStudents',
  components: { StudentAppHeader, ReferrerBottomNav },
  data() {
    return {
      referrerId: '',
      students: [],
      loading: false,
      activeFilter: 'all',
      filters: [
        { label: '全部', value: 'all' },
        { label: '报名', value: 'apply' },
        { label: '入学', value: 'enroll' }
      ]
    }
  },
  computed: {
    filteredStudents() {
      if (this.activeFilter === 'apply') {
        return this.students.filter(student => ['1', '2'].indexOf(String(student.leadStatus || '')) !== -1)
      }
      if (this.activeFilter === 'enroll') {
        return this.students.filter(student => ['3', '4'].indexOf(String(student.leadStatus || '')) !== -1)
      }
      return this.students
    }
  },
  created() {
    this.referrerId = sessionStorage.getItem('adm_referrer_id')
    if (!this.referrerId || !sessionStorage.getItem('adm_referrer_promo_code')) {
      this.$router.replace('/referrer/login')
      return
    }
    this.loadStudents()
  },
  methods: {
    loadStudents() {
      this.loading = true
      const promoCode = sessionStorage.getItem('adm_referrer_promo_code')
      listReferrerStudents(this.referrerId, promoCode).then(response => {
        this.students = response.data || []
      }).finally(() => {
        this.loading = false
      })
    },
    statusText(studentStatus, leadStatus) {
      const leadMap = {
        1: '已报名',
        2: '已推送',
        3: '已入学',
        4: '已结算',
        9: '无效'
      }
      if (leadStatus && leadMap[leadStatus]) {
        return leadMap[leadStatus]
      }
      const studentMap = {
        0: '未报名',
        1: '已报名',
        2: '已入学',
        9: '无效'
      }
      return studentMap[studentStatus] || '待跟进'
    },
    statusClass(studentStatus, leadStatus) {
      const value = String(leadStatus || studentStatus || '')
      if (value === '9') {
        return 'is-danger'
      }
      if (value === '3' || value === '4' || String(studentStatus) === '2') {
        return 'is-success'
      }
      return 'is-warn'
    },
    progressWidth(studentStatus, leadStatus) {
      const value = String(leadStatus || studentStatus || '')
      const map = {
        0: '18%',
        1: '42%',
        2: '62%',
        3: '82%',
        4: '100%',
        9: '100%'
      }
      return map[value] || '24%'
    },
    commissionText(student) {
      if (student.commissionAmount === undefined || student.commissionAmount === null || student.commissionAmount === '') {
        return '-'
      }
      const statusMap = {
        0: '待结算',
        1: '已结算',
        9: '无效'
      }
      const amount = Number(student.commissionAmount || 0)
      const status = statusMap[student.commissionStatus] || '待确认'
      return '￥' + amount.toFixed(2) + ' · ' + status
    }
  }
}
</script>

<style scoped>
.referrer-student-filter {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 6px;
  padding: 4px;
  margin-bottom: 12px;
  border-radius: var(--student-radius);
  background: #eef2f4;
}

.referrer-student-filter button {
  min-height: 36px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: var(--student-text-muted);
  font-size: 14px;
  font-weight: 800;
}

.referrer-student-filter button.is-active {
  background: #fff;
  color: var(--student-primary-strong);
  box-shadow: 0 4px 12px rgba(24, 35, 50, 0.08);
}

.referrer-student-card {
  margin-top: 10px;
}

.referrer-student-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.referrer-student-head h2 {
  margin: 0;
  color: var(--student-text);
  font-size: 16px;
  line-height: 1.35;
  font-weight: 900;
}

.referrer-student-head p {
  margin: 4px 0 0;
  color: var(--student-text-muted);
  font-size: 12px;
}

.referrer-student-head strong {
  flex: 0 0 auto;
  min-height: 26px;
  padding: 5px 9px;
  border-radius: 999px;
  font-size: 12px;
  line-height: 1.35;
}

.referrer-student-head strong.is-success {
  background: var(--student-surface-soft);
  color: var(--student-primary-strong);
}

.referrer-student-head strong.is-warn {
  background: var(--student-amber-soft);
  color: #8a5417;
}

.referrer-student-head strong.is-danger {
  background: #fff1f1;
  color: #c94f4f;
}

.referrer-progress {
  height: 7px;
  overflow: hidden;
  margin-top: 12px;
  border-radius: 999px;
  background: #edf1f5;
}

.referrer-progress i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: var(--student-primary);
}

.referrer-student-meta {
  display: grid;
  grid-template-columns: 64px minmax(0, 1fr);
  gap: 8px 10px;
  margin-top: 12px;
  font-size: 13px;
  line-height: 1.45;
}

.referrer-student-meta span {
  color: var(--student-subtle);
}

.referrer-student-meta strong {
  min-width: 0;
  color: var(--student-text);
  font-weight: 800;
  word-break: break-word;
}
</style>
