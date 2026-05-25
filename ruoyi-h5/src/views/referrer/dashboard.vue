<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader title="工作台" subtitle="推广、报名和佣金概览" right-text="退出" @right-click="logout" />

      <section class="referrer-profile-card">
        <div class="referrer-profile-main">
          <span>{{ avatarText }}</span>
          <div>
            <h2>{{ stats.referrerName || '介绍人' }}</h2>
            <p>推广码 {{ stats.promoCode || '-' }}</p>
          </div>
        </div>
        <div class="referrer-profile-actions">
          <button type="button" @click="goPromo">
            <i class="el-icon-share"></i>
            <span>推广入口</span>
          </button>
          <button type="button" @click="goStudents">
            <i class="el-icon-user"></i>
            <span>学生线索</span>
          </button>
        </div>
      </section>

      <section class="student-card referrer-summary-card">
        <div>
          <span>预计佣金</span>
          <strong>{{ moneyText(stats.estimatedCommission) }}</strong>
        </div>
        <p>待结算 {{ moneyText(stats.pendingCommission) }} · 已结算 {{ moneyText(stats.settledCommission) }}</p>
      </section>

      <section class="referrer-stat-grid">
        <div v-for="item in statItems" :key="item.label" class="referrer-stat-item">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </section>

      <section class="student-menu-list referrer-menu-list">
        <button type="button" @click="goStudents">
          <i class="el-icon-document-checked"></i>
          <span>学生报名进度</span>
          <strong>{{ numberText(stats.applyCount) }} 人报名</strong>
          <i class="el-icon-arrow-right"></i>
        </button>
        <button type="button" @click="goPromo">
          <i class="el-icon-link"></i>
          <span>推广链接和二维码</span>
          <strong>立即分享</strong>
          <i class="el-icon-arrow-right"></i>
        </button>
      </section>
    </div>

    <ReferrerBottomNav />
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import ReferrerBottomNav from '@/components/ReferrerBottomNav'
import { getReferrerStats } from '@/api/admission'

export default {
  name: 'H5ReferrerDashboard',
  components: { StudentAppHeader, ReferrerBottomNav },
  data() {
    return {
      referrerId: '',
      stats: {},
      loading: false
    }
  },
  computed: {
    avatarText() {
      return this.stats.referrerName ? this.stats.referrerName.slice(0, 1) : '介'
    },
    statItems() {
      return [
        { label: '推广学生', value: this.numberText(this.stats.studentCount) },
        { label: '报名人数', value: this.numberText(this.stats.applyCount) },
        { label: '入学人数', value: this.numberText(this.stats.enrollCount) },
        { label: '待结算', value: this.moneyText(this.stats.pendingCommission) }
      ]
    }
  },
  created() {
    this.referrerId = sessionStorage.getItem('adm_referrer_id')
    if (!this.referrerId || !sessionStorage.getItem('adm_referrer_promo_code')) {
      this.$router.replace('/referrer/login')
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
      this.$router.push('/referrer/promo')
    },
    goStudents() {
      this.$router.push('/referrer/students')
    },
    logout() {
      sessionStorage.removeItem('adm_referrer_id')
      sessionStorage.removeItem('adm_referrer_account')
      sessionStorage.removeItem('adm_referrer_promo_code')
      sessionStorage.removeItem('adm_referrer_stats')
      this.$router.replace('/referrer/login')
    }
  }
}
</script>

<style scoped>
.referrer-profile-card {
  padding: 15px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  box-shadow: var(--student-shadow);
}

.referrer-profile-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.referrer-profile-main > span {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--student-secondary);
  color: #fff;
  font-size: 18px;
  font-weight: 900;
}

.referrer-profile-main h2 {
  margin: 0;
  color: var(--student-text);
  font-size: 18px;
  line-height: 1.35;
  font-weight: 900;
}

.referrer-profile-main p {
  margin: 4px 0 0;
  color: var(--student-text-muted);
  font-size: 12px;
}

.referrer-profile-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 14px;
}

.referrer-profile-actions button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  min-height: 42px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: var(--student-surface-soft);
  color: var(--student-primary-strong);
  font-size: 14px;
  font-weight: 800;
}

.referrer-summary-card {
  background: var(--student-primary);
  color: #fff;
}

.referrer-summary-card span {
  color: rgba(255, 255, 255, 0.78);
  font-size: 12px;
}

.referrer-summary-card strong {
  display: block;
  margin-top: 6px;
  font-size: 26px;
  line-height: 1.2;
  font-weight: 900;
}

.referrer-summary-card p {
  margin: 9px 0 0;
  color: rgba(255, 255, 255, 0.84);
  font-size: 12px;
}

.referrer-stat-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 12px;
}

.referrer-stat-item {
  min-height: 86px;
  padding: 13px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
  box-shadow: 0 8px 18px rgba(24, 35, 50, 0.05);
}

.referrer-stat-item span {
  display: block;
  color: var(--student-text-muted);
  font-size: 12px;
}

.referrer-stat-item strong {
  display: block;
  margin-top: 8px;
  color: var(--student-text);
  font-size: 21px;
  line-height: 1.2;
  font-weight: 900;
  word-break: break-word;
}
</style>
