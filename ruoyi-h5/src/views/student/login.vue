<template>
  <div class="student-shell student-auth-shell">
    <div class="student-page">
      <section class="student-auth-brand">
        <div class="student-auth-mark"><i class="el-icon-reading"></i></div>
        <h1>赣州升学助手</h1>
        <p>登录后继续查看学校收藏、报名进度和推荐关系。</p>
      </section>

      <section class="student-card student-auth-card">
        <div class="student-auth-tabs">
          <button type="button" class="is-active">登录</button>
          <button type="button" @click="goRegister">注册</button>
        </div>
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
            登录并继续
          </el-button>
        </el-form>

        <div class="student-auth-actions">
          <button type="button" @click="goRegister">新学生注册</button>
          <button type="button" @click="goForgotPassword">忘记密码</button>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import { loginStudent } from '@/api/studentAuth'
import { setStudentInfo, setStudentToken } from '@/utils/auth'

export default {
  name: 'StudentLogin',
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
