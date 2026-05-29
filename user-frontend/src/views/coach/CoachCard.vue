<template>
  <div
    class="glass-card"
    @mouseenter="onMouseEnter"
    @mouseleave="onMouseLeave"
    @mousemove="onMouseMove"
    @click="$emit('select')"
  >
    <div class="card-texture"></div>

    <div class="card-image-wrapper" ref="imageWrapperRef">
      <img
        :src="coach.image"
        alt="Coach"
        class="card-image"
        :style="imageStyle"
        @error="handleImageError"
      />
      <div class="image-overlay"></div>
    </div>

    <div class="card-info">
      <h3 class="card-name">{{ coach.name }}</h3>
      <div class="card-level">LV.{{ coach.level }}</div>
    </div>

    <div class="card-glow-border"></div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'

defineProps({
  coach: {
    type: Object,
    required: true,
  },
})

defineEmits(['select'])

const isHovered = ref(false)
const imageWrapperRef = ref(null)

const parallax = reactive({
  rotateX: 0,
  rotateY: 0,
  scale: 1,
})

const imageStyle = computed(() => ({
  transform: `scale(${parallax.scale}) translate(${parallax.rotateY * -0.5}px, ${parallax.rotateX * -0.5}px)`,
}))

const onMouseEnter = () => {
  isHovered.value = true
  parallax.scale = 1.08
}

const onMouseLeave = () => {
  isHovered.value = false
  parallax.rotateX = 0
  parallax.rotateY = 0
  parallax.scale = 1
}

const onMouseMove = (e) => {
  if (!isHovered.value) return
  const rect = e.currentTarget.getBoundingClientRect()
  const x = e.clientX - rect.left
  const y = e.clientY - rect.top
  const centerX = rect.width / 2
  const centerY = rect.height / 2
  parallax.rotateX = ((y - centerY) / centerY) * 8
  parallax.rotateY = ((x - centerX) / centerX) * -8
}

const handleImageError = (e) => {
  e.target.src =
    'https://images.unsplash.com/photo-1534438327276-14e5300c3a48?q=80&w=1470&auto=format&fit=crop'
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Noto+Sans+SC:wght@400;700;900&family=Inter:wght@400;700;900&display=swap');

.glass-card {
  position: relative;
  width: 100%;
  min-width: 0;
  height: 400px;
  background: rgba(26, 26, 26, 0.6);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: border-color 0.4s ease, box-shadow 0.4s ease, transform 0.3s ease;
}

.glass-card:hover {
  border-color: #ccff00;
  box-shadow: 0 0 20px rgba(204, 255, 0, 0.15),
    0 0 60px rgba(204, 255, 0, 0.08),
    inset 0 0 30px rgba(204, 255, 0, 0.03);
  transform: translateY(-4px);
}

.card-texture {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: repeating-linear-gradient(
    0deg,
    transparent,
    transparent 2px,
    rgba(255, 255, 255, 0.008) 2px,
    rgba(255, 255, 255, 0.008) 4px
  );
  pointer-events: none;
  z-index: 1;
}

.card-image-wrapper {
  position: relative;
  width: 100%;
  height: 300px;
  overflow: hidden;
  border-radius: 8px 8px 0 0;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px 8px 0 0;
  filter: grayscale(40%) contrast(1.1) brightness(0.85);
  transition: filter 0.4s ease, transform 0.15s ease-out;
  will-change: transform;
}

.glass-card:hover .card-image {
  filter: grayscale(0%) contrast(1.05) brightness(0.95);
}

.image-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 50%;
  background: linear-gradient(to top, rgba(26, 26, 26, 0.95), transparent);
  pointer-events: none;
  z-index: 2;
}

.card-info {
  position: relative;
  z-index: 3;
  padding: 16px 20px;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.card-name {
  font-family: 'Noto Sans SC', 'Inter', sans-serif;
  font-size: 1.3rem;
  font-weight: 900;
  color: #fff;
  margin: 0;
  letter-spacing: 2px;
  transition: text-shadow 0.4s ease;
}

.glass-card:hover .card-name {
  text-shadow: 0 0 8px rgba(204, 255, 0, 0.4);
}

.card-level {
  font-family: 'Inter', monospace;
  font-size: 0.85rem;
  font-weight: 700;
  color: #ccff00;
  letter-spacing: 1px;
  opacity: 0.7;
  transition: opacity 0.3s ease;
}

.glass-card:hover .card-level {
  opacity: 1;
}

.card-glow-border {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 8px;
  pointer-events: none;
  z-index: 4;
  opacity: 0;
  transition: opacity 0.4s ease;
  box-shadow: inset 0 0 20px rgba(204, 255, 0, 0.05);
}

.glass-card:hover .card-glow-border {
  opacity: 1;
}

@media (max-width: 640px) {
  .glass-card {
    height: 360px;
  }

  .card-name {
    font-size: 1.1rem;
  }
}
</style>
