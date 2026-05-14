<template>
  <div class="job-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>岗位管理</span>
          <el-button type="primary" @click="showPublishDialog">发布新岗位</el-button>
        </div>
      </template>

      <el-table :data="jobList" stripe v-loading="loading">
        <el-table-column prop="jobName" label="岗位名称" width="180" />
        <el-table-column prop="recruitNum" label="招聘人数" width="100" />
        <el-table-column label="薪资范围" width="150">
          <template #default="{ row }">{{ row.salaryMin }}-{{ row.salaryMax }}元</template>
        </el-table-column>
        <el-table-column prop="workCity" label="工作城市" width="120" />
        <el-table-column prop="educationReq" label="学历要求" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '招聘中' : row.status === 2 ? '已截止' : '已招满' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishDate" label="发布日期" width="120" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="editJob(row)">编辑</el-button>
            <el-button size="small" type="warning" v-if="row.status === 1" @click="handleClose(row.id)">关闭</el-button>
            <el-button size="small" type="primary" @click="viewApplications(row)">查看简历</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top: 16px; justify-content: flex-end;"
        :current-page="pageNum" :page-size="pageSize" :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 发布/编辑岗位弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑岗位' : '发布新岗位'" width="600px">
      <el-form :model="jobForm" label-width="100px">
        <el-form-item label="岗位名称" required>
          <el-input v-model="jobForm.jobName" placeholder="请输入岗位名称" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="招聘人数"><el-input-number v-model="jobForm.recruitNum" :min="1" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作城市"><el-input v-model="jobForm.workCity" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="薪资下限"><el-input-number v-model="jobForm.salaryMin" :min="0" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资上限"><el-input-number v-model="jobForm.salaryMax" :min="0" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学历要求">
              <el-select v-model="jobForm.educationReq" placeholder="选择">
                <el-option label="不限" value="不限" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经验要求"><el-input v-model="jobForm.experienceReq" placeholder="如：1-3年" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="所属行业"><el-input v-model="jobForm.industry" /></el-form-item>
        <el-form-item label="岗位描述"><el-input v-model="jobForm.jobDescription" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="任职要求"><el-input v-model="jobForm.requirements" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="截止日期"><el-date-picker v-model="jobForm.deadline" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitJob">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCompanyJobs, publishJob, updateJob, closeJob } from '@/api/company'

const router = useRouter()
const loading = ref(false)
const jobList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)

const jobForm = reactive({
  id: null, jobName: '', recruitNum: 1, salaryMin: null, salaryMax: null,
  educationReq: '', experienceReq: '', jobDescription: '', requirements: '',
  workCity: '', industry: '', deadline: ''
})

onMounted(() => fetchJobs())

async function fetchJobs() {
  loading.value = true
  try {
    const res = await getCompanyJobs({ pageNum: pageNum.value, pageSize: pageSize.value })
    jobList.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function showPublishDialog() {
  isEdit.value = false
  Object.assign(jobForm, { id: null, jobName: '', recruitNum: 1, salaryMin: null, salaryMax: null, educationReq: '', experienceReq: '', jobDescription: '', requirements: '', workCity: '', industry: '', deadline: '' })
  dialogVisible.value = true
}

function editJob(row) {
  isEdit.value = true
  Object.assign(jobForm, row)
  dialogVisible.value = true
}

async function submitJob() {
  try {
    if (isEdit.value) {
      await updateJob(jobForm)
      ElMessage.success('更新成功')
    } else {
      await publishJob(jobForm)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    fetchJobs()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

async function handleClose(id) {
  await ElMessageBox.confirm('确定关闭该岗位？', '提示')
  await closeJob(id)
  ElMessage.success('已关闭')
  fetchJobs()
}

function viewApplications(row) {
  router.push(`/company/applications?jobId=${row.id}&jobName=${row.jobName}`)
}

function handlePageChange(val) { pageNum.value = val; fetchJobs() }
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
