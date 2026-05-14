<template>
  <div class="interviews">
    <el-card>
      <template #header><span>面试邀约</span></template>
      <el-table :data="interviewList" stripe v-loading="loading">
        <el-table-column prop="contactPerson" label="面试联系人" width="120" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="interviewTime" label="面试时间" width="160" />
        <el-table-column prop="interviewAddress" label="面试地点" width="200" />
        <el-table-column label="面试方式" width="100">
          <template #default="{ row }">{{ row.interviewType === 1 ? '线下' : '线上' }}</template>
        </el-table-column>
        <el-table-column label="我的状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.personStatus === 0 ? 'warning' : row.personStatus === 1 ? 'success' : 'danger'">
              {{ row.personStatus === 0 ? '待确认' : row.personStatus === 1 ? '已接受' : '已拒绝' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="row.personStatus === 0">
              <el-button size="small" type="success" @click="respond(row.id, 1)">接受</el-button>
              <el-button size="small" type="danger" @click="respond(row.id, 2)">拒绝</el-button>
            </template>
            <span v-else style="color: #999; font-size: 12px;">已处理</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyInterviews, respondInterview } from '@/api/seeker'

const loading = ref(false)
const interviewList = ref([])

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await getMyInterviews()
    interviewList.value = res.data || []
  } finally { loading.value = false }
}

async function respond(id, status) {
  await respondInterview(id, { personStatus: status })
  ElMessage.success(status === 1 ? '已接受面试邀约' : '已拒绝')
  fetchData()
}
</script>
