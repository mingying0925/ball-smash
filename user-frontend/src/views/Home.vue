<template>
  <div class="home-page min-h-screen font-body overflow-x-hidden" @mousemove="handleMouseMove">
    
    <!-- 深层背景渐变 -->
    <div class="fixed inset-0 bg-gradient-to-br from-[#0a0a0a] via-[#0d0d0d] to-[#1a1a1a] pointer-events-none z-0"></div>
    
    <!-- 微弱网格 -->
    <div class="fixed inset-0 bg-[linear-gradient(rgba(255,255,255,0.02)_1px,transparent_1px),linear-gradient(90deg,rgba(255,255,255,0.02)_1px,transparent_1px)] bg-[length:60px_60px] pointer-events-none z-0"></div>
    
    <!-- 浮动光晕 1 -->
    <div 
      class="fixed w-[500px] h-[500px] rounded-full pointer-events-none z-0 floating-orb"
      :style="{ 
        left: `calc(${orb1.x}% - 250px)`, 
        top: `calc(${orb1.y}% - 250px)` 
      }"
    ></div>
    
    <!-- 浮动光晕 2 -->
    <div 
      class="fixed w-[400px] h-[400px] rounded-full pointer-events-none z-0 floating-orb orb-2"
      :style="{ 
        left: `calc(${orb2.x}% - 200px)`, 
        top: `calc(${orb2.y}% - 200px)` 
      }"
    ></div>
    
    <!-- 浮动光晕 3 -->
    <div 
      class="fixed w-[300px] h-[300px] rounded-full pointer-events-none z-0 floating-orb orb-3"
      :style="{ 
        right: `calc(${orb3.x}% - 150px)`, 
        bottom: `calc(${orb3.y}% - 150px)` 
      }"
    ></div>

    <!-- ==================== HERO 区 ==================== -->
    <section class="relative min-h-[90vh] flex items-center z-10">
      <div class="max-w-7xl mx-auto px-6 w-full grid grid-cols-1 lg:grid-cols-2 gap-12 items-center">
        
        <!-- 左侧：主标题区 -->
        <div class="hero-content">
          <div class="overflow-hidden">
            <h1 class="hero-title text-[11vw] md:text-[9vw] leading-[0.9] font-black text-white tracking-tight">
              <span class="block overflow-hidden">羽林<tspan class="text-neon-glow text-[#b8e600]">·Smash</tspan></span>
            </h1>
          </div>
          <div class="overflow-hidden mt-[-0.02em]">
            <h2 class="hero-title text-[2.5vw] md:text-[1.8vw] font-bold text-transparent bg-clip-text bg-gradient-to-r from-[#b8e600] to-[#8cb300] tracking-[0.4em] uppercase">
              碎影夺魁 极境扣杀
            </h2>
          </div>
          
          <p class="hero-desc text-gray-400 text-lg md:text-xl mt-8 max-w-md leading-relaxed">
            便捷预约，畅享运动，挑战极限<br/>
            <span class="text-gray-500">专业场地，极致体验 从未如此简单</span>
          </p>
          
          <div class="hero-cta mt-10 flex flex-wrap gap-6">
            <button 
              class="cta-primary"
              @click="router.push('/booking')"
            >
              立即预约
            </button>
            <button 
              class="cta-ghost"
              @click="router.push('/stringing')"
            >
              穿线服务
            </button>
          </div>
        </div>
        
        <!-- 右侧：羽毛球图像区 -->
        <div class="hero-visual relative hidden lg:block h-[500px]">
          <div class="absolute inset-0 flex items-center justify-center">
            <!-- 羽毛球抽象图形 -->
            <div class="shuttle-icon relative w-64 h-64">
              <!-- 速度线 -->
              <div class="speed-line absolute top-1/2 left-0 w-full h-px bg-gradient-to-r from-transparent via-[#b8e600]/60 to-transparent"></div>
              <div class="speed-line absolute top-1/2 left-0 w-[80%] h-px bg-gradient-to-r from-transparent via-[#b8e600]/40 to-transparent" style="transform: rotate(15deg); transform-origin: left;"></div>
              <div class="speed-line absolute top-1/2 left-0 w-[80%] h-px bg-gradient-to-r from-transparent via-[#b8e600]/40 to-transparent" style="transform: rotate(-15deg); transform-origin: left;"></div>
              
              <!-- 羽毛球主体 -->
              <div class="absolute inset-0 flex items-center justify-center">
                <div class="shuttle relative w-40 h-40">
                  <div class="absolute inset-0 bg-gradient-to-br from-white via-gray-100 to-gray-300 rounded-full shadow-2xl"></div>
                  <div class="absolute inset-0 bg-gradient-to-br from-[#b8e600]/20 to-transparent rounded-full"></div>
                  <!-- 羽毛 -->
                  <div class="feather absolute inset-0 flex items-center justify-center">
                    <svg viewBox="0 0 100 100" class="w-full h-full">
                      <defs>
                        <linearGradient id="featherGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                          <stop offset="0%" stop-color="#ffffff"/>
                          <stop offset="100%" stop-color="#888888"/>
                        </linearGradient>
                      </defs>
                      <path d="M50 10 Q60 30 55 50 Q50 70 50 90" stroke="url(#featherGrad)" stroke-width="8" fill="none" stroke-linecap="round"/>
                      <path d="M50 15 Q40 35 45 55 Q50 75 50 90" stroke="url(#featherGrad)" stroke-width="6" fill="none" stroke-linecap="round"/>
                      <path d="M50 20 Q30 40 35 60 Q45 80 50 90" stroke="url(#featherGrad)" stroke-width="4" fill="none" stroke-linecap="round"/>
                      <path d="M50 20 Q70 40 65 60 Q55 80 50 90" stroke="url(#featherGrad)" stroke-width="4" fill="none" stroke-linecap="round"/>
                    </svg>
                  </div>
                </div>
              </div>
              
              <!-- 动态光点 -->
              <div class="glow-pulse absolute top-1/2 left-1/2 w-3 h-3 bg-[#b8e600] rounded-full shadow-[0_0_20px_#b8e600]"></div>
            </div>
          </div>
          
          <!-- 装饰数据 -->
          <div class="stat-card absolute top-10 right-10 glass-card px-5 py-3 rounded-xl">
            <span class="text-xs text-gray-500 uppercase tracking-wider">开放时间</span>
            <p class="text-lg font-bold text-white">08:00 - 22:00</p>
          </div>
          <div class="stat-card absolute bottom-20 left-0 glass-card px-5 py-3 rounded-xl">
            <span class="text-xs text-gray-500 uppercase tracking-wider">场地数量</span>
            <p class="text-lg font-bold text-white">6 片标准场地</p>
          </div>
        </div>
        
      </div>
      
      <!-- 向下滚动提示 -->
      <div class="absolute bottom-8 left-1/2 -translate-x-1/2 flex flex-col items-center scroll-hint cursor-pointer" @click="scrollToSection('why-us')">
        <span class="text-xs text-gray-500 uppercase tracking-widest mb-3">Scroll</span>
        <div class="w-[1px] h-12 bg-gradient-to-b from-gray-500 to-transparent">
          <div class="w-full h-1/2 bg-[#b8e600] animate-scroll-line"></div>
        </div>
      </div>
    </section>

    <!-- ==================== 跑马灯 ==================== -->
    <section class="py-10 bg-[#111111] overflow-hidden relative z-10">
      <!-- 上下边框线 -->
      <div class="absolute top-0 left-0 w-full h-px bg-gradient-to-r from-transparent via-[#b8e600]/30 to-transparent"></div>
      <div class="absolute bottom-0 left-0 w-full h-px bg-gradient-to-r from-transparent via-[#b8e600]/30 to-transparent"></div>
      
      <div class="marquee-track whitespace-nowrap">
        <div class="marquee-content inline-flex gap-16 items-center">
          <span class="text-[4vw] md:text-[2.5vw] font-black text-gray-700 tracking-tight">BADMINTON</span>
          <span class="text-gray-600">•</span>
          <span class="text-[4vw] md:text-[2.5vw] font-black text-gray-700 tracking-tight">SPEED</span>
          <span class="text-gray-600">•</span>
          <span class="text-[4vw] md:text-[2.5vw] font-black text-gray-700 tracking-tight">PASSION</span>
          <span class="text-gray-600">•</span>
          <span class="text-[4vw] md:text-[2.5vw] font-black text-gray-700 tracking-tight">PROFESSIONAL</span>
          <span class="text-gray-600">•</span>
          <span class="text-[4vw] md:text-[2.5vw] font-black text-gray-700 tracking-tight">BADMINTON</span>
          <span class="text-gray-600">•</span>
          <span class="text-[4vw] md:text-[2.5vw] font-black text-gray-700 tracking-tight">SPEED</span>
          <span class="text-gray-600">•</span>
          <span class="text-[4vw] md:text-[2.5vw] font-black text-gray-700 tracking-tight">PASSION</span>
          <span class="text-gray-600">•</span>
          <span class="text-[4vw] md:text-[2.5vw] font-black text-gray-700 tracking-tight">PROFESSIONAL</span>
          <span class="text-gray-600">•</span>
        </div>
      </div>
</section>

    <!-- ==================== Why Us ==================== -->
    <section id="why-us" class="py-24 px-6 md:px-20 relative z-10">
      <div class="max-w-7xl mx-auto">
        <!-- 标题 -->
        <div class="flex flex-col md:flex-row justify-between items-end mb-16">
          <div>
            <h3 class="text-5xl md:text-6xl font-black text-white tracking-tight">
              Why <span class="text-[#b8e600]">Us?</span>
            </h3>
          </div>
          <p class="text-gray-500 max-w-md mt-4 md:mt-0 text-lg leading-relaxed">
            我们不只是打球，我们是在创造重力与之对抗的艺术。
          </p>
        </div>

        <!-- 特性卡片 -->
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div 
            v-for="(item, index) in features" 
            :key="index"
            class="feature-card group relative bg-[#0f0f0f] border border-gray-800 rounded-2xl p-8 transition-all duration-500 hover:border-[#b8e600]/30 hover:-translate-y-2"
          >
            <!-- 悬浮发光边 -->
            <div class="absolute inset-0 rounded-2xl opacity-0 group-hover:opacity-100 transition-opacity duration-500">
              <div class="absolute inset-0 rounded-2xl bg-gradient-to-r from-[#b8e600]/10 to-transparent"></div>
            </div>
            
            <!-- 图标 -->
            <div class="text-5xl mb-6 transform group-hover:scale-110 transition-transform duration-500">
              {{ item.icon }}
            </div>
            
            <!-- 标题 -->
            <h4 class="text-2xl font-bold text-white mb-3 group-hover:text-[#b8e600] transition-colors duration-300">
              {{ item.title }}
            </h4>
            
            <!-- 描述 -->
            <p class="text-gray-500 leading-relaxed">
              {{ item.desc }}
            </p>
            
            <!-- 底部装饰线 -->
            <div class="mt-8 h-px bg-gray-800 group-hover:bg-[#b8e600]/50 transition-colors duration-500"></div>
          </div>
        </div>
      </div>
    </section>

    <!-- ==================== 服务展示 ==================== -->
    <section class="py-24 px-6 md:px-20 relative z-10 bg-[#0c0c0c]">
      <div class="max-w-7xl mx-auto">
        <h3 class="text-4xl md:text-5xl font-black text-white mb-16 text-right tracking-tight">
          服务 <span class="text-[#b8e600]">Services</span>
        </h3>
        
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <!-- 服务卡片 1 -->
          <div class="service-card group glass-card-dark p-8">
            <div class="flex flex-col items-center text-center">
              <div class="w-16 h-16 rounded-2xl bg-[#b8e600]/10 flex items-center justify-center mb-6 group-hover:bg-[#b8e600]/20 transition-colors duration-300">
                <svg class="w-8 h-8 text-[#b8e600]" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                </svg>
              </div>
              <h4 class="text-xl font-bold text-white mb-3">在线预约</h4>
              <p class="text-gray-500 text-sm leading-relaxed">
                随时随地预约场地<br/>支持未来7天内的预约
              </p>
            </div>
          </div>
          
          <!-- 服务卡片 2 -->
          <div class="service-card group glass-card-dark p-8">
            <div class="flex flex-col items-center text-center">
              <div class="w-16 h-16 rounded-2xl bg-blue-500/10 flex items-center justify-center mb-6 group-hover:bg-blue-500/20 transition-colors duration-300">
                <svg class="w-8 h-8 text-blue-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
              </div>
              <h4 class="text-xl font-bold text-white mb-3">实时状态</h4>
              <p class="text-gray-500 text-sm leading-relaxed">
                场地状态实时更新<br/>预约情况一目了然
              </p>
            </div>
          </div>
          
          <!-- 服务卡片 3 -->
          <div class="service-card group glass-card-dark p-8">
            <div class="flex flex-col items-center text-center">
              <div class="w-16 h-16 rounded-2xl bg-yellow-500/10 flex items-center justify-center mb-6 group-hover:bg-yellow-500/20 transition-colors duration-300">
                <svg class="w-8 h-8 text-yellow-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M5 3v4M3 5h4M6 17v4m-2-2h4m5-16l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143L13 3z" />
                </svg>
              </div>
              <h4 class="text-xl font-bold text-white mb-3">会员特权</h4>
              <p class="text-gray-500 text-sm leading-relaxed">
                累计预约满10次<br/>自动升级会员
              </p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ==================== 底部 CTA ==================== -->
    <section class="py-32 text-center relative overflow-hidden z-10">
      <!-- 背景光晕 -->
      <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[800px] h-[800px] bg-[#b8e600]/3 rounded-full blur-[150px] pointer-events-none"></div>
      
      <div class="relative">
        <h2 class="text-[10vw] md:text-[7vw] font-black text-white leading-none tracking-tight">
          READY<span class="text-[#b8e600]">?</span>
        </h2>
        <p class="text-gray-500 text-xl mt-6 mb-10">加入我们，开启极致运动体验</p>
        
        <el-button 
          size="large" 
          class="glow-btn !bg-[#b8e600] !text-black !border-none !font-bold !text-xl !px-14 !py-8 !rounded-full hover:!scale-105 hover:!shadow-[0_0_60px_rgba(184,230,0,0.5)] transition-all duration-500"
          @click="router.push('/booking')"
        >
          立即预约
        </el-button>
      </div>
    </section>

    <!-- ==================== Footer ==================== -->
    <footer class="bg-[#111111] border-t border-gray-800 py-16 px-6 relative z-10">
      <div class="max-w-7xl mx-auto">
        <div class="grid grid-cols-1 md:grid-cols-4 gap-12">
          <!-- Logo -->
          <div class="md:col-span-2">
            <h4 class="text-2xl font-black text-white tracking-tight mb-4">
              羽林<tspan class="text-[#b8e600] font-normal">·Smash</tspan>
            </h4>
            <p class="text-gray-500 text-sm leading-relaxed max-w-sm">
              极致竞技羽毛球空间<br/>
              为您提供极致的运动体验
            </p>
          </div>
          
          <!-- 快速链接 -->
          <div>
            <h5 class="text-sm font-bold text-gray-400 uppercase tracking-wider mb-4">快速链接</h5>
            <ul class="space-y-3">
              <li><a href="/booking" class="text-gray-500 hover:text-[#b8e600] transition-colors duration-300 text-sm">预约场地</a></li>
              <li><a href="/coaches" class="text-gray-500 hover:text-[#b8e600] transition-colors duration-300 text-sm">教练团队</a></li>
              <li><a href="/stringing" class="text-gray-500 hover:text-[#b8e600] transition-colors duration-300 text-sm">穿线服务</a></li>
            </ul>
          </div>
          
          <!-- 联系方式 -->
          <div>
            <h5 class="text-sm font-bold text-gray-400 uppercase tracking-wider mb-4">联系我们</h5>
            <ul class="space-y-3 text-gray-500 text-sm">
              <li>营业时间: 08:00 - 22:00</li>
              <li>地址: 某某体育中心</li>
            </ul>
          </div>
        </div>
        
        <!-- 底部 -->
        <div class="mt-16 pt-8 border-t border-gray-800 flex flex-col md:flex-row justify-between items-center">
          <span class="text-gray-600 text-sm">© 2024 SMASH. All rights reserved.</span>
          <div class="flex gap-6 mt-4 md:mt-0">
            <a href="#" class="text-gray-600 hover:text-gray-400 transition-colors duration-300 text-sm">隐私政策</a>
            <a href="#" class="text-gray-600 hover:text-gray-400 transition-colors duration-300 text-sm">服务条款</a>
          </div>
        </div>
      </div>
    </footer>

  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import gsap from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'

gsap.registerPlugin(ScrollTrigger)

const router = useRouter()

function scrollToSection(id) {
  const el = document.getElementById(id)
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

// 浮动光晕位置
const orb1 = reactive({ x: 20, y: 15 })
const orb2 = reactive({ x: 70, y: 30 })
const orb3 = reactive({ x: 60, y: 70 })

// 鼠标移动处理 - 缓慢漂浮效果
function handleMouseMove(e) {
  const x = (e.clientX / window.innerWidth) * 100
  const y = (e.clientY / window.innerHeight) * 100
  
  // 延迟跟随，缓动效果
  gsap.to(orb1, {
    x: x + (Math.random() - 0.5) * 10,
    y: y + (Math.random() - 0.5) * 10,
    duration: 3,
    ease: 'power1.out'
  })
  gsap.to(orb2, {
    x: x + 50 + (Math.random() - 0.5) * 8,
    y: y + 15 + (Math.random() - 0.5) * 8,
    duration: 4,
    ease: 'power1.out'
  })
  gsap.to(orb3, {
    x: 100 - x + (Math.random() - 0.5) * 6,
    y: 100 - y + (Math.random() - 0.5) * 6,
    duration: 3.5,
    ease: 'power1.out'
  })
}

// 特性数据
const features = [
  { title: '极速', desc: '超越光速的杀球体验，专业的羽毛球场地，优质的地胶与灯光', icon: '⚡' },
  { title: '热血', desc: '寻找志同道合的球友，这里是羽毛球爱好者的聚集地', icon: '🔥' },
  { title: '专业', desc: '国家级教练现场指导，专业的教学团队为您服务', icon: '🏆' },
]

onMounted(async () => {
  // ==================== GSAP 动画 ====================
  
  // Hero 区入场动画 - 错落上浮
  const heroTimeline = gsap.timeline({ delay: 0.2 })
  
  heroTimeline
    .from('.hero-title', {
      y: 100,
      opacity: 0,
      duration: 1,
      stagger: 0.15,
      ease: 'power4.out',
      skewY: 5
    })
    .from('.hero-desc', {
      y: 30,
      opacity: 0,
      duration: 0.8,
      ease: 'power3.out'
    }, '-=0.5')
    .from('.hero-cta', {
      y: 30,
      opacity: 0,
      duration: 0.8,
      ease: 'power3.out'
    }, '-=0.4')
    .from('.hero-visual > div', {
      opacity: 0,
      scale: 0.8,
      duration: 1.2,
      ease: 'power3.out'
    }, '-=1')
    .from('.scroll-hint', {
      opacity: 0,
      y: 20,
      duration: 0.8,
      ease: 'power2.out'
    }, '-=0.5')
  
  // 速度线动画
  gsap.to('.speed-line', {
    opacity: 0.3,
    duration: 1.5,
    repeat: -1,
    yoyo: true,
    ease: 'power1.inOut',
    stagger: 0.2
  })
  
  // 光点脉冲
  gsap.to('.glow-pulse', {
    boxShadow: '0 0 40px #b8e600',
    duration: 1,
    repeat: -1,
    yoyo: true,
    ease: 'power1.inOut'
  })
  
  // 滚动线动画
  gsap.to('.animate-scroll-line', {
    y: 24,
    duration: 1.5,
    repeat: -1,
    ease: 'power1.inOut'
  })
  
  // 跑马灯
  gsap.to('.marquee-content', {
    xPercent: -50,
    ease: 'none',
    duration: 25,
    repeat: -1
  })
  
  // ==================== Why Us ScrollTrigger 滚动联动 ====================
  gsap.utils.toArray('.feature-card').forEach((el, i) => {
    gsap.fromTo(el, 
      { y: 80, opacity: 0 },
      {
        y: 0,
        opacity: 1,
        duration: 0.9,
        ease: 'power3.out',
        scrollTrigger: {
          trigger: el,
          start: 'top 85%',
          toggleActions: 'play none none reverse'
        },
        delay: i * 0.15
      }
    )
  })
  
  // ==================== Services ScrollTrigger 滚动联动 ====================
  gsap.utils.toArray('.service-card').forEach((el, i) => {
    gsap.fromTo(el,
      { y: 60, opacity: 0, scale: 0.95 },
      {
        y: 0,
        opacity: 1,
        scale: 1,
        duration: 0.8,
        ease: 'power2.out',
        scrollTrigger: {
          trigger: el,
          start: 'top 88%',
          toggleActions: 'play none none reverse'
        },
        delay: i * 0.12
      }
    )
  })
})
</script>

<style lang="scss" scoped>
.home-page {
  position: relative;
  background: #0a0a0a;
}

// 浮动光晕
.floating-orb {
  background: radial-gradient(circle, rgba(184, 230, 0, 0.08) 0%, transparent 70%);
  filter: blur(20px);
  animation: float 8s ease-in-out infinite;
  
  &.orb-2 {
    background: radial-gradient(circle, rgba(184, 230, 0, 0.05) 0%, transparent 70%);
    animation-delay: -3s;
  }
  
  &.orb-3 {
    background: radial-gradient(circle, rgba(0, 243, 255, 0.06) 0%, transparent 70%);
    animation-delay: -5s;
  }
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0);
  }
  33% {
    transform: translate(15px, -10px);
  }
  66% {
    transform: translate(-10px, 15px);
  }
}

// 主按钮 - 霓虹绿填充
.cta-primary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #ccff00;
  color: #0a0a0a;
  font-weight: 700;
  font-size: 1rem;
  padding: 1.1rem 2.8rem;
  border-radius: 9999px;
  border: none;
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 0 24px rgba(204, 255, 0, 0.45), 0 0 60px rgba(204, 255, 0, 0.2);
  }

  &:active {
    transform: translateY(0);
    box-shadow: 0 0 12px rgba(204, 255, 0, 0.3);
  }
}

// 副按钮 - 幽灵样式 + 弹簧回弹
.cta-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  color: #ffffff;
  font-weight: 500;
  font-size: 1rem;
  padding: 1.1rem 2.4rem;
  border-radius: 9999px;
  border: 1.5px solid #555555;
  cursor: pointer;
  transition: transform 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275),
              border-color 0.3s ease,
              color 0.3s ease,
              box-shadow 0.3s ease;

  &:hover {
    transform: scale(1.06);
    border-color: #ccff00;
    color: #ccff00;
    box-shadow: 0 0 16px rgba(204, 255, 0, 0.15);
  }

  &:active {
    transform: scale(0.97);
  }
}

// 玻璃卡片
.glass-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(10px);
}

// 霓虹发光文字
.text-neon-glow {
  color: #b8e600;
  text-shadow: 
    0 0 10px rgba(184, 230, 0, 0.5),
    0 0 20px rgba(184, 230, 0, 0.3),
    0 0 40px rgba(184, 230, 0, 0.2);
  animation: neon-title-glow 3s ease-in-out infinite;
}

@keyframes neon-title-glow {
  0%, 100% {
    text-shadow: 
      0 0 10px rgba(184, 230, 0, 0.5),
      0 0 20px rgba(184, 230, 0, 0.3);
  }
  50% {
    text-shadow: 
      0 0 15px rgba(184, 230, 0, 0.7),
      0 0 30px rgba(184, 230, 0, 0.5),
      0 0 50px rgba(184, 230, 0, 0.3);
  }
}

// 跑马灯
.marquee-track {
  mask-image: linear-gradient(
    to right,
    transparent 0%,
    black 10%,
    black 90%,
    transparent 100%
  );
}

// 网格背景
.bg-grid-pattern {
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
}

// 响应式
@media (max-width: 768px) {
  .cta-primary,
  .cta-ghost {
    width: 100%;
    text-align: center;
  }
}
</style>