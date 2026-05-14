<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>发布中的岗位</template>
          <div class="stat-num">{{ stats.activeJobs }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>收到的简历</template>
          <div class="stat-num">{{ stats.totalApplications }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>待处理简历</template>
          <div class="stat-num pending">{{ stats.pendingApplications }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>快捷操作</template>
      <el-space>
        <el-button type="primary" @click="$router.push('/company/jobs')">发布新岗位</el-button>
        <el-button @click="$router.push('/company/applications')">查看简历</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCompanyJobs, getJobApplications } from '@/api/company'

const stats = ref({ activeJobs: 0, totalApplications: 0, pendingApplications: 0 })

onMounted(async () => {
  try {
    const jobRes = await getCompanyJobs({ pageSize: 100 })
    const jobs = jobRes.data.records || []
    stats.value.activeJobs = jobs.filter(j => j.status === 1).length
  } catch (e) { /* ignore */ }
})
</script>

<style scoped>
.stat-num { font-size: 36px; font-weight: bold; color: #409eff; text-align: center; padding: 20px 0; }
.stat-num.pending { color: #e6a23c; }
</style>
