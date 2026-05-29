<template>
  <div class="page-container bg-dark-bg min-h-screen">
    <el-header class="header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <div class="logo-wrapper">
            <img src="@/assets/logo.png" alt="羽林·Smash" class="logo-img" />
          </div>
        </div>
        
        <el-menu
          :default-active="currentRoute"
          mode="horizontal"
          :ellipsis="false"
          class="nav-menu"
          router
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/booking">场地预约</el-menu-item>
          <el-menu-item index="/stringing">穿线服务</el-menu-item>
          <el-menu-item index="/coaches">教练团队</el-menu-item>
          <el-menu-item index="/lobby">战局大厅</el-menu-item>
          <el-menu-item index="/my-bookings" v-if="userStore.isLoggedIn">我的预约</el-menu-item>
        </el-menu>
        
        <div class="user-area">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click">
              <div class="user-info">
                <el-avatar :size="32" :icon="UserFilled" class="!bg-neon-green/20 !text-neon-green" />
                <span class="username">{{ userStore.username }}</span>
                <el-tag v-if="userStore.isMember" type="warning" size="small" class="!bg-yellow-500/20 !border-yellow-500 !text-yellow-500">会员</el-tag>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/profile')">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item @click="router.push('/my-bookings')">
                    <el-icon><Calendar /></el-icon>我的预约
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <button class="btn-login" @click="router.push('/login')">登录</button>
            <button class="btn-register" @click="router.push('/register')">注册</button>
          </template>
        </div>

        <button class="hamburger-btn" :class="{ active: mobileMenuOpen }" @click="toggleMobileMenu">
          <span></span>
          <span></span>
          <span></span>
        </button>
      </div>
    </el-header>

    <Transition name="mobile-menu">
      <div v-if="mobileMenuOpen" class="mobile-menu-overlay" @click="closeMobileMenu">
        <div class="mobile-menu-panel" @click.stop>
          <div class="mobile-menu-header">
            <div class="mobile-menu-logo">
              <img src="@/assets/logo.png" alt="羽林·Smash" class="mobile-logo-img" />
            </div>
            <button class="mobile-close-btn" @click="closeMobileMenu">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <nav class="mobile-nav">
            <router-link to="/" class="mobile-nav-item" :class="{ active: currentRoute === '/' }" @click="closeMobileMenu">
              <span class="mobile-nav-icon">⚡</span>
              <span class="mobile-nav-text">首页</span>
              <span class="mobile-nav-arrow">›</span>
            </router-link>
            <router-link to="/booking" class="mobile-nav-item" :class="{ active: currentRoute === '/booking' }" @click="closeMobileMenu">
              <span class="mobile-nav-icon">🏟️</span>
              <span class="mobile-nav-text">场地预约</span>
              <span class="mobile-nav-arrow">›</span>
            </router-link>
            <router-link to="/stringing" class="mobile-nav-item" :class="{ active: currentRoute === '/stringing' }" @click="closeMobileMenu">
              <span class="mobile-nav-icon">🏸</span>
              <span class="mobile-nav-text">穿线服务</span>
              <span class="mobile-nav-arrow">›</span>
            </router-link>
            <router-link to="/coaches" class="mobile-nav-item" :class="{ active: currentRoute === '/coaches' }" @click="closeMobileMenu">
              <span class="mobile-nav-icon">🎯</span>
              <span class="mobile-nav-text">教练团队</span>
              <span class="mobile-nav-arrow">›</span>
            </router-link>
            <router-link to="/lobby" class="mobile-nav-item" :class="{ active: currentRoute === '/lobby' }" @click="closeMobileMenu">
              <span class="mobile-nav-icon">⚔️</span>
              <span class="mobile-nav-text">战局大厅</span>
              <span class="mobile-nav-arrow">›</span>
            </router-link>
            <router-link v-if="userStore.isLoggedIn" to="/my-bookings" class="mobile-nav-item" :class="{ active: currentRoute === '/my-bookings' }" @click="closeMobileMenu">
              <span class="mobile-nav-icon">📋</span>
              <span class="mobile-nav-text">我的预约</span>
              <span class="mobile-nav-arrow">›</span>
            </router-link>
          </nav>

          <div class="mobile-menu-footer">
            <template v-if="userStore.isLoggedIn">
              <div class="mobile-user-info">
                <el-avatar :size="40" :icon="UserFilled" class="!bg-neon-green/20 !text-neon-green" />
                <div class="mobile-user-detail">
                  <span class="mobile-user-name">{{ userStore.username }}</span>
                  <el-tag v-if="userStore.isMember" type="warning" size="small" class="!bg-yellow-500/20 !border-yellow-500 !text-yellow-500">会员</el-tag>
                </div>
              </div>
              <div class="mobile-user-actions">
                <router-link to="/profile" class="mobile-action-btn" @click="closeMobileMenu">个人中心</router-link>
                <button class="mobile-action-btn mobile-logout-btn" @click="handleLogout">退出登录</button>
              </div>
            </template>
            <template v-else>
              <div class="mobile-auth-btns">
                <button class="mobile-login-btn" @click="router.push('/login'); closeMobileMenu()">登录</button>
                <button class="mobile-register-btn" @click="router.push('/register'); closeMobileMenu()">注册</button>
              </div>
            </template>
          </div>
        </div>
      </div>
    </Transition>
    
    <el-main class="main-content !bg-dark-bg !p-0">
      <router-view />
    </el-main>
    
    <Footer />
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Basketball, UserFilled, User, Calendar, SwitchButton } from '@element-plus/icons-vue'
import Footer from '@/components/Footer.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const mobileMenuOpen = ref(false)

const currentRoute = computed(() => route.path)

function toggleMobileMenu() {
  mobileMenuOpen.value = !mobileMenuOpen.value
  document.body.style.overflow = mobileMenuOpen.value ? 'hidden' : ''
}

function closeMobileMenu() {
  mobileMenuOpen.value = false
  document.body.style.overflow = ''
}

async function handleLogout() {
  closeMobileMenu()
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userStore.logout()
    ElMessage.success('退出成功')
    router.push('/')
  } catch (error) {
  }
}
</script>

<style lang="scss" scoped>
$neon-green: #ccff00;
$dark-bg: #0a0a0a;
$dark-surface: #1a1a1a;

.page-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: $dark-bg;
}

.header {
  background: rgba(10, 10, 10, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 0 20px;
  height: 70px !important;
  position: sticky;
  top: 0;
  z-index: 100;
  
  .header-content {
    max-width: 1400px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    height: 100%;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    margin-right: 48px;
    transition: all 0.3s ease;
    
    .logo-wrapper {
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 6px 10px;
      border-radius: 8px;
      transition: all 0.3s ease;
    }
    
    .logo-img {
      height: 40px;
      width: auto;
      max-width: 180px;
      object-fit: contain;
      mix-blend-mode: screen;
      filter: drop-shadow(0 0 6px rgba(204, 255, 0, 0.35));
      transition: all 0.3s ease;
    }
    
    &:hover {
      .logo-wrapper {
        background: rgba(204, 255, 0, 0.08);
      }
      
      .logo-img {
        filter: drop-shadow(0 0 12px rgba(204, 255, 0, 0.55));
        transform: scale(1.05);
      }
    }
  }
  
  .nav-menu {
    flex: 1;
    border-bottom: none;
    background: transparent !important;
  }
  
  .user-area {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 8px 16px;
      border-radius: 30px;
      border: 1px solid rgba(255, 255, 255, 0.1);
      transition: all 0.3s;
      
      &:hover {
        border-color: $neon-green;
        box-shadow: 0 0 15px rgba(204, 255, 0, 0.2);
      }
      
      .username {
        font-size: 14px;
        color: #a0a0a0;
      }
    }
  }
}

.btn-login {
  padding: 8px 24px;
  border: 1px solid $neon-green;
  color: $neon-green;
  background: transparent;
  font-weight: 700;
  font-size: 0.875rem;
  letter-spacing: 0.1em;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  text-transform: uppercase;

  &:hover {
    background: $neon-green;
    color: $dark-bg;
  }
}

.btn-register {
  padding: 8px 24px;
  background: $neon-green;
  color: $dark-bg;
  border: none;
  font-weight: 700;
  font-size: 0.875rem;
  letter-spacing: 0.1em;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  text-transform: uppercase;
  margin-left: 12px;

  &:hover {
    box-shadow: 0 0 20px rgba(204, 255, 0, 0.5);
  }
}

.hamburger-btn {
  display: none;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 44px;
  height: 44px;
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  cursor: pointer;
  gap: 5px;
  padding: 0;
  transition: all 0.3s ease;
  flex-shrink: 0;

  span {
    display: block;
    width: 20px;
    height: 2px;
    background: $neon-green;
    border-radius: 2px;
    transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
    box-shadow: 0 0 6px rgba(204, 255, 0, 0.3);
  }

  &:hover {
    border-color: rgba(204, 255, 0, 0.3);
    box-shadow: 0 0 12px rgba(204, 255, 0, 0.15);
  }

  &.active {
    span:nth-child(1) {
      transform: rotate(45deg) translate(5px, 5px);
    }
    span:nth-child(2) {
      opacity: 0;
      transform: scaleX(0);
    }
    span:nth-child(3) {
      transform: rotate(-45deg) translate(5px, -5px);
    }
  }
}

.mobile-menu-overlay {
  position: fixed;
  inset: 0;
  z-index: 200;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(4px);
}

.mobile-menu-panel {
  position: absolute;
  top: 0;
  right: 0;
  width: 100%;
  max-width: 380px;
  height: 100%;
  background: rgba(10, 10, 10, 0.97);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-left: 1px solid rgba(204, 255, 0, 0.1);
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.mobile-menu-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);

  .mobile-menu-logo {
    .mobile-logo-img {
      height: 32px;
      filter: drop-shadow(0 0 8px rgba(204, 255, 0, 0.4));
    }
  }

  .mobile-close-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
    background: transparent;
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-radius: 8px;
    color: #a0a0a0;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      border-color: rgba(204, 255, 0, 0.3);
      color: $neon-green;
    }
  }
}

.mobile-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.mobile-nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  border-radius: 10px;
  color: #a0a0a0;
  text-decoration: none;
  font-size: 1rem;
  font-weight: 500;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid transparent;

  .mobile-nav-icon {
    font-size: 1.2rem;
    width: 28px;
    text-align: center;
  }

  .mobile-nav-text {
    flex: 1;
  }

  .mobile-nav-arrow {
    font-size: 1.2rem;
    color: #444;
    transition: all 0.3s;
  }

  &:hover {
    background: rgba(204, 255, 0, 0.05);
    border-color: rgba(204, 255, 0, 0.1);
    color: #fff;

    .mobile-nav-arrow {
      color: $neon-green;
      transform: translateX(4px);
    }
  }

  &.active {
    background: rgba(204, 255, 0, 0.08);
    border-color: rgba(204, 255, 0, 0.2);
    color: $neon-green;

    .mobile-nav-arrow {
      color: $neon-green;
    }
  }
}

.mobile-menu-footer {
  padding: 20px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.mobile-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;

  .mobile-user-detail {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .mobile-user-name {
    color: #e0e0e0;
    font-weight: 600;
    font-size: 0.95rem;
  }
}

.mobile-user-actions {
  display: flex;
  gap: 12px;
}

.mobile-action-btn {
  flex: 1;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #a0a0a0;
  font-size: 0.85rem;
  text-align: center;
  cursor: pointer;
  text-decoration: none;
  transition: all 0.3s;

  &:hover {
    border-color: rgba(204, 255, 0, 0.3);
    color: $neon-green;
  }
}

.mobile-logout-btn {
  &:hover {
    border-color: rgba(255, 51, 102, 0.3);
    color: #ff3366;
  }
}

.mobile-auth-btns {
  display: flex;
  gap: 12px;
}

.mobile-login-btn {
  flex: 1;
  padding: 12px;
  background: transparent;
  border: 1px solid $neon-green;
  color: $neon-green;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: rgba(204, 255, 0, 0.1);
  }
}

.mobile-register-btn {
  flex: 1;
  padding: 12px;
  background: $neon-green;
  border: none;
  color: $dark-bg;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 0 20px rgba(204, 255, 0, 0.4);
  }
}

.mobile-menu-enter-active {
  transition: opacity 0.3s ease;

  .mobile-menu-panel {
    transition: transform 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  }
}

.mobile-menu-leave-active {
  transition: opacity 0.25s ease;

  .mobile-menu-panel {
    transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  }
}

.mobile-menu-enter-from {
  opacity: 0;

  .mobile-menu-panel {
    transform: translateX(100%);
  }
}

.mobile-menu-leave-to {
  opacity: 0;

  .mobile-menu-panel {
    transform: translateX(100%);
  }
}

.main-content {
  flex: 1;
  background: $dark-bg;
}

@media (max-width: 768px) {
  .header {
    padding: 0 16px;
    height: 60px !important;

    .logo {
      margin-right: auto;

      .logo-img {
        height: 32px;
      }
    }

    .nav-menu {
      display: none;
    }

    .user-area {
      display: none;
    }
  }

  .hamburger-btn {
    display: flex;
  }
}
</style>
