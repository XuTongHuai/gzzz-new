<template>
  <div class="student-shell">
    <div class="student-page">
      <StudentAppHeader title="找回密码" subtitle="重置密码流程将在后续任务完善" back />
      <section class="student-card">
        <EmptyState
          title="找回密码页建设中"
          description="当前仅用于忘记密码路由占位。"
        />
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import EmptyState from '@/components/EmptyState'

export default {
  name: 'StudentForgotPassword',
  components: { StudentAppHeader, EmptyState }
}
</script>
