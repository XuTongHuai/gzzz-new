<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="学生姓名" prop="studentName">
        <el-input v-model="queryParams.studentName" placeholder="请输入学生姓名" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="queryParams.phone" placeholder="请输入手机号" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="studentStatus">
        <el-select v-model="queryParams.studentStatus" placeholder="学生状态" clearable>
          <el-option v-for="dict in dict.type.adm_student_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['admission:student:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['admission:student:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="studentList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="学生ID" align="center" prop="studentId" width="90" />
      <el-table-column label="学生姓名" align="center" prop="studentName" min-width="110" />
      <el-table-column label="手机号" align="center" prop="phone" width="130" />
      <el-table-column label="分数" align="center" prop="examScore" width="80" />
      <el-table-column label="区县" align="center" prop="district" width="100" />
      <el-table-column label="毕业学校" align="center" prop="graduateSchool" min-width="140" show-overflow-tooltip />
      <el-table-column label="介绍人" align="center" min-width="150" show-overflow-tooltip>
        <template slot-scope="scope">
          <div class="relation-name">{{ scope.row.referrerName || '-' }}</div>
          <div class="relation-id">ID: {{ scope.row.referrerId || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="studentStatus" width="90">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.adm_student_status" :value="scope.row.studentStatus" />
        </template>
      </el-table-column>
      <el-table-column label="登录状态" align="center" prop="loginStatus" width="90">
        <template slot-scope="scope">
          <el-tag :type="scope.row.loginStatus === '1' ? 'danger' : 'success'">
            {{ scope.row.loginStatus === '1' ? '禁用' : '正常' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" align="center" prop="lastLoginTime" width="160" />
      <el-table-column label="来源" align="center" prop="registerSource" width="100" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="330">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['admission:student:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-user" @click="handleReferrer(scope.row)" v-hasPermi="['admission:student:edit']">修改介绍人</el-button>
          <el-button size="mini" type="text" icon="el-icon-lock" @click="handleResetPassword(scope.row)" v-hasPermi="['admission:student:edit']">重置密码</el-button>
          <el-button size="mini" type="text" icon="el-icon-switch-button" @click="handleLoginStatus(scope.row)" v-hasPermi="['admission:student:edit']">
            {{ scope.row.loginStatus === '1' ? '启用登录' : '禁用登录' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="620px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学生姓名" prop="studentName">
          <el-input v-model="form.studentName" placeholder="请输入学生姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="中考分数" prop="examScore">
          <el-input-number v-model="form.examScore" controls-position="right" :min="0" />
        </el-form-item>
        <el-form-item label="区县" prop="district">
          <el-select v-model="form.district" placeholder="请选择区县" filterable clearable style="width: 100%">
            <el-option v-for="dict in dict.type.adm_ganzhou_district" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="毕业学校" prop="graduateSchool">
          <el-input v-model="form.graduateSchool" placeholder="请输入毕业学校" />
        </el-form-item>
        <el-form-item label="家长电话" prop="parentPhone">
          <el-input v-model="form.parentPhone" placeholder="请输入家长电话" />
        </el-form-item>
        <el-form-item label="学生状态" prop="studentStatus">
          <el-radio-group v-model="form.studentStatus">
            <el-radio v-for="dict in dict.type.adm_student_status" :key="dict.value" :label="dict.value">{{ dict.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="注册来源" prop="registerSource">
          <el-input v-model="form.registerSource" placeholder="请输入注册来源" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="修改介绍人" :visible.sync="referrerOpen" width="420px" append-to-body @close="resetReferrerForm">
      <el-form ref="referrerForm" :model="referrerForm" :rules="referrerRules" label-width="100px">
        <el-form-item label="学生姓名">
          <el-input v-model="referrerForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="介绍人" prop="referrerId">
          <el-select
            v-model="referrerForm.referrerId"
            placeholder="请选择介绍人"
            filterable
            clearable
            :loading="referrerLoading"
            style="width: 100%"
          >
            <el-option label="不关联介绍人" :value="unboundReferrerValue" />
            <el-option
              v-for="referrer in referrerOptions"
              :key="referrer.referrerId"
              :label="formatReferrerOption(referrer)"
              :value="referrer.referrerId"
              :disabled="referrer.status === '1'"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitReferrer">确 定</el-button>
        <el-button @click="cancelReferrer">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="重置学生密码" :visible.sync="passwordOpen" width="420px" append-to-body @close="resetPasswordForm">
      <el-form ref="passwordForm" :model="passwordForm" :rules="passwordRules" label-width="90px">
        <el-form-item label="学生ID">
          <el-input v-model="passwordForm.studentId" disabled />
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input v-model="passwordForm.password" show-password placeholder="请输入新密码" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitPassword">确 定</el-button>
        <el-button @click="cancelPassword">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listStudent, getStudent, updateStudent, resetStudentPassword, changeStudentLoginStatus, changeStudentReferrer } from '@/api/admission/student'
import { listReferrer } from '@/api/admission/referrer'

export default {
  name: 'AdmissionStudent',
  dicts: ['adm_student_status', 'adm_ganzhou_district'],
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      showSearch: true,
      total: 0,
      studentList: [],
      referrerLoading: false,
      referrerOptions: [],
      unboundReferrerValue: '',
      title: '',
      open: false,
      referrerOpen: false,
      passwordOpen: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        studentName: undefined,
        phone: undefined,
        studentStatus: undefined
      },
      form: {},
      referrerForm: {},
      passwordForm: { studentId: undefined, password: undefined },
      rules: {
        studentName: [{ required: true, message: '学生姓名不能为空', trigger: 'blur' }],
        phone: [{ required: true, message: '手机号不能为空', trigger: 'blur' }]
      },
      referrerRules: {},
      passwordRules: {
        password: [{ required: true, message: '新密码不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
    this.getReferrerOptions()
  },
  methods: {
    getList() {
      this.loading = true
      listStudent(this.queryParams).then(response => {
        this.studentList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    getReferrerOptions() {
      this.referrerLoading = true
      listReferrer({ pageNum: 1, pageSize: 1000 }).then(response => {
        this.referrerOptions = response.rows || []
      }).finally(() => {
        this.referrerLoading = false
      })
    },
    formatReferrerOption(referrer) {
      const phoneText = referrer.phone ? ` / ${referrer.phone}` : ''
      const statusText = referrer.status === '1' ? '（已停用）' : ''
      return `${referrer.referrerName || '-'}${phoneText} / ID: ${referrer.referrerId}${statusText}`
    },
    normalizeReferrerId(referrerId) {
      return referrerId === undefined || referrerId === this.unboundReferrerValue ? null : referrerId
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = {
        studentId: undefined,
        studentName: undefined,
        phone: undefined,
        idCard: undefined,
        examScore: undefined,
        district: undefined,
        graduateSchool: undefined,
        parentPhone: undefined,
        referrerId: undefined,
        studentStatus: '0',
        registerSource: undefined,
        remark: undefined
      }
      this.resetForm('form')
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.studentId)
      this.single = selection.length !== 1
    },
    handleUpdate(row) {
      this.reset()
      const studentId = row.studentId || this.ids
      getStudent(studentId).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改学生'
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          updateStudent(this.form).then(() => {
            this.$modal.msgSuccess('修改成功')
            this.open = false
            this.getList()
          })
        }
      })
    },
    handleReferrer(row) {
      this.resetReferrerForm()
      this.referrerForm = {
        studentId: row.studentId,
        studentName: row.studentName,
        referrerId: row.referrerId == null ? this.unboundReferrerValue : row.referrerId
      }
      this.referrerOpen = true
    },
    cancelReferrer() {
      this.referrerOpen = false
      this.resetReferrerForm()
    },
    resetReferrerForm() {
      this.referrerForm = {
        studentId: undefined,
        studentName: undefined,
        referrerId: this.unboundReferrerValue
      }
      this.resetForm('referrerForm')
    },
    submitReferrer() {
      this.$refs['referrerForm'].validate(valid => {
        if (valid) {
          const referrerId = this.normalizeReferrerId(this.referrerForm.referrerId)
          changeStudentReferrer(this.referrerForm.studentId, referrerId).then(() => {
            this.$modal.msgSuccess('修改成功')
            this.referrerOpen = false
            this.getList()
          })
        }
      })
    },
    handleResetPassword(row) {
      this.resetPasswordForm()
      this.passwordForm = { studentId: row.studentId, password: undefined }
      this.passwordOpen = true
    },
    cancelPassword() {
      this.passwordOpen = false
      this.resetPasswordForm()
    },
    resetPasswordForm() {
      this.resetForm('passwordForm')
      this.passwordForm = {
        studentId: undefined,
        password: undefined
      }
    },
    submitPassword() {
      this.$refs['passwordForm'].validate(valid => {
        if (valid) {
          resetStudentPassword(this.passwordForm.studentId, this.passwordForm.password).then(() => {
            this.$modal.msgSuccess('重置成功')
            this.passwordOpen = false
            this.resetPasswordForm()
          })
        }
      })
    },
    handleLoginStatus(row) {
      const nextStatus = row.loginStatus === '1' ? '0' : '1'
      const text = nextStatus === '1' ? '禁用' : '启用'
      this.$modal.confirm('确认' + text + '该学生登录吗？').then(() => {
        return changeStudentLoginStatus(row.studentId, nextStatus)
      }).then(() => {
        this.$modal.msgSuccess(text + '成功')
        this.getList()
      })
    },
    handleExport() {
      this.download('admission/student/export', {
        ...this.queryParams
      }, `student_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>

<style scoped>
.relation-name {
  line-height: 20px;
  color: #303133;
}

.relation-id {
  margin-top: 2px;
  line-height: 18px;
  color: #909399;
  font-size: 12px;
}
</style>
