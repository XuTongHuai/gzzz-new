<template>
  <div class="student-shell">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader title="基础资料" subtitle="完善后可获得更合适的学校推荐" back />

      <section class="student-card">
        <el-form ref="form" class="student-profile-form" :model="form" :rules="rules" label-position="top">
          <el-form-item label="姓名" prop="studentName">
            <el-input v-model.trim="form.studentName" placeholder="请输入学生姓名" />
          </el-form-item>

          <el-form-item label="中考分数" prop="examScore">
            <el-input v-model.number="form.examScore" placeholder="请输入中考分数" type="number" min="0" max="900" />
          </el-form-item>

          <el-form-item label="所在区县" prop="district">
            <el-select
              v-model="form.district"
              class="student-district-select"
              filterable
              placeholder="请选择所在区县"
              :loading="districtLoading"
            >
              <el-option
                v-for="dict in districtOptions"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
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

          <div class="student-readonly-list">
            <div>
              <span>登录手机号</span>
              <strong>{{ readonly.phoneMasked || '未提供' }}</strong>
            </div>
            <div>
              <span>推荐人</span>
              <strong>{{ readonly.referrerName || '未绑定' }}</strong>
            </div>
          </div>

          <el-button class="student-primary-button" :loading="saving" @click="submitForm">
            保存资料
          </el-button>
        </el-form>
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import { getStudentProfile, updateStudentProfile } from '@/api/student'
import { getH5Dicts } from '@/api/dict'
import { setStudentInfo } from '@/utils/auth'

export default {
  name: 'StudentProfileEdit',
  components: { StudentAppHeader },
  data() {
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
    const validateOptionalPhone = (rule, value, callback) => {
      if (value && !/^1[3-9]\d{9}$/.test(value)) {
        callback(new Error('请输入 11 位手机号'))
        return
      }
      callback()
    }

    return {
      loading: false,
      saving: false,
      districtLoading: false,
      districtOptions: [],
      readonly: {
        phoneMasked: '',
        referrerName: ''
      },
      form: {
        studentName: '',
        examScore: undefined,
        district: '',
        graduateSchool: '',
        parentPhone: ''
      },
      rules: {
        studentName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        examScore: [{ validator: validateExamScore, trigger: 'blur' }],
        district: [{ required: true, message: '请选择所在区县', trigger: 'change' }],
        parentPhone: [{ validator: validateOptionalPhone, trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadDistrictOptions()
    this.loadProfile()
  },
  methods: {
    loadDistrictOptions() {
      this.districtLoading = true
      getH5Dicts('adm_ganzhou_district').then(response => {
        this.districtOptions = this.normalizeDictOptions(response.data)
      }).finally(() => {
        this.districtLoading = false
      })
    },
    normalizeDictOptions(data) {
      if (!Array.isArray(data)) {
        return []
      }
      return data.map(item => ({
        label: item.dictLabel || item.label,
        value: item.dictValue || item.value
      })).filter(item => item.label && item.value)
    },
    loadProfile() {
      this.loading = true
      getStudentProfile().then(response => {
        const data = response.data || {}
        this.form = {
          studentName: data.studentName || '',
          examScore: data.examScore,
          district: data.district || '',
          graduateSchool: data.graduateSchool || '',
          parentPhone: data.parentPhone || ''
        }
        this.readonly = {
          phoneMasked: data.phoneMasked || '',
          referrerName: data.referrerName || ''
        }
      }).finally(() => {
        this.loading = false
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }

        this.saving = true
        updateStudentProfile(this.form).then(response => {
          setStudentInfo(response.data)
          this.$message.success('保存成功')
          this.$router.replace('/student/profile')
        }).finally(() => {
          this.saving = false
        })
      })
    }
  }
}
</script>

<style scoped>
.student-profile-form {
  margin-top: 0;
}

.student-readonly-list {
  display: grid;
  gap: 10px;
  margin-top: 6px;
}

.student-readonly-list div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  min-height: 46px;
  padding: 0 12px;
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius);
  background: #fff;
}

.student-readonly-list span {
  color: var(--student-text-muted);
  font-size: 13px;
}

.student-readonly-list strong {
  min-width: 0;
  overflow: hidden;
  color: var(--student-text);
  font-size: 14px;
  text-align: right;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
