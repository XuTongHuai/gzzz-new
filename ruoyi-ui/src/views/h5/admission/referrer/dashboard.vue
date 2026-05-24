<template>
  <div class="admission-h5">
    <div class="h5-shell">
      <div class="h5-hero">
        <div class="h5-kicker">介绍人数据看板</div>
        <h1 class="h5-title">{{ stats.referrerName || '推广统计' }}</h1>
        <p class="h5-subtitle">实时查看推广学生、报名进展、入学确认和佣金结算情况。</p>
      </div>

      <div v-loading="loading">
        <div class="h5-card">
          <h2 class="h5-section-title">核心数据</h2>
          <div class="referrer-stat-grid">
            <div v-for="item in statItems" :key="item.label" class="referrer-stat-item">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </div>

        <div class="h5-card">
          <h2 class="h5-section-title">推广入口</h2>
          <div class="h5-tags">
            <span class="h5-tag">推广码 {{ stats.promoCode || '-' }}</span>
          </div>
          <div class="h5-actions">
            <el-button class="h5-primary" @click="goPromo">查看推广链接</el-button>
            <el-button class="h5-secondary" @click="goStudents">查看学生列表</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getReferrerStats } from '@/api/h5/admission'

export default {
  name: 'H5ReferrerDashboard',
  data() {
    return {
      referrerId: '',
      stats: {},
      loading: false
    }
  },
  computed: {
    statItems() {
      return [
        { label: '推广学生数', value: this.numberText(this.stats.studentCount) },
        { label: '报名人数', value: this.numberText(this.stats.applyCount) },
        { label: '入学人数', value: this.numberText(this.stats.enrollCount) },
        { label: '预计佣金', value: this.moneyText(this.stats.estimatedCommission) },
        { label: '待结算', value: this.moneyText(this.stats.pendingCommission) },
        { label: '已结算', value: this.moneyText(this.stats.settledCommission) }
      ]
    }
  },
  created() {
    this.referrerId = sessionStorage.getItem('adm_referrer_id')
    if (!this.referrerId || !sessionStorage.getItem('adm_referrer_promo_code')) {
      this.$router.replace('/h5/referrer/login')
      return
    }
    this.readCachedStats()
    this.loadStats()
  },
  methods: {
    readCachedStats() {
      const cached = sessionStorage.getItem('adm_referrer_stats')
      if (cached) {
        try {
          this.stats = JSON.parse(cached) || {}
        } catch (e) {
          this.stats = {}
        }
      }
    },
    loadStats() {
      this.loading = true
      const promoCode = sessionStorage.getItem('adm_referrer_promo_code')
      getReferrerStats(this.referrerId, promoCode).then(response => {
        this.stats = response.data || {}
        sessionStorage.setItem('adm_referrer_stats', JSON.stringify(this.stats))
        if (this.stats.promoCode) {
          sessionStorage.setItem('adm_referrer_promo_code', this.stats.promoCode)
        }
      }).finally(() => {
        this.loading = false
      })
    },
    numberText(value) {
      return value === undefined || value === null ? '0' : value
    },
    moneyText(value) {
      const amount = Number(value || 0)
      return '￥' + amount.toFixed(2)
    },
    goPromo() {
      this.$router.push('/h5/referrer/promo')
    },
    goStudents() {
      this.$router.push('/h5/referrer/students')
    }
  }
}
</script>

<style scoped>
.referrer-stat-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.referrer-stat-item {
  min-height: 92px;
  padding: 12px;
  border: 1px solid rgba(8, 145, 178, 0.22);
  border-radius: 16px;
  background: #fbfeff;
}

.referrer-stat-item span {
  display: block;
  color: #496273;
  font-size: 13px;
  line-height: 1.4;
}

.referrer-stat-item strong {
  display: block;
  margin-top: 10px;
  color: #102033;
  font-size: 22px;
  line-height: 1.2;
  font-weight: 800;
  word-break: break-word;
}
</style>
