<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="介绍人" prop="referrerName">
        <el-input v-model="queryParams.referrerName" placeholder="请输入介绍人姓名" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="queryParams.phone" placeholder="请输入手机号" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="介绍人状态" clearable>
          <el-option v-for="dict in dict.type.adm_referrer_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['admission:referrer:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['admission:referrer:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['admission:referrer:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['admission:referrer:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="referrerList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="介绍人ID" align="center" prop="referrerId" width="100" />
      <el-table-column label="介绍人" align="center" prop="referrerName" min-width="120" />
      <el-table-column label="手机号" align="center" prop="phone" width="130" />
      <el-table-column label="推广码" align="center" prop="promoCode" width="120" />
      <el-table-column label="状态" align="center" prop="status" width="90">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.adm_referrer_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="230">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['admission:referrer:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-lock" @click="handleResetPassword(scope.row)" v-hasPermi="['admission:referrer:edit']">重置密码</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['admission:referrer:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="520px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="介绍人" prop="referrerName">
          <el-input v-model="form.referrerName" placeholder="请输入介绍人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="推广码" prop="promoCode">
          <el-input
            v-model="form.promoCode"
            :placeholder="form.referrerId ? '系统自动生成，不可修改' : '保存后自动生成'"
            disabled
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio v-for="dict in dict.type.adm_referrer_status" :key="dict.value" :label="dict.value">{{ dict.label }}</el-radio>
          </el-radio-group>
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

    <el-dialog title="重置介绍人密码" :visible.sync="passwordOpen" width="420px" append-to-body @close="resetPasswordForm">
      <el-form ref="passwordForm" :model="passwordForm" :rules="passwordRules" label-width="90px">
        <el-form-item label="介绍人">
          <el-input v-model="passwordForm.referrerName" disabled />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="passwordForm.phone" disabled />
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
import { listReferrer, getReferrer, delReferrer, addReferrer, updateReferrer, resetReferrerPassword } from '@/api/admission/referrer'

export default {
  name: 'AdmissionReferrer',
  dicts: ['adm_referrer_status'],
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      referrerList: [],
      title: '',
      open: false,
      passwordOpen: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        referrerName: undefined,
        phone: undefined,
        status: undefined
      },
      form: {},
      passwordForm: {},
      rules: {
        referrerName: [{ required: true, message: '介绍人姓名不能为空', trigger: 'blur' }],
        phone: [{ required: true, message: '手机号不能为空', trigger: 'blur' }],
        status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
      },
      passwordRules: {
        password: [{ required: true, message: '新密码不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listReferrer(this.queryParams).then(response => {
        this.referrerList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = {
        referrerId: undefined,
        referrerName: undefined,
        phone: undefined,
        promoCode: undefined,
        status: '0',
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
      this.ids = selection.map(item => item.referrerId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '添加介绍人'
    },
    handleUpdate(row) {
      this.reset()
      const referrerId = row.referrerId || this.ids
      getReferrer(referrerId).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改介绍人'
      })
    },
    handleResetPassword(row) {
      this.resetPasswordForm()
      this.passwordForm = {
        referrerId: row.referrerId,
        referrerName: row.referrerName,
        phone: row.phone,
        password: undefined
      }
      this.passwordOpen = true
    },
    cancelPassword() {
      this.passwordOpen = false
      this.resetPasswordForm()
    },
    resetPasswordForm() {
      this.resetForm('passwordForm')
      this.passwordForm = {
        referrerId: undefined,
        referrerName: undefined,
        phone: undefined,
        password: undefined
      }
    },
    submitPassword() {
      this.$refs['passwordForm'].validate(valid => {
        if (valid) {
          resetReferrerPassword(this.passwordForm.referrerId, this.passwordForm.password).then(() => {
            this.$modal.msgSuccess('重置成功')
            this.passwordOpen = false
            this.resetPasswordForm()
          })
        }
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          const data = { ...this.form }
          delete data.promoCode
          if (data.referrerId !== undefined) {
            updateReferrer(data).then(() => {
              this.$modal.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addReferrer(data).then(() => {
              this.$modal.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    handleDelete(row) {
      const referrerIds = row.referrerId || this.ids
      this.$modal.confirm('是否确认删除介绍人编号为"' + referrerIds + '"的数据项？').then(function() {
        return delReferrer(referrerIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('admission/referrer/export', {
        ...this.queryParams
      }, `referrer_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
