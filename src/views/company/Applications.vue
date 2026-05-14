<template>
  <div class="applications">
    <el-card>
      <template #header>
        <span>收到的简历 <span v-if="jobName" style="color:#409eff;">- {{ jobName }}</span></span>
      </template>

      <!-- 如果没有指定岗位，先选择岗位 -->
      <div v-if="!jobId" style="margin-bottom: 16px;">
        <el-select v-model="selectedJobId" placeholder="请选择岗位" @change="fetchApplications" style="width: 300px;">
          <el-option v-for="job in jobOptions" :key="job.id" :label="job.jobName" :value="job.id" />
        </el-select>
      </div>

      <el-table :data="applicationList" stripe v-loading="loading">
        <el-table-column label="求职者" width="120">
          <template #default="{ row }">{{ row.person?.name || '未知' }}</template>
        </el-table-column>
        <el-table-column label="学历" width="80">
          <template #default="{ row }">{{ row.person?.highestEducation || '-' }}</template>
        </el-table-column>
        <el-table-column label="专业" width="120">
          <template #default="{ row }">{{ row.person?.major || '-' }}</template>
        </el-table-column>
        <el-table-column label="联系电话" width="130">
          <template #default="{ row }">{{ row.person?.phone || '-' }}</template>
        </el-table-column>
        <el-table-column label="投递时间" width="160">
          <template #default="{ row }">{{ row.application?.applyTime }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.application?.status)">{{ statusText(row.application?.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetail(row.person)">查看简历</el-button>
            <el-button size="small" type="success" v-if="row.application?.status === 0" @click="handle(row.application.id, 2)">邀请面试</el-button>
            <el-button size="small" type="danger" v-if="row.application?.status === 0" @click="handle(row.application.id, 3)">不合适</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 简历详情弹窗 -->
    <el-dialog v-model="resumeVisible" title="求职者简历" width="600px">
      <el-descriptions :column="2" border v-if="currentPerson">
        <el-descriptions-item label="姓名">{{ currentPerson.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ currentPerson.sex === 1 ? '男' : '女' }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentPerson.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentPerson.email }}</el-descriptions-item>
        <el-descriptions-item label="学历">{{ currentPerson.highestEducation }}</el-descriptions-item>
        <el-descriptions-item label="毕业院校">{{ currentPerson.graduateSchool }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ currentPerson.major }}</el-descriptions-item>
        <el-descriptions-item label="期望岗位">{{ currentPerson.expectedPosition }}</el-descriptions-item>
        <el-descriptions-item label="期望薪资">{{ currentPerson.expectedSalary }}</el-descriptions-item>
        <el-descriptions-item label="期望城市">{{ currentPerson.expectedCity }}</el-descriptions-item>
        <el-descriptions-item label="专业技能" :span="2">{{ currentPerson.skills }}</el-descriptions-item>
        <el-descriptions-item label="证书资质" :span="2">{{ currentPerson.certificates }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCompanyJobs, getJobApplications, handleApplication } from '@/api/company'

const route = useRoute()
const loading = ref(false)
const jobId = ref(route.query.jobId || '')
const jobName = ref(route.query.jobName || '')
const selectedJobId = ref(jobId.value)
const jobOptions = ref([])
const applicationList = ref([])
const resumeVisible = ref(false)
const currentPerson = ref(null)

const statusMap = { 0: '待查看', 1: '已查看', 2: '邀请面试', 3: '不合适', 4: '已录用' }
const statusTagMap = { 0: 'info', 1: '', 2: 'warning', 3: 'danger', 4: 'success' }
function statusText(s) { return statusMap[s] || '未知' }
function statusTagType(s) { return statusTagMap[s] || '' }

onMounted(async () => {
  // 加载岗位列表
  const res = await getCompanyJobs({ pageSize: 100 })
  jobOptions.value = res.data.records || []
  if (jobId.value) fetchApplications()
})

async function fetchApplications() {
  const id = selectedJobId.value || jobId.value
  if (!id) return
  loading.value = true
  try {
    const res = await getJobApplications(id, { pageSize: 50 })
    applicationList.value = res.data.records || []
  } finally { loading.value = false }
}

function viewDetail(person) {
  currentPerson.value = person
  resumeVisible.value = true
}

async function handle(id, status) {
  await handleApplication(id, { status })
  ElMessage.success('操作成功')
  fetchApplications()
}
</script>
