<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader
        title="推广入口"
        subtitle="二维码、链接和推广码"
        back
        fallback-path="/referrer/dashboard"
      />

      <section class="student-card referrer-promo-card">
        <span>学生邀请页</span>
        <strong>{{ promoCode || '-' }}</strong>
        <p>学生打开后会看到你的介绍人信息，注册成功后自动绑定到你名下。</p>
      </section>

      <section class="student-card">
        <h2 class="student-section-title">邀请注册二维码</h2>
        <div class="referrer-qr">
          <img v-if="qrDataUrl" class="referrer-qr-image" :src="qrDataUrl" alt="邀请注册二维码">
          <div v-else class="referrer-qr-placeholder">二维码生成中</div>
        </div>
        <div class="referrer-link-box">{{ promoLink || '暂无推广链接' }}</div>
        <el-button class="student-primary-button" @click="copyLink">复制推广链接</el-button>
      </section>
    </div>

    <ReferrerBottomNav />
  </div>
</template>

<script>
import QRCode from 'qrcode'
import StudentAppHeader from '@/components/StudentAppHeader'
import ReferrerBottomNav from '@/components/ReferrerBottomNav'
import { getReferrerStats } from '@/api/admission'

export default {
  name: 'H5ReferrerPromo',
  components: { StudentAppHeader, ReferrerBottomNav },
  data() {
    return {
      referrerId: '',
      promoCode: '',
      qrDataUrl: '',
      loading: false
    }
  },
  computed: {
    promoLink() {
      if (!this.promoCode) {
        return ''
      }
      return window.location.origin + '/h5/#/invite/register?code=' + encodeURIComponent(this.promoCode)
    }
  },
  watch: {
    promoLink: {
      immediate: true,
      handler(value) {
        this.generateQr(value)
      }
    }
  },
  created() {
    this.referrerId = sessionStorage.getItem('adm_referrer_id')
    if (!this.referrerId) {
      this.$router.replace('/referrer/login')
      return
    }
    this.promoCode = sessionStorage.getItem('adm_referrer_promo_code') || ''
    if (!this.promoCode) {
      this.$router.replace('/referrer/login')
      return
    }
    this.loadStats()
  },
  methods: {
    generateQr(value) {
      if (!value) {
        this.qrDataUrl = ''
        return
      }
      QRCode.toDataURL(value, {
        errorCorrectionLevel: 'M',
        margin: 1,
        width: 220
      }).then(url => {
        this.qrDataUrl = url
      }).catch(() => {
        this.qrDataUrl = ''
        this.$message.error('二维码生成失败，请复制推广链接分享')
      })
    },
    loadStats() {
      this.loading = true
      getReferrerStats(this.referrerId, this.promoCode).then(response => {
        const stats = response.data || {}
        this.promoCode = stats.promoCode || this.promoCode
        sessionStorage.setItem('adm_referrer_stats', JSON.stringify(stats))
        if (this.promoCode) {
          sessionStorage.setItem('adm_referrer_promo_code', this.promoCode)
        }
      }).finally(() => {
        this.loading = false
      })
    },
    copyLink() {
      if (!this.promoLink) {
        this.$message.warning('暂无可复制的推广链接')
        return
      }
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(this.promoLink).then(() => {
          this.$message.success('推广链接已复制')
        })
        return
      }
      const input = document.createElement('textarea')
      input.value = this.promoLink
      document.body.appendChild(input)
      input.select()
      document.execCommand('copy')
      document.body.removeChild(input)
      this.$message.success('推广链接已复制')
    }
  }
}
</script>

<style scoped>
.referrer-promo-card {
  background: var(--student-surface-soft);
}

.referrer-promo-card span {
  color: var(--student-text-muted);
  font-size: 12px;
}

.referrer-promo-card strong {
  display: block;
  margin-top: 6px;
  color: var(--student-primary-strong);
  font-size: 24px;
  line-height: 1.2;
  font-weight: 900;
  letter-spacing: 1px;
}

.referrer-promo-card p {
  margin: 8px 0 0;
  color: var(--student-text-muted);
  font-size: 13px;
  line-height: 1.6;
}

.referrer-link-box {
  margin-top: 14px;
  padding: 12px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #f8fafb;
  color: var(--student-text);
  font-size: 13px;
  line-height: 1.6;
  word-break: break-all;
}

.referrer-qr {
  display: flex;
  justify-content: center;
  margin-top: 14px;
  padding: 16px;
  border: 1px dashed rgba(35, 123, 90, 0.28);
  border-radius: var(--student-radius);
  background: #fff;
}

.referrer-qr-image,
.referrer-qr-placeholder {
  width: 220px;
  height: 220px;
  max-width: 100%;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
}

.referrer-qr-image {
  display: block;
}

.referrer-qr-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--student-text-muted);
  font-size: 14px;
}
</style>
