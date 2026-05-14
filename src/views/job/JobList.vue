<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="岗位名称">
          <el-input v-model="queryParams.jobName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="企业名称">
          <el-input v-model="queryParams.companyName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" clearable placeholder="请选择">
            <el-option label="招聘中" :value="1" />
            <el-option label="已截止" :value="2" />
            <el-option label="已招满" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="card-container">
      <div style="margin-bottom: 16px;">
        <el-button type="primary" @click="openDialog()">
          <el-icon><Plus /></el-icon>发布岗位
        </el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="companyName" label="企业名称" min-width="150" />
        <el-table-column prop="jobName" label="岗位名称" width="130" />
        <el-table-column prop="recruitNum" label="招聘人数" width="90" />
        <el-table-column label="薪资范围" width="140">
          <template #default="{ row }">
            {{ row.salaryMin ? `${row.salaryMin}-${row.salaryMax}` : '面议' }}
          </template>
        </el-table-column>
        <el-table-column prop="workCity" label="工作城市" width="100" />
        <el-table-column prop="educationReq" label="学历要求" width="100" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="{ 1: 'success', 2: 'info', 3: 'warning' }[row.status]">
              {{ { 1: '招聘中', 2: '已截止', 3: '已招满' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize"
          :total="total" layout="total, sizes, prev, pager, next" @size-change="fetchData" @current-change="fetchData" />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEditMode ? '编辑岗位' : '发布岗位'" width="650px">
      <el-form :model="form" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="企业名称"><el-input v-model="form.companyName" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位名称"><el-input v-model="form.jobName" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="招聘人数"><el-input-number v-model="form.recruitNum" :min="1" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作城市"><el-input v-model="form.workCity" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="薪资下限"><el-input v-model="form.salaryMin" placeholder="元/月" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资上限"><el-input v-model="form.salaryMax" placeholder="元/月" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学历要求">
              <el-select v-model="form.educationReq" style="width:100%">
                <el-option label="不限" value="不限" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属行业"><el-input v-model="form.industry" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="岗位描述">
          <el-input v-model="form.jobDescription" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contactPerson" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.contactPhone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getJobList, addJob, updateJob, deleteJob } from '@/api/business'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEditMode = ref(false)

const queryParams = reactive({ pageNum: 1, pageSize: 10, jobName: '', companyName: '', status: null })
const form = reactive({
  id: null, companyName: '', jobName: '', recruitNum: 1, salaryMin: '', salaryMax: '',
  workCity: '', educationReq: '', industry: '', jobDescription: '', contactPerson: '', contactPhone: ''
})

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await getJobList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function handleSearch() { queryParams.pageNum = 1; fetchData() }
function resetQuery() { queryParams.jobName = ''; queryParams.companyName = ''; queryParams.status = null; handleSearch() }

function openDialog(row) {
  if (row) {
    isEditMode.value = true
    Object.assign(form, row)
  } else {
    isEditMode.value = false
    Object.keys(form).forEach(k => form[k] = k === 'recruitNum' ? 1 : (k === 'id' ? null : ''))
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (isEditMode.value) {
    await updateJob(form)
    ElMessage.success('修改成功')
  } else {
    await addJob(form)
    ElMessage.success('发布成功')
  }
  dialogVisible.value = false
  fetchData()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除该岗位？', '提示', { type: 'warning' })
  await deleteJob(id)
  ElMessage.success('删除成功')
  fetchData()
}
</script>
