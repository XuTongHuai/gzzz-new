<template>
  <div class="student-shell student-auth-shell referrer-auth-shell">
    <div class="student-page">
      <section class="student-auth-brand">
        <div class="student-auth-mark"><i class="el-icon-s-data"></i></div>
        <h1>介绍人工作台</h1>
        <p>查看推广学生、报名进度和佣金结算情况。</p>
      </section>

      <section class="student-card student-auth-card">
        <div class="student-auth-tabs">
          <button type="button" class="is-active">账号密码</button>
          <button type="button" @click="showCodeHelp">推广码</button>
        </div>

        <el-form ref="form" class="student-auth-form" :model="form" :rules="rules" label-position="top">
          <el-form-item label="登录账号" prop="account">
            <el-input
              v-model.trim="form.account"
              placeholder="手机号 / 推广码"
              maxlength="32"
            />
          </el-form-item>

          <el-form-item label="登录密码" prop="password">
            <el-input v-model="form.password" placeholder="请输入密码" show-password />
          </el-form-item>

          <el-button class="student-primary-button" :loading="loading" @click="submitForm">
            登录工作台
          </el-button>
        </el-form>

        <div class="student-auth-actions">
          <button type="button" @click="showPasswordHelp">忘记密码</button>
          <button type="button" @click="showCodeHelp">查看推广码说明</button>
        </div>
      </section>

      <section class="referrer-auth-note">
        <strong>初始密码</strong>
        <span>历史介绍人账号可先使用手机号后 6 位登录。</span>
      </section>
    </div>
  </div>
</template>

<script>
import { loginReferrer } from '@/api/admission'

export default {
  name: 'H5ReferrerLogin',
  data() {
    const validateAccount = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入登录账号'))
        return
      }
      callback()
    }
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入密码'))
        return
      }
      if (value.length < 6 || value.length > 20) {
        callback(new Error('密码长度为 6-20 位'))
        return
      }
      callback()
    }

    return {
      loading: false,
      form: {
        account: '',
        password: ''
      },
      rules: {
        account: [{ validator: validateAccount, trigger: 'blur' }],
        password: [{ validator: validatePassword, trigger: 'blur' }]
      }
    }
  },
  created() {
    this.form.account = this.$route.query.account || ''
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
          if (!stats.referrerId || !stats.promoCode) {
            this.$message.error('登录状态返回异常，请稍后重试')
            return
          }
          sessionStorage.setItem('adm_referrer_id', stats.referrerId)
          sessionStorage.setItem('adm_referrer_account', this.form.account)
          sessionStorage.setItem('adm_referrer_promo_code', stats.promoCode)
          sessionStorage.setItem('adm_referrer_stats', JSON.stringify(stats))
          this.$router.replace('/referrer/dashboard')
        }).finally(() => {
          this.loading = false
        })
      })
    },
    showPasswordHelp() {
      this.$message.info('请联系后台管理员重置介绍人密码')
    },
    showCodeHelp() {
      this.$message.info('推广码用于学生注册绑定，登录后可在推广页查看')
    }
  }
}
</script>

<style scoped>
.referrer-auth-note {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-top: 12px;
  padding: 12px 13px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: rgba(255, 255, 255, 0.72);
  color: var(--student-text-muted);
  font-size: 12px;
  line-height: 1.55;
}

.referrer-auth-note strong {
  flex: 0 0 auto;
  color: var(--student-primary-strong);
}
</style>
