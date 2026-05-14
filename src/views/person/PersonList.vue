<template>
  <div class="page-container">
    <!-- 搜索区域 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="姓名">
          <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="学历">
          <el-select v-model="queryParams.highestEducation" placeholder="请选择" clearable>
            <el-option label="高中" value="高中" />
            <el-option label="大专" value="大专" />
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
            <el-option label="博士" value="博士" />
          </el-select>
        </el-form-item>
        <el-form-item label="就业状态">
          <el-select v-model="queryParams.employmentStatus" placeholder="请选择" clearable>
            <el-option label="待就业" :value="0" />
            <el-option label="已就业" :value="1" />
            <el-option label="升学" :value="2" />
            <el-option label="参军" :value="3" />
            <el-option label="创业" :value="4" />
            <el-option label="其他" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作栏 -->
    <div class="card-container">
      <div style="margin-bottom: 16px; display: flex; justify-content: space-between;">
        <div>
          <el-button type="primary" @click="$router.push('/person/add')">
            <el-icon><Plus /></el-icon>新增人员
          </el-button>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            <el-icon><Delete /></el-icon>批量删除
          </el-button>
        </div>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe @selection-change="handleSelectionChange" v-loading="loading">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="sex" label="性别" width="70">
          <template #default="{ row }">
            {{ row.sex === 1 ? '男' : row.sex === 2 ? '女' : '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="highestEducation" label="最高学历" width="100" />
        <el-table-column prop="graduateSchool" label="毕业院校" min-width="150" show-overflow-tooltip />
        <el-table-column prop="major" label="专业" min-width="120" show-overflow-tooltip />
        <el-table-column prop="expectedPosition" label="期望岗位" min-width="120" show-overflow-tooltip />
        <el-table-column prop="employmentStatus" label="就业状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.employmentStatus)">
              {{ getStatusText(row.employmentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="$router.push(`/person/edit/${row.id}`)">编辑</el-button>
            <el-button type="success" link size="small" @click="handleViewDetail(row)">详情</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="人员详情" width="700px">
      <el-descriptions :column="2" border v-if="currentPerson">
        <el-descriptions-item label="姓名">{{ currentPerson.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ currentPerson.sex === 1 ? '男' : '女' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentPerson.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentPerson.email }}</el-descriptions-item>
        <el-descriptions-item label="最高学历">{{ currentPerson.highestEducation }}</el-descriptions-item>
        <el-descriptions-item label="毕业院校">{{ currentPerson.graduateSchool }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ currentPerson.major }}</el-descriptions-item>
        <el-descriptions-item label="期望岗位">{{ currentPerson.expectedPosition }}</el-descriptions-item>
        <el-descriptions-item label="期望薪资">{{ currentPerson.expectedSalary }}</el-descriptions-item>
        <el-descriptions-item label="期望城市">{{ currentPerson.expectedCity }}</el-descriptions-item>
        <el-descriptions-item label="就业状态">
          <el-tag :type="getStatusType(currentPerson.employmentStatus)">
            {{ getStatusText(currentPerson.employmentStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="家庭住址" :span="2">{{ currentPerson.address }}</el-descriptions-item>
        <el-descriptions-item label="专业技能" :span="2">{{ currentPerson.skills }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPersonList, deletePerson, batchDeletePerson } from '@/api/business'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])
const detailVisible = ref(false)
const currentPerson = ref(null)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  highestEducation: '',
  employmentStatus: null
})

onMounted(() => {
  fetchData()
})

async function fetchData() {
  loading.value = true
  try {
    const res = await getPersonList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchData()
}

function resetQuery() {
  queryParams.name = ''
  queryParams.highestEducation = ''
  queryParams.employmentStatus = null
  handleSearch()
}

function handleSelectionChange(selection) {
  selectedIds.value = selection.map(item => item.id)
}

function handleViewDetail(row) {
  currentPerson.value = row
  detailVisible.value = true
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定要删除该人员信息吗？', '警告', { type: 'warning' })
  await deletePerson(id)
  ElMessage.success('删除成功')
  fetchData()
}

async function handleBatchDelete() {
  await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条记录吗？`, '警告', { type: 'warning' })
  await batchDeletePerson(selectedIds.value)
  ElMessage.success('批量删除成功')
  fetchData()
}

function getStatusText(status) {
  const map = { 0: '待就业', 1: '已就业', 2: '升学', 3: '参军', 4: '创业', 5: '其他' }
  return map[status] || '未知'
}

function getStatusType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'primary', 3: 'info', 4: 'danger', 5: 'info' }
  return map[status] || 'info'
}
</script>
