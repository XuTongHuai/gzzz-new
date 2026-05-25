<template>
  <div class="student-shell">
    <div class="student-page">
      <StudentAppHeader title="报名成功" subtitle="招生老师会根据报名信息跟进联系" back />

      <section class="student-card student-success-card">
        <div class="student-success-card__mark">
          <i class="el-icon-check"></i>
        </div>
        <h2>报名提交成功</h2>
        <p>请保持电话畅通，也可以随时查看报名进度。</p>

        <div class="student-success-actions">
          <el-button class="student-primary-button" @click="$router.push('/student/lead')">
            查看报名进度
          </el-button>
          <el-button class="student-secondary-button" @click="$router.push('/student/schools')">
            继续看学校
          </el-button>
          <el-button class="student-secondary-button" @click="$router.push('/student/home')">
            返回首页
          </el-button>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import StudentAppHeader from '@/components/StudentAppHeader'

export default {
  name: 'H5StudentSuccess',
  components: { StudentAppHeader }
}
</script>

<style scoped>
.student-success-card {
  text-align: center;
}

.student-success-card__mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 58px;
  height: 58px;
  border-radius: 50%;
  background: #ecfdf5;
  color: #059669;
  font-size: 30px;
}

.student-success-card h2 {
  margin: 16px 0 0;
  color: var(--student-text);
  font-size: 21px;
  line-height: 1.35;
  font-weight: 800;
}

.student-success-card p {
  margin: 10px auto 0;
  max-width: 280px;
  color: var(--student-text-muted);
  font-size: 14px;
  line-height: 1.7;
}

.student-success-actions {
  display: grid;
  gap: 10px;
  margin-top: 18px;
}

.student-success-actions .student-primary-button,
.student-success-actions .student-secondary-button {
  margin-top: 0;
}

.student-secondary-button {
  min-height: 44px;
  border-radius: var(--student-radius);
  font-weight: 700;
}
</style>
