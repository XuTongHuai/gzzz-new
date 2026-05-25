<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="学校ID" prop="schoolId">
        <el-input v-model="queryParams.schoolId" placeholder="请输入学校ID" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="专业名称" prop="majorName">
        <el-input v-model="queryParams.majorName" placeholder="请输入专业名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="专业状态" clearable>
          <el-option v-for="dict in dict.type.adm_school_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['admission:major:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['admission:major:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['admission:major:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['admission:major:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="majorList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="专业ID" align="center" prop="majorId" width="90" />
      <el-table-column label="所属学校" align="center" min-width="180" show-overflow-tooltip>
        <template slot-scope="scope">
          <div class="relation-name">{{ scope.row.schoolName || '-' }}</div>
          <div class="relation-id">ID: {{ scope.row.schoolId || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="专业名称" align="center" prop="majorName" min-width="150" show-overflow-tooltip />
      <el-table-column label="方向" align="center" prop="majorDirection" min-width="120" show-overflow-tooltip />
      <el-table-column label="热门" align="center" prop="hotFlag" width="90">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.adm_hot_flag" :value="scope.row.hotFlag" />
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="orderNum" width="80" />
      <el-table-column label="状态" align="center" prop="status" width="90">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.adm_school_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['admission:major:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['admission:major:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="620px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="所属学校" prop="schoolId">
          <el-select
            v-model="form.schoolId"
            placeholder="请选择学校"
            filterable
            clearable
            :loading="schoolLoading"
            style="width: 100%"
          >
            <el-option
              v-for="school in schoolOptions"
              :key="school.schoolId"
              :label="formatSchoolOption(school)"
              :value="school.schoolId"
              :disabled="school.status === '1'"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="form.majorName" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="方向" prop="majorDirection">
          <el-input v-model="form.majorDirection" placeholder="请输入专业方向" />
        </el-form-item>
        <el-form-item label="简介" prop="intro">
          <el-input v-model="form.intro" type="textarea" placeholder="请输入简介" />
        </el-form-item>
        <el-form-item label="热门" prop="hotFlag">
          <el-radio-group v-model="form.hotFlag">
            <el-radio v-for="dict in dict.type.adm_hot_flag" :key="dict.value" :label="dict.value">{{ dict.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序" prop="orderNum">
          <el-input-number v-model="form.orderNum" controls-position="right" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio v-for="dict in dict.type.adm_school_status" :key="dict.value" :label="dict.value">{{ dict.label }}</el-radio>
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
  </div>
</template>

<script>
import { listMajor, getMajor, delMajor, addMajor, updateMajor } from '@/api/admission/major'
import { listSchool } from '@/api/admission/school'

export default {
  name: 'AdmissionMajor',
  dicts: ['adm_school_status', 'adm_hot_flag'],
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      majorList: [],
      schoolLoading: false,
      schoolOptions: [],
      title: '',
      open: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        schoolId: undefined,
        majorName: undefined,
        status: undefined
      },
      form: {},
      rules: {
        schoolId: [{ required: true, message: '请选择学校', trigger: 'change' }],
        majorName: [{ required: true, message: '专业名称不能为空', trigger: 'blur' }],
        status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
      }
    }
  },
  created() {
    this.getList()
    this.getSchoolOptions()
  },
  methods: {
    getList() {
      this.loading = true
      listMajor(this.queryParams).then(response => {
        this.majorList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    getSchoolOptions() {
      this.schoolLoading = true
      listSchool({ pageNum: 1, pageSize: 1000 }).then(response => {
        this.schoolOptions = response.rows || []
      }).finally(() => {
        this.schoolLoading = false
      })
    },
    formatSchoolOption(school) {
      const statusText = school.status === '1' ? '（已停用）' : ''
      return `${school.schoolName || '-'} / ID: ${school.schoolId}${statusText}`
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = {
        majorId: undefined,
        schoolId: undefined,
        majorName: undefined,
        majorDirection: undefined,
        intro: undefined,
        hotFlag: '0',
        orderNum: 0,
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
      this.ids = selection.map(item => item.majorId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '添加专业'
    },
    handleUpdate(row) {
      this.reset()
      const majorId = row.majorId || this.ids
      getMajor(majorId).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改专业'
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.majorId !== undefined) {
            updateMajor(this.form).then(() => {
              this.$modal.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addMajor(this.form).then(() => {
              this.$modal.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    handleDelete(row) {
      const majorIds = row.majorId || this.ids
      this.$modal.confirm('是否确认删除专业编号为"' + majorIds + '"的数据项？').then(function() {
        return delMajor(majorIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('admission/major/export', {
        ...this.queryParams
      }, `major_${new Date().getTime()}.xlsx`)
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
