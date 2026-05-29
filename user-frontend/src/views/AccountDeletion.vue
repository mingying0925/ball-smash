<template>
  <div class="cyber-hud">
    <div class="hud-grid-bg"></div>
    <div class="hud-scanline"></div>

    <div class="hud-header">
      <div class="header-deco-line"></div>
      <h1 class="hud-title danger">ACCOUNT TERMINATION</h1>
      <span class="hud-subtitle">// 账号注销协议</span>
      <div class="header-deco-line"></div>
    </div>

    <div class="hud-layout">
      <div class="cyber-card main-card">
        <div class="card-corner tl"></div>
        <div class="card-corner tr"></div>
        <div class="card-corner bl"></div>
        <div class="card-corner br"></div>

        <div class="card-header-bar">
          <span class="bar-dot danger"></span>
          <span class="bar-label">SELF-DESTRUCT SEQUENCE</span>
        </div>

        <div class="step-indicator">
          <div
            v-for="(step, index) in steps"
            :key="index"
            class="step-node"
            :class="{
              active: currentStep === index,
              completed: currentStep > index
            }"
          >
            <div class="step-circle">
              <svg v-if="currentStep > index" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" class="check-icon">
                <path d="M5 13l4 4L19 7" />
              </svg>
              <span v-else>{{ index + 1 }}</span>
            </div>
            <span class="step-label">{{ step }}</span>
            <div v-if="index < steps.length - 1" class="step-line" :class="{ filled: currentStep > index }"></div>
          </div>
        </div>

        <transition name="step-fade" mode="out-in">
          <div v-if="currentStep === 0" key="warning" class="step-content">
            <div class="warning-banner">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="warning-icon">
                <path d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
              </svg>
              <div class="warning-text">
                <h3>危险操作警告</h3>
                <p>您正在申请永久注销账号，此操作不可逆。请务必仔细阅读以下内容。</p>
              </div>
            </div>

            <div class="consequence-list">
              <div class="consequence-item">
                <div class="consequence-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path d="M20.25 6.375c0 2.278-3.694 4.125-8.25 4.125S3.75 8.653 3.75 6.375m16.5 0c0-2.278-3.694-4.125-8.25-4.125S3.75 4.097 3.75 6.375m16.5 0v11.25c0 2.278-3.694 4.125-8.25 4.125s-8.25-1.847-8.25-4.125V6.375m16.5 0v3.75m-16.5-3.75v3.75m16.5 0v3.75C20.25 16.153 16.556 18 12 18s-8.25-1.847-8.25-4.125v-3.75m16.5 0c0 2.278-3.694 4.125-8.25 4.125s-8.25-1.847-8.25-4.125" />
                  </svg>
                </div>
                <div class="consequence-text">
                  <h4>个人资料清除</h4>
                  <p>用户名、手机号、邮箱、头像等所有个人信息将被永久删除</p>
                </div>
              </div>
              <div class="consequence-item">
                <div class="consequence-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path d="M6.75 3v2.25M17.25 3v2.25M3 18.75V7.5a2.25 2.25 0 012.25-2.25h13.5A2.25 2.25 0 0121 7.5v11.25m-18 0A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75m-18 0v-7.5A2.25 2.25 0 015.25 9h13.5A2.25 2.25 0 0121 11.25v7.5" />
                  </svg>
                </div>
                <div class="consequence-text">
                  <h4>预约记录清空</h4>
                  <p>所有场地预约记录、穿线服务订单将被永久删除且无法恢复</p>
                </div>
              </div>
              <div class="consequence-item">
                <div class="consequence-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path d="M9.813 15.904L9 18.75l-.813-2.846a4.5 4.5 0 00-3.09-3.09L2.25 12l2.846-.813a4.5 4.5 0 003.09-3.09L9 5.25l.813 2.846a4.5 4.5 0 003.09 3.09L15.75 12l-2.846.813a4.5 4.5 0 00-3.09 3.09zM18.259 8.715L18 9.75l-.259-1.035a3.375 3.375 0 00-2.455-2.456L14.25 6l1.036-.259a3.375 3.375 0 002.455-2.456L18 2.25l.259 1.035a3.375 3.375 0 002.455 2.456L21.75 6l-1.036.259a3.375 3.375 0 00-2.455 2.456zM16.894 20.567L16.5 21.75l-.394-1.183a2.25 2.25 0 00-1.423-1.423L13.5 18.75l1.183-.394a2.25 2.25 0 001.423-1.423l.394-1.183.394 1.183a2.25 2.25 0 001.423 1.423l1.183.394-1.183.394a2.25 2.25 0 00-1.423 1.423z" />
                  </svg>
                </div>
                <div class="consequence-text">
                  <h4>会员权益终止</h4>
                  <p>VIP 会员等级、积分等权益将即刻失效，不可转移或退还</p>
                </div>
              </div>
              <div class="consequence-item">
                <div class="consequence-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                  </svg>
                </div>
                <div class="consequence-text">
                  <h4>不可恢复</h4>
                  <p>注销完成后，所有数据将被彻底清除，无法通过任何方式恢复</p>
                </div>
              </div>
            </div>

            <div class="step-actions">
              <button class="cyber-btn cancel-btn" @click="goBack">
                <span>返回安全区</span>
              </button>
              <button class="cyber-btn danger-btn" @click="currentStep = 1">
                <span>我已了解，继续注销</span>
              </button>
            </div>
          </div>

          <div v-else-if="currentStep === 1" key="verify" class="step-content">
            <div class="verify-section">
              <div class="verify-header">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="shield-icon">
                  <path d="M9 12.75L11.25 15 15 9.75m-3-7.036A11.959 11.959 0 013.598 6 11.99 11.99 0 003 9.749c0 5.592 3.824 10.29 9 11.623 5.176-1.332 9-6.03 9-11.622 0-1.31-.21-2.571-.598-3.751h-.152c-3.196 0-6.1-1.248-8.25-3.285z" />
                </svg>
                <h3>身份验证</h3>
                <p>请输入您的登录密码以确认身份</p>
              </div>

              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 当前密码
                </div>
                <div class="form-field">
                  <input
                    v-model="password"
                    :type="showPassword ? 'text' : 'password'"
                    placeholder="请输入当前登录密码"
                    class="cyber-input"
                    @keyup.enter="verifyPassword"
                  />
                  <button class="toggle-password" @click="showPassword = !showPassword" type="button">
                    <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18">
                      <path d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                      <path d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                    </svg>
                    <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="18" height="18">
                      <path d="M3.98 8.223A10.477 10.477 0 001.934 12C3.226 16.338 7.244 19.5 12 19.5c.993 0 1.953-.138 2.863-.395M6.228 6.228A10.45 10.45 0 0112 4.5c4.756 0 8.773 3.162 10.065 7.498a10.523 10.523 0 01-4.293 5.774M6.228 6.228L3 3m3.228 3.228l3.65 3.65m7.894 7.894L21 21m-3.228-3.228l-3.65-3.65m0 0a3 3 0 10-4.243-4.243m4.242 4.242L9.88 9.88" />
                    </svg>
                  </button>
                </div>
              </div>

              <div v-if="verifyError" class="error-msg">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z" />
                </svg>
                {{ verifyError }}
              </div>

              <div class="step-actions">
                <button class="cyber-btn cancel-btn" @click="currentStep = 0; password = ''; verifyError = ''">
                  <span>上一步</span>
                </button>
                <button class="cyber-btn danger-btn" :disabled="!password || verifyLoading" @click="verifyPassword">
                  <span v-if="verifyLoading" class="btn-loading"></span>
                  <span v-else>验证身份</span>
                </button>
              </div>
            </div>
          </div>

          <div v-else-if="currentStep === 2" key="confirm" class="step-content">
            <div class="confirm-section">
              <div class="confirm-header">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="alert-icon">
                  <path d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                </svg>
                <h3>最终确认</h3>
                <p>此操作不可撤销，请输入 <span class="confirm-code">确认注销</span> 以继续</p>
              </div>

              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 请输入「确认注销」
                </div>
                <div class="form-field">
                  <input
                    v-model="confirmText"
                    type="text"
                    placeholder="请输入 确认注销"
                    class="cyber-input"
                    @keyup.enter="executeDeletion"
                  />
                </div>
              </div>

              <div class="final-warning">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="16" height="16">
                  <path d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                </svg>
                <span>点击「执行注销」后，您的账号将立即被永久删除，无法恢复！</span>
              </div>

              <div v-if="deleteError" class="error-msg">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z" />
                </svg>
                {{ deleteError }}
              </div>

              <div class="step-actions">
                <button class="cyber-btn cancel-btn" @click="currentStep = 1; confirmText = ''; deleteError = ''">
                  <span>上一步</span>
                </button>
                <button
                  class="cyber-btn danger-btn destructive"
                  :disabled="confirmText !== '确认注销' || deleteLoading"
                  @click="executeDeletion"
                >
                  <span v-if="deleteLoading" class="btn-loading"></span>
                  <span v-else>执行注销</span>
                </button>
              </div>
            </div>
          </div>

          <div v-else-if="currentStep === 3" key="success" class="step-content">
            <div class="success-section">
              <div class="success-icon-wrapper">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="success-icon">
                  <path d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
              <h3>账号已注销</h3>
              <p>您的账号及所有关联数据已被永久删除。</p>
              <p class="redirect-hint">{{ redirectCountdown }} 秒后自动返回首页...</p>
              <button class="cyber-btn primary-btn" @click="router.push('/')">
                <span>返回首页</span>
              </button>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { deleteAccount } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const steps = ['后果须知', '身份验证', '最终确认', '完成注销']
const currentStep = ref(0)

const password = ref('')
const showPassword = ref(false)
const verifyLoading = ref(false)
const verifyError = ref('')

const confirmText = ref('')
const deleteLoading = ref(false)
const deleteError = ref('')

const redirectCountdown = ref(5)
let countdownTimer = null

function goBack() {
  router.push('/profile')
}

async function verifyPassword() {
  if (!password.value) return
  verifyLoading.value = true
  verifyError.value = ''
  try {
    await deleteAccount({ step: 'verify', password: password.value })
    currentStep.value = 2
  } catch (error) {
    verifyError.value = error?.response?.data?.message || error?.message || '密码验证失败，请重试'
  } finally {
    verifyLoading.value = false
  }
}

async function executeDeletion() {
  if (confirmText.value !== '确认注销') return
  deleteLoading.value = true
  deleteError.value = ''
  try {
    await deleteAccount({ step: 'confirm', password: password.value })
    currentStep.value = 3
    startCountdown()
  } catch (error) {
    deleteError.value = error?.response?.data?.message || error?.message || '注销失败，请重试'
  } finally {
    deleteLoading.value = false
  }
}

function startCountdown() {
  redirectCountdown.value = 5
  countdownTimer = setInterval(() => {
    redirectCountdown.value--
    if (redirectCountdown.value <= 0) {
      clearInterval(countdownTimer)
      cleanupAndRedirect()
    }
  }, 1000)
}

async function cleanupAndRedirect() {
  userStore.userInfo = null
  userStore.token = ''
  localStorage.removeItem('token')
  router.push('/')
}

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style lang="scss" scoped>
$neon-green: #ccff00;
$neon-red: #ff3366;
$neon-red-dim: #cc2952;
$dark-bg: #0a0a0a;
$dark-surface: #1a1a1a;
$dark-card: #111111;
$dark-elevated: #202020;
$border-color: #333;
$text-primary: #ffffff;
$text-secondary: #a0a0a0;
$text-muted: #666666;

@keyframes scanline-move {
  0% { transform: translateY(-100%); }
  100% { transform: translateY(100vh); }
}

@keyframes dot-blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

@keyframes loading-spin {
  to { transform: rotate(360deg); }
}

@keyframes pulse-danger {
  0%, 100% { opacity: 0.6; }
  50% { opacity: 1; }
}

@keyframes success-scale {
  0% { transform: scale(0); opacity: 0; }
  60% { transform: scale(1.15); }
  100% { transform: scale(1); opacity: 1; }
}

@keyframes energy-shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

.cyber-hud {
  position: relative;
  min-height: 100vh;
  padding: 24px;
  overflow: hidden;
}

.hud-grid-bg {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  background-image:
    linear-gradient(rgba(255, 51, 102, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 51, 102, 0.02) 1px, transparent 1px);
  background-size: 40px 40px;
}

.hud-scanline {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
  &::before {
    content: '';
    position: absolute;
    left: 0;
    right: 0;
    height: 4px;
    background: linear-gradient(180deg, transparent, rgba(255, 51, 102, 0.06), transparent);
    animation: scanline-move 8s linear infinite;
  }
  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background: repeating-linear-gradient(
      0deg,
      transparent,
      transparent 2px,
      rgba(0, 0, 0, 0.05) 2px,
      rgba(0, 0, 0, 0.05) 4px
    );
  }
}

.hud-header {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 32px;
  padding: 0 8px;
}

.header-deco-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, $border-color, transparent);
  &:first-child {
    background: linear-gradient(90deg, transparent, $neon-red, $border-color);
  }
  &:last-child {
    background: linear-gradient(90deg, $border-color, $neon-red, transparent);
  }
}

.hud-title {
  font-family: 'Russo One', sans-serif;
  font-size: 28px;
  color: $neon-green;
  text-shadow: 0 0 20px rgba(204, 255, 0, 0.4), 0 0 40px rgba(204, 255, 0, 0.15);
  letter-spacing: 0.1em;
  white-space: nowrap;
  margin: 0;

  &.danger {
    color: $neon-red;
    text-shadow: 0 0 20px rgba(255, 51, 102, 0.4), 0 0 40px rgba(255, 51, 102, 0.15);
  }
}

.hud-subtitle {
  font-size: 13px;
  color: $text-muted;
  font-family: 'Courier New', monospace;
  white-space: nowrap;
}

.hud-layout {
  position: relative;
  z-index: 1;
  max-width: 760px;
  margin: 0 auto;
}

.cyber-card {
  position: relative;
  background: $dark-card;
  border: 1px solid $border-color;
  padding: 32px;
  clip-path: polygon(
    0 12px, 12px 0, calc(100% - 12px) 0, 100% 12px,
    100% calc(100% - 12px), calc(100% - 12px) 100%, 12px 100%, 0 calc(100% - 12px)
  );
}

.card-corner {
  position: absolute;
  width: 6px;
  height: 6px;
  background: $neon-red;
  box-shadow: 0 0 8px rgba(255, 51, 102, 0.6);
  z-index: 2;
  &.tl { top: 6px; left: 6px; }
  &.tr { top: 6px; right: 6px; }
  &.bl { bottom: 6px; left: 6px; }
  &.br { bottom: 6px; right: 6px; }
}

.card-header-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 28px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.bar-dot {
  width: 6px;
  height: 6px;
  background: $neon-green;
  box-shadow: 0 0 6px rgba(204, 255, 0, 0.8);
  animation: dot-blink 2s ease-in-out infinite;

  &.danger {
    background: $neon-red;
    box-shadow: 0 0 6px rgba(255, 51, 102, 0.8);
  }
}

.bar-label {
  font-family: 'Russo One', sans-serif;
  font-size: 11px;
  color: $text-muted;
  letter-spacing: 0.2em;
}

.step-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0;
  margin-bottom: 36px;
  padding: 0 20px;
}

.step-node {
  display: flex;
  align-items: center;
  gap: 0;
  position: relative;

  .step-circle {
    width: 36px;
    height: 36px;
    border: 2px solid #333;
    display: flex;
    align-items: center;
    justify-content: center;
    font-family: 'Russo One', sans-serif;
    font-size: 13px;
    color: $text-muted;
    background: rgba(255, 255, 255, 0.02);
    clip-path: polygon(0 4px, 4px 0, calc(100% - 4px) 0, 100% 4px, 100% calc(100% - 4px), calc(100% - 4px) 100%, 4px 100%, 0 calc(100% - 4px));
    transition: all 0.3s ease;
    flex-shrink: 0;

    .check-icon {
      width: 18px;
      height: 18px;
      color: $neon-green;
    }
  }

  .step-label {
    position: absolute;
    top: 44px;
    left: 50%;
    transform: translateX(-50%);
    font-size: 11px;
    color: $text-muted;
    font-family: 'Courier New', monospace;
    letter-spacing: 0.05em;
    white-space: nowrap;
    transition: color 0.3s ease;
  }

  .step-line {
    width: 60px;
    height: 2px;
    background: #333;
    margin: 0 8px;
    transition: background 0.3s ease;

    &.filled {
      background: $neon-green;
      box-shadow: 0 0 6px rgba(204, 255, 0, 0.3);
    }
  }

  &.active {
    .step-circle {
      border-color: $neon-red;
      color: $neon-red;
      background: rgba(255, 51, 102, 0.08);
      box-shadow: 0 0 12px rgba(255, 51, 102, 0.2);
    }
    .step-label {
      color: $neon-red;
    }
  }

  &.completed {
    .step-circle {
      border-color: $neon-green;
      background: rgba(204, 255, 0, 0.08);
    }
    .step-label {
      color: $neon-green;
    }
  }
}

.step-content {
  padding-top: 20px;
}

.step-fade-enter-active,
.step-fade-leave-active {
  transition: all 0.3s ease;
}

.step-fade-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.step-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.warning-banner {
  display: flex;
  gap: 16px;
  padding: 20px;
  background: rgba(255, 51, 102, 0.06);
  border: 1px solid rgba(255, 51, 102, 0.2);
  margin-bottom: 28px;
  clip-path: polygon(0 6px, 6px 0, calc(100% - 6px) 0, 100% 6px, 100% calc(100% - 6px), calc(100% - 6px) 100%, 6px 100%, 0 calc(100% - 6px));

  .warning-icon {
    width: 28px;
    height: 28px;
    color: $neon-red;
    flex-shrink: 0;
    animation: pulse-danger 2s ease-in-out infinite;
  }

  .warning-text {
    h3 {
      font-family: 'Russo One', sans-serif;
      font-size: 16px;
      color: $neon-red;
      margin: 0 0 8px;
      letter-spacing: 0.05em;
    }
    p {
      font-size: 13px;
      color: $text-secondary;
      margin: 0;
      line-height: 1.6;
    }
  }
}

.consequence-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 32px;
}

.consequence-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.04);
  transition: all 0.25s ease;

  &:hover {
    border-color: rgba(255, 51, 102, 0.15);
    background: rgba(255, 51, 102, 0.02);
  }

  .consequence-icon {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    background: rgba(255, 51, 102, 0.06);
    border: 1px solid rgba(255, 51, 102, 0.15);

    svg {
      width: 20px;
      height: 20px;
      color: $neon-red;
    }
  }

  .consequence-text {
    h4 {
      font-family: 'Russo One', sans-serif;
      font-size: 13px;
      color: $text-primary;
      margin: 0 0 4px;
      letter-spacing: 0.05em;
    }
    p {
      font-size: 12px;
      color: $text-muted;
      margin: 0;
      line-height: 1.5;
    }
  }
}

.verify-section,
.confirm-section {
  max-width: 480px;
  margin: 0 auto;
}

.verify-header,
.confirm-header {
  text-align: center;
  margin-bottom: 32px;

  .shield-icon,
  .alert-icon {
    width: 48px;
    height: 48px;
    color: $neon-red;
    margin-bottom: 16px;
  }

  .alert-icon {
    animation: pulse-danger 2s ease-in-out infinite;
  }

  h3 {
    font-family: 'Russo One', sans-serif;
    font-size: 20px;
    color: $text-primary;
    margin: 0 0 8px;
    letter-spacing: 0.05em;
  }

  p {
    font-size: 13px;
    color: $text-secondary;
    margin: 0;
    line-height: 1.6;
  }

  .confirm-code {
    color: $neon-red;
    font-family: 'Russo One', sans-serif;
    font-weight: bold;
    text-shadow: 0 0 8px rgba(255, 51, 102, 0.4);
  }
}

.form-row {
  margin-bottom: 24px;
}

.form-label {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  color: $text-muted;
  letter-spacing: 0.08em;
  margin-bottom: 8px;
  text-transform: uppercase;

  .label-deco {
    color: $neon-red;
    margin-right: 4px;
    font-weight: bold;
  }
}

.form-field {
  position: relative;
}

.cyber-input {
  width: 100%;
  background: rgba(255, 255, 255, 0.02);
  border: none;
  border-bottom: 1px solid #444;
  color: $text-primary;
  font-size: 14px;
  font-family: 'Inter', sans-serif;
  padding: 10px 12px;
  outline: none;
  transition: all 0.25s ease;
  border-radius: 0;

  &::placeholder {
    color: #555;
    font-size: 13px;
  }

  &:focus {
    background: rgba(255, 255, 255, 0.04);
    border-bottom-color: $neon-red;
    box-shadow: 0 2px 12px rgba(255, 51, 102, 0.15), inset 0 -1px 0 $neon-red;
  }
}

.toggle-password {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: $text-muted;
  cursor: pointer;
  padding: 4px;
  transition: color 0.2s ease;

  &:hover {
    color: $text-secondary;
  }
}

.error-msg {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: $neon-red;
  font-family: 'Courier New', monospace;
  margin-top: 8px;
  padding: 8px 12px;
  background: rgba(255, 51, 102, 0.06);
  border: 1px solid rgba(255, 51, 102, 0.15);
}

.final-warning {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(255, 51, 102, 0.08);
  border: 1px solid rgba(255, 51, 102, 0.25);
  margin-bottom: 24px;
  font-size: 12px;
  color: $neon-red;
  font-family: 'Courier New', monospace;
  letter-spacing: 0.03em;
  line-height: 1.5;

  svg {
    flex-shrink: 0;
    animation: pulse-danger 2s ease-in-out infinite;
  }
}

.step-actions {
  display: flex;
  gap: 16px;
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.04);
}

.cyber-btn {
  position: relative;
  font-family: 'Russo One', sans-serif;
  font-size: 13px;
  letter-spacing: 0.1em;
  border: none;
  padding: 14px 32px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  clip-path: polygon(0 6px, 6px 0, calc(100% - 6px) 0, 100% 6px, 100% calc(100% - 6px), calc(100% - 6px) 100%, 6px 100%, 0 calc(100% - 6px));
  overflow: hidden;

  span {
    position: relative;
    z-index: 1;
  }

  &:disabled {
    opacity: 0.4;
    cursor: not-allowed;
    transform: none !important;
    box-shadow: none !important;
  }
}

.cancel-btn {
  background: $dark-elevated;
  color: $text-secondary;
  border: 1px solid #444;

  &:hover:not(:disabled) {
    background: #2a2a2a;
    color: $text-primary;
    transform: translateY(-2px);
  }
}

.danger-btn {
  background: rgba(255, 51, 102, 0.15);
  color: $neon-red;
  border: 1px solid rgba(255, 51, 102, 0.4);

  &::before {
    content: '';
    position: absolute;
    inset: -2px;
    background: linear-gradient(135deg, transparent 40%, rgba(255, 51, 102, 0.2) 50%, transparent 60%);
    background-size: 200% 200%;
    animation: energy-shimmer 2.5s linear infinite;
    z-index: 0;
  }

  &:hover:not(:disabled) {
    background: rgba(255, 51, 102, 0.25);
    box-shadow: 0 8px 30px rgba(255, 51, 102, 0.3), 0 0 60px rgba(255, 51, 102, 0.1);
    transform: translateY(-2px);
  }

  &.destructive {
    background: $neon-red;
    color: $dark-bg;

    &::before {
      background: linear-gradient(135deg, transparent 40%, rgba(255, 255, 255, 0.3) 50%, transparent 60%);
      background-size: 200% 200%;
    }

    &:hover:not(:disabled) {
      background: #ff1a53;
      box-shadow: 0 8px 30px rgba(255, 51, 102, 0.5), 0 0 60px rgba(255, 51, 102, 0.2);
    }
  }
}

.primary-btn {
  background: $neon-green;
  color: $dark-bg;

  &::before {
    content: '';
    position: absolute;
    inset: -2px;
    background: linear-gradient(135deg, transparent 40%, rgba(255, 255, 255, 0.3) 50%, transparent 60%);
    background-size: 200% 200%;
    animation: energy-shimmer 2.5s linear infinite;
    z-index: 0;
  }

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 8px 30px rgba(204, 255, 0, 0.4), 0 0 60px rgba(204, 255, 0, 0.15);
  }
}

.btn-loading {
  display: inline-block;
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: currentColor;
  border-radius: 50%;
  animation: loading-spin 0.6s linear infinite;
}

.success-section {
  text-align: center;
  padding: 40px 0;

  .success-icon-wrapper {
    margin-bottom: 24px;
    animation: success-scale 0.5s cubic-bezier(0.34, 1.56, 0.64, 1) forwards;
  }

  .success-icon {
    width: 80px;
    height: 80px;
    color: $neon-green;
    filter: drop-shadow(0 0 20px rgba(204, 255, 0, 0.4));
  }

  h3 {
    font-family: 'Russo One', sans-serif;
    font-size: 24px;
    color: $neon-green;
    text-shadow: 0 0 20px rgba(204, 255, 0, 0.4);
    margin: 0 0 12px;
    letter-spacing: 0.1em;
  }

  p {
    font-size: 14px;
    color: $text-secondary;
    margin: 0 0 8px;
    line-height: 1.6;
  }

  .redirect-hint {
    font-family: 'Courier New', monospace;
    font-size: 12px;
    color: $text-muted;
    margin-top: 16px;
    margin-bottom: 28px;
  }
}

@media (max-width: 900px) {
  .hud-header {
    flex-wrap: wrap;
    justify-content: center;
    text-align: center;
  }

  .header-deco-line {
    display: none;
  }

  .step-indicator {
    padding: 0;
  }

  .step-node .step-line {
    width: 30px;
  }

  .step-node .step-label {
    font-size: 9px;
  }
}

@media (max-width: 480px) {
  .cyber-hud {
    padding: 12px;
  }

  .hud-title {
    font-size: 18px;
  }

  .cyber-card {
    padding: 20px;
  }

  .step-node .step-circle {
    width: 28px;
    height: 28px;
    font-size: 11px;
  }

  .step-node .step-line {
    width: 20px;
    margin: 0 4px;
  }

  .step-node .step-label {
    font-size: 8px;
    top: 36px;
  }

  .step-actions {
    flex-direction: column;
  }

  .consequence-item {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
