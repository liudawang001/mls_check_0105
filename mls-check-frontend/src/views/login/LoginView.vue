<script setup>
/**
 * 登录页面 - 商务办公风格
 * 设计部工作量考核系统
 */
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { User, Lock, Monitor } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 登录表单数据
const loginForm = reactive({
  loginAccount: '',
  password: ''
})

// 表单验证规则
const loginRules = {
  loginAccount: [
    { required: true, message: '请输入登录账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

// 表单引用
const loginFormRef = ref(null)

// 加载状态
const loading = ref(false)

/**
 * 处理登录
 */
async function handleLogin() {
  // 表单验证
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
    router.push('/work-report')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-wrapper">
    <!-- 左侧品牌展示区 -->
    <div class="brand-section">
      <div class="brand-content">
        <div class="logo-area">
          <div class="logo-icon">
            <el-icon><Monitor /></el-icon>
          </div>
          <h2 class="brand-name">MLS Design</h2>
        </div>
        <div class="slogan-area">
          <h1 class="main-slogan">设计部工作量<br>考核管理系统</h1>
          <p class="sub-slogan">高效 · 精准 · 专业</p>
          <p class="description">
            全方位的数据统计与绩效分析平台，助力团队效能提升。
          </p>
        </div>
        <div class="copyright">
          © 2025 MLS Design Department. All rights reserved.
        </div>
      </div>
      <!-- 装饰背景 -->
      <div class="brand-bg">
        <div class="circle c1"></div>
        <div class="circle c2"></div>
        <div class="line l1"></div>
      </div>
    </div>

    <!-- 右侧登录表单区 -->
    <div class="form-section">
      <div class="form-container">
        <div class="form-header">
          <h2 class="welcome-text">欢迎登录</h2>
          <p class="instruction-text">请输入您的账号和密码以继续</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @keyup.enter="handleLogin"
          size="large"
        >
          <el-form-item prop="loginAccount">
            <div class="input-label">账号</div>
            <el-input
              v-model="loginForm.loginAccount"
              placeholder="请输入工号/用户名"
              :prefix-icon="User"
              class="custom-input"
            />
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-label">密码</div>
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入登录密码"
              :prefix-icon="Lock"
              show-password
              class="custom-input"
            />
          </el-form-item>

          <el-form-item class="submit-item">
            <el-button
              type="primary"
              class="submit-btn"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '正在登录...' : '立即登录' }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.login-wrapper {
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background-color: #ffffff;
}

/* 左侧品牌区 */
.brand-section {
  flex: 0 0 45%;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 80px;
  color: #ffffff;
  overflow: hidden;

  .brand-content {
    position: relative;
    z-index: 10;
    animation: fadeIn 0.8s ease-out;
  }

  .logo-area {
    display: flex;
    align-items: center;
    margin-bottom: 60px;
    
    .logo-icon {
      width: 40px;
      height: 40px;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      font-size: 24px;
      color: #38bdf8;
      backdrop-filter: blur(4px);
    }

    .brand-name {
      font-size: 20px;
      font-weight: 600;
      letter-spacing: 1px;
    }
  }

  .slogan-area {
    .main-slogan {
      font-size: 48px;
      font-weight: 700;
      line-height: 1.2;
      margin-bottom: 20px;
      background: linear-gradient(to right, #ffffff, #94a3b8);
      -webkit-background-clip: text;
      background-clip: text;
      -webkit-text-fill-color: transparent;
    }

    .sub-slogan {
      font-size: 20px;
      color: #38bdf8;
      margin-bottom: 24px;
      font-weight: 500;
      letter-spacing: 2px;
    }

    .description {
      font-size: 14px;
      color: #94a3b8;
      line-height: 1.6;
      max-width: 400px;
    }
  }

  .copyright {
    position: absolute;
    bottom: 40px;
    left: 80px;
    font-size: 12px;
    color: #475569;
  }

  /* 装饰背景 */
  .brand-bg {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 1;

    .circle {
      position: absolute;
      border-radius: 50%;
      background: linear-gradient(135deg, rgba(56, 189, 248, 0.1), rgba(56, 189, 248, 0));
    }

    .c1 {
      width: 600px;
      height: 600px;
      top: -200px;
      right: -200px;
      animation: float 10s infinite ease-in-out;
    }

    .c2 {
      width: 400px;
      height: 400px;
      bottom: -100px;
      left: -100px;
      animation: float 15s infinite ease-in-out reverse;
    }

    .line {
      position: absolute;
      background: rgba(255, 255, 255, 0.05);
      transform: rotate(-45deg);
    }

    .l1 {
      width: 200%;
      height: 1px;
      top: 50%;
      left: -50%;
    }
  }
}

/* 右侧表单区 */
.form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f8fafc;
  background-image: radial-gradient(#e2e8f0 1px, transparent 1px);
  background-size: 24px 24px;

  .form-container {
    width: 100%;
    max-width: 420px;
    padding: 48px;
    background: #ffffff;
    border-radius: 24px;
    box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
    animation: slideUp 0.6s cubic-bezier(0.16, 1, 0.3, 1);
  }

  .form-header {
    margin-bottom: 40px;
    text-align: left;

    .welcome-text {
      font-size: 32px;
      font-weight: 800;
      color: #0f172a;
      margin-bottom: 12px;
      letter-spacing: -0.5px;
    }

    .instruction-text {
      font-size: 15px;
      color: #64748b;
    }
  }

  .login-form {
    .input-label {
      font-size: 14px;
      font-weight: 600;
      color: #334155;
      margin-bottom: 8px;
    }

    .custom-input {
      :deep(.el-input__wrapper) {
        box-shadow: 0 0 0 1px #e2e8f0 inset;
        padding: 12px 16px;
        border-radius: 12px;
        transition: all 0.2s;
        background-color: #f8fafc;
        
        &:hover {
          box-shadow: 0 0 0 1px #cbd5e1 inset;
          background-color: #ffffff;
        }
        
        &.is-focus {
          box-shadow: 0 0 0 2px #38bdf8 inset;
          background-color: #ffffff;
        }
      }
      
      :deep(.el-input__inner) {
        height: 24px;
        font-size: 15px;
      }
    }

    .submit-item {
      margin-top: 40px;
    }

    .submit-btn {
      width: 100%;
      height: 52px;
      font-size: 16px;
      font-weight: 600;
      background: linear-gradient(135deg, #0f172a 0%, #334155 100%);
      border: none;
      border-radius: 12px;
      transition: all 0.3s;
      letter-spacing: 1px;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 10px 20px -5px rgba(15, 23, 42, 0.3);
        background: linear-gradient(135deg, #1e293b 0%, #475569 100%);
      }

      &:active {
        transform: translateY(0);
      }
    }
  }
}

/* 动画定义 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { 
    opacity: 0;
    transform: translateY(40px);
  }
  to { 
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

/* 响应式适配 */
@media (max-width: 1024px) {
  .brand-section {
    display: none;
  }
  
  .form-section {
    background-color: #ffffff;
    background-image: none;
    
    .form-container {
      box-shadow: none;
      padding: 32px;
    }
  }
}
</style>
