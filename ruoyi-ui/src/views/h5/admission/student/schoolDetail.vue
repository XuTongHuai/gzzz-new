<template>
  <div class="admission-h5">
    <div class="h5-shell" v-loading="loading">
      <div class="h5-hero">
        <div class="h5-kicker">学校详情</div>
        <h1 class="h5-title">{{ school.schoolName || '学校详情' }}</h1>
        <p class="h5-subtitle">确认适合后提交报名，招生老师会跟进联系。</p>
      </div>

      <div class="h5-card">
        <div class="h5-school-cover">
          <img v-if="school.coverImage" :src="school.coverImage" :alt="school.schoolName">
          <span v-else>{{ school.schoolName }}</span>
        </div>
        <h2 class="h5-school-name">{{ school.schoolName }}</h2>
        <div class="h5-school-meta">
          <span>{{ school.district || '区县待完善' }}</span>
          <span>参考分 {{ school.scoreMin || '不限' }}</span>
          <span>{{ formatTuition(school) }}</span>
        </div>
        <div class="h5-tags">
          <span v-if="school.hotMajors" class="h5-tag">{{ school.hotMajors }}</span>
          <span class="h5-tag">{{ lodgingText(school.lodging) }}</span>
        </div>
      </div>

      <div class="h5-card">
        <h2 class="h5-section-title">学校介绍</h2>
        <p class="h5-school-intro">{{ school.intro || '学校介绍正在完善中，可先提交报名由老师进一步介绍。' }}</p>
      </div>

      <div class="h5-sticky-bar">
        <el-button class="h5-primary" :loading="applyLoading" @click="handleApply">提交报名</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { applySchool, getH5School } from '@/api/h5/admission'

export default {
  name: 'H5StudentSchoolDetail',
  data() {
    return {
      loading: false,
      applyLoading: false,
      studentId: '',
      school: {}
    }
  },
  created() {
    this.studentId = sessionStorage.getItem('adm_student_id')
    this.getDetail()
  },
  methods: {
    getDetail() {
      this.loading = true
      getH5School(this.$route.params.schoolId).then(response => {
        this.school = response.data || {}
      }).finally(() => {
        this.loading = false
      })
    },
    handleApply() {
      if (!this.studentId) {
        this.$message.warning('请先完成学生信息登记')
        this.$router.push('/h5/student/register')
        return
      }
      this.applyLoading = true
      applySchool({
        studentId: this.studentId,
        schoolId: this.$route.params.schoolId
      }).then(() => {
        this.$router.push('/h5/student/success')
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
      if (value === '1') {
        return '可住宿'
      }
      if (value === '2') {
        return '不住宿'
      }
      return '住宿待确认'
    }
  }
}
</script>
