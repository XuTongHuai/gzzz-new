<template>
  <div class="student-shell">
    <div class="student-page">
      <StudentAppHeader title="找回密码" subtitle="验证手机号后重置登录密码" back />

      <section class="student-card">
        <el-form ref="form" class="student-auth-form" :model="form" :rules="rules" label-position="top">
          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model.trim="form.phone"
              placeholder="请输入手机号"
              type="tel"
              inputmode="numeric"
              maxlength="11"
            />
          </el-form-item>

          <el-form-item label="验证码" prop="code">
            <div class="student-code-row">
              <el-input v-model.trim="form.code" placeholder="请输入验证码" inputmode="numeric" maxlength="6" />
              <el-button :loading="codeLoading" @click="sendCode">获取验证码</el-button>
            </div>
          </el-form-item>

          <el-form-item label="新密码" prop="password">
            <el-input v-model="form.password" placeholder="请设置新密码" show-password />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" placeholder="请再次输入新密码" show-password />
          </el-form-item>

          <el-button class="student-primary-button" :loading="loading" @click="submitForm">
            重置密码
          </el-button>
        </el-form>
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import { resetPassword, sendResetCode } from '@/api/studentAuth'

export default {
  name: 'StudentForgotPassword',
  components: { StudentAppHeader },
  data() {
    const validatePhone = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入手机号'))
        return
      }
      if (!/^1[3-9]\d{9}$/.test(value)) {
        callback(new Error('请输入正确的手机号'))
        return
      }
      callback()
    }
    const validateCode = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入验证码'))
        return
      }
      if (!/^\d{6}$/.test(value)) {
        callback(new Error('验证码为 6 位数字'))
        return
      }
      callback()
    }
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error(rule.field === 'confirmPassword' ? '请再次输入新密码' : '请设置新密码'))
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
      codeLoading: false,
      form: {
        phone: '',
        code: '',
        password: '',
        confirmPassword: ''
      },
      rules: {
        phone: [{ validator: validatePhone, trigger: 'blur' }],
        code: [{ validator: validateCode, trigger: 'blur' }],
        password: [{ validator: validatePassword, trigger: 'blur' }],
        confirmPassword: [{ validator: validatePassword, trigger: 'blur' }]
      }
    }
  },
  created() {
    this.form.phone = this.$route.query.phone || ''
  },
  methods: {
    sendCode() {
      if (!/^1[3-9]\d{9}$/.test(this.form.phone)) {
        this.$message.warning('请输入正确的手机号')
        return
      }

      this.codeLoading = true
      sendResetCode({ phone: this.form.phone }).then(() => {
        let message = '验证码已发送'
        if (process.env.NODE_ENV === 'development') {
          message += '，本地联调如已开启后端开发验证码，可使用 123456'
        }
        this.$message.success(message)
      }).finally(() => {
        this.codeLoading = false
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        if (this.form.password !== this.form.confirmPassword) {
          this.$message.warning('两次输入的密码不一致')
          return
        }

        this.loading = true
        resetPassword({
          phone: this.form.phone,
          code: this.form.code,
          password: this.form.password
        }).then(() => {
          this.$message.success('密码已重置，请重新登录')
          this.$router.replace({
            path: '/student/login',
            query: {
              phone: this.form.phone,
              code: this.$route.query.code,
              redirect: this.$route.query.redirect
            }
          })
        }).finally(() => {
          this.loading = false
        })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.student-auth-form {
  ::v-deep .el-form-item {
    margin-bottom: 16px;
  }

  ::v-deep .el-form-item__label {
    padding-bottom: 6px;
    color: var(--student-text);
    font-size: 14px;
    line-height: 1.4;
    font-weight: 700;
  }

  ::v-deep .el-input__inner {
    height: 44px;
    border-color: var(--student-border);
    border-radius: var(--student-radius);
    font-size: 15px;
  }
}

.student-code-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 112px;
  gap: 8px;

  .el-button {
    min-height: 44px;
    padding: 0 8px;
    border-color: var(--student-primary);
    border-radius: var(--student-radius);
    color: var(--student-primary);
    font-size: 14px;
    font-weight: 700;
  }
}
</style>
