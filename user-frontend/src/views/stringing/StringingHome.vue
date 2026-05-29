<template>
  <div class="stringing-home min-h-screen">
    <!-- 背景层 -->
    <div class="fixed inset-0 bg-gradient-to-br from-[#0a0a0a] via-[#111111] to-[#0a0a0a] pointer-events-none z-0"></div>
    
    <!-- 羽毛球线交织纹理 -->
    <div class="fixed inset-0 string-pattern pointer-events-none z-0 opacity-5"></div>
    
    <!-- ==================== HERO 区 ==================== -->
    <section class="relative py-24 px-6 z-10">
      <div class="max-w-5xl mx-auto text-center">
        <h1 class="hero-title text-5xl md:text-7xl font-black text-white mb-6 tracking-tight">
          专业<span class="text-neon-glow text-[#ccff00]">穿线</span>
        </h1>
        <p class="hero-subtitle text-xl md:text-2xl text-gray-400 mb-10 font-light tracking-wide">
          PRECISION · POWER · PERFORMANCE
        </p>
        <p class="hero-desc text-gray-500 text-lg max-w-xl mx-auto mb-12 leading-relaxed">
          工业级精度，只为唤醒球拍的全部潜能<br/>
          <span class="text-gray-600">每一次穿线，都是对极致的追求</span>
        </p>
        
        <el-button 
          size="large" 
          class="cyber-btn glow-btn !bg-transparent !border-2 !border-[#ccff00] !text-[#ccff00] !font-bold !text-lg !px-12 !py-8 !rounded-full hover:!bg-[#ccff00] hover:!text-black transition-all duration-300"
          @click="toOrderPage"
        >
          立即预约
        </el-button>
      </div>
    </section>
    
    <!-- ==================== 服务特点区 ==================== -->
    <section class="relative py-20 px-6 z-10">
      <div class="max-w-6xl mx-auto">
        <h3 class="section-title text-3xl md:text-4xl font-black text-white mb-16 tracking-tight text-center">
          技术<span class="text-[#ccff00]">规格</span>
        </h3>
        
        <div class="features-grid">
          <div 
            v-for="(feature, index) in features" 
            :key="index"
            class="feature-card glass-card-dark p-8"
          >
            <div class="feature-icon mb-6">
              <component :is="feature.icon" class="w-12 h-12 text-[#ccff00]" />
            </div>
            <h4 class="text-xl font-bold text-white mb-3">{{ feature.title }}</h4>
            <p class="text-gray-500 text-sm leading-relaxed">{{ feature.desc }}</p>
          </div>
        </div>
      </div>
    </section>
    
    <!-- ==================== 线材选择区 ==================== -->
    <section class="relative py-20 px-6 z-10 bg-[#0c0c0c]">
      <div class="max-w-6xl mx-auto">
        <h3 class="section-title text-3xl md:text-4xl font-black text-white mb-4 tracking-tight">
          PRO-SPEC <span class="text-[#ccff00]">材料库</span>
        </h3>
        <p class="text-gray-500 mb-12">精选专业球线，为你的球拍赋能</p>
        
        <div class="materials-grid" v-loading="loading">
          <div 
            v-for="(material, index) in materials" 
            :key="material.id"
            class="material-card glass-card-dark p-6"
          >
            <!-- 价格标签 -->
            <div class="price-tag">
              <span class="price-value">¥{{ material.price }}</span>
            </div>
            
            <!-- 线材名称 -->
            <h4 class="material-name text-xl font-bold text-white mb-3">{{ material.name }}</h4>
            
            <!-- 描述 -->
            <p class="material-desc text-gray-500 text-sm mb-6">{{ material.description }}</p>
            
            <!-- 性能进度条 -->
            <div class="perf-bars">
              <div class="perf-bar-item">
                <span class="perf-label">弹性</span>
                <div class="perf-track">
                  <div class="perf-fill" :style="{ width: (material.elasticity || 70) + '%' }"></div>
                </div>
              </div>
              <div class="perf-bar-item">
                <span class="perf-label">耐用</span>
                <div class="perf-track">
                  <div class="perf-fill durability" :style="{ width: (material.durability || 60) + '%' }"></div>
                </div>
              </div>
              <div class="perf-bar-item">
                <span class="perf-label">控球</span>
                <div class="perf-track">
                  <div class="perf-fill control" :style="{ width: (material.control || 75) + '%' }"></div>
                </div>
              </div>
            </div>
            
            <!-- 库存状态 -->
            <div class="stock-status">
              <span class="stock-dot" :class="{ 'in-stock': material.stock > 10, 'low-stock': material.stock <= 10 && material.stock > 0 }"></span>
              <span class="stock-text">
                {{ material.stock > 10 ? '库存充足' : (material.stock > 0 ? `仅剩 ${material.stock} 卷` : '缺货') }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- ==================== Footer ==================== -->
    <footer class="py-12 text-center border-t border-gray-800/50 z-10 relative">
      <p class="text-gray-600 text-sm">© 2024 羽林·Smash 穿线服务</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, h, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { getMaterials } from '@/api/stringing'
import gsap from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'
import { 
  Aim, 
  Timer, 
  Tools, 
  Lightning,
  CircleCheck,
  Box,
  DataLine
} from '@element-plus/icons-vue'

gsap.registerPlugin(ScrollTrigger)

const router = useRouter()
const loading = ref(false)
const materials = ref([])

// 特性数据
const features = [
  {
    title: '专业穿线师',
    desc: '经过认证的专业穿线师团队，5年以上实战经验',
    icon: Aim
  },
  {
    title: '精准磅数控制',
    desc: '横线竖线独立磅数，20-30磅精确调节，支持小数磅',
    icon: Timer
  },
  {
    title: '多重线材',
    desc: 'YONEX、VICTOR、ASHAWAY等专业品牌正品线材',
    icon: Tools
  },
  {
    title: '极速交付',
    desc: '标准48小时完成，加急24小时可取',
    icon: Lightning
  }
]

const toOrderPage = () => {
  router.push('/stringing/order')
}

const fetchMaterials = async () => {
  try {
    loading.value = true
    const response = await getMaterials()
    // 模拟性能数据
    materials.value = (response.data || []).map((m, i) => ({
      ...m,
      elasticity: 60 + Math.floor(Math.random() * 35),
      durability: 50 + Math.floor(Math.random() * 40),
      control: 55 + Math.floor(Math.random() * 35)
    }))
  } catch (error) {
    console.error('获取线材列表失败:', error)
    ElMessage.warning('获取线材列表失败，使用默认数据')
    // Fallback 数据
    materials.value = [
      { id: 1, name: 'YONEX BG80', description: '高弹性进攻型球线，适合扣杀', price: 45, stock: 50, elasticity: 85, durability: 60, control: 70 },
      { id: 2, name: 'YONEX BG65', description: '耐打型均衡球线', price: 35, stock: 80, elasticity: 65, durability: 85, control: 65 },
      { id: 3, name: 'VICTOR VBS-70', description: '高性��比训练线', price: 28, stock: 120, elasticity: 70, durability: 75, control: 60 },
      { id: 4, name: 'ASHAWAY ZYMAX', description: '专业比赛用线', price: 68, stock: 25, elasticity: 90, durability: 55, control: 85 },
    ]
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await fetchMaterials()
  
  // Hero 区域动画（不依赖异步数据）
  gsap.fromTo('.hero-title',
    { y: 50, opacity: 0 },
    { y: 0, opacity: 1, duration: 1, ease: 'power3.out' }
  )
  
  gsap.fromTo('.hero-subtitle',
    { y: 30, opacity: 0 },
    { y: 0, opacity: 1, duration: 0.8, delay: 0.3, ease: 'power2.out' }
  )
  
  gsap.fromTo('.hero-desc',
    { y: 20, opacity: 0 },
    { y: 0, opacity: 1, duration: 0.8, delay: 0.5, ease: 'power2.out' }
  )
  
  // 按钮动画 - 使用 nextTick 确保 DOM 完全挂载
  await nextTick()
  
  gsap.fromTo('.cyber-btn',
    { scale: 0.8, opacity: 0 },
    { scale: 1, opacity: 1, duration: 0.6, delay: 0.7, ease: 'back.out' }
  )
  
  // 等待数据渲染完成后，再执行卡片动画
  await nextTick()
  
  // 特性卡片入场 - 使用 fromTo 明确状态
  gsap.utils.toArray('.feature-card').forEach((el, i) => {
    gsap.fromTo(el, 
      { y: 60, opacity: 0 },
      {
        y: 0,
        opacity: 1,
        duration: 0.8,
        delay: 0.1 * i,
        ease: 'power3.out',
        scrollTrigger: {
          trigger: el,
          start: 'top 85%'
        }
      }
    )
  })
  
  // 线材卡片瀑布入场 - 使用 fromTo 确保状态明确
  gsap.fromTo('.material-card',
    { y: 40, opacity: 0 },
    {
      y: 0,
      opacity: 1,
      duration: 0.6,
      stagger: 0.1,
      ease: 'power2.out',
      delay: 0.3
    }
  )
  
  // 刷新 ScrollTrigger 确保触发位置正确
  await nextTick()
  ScrollTrigger.refresh()
})
</script>

<style lang="scss" scoped>
.stringing-home {
  position: relative;
  background: #0a0a0a;
}

// 线条交织纹理
.string-pattern {
  background-image: 
    repeating-linear-gradient(45deg, transparent, transparent 2px, rgba(204, 255, 0, 0.03) 2px, rgba(204, 255, 0, 0.03) 4px),
    repeating-linear-gradient(-45deg, transparent, transparent 2px, rgba(204, 255, 0, 0.03) 2px, rgba(204, 255, 0, 0.03) 4px);
  background-size: 30px 30px;
}

// 霓虹发光文字
.text-neon-glow {
  text-shadow: 
    0 0 10px rgba(204, 255, 0, 0.5),
    0 0 20px rgba(204, 255, 0, 0.3),
    0 0 40px rgba(204, 255, 0, 0.2);
  animation: neon-title-glow 3s ease-in-out infinite;
}

@keyframes neon-title-glow {
  0%, 100% {
    text-shadow: 
      0 0 10px rgba(204, 255, 0, 0.5),
      0 0 20px rgba(204, 255, 0, 0.3);
  }
  50% {
    text-shadow: 
      0 0 15px rgba(204, 255, 0, 0.7),
      0 0 30px rgba(204, 255, 0, 0.5),
      0 0 50px rgba(204, 255, 0, 0.3);
  }
}

// 电子按钮
.cyber-btn {
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    inset: -3px;
    border-radius: inherit;
    background: linear-gradient(45deg, transparent, rgba(204, 255, 0, 0.3), transparent);
    filter: blur(8px);
    opacity: 0;
    animation: btn-glow 2s ease-in-out infinite;
    z-index: -1;
  }
  
  &:active {
    transform: scale(0.96);
  }
}

@keyframes btn-glow {
  0%, 100% { opacity: 0; }
  50% { opacity: 1; }
}

// 特性卡片网格
.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
}

.feature-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(204, 255, 0, 0.08);
  border-radius: 12px;
  border: 1px solid rgba(204, 255, 0, 0.15);
}

// 线材网格
.materials-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
}

.material-card {
  position: relative;
  min-height: 280px;
  // 玻璃态卡片轮廓提亮
  background: rgba(255, 255, 255, 0.06) !important;
  border: 1px solid rgba(255, 255, 255, 0.15) !important;
  border-radius: 12px !important;
  padding: 24px !important;
}

// 价格标签
.price-tag {
  position: absolute;
  top: 16px;
  right: 16px;
  
  .price-value {
    font-size: 1.25rem;
    font-weight: 700;
    color: #ccff00 !important;
    text-shadow: 0 0 10px rgba(204, 255, 0, 0.3);
  }
}

// 线材名称 - 主标题强制白色
.material-name {
  color: #FFFFFF !important;
}

// 描述文本
.material-desc {
  color: #E0E0E0 !important;
}

// 性能进度条
.perf-bars {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.perf-bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .perf-label {
    font-size: 12px;
    color: #A0A0A0 !important;
    width: 32px;
  }
  
  .perf-track {
    flex: 1;
    height: 6px;
    background: rgba(255, 255, 255, 0.1) !important;
    border-radius: 3px;
    overflow: hidden;
  }
  
  .perf-fill {
    height: 100%;
    background: linear-gradient(90deg, #ccff00, rgba(204, 255, 0, 0.8)) !important;
    border-radius: 3px;
    transition: width 0.5s ease;
    box-shadow: 0 0 8px rgba(204, 255, 0, 0.5);
    
    &.durability {
      background: linear-gradient(90deg, #00f3ff, rgba(0, 243, 255, 0.8)) !important;
      box-shadow: 0 0 8px rgba(0, 243, 255, 0.5);
    }
    
    &.control {
      background: linear-gradient(90deg, #bc13fe, rgba(188, 19, 254, 0.8)) !important;
      box-shadow: 0 0 8px rgba(188, 19, 255, 0.5);
    }
  }
}

// 库存状态
.stock-status {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .stock-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #444;
    
    &.in-stock {
      background: #ccff00;
      box-shadow: 0 0 8px rgba(204, 255, 0, 0.5);
      animation: pulse-stock 2s ease-in-out infinite;
    }
    
    &.low-stock {
      background: #f59e0b;
      box-shadow: 0 0 8px rgba(245, 158, 11, 0.5);
    }
  }
  
  .stock-text {
    font-size: 12px;
    color: #A0A0A0 !important;
  }
}

@keyframes pulse-stock {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

// 玻璃卡片暗黑版
.glass-card-dark {
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  
  &:hover {
    background: rgba(255, 255, 255, 0.06);
    border-color: rgba(204, 255, 0, 0.25);
    transform: translateY(-4px);
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3), 0 0 30px rgba(204, 255, 0, 0.08);
  }
}

// 响应式
@media (max-width: 768px) {
  .hero-title {
    font-size: 2.5rem;
  }
  
  .hero-subtitle {
    font-size: 1rem;
    letter-spacing: 0.3em;
  }
  
  .materials-grid {
    grid-template-columns: 1fr;
  }
}
</style>