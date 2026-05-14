<template>
  <div class="page-container">
    <div class="card-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="personId" label="人员ID" width="80" />
        <el-table-column prop="jobId" label="岗位ID" width="80" />
        <el-table-column prop="recommendReason" label="推荐理由" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="{ 0:'info',1:'success',2:'danger',3:'warning',4:'primary' }[row.status]">
              {{ { 0:'待处理',1:'已接受',2:'已拒绝',3:'已面试',4:'已录用' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="feedback" label="反馈" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="推荐时间" width="170" />
      </el-table>
      <div class="pagination-container">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" layout="total, prev, pager, next" @current-change="fetchData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRecommendList } from '@/api/business'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await getRecommendList({ pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}
</script>
