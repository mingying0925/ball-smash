<template>
  <Transition name="modal-fade">
    <div v-if="show" class="modal-overlay" @click.self="$emit('close')">
      <div class="glass-panel">
        <!-- 关闭按钮 -->
        <button class="close-btn" @click="$emit('close')">×</button>
        
        <div class="content-grid">
          <!-- 左侧：大半身像 -->
          <div class="left-col">
            <div class="portrait-container">
              <img :src="coach.image" class="portrait-img" @error="handleImageError" />
              <div class="scan-line"></div>
            </div>
          </div>
          
          <!-- 右侧：数据与预约 -->
          <div class="right-col">
            <div class="header">
              <h1 class="neon-text">{{ coach.name }}</h1>
              <p class="tagline">&gt;&gt; {{ coach.tagline }}</p>
            </div>
            
            <div class="stats-section">
              <h3>战斗数值 (STATS)</h3>
              <RadarChart :stats="coachStats" />
            </div>

            <div class="bio-section">
              <p>{{ coach.bio }}</p>
            </div>

            <div class="action-section">
              <div class="price">¥{{ priceDisplay }}/课时</div>
              <button class="cyber-btn" @click="handleBooking">
                <span class="btn-text">立即签约 [BOOKING]</span>
                <span class="btn-glitch"></span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Transition>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import RadarChart from './RadarChart.vue'

const props = defineProps({
  show: {
    type: Boolean,
    default: false
  },
  coach: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['close'])

const router = useRouter()
const userStore = useUserStore()

// 处理属性数组
const coachStats = computed(() => {
  if (props.coach.stats && Array.isArray(props.coach.stats)) {
    return props.coach.stats
  }
  // 兼容单独属性值
  return [
    props.coach.statStrength || 70,
    props.coach.statSpeed || 70,
    props.coach.statTactics || 70,
    props.coach.statExperience || 70,
    props.coach.statStamina || 70,
    props.coach.statBurst || 70
  ]
})

// 价格显示：后端 CoachDTO.priceDisplay 已是格式化字符串（如 "¥200"），优先使用
const priceDisplay = computed(() => {
  if (props.coach.priceDisplay) {
    return props.coach.priceDisplay.replace(/^¥/, '')
  }
  const price = props.coach.price || 0
  return price >= 100 ? Math.floor(price / 100) : price
})

const handleImageError = (e) => {
  e.target.src = 'https://images.unsplash.com/photo-1534438327276-14e5300c3a48?q=80&w=1470&auto=format&fit=crop'
}

const handleBooking = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再进行预约')
    emit('close')
    router.push('/login?redirect=/coaches')
    return
  }
  // 这里可以跳转到预约页面或显示预约表单
  ElMessage.info('教练预约功能即将上线，敬请期待！')
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.85);
  backdrop-filter: blur(8px);
  z-index: 1000;
  display: flex;
  justify-content: center;
  align-items: center;
}

.glass-panel {
  width: 90%;
  max-width: 1200px;
  height: 80vh;
  max-height: 700px;
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 0 60px rgba(0, 0, 0, 0.5), inset 0 0 80px rgba(0, 0, 0, 0.3);
  border-radius: 4px;
  position: relative;
  overflow: hidden;
  backdrop-filter: blur(20px);
  /* 赛博朋克装饰角落 */
  clip-path: polygon(
    20px 0, 100% 0, 
    100% calc(100% - 20px), calc(100% - 20px) 100%, 
    0 100%, 0 20px
  );
}

.glass-panel::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, #00f3ff, transparent);
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1.5fr;
  height: 100%;
}

/* 左侧样式 */
.left-col {
  background: rgba(0,0,0,0.3);
  position: relative;
  overflow: hidden;
}

.portrait-container {
  width: 100%;
  height: 100%;
  position: relative;
}

.portrait-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: top;
  mask-image: linear-gradient(to bottom, black 80%, transparent 100%);
}
.scan-line {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 5px;
  background: rgba(0, 243, 255, 0.5);
  opacity: 0.5;
  animation: scan 3s linear infinite;
  box-shadow: 0 0 10px #00f3ff;
}

/* 右侧样式 */
.right-col {
  padding: 40px;
  color: #eee;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow-y: auto;
}

.neon-text {
  font-family: 'Orbitron', sans-serif;
  font-size: 2.5rem;
  margin: 0;
  color: #fff;
  text-shadow: 2px 2px 0px #bc13fe;
}
.tagline { 
  color: #00f3ff; 
  font-family: 'Courier New', monospace; 
  letter-spacing: 1px; 
}

.stats-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: rgba(255,255,255,0.03);
  padding: 20px;
  border-radius: 8px;
}
.stats-section h3 { 
  color: #888; 
  font-size: 0.9rem; 
  margin-bottom: 20px; 
  letter-spacing: 2px; 
}

.bio-section {
  background: rgba(255,255,255,0.03);
  padding: 20px;
  border-radius: 8px;
  line-height: 1.8;
  
  p {
    color: #a0a0a0;
    font-size: 0.95rem;
  line-height: 1.8;
  letter-spacing: 0.5px;
  text-align: justify;
  text-indent: 2em;
  margin: 0;
  padding: 0;
  font-family: 'Noto Sans SC', sans-serif;
  }
}

.action-section {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  padding-top: 20px;
}
.price { 
  font-size: 1.5rem; 
  font-weight: bold; 
  color: #b8e600; 
  font-family: 'Orbitron', sans-serif;
  text-shadow: 0 0 10px rgba(184, 230, 0, 0.4);
}

/* 赛博按钮 */
.cyber-btn {
  background: transparent;
  border: 1px solid #00f3ff;
  color: #00f3ff;
  padding: 15px 40px;
  font-family: 'Orbitron', sans-serif;
  font-weight: bold;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: 0.3s;
}
.cyber-btn:hover { 
  background: #00f3ff; 
  color: #000; 
  box-shadow: 0 0 20px #00f3ff; 
}

.close-btn {
  position: absolute;
  top: 20px;
  right: 30px;
  background: none;
  border: none;
  color: #fff;
  font-size: 28px;
  cursor: pointer;
  z-index: 10;
  line-height: 1;
}
.close-btn:hover { 
  color: #f00; 
}

@keyframes scan {
  0% { top: 0; opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { top: 100%; opacity: 0; }
}

/* Vue Transition */
.modal-fade-enter-active, .modal-fade-leave-active { 
  transition: opacity 0.3s ease; 
}
.modal-fade-enter-from, .modal-fade-leave-to { 
  opacity: 0; 
}

/* 响应式设计 */
@media (max-width: 768px) {
  .glass-panel {
    width: 95%;
    height: 90vh;
    max-height: none;
  }
  
  .content-grid {
    grid-template-columns: 1fr;
    grid-template-rows: 200px 1fr;
  }
  
  .left-col {
    max-height: 200px;
  }
  
  .right-col {
    padding: 20px;
  }
  
  .neon-text {
    font-size: 1.8rem;
  }
  
  .action-section {
    flex-direction: column;
    gap: 15px;
  }
  
  .cyber-btn {
    width: 100%;
    padding: 12px 20px;
  }
}
</style>
