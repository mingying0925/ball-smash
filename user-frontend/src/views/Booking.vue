<template>
  <div class="booking-page">
    <div class="page-header">
      <h1>场地预约</h1>
      <p>选择日期、时间和场地进行预约</p>
    </div>
    
    <!-- 步骤条 -->
    <el-steps :active="currentStep" align-center class="booking-steps">
      <el-step title="选择日期" />
      <el-step title="选择时间和场地" />
      <el-step title="确认预约" />
    </el-steps>
    
    <!-- 步骤1：选择日期 -->
    <div v-show="currentStep === 0" class="step-content">
      <div class="card">
        <h3>选择预约日期</h3>
        <div class="date-picker">
          <div 
            v-for="date in availableDates" 
            :key="date.date"
            class="date-item"
            :class="{ 
              active: selectedDate === date.date,
              today: date.isToday 
            }"
            @click="selectDate(date.date)"
          >
            <div class="day">{{ formatDay(date.date) }}</div>
            <div class="week">{{ getWeekDay(date.date, date.isToday) }}</div>
          </div>
        </div>
        <div class="step-actions">
          <el-button type="primary" size="large" @click="nextStep" :disabled="!selectedDate">
            下一步
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 步骤2：选择时间和场地 -->
    <div v-show="currentStep === 1" class="step-content">
      <div class="card">
        <h3>选择时间和场地 - {{ selectedDate }}</h3>
        
        <div class="booking-grid" v-loading="loading">
          <table class="grid-table">
            <thead>
              <tr>
                <th>时间段</th>
                <th v-for="court in courts" :key="court.id">
                  {{ court.name }}
                  <el-tag v-if="court.status !== 0" type="info" size="small">维护中</el-tag>
                </th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="slot in timeSlots" :key="slot">
                <td class="time-cell">{{ slot }}</td>
                <td 
                  v-for="court in courts" 
                  :key="court.id"
                  class="court-cell"
                  :class="getCellClass(court.id, slot)"
                  @click="selectSlot(court, slot)"
                >
                  <template v-if="isSelected(court.id, slot)">
                    <el-icon><Check /></el-icon> 已选
                  </template>
                  <template v-else-if="isBooked(court.id, slot)">
                    已预约
                  </template>
                  <template v-else-if="court.status !== 0">
                    不可用
                  </template>
                  <template v-else-if="isPast(slot)">
                    已过期
                  </template>
                  <template v-else>
                    可预约
                  </template>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <div class="legend">
          <span class="legend-item"><span class="dot available"></span>可预约</span>
          <span class="legend-item"><span class="dot selected"></span>已选择</span>
          <span class="legend-item"><span class="dot booked"></span>已预约</span>
          <span class="legend-item"><span class="dot disabled"></span>不可用</span>
        </div>
        
        <div class="step-actions">
          <el-button size="large" @click="prevStep">上一步</el-button>
          <el-button type="primary" size="large" @click="nextStep" :disabled="!selectedSlot">
            下一步
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 步骤3：确认预约 -->
    <div v-show="currentStep === 2" class="step-content">
      <div class="card">
        <h3>确认预约信息</h3>
        
        <div class="confirm-info" v-if="selectedSlot">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="预约日期">{{ selectedDate }}</el-descriptions-item>
            <el-descriptions-item label="预约场地">{{ selectedSlot.court?.name }}</el-descriptions-item>
            <el-descriptions-item label="预约时段">{{ selectedSlot.timeSlot }}</el-descriptions-item>
          </el-descriptions>
          
          <el-form 
            ref="bookingFormRef"
            :model="bookingForm" 
            :rules="bookingRules"
            label-width="100px"
            class="booking-form"
          >
            <el-form-item label="预约人姓名" prop="bookerName">
              <el-input v-model="bookingForm.bookerName" placeholder="请输入您的姓名" />
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="bookingForm.phone" placeholder="请输入联系电话" maxlength="11" />
            </el-form-item>
          </el-form>
        </div>
        
        <div class="step-actions">
          <el-button size="large" @click="prevStep">上一步</el-button>
          <el-button type="primary" size="large" :loading="submitting" @click="submitBooking">
            确认预约
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getCourts, getCourtStatus, createBooking } from '@/api/booking'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

const currentStep = ref(0)
const loading = ref(false)
const submitting = ref(false)

const availableDates = ref([])
const selectedDate = ref('')
const courts = ref([])
const bookings = ref([])
const selectedSlot = ref(null)

const bookingFormRef = ref(null)
const bookingForm = reactive({
  bookerName: '',
  phone: ''
})

const bookingRules = {
  bookerName: [
    { required: true, message: '请输入预约人姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const timeSlots = [
  '08:00-09:00', '09:00-10:00', '10:00-11:00', '11:00-12:00',
  '14:00-15:00', '15:00-16:00', '16:00-17:00', '17:00-18:00',
  '18:00-19:00', '19:00-20:00', '20:00-21:00', '21:00-22:00'
]

const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

function formatDay(dateStr) {
  return dayjs(dateStr).format('MM/DD')
}

function getWeekDay(dateStr, isToday) {
  if (isToday) return '今天'
  return weekDays[dayjs(dateStr).day()]
}

function selectDate(date) {
  selectedDate.value = date
  selectedSlot.value = null
}

function getCellClass(courtId, slot) {
  if (isSelected(courtId, slot)) return 'selected'
  if (isBooked(courtId, slot)) return 'booked'
  const court = courts.value.find(c => c.id === courtId)
  if (court?.status !== 0) return 'disabled'
  if (isPast(slot)) return 'disabled'
  return 'available'
}

function isSelected(courtId, slot) {
  return selectedSlot.value?.courtId === courtId && selectedSlot.value?.timeSlot === slot
}

function isBooked(courtId, slot) {
  return bookings.value.some(
    b => b.courtId === courtId && b.timeSlot === slot && b.status === 0
  )
}

function isPast(slot) {
  if (selectedDate.value !== dayjs().format('YYYY-MM-DD')) return false
  const [startTime] = slot.split('-')
  const slotTime = dayjs(`${selectedDate.value} ${startTime}`)
  return dayjs().add(1, 'hour').isAfter(slotTime)
}

function selectSlot(court, slot) {
  if (court.status !== 0) return
  if (isBooked(court.id, slot)) return
  if (isPast(slot)) return
  
  if (isSelected(court.id, slot)) {
    selectedSlot.value = null
  } else {
    selectedSlot.value = {
      courtId: court.id,
      court: court,
      timeSlot: slot
    }
  }
}

function nextStep() {
  if (currentStep.value < 2) {
    currentStep.value++
    if (currentStep.value === 1) {
      loadCourtStatus()
    }
  }
}

function prevStep() {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

async function loadCourtStatus() {
  try {
    loading.value = true
    const res = await getCourtStatus(selectedDate.value)
    courts.value = res.data?.courts || []
    bookings.value = res.data?.bookings || []
  } catch (error) {
    console.error('获取场地状态失败:', error)
  } finally {
    loading.value = false
  }
}

async function submitBooking() {
  if (!bookingFormRef.value) return
  
  try {
    await bookingFormRef.value.validate()
    submitting.value = true
    
    const data = {
      courtId: selectedSlot.value.courtId,
      date: selectedDate.value,
      timeSlot: selectedSlot.value.timeSlot,
      bookerName: bookingForm.bookerName,
      phone: bookingForm.phone
    }
    
    await createBooking(data)
    
    ElMessage.success('预约成功！')
    router.push('/my-bookings')
  } catch (error) {
    console.error('预约失败:', error)
  } finally {
    submitting.value = false
  }
}

function generateDates() {
  const dates = []
  for (let i = 0; i <= 7; i++) {
    const date = dayjs().add(i, 'day')
    dates.push({
      date: date.format('YYYY-MM-DD'),
      isToday: i === 0
    })
  }
  availableDates.value = dates
  selectedDate.value = dates[0].date
}

// 初始化用户信息到表单
watch(() => userStore.userInfo, (info) => {
  if (info) {
    bookingForm.bookerName = info.username || ''
    bookingForm.phone = info.phone || ''
  }
}, { immediate: true })

onMounted(() => {
  generateDates()
})
</script>

<style lang="scss" scoped>
$neon-green: #ccff00;
$neon-blue: #00f3ff;
$dark-bg: #0a0a0a;
$dark-surface: #1a1a1a;
$dark-card: #151515;

.booking-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  
  h1 {
    margin: 0 0 10px;
    font-size: 32px;
    font-family: 'Russo One', sans-serif;
    color: $neon-green;
    text-shadow: 0 0 10px rgba(204, 255, 0, 0.3);
  }
  
  p {
    margin: 0;
    color: #666;
  }
}

.booking-steps {
  margin-bottom: 30px;
  
  :deep(.el-step__title) {
    color: #666 !important;
  }
  
  :deep(.el-step__title.is-process) {
    color: $neon-green !important;
  }
  
  :deep(.el-step__head.is-process) {
    color: $neon-green;
    border-color: $neon-green;
  }
  
  :deep(.el-step__icon.is-text) {
    background: transparent;
  }
  
  :deep(.el-step__head.is-process .el-step__icon) {
    background: $neon-green;
    color: $dark-bg;
  }
  
  :deep(.el-step__head.is-finish) {
    color: $neon-blue;
    border-color: $neon-blue;
  }
  
  :deep(.el-step__head.is-finish .el-step__icon) {
    background: $neon-blue;
    color: $dark-bg;
  }
  
  :deep(.el-step__title.is-finish) {
    color: $neon-blue !important;
  }
}

.step-content {
  .card {
    background: $dark-card;
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-radius: 16px;
    padding: 35px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
    
    h3 {
      margin: 0 0 25px;
      font-size: 20px;
      color: #fff;
      font-family: 'Russo One', sans-serif;
    }
  }
}

.date-picker {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: center;
  margin-bottom: 30px;
  
  .date-item {
    min-width: 80px;
    padding: 15px 20px;
    text-align: center;
    border-radius: 12px;
    cursor: pointer;
    border: 2px solid rgba(255, 255, 255, 0.1);
    background: $dark-surface;
    transition: all 0.3s;
    
    &:hover {
      border-color: $neon-green;
      box-shadow: 0 0 15px rgba(204, 255, 0, 0.2);
    }
    
    &.active {
      background: $neon-green;
      border-color: $neon-green;
      color: $dark-bg;
      
      .week {
        color: rgba(0, 0, 0, 0.6);
      }
    }
    
    &.today {
      border-color: $neon-blue;
    }
    
    .day {
      font-size: 18px;
      font-weight: bold;
      color: #fff;
    }
    
    &.active .day {
      color: $dark-bg;
    }
    
    .week {
      font-size: 12px;
      color: #666;
      margin-top: 5px;
    }
  }
}

.booking-grid {
  overflow-x: auto;
  margin-bottom: 20px;
}

.grid-table {
  width: 100%;
  border-collapse: collapse;
  
  th, td {
    border: 1px solid rgba(255, 255, 255, 0.1);
    padding: 12px 8px;
    text-align: center;
  }
  
  th {
    background: $dark-surface;
    font-weight: bold;
    color: $neon-green;
  }
  
  .time-cell {
    background: $dark-surface;
    font-weight: 500;
    white-space: nowrap;
    color: #a0a0a0;
  }
  
  .court-cell {
    cursor: pointer;
    transition: all 0.3s;
    min-width: 80px;
    backdrop-filter: blur(10px);
    
    &.available {
      background: rgba(255, 255, 255, 0.05);
      color: #b8e600;
      border: 1px solid rgba(184, 230, 0, 0.3);
      
      &:hover {
        background: rgba(184, 230, 0, 0.1);
        border-color: rgba(184, 230, 0, 0.6);
        box-shadow: inset 0 0 20px rgba(184, 230, 0, 0.15);
      }
    }
    
    &.selected {
      background: rgba(184, 230, 0, 0.15);
      color: #b8e600;
      font-weight: 600;
      border: 1px solid #b8e600;
      box-shadow: inset 0 0 25px rgba(184, 230, 0, 0.3), 0 0 15px rgba(184, 230, 0, 0.3);
      transform: scale(1.02);
      animation: selected-pulse 2s ease-in-out infinite;
    }
    
    &.booked {
      background: rgba(60, 60, 60, 0.25);
      color: #666;
      border: 1px solid rgba(80, 80, 80, 0.2);
      cursor: not-allowed;
      opacity: 0.6;
    }
    
    &.disabled {
      background: rgba(40, 40, 40, 0.3);
      color: #555;
      border: 1px solid rgba(60, 60, 60, 0.15);
      cursor: not-allowed;
      opacity: 0.5;
    }
  }
}

.legend {
  display: flex;
  gap: 20px;
  justify-content: center;
  margin-bottom: 25px;
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    color: #888;
  }
  
  .dot {
    width: 14px;
    height: 14px;
    border-radius: 4px;
    
    &.available { background: rgba(16, 185, 129, 0.3); border: 1px solid #10b981; }
    &.selected { background: $neon-green; }
    &.booked { background: rgba(239, 68, 68, 0.3); border: 1px solid #ef4444; }
    &.disabled { background: rgba(255, 255, 255, 0.1); border: 1px solid #444; }
  }
}

.step-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 25px;
}

.confirm-info {
  max-width: 500px;
  margin: 0 auto;
  
  :deep(.el-descriptions) {
    background: $dark-surface;
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-radius: 8px;
  }
  
  :deep(.el-descriptions__label) {
    background: $dark-card !important;
    color: #888 !important;
  }
  
  :deep(.el-descriptions__content) {
    background: $dark-surface !important;
    color: #fff !important;
  }
  
  .booking-form {
    margin-top: 25px;
  }
}

@keyframes selected-pulse {
  0%, 100% {
    box-shadow: inset 0 0 25px rgba(184, 230, 0, 0.3), 0 0 15px rgba(184, 230, 0, 0.3);
  }
  50% {
    box-shadow: inset 0 0 30px rgba(184, 230, 0, 0.4), 0 0 20px rgba(184, 230, 0, 0.4);
  }
}

@media (max-width: 768px) {
  .date-picker {
    .date-item {
      min-width: 60px;
      padding: 10px 15px;
      
      .day {
        font-size: 14px;
      }
    }
  }
}
</style>
