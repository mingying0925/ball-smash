<template>
  <div class="arena-container">
    <div class="arena-bg-grid"></div>
    <div class="arena-bg-vignette"></div>

    <div v-if="loading" class="loading-state">
      <div class="cyber-loader"></div>
      <p>正在加载教练信息...</p>
    </div>

    <div v-else-if="coaches.length === 0" class="empty-state">
      <p>暂无教练信息</p>
    </div>

    <div v-else class="arena-layout">
      <aside class="arena-aside">
        <div class="aside-content">
          <h1 class="arena-title">羽林·大师殿堂</h1>
          <p class="arena-subtitle">专业调教，极境竞技</p>
          <div class="aside-divider"></div>
          <p class="aside-desc">甄选顶尖教练团队，以极致专业铸就非凡竞技实力</p>
        </div>
      </aside>

      <main class="arena-main">
        <div class="coach-grid" ref="coachGridRef">
          <CoachCard
            v-for="(coach, index) in coaches"
            :key="coach.id"
            :coach="coach"
            :data-index="index"
            class="coach-card-item"
            @select="selectCoach(coach)"
          />
        </div>
      </main>
    </div>

    <CoachModal
      :show="!!selectedCoach"
      :coach="selectedCoach || {}"
      @close="selectedCoach = null"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getCoaches } from '@/api/coach'
import CoachCard from './CoachCard.vue'
import CoachModal from './CoachModal.vue'
import gsap from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'

gsap.registerPlugin(ScrollTrigger)

const coaches = ref([])
const selectedCoach = ref(null)
const loading = ref(true)
const coachGridRef = ref(null)

const fetchCoaches = async () => {
  loading.value = true
  try {
    const res = await getCoaches()
    if (res.code === 200 && res.data) {
      coaches.value = res.data
    } else {
      ElMessage.error(res.message || '获取教练列表失败')
    }
  } catch (error) {
    console.error('获取教练列表失败:', error)
    ElMessage.error('获取教练列表失败')
  } finally {
    loading.value = false
  }
}

const initScrollAnimation = () => {
  nextTick(() => {
    const cards = document.querySelectorAll('.coach-card-item')
    if (!cards.length) return

    gsap.fromTo(
      cards,
      {
        opacity: 0,
        y: 60,
      },
      {
        opacity: 1,
        y: 0,
        duration: 0.8,
        stagger: 0.2,
        ease: 'power3.out',
        scrollTrigger: {
          trigger: coachGridRef.value,
          start: 'top 85%',
          end: 'bottom 20%',
          toggleActions: 'play none none reverse',
        },
      }
    )
  })
}

const selectCoach = (coach) => {
  selectedCoach.value = coach
}

onMounted(async () => {
  await fetchCoaches()
  initScrollAnimation()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@300;400;700;900&family=Inter:wght@400;700;900&display=swap');

.arena-container {
  min-height: calc(100vh - 140px);
  background-color: #0a0a0a;
  color: #fff;
  position: relative;
  overflow-x: hidden;
}

.arena-bg-grid {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image:
    linear-gradient(rgba(204, 255, 0, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(204, 255, 0, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
  pointer-events: none;
  z-index: 0;
}

.arena-bg-vignette {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(ellipse at 20% 50%, rgba(204, 255, 0, 0.03) 0%, transparent 50%),
    radial-gradient(circle, transparent 30%, #000 100%);
  pointer-events: none;
  z-index: 1;
}

.arena-layout {
  display: flex;
  min-height: calc(100vh - 140px);
  position: relative;
  z-index: 2;
}

.arena-aside {
  width: 30%;
  min-width: 280px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 40px;
  position: relative;
}

.arena-aside::after {
  content: '';
  position: absolute;
  right: 0;
  top: 10%;
  height: 80%;
  width: 1px;
  background: linear-gradient(to bottom, transparent, rgba(204, 255, 0, 0.2), transparent);
}

.aside-content {
  text-align: left;
}

.arena-title {
  font-family: 'Noto Sans SC', 'Inter', sans-serif;
  font-size: 2.8rem;
  font-weight: 900;
  letter-spacing: 4px;
  line-height: 1.2;
  color: #fff;
  text-shadow: 0 0 10px rgba(204, 255, 0, 0.6),
    0 0 30px rgba(204, 255, 0, 0.3),
    0 0 60px rgba(204, 255, 0, 0.1);
  margin: 0 0 16px 0;
}

.arena-subtitle {
  font-family: 'Noto Sans SC', sans-serif;
  font-size: 1.1rem;
  font-weight: 400;
  color: #a0a0a0;
  letter-spacing: 6px;
  margin: 0 0 32px 0;
}

.aside-divider {
  width: 60px;
  height: 2px;
  background: linear-gradient(90deg, #ccff00, transparent);
  margin-bottom: 24px;
}

.aside-desc {
  font-family: 'Noto Sans SC', sans-serif;
  font-size: 0.9rem;
  color: #666;
  line-height: 1.8;
  letter-spacing: 1px;
  margin: 0;
}

.arena-main {
  flex: 1;
  padding: 60px 50px;
  display: flex;
  align-items: flex-start;
  justify-content: center;
}

.coach-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  width: 100%;
}

.coach-card-item {
  opacity: 0;
  min-width: 0;
}

.loading-state {
  z-index: 2;
  text-align: center;
  padding: 120px 20px;
  position: relative;
}

.cyber-loader {
  width: 50px;
  height: 50px;
  border: 2px solid #222;
  border-top-color: #ccff00;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-state p {
  color: #666;
  font-family: 'Noto Sans SC', sans-serif;
  letter-spacing: 2px;
  font-size: 0.9rem;
}

.empty-state {
  z-index: 2;
  text-align: center;
  padding: 120px 20px;
  color: #555;
  font-size: 1.1rem;
  font-family: 'Noto Sans SC', sans-serif;
}

@media (max-width: 768px) {
  .arena-layout {
    flex-direction: column;
  }

  .arena-aside {
    width: 100%;
    min-width: unset;
    padding: 30px 20px;
  }

  .arena-aside::after {
    right: 10%;
    top: auto;
    bottom: 0;
    width: 80%;
    height: 1px;
    background: linear-gradient(to right, transparent, rgba(204, 255, 0, 0.2), transparent);
  }

  .aside-content {
    text-align: center;
  }

  .arena-title {
    font-size: 1.8rem;
    letter-spacing: 2px;
  }

  .arena-subtitle {
    font-size: 0.9rem;
    letter-spacing: 2px;
  }

  .aside-divider {
    margin: 0 auto 24px;
  }

  .arena-main {
    padding: 30px 16px;
  }

  .coach-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}

@media (min-width: 769px) and (max-width: 1024px) {
  .arena-layout {
    flex-direction: column;
  }

  .arena-aside {
    width: 100%;
    min-width: unset;
    padding: 40px 30px;
  }

  .arena-aside::after {
    right: 10%;
    top: auto;
    bottom: 0;
    width: 80%;
    height: 1px;
    background: linear-gradient(to right, transparent, rgba(204, 255, 0, 0.2), transparent);
  }

  .aside-content {
    text-align: center;
  }

  .arena-title {
    font-size: 2.2rem;
  }

  .arena-subtitle {
    letter-spacing: 4px;
  }

  .aside-divider {
    margin: 0 auto 24px;
  }

  .arena-main {
    padding: 40px 30px;
  }

  .coach-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
}
</style>
