<template>
  <div class="page-container">
    <div class="card-container">
      <div style="margin-bottom: 16px;">
        <el-button type="primary" @click="dialogVisible = true">
          <el-icon><Plus /></el-icon>新增就业记录
        </el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="personId" label="人员ID" width="80" />
        <el-table-column prop="companyName" label="就业单位" min-width="150" />
        <el-table-column prop="position" label="岗位" width="120" />
        <el-table-column prop="salary" label="薪资" width="100" />
        <el-table-column prop="entryDate" label="入职时间" width="120" />
        <el-table-column prop="contractPeriod" label="合同期限" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="记录时间" width="170" />
      </el-table>
      <div class="pagination-container">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" layout="total, prev, pager, next" @current-change="fetchData" />
      </div>
    </div>

    <!-- 新增对话框 -->
    <el-dialog v-model="dialogVisible" title="新增就业记录" width="550px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="人员ID">
          <el-input v-model.number="form.personId" placeholder="请输入人员ID" />
        </el-form-item>
        <el-form-item label="就业单位">
          <el-input v-model="form.companyName" placeholder="请输入就业单位" />
        </el-form-item>
        <el-form-item label="岗位名称">
          <el-input v-model="form.position" placeholder="请输入岗位名称" />
        </el-form-item>
        <el-form-item label="薪资水平">
          <el-input v-model="form.salary" placeholder="如：8000" />
        </el-form-item>
        <el-form-item label="入职时间">
          <el-date-picker v-model="form.entryDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="合同期限">
          <el-input v-model="form.contractPeriod" placeholder="如：3年" />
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
import { getEmploymentRecords, addEmploymentRecord } from '@/api/business'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)

const form = reactive({
  personId: '', companyName: '', position: '', salary: '', entryDate: '', contractPeriod: ''
})

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await getEmploymentRecords({ pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function handleAdd() {
  await addEmploymentRecord(form)
  ElMessage.success('新增成功')
  dialogVisible.value = false
  Object.keys(form).forEach(k => form[k] = '')
  fetchData()
}
</script>
