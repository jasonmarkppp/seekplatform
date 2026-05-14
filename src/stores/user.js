import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getUserInfo as getUserInfoApi, getMenus as getMenusApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const menus = ref([])
  const permissions = ref([])

  // 登录
  async function login(loginForm) {
    const res = await loginApi(loginForm)
    token.value = res.data.token
    userInfo.value = res.data.userInfo
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
    // 登录成功后立即获取完整用户信息（含角色）
    await fetchUserInfo()
    return res
  }

  // 获取用户信息（含角色）
  async function fetchUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = res.data
    permissions.value = res.data.permissions || []
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    return res
  }

  // 获取菜单
  async function fetchMenus() {
    const res = await getMenusApi()
    menus.value = res.data
    return res
  }

  // 退出登录
  function logout() {
    token.value = ''
    userInfo.value = {}
    menus.value = []
    permissions.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    menus,
    permissions,
    login,
    fetchUserInfo,
    fetchMenus,
    logout
  }
})
