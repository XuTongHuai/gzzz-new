<template>
  <div class="admission-h5">
    <div class="h5-shell">
      <div class="h5-card">
        <div class="h5-success-mark"><i class="el-icon-check"></i></div>
        <h1 class="h5-title h5-center">报名提交成功</h1>
        <p class="h5-subtitle h5-center">招生老师将根据你提交的信息进行跟进，请保持电话畅通。</p>
        <div class="h5-actions">
          <el-button class="h5-primary" @click="$router.push('/h5/student/schools')">返回学校列表</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'H5StudentSuccess'
}
</script>
