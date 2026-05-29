<template>
  <div class="radar-container">
    <svg viewBox="0 0 100 100" class="radar-svg">
      <!-- 定义发光滤镜 -->
      <defs>
        <filter id="glow" x="-50%" y="-50%" width="200%" height="200%">
          <feGaussianBlur stdDeviation="1.5" result="coloredBlur"/>
          <feMerge>
            <feMergeNode in="coloredBlur"/>
            <feMergeNode in="SourceGraphic"/>
          </feMerge>
        </filter>
        <filter id="vertexGlow" x="-100%" y="-100%" width="300%" height="300%">
          <feGaussianBlur stdDeviation="2" result="blur"/>
          <feMerge>
            <feMergeNode in="blur"/>
            <feMergeNode in="blur"/>
            <feMergeNode in="SourceGraphic"/>
          </feMerge>
        </filter>
      </defs>
      
      <!-- 背景网格 (3层) -->
      <polygon points="50,10 85,30 85,70 50,90 15,70 15,30" class="grid-layer" />
      <polygon points="50,25 67.5,35 67.5,65 50,75 32.5,65 32.5,35" class="grid-layer" />
      
      <!-- 实际能力值多边形 -->
      <polygon :points="points" class="stat-shape" filter="url(#glow)" />
      
      <!-- 顶点发光圆点 -->
      <g v-for="(point, i) in vertexPoints" :key="i">
        <circle :cx="point.x" :cy="point.y" r="2.5" class="vertex-dot" filter="url(#vertexGlow)" />
        <circle :cx="point.x" :cy="point.y" r="1" fill="#b8e600" />
      </g>
    </svg>
    <!-- 标签 (绝对定位) -->
    <div class="label top">力量</div>
    <div class="label right-top">速度</div>
    <div class="label right-btm">战术</div>
    <div class="label btm">经验</div>
    <div class="label left-btm">耐力</div>
    <div class="label left-top">爆发</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  stats: { 
    type: Array, 
    required: true 
  } // [Strength, Speed, Tactics, Exp, Stamina, Burst] (0-100)
})

// 计算六边形坐标点
const points = computed(() => {
  const center = 50
  const maxRadius = 40
  const angles = [-90, -30, 30, 90, 150, 210] // 对应6个顶点的角度
  
  return angles.map((angle, index) => {
    const value = props.stats[index] || 50
    const radius = (value / 100) * maxRadius
    const rad = (angle * Math.PI) / 180
    const x = center + radius * Math.cos(rad)
    const y = center + radius * Math.sin(rad)
    return `${x},${y}`
  }).join(' ')
})

// 顶点坐标用于绘制圆点
const vertexPoints = computed(() => {
  const center = 50
  const maxRadius = 40
  const angles = [-90, -30, 30, 90, 150, 210]
  
  return angles.map((angle, index) => {
    const value = props.stats[index] || 50
    const radius = (value / 100) * maxRadius
    const rad = (angle * Math.PI) / 180
    return {
      x: center + radius * Math.cos(rad),
      y: center + radius * Math.sin(rad)
    }
  })
})
</script>

<style scoped>
.radar-container {
  position: relative;
  width: 200px;
  height: 200px;
}
.radar-svg {
  width: 100%;
  height: 100%;
  overflow: visible;
}
.grid-layer {
  fill: none;
  stroke: rgba(255, 255, 255, 0.08);
  stroke-width: 0.5;
}
.stat-shape {
  fill: rgba(184, 230, 0, 0.15);
  stroke: #b8e600;
  stroke-width: 1.2;
  transition: all 0.5s ease;
}
.vertex-dot {
  fill: #b8e600;
  stroke: none;
  filter: url(#vertexGlow);
}
.label {
  position: absolute;
  color: #888;
  font-size: 11px;
  text-shadow: none;
  font-family: 'Orbitron', sans-serif;
  letter-spacing: 1px;
}
.label.top { top: -5px; left: 50%; transform: translateX(-50%); }
.label.btm { bottom: -5px; left: 50%; transform: translateX(-50%); }
.label.right-top { top: 20%; right: -10px; }
.label.right-btm { bottom: 20%; right: -10px; }
.label.left-top { top: 20%; left: -10px; }
.label.left-btm { bottom: 20%; left: -10px; }
</style>
