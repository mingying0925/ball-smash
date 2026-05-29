<template>
  <div class="cyber-hud">
    <div class="hud-grid-bg"></div>
    <div class="hud-scanline"></div>

    <div class="hud-header">
      <div class="header-deco-line"></div>
      <h1 class="hud-title">PERSONAL CENTER</h1>
      <span class="hud-subtitle">// 个人控制台</span>
      <div class="header-deco-line"></div>
    </div>

    <div class="hud-layout">
      <aside class="hud-left">
        <div class="cyber-card avatar-card">
          <div class="card-corner tl"></div>
          <div class="card-corner tr"></div>
          <div class="card-corner bl"></div>
          <div class="card-corner br"></div>
          <div class="card-header-bar">
            <span class="bar-dot"></span>
            <span class="bar-label">IDENTITY</span>
          </div>

          <div
            class="avatar-wrapper"
            :class="{ 'vip-frame': userStore.isMember, 'normal-frame': !userStore.isMember }"
            @click="triggerUpload"
          >
            <img
              v-if="avatarUrl"
              :src="avatarUrl"
              alt="avatar"
              class="avatar-img"
            />
            <div v-else class="avatar-placeholder">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="avatar-icon">
                <path d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z" />
              </svg>
            </div>
            <div class="avatar-hover-mask">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="upload-icon">
                <path d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5m-13.5-9L12 3m0 0l4.5 4.5M12 3v13.5" />
              </svg>
              <span>上传 / 更换</span>
            </div>
            <input
              ref="fileInputRef"
              type="file"
              accept="image/*"
              class="avatar-file-input"
              @change="handleAvatarChange"
            />
            <div v-if="userStore.isMember" class="vip-badge">[ VIP ]</div>
          </div>

          <div class="user-identity">
            <h2 class="username">{{ userStore.username }}</h2>
            <span class="role-tag" :class="userStore.isMember ? 'role-vip' : 'role-normal'">
              {{ userStore.isMember ? 'PRO MEMBER' : 'STANDARD' }}
            </span>
          </div>
        </div>

        <div class="cyber-card stats-card">
          <div class="card-corner tl"></div>
          <div class="card-corner tr"></div>
          <div class="card-corner bl"></div>
          <div class="card-corner br"></div>
          <div class="card-header-bar">
            <span class="bar-dot"></span>
            <span class="bar-label">COMBAT DATA</span>
          </div>

          <div class="stats-grid">
            <div class="stat-block">
              <div class="stat-value">{{ userStore.userInfo?.bookingCount || 0 }}</div>
              <div class="stat-label">累计预约</div>
              <div class="stat-deco-line"></div>
            </div>
            <div class="stat-block">
              <div class="stat-value">LV.{{ userStore.memberLevel }}</div>
              <div class="stat-label">会员等级</div>
              <div class="stat-deco-line"></div>
            </div>
          </div>

          <div class="energy-bar-section" v-if="!userStore.isMember">
            <div class="energy-label">
              <span>UPGRADE PROGRESS</span>
              <span class="energy-pct">{{ Math.min(((userStore.userInfo?.bookingCount || 0) / 10) * 100, 100).toFixed(0) }}%</span>
            </div>
            <div class="energy-bar-track">
              <div
                class="energy-bar-fill"
                :style="{ width: Math.min(((userStore.userInfo?.bookingCount || 0) / 10) * 100, 100) + '%' }"
              >
                <div class="energy-segments"></div>
              </div>
            </div>
            <div class="energy-hint">再预约 {{ 10 - (userStore.userInfo?.bookingCount || 0) }} 次可升级 VIP</div>
          </div>

          <div class="energy-bar-section" v-else>
            <div class="energy-label">
              <span>MEMBER STATUS</span>
              <span class="energy-pct vip">ACTIVE</span>
            </div>
            <div class="energy-bar-track">
              <div class="energy-bar-fill vip-fill" style="width: 100%">
                <div class="energy-segments"></div>
              </div>
            </div>
          </div>
        </div>
      </aside>

      <main class="hud-right">
        <div class="cyber-card form-card">
          <div class="card-corner tl"></div>
          <div class="card-corner tr"></div>
          <div class="card-corner bl"></div>
          <div class="card-corner br"></div>

          <div class="cyber-tabs">
            <button
              class="cyber-tab"
              :class="{ active: activeTab === 'profile' }"
              @click="activeTab = 'profile'"
            >
              <span class="tab-text">个人资料</span>
              <span class="tab-indicator"></span>
            </button>
            <button
              class="cyber-tab"
              :class="{ active: activeTab === 'password' }"
              @click="activeTab = 'password'"
            >
              <span class="tab-text">修改密码</span>
              <span class="tab-indicator"></span>
            </button>
            <button
              class="cyber-tab danger-tab"
              :class="{ active: activeTab === 'danger' }"
              @click="activeTab = 'danger'"
            >
              <span class="tab-text">危险区域</span>
              <span class="tab-indicator"></span>
            </button>
            <div class="tab-divider"></div>
          </div>

          <div class="tab-content" v-show="activeTab === 'profile'">
            <el-form
              ref="profileFormRef"
              :model="profileForm"
              :rules="profileRules"
              label-width="100px"
              class="cyber-form"
            >
              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 用户名
                </div>
                <div class="form-field disabled-field">
                  <input type="text" :value="profileForm.username" disabled class="cyber-input disabled" />
                  <span class="field-lock">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                      <path d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" />
                    </svg>
                  </span>
                </div>
              </div>
              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 手机号
                </div>
                <div class="form-field disabled-field">
                  <input type="text" :value="profileForm.phone" disabled class="cyber-input disabled" />
                  <span class="field-lock">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                      <path d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" />
                    </svg>
                  </span>
                </div>
              </div>
              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 邮箱
                </div>
                <div class="form-field">
                  <input
                    v-model="profileForm.email"
                    placeholder="请输入邮箱地址"
                    class="cyber-input"
                  />
                </div>
              </div>
              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 性别
                </div>
                <div class="form-field">
                  <div class="cyber-radio-group">
                    <label
                      class="cyber-radio"
                      :class="{ active: profileForm.gender === 0 }"
                      @click="profileForm.gender = 0"
                    >
                      <span class="radio-dot"></span>
                      <span>保密</span>
                    </label>
                    <label
                      class="cyber-radio"
                      :class="{ active: profileForm.gender === 1 }"
                      @click="profileForm.gender = 1"
                    >
                      <span class="radio-dot"></span>
                      <span>男</span>
                    </label>
                    <label
                      class="cyber-radio"
                      :class="{ active: profileForm.gender === 2 }"
                      @click="profileForm.gender = 2"
                    >
                      <span class="radio-dot"></span>
                      <span>女</span>
                    </label>
                  </div>
                </div>
              </div>
              <div class="form-actions">
                <button class="cyber-submit-btn" :disabled="profileLoading" @click="updateProfile">
                  <span v-if="profileLoading" class="btn-loading"></span>
                  <span v-else>保存修改</span>
                </button>
              </div>
            </el-form>
          </div>

          <div class="tab-content" v-show="activeTab === 'password'">
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
              class="cyber-form"
            >
              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 原密码
                </div>
                <div class="form-field">
                  <input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    placeholder="请输入原密码"
                    class="cyber-input"
                  />
                </div>
              </div>
              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 新密码
                </div>
                <div class="form-field">
                  <input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码（6-20位，需含字母和数字）"
                    class="cyber-input"
                  />
                </div>
              </div>
              <div class="form-row">
                <div class="form-label">
                  <span class="label-deco">></span> 确认密码
                </div>
                <div class="form-field">
                  <input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    class="cyber-input"
                  />
                </div>
              </div>
              <div class="form-actions">
                <button class="cyber-submit-btn" :disabled="passwordLoading" @click="updatePassword">
                  <span v-if="passwordLoading" class="btn-loading"></span>
                  <span v-else>修改密码</span>
                </button>
              </div>
            </el-form>
          </div>

          <div class="tab-content" v-show="activeTab === 'danger'">
            <div class="danger-zone">
              <div class="danger-zone-header">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="danger-zone-icon">
                  <path d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                </svg>
                <h3>危险区域</h3>
                <p>以下操作不可逆，请谨慎执行</p>
              </div>

              <div class="danger-item">
                <div class="danger-item-info">
                  <h4>注销账号</h4>
                  <p>永久删除您的账号及所有关联数据，包括个人资料、预约记录、会员权益等。此操作不可恢复。</p>
                </div>
                <button class="cyber-danger-btn" @click="goToDeleteAccount">
                  注销账号
                </button>
              </div>

              <div class="danger-item dev-only-item" v-if="isLocalhost">
                <div class="danger-item-info">
                  <h4>🛠️ 清空所有用户（开发专用）</h4>
                  <p>仅本地开发环境可用。清空所有用户账号及关联的预约、穿线订单、会员记录。此操作不可恢复。</p>
                </div>
                <button class="cyber-danger-btn dev-btn" @click="clearAllUsers">
                  清空所有用户
                </button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { updateUserInfo, changePassword, clearAllUsersDev } from '@/api/user'
import { ElMessage } from 'element-plus'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const isLocalhost = computed(() => {
  return window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1'
})

const activeTab = ref('profile')
const profileLoading = ref(false)
const passwordLoading = ref(false)
const avatarUrl = ref('')
const fileInputRef = ref(null)

const profileFormRef = ref(null)
const passwordFormRef = ref(null)

const profileForm = reactive({
  username: '',
  phone: '',
  email: '',
  gender: 0
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const profileRules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d).+$/, message: '密码需包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function triggerUpload() {
  fileInputRef.value?.click()
}

function handleAvatarChange(e) {
  const file = e.target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 5MB')
    return
  }
  const reader = new FileReader()
  reader.onload = (ev) => {
    avatarUrl.value = ev.target.result
    ElMessage.success('头像已更新（本地预览）')
  }
  reader.readAsDataURL(file)
  e.target.value = ''
}

async function updateProfile() {
  if (!profileFormRef.value) return
  try {
    await profileFormRef.value.validate()
    profileLoading.value = true
    await updateUserInfo({
      email: profileForm.email,
      gender: profileForm.gender
    })
    userStore.updateUserInfo({
      email: profileForm.email,
      gender: profileForm.gender
    })
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('更新资料失败:', error)
  } finally {
    profileLoading.value = false
  }
}

async function updatePassword() {
  if (!passwordFormRef.value) return
  try {
    await passwordFormRef.value.validate()
    passwordLoading.value = true
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    passwordLoading.value = false
  }
}

function goToDeleteAccount() {
  router.push('/profile/delete-account')
}

async function clearAllUsers() {
  try {
    await ElMessageBox.confirm(
      '此操作将清空所有用户账号及关联数据（预约、穿线订单、会员记录），且不可恢复！确定继续？',
      '⚠️ 危险操作',
      {
        confirmButtonText: '确定清空',
        cancelButtonText: '取消',
        type: 'error',
        confirmButtonClass: 'el-button--danger'
      }
    )
    const res = await clearAllUsersDev()
    if (res.success) {
      ElMessage.success(`已清空：${res.data.deletedUsers} 个用户、${res.data.deletedBookings} 条预约、${res.data.deletedStringingOrders} 条穿线订单、${res.data.deletedUpgradeRecords} 条会员记录`)
      userStore.logout()
      router.push('/login')
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('清空用户失败:', e)
    }
  }
}

watch(() => userStore.userInfo, (info) => {
  if (info) {
    profileForm.username = info.username || ''
    profileForm.phone = info.phone || ''
    profileForm.email = info.email || ''
    profileForm.gender = info.gender || 0
    if (info.avatar) {
      avatarUrl.value = info.avatar
    }
  }
}, { immediate: true })

onMounted(async () => {
  if (!userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }
})
</script>

<style lang="scss" scoped>
$neon-green: #ccff00;
$neon-blue: #00f3ff;
$neon-red: #ff3366;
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

@keyframes vip-glow-breathe {
  0%, 100% {
    box-shadow: 0 0 15px rgba(204, 255, 0, 0.4), inset 0 0 10px rgba(204, 255, 0, 0.2);
  }
  50% {
    box-shadow: 0 0 30px rgba(204, 255, 0, 0.6), inset 0 0 20px rgba(204, 255, 0, 0.35);
  }
}

@keyframes energy-shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

@keyframes dot-blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

@keyframes loading-spin {
  to { transform: rotate(360deg); }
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
    linear-gradient(rgba(204, 255, 0, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(204, 255, 0, 0.03) 1px, transparent 1px);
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
    background: linear-gradient(180deg, transparent, rgba(204, 255, 0, 0.06), transparent);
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
    background: linear-gradient(90deg, transparent, $neon-green, $border-color);
  }
  &:last-child {
    background: linear-gradient(90deg, $border-color, $neon-green, transparent);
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
  display: grid;
  grid-template-columns: 340px 1fr;
  gap: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.cyber-card {
  position: relative;
  background: $dark-card;
  border: 1px solid $border-color;
  padding: 24px;
  clip-path: polygon(
    0 12px, 12px 0, calc(100% - 12px) 0, 100% 12px,
    100% calc(100% - 12px), calc(100% - 12px) 100%, 12px 100%, 0 calc(100% - 12px)
  );
}

.card-corner {
  position: absolute;
  width: 6px;
  height: 6px;
  background: $neon-green;
  box-shadow: 0 0 8px rgba(204, 255, 0, 0.6);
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
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.bar-dot {
  width: 6px;
  height: 6px;
  background: $neon-green;
  box-shadow: 0 0 6px rgba(204, 255, 0, 0.8);
  animation: dot-blink 2s ease-in-out infinite;
}

.bar-label {
  font-family: 'Russo One', sans-serif;
  font-size: 11px;
  color: $text-muted;
  letter-spacing: 0.2em;
}

.avatar-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}

.avatar-wrapper {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 8px 0 20px;
  cursor: pointer;
  border-radius: 50%;
  overflow: visible;
  transition: transform 0.3s ease;

  &.normal-frame {
    border: 2px solid #333;
    .avatar-img,
    .avatar-placeholder {
      border-radius: 50%;
    }
  }

  &.vip-frame {
    border: 2px solid $neon-green;
    animation: vip-glow-breathe 2.5s ease-in-out infinite;
    .avatar-img,
    .avatar-placeholder {
      border-radius: 50%;
    }
  }

  &:hover {
    transform: scale(1.03);
  }
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.04);
  display: flex;
  align-items: center;
  justify-content: center;
  .avatar-icon {
    width: 48px;
    height: 48px;
    color: $text-muted;
  }
}

.avatar-hover-mask {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  opacity: 0;
  transition: opacity 0.25s ease;
  .upload-icon {
    width: 28px;
    height: 28px;
    color: $neon-green;
    filter: drop-shadow(0 0 6px rgba(204, 255, 0, 0.5));
  }
  span {
    font-size: 11px;
    color: $neon-green;
    font-family: 'Courier New', monospace;
    letter-spacing: 0.05em;
  }
  .avatar-wrapper:hover & {
    opacity: 1;
  }
}

.avatar-file-input {
  position: absolute;
  width: 0;
  height: 0;
  opacity: 0;
  pointer-events: none;
}

.vip-badge {
  position: absolute;
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%);
  background: #0a0a0a;
  color: $neon-green;
  font-family: 'Russo One', sans-serif;
  font-size: 10px;
  letter-spacing: 0.15em;
  padding: 2px 10px;
  border: 1px solid $neon-green;
  box-shadow: 0 0 10px rgba(204, 255, 0, 0.3);
  white-space: nowrap;
  z-index: 3;
}

.user-identity {
  text-align: center;
  .username {
    font-family: 'Russo One', sans-serif;
    font-size: 20px;
    color: $text-primary;
    margin: 0 0 8px;
    letter-spacing: 0.05em;
  }
}

.role-tag {
  display: inline-block;
  font-family: 'Courier New', monospace;
  font-size: 11px;
  letter-spacing: 0.15em;
  padding: 3px 14px;
  &.role-normal {
    background: rgba(255, 255, 255, 0.04);
    border: 1px solid #444;
    color: $text-muted;
  }
  &.role-vip {
    background: rgba(204, 255, 0, 0.08);
    border: 1px solid rgba(204, 255, 0, 0.4);
    color: $neon-green;
    text-shadow: 0 0 8px rgba(204, 255, 0, 0.4);
  }
}

.stats-card {
  padding: 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}

.stat-block {
  text-align: center;
  padding: 16px 8px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.04);
  position: relative;
  clip-path: polygon(0 6px, 6px 0, calc(100% - 6px) 0, 100% 6px, 100% calc(100% - 6px), calc(100% - 6px) 100%, 6px 100%, 0 calc(100% - 6px));

  .stat-value {
    font-family: 'Russo One', sans-serif;
    font-size: 32px;
    color: $neon-green;
    text-shadow: 0 0 15px rgba(204, 255, 0, 0.3);
    line-height: 1.2;
  }

  .stat-label {
    font-size: 11px;
    color: $text-muted;
    margin-top: 6px;
    letter-spacing: 0.1em;
    text-transform: uppercase;
  }

  .stat-deco-line {
    position: absolute;
    bottom: 0;
    left: 20%;
    right: 20%;
    height: 2px;
    background: linear-gradient(90deg, transparent, rgba(204, 255, 0, 0.3), transparent);
  }
}

.energy-bar-section {
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.04);
}

.energy-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-family: 'Courier New', monospace;
  font-size: 11px;
  color: $text-muted;
  letter-spacing: 0.1em;

  .energy-pct {
    color: $neon-green;
    font-family: 'Russo One', sans-serif;
    font-size: 13px;
    &.vip {
      text-shadow: 0 0 8px rgba(204, 255, 0, 0.5);
    }
  }
}

.energy-bar-track {
  height: 18px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
  position: relative;
  overflow: hidden;
  clip-path: polygon(0 0, calc(100% - 8px) 0, 100% 8px, 100% 100%, 8px 100%, 0 calc(100% - 8px));
}

.energy-bar-fill {
  height: 100%;
  position: relative;
  background: linear-gradient(90deg, rgba(204, 255, 0, 0.7), rgba(204, 255, 0, 0.9));
  transition: width 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  transform: skewX(-15deg);
  transform-origin: left center;

  &.vip-fill {
    background: linear-gradient(90deg, rgba(204, 255, 0, 0.8), $neon-green);
    box-shadow: 0 0 20px rgba(204, 255, 0, 0.4);
  }

  .energy-segments {
    position: absolute;
    inset: 0;
    background: repeating-linear-gradient(
      90deg,
      transparent,
      transparent 8px,
      rgba(0, 0, 0, 0.25) 8px,
      rgba(0, 0, 0, 0.25) 10px
    );
  }

  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background: linear-gradient(
      90deg,
      transparent 0%,
      rgba(255, 255, 255, 0.15) 50%,
      transparent 100%
    );
    background-size: 200% 100%;
    animation: energy-shimmer 2s linear infinite;
  }
}

.energy-hint {
  font-size: 11px;
  color: $text-muted;
  margin-top: 8px;
  font-family: 'Courier New', monospace;
  letter-spacing: 0.03em;
}

.form-card {
  min-height: 500px;
}

.cyber-tabs {
  display: flex;
  align-items: stretch;
  gap: 0;
  margin-bottom: 32px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  position: relative;
}

.cyber-tab {
  position: relative;
  background: transparent;
  border: none;
  color: $text-muted;
  font-family: 'Russo One', sans-serif;
  font-size: 14px;
  letter-spacing: 0.08em;
  padding: 12px 28px;
  cursor: pointer;
  transition: color 0.3s ease;
  outline: none;

  .tab-text {
    position: relative;
    z-index: 1;
  }

  .tab-indicator {
    position: absolute;
    bottom: -1px;
    left: 0;
    right: 0;
    height: 2px;
    background: $neon-green;
    box-shadow: 0 0 10px rgba(204, 255, 0, 0.5);
    transform: scaleX(0);
    transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  }

  &:hover {
    color: $text-secondary;
  }

  &.active {
    color: $neon-green;
    text-shadow: 0 0 12px rgba(204, 255, 0, 0.4);
    .tab-indicator {
      transform: scaleX(1);
    }
  }
}

.tab-divider {
  flex: 1;
}

.tab-content {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: translateY(0); }
}

.cyber-form {
  max-width: 520px;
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
    color: $neon-green;
    margin-right: 4px;
    font-weight: bold;
  }
}

.form-field {
  position: relative;

  &.disabled-field {
    .cyber-input {
      color: $text-muted;
      cursor: not-allowed;
      opacity: 0.5;
    }
  }
}

.field-lock {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: $text-muted;
  opacity: 0.5;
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
    border-bottom-color: $neon-green;
    box-shadow: 0 2px 12px rgba(204, 255, 0, 0.15), inset 0 -1px 0 $neon-green;
  }

  &.disabled {
    pointer-events: none;
  }
}

.cyber-radio-group {
  display: flex;
  gap: 12px;
}

.cyber-radio {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid #333;
  transition: all 0.25s ease;
  font-size: 13px;
  color: $text-muted;
  clip-path: polygon(0 4px, 4px 0, calc(100% - 4px) 0, 100% 4px, 100% calc(100% - 4px), calc(100% - 4px) 100%, 4px 100%, 0 calc(100% - 4px));

  .radio-dot {
    width: 8px;
    height: 8px;
    border: 2px solid #555;
    transition: all 0.25s ease;
    position: relative;
  }

  &:hover {
    border-color: #555;
    color: $text-secondary;
  }

  &.active {
    border-color: $neon-green;
    color: $neon-green;
    background: rgba(204, 255, 0, 0.05);

    .radio-dot {
      border-color: $neon-green;
      background: $neon-green;
      box-shadow: 0 0 6px rgba(204, 255, 0, 0.6);
    }
  }
}

.form-actions {
  margin-top: 36px;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.04);
}

.cyber-submit-btn {
  position: relative;
  background: $neon-green;
  color: $dark-bg;
  font-family: 'Russo One', sans-serif;
  font-size: 14px;
  letter-spacing: 0.1em;
  border: none;
  padding: 14px 40px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  clip-path: polygon(0 6px, 6px 0, calc(100% - 6px) 0, 100% 6px, 100% calc(100% - 6px), calc(100% - 6px) 100%, 6px 100%, 0 calc(100% - 6px));
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    inset: -2px;
    background: linear-gradient(135deg, transparent 40%, rgba(255, 255, 255, 0.3) 50%, transparent 60%);
    background-size: 200% 200%;
    animation: energy-shimmer 2.5s linear infinite;
    z-index: 0;
  }

  span {
    position: relative;
    z-index: 1;
  }

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 8px 30px rgba(204, 255, 0, 0.4), 0 0 60px rgba(204, 255, 0, 0.15);
  }

  &:active {
    transform: translateY(-1px);
    box-shadow: 0 4px 15px rgba(204, 255, 0, 0.3);
  }

  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
  }
}

.btn-loading {
  display: inline-block;
  width: 18px;
  height: 18px;
  border: 2px solid rgba(10, 10, 10, 0.3);
  border-top-color: $dark-bg;
  border-radius: 50%;
  animation: loading-spin 0.6s linear infinite;
}

:deep(.el-form-item) {
  margin-bottom: 0;
}

:deep(.el-form-item__error) {
  font-size: 11px;
  color: #ff3366;
  padding-top: 4px;
  font-family: 'Courier New', monospace;
}

.danger-tab {
  .tab-indicator {
    background: $neon-red !important;
    box-shadow: 0 0 10px rgba(255, 51, 102, 0.5) !important;
  }

  &.active {
    color: $neon-red !important;
    text-shadow: 0 0 12px rgba(255, 51, 102, 0.4) !important;
  }
}

.danger-zone {
  max-width: 520px;
}

.danger-zone-header {
  text-align: center;
  margin-bottom: 28px;
  padding-bottom: 20px;
  border-bottom: 1px solid rgba(255, 51, 102, 0.1);

  .danger-zone-icon {
    width: 36px;
    height: 36px;
    color: $neon-red;
    margin-bottom: 12px;
  }

  h3 {
    font-family: 'Russo One', sans-serif;
    font-size: 18px;
    color: $neon-red;
    margin: 0 0 6px;
    letter-spacing: 0.08em;
  }

  p {
    font-size: 12px;
    color: $text-muted;
    margin: 0;
    font-family: 'Courier New', monospace;
  }
}

.danger-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px;
  background: rgba(255, 51, 102, 0.03);
  border: 1px solid rgba(255, 51, 102, 0.12);
  transition: all 0.25s ease;

  &:hover {
    border-color: rgba(255, 51, 102, 0.25);
    background: rgba(255, 51, 102, 0.05);
  }

  .danger-item-info {
    flex: 1;

    h4 {
      font-family: 'Russo One', sans-serif;
      font-size: 14px;
      color: $text-primary;
      margin: 0 0 6px;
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

.cyber-danger-btn {
  font-family: 'Russo One', sans-serif;
  font-size: 12px;
  letter-spacing: 0.1em;
  border: 1px solid rgba(255, 51, 102, 0.4);
  background: rgba(255, 51, 102, 0.1);
  color: $neon-red;
  padding: 10px 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  clip-path: polygon(0 4px, 4px 0, calc(100% - 4px) 0, 100% 4px, 100% calc(100% - 4px), calc(100% - 4px) 100%, 4px 100%, 0 calc(100% - 4px));
  white-space: nowrap;

  &:hover {
    background: rgba(255, 51, 102, 0.2);
    box-shadow: 0 0 20px rgba(255, 51, 102, 0.2);
    transform: translateY(-2px);
  }
}

.dev-only-item {
  border-color: rgba(255, 170, 0, 0.2) !important;
  background: rgba(255, 170, 0, 0.03) !important;

  &:hover {
    border-color: rgba(255, 170, 0, 0.35) !important;
    background: rgba(255, 170, 0, 0.06) !important;
  }

  .dev-btn {
    border-color: rgba(255, 170, 0, 0.4);
    background: rgba(255, 170, 0, 0.1);
    color: #ffaa00;

    &:hover {
      background: rgba(255, 170, 0, 0.2);
      box-shadow: 0 0 20px rgba(255, 170, 0, 0.2);
    }
  }
}

@media (max-width: 900px) {
  .hud-layout {
    grid-template-columns: 1fr;
  }

  .hud-header {
    flex-wrap: wrap;
    justify-content: center;
    text-align: center;
  }

  .header-deco-line {
    display: none;
  }

  .stats-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 480px) {
  .cyber-hud {
    padding: 12px;
  }

  .hud-title {
    font-size: 20px;
  }

  .cyber-radio-group {
    flex-wrap: wrap;
  }

  .avatar-wrapper {
    width: 100px;
    height: 100px;
  }
}
</style>
