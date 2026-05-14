<template>
  <div class="page-container">
    <div class="card-container">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleKey" label="角色标识" width="150" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const tableData = ref([])

onMounted(async () => {
  // 简单查询角色列表
  try {
    const res = await request.get('/system/user/list', { params: { pageNum: 1, pageSize: 100 } })
    // 角色管理暂时显示静态数据
    tableData.value = [
      { id: 1, roleName: '超级管理员', roleKey: 'admin', sort: 1, status: 1, remark: '拥有所有权限', createTime: '2024-01-01 00:00:00' },
      { id: 2, roleName: '就业指导员', roleKey: 'counselor', sort: 2, status: 1, remark: '负责就业指导和跟踪', createTime: '2024-01-01 00:00:00' },
      { id: 3, roleName: '信息录入员', roleKey: 'operator', sort: 3, status: 1, remark: '负责人员信息录入维护', createTime: '2024-01-01 00:00:00' },
      { id: 4, roleName: '查询员', roleKey: 'viewer', sort: 4, status: 1, remark: '仅查看权限', createTime: '2024-01-01 00:00:00' }
    ]
  } catch (e) {}
})
</script>
