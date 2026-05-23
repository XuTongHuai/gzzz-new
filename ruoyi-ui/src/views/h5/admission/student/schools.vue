<template>
  <div class="admission-h5">
    <div class="h5-shell">
      <div class="h5-hero">
        <div class="h5-kicker">学校推荐</div>
        <h1 class="h5-title">选择一所想了解的学校</h1>
        <p class="h5-subtitle">可先看全部学校，也可以根据已填写信息生成推荐排序。</p>
      </div>

      <div class="h5-card">
        <h2 class="h5-section-title">推荐方式</h2>
        <el-button class="h5-primary" :loading="recommendLoading" @click="loadRecommend">智能推荐学校</el-button>
        <el-button class="h5-secondary" :loading="listLoading" @click="loadSchools">查看全部学校</el-button>
      </div>

      <div v-loading="loading">
        <div v-if="schools.length === 0" class="h5-card h5-empty">暂无学校信息</div>
        <div v-for="school in schools" :key="school.schoolId" class="h5-card is-clickable" @click="goDetail(school)">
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
            <span v-if="school.matchScore !== undefined && school.matchScore !== null" class="h5-tag is-cta">匹配 {{ school.matchScore }} 分</span>
          </div>
          <div v-if="school.matchText" class="h5-match">
            <span>{{ matchText(school.matchText) }}</span>
            <span>查看</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { listH5Schools, recommendSchools } from '@/api/h5/admission'

export default {
  name: 'H5StudentSchools',
  data() {
    return {
      studentId: '',
      schools: [],
      loading: false,
      listLoading: false,
      recommendLoading: false
    }
  },
  created() {
    this.studentId = sessionStorage.getItem('adm_student_id')
    this.loadSchools()
  },
  methods: {
    loadSchools() {
      this.loading = true
      this.listLoading = true
      listH5Schools({ studentId: this.studentId }).then(response => {
        this.schools = response.data || []
      }).finally(() => {
        this.loading = false
        this.listLoading = false
      })
    },
    loadRecommend() {
      if (!this.studentId) {
        this.$message.warning('请先完成学生信息登记')
        this.$router.push('/h5/student/register')
        return
      }
      this.loading = true
      this.recommendLoading = true
      recommendSchools({ studentId: this.studentId }).then(response => {
        this.schools = response.data || []
      }).finally(() => {
        this.loading = false
        this.recommendLoading = false
      })
    },
    goDetail(school) {
      this.$router.push('/h5/student/school/' + school.schoolId)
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
    },
    matchText(value) {
      const map = {
        score: '分数匹配',
        district: '区县匹配',
        lodging: '住宿匹配',
        tuition: '预算匹配',
        major: '专业匹配'
      }
      return value.split(',').map(item => map[item] || item).join(' · ')
    }
  }
}
</script>
