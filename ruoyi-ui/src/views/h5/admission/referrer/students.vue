<template>
  <div class="admission-h5">
    <div class="h5-shell">
      <div class="h5-hero">
        <div class="h5-kicker">学生列表</div>
        <h1 class="h5-title">查看已推广学生</h1>
        <p class="h5-subtitle">列表仅用于查看学生报名和入学进度，不提供编辑操作。</p>
      </div>

      <div v-loading="loading">
        <div v-if="students.length === 0" class="h5-card h5-empty">暂无推广学生</div>
        <div v-for="student in students" :key="student.studentId" class="h5-card">
          <div class="referrer-student-head">
            <h2 class="h5-school-name">{{ student.studentName || '未命名学生' }}</h2>
            <span class="h5-tag is-cta">{{ statusText(student.studentStatus, student.leadStatus) }}</span>
          </div>
          <div class="referrer-student-meta">
            <span>手机号 {{ student.phoneMasked || '-' }}</span>
            <span>中考分数 {{ student.examScore || '-' }}</span>
            <span>所在区县 {{ student.district || '-' }}</span>
            <span>毕业学校 {{ student.graduateSchool || '-' }}</span>
            <span>报名学校 {{ student.schoolName || '暂未报名' }}</span>
            <span>报名时间 {{ student.applyTime || '-' }}</span>
          </div>
        </div>

        <div class="h5-actions">
          <el-button class="h5-secondary" @click="$router.push('/h5/referrer/dashboard')">返回数据看板</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { listReferrerStudents } from '@/api/h5/admission'

export default {
  name: 'H5ReferrerStudents',
  data() {
    return {
      referrerId: '',
      students: [],
      loading: false
    }
  },
  created() {
    this.referrerId = sessionStorage.getItem('adm_referrer_id')
    if (!this.referrerId || !sessionStorage.getItem('adm_referrer_promo_code')) {
      this.$router.replace('/h5/referrer/login')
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
    }
  }
}
</script>

<style scoped>
.referrer-student-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.referrer-student-head .h5-tag {
  flex: 0 0 auto;
}

.referrer-student-meta {
  display: grid;
  gap: 8px;
  margin-top: 12px;
  color: #496273;
  font-size: 14px;
  line-height: 1.5;
}
</style>
