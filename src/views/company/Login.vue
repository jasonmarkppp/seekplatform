<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="left-panel">
      <div class="brand-content">
        <div class="logo-icon">
          <el-icon :size="64"><OfficeBuilding /></el-icon>
        </div>
        <h1>企业招聘平台</h1>
        <p class="slogan">优质人才 · 高效招聘 · 一站到位</p>
        <div class="features">
          <div class="feature-item">
            <el-icon><Briefcase /></el-icon>
            <span>一键发布招聘岗位</span>
          </div>
          <div class="feature-item">
            <el-icon><Document /></el-icon>
            <span>海量简历在线查看</span>
          </div>
          <div class="feature-item">
            <el-icon><ChatDotRound /></el-icon>
            <span>智能匹配优质候选人</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录/注册区 -->
    <div class="right-panel">
      <div class="login-box">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="企业登录" name="login">
            <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" @keyup.enter="handleLogin">
              <el-form-item prop="username">
                <el-input v-model="loginForm.username" size="large" prefix-icon="User" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="loginForm.password" size="large" prefix-icon="Lock" type="password" placeholder="请输入密码" show-password />
              </el-form-item>
              <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">登 录</el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="企业注册" name="register">
            <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules">
              <el-form-item prop="companyName">
                <el-input v-model="registerForm.companyName" size="large" prefix-icon="OfficeBuilding" placeholder="企业名称" />
              </el-form-item>
              <el-form-item prop="creditCode">
                <el-input v-model="registerForm.creditCode" size="large" placeholder="统一社会信用代码（选填）" />
              </el-form-item>
              <el-form-item prop="username">
                <el-input v-model="registerForm.username" size="large" prefix-icon="User" placeholder="登录用户名" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="registerForm.password" size="large" prefix-icon="Lock" type="password" placeholder="密码（至少6位）" show-password />
              </el-form-item>
              <el-form-item prop="realName">
                <el-input v-model="registerForm.realName" size="large" prefix-icon="UserFilled" placeholder="联系人姓名" />
              </el-form-item>
              <el-form-item prop="phone">
                <el-input v-model="registerForm.phone" size="large" prefix-icon="Phone" placeholder="联系电话" />
              </el-form-item>
              <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleRegister">注 册</el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>

        <div class="login-footer">
          <router-link to="/login">管理后台</router-link>
          <el-divider direction="vertical" />
          <router-link to="/seeker/login">我是求职者</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { companyLogin, companyRegister } from '@/api/company'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('login')
const loginFormRef = ref()
const registerFormRef = ref()

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ companyName: '', creditCode: '', username: '', password: '', realName: '', phone: '' })

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const registerRules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '至少6位', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }]
}

async function handleLogin() {
  await loginFormRef.value.validate()
  loading.value = true
  try {
    const res = await companyLogin(loginForm)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
    localStorage.setItem('userType', 'company')
    ElMessage.success('登录成功')
    router.push('/company/dashboard')
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '登录失败')
  } finally { loading.value = false }
}

async function handleRegister() {
  await registerFormRef.value.validate()
  loading.value = true
  try {
    await companyRegister(registerForm)
    ElMessage.success('注册成功，请等待审核后登录')
    activeTab.value = 'login'
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '注册失败')
  } finally { loading.value = false }
}
</script>

<style scoped lang="scss">
.login-page {
  height: 100vh;
  display: flex;
}

.left-panel {
  flex: 1;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    width: 600px;
    height: 600px;
    border-radius: 50%;
    background: rgba(255,255,255,0.05);
    top: -100px;
    right: -200px;
  }

  &::after {
    content: '';
    position: absolute;
    width: 400px;
    height: 400px;
    border-radius: 50%;
    background: rgba(255,255,255,0.03);
    bottom: -100px;
    left: -100px;
  }

  .brand-content {
    position: relative;
    z-index: 1;
    text-align: center;
    color: #fff;
    padding: 40px;

    .logo-icon { margin-bottom: 24px; opacity: 0.9; }
    h1 { font-size: 32px; font-weight: 700; margin-bottom: 12px; }
    .slogan { font-size: 16px; opacity: 0.8; margin-bottom: 48px; }

    .features {
      text-align: left;
      display: inline-block;
      .feature-item {
        display: flex; align-items: center; gap: 12px;
        margin-bottom: 20px; font-size: 15px; opacity: 0.9;
        .el-icon { font-size: 20px; }
      }
    }
  }
}

.right-panel {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;

  .login-box {
    width: 380px;

    .submit-btn {
      width: 100%;
      height: 44px;
      font-size: 16px;
      border-radius: 8px;
      margin-top: 8px;
    }

    .login-footer {
      text-align: center;
      margin-top: 24px;
      a { color: #409eff; text-decoration: none; font-size: 13px; }
    }
  }
}
</style>
