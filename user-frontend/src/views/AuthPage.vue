<template>
  <div class="auth-page">
    <!-- 背景层：全黑环境 -->
    <div class="bg-dark" :class="{ 'bg-reveal': isSystemOnline }"></div>

    <!-- 扫描线效果 (CRT) -->
    <div class="scanlines" :class="{ active: isSystemOnline }"></div>

    <!-- 环境光锥形渐变 -->
    <div 
      class="atmosphere-cone"
      :class="{ active: isSystemOnline }"
    ></div>

    <!-- 极简光束拉绳 - 始终可见 -->
    <div class="pull-rope-container" ref="pullRopeRef">
      <!-- 极细光束绳索 -->
      <div class="beam-rope">
        <div class="beam-line"></div>
      </div>
      
      <!-- 科技感拉环 - 发光空心圆环 -->
      <button 
        class="ring-handle" 
        :class="{ 'is-active': isSystemOnline }"
        @click="toggleSystem"
      >
        <span class="ring-outer"></span>
        <span class="ring-inner"></span>
        <span class="ring-core"></span>
        <!-- 脉冲波纹 -->
        <span class="ring-pulse"></span>
      </button>
      
      <!-- 极简提示文字 -->
      <div class="rope-hint" :class="{ 'hint-active': !isSystemOnline }">
        <span v-if="!isSystemOnline">PULL TO ACTIVATE</span>
        <span v-else>TAP TO DEACTIVATE</span>
      </div>
    </div>

    <!-- 认证表单区域 -->
    <Transition name="glitch" mode="out-in">
      <div 
        v-if="isSystemOnline" 
        class="auth-form-wrapper"
        key="auth-form"
      >
        <!-- 登录表单 -->
        <div v-if="authMode === 'login'" class="auth-card">
          <div class="auth-header">
            <h1 class="text-4xl font-display font-bold text-transparent bg-clip-text bg-gradient-to-r from-neon-green to-neon-blue">
              羽林·Smash
            </h1>
            <p class="text-gray-400 mt-2">用户登录</p>
          </div>

          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="auth-form"
            @keyup.enter="handleLogin"
          >
            <div v-if="loginError" class="login-error-alert">
              {{ loginError }}
            </div>

            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名/手机号"
                :prefix-icon="User"
                size="large"
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                :prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>

            <el-form-item>
              <el-checkbox v-model="rememberMe" class="!text-gray-400">记住密码</el-checkbox>
            </el-form-item>

            <el-form-item>
              <button
                type="button"
                class="auth-btn w-full py-4 bg-neon-green text-dark-bg font-bold text-lg rounded-lg hover:shadow-[0_0_30px_#ccff00] transition-all duration-300 uppercase tracking-wider"
                :disabled="loading"
                @click="handleLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </button>
            </el-form-item>
          </el-form>

          <div class="auth-footer">
            <span class="text-gray-500">还没有账号？</span>
            <button 
              class="text-neon-green hover:text-neon-blue transition-colors ml-2"
              @click="switchMode('register')"
            >
              立即注册
            </button>
          </div>
        </div>

        <!-- 注册表单 -->
        <div v-else class="auth-card">
          <div class="auth-header">
            <h1 class="text-4xl font-display font-bold text-transparent bg-clip-text bg-gradient-to-r from-neon-blue to-neon-green">
              羽林·Smash
            </h1>
            <p class="text-gray-400 mt-2">新用户注册</p>
          </div>

          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            class="auth-form"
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
                class="auth-btn w-full py-4 bg-neon-blue text-dark-bg font-bold text-lg rounded-lg hover:shadow-[0_0_30px_#00f3ff] transition-all duration-300 uppercase tracking-wider"
                :disabled="loading"
                @click="handleRegister"
              >
                {{ loading ? '注册中...' : '注 册' }}
              </button>
            </el-form-item>
          </el-form>

          <div class="auth-footer">
            <span class="text-gray-500">已有账号？</span>
            <button 
              class="text-neon-blue hover:text-neon-green transition-colors ml-2"
              @click="switchMode('login')"
            >
              立即登录
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { register } from '@/api/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone } from '@element-plus/icons-vue'
import gsap from 'gsap'

// 路由
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// ============ 状态管理 ============
const isSystemOnline = ref(false)
const authMode = ref('login')
const loading = ref(false)
const rememberMe = ref(false)

// 根据路由设置初始模式
onMounted(() => {
  const mode = route.query.mode || route.meta.mode
  if (mode === 'register') {
    authMode.value = 'register'
  } else {
    authMode.value = 'login'
  }
  
  // 启动拉绳呼吸动画
  animatePullHint()
})

// 拉绳提示动画
function animatePullHint() {
  nextTick(() => {
    const hint = document.querySelector('.rope-hint')
    if (hint) {
      gsap.fromTo(hint, 
        { opacity: 0.3 },
        { 
          opacity: 0.6,
          duration: 1.5,
          ease: 'power1.inOut',
          yoyo: true,
          repeat: -1
        }
      )
    }
  })
}

// ============ 表单数据 ============
const loginFormRef = ref(null)
const loginForm = reactive({
  username: '',
  password: ''
})
const loginError = ref('')

const registerFormRef = ref(null)
const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: '',
  gender: 0
})

// ============ 表单验证规则 ============
const loginRules = {
  username: [
    { required: true, message: '请输入用户名或手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d).+$/, message: '需包含字母和数字', trigger: 'blur' }
  ]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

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
    { min: 6, max: 20, message: '密码长度在6-20位', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d).+$/, message: '密码需包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// ============ 核心交互 ============

// 切换系统状态（开灯/关灯）
function toggleSystem() {
  const previousState = isSystemOnline.value
  isSystemOnline.value = !isSystemOnline.value
  
  nextTick(() => {
    const ringHandle = document.querySelector('.ring-handle')
    const beamLine = document.querySelector('.beam-line')
    
    if (ringHandle) {
      // 拉环弹簧阻尼回弹 - 强烈的 elastic 物理震荡
      const pullDistance = previousState ? -50 : 50
      
      gsap.timeline()
        // 快速下拉
        .to(ringHandle, {
          y: pullDistance * 0.6,
          scale: 0.85,
          duration: 0.15,
          ease: 'power2.in'
        })
        // 弹簧弹回 - 核心弹性动画
        .to(ringHandle, {
          y: 0,
          scale: 1,
          duration: 1.2,
          ease: 'elastic.out(1.2, 0.35)',
          overwrite: true
        })
        // 轻微晃动效果
        .to(ringHandle, {
          rotation: -8,
          duration: 0.1,
          ease: 'power1.out',
          yoyo: true,
          repeat: 3
        }, '-=0.8')
        .to(ringHandle, {
          rotation: 0,
          duration: 0.3,
          ease: 'elastic.out(1, 0.5)'
        })
    }
    
    if (beamLine) {
      // 绳索波动效果
      gsap.timeline()
        .fromTo(beamLine, 
          { scaleY: 0.8, transformOrigin: 'top center' },
          { 
            scaleY: 1.05, 
            duration: 0.2,
            ease: 'power2.out'
          }
        )
        .to(beamLine, {
          scaleY: 1,
          duration: 0.8,
          ease: 'elastic.out(1, 0.4)'
        })
    }
  })
}

// 切换登录/注册模式
function switchMode(mode) {
  authMode.value = mode
}

// ============ 表单提交 ============
async function handleLogin() {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    loading.value = true
    loginError.value = ''
    
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
    
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    loginError.value = error.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!registerFormRef.value) return
  
  try {
    await registerFormRef.value.validate()
    loading.value = true
    
    const { confirmPassword, ...data } = registerForm
    await register(data)
    
    ElMessage.success('注册成功，请登录')
    switchMode('login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
// ============ 变量 ============
$neon-green: #ccff00;
$neon-blue: #00f3ff;
$neon-red: #ff003c;
$neon-cyan: #00e6f6;
$dark-bg: #030303;
$dark-surface: #0a0a0a;

// ============ 页面容器 ============
.auth-page {
  min-height: 100vh;
  background-color: $dark-bg;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

// ============ 背景层 ============
.bg-dark {
  position: fixed;
  inset: 0;
  background: #000;
  transition: background 0.3s ease;
  z-index: 0;
}

.bg-reveal {
  background: radial-gradient(
    ellipse 120% 100% at 50% 30%,
    rgba(10, 10, 15, 1) 0%,
    rgba(3, 3, 3, 1) 50%,
    #000 100%
  );
}

// ============ CRT 扫描线 ============
.scanlines {
  position: fixed;
  inset: 0;
  background: repeating-linear-gradient(
    0deg,
    transparent,
    transparent 2px,
    rgba(0, 0, 0, 0.15) 2px,
    rgba(0, 0, 0, 0.15) 4px
  );
  pointer-events: none;
  z-index: 100;
  opacity: 0;
  transition: opacity 0.5s ease;
  
  &.active {
    opacity: 1;
  }
  
  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background: linear-gradient(
      180deg,
      transparent 0%,
      rgba(0, 230, 246, 0.03) 50%,
      transparent 100%
    );
    animation: scanline-move 8s linear infinite;
  }
}

@keyframes scanline-move {
  0% { transform: translateY(-100%); }
  100% { transform: translateY(100vh); }
}

// ============ 环境光锥形效果 ============
.atmosphere-cone {
  position: fixed;
  inset: 0;
  background: radial-gradient(
    ellipse 50% 60% at 50% 55%,
    rgba(0, 230, 246, 0.06) 0%,
    rgba(0, 230, 246, 0.02) 30%,
    transparent 60%
  );
  pointer-events: none;
  z-index: 1;
  opacity: 0;
  transition: opacity 0.6s ease;
  
  &.active {
    opacity: 1;
    animation: cone-pulse 4s ease-in-out infinite;
  }
}

@keyframes cone-pulse {
  0%, 100% { opacity: 0.8; }
  50% { opacity: 1; }
}

// ============ 极简光束拉绳容器 ============
.pull-rope-container {
  position: fixed;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  z-index: 200;
  display: flex;
  flex-direction: column;
  align-items: center;
  pointer-events: auto;
}

// ============ 极细光束绳索 ============
.beam-rope {
  position: relative;
  height: 120px;
  display: flex;
  justify-content: center;
}

.beam-line {
  width: 1px;
  height: 100%;
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.05) 0%,
    rgba(255, 255, 255, 0.15) 50%,
    rgba(255, 255, 255, 0.25) 100%
  );
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: linear-gradient(
      180deg,
      transparent 0%,
      rgba($neon-green, 0.1) 100%
    );
    filter: blur(2px);
  }
  
  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 4px;
    height: 100%;
    background: linear-gradient(
      180deg,
      transparent 0%,
      rgba($neon-green, 0.3) 100%
    );
    filter: blur(4px);
  }
}

// ============ 发光圆环把手 ============
.ring-handle {
  position: relative;
  width: 56px;
  height: 56px;
  background: transparent;
  border: none;
  cursor: pointer;
  margin-top: -10px;
  transition: transform 0.15s ease;
  
  &:hover {
    transform: scale(1.1);
    
    .ring-outer {
      border-color: rgba($neon-green, 0.9);
      box-shadow: 
        0 0 20px rgba($neon-green, 0.6),
        0 0 40px rgba($neon-green, 0.3);
    }
    
    .ring-pulse {
      animation: pulse-expand 1s ease-out infinite;
    }
  }
  
  &:active {
    transform: scale(0.92);
  }
}

// 外环 - 2px 霓虹绿边框
.ring-outer {
  position: absolute;
  inset: 0;
  border: 2px solid rgba($neon-green, 0.6);
  border-radius: 50%;
  box-shadow: 
    0 0 12px rgba($neon-green, 0.4),
    0 0 24px rgba($neon-green, 0.2),
    inset 0 0 12px rgba($neon-green, 0.1);
  transition: all 0.3s ease;
  
  .ring-handle.is-active & {
    border-color: rgba($neon-green, 0.8);
    animation: ring-pulse-glow 1.5s ease-in-out infinite;
  }
}

// 中环 - 内部装饰
.ring-inner {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 36px;
  height: 36px;
  border: 1px solid rgba($neon-green, 0.3);
  border-radius: 50%;
  
  &::before {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 24px;
    height: 24px;
    border: 1px dashed rgba($neon-green, 0.2);
    border-radius: 50%;
    animation: ring-rotate 8s linear infinite;
  }
}

// 核心光点
.ring-core {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 8px;
  height: 8px;
  background: $neon-green;
  border-radius: 50%;
  box-shadow: 
    0 0 10px $neon-green,
    0 0 20px rgba($neon-green, 0.5);
  animation: core-blink 2s ease-in-out infinite;
}

@keyframes core-blink {
  0%, 100% { 
    opacity: 0.8;
    transform: translate(-50%, -50%) scale(1);
  }
  50% { 
    opacity: 1;
    transform: translate(-50%, -50%) scale(1.2);
  }
}

@keyframes ring-rotate {
  from { transform: translate(-50%, -50%) rotate(0deg); }
  to { transform: translate(-50%, -50%) rotate(360deg); }
}

@keyframes ring-pulse-glow {
  0%, 100% { 
    box-shadow: 
      0 0 12px rgba($neon-green, 0.4),
      0 0 24px rgba($neon-green, 0.2);
  }
  50% { 
    box-shadow: 
      0 0 18px rgba($neon-green, 0.6),
      0 0 36px rgba($neon-green, 0.3);
  }
}

// 脉冲波纹
.ring-pulse {
  position: absolute;
  inset: -8px;
  border: 1px solid rgba($neon-green, 0.4);
  border-radius: 50%;
  opacity: 0;
  
  .ring-handle.is-active & {
    animation: pulse-ring 2s ease-out infinite;
  }
}

@keyframes pulse-ring {
  0% {
    transform: scale(1);
    opacity: 0.6;
  }
  100% {
    transform: scale(1.8);
    opacity: 0;
  }
}

// ============ 极简提示文字 ============
.rope-hint {
  margin-top: 24px;
  font-size: 10px;
  font-family: 'Courier New', monospace;
  color: rgba($neon-green, 0.5);
  letter-spacing: 4px;
  text-transform: uppercase;
  transition: color 0.3s ease;
  
  &.hint-active {
    animation: hint-flicker 3s ease-in-out infinite;
  }
  
  .ring-handle.is-active ~ & {
    color: rgba($neon-green, 0.4);
  }
}

@keyframes hint-flicker {
  0%, 100% { opacity: 0.4; }
  5% { opacity: 0.8; }
  10% { opacity: 0.4; }
  15% { opacity: 0.7; }
  50% { opacity: 0.5; }
  55% { opacity: 0.9; }
  60% { opacity: 0.5; }
}

// ============ 认证表单 ============
.auth-form-wrapper {
  position: relative;
  z-index: 10;
  width: 100%;
  display: flex;
  justify-content: center;
  padding: 20px;
}

.auth-card {
  width: 420px;
  max-width: 90vw;
  background: rgba(10, 10, 10, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 50px 40px;
  border: 1px solid rgba($neon-cyan, 0.2);
  box-shadow: 
    0 20px 60px rgba(0, 0, 0, 0.8),
    0 0 40px rgba($neon-cyan, 0.1),
    inset 0 0 60px rgba($neon-cyan, 0.02);
  
  position: relative;
  &::before {
    content: '';
    position: absolute;
    inset: -2px;
    border-radius: 18px;
    background: linear-gradient(
      45deg,
      transparent 30%,
      rgba($neon-green, 0.3) 50%,
      transparent 70%
    );
    background-size: 200% 200%;
    animation: border-shine 3s ease-in-out infinite;
    z-index: -1;
  }
}

@keyframes border-shine {
  0%, 100% { background-position: 0% 0%; }
  50% { background-position: 100% 100%; }
}

.auth-header {
  text-align: center;
  margin-bottom: 40px;
}

.auth-form {
  :deep(.el-form-item) {
    margin-bottom: 24px;
  }
  
  :deep(.el-form-item__label) {
    color: #a0a0a0 !important;
    font-weight: 500;
  }
}

.login-error-alert {
  background: rgba(255, 0, 60, 0.1);
  border: 1px solid rgba(255, 0, 60, 0.3);
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 20px;
  color: #ff4070;
  font-size: 14px;
  text-align: center;
  animation: error-shake 0.4s ease-in-out;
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

.auth-btn {
  cursor: pointer;
  
  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }
}

.auth-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
}

// ============ GLITCH 动画核心 ============

// Glitch 入场动画
.glitch-enter-active {
  animation: glitch-in 0.5s cubic-bezier(0.25, 0.46, 0.45, 0.94) forwards;
}

// Glitch 离场动画
.glitch-leave-active {
  animation: glitch-out 0.4s cubic-bezier(0.55, 0.085, 0.68, 0.53) forwards;
}

// ============ GLITCH-IN 关键帧 ============
@keyframes glitch-in {
  0% {
    opacity: 0;
    clip-path: polygon(0 0, 100% 0, 100% 0, 0 0);
    transform: translateX(-30px) skewX(-5deg);
    filter: blur(4px);
  }
  10% {
    opacity: 0.1;
    clip-path: polygon(0 10%, 100% 10%, 100% 20%, 0 20%);
    transform: translateX(20px) skewX(3deg);
    text-shadow: 
      -4px 0 $neon-red,
      4px 0 $neon-cyan;
    filter: blur(0);
  }
  20% {
    opacity: 0.4;
    clip-path: polygon(0 30%, 100% 30%, 100% 45%, 0 45%);
    transform: translateX(-15px) skewX(-2deg);
    text-shadow: 
      3px 0 $neon-red,
      -3px 0 $neon-cyan;
  }
  30% {
    opacity: 0.15;
    clip-path: polygon(0 50%, 100% 50%, 100% 60%, 0 60%);
    transform: translateX(12px) skewX(4deg);
  }
  40% {
    opacity: 0.7;
    clip-path: polygon(0 5%, 100% 5%, 100% 35%, 0 35%);
    transform: translateX(-8px) skewX(-3deg);
    text-shadow: 
      -5px 0 $neon-red,
      5px 0 $neon-cyan;
  }
  50% {
    opacity: 0.25;
    clip-path: polygon(0 60%, 100% 60%, 100% 75%, 0 75%);
    transform: translateX(6px) skewX(2deg);
  }
  60% {
    opacity: 0.85;
    clip-path: polygon(0 15%, 100% 15%, 100% 40%, 0 40%);
    transform: translateX(-4px) skewX(-1deg);
    text-shadow: 
      2px 0 $neon-red,
      -2px 0 $neon-cyan;
  }
  70% {
    opacity: 0.4;
    clip-path: polygon(0 70%, 100% 70%, 100% 85%, 0 85%);
    transform: translateX(3px) skewX(1deg);
  }
  80% {
    opacity: 0.95;
    clip-path: polygon(0 25%, 100% 25%, 100% 55%, 0 55%);
    transform: translateX(-2px) skewX(-0.5deg);
    text-shadow: 
      -1px 0 $neon-red,
      1px 0 $neon-cyan;
  }
  90% {
    opacity: 0.8;
    clip-path: polygon(0 80%, 100% 80%, 100% 95%, 0 95%);
    transform: translateX(1px);
  }
  100% {
    opacity: 1;
    clip-path: polygon(0 0, 100% 0, 100% 100%, 0 100%);
    transform: translateX(0) skewX(0);
    text-shadow: none;
  }
}

// ============ GLITCH-OUT 关键帧 ============
@keyframes glitch-out {
  0% {
    opacity: 1;
    clip-path: polygon(0 0, 100% 0, 100% 100%, 0 100%);
    transform: translateX(0) scale(1);
    filter: blur(0);
  }
  15% {
    opacity: 0.8;
    clip-path: polygon(0 20%, 100% 20%, 100% 30%, 0 30%);
    transform: translateX(-10px) scale(1.02);
    text-shadow: 
      3px 0 $neon-red,
      -3px 0 $neon-cyan;
    filter: blur(1px);
  }
  30% {
    opacity: 0.5;
    clip-path: polygon(0 50%, 100% 50%, 100% 65%, 0 65%);
    transform: translateX(8px) scale(0.98);
    text-shadow: 
      -4px 0 $neon-red,
      4px 0 $neon-cyan;
  }
  45% {
    opacity: 0.3;
    clip-path: polygon(0 10%, 100% 10%, 100% 40%, 0 40%);
    transform: translateX(-6px) scale(1.01);
    filter: blur(2px);
  }
  60% {
    opacity: 0.15;
    clip-path: polygon(0 60%, 100% 60%, 100% 80%, 0 80%);
    transform: translateX(4px) scale(0.99);
    text-shadow: 
      2px 0 $neon-red,
      -2px 0 $neon-cyan;
  }
  75% {
    opacity: 0.05;
    clip-path: polygon(0 5%, 100% 5%, 100% 25%, 0 25%);
    transform: translateX(-2px) scale(1.005);
    filter: blur(3px);
  }
  90% {
    opacity: 0.02;
    clip-path: polygon(0 70%, 100% 70%, 100% 90%, 0 90%);
    transform: translateX(1px) scale(0.995);
  }
  100% {
    opacity: 0;
    clip-path: polygon(0 0, 100% 0, 100% 0, 0 0);
    transform: translateX(0) scale(0.9);
    filter: blur(4px);
  }
}

// ============ 响应式 ============
@keyframes error-shake {
  0%, 100% { transform: translateX(0); }
  20% { transform: translateX(-8px); }
  40% { transform: translateX(8px); }
  60% { transform: translateX(-4px); }
  80% { transform: translateX(4px); }
}

@media (max-width: 480px) {
  .auth-card {
    padding: 40px 24px;
  }
  
  .rope-hint {
    font-size: 9px;
    letter-spacing: 3px;
  }
  
  .ring-handle {
    width: 48px;
    height: 48px;
  }
  
  .beam-rope {
    height: 100px;
  }
}
</style>
