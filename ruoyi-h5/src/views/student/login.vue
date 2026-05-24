<template>
  <div class="student-shell">
    <div class="student-page">
      <StudentAppHeader title="学生登录" subtitle="登录功能将在后续任务完善" />
      <section class="student-card">
        <EmptyState
          title="登录页建设中"
          description="当前仅用于路由与鉴权流程占位。"
          action-text="返回首页"
          @action="$router.push('/student/home')"
        />
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import EmptyState from '@/components/EmptyState'

export default {
  name: 'StudentLogin',
  components: { StudentAppHeader, EmptyState }
}
</script>
