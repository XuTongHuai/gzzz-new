<template>
  <div class="student-shell">
    <div class="student-page">
      <StudentAppHeader title="学生登录" subtitle="登录后继续查看招生服务" />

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

          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" placeholder="请输入密码" show-password />
          </el-form-item>

          <el-button class="student-primary-button" :loading="loading" @click="submitForm">
            登录
          </el-button>
        </el-form>

        <div class="student-auth-actions">
          <button type="button" @click="goRegister">注册账号</button>
          <button type="button" @click="goForgotPassword">忘记密码</button>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import { loginStudent } from '@/api/studentAuth'
import { setStudentInfo, setStudentToken } from '@/utils/auth'

export default {
  name: 'StudentLogin',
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
        phone: '',
        password: ''
      },
      rules: {
        phone: [{ validator: validatePhone, trigger: 'blur' }],
        password: [{ validator: validatePassword, trigger: 'blur' }]
      }
    }
  },
  created() {
    this.form.phone = this.$route.query.phone || ''
  },
  methods: {
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }

        this.loading = true
        loginStudent(this.form).then(response => {
          const result = response.data || {}
          if (!result.token || !result.student) {
            this.$message.error('登录状态返回异常，请稍后重试')
            return
          }

          setStudentToken(result.token)
          setStudentInfo(result.student)

          if (this.$route.query.code && !result.student.referrerId) {
            this.$router.replace({
              path: '/student/bind-referrer',
              query: {
                code: this.$route.query.code,
                redirect: this.resolveBindReferrerRedirect()
              }
            })
            return
          }

          this.$router.replace(this.normalizeRedirect(this.$route.query.redirect))
        }).finally(() => {
          this.loading = false
        })
      })
    },
    normalizeRedirect(redirect) {
      const fallback = '/student/home'
      const authPages = ['/student/login', '/student/register', '/student/forgot-password', '/student/bind-referrer']
      if (typeof redirect !== 'string') {
        return fallback
      }
      const value = redirect.trim()
      const path = value.split('?')[0]
      if (!value || value.charAt(0) !== '/' || value.indexOf('//') === 0 || authPages.indexOf(path) !== -1) {
        return fallback
      }
      return value
    },
    resolveBindReferrerRedirect() {
      const redirect = this.$route.query.redirect
      if (typeof redirect !== 'string') {
        return this.normalizeRedirect(redirect)
      }

      const value = redirect.trim()
      const parts = value.split('?')
      if (parts[0] !== '/student/bind-referrer' || parts.length < 2) {
        return this.normalizeRedirect(redirect)
      }

      const query = new URLSearchParams(parts.slice(1).join('?'))
      return this.normalizeRedirect(query.get('redirect'))
    },
    goRegister() {
      this.$router.push({
        path: '/student/register',
        query: {
          code: this.$route.query.code,
          redirect: this.$route.query.redirect
        }
      })
    },
    goForgotPassword() {
      this.$router.push({
        path: '/student/forgot-password',
        query: {
          phone: this.form.phone,
          code: this.$route.query.code,
          redirect: this.$route.query.redirect
        }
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

.student-auth-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 16px;

  button {
    min-height: 36px;
    padding: 0;
    border: 0;
    background: transparent;
    color: var(--student-primary);
    font-size: 14px;
    font-weight: 700;
  }
}
</style>
