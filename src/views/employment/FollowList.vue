<template>
  <div class="page-container">
    <div class="card-container">
      <div style="margin-bottom: 16px;">
        <el-button type="primary" @click="dialogVisible = true">
          <el-icon><Plus /></el-icon>新增跟踪记录
        </el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="personId" label="人员ID" width="80" />
        <el-table-column prop="followType" label="跟踪类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ { 1: '就业指导', 2: '回访', 3: '帮扶措施' }[row.followType] || '未知' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="跟踪内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="followDate" label="跟踪日期" width="120" />
        <el-table-column prop="nextFollowDate" label="下次跟踪" width="120" />
        <el-table-column prop="result" label="跟踪结果" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="记录时间" width="170" />
      </el-table>
      <div class="pagination-container">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" layout="total, prev, pager, next" @current-change="fetchData" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="新增跟踪记录" width="550px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="人员ID">
          <el-input v-model.number="form.personId" placeholder="请输入人员ID" />
        </el-form-item>
        <el-form-item label="跟踪类型">
          <el-select v-model="form.followType" style="width:100%">
            <el-option label="就业指导" :value="1" />
            <el-option label="回访" :value="2" />
            <el-option label="帮扶措施" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="跟踪内容">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="跟踪日期">
          <el-date-picker v-model="form.followDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="下次跟踪">
          <el-date-picker v-model="form.nextFollowDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="跟踪结果">
          <el-input v-model="form.result" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getFollowRecords, addFollowRecord } from '@/api/business'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)

const form = reactive({
  personId: '', followType: 1, content: '', followDate: '', nextFollowDate: '', result: ''
})

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await getFollowRecords({ pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function handleAdd() {
  await addFollowRecord(form)
  ElMessage.success('新增成功')
  dialogVisible.value = false
  fetchData()
}
</script>
