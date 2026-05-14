<template>
  <div class="page-container">
    <div class="card-container">
      <div style="margin-bottom: 16px;">
        <el-button type="primary" @click="dialogVisible = true">
          <el-icon><Plus /></el-icon>新增用户
        </el-button>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="handleResetPwd(row.id)">重置密码</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
          @size-change="fetchData" @current-change="fetchData" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editId ? '编辑用户' : '新增用户'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="form.username" :disabled="!!editId" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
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
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const editId = ref(null)

const form = reactive({ username: '', nickname: '', phone: '', email: '', sex: 1 })

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/system/user/list', { params: { pageNum: pageNum.value, pageSize: pageSize.value } })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function handleEdit(row) {
  editId.value = row.id
  Object.assign(form, { username: row.username, nickname: row.nickname, phone: row.phone, email: row.email, sex: row.sex })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (editId.value) {
    await request.put('/system/user', { id: editId.value, ...form })
    ElMessage.success('修改成功')
  } else {
    await request.post('/system/user', form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  editId.value = null
  fetchData()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除该用户？', '提示', { type: 'warning' })
  await request.delete(`/system/user/${id}`)
  ElMessage.success('删除成功')
  fetchData()
}

async function handleResetPwd(id) {
  await ElMessageBox.confirm('确定重置该用户密码为123456？', '提示', { type: 'warning' })
  await request.put(`/system/user/resetPwd/${id}`)
  ElMessage.success('密码重置成功')
}

async function handleStatusChange(row) {
  const newStatus = row.status === 1 ? 0 : 1
  await request.put('/system/user/status', { id: row.id, status: newStatus })
  ElMessage.success('状态修改成功')
  fetchData()
}
</script>
