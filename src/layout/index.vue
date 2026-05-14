<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <h1 v-show="!isCollapse">就业管理系统</h1>
        <h1 v-show="isCollapse">就</h1>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
        unique-opened
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页概览</span>
        </el-menu-item>

        <!-- 动态菜单：根据用户权限渲染 -->
        <template v-for="menu in filteredMenus" :key="menu.path">
          <!-- 有子菜单的目录 -->
          <el-sub-menu v-if="menu.children && menu.children.length" :index="menu.path">
            <template #title>
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.title }}</span>
            </template>
            <el-menu-item v-for="child in menu.children" :key="child.path" :index="child.path">
              <el-icon><component :is="child.icon" /></el-icon>
              <span>{{ child.title }}</span>
            </el-menu-item>
          </el-sub-menu>
          <!-- 没有子菜单的页面 -->
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="menu.icon" /></el-icon>
            <span>{{ menu.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Expand v-if="isCollapse" />
            <Fold v-else />
          </el-icon>
          <!-- 面包屑 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo.avatar || ''">
                {{ userStore.userInfo.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

// 所有菜单定义（完整菜单树）
const allMenus = [
  {
    path: '/system',
    title: '系统管理',
    icon: 'Setting',
    roles: ['admin'], // 仅管理员可见
    children: [
      { path: '/system/user', title: '用户管理', icon: 'UserFilled' },
      { path: '/system/role', title: '角色管理', icon: 'Key' },
      { path: '/system/dept', title: '部门管理', icon: 'OfficeBuilding' }
    ]
  },
  {
    path: '/person',
    title: '人员管理',
    icon: 'User',
    roles: ['admin', 'counselor', 'operator'], // 管理员、指导员、录入员可见
    children: [
      { path: '/person/list', title: '人员列表', icon: 'List' },
      { path: '/person/add', title: '人员录入', icon: 'Plus' }
    ]
  },
  {
    path: '/employment',
    title: '就业跟踪',
    icon: 'Document',
    roles: ['admin', 'counselor'], // 管理员、指导员可见
    children: [
      { path: '/employment/record', title: '就业记录', icon: 'Tickets' },
      { path: '/employment/follow', title: '跟踪管理', icon: 'Connection' }
    ]
  },
  {
    path: '/job',
    title: '岗位管理',
    icon: 'Briefcase',
    roles: ['admin', 'counselor'], // 管理员、指导员可见
    children: [
      { path: '/job/list', title: '岗位列表', icon: 'List' },
      { path: '/job/recommend', title: '岗位推荐', icon: 'Star' }
    ]
  },
  {
    path: '/statistics/overview',
    title: '数据统计',
    icon: 'DataAnalysis',
    roles: ['admin', 'counselor'], // 管理员、指导员可见
    children: null
  }
]

// 根据用户角色过滤菜单
const filteredMenus = computed(() => {
  const roles = userStore.userInfo.roles || []
  // 管理员显示全部
  if (roles.includes('admin')) return allMenus
  // 其他角色按配置过滤
  return allMenus.filter(menu => {
    return menu.roles.some(role => roles.includes(role))
  })
})

// 登录后获取用户信息（含角色）
onMounted(async () => {
  if (userStore.token && !userStore.userInfo.roles) {
    try {
      await userStore.fetchUserInfo()
    } catch (e) {
      // token失效则跳转登录
      userStore.logout()
      router.push('/login')
    }
  }
})

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    })
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #263445;

    h1 {
      color: #fff;
      font-size: 16px;
      white-space: nowrap;
    }
  }

  .el-menu {
    border-right: none;
  }
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      color: #606266;
    }
  }

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;

      .username {
        font-size: 14px;
        color: #606266;
      }
    }
  }
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
