<template>
  <div class="admission-h5">
    <div class="h5-shell">
      <div class="h5-hero">
        <div class="h5-kicker">招生介绍人端</div>
        <h1 class="h5-title">登录查看推广数据</h1>
        <p class="h5-subtitle">请输入已登记的手机号和推广码，查看学生推广、报名、入学和佣金统计。</p>
      </div>

      <div class="h5-card">
        <h2 class="h5-section-title">介绍人登录</h2>
        <el-form ref="form" class="h5-form" :model="form" :rules="rules" label-position="top">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model.trim="form.phone" placeholder="请输入介绍人手机号" type="tel" maxlength="20" />
          </el-form-item>
          <el-form-item label="推广码" prop="promoCode">
            <el-input v-model.trim="form.promoCode" placeholder="请输入推广码" maxlength="32" />
          </el-form-item>
          <el-form-item>
            <el-button class="h5-primary" :loading="loading" @click="submitForm">进入数据看板</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import { loginReferrer } from '@/api/h5/admission'

export default {
  name: 'H5ReferrerLogin',
  data() {
    return {
      loading: false,
      form: {
        phone: '',
        promoCode: ''
      },
      rules: {
        phone: [{ required: true, message: '请输入介绍人手机号', trigger: 'blur' }],
        promoCode: [{ required: true, message: '请输入推广码', trigger: 'blur' }]
      }
    }
  },
  methods: {
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        this.loading = true
        loginReferrer(this.form).then(response => {
          const stats = response.data || {}
          sessionStorage.setItem('adm_referrer_id', stats.referrerId)
          sessionStorage.setItem('adm_referrer_stats', JSON.stringify(stats))
          if (stats.promoCode) {
            sessionStorage.setItem('adm_referrer_promo_code', stats.promoCode)
          }
          this.$router.push('/h5/referrer/dashboard')
        }).finally(() => {
          this.loading = false
        })
      })
    }
  }
}
</script>
