<template>
  <el-container class="company-layout">
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <h2>企业中心</h2>
      </div>
      <el-menu :default-active="$route.path" router background-color="#1e3c72" text-color="#bfcbd9" active-text-color="#fff">
        <el-menu-item index="/company/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>工作台</span>
        </el-menu-item>
        <el-menu-item index="/company/jobs">
          <el-icon><Briefcase /></el-icon>
          <span>岗位管理</span>
        </el-menu-item>
        <el-menu-item index="/company/applications">
          <el-icon><Document /></el-icon>
          <span>收到的简历</span>
        </el-menu-item>
        <el-menu-item index="/company/info">
          <el-icon><OfficeBuilding /></el-icon>
          <span>企业信息</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <span class="company-name">{{ userInfo.companyName }}</span>
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            {{ userInfo.realName || userInfo.username }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const userInfo = computed(() => JSON.parse(localStorage.getItem('userInfo') || '{}'))

function handleCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('userType')
      router.push('/company/login')
    })
  }
}
</script>

<style scoped lang="scss">
.company-layout { height: 100vh; }
.sidebar {
  background: #1e3c72;
  .logo {
    height: 60px; display: flex; align-items: center; justify-content: center;
    h2 { color: #fff; font-size: 18px; }
  }
  .el-menu { border-right: none; }
}
.header {
  background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  display: flex; align-items: center; justify-content: space-between; padding: 0 20px;
  .company-name { font-weight: bold; color: #333; }
  .user-info { cursor: pointer; display: flex; align-items: center; gap: 4px; color: #606266; }
}
</style>
