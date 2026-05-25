<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="学生ID" prop="studentId">
        <el-input v-model="queryParams.studentId" placeholder="请输入学生ID" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="学校ID" prop="schoolId">
        <el-input v-model="queryParams.schoolId" placeholder="请输入学校ID" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="leadStatus">
        <el-select v-model="queryParams.leadStatus" placeholder="线索状态" clearable>
          <el-option v-for="dict in dict.type.adm_lead_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['admission:lead:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="leadList">
      <el-table-column label="线索ID" align="center" prop="leadId" width="90" />
      <el-table-column label="学生" align="center" min-width="150" show-overflow-tooltip>
        <template slot-scope="scope">
          <div class="relation-name">{{ scope.row.studentName || '-' }}</div>
          <div class="relation-id">ID: {{ scope.row.studentId || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="介绍人" align="center" min-width="150" show-overflow-tooltip>
        <template slot-scope="scope">
          <div class="relation-name">{{ scope.row.referrerName || '-' }}</div>
          <div class="relation-id">ID: {{ scope.row.referrerId || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="报名学校" align="center" min-width="180" show-overflow-tooltip>
        <template slot-scope="scope">
          <div class="relation-name">{{ scope.row.schoolName || '-' }}</div>
          <div class="relation-id">ID: {{ scope.row.schoolId || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="leadStatus" width="90">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.adm_lead_status" :value="scope.row.leadStatus" />
        </template>
      </el-table-column>
      <el-table-column label="报名时间" align="center" prop="applyTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.applyTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="推送时间" align="center" prop="pushTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.pushTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="入学时间" align="center" prop="enrollTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.enrollTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="220">
        <template slot-scope="scope">
          <el-button v-if="scope.row.leadStatus === '1'" size="mini" type="text" icon="el-icon-position" @click="handlePush(scope.row)" v-hasPermi="['admission:lead:edit']">推送</el-button>
          <el-button v-if="scope.row.leadStatus === '1' || scope.row.leadStatus === '2'" size="mini" type="text" icon="el-icon-check" @click="handleEnroll(scope.row)" v-hasPermi="['admission:lead:edit']">入学</el-button>
          <el-button v-if="scope.row.leadStatus === '1' || scope.row.leadStatus === '2'" size="mini" type="text" icon="el-icon-close" @click="handleInvalid(scope.row)" v-hasPermi="['admission:lead:edit']">无效</el-button>
          <el-button v-if="scope.row.leadStatus === '3'" size="mini" type="text" icon="el-icon-money" @click="handleViewCommission(scope.row)" v-hasPermi="['admission:commission:list']">查看佣金</el-button>
          <el-button v-if="scope.row.leadStatus === '4' || scope.row.leadStatus === '9'" size="mini" type="text" icon="el-icon-view" @click="handleView(scope.row)" v-hasPermi="['admission:lead:query']">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog title="线索详情" :visible.sync="open" width="560px" append-to-body>
      <el-form :model="form" label-width="100px">
        <el-form-item label="线索ID">
          <el-input v-model="form.leadId" disabled />
        </el-form-item>
        <el-form-item label="学生">
          <el-input :value="formatRelated(form.studentName, form.studentId)" disabled />
        </el-form-item>
        <el-form-item label="介绍人">
          <el-input :value="formatRelated(form.referrerName, form.referrerId)" disabled />
        </el-form-item>
        <el-form-item label="报名学校">
          <el-input :value="formatRelated(form.schoolName, form.schoolId)" disabled />
        </el-form-item>
        <el-form-item label="状态">
          <dict-tag :options="dict.type.adm_lead_status" :value="form.leadStatus" />
        </el-form-item>
        <el-form-item label="报名时间">
          <el-input :value="parseTime(form.applyTime)" disabled />
        </el-form-item>
        <el-form-item label="推送时间">
          <el-input :value="parseTime(form.pushTime)" disabled />
        </el-form-item>
        <el-form-item label="入学时间">
          <el-input :value="parseTime(form.enrollTime)" disabled />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" disabled />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listLead, getLead, pushLead, enrollLead, invalidLead } from '@/api/admission/lead'

export default {
  name: 'AdmissionLead',
  dicts: ['adm_lead_status'],
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      leadList: [],
      open: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        studentId: undefined,
        schoolId: undefined,
        leadStatus: undefined
      },
      form: {}
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listLead(this.queryParams).then(response => {
        this.leadList = response.rows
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
    formatRelated(name, id) {
      if (name && id) {
        return `${name} / ID: ${id}`
      }
      if (name) {
        return name
      }
      return id ? `ID: ${id}` : '-'
    },
    handleView(row) {
      getLead(row.leadId).then(response => {
        this.form = response.data
        this.open = true
      })
    },
    handleViewCommission(row) {
      this.$router.push({ path: '/admission/commission', query: { leadId: row.leadId } })
    },
    handlePush(row) {
      this.$modal.confirm('是否确认将线索编号为"' + row.leadId + '"的数据项标记为已推送？').then(function() {
        return pushLead(row.leadId)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('推送成功')
      }).catch(() => {})
    },
    handleEnroll(row) {
      this.$modal.confirm('是否确认将线索编号为"' + row.leadId + '"的数据项标记为已入学？').then(function() {
        return enrollLead(row.leadId)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('入学确认成功')
      }).catch(() => {})
    },
    handleInvalid(row) {
      this.$modal.confirm('是否确认将线索编号为"' + row.leadId + '"的数据项标记为无效？').then(function() {
        return invalidLead(row.leadId)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('已标记无效')
      }).catch(() => {})
    },
    handleExport() {
      this.download('admission/lead/export', {
        ...this.queryParams
      }, `lead_${new Date().getTime()}.xlsx`)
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
