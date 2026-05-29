<template>
  <div class="register-container">
    <!-- 背景网格 -->
    <div class="fixed inset-0 bg-grid-pattern bg-[length:40px_40px] opacity-10 pointer-events-none z-0"></div>
    
    <!-- 装饰圆圈 -->
    <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[800px] h-[800px] border border-neon-blue/10 rounded-full animate-spin-slow pointer-events-none"></div>
    <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[600px] h-[600px] border border-neon-green/10 rounded-full animate-spin-slow pointer-events-none" style="animation-direction: reverse;"></div>
    
    <div class="register-card relative z-10">
      <div class="register-header">
        <h1 class="text-4xl font-display font-bold text-transparent bg-clip-text bg-gradient-to-r from-neon-blue to-neon-green">羽林·Smash</h1>
        <p class="text-gray-400 mt-2">新用户注册</p>
      </div>
      
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        label-position="top"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input
            v-model="registerForm.phone"
            placeholder="请输入手机号"
            :prefix-icon="Phone"
            maxlength="11"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（6-20位，需含字母和数字）"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="邮箱（选填）" prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱"
            :prefix-icon="Message"
          />
        </el-form-item>
        
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="registerForm.gender" class="gender-group">
            <el-radio :label="0">保密</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item>
          <button
            type="button"
            class="register-btn w-full py-4 bg-neon-blue text-dark-bg font-bold text-lg rounded-lg hover:shadow-[0_0_30px_#00f3ff] transition-all duration-300 uppercase tracking-wider"
            :disabled="loading"
            @click="handleRegister"
          >
            {{ loading ? '注册中...' : '注 册' }}
          </button>
        </el-form-item>
      </el-form>
      
      <div class="register-footer">
        <span class="text-gray-500">已有账号？</span>
        <router-link to="/login" class="text-neon-blue hover:text-neon-green transition-colors ml-2">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/user'
import { ElMessage } from 'element-plus'
import { Basketball, User, Lock, Phone, Message } from '@element-plus/icons-vue'

const router = useRouter()

const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: '',
  email: '',
  gender: 0
})

// 验证确认密码
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 验证手机号
const validatePhone = (rule, value, callback) => {
  const phoneReg = /^1[3-9]\d{9}$/
  if (!phoneReg.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在2-20个字符之间', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d).+$/, message: '密码需包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

async function handleRegister() {
  if (!registerFormRef.value) return
  
  try {
    await registerFormRef.value.validate()
    loading.value = true
    
    const { confirmPassword, ...data } = registerForm
    await register(data)
    
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
$neon-green: #ccff00;
$neon-blue: #00f3ff;
$dark-bg: #0a0a0a;
$dark-surface: #1a1a1a;

.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: $dark-bg;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.register-card {
  width: 480px;
  max-height: 90vh;
  overflow-y: auto;
  background: rgba(26, 26, 26, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 50px 40px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.register-header {
  text-align: center;
  margin-bottom: 40px;
}

.register-form {
  :deep(.el-form-item__label) {
    color: #a0a0a0 !important;
    font-weight: 500;
  }
  
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }
  
  .gender-group {
    :deep(.el-radio__label) {
      color: #a0a0a0;
    }
    
    :deep(.el-radio__input.is-checked + .el-radio__label) {
      color: $neon-green;
    }
    
    :deep(.el-radio__input.is-checked .el-radio__inner) {
      background-color: $neon-green;
      border-color: $neon-green;
    }
  }
}

.register-btn {
  cursor: pointer;
  
  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }
}

.register-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
}
</style>
