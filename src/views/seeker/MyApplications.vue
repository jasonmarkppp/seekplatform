<template>
  <div class="my-applications">
    <el-card>
      <template #header><span>我的投递记录</span></template>
      <el-table :data="applicationList" stripe v-loading="loading">
        <el-table-column label="岗位名称" width="180">
          <template #default="{ row }">{{ row.job?.jobName || '-' }}</template>
        </el-table-column>
        <el-table-column label="企业" width="150">
          <template #default="{ row }">{{ row.job?.companyName || '-' }}</template>
        </el-table-column>
        <el-table-column label="薪资范围" width="140">
          <template #default="{ row }">{{ row.job?.salaryMin }}-{{ row.job?.salaryMax }}元</template>
        </el-table-column>
        <el-table-column label="工作城市" width="100">
          <template #default="{ row }">{{ row.job?.workCity || '-' }}</template>
        </el-table-column>
        <el-table-column label="投递时间" width="160">
          <template #default="{ row }">{{ row.application?.applyTime }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.application?.status)">{{ getStatusText(row.application?.status) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-if="total > pageSize" style="margin-top: 16px; justify-content: center;"
        :current-page="pageNum" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="handlePageChange" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyApplications } from '@/api/seeker'

const loading = ref(false)
const applicationList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const statusMap = { 0: '待查看', 1: '已查看', 2: '邀请面试', 3: '不合适', 4: '已录用' }
const typeMap = { 0: 'info', 1: '', 2: 'warning', 3: 'danger', 4: 'success' }
function getStatusText(s) { return statusMap[s] || '未知' }
function getStatusType(s) { return typeMap[s] || '' }

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await getMyApplications({ pageNum: pageNum.value, pageSize: pageSize.value })
    applicationList.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function handlePageChange(val) { pageNum.value = val; fetchData() }
</script>
