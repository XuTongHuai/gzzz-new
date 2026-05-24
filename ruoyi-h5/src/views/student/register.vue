<template>
  <div class="student-shell">
    <div class="student-page">
      <StudentAppHeader title="学生注册" subtitle="填写基础信息，开启招生服务" />

      <section class="student-card">
        <el-form ref="form" class="student-auth-form" :model="form" :rules="rules" label-position="top">
          <el-form-item label="姓名" prop="studentName">
            <el-input v-model.trim="form.studentName" placeholder="请输入学生姓名" />
          </el-form-item>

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
            <el-input v-model="form.password" placeholder="请设置登录密码" show-password />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" placeholder="请再次输入密码" show-password />
          </el-form-item>

          <el-form-item label="中考分数" prop="examScore">
            <el-input v-model.number="form.examScore" placeholder="请输入中考分数" type="number" min="0" max="900" />
          </el-form-item>

          <el-form-item label="所在区县" prop="district">
            <el-input v-model.trim="form.district" placeholder="例如：章贡区" />
          </el-form-item>

          <el-form-item label="毕业学校" prop="graduateSchool">
            <el-input v-model.trim="form.graduateSchool" placeholder="可选，请输入毕业学校" />
          </el-form-item>

          <el-form-item label="家长电话" prop="parentPhone">
            <el-input
              v-model.trim="form.parentPhone"
              placeholder="可选，请输入家长电话"
              type="tel"
              inputmode="numeric"
              maxlength="11"
            />
          </el-form-item>

          <el-form-item label="推广码/推荐码" prop="promoCode">
            <el-input v-model.trim="form.promoCode" placeholder="可选，可填写老师提供的推荐码" />
          </el-form-item>

          <el-button class="student-primary-button" :loading="loading" @click="submitForm">
            注册并进入
          </el-button>
        </el-form>

        <div class="student-auth-links">
          <span>已有账号？</span>
          <button type="button" @click="goLogin">去登录</button>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import { registerStudent } from '@/api/studentAuth'
import { setStudentInfo, setStudentToken } from '@/utils/auth'

export default {
  name: 'StudentRegister',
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
    const validateOptionalPhone = (rule, value, callback) => {
      if (value && !/^1[3-9]\d{9}$/.test(value)) {
        callback(new Error('请输入正确的手机号'))
        return
      }
      callback()
    }
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error(rule.field === 'confirmPassword' ? '请再次输入密码' : '请设置登录密码'))
        return
      }
      if (value.length < 6 || value.length > 20) {
        callback(new Error('密码长度为 6-20 位'))
        return
      }
      callback()
    }
    const validateExamScore = (rule, value, callback) => {
      if (value === undefined || value === null || value === '') {
        callback(new Error('请输入中考分数'))
        return
      }
      if (Number(value) < 0 || Number(value) > 900) {
        callback(new Error('中考分数范围为 0-900'))
        return
      }
      callback()
    }
    const validatePromoCode = (rule, value, callback) => {
      if (value && !/^[A-Za-z0-9_-]{3,32}$/.test(value)) {
        callback(new Error('推广码为 3-32 位字母、数字、下划线或中划线'))
        return
      }
      callback()
    }

    return {
      loading: false,
      form: {
        studentName: '',
        phone: '',
        password: '',
        confirmPassword: '',
        examScore: undefined,
        district: '',
        graduateSchool: '',
        parentPhone: '',
        promoCode: ''
      },
      rules: {
        studentName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [{ validator: validatePhone, trigger: 'blur' }],
        password: [{ validator: validatePassword, trigger: 'blur' }],
        confirmPassword: [{ validator: validatePassword, trigger: 'blur' }],
        examScore: [{ validator: validateExamScore, trigger: 'blur' }],
        district: [{ required: true, message: '请输入所在区县', trigger: 'blur' }],
        parentPhone: [{ validator: validateOptionalPhone, trigger: 'blur' }],
        promoCode: [{ validator: validatePromoCode, trigger: 'blur' }]
      }
    }
  },
  created() {
    this.form.promoCode = this.$route.query.code || ''
  },
  methods: {
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        if (this.form.password !== this.form.confirmPassword) {
          this.$message.warning('两次输入的密码不一致')
          return
        }

        const data = {
          studentName: this.form.studentName,
          phone: this.form.phone,
          examScore: this.form.examScore,
          district: this.form.district,
          graduateSchool: this.form.graduateSchool,
          parentPhone: this.form.parentPhone,
          promoCode: this.form.promoCode,
          password: this.form.password
        }

        this.loading = true
        registerStudent(data).then(response => {
          const result = response.data || {}
          if (!result.token || !result.student) {
            this.$message.error('注册状态返回异常，请稍后重试')
            return
          }
          setStudentToken(result.token)
          setStudentInfo(result.student)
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
    goLogin() {
      this.$router.push({
        path: '/student/login',
        query: {
          code: this.form.promoCode || this.$route.query.code,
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

.student-auth-links {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-top: 16px;
  color: var(--student-text-muted);
  font-size: 14px;

  button {
    min-height: 32px;
    padding: 0;
    border: 0;
    background: transparent;
    color: var(--student-primary);
    font: inherit;
    font-weight: 700;
  }
}
</style>
