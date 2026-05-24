<template>
  <div class="admission-h5">
    <div class="h5-shell">
      <div class="h5-hero">
        <div class="h5-kicker">推广链接</div>
        <h1 class="h5-title">分享给学生完成报名登记</h1>
        <p class="h5-subtitle">学生通过该链接填写信息后，会绑定到当前介绍人名下。</p>
      </div>

      <div v-loading="loading" class="h5-card">
        <h2 class="h5-section-title">推广码 {{ promoCode || '-' }}</h2>
        <div class="referrer-link-box">{{ promoLink }}</div>

        <div class="referrer-qr">
          <img v-if="qrDataUrl" class="referrer-qr-image" :src="qrDataUrl" alt="推广二维码">
          <div v-else class="referrer-qr-placeholder">二维码生成中</div>
          <strong>{{ promoCode || 'PROMO' }}</strong>
          <p>{{ promoLink }}</p>
        </div>

        <div class="h5-actions">
          <el-button class="h5-primary" @click="copyLink">复制推广链接</el-button>
          <el-button class="h5-secondary" @click="$router.push('/referrer/dashboard')">返回数据看板</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import QRCode from 'qrcode'
import { getReferrerStats } from '@/api/admission'

export default {
  name: 'H5ReferrerPromo',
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
      return window.location.origin + '/h5/#/student/register?code=' + encodeURIComponent(this.promoCode)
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
    }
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
        this.promoCode = stats.promoCode || ''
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
.referrer-link-box {
  margin-top: 12px;
  padding: 12px;
  border: 1px solid rgba(8, 145, 178, 0.22);
  border-radius: 14px;
  background: #fbfeff;
  color: #102033;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-all;
}

.referrer-qr {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 16px;
  padding: 18px 14px;
  border: 2px dashed #c8e7ee;
  border-radius: 18px;
  background: #ffffff;
  text-align: center;
}

.referrer-qr-image,
.referrer-qr-placeholder {
  width: 220px;
  height: 220px;
  max-width: 100%;
  border: 2px solid #102033;
  border-radius: 10px;
  background: #fff;
}

.referrer-qr-image {
  display: block;
}

.referrer-qr-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #496273;
  font-size: 14px;
}

.referrer-qr strong {
  margin-top: 12px;
  color: #102033;
  font-size: 18px;
  line-height: 1.4;
}

.referrer-qr p {
  max-width: 100%;
  margin: 8px 0 0;
  color: #496273;
  font-size: 12px;
  line-height: 1.5;
  word-break: break-all;
}
</style>
