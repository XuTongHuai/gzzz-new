<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="线索ID" prop="leadId">
        <el-input v-model="queryParams.leadId" placeholder="请输入线索ID" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="介绍人ID" prop="referrerId">
        <el-input v-model="queryParams.referrerId" placeholder="请输入介绍人ID" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="commissionStatus">
        <el-select v-model="queryParams.commissionStatus" placeholder="佣金状态" clearable>
          <el-option v-for="dict in dict.type.adm_commission_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['admission:commission:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="commissionList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="佣金ID" align="center" prop="commissionId" width="90" />
      <el-table-column label="线索ID" align="center" prop="leadId" width="90" />
      <el-table-column label="学生ID" align="center" prop="studentId" width="90" />
      <el-table-column label="介绍人ID" align="center" prop="referrerId" width="100" />
      <el-table-column label="学校ID" align="center" prop="schoolId" width="90" />
      <el-table-column label="佣金金额" align="center" prop="commissionAmount" width="110" />
      <el-table-column label="状态" align="center" prop="commissionStatus" width="90">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.adm_commission_status" :value="scope.row.commissionStatus" />
        </template>
      </el-table-column>
      <el-table-column label="生成时间" align="center" prop="generateTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.generateTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结算时间" align="center" prop="settleTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.settleTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180">
        <template slot-scope="scope">
          <el-button v-if="scope.row.commissionStatus === '0'" size="mini" type="text" icon="el-icon-check" @click="handleSettle(scope.row)" v-hasPermi="['admission:commission:edit']">标记已结算</el-button>
          <el-button v-if="scope.row.commissionStatus === '1' || scope.row.commissionStatus === '9'" size="mini" type="text" icon="el-icon-view" @click="handleView(scope.row)" v-hasPermi="['admission:commission:query']">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog title="佣金详情" :visible.sync="open" width="560px" append-to-body>
      <el-form :model="form" label-width="100px">
        <el-form-item label="佣金ID">
          <el-input v-model="form.commissionId" disabled />
        </el-form-item>
        <el-form-item label="线索ID">
          <el-input v-model="form.leadId" disabled />
        </el-form-item>
        <el-form-item label="学生ID">
          <el-input v-model="form.studentId" disabled />
        </el-form-item>
        <el-form-item label="介绍人ID">
          <el-input v-model="form.referrerId" disabled />
        </el-form-item>
        <el-form-item label="学校ID">
          <el-input v-model="form.schoolId" disabled />
        </el-form-item>
        <el-form-item label="佣金金额">
          <el-input v-model="form.commissionAmount" disabled />
        </el-form-item>
        <el-form-item label="状态">
          <dict-tag :options="dict.type.adm_commission_status" :value="form.commissionStatus" />
        </el-form-item>
        <el-form-item label="生成时间">
          <el-input :value="parseTime(form.generateTime)" disabled />
        </el-form-item>
        <el-form-item label="结算时间">
          <el-input :value="parseTime(form.settleTime)" disabled />
        </el-form-item>
        <el-form-item label="结算备注">
          <el-input v-model="form.settleRemark" type="textarea" disabled />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open = false">关 闭</el-button>
      </div>
    </el-dialog>

    <el-dialog title="标记已结算" :visible.sync="settleOpen" width="460px" append-to-body>
      <el-form ref="settleForm" :model="settleForm" label-width="100px">
        <el-form-item label="佣金ID">
          <el-input v-model="settleForm.commissionId" disabled />
        </el-form-item>
        <el-form-item label="结算备注" prop="settleRemark">
          <el-input v-model="settleForm.settleRemark" type="textarea" placeholder="请输入结算备注" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitSettle">确 定</el-button>
        <el-button @click="settleOpen = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCommission, getCommission, settleCommission } from '@/api/admission/commission'

export default {
  name: 'AdmissionCommission',
  dicts: ['adm_commission_status'],
  data() {
    return {
      loading: true,
      ids: [],
      showSearch: true,
      total: 0,
      commissionList: [],
      open: false,
      settleOpen: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        leadId: undefined,
        referrerId: undefined,
        commissionStatus: undefined
      },
      form: {},
      settleForm: {}
    }
  },
  created() {
    if (this.$route.query.leadId) {
      this.queryParams.leadId = this.$route.query.leadId
    }
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listCommission(this.queryParams).then(response => {
        this.commissionList = response.rows
        this.total = response.total
        this.loading = false
      })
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
      this.ids = selection.map(item => item.commissionId)
    },
    handleView(row) {
      getCommission(row.commissionId).then(response => {
        this.form = response.data
        this.open = true
      })
    },
    handleSettle(row) {
      this.settleForm = {
        commissionId: row.commissionId,
        settleRemark: undefined
      }
      this.settleOpen = true
    },
    submitSettle() {
      settleCommission(this.settleForm.commissionId, {
        settleRemark: this.settleForm.settleRemark
      }).then(() => {
        this.$modal.msgSuccess('结算成功')
        this.settleOpen = false
        this.getList()
      })
    },
    handleExport() {
      this.download('admission/commission/export', {
        ...this.queryParams
      }, `commission_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
