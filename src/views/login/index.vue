<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="left-panel">
      <div class="brand-content">
        <div class="logo-icon">
          <el-icon :size="64"><Monitor /></el-icon>
        </div>
        <h1>待就业人员信息管理系统</h1>
        <p class="slogan">高效管理 · 精准匹配 · 助力就业</p>
        <div class="features">
          <div class="feature-item">
            <el-icon><UserFilled /></el-icon>
            <span>人员信息全面管理</span>
          </div>
          <div class="feature-item">
            <el-icon><DataAnalysis /></el-icon>
            <span>就业数据智能分析</span>
          </div>
          <div class="feature-item">
            <el-icon><Connection /></el-icon>
            <span>岗位精准推荐匹配</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录区 -->
    <div class="right-panel">
      <div class="login-box">
        <h2>管理后台登录</h2>
        <p class="subtitle">请输入您的账号信息</p>

        <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" size="large" prefix-icon="User" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="loginForm.password" size="large" prefix-icon="Lock" type="password" placeholder="请输入密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="handleLogin">
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          <span class="tip">默认账号：admin / admin123</span>
          <div class="links">
            <router-link to="/company/login">企业端</router-link>
            <el-divider direction="vertical" />
            <router-link to="/seeker/login">求职者端</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({ username: 'admin', password: 'admin123' })
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(loginForm)
    localStorage.setItem('userType', 'admin')
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    // 错误在拦截器中处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-page {
  height: 100vh;
  display: flex;
}

.left-panel {
  flex: 1;
  background: linear-gradient(135deg, #1d2b64 0%, #f8cdda 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: -50%;
    left: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 60%);
    animation: pulse 8s ease-in-out infinite;
  }

  .brand-content {
    position: relative;
    z-index: 1;
    text-align: center;
    color: #fff;
    padding: 40px;

    .logo-icon {
      margin-bottom: 24px;
      opacity: 0.9;
    }

    h1 {
      font-size: 32px;
      font-weight: 700;
      margin-bottom: 12px;
      letter-spacing: 2px;
    }

    .slogan {
      font-size: 16px;
      opacity: 0.85;
      margin-bottom: 48px;
    }

    .features {
      text-align: left;
      display: inline-block;

      .feature-item {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 20px;
        font-size: 15px;
        opacity: 0.9;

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
  box-shadow: -4px 0 20px rgba(0, 0, 0, 0.05);

  .login-box {
    width: 360px;

    h2 {
      font-size: 26px;
      color: #1d2b64;
      margin-bottom: 8px;
    }

    .subtitle {
      color: #999;
      font-size: 14px;
      margin-bottom: 36px;
    }

    .login-form {
      .login-btn {
        width: 100%;
        height: 44px;
        font-size: 16px;
        border-radius: 8px;
      }
    }

    .login-footer {
      margin-top: 24px;
      text-align: center;

      .tip {
        display: block;
        color: #bbb;
        font-size: 12px;
        margin-bottom: 12px;
      }

      .links {
        a {
          color: #409eff;
          text-decoration: none;
          font-size: 13px;
          &:hover { text-decoration: underline; }
        }
      }
    }
  }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 0.5; }
  50% { transform: scale(1.1); opacity: 0.8; }
}
</style>
