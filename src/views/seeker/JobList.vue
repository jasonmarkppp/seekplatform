<template>
  <div class="job-list">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item>
          <el-input v-model="searchForm.keyword" placeholder="搜索职位关键词" clearable style="width: 240px;" @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="searchForm.city" placeholder="工作城市" clearable style="width: 140px;" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="searchForm.education" placeholder="学历要求" clearable style="width: 120px;">
            <el-option label="不限" value="" />
            <el-option label="大专" value="大专" />
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 岗位列表 -->
    <div class="job-cards">
      <el-card v-for="item in jobList" :key="item.job.id" class="job-card" shadow="hover" @click="viewDetail(item.job.id)">
        <div class="job-header">
          <h3>{{ item.job.jobName }}</h3>
          <span class="salary">{{ item.job.salaryMin }}-{{ item.job.salaryMax }}元/月</span>
        </div>
        <div class="job-info">
          <el-tag size="small">{{ item.companyName || item.job.companyName }}</el-tag>
          <el-tag size="small" type="info">{{ item.job.workCity }}</el-tag>
          <el-tag size="small" type="warning">{{ item.job.educationReq || '不限学历' }}</el-tag>
          <el-tag size="small" type="success">{{ item.job.experienceReq || '经验不限' }}</el-tag>
        </div>
        <div class="job-desc">{{ item.job.jobDescription?.slice(0, 80) }}...</div>
        <div class="job-footer">
          <span class="company-info">{{ item.companyScale }} · {{ item.companyNature }}</span>
          <span class="date">{{ item.job.publishDate }}</span>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <el-pagination v-if="total > pageSize"
      style="margin-top: 20px; justify-content: center;"
      :current-page="pageNum" :page-size="pageSize" :total="total"
      layout="prev, pager, next"
      @current-change="handlePageChange"
    />

    <!-- 岗位详情弹窗 -->
    <el-dialog v-model="detailVisible" title="岗位详情" width="650px">
      <div v-if="currentJob">
        <h2 style="margin-bottom: 16px;">{{ currentJob.job?.jobName }}</h2>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="企业">{{ currentJob.company?.companyName || currentJob.job?.companyName }}</el-descriptions-item>
          <el-descriptions-item label="薪资">{{ currentJob.job?.salaryMin }}-{{ currentJob.job?.salaryMax }}元/月</el-descriptions-item>
          <el-descriptions-item label="城市">{{ currentJob.job?.workCity }}</el-descriptions-item>
          <el-descriptions-item label="学历">{{ currentJob.job?.educationReq }}</el-descriptions-item>
          <el-descriptions-item label="经验">{{ currentJob.job?.experienceReq }}</el-descriptions-item>
          <el-descriptions-item label="招聘人数">{{ currentJob.job?.recruitNum }}人</el-descriptions-item>
          <el-descriptions-item label="岗位描述" :span="2">{{ currentJob.job?.jobDescription }}</el-descriptions-item>
          <el-descriptions-item label="任职要求" :span="2">{{ currentJob.job?.requirements }}</el-descriptions-item>
        </el-descriptions>
        <div v-if="currentJob.company" style="margin-top: 16px;">
          <h4>企业简介</h4>
          <p>{{ currentJob.company?.description }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleApply">投递简历</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getJobList, getJobDetail, applyJob } from '@/api/seeker'

const loading = ref(false)
const jobList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const currentJob = ref(null)

const searchForm = reactive({ keyword: '', city: '', education: '' })

onMounted(() => fetchJobs())

async function fetchJobs() {
  loading.value = true
  try {
    const res = await getJobList({ pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm })
    jobList.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function search() { pageNum.value = 1; fetchJobs() }
function handlePageChange(val) { pageNum.value = val; fetchJobs() }

async function viewDetail(id) {
  const res = await getJobDetail(id)
  currentJob.value = res.data
  detailVisible.value = true
}

async function handleApply() {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await applyJob({ jobId: currentJob.value.job.id })
    ElMessage.success('投递成功！')
    detailVisible.value = false
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '投递失败')
  }
}
</script>

<style scoped lang="scss">
.search-card { margin-bottom: 20px; }
.job-cards { display: flex; flex-direction: column; gap: 12px; }
.job-card {
  cursor: pointer; transition: transform 0.2s;
  &:hover { transform: translateY(-2px); }
  .job-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;
    h3 { font-size: 18px; color: #333; }
    .salary { font-size: 16px; color: #f56c6c; font-weight: bold; }
  }
  .job-info { display: flex; gap: 8px; margin-bottom: 8px; }
  .job-desc { color: #666; font-size: 13px; line-height: 1.6; margin-bottom: 8px; }
  .job-footer { display: flex; justify-content: space-between; color: #999; font-size: 12px; }
}
</style>
