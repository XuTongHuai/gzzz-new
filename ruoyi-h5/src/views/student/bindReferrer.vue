<template>
  <div class="student-shell">
    <div class="student-page">
      <StudentAppHeader title="绑定推荐人" subtitle="确认招生服务推荐关系" back />

      <section class="student-card">
        <el-form class="student-auth-form" label-position="top">
          <el-form-item label="推广码/推荐码">
            <div class="student-code-row">
              <el-input v-model.trim="promoCode" placeholder="请输入推广码" />
              <el-button :loading="queryLoading" @click="queryReferrer">查询</el-button>
            </div>
          </el-form-item>
        </el-form>

        <div v-if="referrer" class="student-referrer-panel">
          <div>
            <span>推荐人</span>
            <strong>{{ referrer.referrerName || referrer.name || '已查询到推荐人' }}</strong>
          </div>
          <div>
            <span>推广码</span>
            <strong>{{ promoCode }}</strong>
          </div>
        </div>

        <p class="student-bind-tip">
          确认绑定该推荐人后，后续报名成功产生的佣金归属将按该推荐人记录；学生端绑定后不可自行修改。
        </p>

        <el-button class="student-primary-button" :loading="binding" @click="confirmBind">
          确认绑定
        </el-button>
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import { bindStudentReferrer, getPromoReferrer } from '@/api/student'
import { setStudentInfo } from '@/utils/auth'

export default {
  name: 'StudentBindReferrer',
  components: { StudentAppHeader },
  data() {
    return {
      promoCode: '',
      referrer: null,
      queryLoading: false,
      binding: false
    }
  },
  created() {
    this.promoCode = this.$route.query.code || ''
    if (this.promoCode) {
      this.queryReferrer()
    }
  },
  methods: {
    queryReferrer() {
      if (!this.promoCode) {
        this.$message.warning('请输入推广码')
        return
      }

      this.queryLoading = true
      getPromoReferrer(this.promoCode).then(response => {
        this.referrer = response.data || null
      }).finally(() => {
        this.queryLoading = false
      })
    },
    confirmBind() {
      if (!this.promoCode) {
        this.$message.warning('请输入推广码')
        return
      }

      this.binding = true
      bindStudentReferrer({ promoCode: this.promoCode }).then(response => {
        setStudentInfo(response.data || null)
        this.$message.success('推荐人绑定成功')
        this.goNext()
      }).catch(error => {
        const message = (error && error.message) || ''
        if (message.indexOf('已绑定') !== -1 || message.indexOf('已经绑定') !== -1 || message.indexOf('不能修改') !== -1) {
          this.$message.warning(message || '推荐人已绑定，学生端不可自行修改')
          this.$router.replace('/student/home')
          return
        }
        throw error
      }).finally(() => {
        this.binding = false
      })
    },
    goNext() {
      this.$router.replace(this.$route.query.redirect || '/student/home')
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

.student-code-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 76px;
  gap: 8px;

  .el-button {
    min-height: 44px;
    padding: 0 8px;
    border-color: var(--student-primary);
    border-radius: var(--student-radius);
    color: var(--student-primary);
    font-size: 14px;
    font-weight: 700;
  }
}

.student-referrer-panel {
  display: grid;
  gap: 10px;
  margin-top: 4px;
  padding: 14px;
  border: 1px solid rgba(56, 189, 248, 0.3);
  border-radius: var(--student-radius);
  background: var(--student-surface-soft);

  div {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    min-width: 0;
  }

  span {
    flex: 0 0 auto;
    color: var(--student-text-muted);
    font-size: 13px;
  }

  strong {
    min-width: 0;
    overflow-wrap: anywhere;
    color: var(--student-text);
    font-size: 15px;
    text-align: right;
  }
}

.student-bind-tip {
  margin: 14px 0 0;
  color: var(--student-text-muted);
  font-size: 13px;
  line-height: 1.7;
}
</style>
