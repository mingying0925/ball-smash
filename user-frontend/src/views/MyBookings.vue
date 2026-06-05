<template>
  <div class="my-bookings-page">
    <div class="page-header">
      <h1>订单中心</h1>
      <p>场地调度 · 装备调教 一站式管理</p>
    </div>

    <div class="segmented-control">
      <div class="segment-track">
        <div
          class="segment-indicator"
          :class="{ 'right': activeOrderType === 'stringing' }"
        ></div>
        <div
          class="segment-item"
          :class="{ active: activeOrderType === 'court' }"
          @click="switchOrderType('court')"
        >
          <span class="segment-icon">🏟</span>
          <span>场地调度</span>
        </div>
        <div
          class="segment-item"
          :class="{ active: activeOrderType === 'stringing' }"
          @click="switchOrderType('stringing')"
        >
          <span class="segment-icon">🏸</span>
          <span>装备调教</span>
        </div>
      </div>
    </div>

    <transition name="fade-slide" mode="out-in">
      <div v-if="activeOrderType === 'court'" key="court" class="order-section">
        <div class="sub-tabs">
          <div
            v-for="tab in courtTabs"
            :key="tab.key"
            class="sub-tab"
            :class="{ active: activeCourtTab === tab.key }"
            @click="activeCourtTab = tab.key"
          >
            {{ tab.label }}
            <span v-if="tab.key === 'upcoming' && upcomingCount" class="tab-count">{{ upcomingCount }}</span>
          </div>
        </div>

        <div v-if="courtLoading" class="skeleton-list">
          <div v-for="i in 3" :key="i" class="skeleton-card">
            <div class="skeleton-line wide"></div>
            <div class="skeleton-line medium"></div>
            <div class="skeleton-line short"></div>
          </div>
        </div>

        <div v-else-if="currentCourtList.length > 0" class="bookings-list">
          <div
            v-for="booking in currentCourtList"
            :key="booking.id"
            class="booking-card"
            :class="{ cancelled: booking.status === 1 }"
          >
            <div class="booking-info">
              <div class="main-info">
                <div class="court-name">{{ booking.courtName || ('场地 #' + booking.courtId) }}</div>
                <div class="booking-time">
                  <el-icon><Calendar /></el-icon>
                  {{ booking.date }} {{ booking.timeSlot }}
                </div>
              </div>
              <div class="sub-info">
                <span><el-icon><User /></el-icon> {{ booking.bookerName }}</span>
                <span><el-icon><Phone /></el-icon> {{ maskPhone(booking.phone) }}</span>
              </div>
            </div>
            <div class="booking-status">
              <el-tag :type="getStatusType(booking)" size="large">
                {{ getStatusText(booking) }}
              </el-tag>
              <el-button
                v-if="canCancel(booking)"
                type="danger"
                plain
                size="small"
                @click="handleCancel(booking)"
              >
                取消预约
              </el-button>
            </div>
          </div>
        </div>

        <div v-else class="empty-state">
          <div class="empty-icon">🏟</div>
          <p class="empty-text">{{ courtEmptyText }}</p>
        </div>
      </div>

      <div v-else key="stringing" class="order-section">
        <div v-if="stringingLoading" class="skeleton-list">
          <div v-for="i in 3" :key="i" class="skeleton-card">
            <div class="skeleton-line wide"></div>
            <div class="skeleton-grid">
              <div class="skeleton-block"></div>
              <div class="skeleton-block"></div>
              <div class="skeleton-block"></div>
            </div>
            <div class="skeleton-line short"></div>
          </div>
        </div>

        <div v-else-if="stringingOrders.length > 0" class="stringing-list">
          <div
            v-for="order in stringingOrders"
            :key="order.id"
            class="stringing-card"
            @click="viewOrderDetail(order.id)"
          >
            <div class="card-header">
              <div class="order-meta">
                <span class="order-no">{{ order.orderNo }}</span>
                <span class="order-time">{{ formatTime(order.createdAt) }}</span>
              </div>
              <div class="status-dot-wrapper">
                <span
                  class="status-dot"
                  :class="getStatusDotClass(order.status)"
                ></span>
                <span class="status-label" :class="'status-' + order.status">
                  {{ getStringingStatusText(order.status) }}
                </span>
              </div>
            </div>

            <div class="core-params">
              <div class="param-item">
                <div class="param-value">{{ order.racketBrand }} {{ order.racketModel }}</div>
                <div class="param-label">球拍型号</div>
              </div>
              <div class="param-item">
                <div class="param-value">{{ order.stringType }}</div>
                <div class="param-label">线材型号</div>
              </div>
              <div class="param-item">
                <div class="param-value">{{ order.horizontalTension }}/{{ order.verticalTension }} lbs</div>
                <div class="param-label">指定磅数</div>
              </div>
            </div>

            <div class="card-footer">
              <div class="footer-info">
                <span class="service-type">{{ order.serviceType }}</span>
                <span class="price">¥{{ order.totalPrice }}</span>
              </div>
              <div class="footer-actions">
                <el-button
                  v-if="order.status === 'pending'"
                  type="danger"
                  plain
                  size="small"
                  @click.stop="handleCancelStringingOrder(order.id)"
                >
                  取消订单
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="empty-state">
          <div class="empty-icon">🏸</div>
          <p class="empty-text">暂无装备调教记录</p>
          <button class="btn-neon-outline" @click="goToStringingOrder">
            前往穿线服务
          </button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getMyBookings, cancelBooking } from '@/api/booking'
import { getMyOrders, cancelOrder as cancelStringingOrder } from '@/api/stringing'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, User, Phone } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

const activeOrderType = ref('court')
const activeCourtTab = ref('upcoming')

const courtLoading = ref(false)
const stringingLoading = ref(false)

const upcoming = ref([])
const history = ref([])
const cancelled = ref([])
const stringingOrders = ref([])

const courtTabs = [
  { key: 'upcoming', label: '待使用' },
  { key: 'history', label: '已完成' },
  { key: 'cancelled', label: '已取消' }
]

const upcomingCount = computed(() => upcoming.value.length)

const currentCourtList = computed(() => {
  switch (activeCourtTab.value) {
    case 'upcoming': return upcoming.value
    case 'history': return history.value
    case 'cancelled': return cancelled.value
    default: return []
  }
})

const courtEmptyText = computed(() => {
  switch (activeCourtTab.value) {
    case 'upcoming': return '暂无待使用的预约'
    case 'history': return '暂无历史预约记录'
    case 'cancelled': return '暂无已取消的预约'
    default: return '暂无数据'
  }
})

function switchOrderType(type) {
  if (activeOrderType.value === type) return
  activeOrderType.value = type
  if (type === 'stringing' && stringingOrders.value.length === 0) {
    loadStringingOrders()
  }
}

function getStatusType(booking) {
  if (booking.status === 1) return 'info'
  const bookingDateTime = dayjs(`${booking.date} ${booking.timeSlot.split('-')[0]}`)
  const now = dayjs()
  if (bookingDateTime.isBefore(now)) return 'success'
  if (bookingDateTime.diff(now, 'hour') <= 2) return 'warning'
  return 'primary'
}

function getStatusText(booking) {
  if (booking.status === 1) return '已取消'
  const bookingDateTime = dayjs(`${booking.date} ${booking.timeSlot.split('-')[0]}`)
  const now = dayjs()
  if (bookingDateTime.isBefore(now)) return '已完成'
  if (bookingDateTime.diff(now, 'hour') <= 2) return '即将开始'
  return '待使用'
}

function maskPhone(phone) {
  if (!phone || phone.length < 11) return phone
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

function canCancel(booking) {
  if (booking.status !== 0) return false
  const bookingDateTime = dayjs(`${booking.date} ${booking.timeSlot.split('-')[0]}`)
  const cancelDeadline = bookingDateTime.subtract(2, 'hour')
  return dayjs().isBefore(cancelDeadline)
}

async function handleCancel(booking) {
  try {
    await ElMessageBox.confirm(
      `确定要取消 ${booking.date} ${booking.timeSlot} 的预约吗？`,
      '取消预约',
      { confirmButtonText: '确定取消', cancelButtonText: '再想想', type: 'warning' }
    )
    await cancelBooking(booking.id)
    ElMessage.success('取消预约成功')
    await loadBookings()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预约失败:', error)
    }
  }
}

function getStringingStatusText(status) {
  const map = {
    pending: '待接收',
    processing: '穿线中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return map[status] || status
}

function getStatusDotClass(status) {
  const map = {
    pending: 'dot-gray',
    processing: 'dot-amber',
    completed: 'dot-green',
    cancelled: 'dot-gray'
  }
  return map[status] || 'dot-gray'
}

function formatTime(time) {
  if (!time) return ''
  return dayjs(time).format('MM-DD HH:mm')
}

async function handleCancelStringingOrder(id) {
  try {
    await ElMessageBox.confirm(
      '确定要取消该穿线订单吗？',
      '取消订单',
      { confirmButtonText: '确定取消', cancelButtonText: '再想想', type: 'warning' }
    )
    await cancelStringingOrder(id)
    ElMessage.success('订单已取消')
    await loadStringingOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
}

function viewOrderDetail(id) {
  router.push(`/stringing/orders/${id}`)
}

function goToStringingOrder() {
  router.push('/stringing/order')
}

async function loadBookings() {
  try {
    courtLoading.value = true
    const res = await getMyBookings()
    upcoming.value = res.data?.upcoming || []
    history.value = res.data?.history || []
    cancelled.value = res.data?.cancelled || []
  } catch (error) {
    console.error('获取预约列表失败:', error)
  } finally {
    courtLoading.value = false
  }
}

async function loadStringingOrders() {
  try {
    stringingLoading.value = true
    const userId = userStore.userInfo?.id
    const res = await getMyOrders(userId)
    stringingOrders.value = res.data || []
  } catch (error) {
    console.error('获取穿线订单失败:', error)
  } finally {
    stringingLoading.value = false
  }
}

onMounted(() => {
  loadBookings()
})
</script>

<style lang="scss" scoped>
$neon-green: #ccff00;
$neon-blue: #00f3ff;
$dark-bg: #0a0a0a;
$dark-surface: #1a1a1a;
$dark-card: #151515;
$dark-elevated: #202020;
$text-primary: #ffffff;
$text-secondary: #a0a0a0;
$text-muted: #666666;

.my-bookings-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 24px;

  h1 {
    margin: 0 0 8px;
    font-size: 32px;
    font-family: 'Russo One', sans-serif;
    color: $neon-green;
    text-shadow: 0 0 10px rgba(204, 255, 0, 0.3);
  }

  p {
    margin: 0;
    color: $text-muted;
    font-size: 14px;
    letter-spacing: 0.1em;
  }
}

.segmented-control {
  display: flex;
  justify-content: center;
  margin-bottom: 28px;
}

.segment-track {
  display: flex;
  position: relative;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 4px;
  overflow: hidden;
}

.segment-indicator {
  position: absolute;
  top: 4px;
  left: 4px;
  width: calc(50% - 4px);
  height: calc(100% - 8px);
  background: #1a1a1a;
  border-radius: 9px;
  transition: transform 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 0 12px rgba(0, 0, 0, 0.5);
  z-index: 0;

  &.right {
    transform: translateX(100%);
  }
}

.segment-item {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 28px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: $text-muted;
  transition: color 0.3s ease;
  user-select: none;
  white-space: nowrap;

  &.active {
    color: $neon-green;
    text-shadow: 0 0 8px rgba(204, 255, 0, 0.4);
  }

  .segment-icon {
    font-size: 16px;
  }
}

.sub-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  padding: 4px;
}

.sub-tab {
  flex: 1;
  text-align: center;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  color: $text-muted;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;

  &.active {
    background: rgba(255, 255, 255, 0.08);
    color: $neon-green;
  }

  .tab-count {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 18px;
    height: 18px;
    padding: 0 5px;
    margin-left: 4px;
    font-size: 11px;
    font-weight: 600;
    background: $neon-green;
    color: $dark-bg;
    border-radius: 9px;
  }
}

.order-section {
  min-height: 300px;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton-line {
  height: 14px;
  border-radius: 6px;
  background: linear-gradient(90deg, rgba(255,255,255,0.04) 25%, rgba(255,255,255,0.08) 50%, rgba(255,255,255,0.04) 75%);
  background-size: 200% 100%;
  animation: skeleton-shimmer 1.8s ease-in-out infinite;

  &.wide { width: 60%; height: 18px; }
  &.medium { width: 45%; }
  &.short { width: 30%; }
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.skeleton-block {
  height: 48px;
  border-radius: 8px;
  background: linear-gradient(90deg, rgba(255,255,255,0.04) 25%, rgba(255,255,255,0.08) 50%, rgba(255,255,255,0.04) 75%);
  background-size: 200% 100%;
  animation: skeleton-shimmer 1.8s ease-in-out infinite;
}

@keyframes skeleton-shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.bookings-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.booking-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-left: 4px solid $neon-green;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.05);
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 0 20px rgba(204, 255, 0, 0.1);
    border-color: rgba(204, 255, 0, 0.3);
  }

  &.cancelled {
    border-left-color: #666;
    opacity: 0.6;
  }

  .booking-info {
    flex: 1;

    .main-info {
      margin-bottom: 10px;

      .court-name {
        font-size: 18px;
        font-weight: bold;
        color: #fff;
        margin-bottom: 5px;
      }

      .booking-time {
        display: flex;
        align-items: center;
        gap: 5px;
        color: $neon-blue;
        font-size: 14px;
      }
    }

    .sub-info {
      display: flex;
      gap: 20px;
      color: #666;
      font-size: 13px;

      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }

  .booking-status {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 10px;
  }
}

.stringing-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.stringing-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 14px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 3px;
    height: 100%;
    background: $neon-green;
    opacity: 0.6;
    transition: opacity 0.3s;
  }

  &:hover {
    background: rgba(255, 255, 255, 0.08);
    border-color: rgba(204, 255, 0, 0.25);
    transform: translateY(-2px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.3), 0 0 24px rgba(204, 255, 0, 0.06);

    &::before {
      opacity: 1;
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.order-meta {
  display: flex;
  align-items: center;
  gap: 12px;

  .order-no {
    font-family: 'Russo One', monospace;
    font-size: 13px;
    color: $text-secondary;
    letter-spacing: 0.05em;
  }

  .order-time {
    font-size: 12px;
    color: $text-muted;
  }
}

.status-dot-wrapper {
  display: flex;
  align-items: center;
  gap: 6px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;

  &.dot-gray {
    background: #666;
    box-shadow: 0 0 6px rgba(102, 102, 102, 0.4);
  }

  &.dot-amber {
    background: #f59e0b;
    box-shadow: 0 0 8px rgba(245, 158, 11, 0.5);
    animation: amber-blink 1.5s ease-in-out infinite;
  }

  &.dot-green {
    background: $neon-green;
    box-shadow: 0 0 10px rgba(204, 255, 0, 0.6);
  }
}

@keyframes amber-blink {
  0%, 100% { opacity: 1; box-shadow: 0 0 8px rgba(245, 158, 11, 0.5); }
  50% { opacity: 0.4; box-shadow: 0 0 4px rgba(245, 158, 11, 0.2); }
}

.status-label {
  font-size: 12px;
  font-weight: 500;

  &.status-pending { color: $text-muted; }
  &.status-processing { color: #f59e0b; }
  &.status-completed { color: $neon-green; }
  &.status-cancelled { color: $text-muted; }
}

.core-params {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.param-item {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 10px;
  padding: 12px 10px;
  text-align: center;

  .param-value {
    font-size: 15px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 4px;
    line-height: 1.3;
    word-break: break-all;
  }

  .param-label {
    font-size: 11px;
    color: $text-muted;
    text-transform: uppercase;
    letter-spacing: 0.08em;
  }
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.footer-info {
  display: flex;
  align-items: center;
  gap: 12px;

  .service-type {
    font-size: 12px;
    color: $text-muted;
    padding: 2px 8px;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 4px;
  }

  .price {
    font-family: 'Russo One', monospace;
    font-size: 16px;
    color: $neon-green;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;

  .empty-icon {
    font-size: 48px;
    margin-bottom: 16px;
    opacity: 0.5;
  }

  .empty-text {
    color: $text-muted;
    font-size: 14px;
    margin: 0 0 24px;
  }
}

.btn-neon-outline {
  background: transparent;
  color: $neon-green;
  font-weight: 600;
  font-size: 14px;
  border: 2px solid $neon-green;
  padding: 10px 24px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    background: $neon-green;
    color: $dark-bg;
    box-shadow: 0 0 20px rgba(204, 255, 0, 0.4);
  }
}

:deep(.el-empty__description) {
  color: #666;
}

@media (max-width: 600px) {
  .booking-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;

    .booking-status {
      align-items: flex-start;
      flex-direction: row;
    }
  }

  .core-params {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .param-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    text-align: left;
    padding: 10px 14px;

    .param-value {
      margin-bottom: 0;
    }
  }

  .segment-item {
    padding: 10px 18px;
    font-size: 13px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
