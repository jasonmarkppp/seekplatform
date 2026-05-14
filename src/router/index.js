import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // ============ 管理后台登录 ============
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '管理后台登录', public: true }
  },
  // ============ 管理后台（需要登录） ============
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/statistics/overview.vue'),
        meta: { title: '首页概览' }
      },
      // 系统管理
      {
        path: '/system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: '/system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/RoleManage.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: '/system/dept',
        name: 'SystemDept',
        component: () => import('@/views/system/DeptManage.vue'),
        meta: { title: '部门管理' }
      },
      // 人员管理
      {
        path: '/person/list',
        name: 'PersonList',
        component: () => import('@/views/person/PersonList.vue'),
        meta: { title: '人员列表' }
      },
      {
        path: '/person/add',
        name: 'PersonAdd',
        component: () => import('@/views/person/PersonForm.vue'),
        meta: { title: '人员录入' }
      },
      {
        path: '/person/edit/:id',
        name: 'PersonEdit',
        component: () => import('@/views/person/PersonForm.vue'),
        meta: { title: '编辑人员' }
      },
      // 就业跟踪
      {
        path: '/employment/record',
        name: 'EmploymentRecord',
        component: () => import('@/views/employment/RecordList.vue'),
        meta: { title: '就业记录' }
      },
      {
        path: '/employment/follow',
        name: 'FollowUp',
        component: () => import('@/views/employment/FollowList.vue'),
        meta: { title: '跟踪管理' }
      },
      // 岗位管理
      {
        path: '/job/list',
        name: 'JobList',
        component: () => import('@/views/job/JobList.vue'),
        meta: { title: '岗位列表' }
      },
      {
        path: '/job/recommend',
        name: 'JobRecommend',
        component: () => import('@/views/job/RecommendList.vue'),
        meta: { title: '岗位推荐' }
      },
      // 数据统计
      {
        path: '/statistics/overview',
        name: 'StatisticsOverview',
        component: () => import('@/views/statistics/overview.vue'),
        meta: { title: '综合统计' }
      }
    ]
  },

  // ============ 企业端 ============
  {
    path: '/company/login',
    name: 'CompanyLogin',
    component: () => import('@/views/company/Login.vue'),
    meta: { title: '企业登录', public: true }
  },
  {
    path: '/company',
    component: () => import('@/views/company/Layout.vue'),
    redirect: '/company/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'CompanyDashboard',
        component: () => import('@/views/company/Dashboard.vue'),
        meta: { title: '企业工作台', userType: 'company' }
      },
      {
        path: 'jobs',
        name: 'CompanyJobs',
        component: () => import('@/views/company/JobManage.vue'),
        meta: { title: '岗位管理', userType: 'company' }
      },
      {
        path: 'applications',
        name: 'CompanyApplications',
        component: () => import('@/views/company/Applications.vue'),
        meta: { title: '收到的简历', userType: 'company' }
      },
      {
        path: 'info',
        name: 'CompanyInfo',
        component: () => import('@/views/company/Dashboard.vue'),
        meta: { title: '企业信息', userType: 'company' }
      }
    ]
  },

  // ============ 求职者端 ============
  {
    path: '/seeker/login',
    name: 'SeekerLogin',
    component: () => import('@/views/seeker/Login.vue'),
    meta: { title: '求职者登录', public: true }
  },
  {
    path: '/seeker',
    component: () => import('@/views/seeker/Layout.vue'),
    redirect: '/seeker/jobs',
    children: [
      {
        path: 'jobs',
        name: 'SeekerJobs',
        component: () => import('@/views/seeker/JobList.vue'),
        meta: { title: '找工作', userType: 'seeker' }
      },
      {
        path: 'applications',
        name: 'SeekerApplications',
        component: () => import('@/views/seeker/MyApplications.vue'),
        meta: { title: '我的投递', userType: 'seeker' }
      },
      {
        path: 'interviews',
        name: 'SeekerInterviews',
        component: () => import('@/views/seeker/Interviews.vue'),
        meta: { title: '面试邀约', userType: 'seeker' }
      },
      {
        path: 'profile',
        name: 'SeekerProfile',
        component: () => import('@/views/seeker/Profile.vue'),
        meta: { title: '个人中心', userType: 'seeker' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || ''} - 就业服务平台`
  const token = localStorage.getItem('token')
  const userType = localStorage.getItem('userType')

  // 公开页面直接放行
  if (to.meta.public) {
    next()
    return
  }

  // 需要登录的页面
  if (!token) {
    // 根据路径判断跳转哪个登录页
    if (to.path.startsWith('/company')) {
      next('/company/login')
    } else if (to.path.startsWith('/seeker')) {
      next('/seeker/login')
    } else {
      next('/login')
    }
    return
  }

  // 已登录，放行
  next()
})

export default router
