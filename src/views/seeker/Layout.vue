<template>
  <el-container class="seeker-layout">
    <!-- 顶部导航 -->
    <el-header class="navbar">
      <div class="nav-left">
        <h2 class="brand" @click="$router.push('/seeker/jobs')">就业服务平台</h2>
        <el-menu mode="horizontal" :default-active="$route.path" router :ellipsis="false"
                 background-color="transparent" text-color="#333" active-text-color="#667eea">
          <el-menu-item index="/seeker/jobs">找工作</el-menu-item>
          <el-menu-item index="/seeker/applications">我的投递</el-menu-item>
          <el-menu-item index="/seeker/interviews">面试邀约</el-menu-item>
          <el-menu-item index="/seeker/profile">个人中心</el-menu-item>
        </el-menu>
      </div>
      <div class="nav-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32">{{ (userInfo.name || userInfo.username || 'U').charAt(0) }}</el-avatar>
            <span>{{ userInfo.name || userInfo.username }}</span>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人资料</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 主内容 -->
    <el-main class="main-content">
      <router-view />
    </el-main>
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
      router.push('/seeker/login')
    })
  } else if (cmd === 'profile') {
    router.push('/seeker/profile')
  }
}
</script>

<style scoped lang="scss">
.seeker-layout { min-height: 100vh; background: #f5f7fa; }
.navbar {
  background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  display: flex; align-items: center; justify-content: space-between; padding: 0 40px;
  .nav-left { display: flex; align-items: center; gap: 24px; }
  .brand { color: #667eea; font-size: 20px; cursor: pointer; white-space: nowrap; }
  .el-menu { border-bottom: none; }
  .nav-right {
    .user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
  }
}
.main-content { max-width: 1200px; margin: 0 auto; padding: 24px; width: 100%; }
</style>
