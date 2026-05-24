<template>
  <div class="student-shell has-bottom-nav">
    <div class="student-page">
      <StudentAppHeader title="收藏" subtitle="收藏列表将在后续任务完善" />
      <section class="student-card">
        <EmptyState
          title="收藏页建设中"
          description="当前仅用于收藏路由与底部导航占位。"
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
  name: 'StudentFavorites',
  components: { StudentAppHeader, StudentBottomNav, EmptyState }
}
</script>
