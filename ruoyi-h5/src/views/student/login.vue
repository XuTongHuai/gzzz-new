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
              maxlength="20"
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
    return {
      loading: false,
      form: {
        phone: '',
        password: ''
      },
      rules: {
        phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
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
          const student = result.student || {}

          setStudentToken(result.token)
          setStudentInfo(result.student || null)

          if (this.$route.query.code && !student.referrerId) {
            this.$router.replace({
              path: '/student/bind-referrer',
              query: {
                code: this.$route.query.code,
                redirect: this.$route.query.redirect
              }
            })
            return
          }

          this.$router.replace(this.$route.query.redirect || '/student/home')
        }).finally(() => {
          this.loading = false
        })
      })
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
          code: this.$route.query.code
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
