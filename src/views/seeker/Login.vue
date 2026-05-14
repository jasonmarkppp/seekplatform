<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="left-panel">
      <div class="brand-content">
        <div class="logo-icon">
          <el-icon :size="64"><Promotion /></el-icon>
        </div>
        <h1>就业服务平台</h1>
        <p class="slogan">找到属于你的好工作</p>
        <div class="features">
          <div class="feature-item">
            <el-icon><Search /></el-icon>
            <span>海量优质岗位随心选</span>
          </div>
          <div class="feature-item">
            <el-icon><Position /></el-icon>
            <span>一键投递快速响应</span>
          </div>
          <div class="feature-item">
            <el-icon><Trophy /></el-icon>
            <span>名企直聘薪资透明</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录/注册区 -->
    <div class="right-panel">
      <div class="login-box">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="登录" name="login">
            <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" @keyup.enter="handleLogin">
              <el-form-item prop="username">
                <el-input v-model="loginForm.username" size="large" prefix-icon="User" placeholder="用户名" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="loginForm.password" size="large" prefix-icon="Lock" type="password" placeholder="密码" show-password />
              </el-form-item>
              <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">登 录</el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules">
              <el-form-item prop="username">
                <el-input v-model="registerForm.username" size="large" prefix-icon="User" placeholder="用户名" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="registerForm.password" size="large" prefix-icon="Lock" type="password" placeholder="密码（至少6位）" show-password />
              </el-form-item>
              <el-form-item prop="phone">
                <el-input v-model="registerForm.phone" size="large" prefix-icon="Phone" placeholder="手机号" />
              </el-form-item>
              <el-form-item>
                <el-input v-model="registerForm.email" size="large" prefix-icon="Message" placeholder="邮箱（选填）" />
              </el-form-item>
              <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleRegister">注 册</el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>

        <div class="login-footer">
          <router-link to="/login">管理后台</router-link>
          <el-divider direction="vertical" />
          <router-link to="/company/login">我是企业</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { seekerLogin, seekerRegister } from '@/api/seeker'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('login')
const loginFormRef = ref()
const registerFormRef = ref()

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', password: '', phone: '', email: '' })

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '至少6位', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

async function handleLogin() {
  await loginFormRef.value.validate()
  loading.value = true
  try {
    const res = await seekerLogin(loginForm)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
    localStorage.setItem('userType', 'seeker')
    ElMessage.success('登录成功')
    router.push('/seeker/jobs')
  } catch (e) {
    ElMessage.error(e.response?.data?.msg || '登录失败')
  } finally { loading.value = false }
}

async function handleRegister() {
  await registerFormRef.value.validate()
  loading.value = true
  try {
    await seekerRegister(registerForm)
    ElMessage.success('注册成功，请登录')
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    width: 500px;
    height: 500px;
    border-radius: 50%;
    background: rgba(255,255,255,0.06);
    top: -150px;
    left: -100px;
  }

  &::after {
    content: '';
    position: absolute;
    width: 300px;
    height: 300px;
    border-radius: 50%;
    background: rgba(255,255,255,0.04);
    bottom: -50px;
    right: -50px;
  }

  .brand-content {
    position: relative;
    z-index: 1;
    text-align: center;
    color: #fff;
    padding: 40px;

    .logo-icon { margin-bottom: 24px; opacity: 0.9; }
    h1 { font-size: 34px; font-weight: 700; margin-bottom: 12px; }
    .slogan { font-size: 18px; opacity: 0.85; margin-bottom: 48px; }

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
  width: 460px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;

  .login-box {
    width: 360px;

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
