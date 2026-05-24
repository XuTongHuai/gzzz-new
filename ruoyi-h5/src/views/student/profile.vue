<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page">
      <StudentAppHeader title="我的" subtitle="个人中心将在后续任务完善" />
      <section class="student-card">
        <EmptyState
          title="个人中心建设中"
          description="当前仅用于学生登录态路由占位。"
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
  name: 'StudentProfile',
  components: { StudentAppHeader, StudentBottomNav, EmptyState }
}
</script>
