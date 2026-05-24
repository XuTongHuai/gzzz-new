<template>
  <div class="student-shell">
    <div class="student-page">
      <StudentAppHeader title="绑定介绍人" subtitle="绑定流程将在后续任务完善" back />
      <section class="student-card">
        <EmptyState
          title="绑定介绍人页建设中"
          description="当前仅用于扫码或邀请码绑定路由占位。"
        />
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'
import EmptyState from '@/components/EmptyState'

export default {
  name: 'StudentBindReferrer',
  components: { StudentAppHeader, EmptyState }
}
</script>
