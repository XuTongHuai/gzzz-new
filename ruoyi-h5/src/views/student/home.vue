<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page">
      <StudentAppHeader title="招生服务" subtitle="首页内容将在后续任务完善" />
      <section class="student-card">
        <EmptyState
          title="首页建设中"
          description="当前仅用于学生端默认入口占位。"
          action-text="查看学校"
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

export default {
  name: 'StudentHome',
  components: { StudentAppHeader, StudentBottomNav, EmptyState }
}
</script>
