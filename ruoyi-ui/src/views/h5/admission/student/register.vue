<template>
  <div class="admission-h5">
    <div class="h5-shell">
      <div class="h5-hero">
        <div class="h5-kicker">赣州职专招生推荐</div>
        <h1 class="h5-title">填写信息，查看适合你的学校</h1>
        <p class="h5-subtitle">提交后可浏览招生学校和推荐结果，老师会根据报名信息继续跟进。</p>
      </div>

      <div class="h5-card">
        <h2 class="h5-section-title">学生信息</h2>
        <el-form ref="form" class="h5-form" :model="form" :rules="rules" label-position="top">
          <el-form-item label="学生姓名" prop="studentName">
            <el-input v-model.trim="form.studentName" placeholder="请输入学生姓名" />
          </el-form-item>
          <el-form-item label="学生手机号" prop="phone">
            <el-input v-model.trim="form.phone" placeholder="请输入学生手机号" type="tel" maxlength="20" />
          </el-form-item>
          <el-form-item label="中考分数" prop="examScore">
            <el-input v-model.number="form.examScore" placeholder="请输入中考分数" type="number" />
          </el-form-item>
          <el-form-item label="所在区县" prop="district">
            <el-input v-model.trim="form.district" placeholder="例如：章贡区" />
          </el-form-item>
          <el-form-item label="毕业学校" prop="graduateSchool">
            <el-input v-model.trim="form.graduateSchool" placeholder="请输入毕业学校" />
          </el-form-item>
          <el-form-item label="家长手机号" prop="parentPhone">
            <el-input v-model.trim="form.parentPhone" placeholder="请输入家长手机号" type="tel" maxlength="20" />
          </el-form-item>
          <el-form-item>
            <el-button class="h5-primary" :loading="loading" @click="submitForm">查看推荐学校</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import { registerStudent } from '@/api/h5/admission'

export default {
  name: 'H5StudentRegister',
  data() {
    return {
      loading: false,
      form: {
        studentName: '',
        phone: '',
        examScore: undefined,
        district: '',
        graduateSchool: '',
        parentPhone: '',
        promoCode: ''
      },
      rules: {
        studentName: [{ required: true, message: '请输入学生姓名', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入学生手机号', trigger: 'blur' }],
        examScore: [{ required: true, message: '请输入中考分数', trigger: 'blur' }],
        district: [{ required: true, message: '请输入所在区县', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.form.promoCode = this.$route.query.code
  },
  methods: {
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        this.loading = true
        registerStudent(this.form).then(response => {
          sessionStorage.setItem('adm_student_id', response.data.studentId)
          this.$router.push('/h5/student/schools')
        }).finally(() => {
          this.loading = false
        })
      })
    }
  }
}
</script>
