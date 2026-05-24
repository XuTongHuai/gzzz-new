<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page" v-loading="loading">
      <StudentAppHeader title="报名进度" subtitle="查看当前报名线索和跟进状态" />

      <section v-if="lead" class="student-card student-lead-card">
        <div class="student-lead-card__head">
          <div>
            <span>报名学校</span>
            <h2>{{ schoolName }}</h2>
          </div>
          <em>{{ statusText(lead.leadStatus || lead.status) }}</em>
        </div>
        <dl class="student-lead-fields">
          <div>
            <dt>申请时间</dt>
            <dd>{{ lead.applyTime || lead.createTime || '待确认' }}</dd>
          </div>
          <div>
            <dt>跟进说明</dt>
            <dd>{{ lead.followRemark || lead.remark || lead.followNote || '招生老师会尽快联系你，请保持电话畅通。' }}</dd>
          </div>
        </dl>
      </section>

      <section v-else-if="!loading" class="student-card">
        <EmptyState
          title="暂无报名进度"
          description="你还没有提交报名，可以先浏览学校并选择心仪学校报名。"
          action-text="浏览学校"
          @action="$router.push('/student/schools')"
        />
      </section>
    </div>
    <StudentBottomNav />
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import StudentBottomNav from '@/components/StudentBottomNav'
import EmptyState from '@/components/EmptyState'
import { getStudentLead } from '@/api/student'

export default {
  name: 'StudentLead',
  components: { StudentAppHeader, StudentBottomNav, EmptyState },
  data() {
    return {
      loading: false,
      lead: null
    }
  },
  computed: {
    schoolName() {
      return this.lead.schoolName || (this.lead.school && this.lead.school.schoolName) || '学校待确认'
    }
  },
  created() {
    this.loadLead()
  },
  methods: {
    loadLead() {
      this.loading = true
      getStudentLead().then(response => {
        this.lead = response.data || null
      }).finally(() => {
        this.loading = false
      })
    },
    statusText(status) {
      const map = {
        0: '待跟进',
        1: '跟进中',
        2: '已到校',
        3: '已录取',
        4: '已结算',
        9: '已失效'
      }
      return map[status] || '待确认'
    }
  }
}
</script>

<style scoped>
.student-lead-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.student-lead-card__head span {
  color: var(--student-text-muted);
  font-size: 13px;
}

.student-lead-card__head h2 {
  margin: 6px 0 0;
  color: var(--student-text);
  font-size: 19px;
  line-height: 1.35;
  font-weight: 800;
}

.student-lead-card__head em {
  flex: 0 0 auto;
  min-height: 28px;
  padding: 5px 10px;
  border-radius: var(--student-radius);
  background: #fff7ed;
  color: var(--student-accent-orange);
  font-size: 12px;
  font-style: normal;
  font-weight: 800;
}

.student-lead-fields {
  display: grid;
  gap: 10px;
  margin: 16px 0 0;
}

.student-lead-fields div {
  padding: 12px;
  border-radius: var(--student-radius);
  background: var(--student-surface-soft);
}

.student-lead-fields dt {
  color: var(--student-text-muted);
  font-size: 13px;
}

.student-lead-fields dd {
  margin: 6px 0 0;
  color: var(--student-text);
  font-size: 14px;
  line-height: 1.65;
}
</style>
