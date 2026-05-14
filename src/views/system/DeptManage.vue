<template>
  <div class="page-container">
    <div class="card-container">
      <el-table :data="tableData" border stripe row-key="id" default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="deptName" label="部门名称" min-width="200" />
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const tableData = ref([
  {
    id: 1, deptName: '总部', leader: '管理员', phone: '', status: 1, sort: 1,
    children: [
      { id: 2, deptName: '就业服务中心', leader: '张主任', phone: '', status: 1, sort: 1 },
      { id: 3, deptName: '信息管理部', leader: '李主任', phone: '', status: 1, sort: 2 },
      { id: 4, deptName: '培训指导部', leader: '王主任', phone: '', status: 1, sort: 3 }
    ]
  }
])

onMounted(() => {})
</script>
