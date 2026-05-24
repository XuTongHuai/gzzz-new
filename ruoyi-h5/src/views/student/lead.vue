<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page">
      <StudentAppHeader title="报名进度" subtitle="报名线索将在后续任务完善" back />
      <section class="student-card">
        <EmptyState
          title="报名进度建设中"
          description="当前仅用于报名线索路由占位。"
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

export default {
  name: 'StudentLead',
  components: { StudentAppHeader, StudentBottomNav, EmptyState }
}
</script>
