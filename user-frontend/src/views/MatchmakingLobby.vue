<template>
  <div class="lobby-page min-h-screen font-body relative overflow-hidden">
    <div class="fixed inset-0 bg-gradient-to-br from-[#0a0a0a] via-[#0d0d0d] to-[#1a1a1a] pointer-events-none z-0"></div>
    <div class="fixed inset-0 bg-[linear-gradient(rgba(255,255,255,0.015)_1px,transparent_1px),linear-gradient(90deg,rgba(255,255,255,0.015)_1px,transparent_1px)] bg-[length:60px_60px] pointer-events-none z-0"></div>

    <div class="fixed w-[600px] h-[600px] rounded-full pointer-events-none z-0 lobby-orb orb-a"></div>
    <div class="fixed w-[400px] h-[400px] rounded-full pointer-events-none z-0 lobby-orb orb-b"></div>

    <div class="relative z-10 max-w-7xl mx-auto px-6 py-10">

      <header class="lobby-header flex flex-col md:flex-row justify-between items-start md:items-center gap-6 mb-12">
        <div>
          <h1 class="lobby-title text-4xl md:text-5xl font-black text-white tracking-tight leading-none">
            战局集结
            <span class="title-sub block md:inline text-2xl md:text-3xl tracking-[0.3em] mt-2 md:mt-0 md:ml-4">SQUAD ASSEMBLY</span>
          </h1>
          <div class="title-line mt-4 w-24 h-[2px] bg-gradient-to-r from-[#ccff00] to-transparent"></div>
        </div>
        <button class="btn-launch" @click="showCreateDialog = true">
          <span class="btn-launch-text">发起战局</span>
          <span class="btn-launch-glow"></span>
        </button>
      </header>

      <div v-if="loading" class="flex justify-center items-center py-32">
        <div class="loader-ring"></div>
      </div>

      <div v-else-if="squads.length === 0" class="empty-state">
        <svg class="empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19.128a9.38 9.38 0 0 0 2.625.372 9.337 9.337 0 0 0 4.121-.952 4.125 4.125 0 0 0-7.533-2.493M15 19.128v-.003c0-1.113-.285-2.16-.786-3.07M15 19.128v.106A12.318 12.318 0 0 1 8.624 21c-2.331 0-4.512-.645-6.374-1.766l-.001-.109a6.375 6.375 0 0 1 11.964-3.07M12 6.375a3.375 3.375 0 1 1-6.75 0 3.375 3.375 0 0 1 6.75 0Zm8.25 2.25a2.625 2.625 0 1 1-5.25 0 2.625 2.625 0 0 1 5.25 0Z" />
        </svg>
        <p class="empty-text">暂无战局，点击右上角发起第一个战局</p>
      </div>

      <div v-else class="squad-grid">
        <div
            v-for="squad in squads"
            :key="squad.id"
            class="squad-card cursor-pointer"
            :data-squad-id="squad.id"
            @click="handleSquadClick(squad)"
          >
          <div class="card-scanline"></div>

          <div class="card-header">
            <h3 class="card-title">{{ squad.title }}</h3>
            <span class="level-tag" :class="`level-${squad.level}`">
              Lv.{{ squad.level }} {{ getLevelLabel(squad.level) }}
            </span>
          </div>

          <div class="card-info">
            <div class="info-row">
              <svg class="info-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round" d="M12 6v6h4.5m4.5 0a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              <span>{{ squad.matchTime }}</span>
            </div>
            <div class="info-row">
              <svg class="info-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round" d="M15 10.5a3 3 0 11-6 0 3 3 0 016 0z" />
                <path stroke-linecap="round" stroke-linejoin="round" d="M19.5 10.5c0 7.142-7.5 11.25-7.5 11.25S4.5 17.642 4.5 10.5a7.5 7.5 0 1115 0z" />
              </svg>
              <span>{{ squad.courtInfo }}</span>
            </div>
            <div class="info-row">
              <svg class="info-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round" d="M2.25 18.75a60.07 60.07 0 0115.797 2.101c.727.198 1.453-.342 1.453-1.096V18.75M3.75 4.5v.75A.75.75 0 013 6h-.75m0 0v-.375c0-.621.504-1.125 1.125-1.125H20.25M2.25 6v9m18-10.5v.75c0 .414.336.75.75.75h.75m-1.5-1.5h.375c.621 0 1.125.504 1.125 1.125v9.75c0 .621-.504 1.125-1.125 1.125h-.375m1.5-1.5H21a.75.75 0 00-.75.75v.75m0 0H3.75m0 0h-.375a1.125 1.125 0 01-1.125-1.125V15m1.5 1.5v-.75A.75.75 0 003 15h-.75M15 10.5a3 3 0 11-6 0 3 3 0 016 0zm3 0h.008v.008H18V10.5zm-12 0h.008v.008H6V10.5z" />
              </svg>
              <span>{{ squad.costRule || '场地费AA' }}</span>
            </div>
          </div>

          <div class="card-slots">
            <div class="slots-label">
              <span class="slots-label-text">SLOT STATUS</span>
              <span class="slots-count">{{ squad.joinedSlots }}/{{ squad.totalSlots }}</span>
            </div>
            <div class="slots-visual">
              <div
                v-for="i in squad.totalSlots"
                :key="i"
                class="slot-shape"
                :class="{ 'slot-filled': i <= squad.joinedSlots }"
              ></div>
            </div>
          </div>

          <div class="card-footer">
            <button
              v-if="squad.status === 0 && squad.joinedSlots < squad.totalSlots"
              class="btn-join"
              :disabled="joiningId === squad.id"
              @click="handleJoin(squad)"
            >
              {{ joiningId === squad.id ? '加入中...' : '立即加入' }}
            </button>
            <button
              v-else
              class="btn-join btn-join-disabled"
              disabled
            >
              集结完毕
            </button>
          </div>

          <div class="card-border-glow"></div>
        </div>
      </div>

    </div>

    <el-dialog
      v-model="showCreateDialog"
      title=""
      width="540px"
      :close-on-click-modal="false"
      custom-class="cyber-hud-dialog"
      :show-close="false"
      append-to-body
      destroy-on-close
    >
      <template #header="{ close }">
        <div class="hud-dialog-header">
          <div class="hud-header-left">
            <h2 class="hud-title">发起战局</h2>
            <span class="hud-subtitle">CREATE SQUAD</span>
          </div>
          <button class="hud-close-btn" @click="handleDialogClose(close)">
            <svg width="14" height="14" viewBox="0 0 14 14" fill="none">
              <path d="M1 1L13 13M13 1L1 13" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
          </button>
        </div>
        <div class="hud-header-deco">
          <span class="corner-dot corner-dot-tl"></span>
          <span class="corner-dot corner-dot-tr"></span>
        </div>
      </template>

      <el-form
        ref="createFormRef"
        :model="createForm"
        :rules="createRules"
        label-position="top"
        class="hud-form"
      >
        <el-form-item label="战局名称" prop="title">
          <el-input v-model="createForm.title" placeholder="给你的战局起个名字" maxlength="50" />
        </el-form-item>

        <div class="hud-form-row">
          <el-form-item label="水平要求" prop="level" class="flex-1">
            <el-select v-model="createForm.level" placeholder="选择等级" popper-class="cyber-select-dropdown" style="width: 100%">
              <el-option :value="1" label="Lv.1 入门局" />
              <el-option :value="2" label="Lv.2 进阶局" />
              <el-option :value="3" label="Lv.3 精英局" />
            </el-select>
          </el-form-item>
          <el-form-item label="总空位数" prop="totalSlots" class="flex-1">
            <el-input-number v-model="createForm.totalSlots" :min="2" :max="6" :step="1" style="width: 100%" />
          </el-form-item>
        </div>

        <el-form-item label="比赛日期" prop="match_date">
          <el-date-picker
            v-model="createForm.match_date"
            type="date"
            placeholder="选择比赛日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :disabled-date="disablePastDates"
            popper-class="cyber-picker-panel"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="比赛时间段" prop="time_range">
          <el-time-picker
            v-model="createForm.time_range"
            is-range
            range-separator="—"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="HH:mm"
            value-format="HH:mm"
            :disabled-hours="disabledHours"
            :disabled-minutes="disabledMinutes"
            popper-class="cyber-picker-panel"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="场地信息" prop="courtInfo">
          <el-select v-model="createForm.courtInfo" placeholder="选择场地" popper-class="cyber-select-dropdown" style="width: 100%">
            <el-option
              v-for="n in 10"
              :key="n"
              :label="`${n}号场地`"
              :value="`${n}号场地`"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="费用说明" prop="costRule">
          <el-input v-model="createForm.costRule" placeholder="如：场地费AA · 20元/人" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="hud-dialog-footer">
          <span class="corner-dot corner-dot-bl"></span>
          <span class="corner-dot corner-dot-br"></span>
          <button class="hud-btn-ghost" @click="handleDialogClose()">取消</button>
          <button class="hud-btn-primary" :disabled="submitting" @click="handleCreateSquad">
            {{ submitting ? '提交中...' : '立即发起' }}
          </button>
        </div>
      </template>
    </el-dialog>

    <el-drawer
      v-model="showSquadDetail"
      :title="''"
      size="500px"
      :close-on-click-modal="false"
      direction="rtl"
      custom-class="cyber-hud-drawer"
      append-to-body
    >
      <template #header>
        <div class="drawer-header">
          <h2 class="drawer-title">{{ squadDetail?.squad?.title || '战局详情' }}</h2>
          <span class="drawer-subtitle">SQUAD INTEL</span>
        </div>
      </template>

      <div v-if="loadingDetail" class="flex justify-center items-center py-32">
        <div class="loader-ring"></div>
      </div>

      <div v-else-if="squadDetail" class="squad-detail-content">
        <div class="status-section">
          <div class="status-row">
            <div class="status-label">比赛时间</div>
            <div class="status-value">{{ squadDetail.squad.matchTime }}</div>
          </div>
          <div class="status-row">
            <div class="status-label">场地信息</div>
            <div class="status-value">{{ squadDetail.squad.courtInfo }}</div>
          </div>
          <div class="status-row">
            <div class="status-label">费用说明</div>
            <div class="status-value">{{ squadDetail.squad.costRule || '场地费AA' }}</div>
          </div>
          <div class="status-row">
            <div class="status-label">等级要求</div>
            <div class="status-value level-tag" :class="`level-${squadDetail.squad.level}`">
              Lv.{{ squadDetail.squad.level }} {{ getLevelLabel(squadDetail.squad.level) }}
            </div>
          </div>
          <div class="status-row">
            <div class="status-label">状态</div>
            <div class="status-value" :class="getSquadStatusClass(squadDetail.squad.status)">
              {{ getSquadStatusText(squadDetail.squad.status) }}
            </div>
          </div>
          <div v-if="!isLocked" class="status-row">
            <div class="status-label">锁定倒计时</div>
            <div class="status-value countdown">{{ countdownText }}</div>
          </div>
          <div v-else class="status-row">
            <div class="status-label">状态</div>
            <div class="status-value locked">战局已锁定</div>
          </div>
        </div>

        <div class="roster-section">
          <h3 class="section-title">集结名单</h3>
          <div class="roster-grid">
            <div
              v-for="member in squadDetail.members"
              :key="member.id"
              class="member-card"
            >
              <div class="member-avatar">
                <img :src="member.avatar" alt="Avatar" />
                <span v-if="member.isHost" class="host-badge">队长</span>
              </div>
              <div class="member-name">{{ member.username }}</div>
            </div>
          </div>
        </div>

        <div class="actions-section">
          <div v-if="isHost">
            <button
              class="btn-action btn-disband"
              @click="handleDisbandSquad"
            >
              解散指令 (Disband)
            </button>
          </div>
          <div v-else-if="isUserMember">
            <button
              class="btn-action btn-abort"
              @click="handleQuitSquad"
            >
              撤离战局 (Abort)
            </button>
          </div>
          <div v-else-if="!isFull">
            <button
              class="btn-action btn-join"
              @click="handleJoinFromDetail"
            >
              立即加入
            </button>
          </div>
          <div v-if="isLocked && (isHost || isUserMember)" class="locked-warning">
            <svg class="warning-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
            </svg>
            <span>距离战局开始不足2小时，操作已受限</span>
          </div>
        </div>
      </div>

      <div v-else class="empty-detail">
        <p>请选择一个战局查看详情</p>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSquads, createSquad, joinSquad, getSquadDetail, quitSquad, cancelSquad } from '@/api/squad'
import { useUserStore } from '@/store/user'
import gsap from 'gsap'

const userStore = useUserStore()

const squads = ref([])
const loading = ref(false)
const joiningId = ref(null)
const showCreateDialog = ref(false)
const submitting = ref(false)
const createFormRef = ref(null)
let ws = null
const MAX_RECONNECT_ATTEMPTS = 5
let reconnectAttempts = 0

const showSquadDetail = ref(false)
const loadingDetail = ref(false)
const squadDetail = ref(null)
const currentSquadId = ref(null)
const countdownText = ref('')
let countdownInterval = null

const createForm = reactive({
  title: '',
  level: 2,
  match_date: '',
  time_range: null,
  courtInfo: '',
  costRule: '',
  totalSlots: 4,
})

const createRules = {
  title: [{ required: true, message: '请输入战局名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择水平要求', trigger: 'change' }],
  match_date: [{ required: true, message: '请选择比赛日期', trigger: 'change' }],
  time_range: [{ required: true, message: '请选择比赛时间段', trigger: 'change' }],
  courtInfo: [{ required: true, message: '请选择场地', trigger: 'change' }],
  totalSlots: [{ required: true, message: '请设置总空位数', trigger: 'change' }],
}

function disablePastDates(date) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

function disabledHours() {
  const hours = []
  for (let i = 0; i < 8; i++) hours.push(i)
  for (let i = 22; i < 24; i++) hours.push(i)
  return hours
}

function disabledMinutes(selectedHour) {
  if (selectedHour === 8 || selectedHour === 22) {
    const minutes = []
    for (let i = 1; i < 60; i++) minutes.push(i)
    return minutes
  }
  return []
}

function getLevelLabel(level) {
  const map = { 1: '入门局', 2: '进阶局', 3: '精英局' }
  return map[level] || '未知'
}

function getSquadStatusText(status) {
  const map = { '0': '招募中', '1': '集结完毕', '-1': '已取消' }
  return map[String(status)] || '未知状态'
}

function getSquadStatusClass(status) {
  const map = { '0': 'status-recruiting', '1': 'status-full', '-1': 'status-canceled' }
  return map[String(status)] || ''
}

const isLocked = computed(() => {
  if (!squadDetail.value?.squad) return false
  const matchTime = squadDetail.value.squad.matchTime
  if (!matchTime) return false
  
  const [dateStr, timeRange] = matchTime.split(' ')
  if (!dateStr || !timeRange) return false
  
  const [startTime] = timeRange.split(' - ')
  if (!startTime) return false
  
  const matchDateTime = new Date(`${dateStr} ${startTime}`)
  const now = new Date()
  const timeDiff = matchDateTime - now
  
  return timeDiff < 2 * 60 * 60 * 1000
})

const isHost = computed(() => {
  if (!userStore.isLoggedIn || !squadDetail.value?.squad) return false
  return squadDetail.value.squad.creatorId === userStore.userInfo?.id
})

const isUserMember = computed(() => {
  if (!userStore.isLoggedIn || !squadDetail.value?.members) return false
  return squadDetail.value.members.some(member => member.id === userStore.userInfo?.id)
})

const isFull = computed(() => {
  if (!squadDetail.value?.squad) return false
  return squadDetail.value.squad.joinedSlots >= squadDetail.value.squad.totalSlots
})

async function fetchSquads() {
  loading.value = true
  try {
    const res = await getSquads()
    squads.value = res.data || []
  } catch {
    ElMessage.error('获取战局列表失败')
  } finally {
    loading.value = false
  }
}

async function handleJoin(squad) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再加入战局')
    return
  }
  joiningId.value = squad.id
  try {
    await joinSquad(squad.id)
    ElMessage.success(`成功加入「${squad.title}」`)
    await fetchSquads()
  } catch (e) {
    ElMessage.error(e.message || '加入失败')
  } finally {
    joiningId.value = null
  }
}

async function handleSquadClick(squad) {
  currentSquadId.value = squad.id
  await loadSquadDetail(squad.id)
  showSquadDetail.value = true
}

async function loadSquadDetail(squadId) {
  loadingDetail.value = true
  try {
    const res = await getSquadDetail(squadId)
    squadDetail.value = res.data
    startCountdown()
  } catch (e) {
    ElMessage.error(e.message || '获取战局详情失败')
  } finally {
    loadingDetail.value = false
  }
}

function startCountdown() {
  if (countdownInterval) {
    clearInterval(countdownInterval)
  }

  countdownInterval = setInterval(() => {
    if (!squadDetail.value?.squad) return
    
    const matchTime = squadDetail.value.squad.matchTime
    if (!matchTime) return
    
    const [dateStr, timeRange] = matchTime.split(' ')
    if (!dateStr || !timeRange) return
    
    const [startTime] = timeRange.split(' - ')
    if (!startTime) return
    
    const matchDateTime = new Date(`${dateStr} ${startTime}`)
    const now = new Date()
    const timeDiff = matchDateTime - now
    
    if (timeDiff <= 0) {
      countdownText.value = '已开始'
      clearInterval(countdownInterval)
      return
    }
    
    if (timeDiff < 2 * 60 * 60 * 1000) {
      countdownText.value = '即将锁定'
      return
    }
    
    const hours = Math.floor(timeDiff / (1000 * 60 * 60))
    const minutes = Math.floor((timeDiff % (1000 * 60 * 60)) / (1000 * 60))
    const seconds = Math.floor((timeDiff % (1000 * 60)) / 1000)
    
    countdownText.value = `${hours}时${minutes}分${seconds}秒`
  }, 1000)
}

function stopCountdown() {
  if (countdownInterval) {
    clearInterval(countdownInterval)
    countdownInterval = null
  }
}

async function handleQuitSquad() {
  if (!currentSquadId.value) return
  
  try {
    await ElMessageBox.confirm(
      '确定要退出此战局吗？',
      '撤离确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        customClass: 'cyber-confirm-box'
      }
    )
    
    await quitSquad(currentSquadId.value)
    ElMessage.success('成功退出战局')
    showSquadDetail.value = false
    await fetchSquads()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '退出失败')
    }
  }
}

async function handleDisbandSquad() {
  if (!currentSquadId.value) return
  
  try {
    await ElMessageBox.confirm(
      '确定要解散此战局吗？',
      '解散确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'danger',
        customClass: 'cyber-confirm-box'
      }
    )
    
    await cancelSquad(currentSquadId.value)
    ElMessage.success('成功解散战局')
    showSquadDetail.value = false
    await fetchSquads()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '解散失败')
    }
  }
}

async function handleJoinFromDetail() {
  if (!currentSquadId.value || !squadDetail.value?.squad) return
  
  const squad = squadDetail.value.squad
  await handleJoin(squad)
  await loadSquadDetail(currentSquadId.value)
}

function handleDialogClose(closeFn) {
  const dialogEl = document.querySelector('.cyber-hud-dialog')
  if (dialogEl) {
    dialogEl.classList.add('hud-dialog-closing')
    setTimeout(() => {
      showCreateDialog.value = false
      if (closeFn) closeFn()
    }, 280)
  } else {
    showCreateDialog.value = false
    if (closeFn) closeFn()
  }
}

async function handleCreateSquad() {
  if (!createFormRef.value) return
  await createFormRef.value.validate()

  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再发起战局')
    return
  }

  const startTime = createForm.time_range?.[0] || ''
  const endTime = createForm.time_range?.[1] || ''
  const matchTime = `${createForm.match_date} ${startTime} - ${endTime}`
  const matchStartTime = `${createForm.match_date}T${startTime}:00`

  submitting.value = true
  try {
    await createSquad({
      title: createForm.title,
      level: createForm.level,
      matchTime,
      matchStartTime,
      courtInfo: createForm.courtInfo,
      costRule: createForm.costRule,
      totalSlots: createForm.totalSlots,
    })
    ElMessage.success('战局发起成功')
    showCreateDialog.value = false
    resetCreateForm()
    await fetchSquads()
  } catch (e) {
    ElMessage.error(e.message || '发起失败')
  } finally {
    submitting.value = false
  }
}

function resetCreateForm() {
  createForm.title = ''
  createForm.level = 2
  createForm.match_date = ''
  createForm.time_range = null
  createForm.courtInfo = ''
  createForm.costRule = ''
  createForm.totalSlots = 4
  createFormRef.value?.resetFields()
}

function connectWebSocket() {
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = window.location.host
  const wsUrl = `${protocol}//${host}/ws/matchmaking`

  ws = new WebSocket(wsUrl)

  ws.onopen = () => {
    console.log('[WebSocket] 战局大厅连接已建立')
    reconnectAttempts = 0
  }

  ws.onmessage = (event) => {
    try {
      const data = JSON.parse(event.data)
      if (data.type === 'squad_update') {
        const target = squads.value.find(s => s.id === data.squadId)
        if (target) {
          target.joinedSlots = data.joinedSlots
          target.totalSlots = data.totalSlots
          target.status = data.status
          nextTick(() => {
            triggerSlotGlowAnimation(data.squadId)
          })
        }
      }
    } catch (e) {
      console.error('[WebSocket] 消息解析失败:', e)
    }
  }

  ws.onclose = () => {
    console.log('[WebSocket] 连接断开')

    if (reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
      reconnectAttempts++
      const delay = Math.min(3000 * Math.pow(2, reconnectAttempts - 1), 30000)
      console.log(`[WebSocket] ${delay/1000}秒后尝试第${reconnectAttempts}次重连...`)

      setTimeout(() => {
        if (ws && ws.readyState === WebSocket.CLOSED) {
          connectWebSocket()
        }
      }, delay)
    } else {
      ElMessage.error('连接已断开，请刷新页面重试')
    }
  }

  ws.onerror = (err) => {
    console.error('[WebSocket] 连接错误:', err)
  }
}

function triggerSlotGlowAnimation(squadId) {
  const cardEl = document.querySelector(`.squad-card[data-squad-id="${squadId}"]`)
  if (!cardEl) return

  const filledSlots = cardEl.querySelectorAll('.slot-filled')
  filledSlots.forEach((slot) => {
    gsap.fromTo(slot,
      {
        boxShadow: '0 0 8px rgba(204, 255, 0, 0.3), inset 0 0 4px rgba(204, 255, 0, 0.15)',
        filter: 'brightness(1)'
      },
      {
        boxShadow: '0 0 30px rgba(204, 255, 0, 0.9), 0 0 60px rgba(204, 255, 0, 0.5), inset 0 0 20px rgba(204, 255, 0, 0.6)',
        filter: 'brightness(1.8)',
        duration: 0.15,
        ease: 'power2.out',
        yoyo: true,
        repeat: 3,
        onComplete: () => {
          gsap.to(slot, {
            boxShadow: '0 0 12px rgba(204, 255, 0, 0.4), inset 0 0 8px rgba(204, 255, 0, 0.2)',
            filter: 'brightness(1)',
            duration: 0.6,
            ease: 'power2.inOut'
          })
        }
      }
    )
  })

  gsap.fromTo(cardEl,
    { borderColor: 'rgba(204, 255, 0, 0.25)' },
    {
      borderColor: 'rgba(204, 255, 0, 0.8)',
      duration: 0.2,
      ease: 'power2.out',
      yoyo: true,
      repeat: 2,
      onComplete: () => {
        gsap.to(cardEl, {
          borderColor: 'rgba(255, 255, 255, 0.06)',
          duration: 0.8,
          ease: 'power2.inOut'
        })
      }
    }
  )
}

onMounted(() => {
  fetchSquads()
  connectWebSocket()
})

onBeforeUnmount(() => {
  reconnectAttempts = MAX_RECONNECT_ATTEMPTS
  if (ws) {
    ws.onclose = null
    ws.close()
    ws = null
  }
  stopCountdown()
})

watch(showSquadDetail, (newVal) => {
  if (!newVal) {
    stopCountdown()
    squadDetail.value = null
    currentSquadId.value = null
  }
})
</script>

<style lang="scss" scoped>
$neon-green: #ccff00;
$neon-blue: #00f3ff;
$dark-bg: #0a0a0a;
$dark-surface: #1a1a1a;
$dark-card: #111111;
$text-primary: #ffffff;
$text-secondary: #a0a0a0;
$text-muted: #666666;

.lobby-page {
  position: relative;
  background: $dark-bg;
}

.lobby-orb {
  filter: blur(80px);

  &.orb-a {
    top: -10%;
    left: -5%;
    background: radial-gradient(circle, rgba(204, 255, 0, 0.06) 0%, transparent 70%);
    animation: orb-drift-a 12s ease-in-out infinite;
  }

  &.orb-b {
    bottom: -10%;
    right: -5%;
    background: radial-gradient(circle, rgba(0, 243, 255, 0.04) 0%, transparent 70%);
    animation: orb-drift-b 15s ease-in-out infinite;
  }
}

@keyframes orb-drift-a {
  0%, 100% { transform: translate(0, 0); }
  33% { transform: translate(30px, 20px); }
  66% { transform: translate(-20px, 40px); }
}

@keyframes orb-drift-b {
  0%, 100% { transform: translate(0, 0); }
  33% { transform: translate(-25px, -15px); }
  66% { transform: translate(15px, -30px); }
}

.lobby-title {
  font-family: 'Russo One', 'Inter', sans-serif;

  .title-sub {
    color: $neon-green;
    text-shadow:
      0 0 10px rgba(204, 255, 0, 0.5),
      0 0 20px rgba(204, 255, 0, 0.3),
      0 0 40px rgba(204, 255, 0, 0.15);
    animation: title-glow 3s ease-in-out infinite;
  }
}

@keyframes title-glow {
  0%, 100% {
    text-shadow:
      0 0 10px rgba(204, 255, 0, 0.5),
      0 0 20px rgba(204, 255, 0, 0.3);
  }
  50% {
    text-shadow:
      0 0 15px rgba(204, 255, 0, 0.7),
      0 0 30px rgba(204, 255, 0, 0.5),
      0 0 60px rgba(204, 255, 0, 0.2);
  }
}

.btn-launch {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: $neon-green;
  color: $dark-bg;
  font-family: 'Russo One', 'Inter', sans-serif;
  font-weight: 700;
  font-size: 1.05rem;
  letter-spacing: 0.12em;
  padding: 14px 40px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
  transition: transform 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275), box-shadow 0.3s ease;

  .btn-launch-text {
    position: relative;
    z-index: 2;
  }

  .btn-launch-glow {
    position: absolute;
    inset: -4px;
    border-radius: inherit;
    background: $neon-green;
    filter: blur(16px);
    opacity: 0;
    z-index: 1;
    animation: launch-breathe 2.5s ease-in-out infinite;
  }

  &:hover {
    transform: scale(1.06);
    box-shadow:
      0 0 30px rgba(204, 255, 0, 0.5),
      0 0 60px rgba(204, 255, 0, 0.25),
      0 0 100px rgba(204, 255, 0, 0.1);

    .btn-launch-glow {
      opacity: 0.6;
      animation: launch-breathe-active 1.5s ease-in-out infinite;
    }
  }

  &:active {
    transform: scale(0.98);
  }
}

@keyframes launch-breathe {
  0%, 100% { opacity: 0; transform: scale(0.9); }
  50% { opacity: 0.3; transform: scale(1.05); }
}

@keyframes launch-breathe-active {
  0%, 100% { opacity: 0.4; transform: scale(0.95); }
  50% { opacity: 0.7; transform: scale(1.1); }
}

.loader-ring {
  width: 48px;
  height: 48px;
  border: 3px solid rgba(255, 255, 255, 0.08);
  border-top-color: $neon-green;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;

  .empty-icon {
    width: 64px;
    height: 64px;
    color: $text-muted;
    margin-bottom: 16px;
  }

  .empty-text {
    color: $text-muted;
    font-size: 0.95rem;
  }
}

.squad-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.squad-card {
  position: relative;
  background: rgba(17, 17, 17, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
  padding: 24px;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);

  .card-scanline {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(204, 255, 0, 0.15), transparent);
    animation: scanline 4s linear infinite;
    pointer-events: none;
    z-index: 1;
  }

  &:hover {
    border-color: rgba(204, 255, 0, 0.25);
    transform: translateY(-6px);
    box-shadow:
      0 20px 50px rgba(0, 0, 0, 0.4),
      0 0 30px rgba(204, 255, 0, 0.06);

    .card-border-glow {
      opacity: 1;
    }
  }
}

@keyframes scanline {
  0% { top: -1px; opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { top: 100%; opacity: 0; }
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.card-title {
  font-family: 'Inter', 'Noto Sans SC', sans-serif;
  font-size: 1.15rem;
  font-weight: 700;
  color: $text-primary;
  line-height: 1.4;
  transition: text-shadow 0.3s ease;

  .squad-card:hover & {
    text-shadow: 0 0 8px rgba(204, 255, 0, 0.3);
  }
}

.level-tag {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.06em;
  padding: 4px 10px;
  border-radius: 9999px;
  white-space: nowrap;

  &.level-1 {
    background: rgba(16, 185, 129, 0.15);
    color: #10b981;
    border: 1px solid rgba(16, 185, 129, 0.3);
  }

  &.level-2 {
    background: rgba(204, 255, 0, 0.12);
    color: $neon-green;
    border: 1px solid rgba(204, 255, 0, 0.3);
  }

  &.level-3 {
    background: rgba(255, 51, 102, 0.12);
    color: #ff3366;
    border: 1px solid rgba(255, 51, 102, 0.3);
  }
}

.card-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 20px;
  padding-bottom: 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.85rem;
  color: $text-secondary;
  font-family: 'Inter', sans-serif;

  .info-icon {
    width: 16px;
    height: 16px;
    flex-shrink: 0;
    color: $text-muted;
    transition: color 0.3s ease;

    .squad-card:hover & {
      color: rgba(204, 255, 0, 0.5);
    }
  }
}

.card-slots {
  margin-bottom: 20px;
}

.slots-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.slots-label-text {
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 0.65rem;
  letter-spacing: 0.2em;
  color: $text-muted;
  text-transform: uppercase;
}

.slots-count {
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 0.85rem;
  color: $neon-green;
  text-shadow: 0 0 8px rgba(204, 255, 0, 0.3);
}

.slots-visual {
  display: flex;
  gap: 10px;
  align-items: center;
}

.slot-shape {
  width: 36px;
  height: 28px;
  clip-path: polygon(12% 0%, 100% 0%, 88% 100%, 0% 100%);
  background: transparent;
  border: 1.5px solid rgba(255, 255, 255, 0.12);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;

  &.slot-filled {
    background: $neon-green;
    border-color: $neon-green;
    box-shadow: 0 0 12px rgba(204, 255, 0, 0.4), inset 0 0 8px rgba(204, 255, 0, 0.2);
    animation: slot-pulse 2.5s ease-in-out infinite;
  }
}

@keyframes slot-pulse {
  0%, 100% {
    box-shadow: 0 0 8px rgba(204, 255, 0, 0.3), inset 0 0 4px rgba(204, 255, 0, 0.15);
  }
  50% {
    box-shadow: 0 0 18px rgba(204, 255, 0, 0.5), inset 0 0 10px rgba(204, 255, 0, 0.25);
  }
}

.card-footer {
  display: flex;
  justify-content: flex-end;
}

.btn-join {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  color: $neon-green;
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 0.85rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  padding: 10px 28px;
  border: 1.5px solid rgba(204, 255, 0, 0.4);
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background: $neon-green;
    transform: scaleX(0);
    transform-origin: left;
    transition: transform 0.35s cubic-bezier(0.4, 0, 0.2, 1);
    z-index: 0;
  }

  &:hover:not(:disabled) {
    color: $dark-bg;
    border-color: $neon-green;
    box-shadow: 0 0 20px rgba(204, 255, 0, 0.3);
    transform: translateY(-2px);

    &::before {
      transform: scaleX(1);
    }
  }

  span, & {
    position: relative;
    z-index: 1;
  }

  &-disabled {
    color: $text-muted;
    border-color: rgba(255, 255, 255, 0.08);
    cursor: not-allowed;
    opacity: 0.5;

    &::before {
      display: none;
    }
  }
}

.card-border-glow {
  position: absolute;
  inset: 0;
  border-radius: 12px;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.4s ease;
  box-shadow: inset 0 0 30px rgba(204, 255, 0, 0.03);
}

.hud-form-row {
  display: flex;
  gap: 16px;

  .el-form-item {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .hud-form-row {
    flex-direction: column;
    gap: 0;
  }

  .lobby-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .lobby-title {
    font-size: 2rem;

    .title-sub {
      font-size: 1.2rem;
    }
  }

  .squad-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .squad-card {
    padding: 18px;
  }

  .slot-shape {
    width: 30px;
    height: 22px;
  }

  .btn-launch {
    width: 100%;
    padding: 12px 24px;
    font-size: 0.95rem;
  }
}

.squad-detail-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 8px 0;
}

.status-section {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.03) !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid #333 !important;
  border-radius: 6px;
}

.status-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
  padding: 8px 0;

  &:last-child {
    border-bottom: none;
  }
}

.status-label {
  font-size: 0.75rem;
  color: #666 !important;
  font-family: 'Russo One', 'Inter', sans-serif;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.status-value {
  font-size: 0.9rem;
  color: #ccc !important;
  font-family: 'Inter', 'Noto Sans SC', sans-serif;
}

.status-recruiting {
  color: $neon-green !important;
  text-shadow: 0 0 8px rgba(204, 255, 0, 0.3);
}

.status-full {
  color: #00f3ff !important;
  text-shadow: 0 0 8px rgba(0, 243, 255, 0.3);
}

.status-canceled {
  color: #ff3366 !important;
  text-shadow: 0 0 8px rgba(255, 51, 102, 0.3);
}

.countdown {
  color: $neon-green !important;
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 1rem;
  text-shadow: 0 0 12px rgba(204, 255, 0, 0.5);
  animation: countdown-pulse 2s ease-in-out infinite;
}

@keyframes countdown-pulse {
  0%, 100% {
    text-shadow: 0 0 8px rgba(204, 255, 0, 0.3);
  }
  50% {
    text-shadow: 0 0 16px rgba(204, 255, 0, 0.6);
  }
}

.locked {
  color: #ff3366 !important;
  text-shadow: 0 0 8px rgba(255, 51, 102, 0.3);
}

.roster-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-title {
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 1rem;
  color: #ccc;
  margin: 0;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  position: relative;
  padding-left: 12px;

  &::before {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 3px;
    height: 16px;
    background: $neon-green;
    border-radius: 2px;
    box-shadow: 0 0 6px rgba(204, 255, 0, 0.5);
  }
}

.roster-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  gap: 14px;
}

.member-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 14px 8px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid #2a2a2a;
  border-radius: 6px;
  transition: all 0.3s ease;

  &:hover {
    border-color: rgba(204, 255, 0, 0.25);
    box-shadow: 0 0 12px rgba(204, 255, 0, 0.08);
  }
}

.member-avatar {
  position: relative;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  overflow: hidden;
  border: 1.5px solid rgba(204, 255, 0, 0.3);

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 50%;
    display: block;
  }

  .host-badge {
    position: absolute;
    bottom: -4px;
    left: 50%;
    transform: translateX(-50%);
    background: #111;
    color: #ccff00;
    font-size: 9px;
    font-weight: 700;
    padding: 2px 5px;
    border-radius: 2px;
    border: 1px solid rgba(204, 255, 0, 0.5);
    font-family: 'Russo One', 'Inter', sans-serif;
    letter-spacing: 0.06em;
    white-space: nowrap;
    z-index: 2;
    box-shadow: 0 0 8px rgba(204, 255, 0, 0.4);
  }
}

.member-name {
  font-size: 0.8rem;
  color: #999;
  text-align: center;
  line-height: 1.2;
  word-break: break-all;
}

.actions-section {
  margin-top: 8px;
  padding-top: 20px;
  border-top: 1px solid #222;
  background: transparent;
}

.locked-message {
  text-align: center;
  color: #ff3366;
  font-size: 0.85rem;
  font-family: 'Russo One', 'Inter', sans-serif;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  text-shadow: 0 0 8px rgba(255, 51, 102, 0.3);
  padding: 20px 0;
}

.btn-action {
  width: 100%;
  padding: 12px 24px;
  border-radius: 4px;
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 0.85rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;

  &:active {
    transform: scale(0.98);
  }

  &.btn-join {
    background: #ccff00;
    color: #0a0a0a;
    border: none;

    &:hover {
      box-shadow:
        0 0 24px rgba(204, 255, 0, 0.5),
        0 0 48px rgba(204, 255, 0, 0.2),
        0 6px 20px rgba(0, 0, 0, 0.4);
      transform: translateY(-2px);
    }

    &:active {
      transform: translateY(0);
    }
  }

  &.btn-disband,
  &.btn-abort {
    background: transparent;
    color: #ff3366;
    border: 1.5px solid rgba(255, 51, 102, 0.4);

    &:hover {
      color: #ff3366;
      border-color: #ff3366;
      background: rgba(255, 51, 102, 0.06);
      box-shadow:
        0 0 16px rgba(255, 51, 102, 0.2),
        inset 0 0 16px rgba(255, 51, 102, 0.04);
      text-shadow: 0 0 8px rgba(255, 51, 102, 0.4);
      transform: translateY(-2px);
    }
  }
}

.empty-detail {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 300px;
  color: #555;
  font-size: 0.9rem;
}

.drawer-header {
  display: flex;
  align-items: baseline;
  gap: 12px;
  width: 100%;
}

.drawer-title {
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 1rem !important;
  font-weight: 700 !important;
  color: #ccff00 !important;
  margin: 0 !important;
  letter-spacing: 0.15em !important;
  text-transform: uppercase !important;
  text-shadow: 0 0 12px rgba(204, 255, 0, 0.4) !important;
}

.drawer-subtitle {
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 0.65rem;
  letter-spacing: 0.25em;
  color: #ccff00 !important;
  text-shadow:
    0 0 8px rgba(204, 255, 0, 0.4),
    0 0 20px rgba(204, 255, 0, 0.15) !important;
}
</style>

<style>
.cyber-hud-dialog {
  --el-dialog-bg-color: transparent;
  background: rgba(18, 18, 18, 0.92) !important;
  backdrop-filter: blur(24px) saturate(1.2) !important;
  -webkit-backdrop-filter: blur(24px) saturate(1.2) !important;
  border: 1px solid #333 !important;
  border-radius: 4px !important;
  box-shadow:
    0 0 80px rgba(0, 0, 0, 0.8),
    0 0 40px rgba(204, 255, 0, 0.03),
    inset 0 1px 0 rgba(255, 255, 255, 0.04) !important;
  overflow: hidden;
  transition: opacity 0.28s cubic-bezier(0.4, 0, 0.2, 1), transform 0.28s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

.cyber-hud-dialog.hud-dialog-closing {
  opacity: 0 !important;
  transform: scale(0.94) translateY(12px) !important;
  transition: opacity 0.28s cubic-bezier(0.4, 0, 0.2, 1), transform 0.28s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

.cyber-hud-dialog .el-dialog__header {
  background: rgba(10, 10, 10, 0.6) !important;
  border-bottom: 1px solid #2a2a2a !important;
  padding: 0 !important;
  margin-right: 0 !important;
}

.cyber-hud-dialog .el-dialog__body {
  padding: 28px 28px 20px !important;
  background: transparent !important;
}

.cyber-hud-dialog .el-dialog__footer {
  border-top: 1px solid #2a2a2a !important;
  padding: 0 !important;
  background: rgba(10, 10, 10, 0.4) !important;
}

.hud-dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 28px 14px;
}

.hud-header-left {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.hud-title {
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 1.25rem;
  font-weight: 700;
  color: #ffffff;
  margin: 0;
  letter-spacing: 0.04em;
  text-shadow: 0 0 12px rgba(204, 255, 0, 0.15);
}

.hud-subtitle {
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 0.65rem;
  letter-spacing: 0.25em;
  color: #ccff00;
  text-shadow:
    0 0 8px rgba(204, 255, 0, 0.4),
    0 0 20px rgba(204, 255, 0, 0.15);
}

.hud-close-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: transparent;
  border: 1px solid #333;
  border-radius: 4px;
  color: #666;
  cursor: pointer;
  transition: all 0.25s ease;

  &:hover {
    border-color: #ccff00;
    color: #ccff00;
    box-shadow: 0 0 12px rgba(204, 255, 0, 0.2);
  }
}

.hud-header-deco {
  position: relative;
  height: 0;
  overflow: visible;
}

.corner-dot {
  position: absolute;
  width: 5px;
  height: 5px;
  background: #ccff00;
  border-radius: 50%;
  box-shadow: 0 0 6px rgba(204, 255, 0, 0.6), 0 0 12px rgba(204, 255, 0, 0.3);
  animation: corner-pulse 2.5s ease-in-out infinite;
}

.corner-dot-tl {
  top: -24px;
  left: 28px;
}

.corner-dot-tr {
  top: -24px;
  right: 28px;
}

.corner-dot-bl {
  bottom: 18px;
  left: 28px;
}

.corner-dot-br {
  bottom: 18px;
  right: 28px;
}

@keyframes corner-pulse {
  0%, 100% {
    box-shadow: 0 0 4px rgba(204, 255, 0, 0.4), 0 0 8px rgba(204, 255, 0, 0.2);
    opacity: 0.7;
  }
  50% {
    box-shadow: 0 0 8px rgba(204, 255, 0, 0.8), 0 0 20px rgba(204, 255, 0, 0.4);
    opacity: 1;
  }
}

.hud-dialog-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 14px;
  padding: 16px 28px 20px;
  position: relative;
}

.hud-btn-primary {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #ccff00;
  color: #0a0a0a;
  font-family: 'Russo One', 'Inter', sans-serif;
  font-weight: 700;
  font-size: 0.9rem;
  letter-spacing: 0.08em;
  padding: 11px 36px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);

  &::after {
    content: '';
    position: absolute;
    inset: -6px;
    border-radius: inherit;
    background: #ccff00;
    filter: blur(14px);
    opacity: 0;
    z-index: -1;
    transition: opacity 0.3s ease;
  }

  &:hover:not(:disabled) {
    transform: translateY(-3px);
    box-shadow:
      0 0 24px rgba(204, 255, 0, 0.5),
      0 0 48px rgba(204, 255, 0, 0.2),
      0 8px 24px rgba(0, 0, 0, 0.4);

    &::after {
      opacity: 0.5;
    }
  }

  &:active:not(:disabled) {
    transform: translateY(-1px);
  }

  &:disabled {
    opacity: 0.4;
    cursor: not-allowed;
    filter: grayscale(0.3);
  }
}

.hud-btn-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  color: #ccff00;
  font-family: 'Russo One', 'Inter', sans-serif;
  font-weight: 700;
  font-size: 0.9rem;
  letter-spacing: 0.08em;
  padding: 10px 28px;
  border: 1.5px solid rgba(204, 255, 0, 0.35);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

  &:hover {
    border-color: #ccff00;
    color: #ccff00;
    box-shadow:
      0 0 16px rgba(204, 255, 0, 0.2),
      inset 0 0 16px rgba(204, 255, 0, 0.05);
    text-shadow: 0 0 10px rgba(204, 255, 0, 0.5);
    background: rgba(204, 255, 0, 0.04);
  }

  &:active {
    transform: scale(0.97);
  }
}

.cyber-hud-dialog .el-form-item__label {
  color: #999 !important;
  font-family: 'Inter', 'Noto Sans SC', sans-serif;
  font-weight: 600;
  font-size: 0.8rem;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  padding-bottom: 4px !important;
}

.cyber-hud-dialog .el-form-item {
  margin-bottom: 20px !important;
}

.cyber-hud-dialog .el-form-item__error {
  color: #ff3366 !important;
  font-size: 0.75rem;
  padding-top: 4px;
}

.cyber-hud-dialog .el-input__wrapper,
.cyber-hud-dialog .el-date-editor .el-input__wrapper,
.cyber-hud-dialog .el-select .el-input__wrapper {
  background: #111 !important;
  border: none !important;
  border-bottom: 1.5px solid #444 !important;
  border-radius: 0 !important;
  box-shadow: none !important;
  padding: 8px 4px !important;
  transition: border-color 0.25s ease, box-shadow 0.25s ease !important;
}

.cyber-hud-dialog .el-input__wrapper:hover,
.cyber-hud-dialog .el-date-editor .el-input__wrapper:hover,
.cyber-hud-dialog .el-select .el-input__wrapper:hover {
  border-bottom-color: #666 !important;
}

.cyber-hud-dialog .el-input__wrapper.is-focus,
.cyber-hud-dialog .el-date-editor .el-input__wrapper.is-focus,
.cyber-hud-dialog .el-select .el-input__wrapper.is-focus {
  border-bottom-color: #ccff00 !important;
  box-shadow: 0 2px 12px rgba(204, 255, 0, 0.15), 0 1px 0 rgba(204, 255, 0, 0.3) !important;
  animation: input-focus-glow 1.8s ease-in-out infinite;
}

@keyframes input-focus-glow {
  0%, 100% {
    box-shadow: 0 2px 8px rgba(204, 255, 0, 0.1), 0 1px 0 rgba(204, 255, 0, 0.25);
  }
  50% {
    box-shadow: 0 2px 16px rgba(204, 255, 0, 0.2), 0 1px 0 rgba(204, 255, 0, 0.4);
  }
}

.cyber-hud-dialog .el-input__inner {
  color: #e0e0e0 !important;
  font-family: 'Inter', 'Noto Sans SC', sans-serif;
  font-size: 0.9rem;
}

.cyber-hud-dialog .el-input__inner::placeholder {
  color: #444 !important;
}

.cyber-hud-dialog .el-input__prefix .el-icon,
.cyber-hud-dialog .el-input__suffix .el-icon {
  color: #555 !important;
  transition: color 0.25s ease;
}

.cyber-hud-dialog .el-input__wrapper.is-focus .el-input__prefix .el-icon,
.cyber-hud-dialog .el-input__wrapper.is-focus .el-input__suffix .el-icon {
  color: #ccff00 !important;
}

.cyber-hud-dialog .el-input-number__decrease,
.cyber-hud-dialog .el-input-number__increase {
  background: #111 !important;
  border: none !important;
  border-bottom: 1.5px solid #444 !important;
  border-radius: 0 !important;
  color: #888 !important;
  transition: color 0.25s ease, border-color 0.25s ease;
}

.cyber-hud-dialog .el-input-number__decrease:hover,
.cyber-hud-dialog .el-input-number__increase:hover {
  color: #ccff00 !important;
  border-bottom-color: #ccff00 !important;
}

.cyber-hud-dialog .el-input-number .el-input__wrapper {
  border-bottom: 1.5px solid #444 !important;
}

.cyber-hud-dialog .el-select__caret {
  color: #555 !important;
}

.cyber-hud-dialog .el-range-separator {
  color: #555 !important;
}

.cyber-hud-dialog .el-range-input {
  color: #e0e0e0 !important;
  background: transparent !important;
}

.cyber-hud-dialog .el-range-input::placeholder {
  color: #444 !important;
}

.cyber-hud-dialog .el-select__placeholder {
  color: #444 !important;
}

.cyber-hud-dialog .el-select__placeholder.is-transparent {
  color: #444 !important;
}

.cyber-hud-dialog .el-select__selected-item span {
  color: #e0e0e0 !important;
}

.cyber-hud-dialog .el-date-editor .el-range-separator {
  color: #555 !important;
}

.cyber-hud-dialog .el-date-editor .el-range__icon {
  color: #555 !important;
}

.cyber-picker-panel {
  background: rgba(18, 18, 18, 0.98) !important;
  backdrop-filter: blur(20px) !important;
  -webkit-backdrop-filter: blur(20px) !important;
  border: 1px solid #333 !important;
  border-radius: 4px !important;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.8), 0 0 20px rgba(204, 255, 0, 0.04) !important;

  .el-picker-panel {
    background: transparent !important;
    color: #e0e0e0 !important;
  }

  .el-date-picker__header,
  .el-date-picker__header-label,
  .el-picker-panel__icon-btn,
  .el-time-panel__header,
  .el-time-panel__content {
    color: #e0e0e0 !important;
  }

  .el-picker-panel__icon-btn:hover {
    color: #ccff00 !important;
  }

  .el-date-table th {
    color: #666 !important;
    border-bottom: 1px solid #2a2a2a !important;
    font-size: 0.7rem;
    letter-spacing: 0.1em;
    text-transform: uppercase;
  }

  .el-date-table td {
    color: #aaa !important;
  }

  .el-date-table td.next-month,
  .el-date-table td.prev-month {
    color: #3a3a3a !important;
  }

  .el-date-table td.today .el-date-table-cell__text {
    color: #ccff00 !important;
    font-weight: 700;
  }

  .el-date-table td.available:hover .el-date-table-cell__text {
    background: #1a1a1a !important;
    color: #ccff00 !important;
  }

  .el-date-table td.current:not(.disabled) .el-date-table-cell__text {
    background: #ccff00 !important;
    color: #0a0a0a !important;
    font-weight: 700;
    box-shadow: 0 0 8px rgba(204, 255, 0, 0.4);
  }

  .el-date-table td.disabled .el-date-table-cell__text {
    color: #333 !important;
    cursor: not-allowed;
  }

  .el-time-spinner__item {
    color: #aaa !important;
  }

  .el-time-spinner__item:hover:not(.is-disabled):not(.is-active) {
    background: #1a1a1a !important;
    color: #ccff00 !important;
  }

  .el-time-spinner__item.is-active:not(.is-disabled) {
    color: #ccff00 !important;
    font-weight: 700;
  }

  .el-time-spinner__item.is-disabled {
    color: #333 !important;
    cursor: not-allowed;
  }

  .el-time-panel__footer {
    border-top: 1px solid #2a2a2a !important;
  }

  .el-time-panel__btn {
    color: #666 !important;
  }

  .el-time-panel__btn.confirm {
    color: #ccff00 !important;
    font-weight: 700;
  }

  .el-picker-panel__sidebar {
    background: transparent !important;
  }

  .el-picker-panel__shortcut {
    color: #666 !important;
  }

  .el-picker-panel__shortcut:hover {
    color: #ccff00 !important;
  }

  .el-date-editor__range-separator {
    color: #555 !important;
  }

  .el-picker-panel__body-wrapper {
    background: transparent !important;
  }

  .el-picker-panel__body {
    background: transparent !important;
  }

  .el-month-table td .cell,
  .el-year-table td .cell {
    color: #aaa !important;
  }

  .el-month-table td .cell:hover,
  .el-year-table td .cell:hover {
    background: #1a1a1a !important;
    color: #ccff00 !important;
  }

  .el-month-table td.current:not(.disabled) .cell,
  .el-year-table td.current:not(.disabled) .cell {
    color: #ccff00 !important;
    font-weight: 700;
  }

  .el-popper__arrow::before {
    background: rgba(18, 18, 18, 0.98) !important;
    border: 1px solid #333 !important;
  }
}

.cyber-select-dropdown {
  background: rgba(18, 18, 18, 0.98) !important;
  backdrop-filter: blur(20px) !important;
  -webkit-backdrop-filter: blur(20px) !important;
  border: 1px solid #333 !important;
  border-radius: 4px !important;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.8), 0 0 20px rgba(204, 255, 0, 0.04) !important;

  .el-select-dropdown__item {
    color: #aaa !important;
    font-family: 'Inter', 'Noto Sans SC', sans-serif;
    transition: all 0.2s ease;
  }

  .el-select-dropdown__item:hover,
  .el-select-dropdown__item.hover {
    background: #1a1a1a !important;
    color: #ccff00 !important;
  }

  .el-select-dropdown__item.is-selected {
    color: #ccff00 !important;
    font-weight: 700;
  }

  .el-select-dropdown__item.is-disabled {
    color: #333 !important;
    cursor: not-allowed;
  }

  .el-popper__arrow::before {
    background: rgba(18, 18, 18, 0.98) !important;
    border: 1px solid #333 !important;
  }
}

/* Nuclear override: force ALL elements inside the drawer to transparent first, then set explicit dark backgrounds */
.cyber-hud-drawer,
.cyber-hud-drawer .el-drawer__wrapper,
.cyber-hud-drawer .el-drawer,
.cyber-hud-drawer .el-drawer__body,
.cyber-hud-drawer .el-drawer__header {
  background: #1a1a1a !important;
}

.cyber-hud-drawer {
  --el-drawer-bg-color: #1a1a1a !important;
  background: #1a1a1a !important;
  color: #ccc !important;
  backdrop-filter: blur(24px) saturate(1.2) !important;
  -webkit-backdrop-filter: blur(24px) saturate(1.2) !important;
  border-left: 1px solid #333 !important;
  box-shadow:
    -20px 0 60px rgba(0, 0, 0, 0.8),
    0 0 30px rgba(204, 255, 0, 0.03) !important;
}

/* Force ALL nested elements inside the drawer to inherit dark background */
.cyber-hud-drawer * {
  background-color: transparent !important;
}

/* Reset backgrounds on specific elements that had white backgrounds */
.cyber-hud-drawer [class*="el-"] {
  background: transparent !important;
}

/* Force ALL nested divs, sections, spans to transparent */
.cyber-hud-drawer div,
.cyber-hud-drawer section,
.cyber-hud-drawer article,
.cyber-hud-drawer main,
.cyber-hud-drawer aside,
.cyber-hud-drawer span,
.cyber-hud-drawer p {
  background-color: transparent !important;
}

/* Re-apply dark backgrounds to specific structural elements */
.cyber-hud-drawer .el-drawer {
  background: #1a1a1a !important;
  color: #ccc !important;
}

.cyber-hud-drawer .el-drawer__wrapper {
  background: #1a1a1a !important;
}

.cyber-hud-drawer .el-drawer__header {
  background: #1a1a1a !important;
  border-bottom: 1px solid #2a2a2a !important;
  padding: 20px 24px !important;
  margin-bottom: 0 !important;
}

.cyber-hud-drawer .el-drawer__body {
  padding: 20px 24px !important;
  background: #1a1a1a !important;
  color: #ccc !important;
}

.cyber-hud-drawer .squad-detail-content {
  background: #1a1a1a !important;
}

.cyber-hud-drawer .status-section {
  background: rgba(255, 255, 255, 0.03) !important;
  backdrop-filter: blur(10px) !important;
  -webkit-backdrop-filter: blur(10px) !important;
  border: 1px solid #333 !important;
  border-radius: 6px !important;
  padding: 16px !important;
  color: #ccc !important;
}

.cyber-hud-drawer .roster-section {
  background: #1a1a1a !important;
  color: #ccc !important;
}

.cyber-hud-drawer .actions-section {
  margin-top: 24px !important;
  padding-top: 20px !important;
  border-top: 1px solid #222 !important;
  background: #1a1a1a !important;
}

.cyber-hud-drawer .member-card {
  background: rgba(255, 255, 255, 0.02) !important;
  border: 1px solid #2a2a2a !important;
  border-radius: 6px !important;
  color: #ccc !important;
  transition: all 0.3s ease;

  &:hover {
    border-color: rgba(204, 255, 0, 0.25) !important;
    box-shadow: 0 0 12px rgba(204, 255, 0, 0.08) !important;
  }
}

/* Target the drawer header title */
.cyber-hud-drawer .el-drawer__header .el-drawer__title {
  color: #ccff00 !important;
  text-shadow: 0 0 12px rgba(204, 255, 0, 0.4) !important;
  font-family: 'Russo One', 'Inter', sans-serif !important;
  font-weight: 700 !important;
  letter-spacing: 0.15em !important;
  text-transform: uppercase !important;
  font-size: 1rem !important;
}

/* Target the close button */
.cyber-hud-drawer .el-drawer__close-btn {
  color: #888 !important;
  transition: color 0.25s ease, text-shadow 0.25s ease;
  width: 32px !important;
  height: 32px !important;

  &:hover {
    color: #ccff00 !important;
    text-shadow: 0 0 12px rgba(204, 255, 0, 0.6) !important;
  }
}

.cyber-hud-drawer .el-drawer__close-btn .el-icon {
  color: inherit !important;
}

.cyber-hud-drawer .status-section * {
  color: inherit;
}

.cyber-hud-drawer .status-row {
  border-bottom: 1px solid rgba(255, 255, 255, 0.04) !important;
  padding: 8px 0 !important;
  color: #ccc !important;
}

.cyber-hud-drawer .status-row:last-child {
  border-bottom: none !important;
}

.cyber-hud-drawer .status-label {
  color: #666 !important;
}

.cyber-hud-drawer .status-value {
  color: #ccc !important;
}

.cyber-hud-drawer .roster-section {
  margin-top: 20px;
}

.cyber-hud-drawer .section-title {
  color: #ccc !important;
}

.cyber-hud-drawer .level-tag {
  font-size: 0.8rem !important;
  padding: 3px 12px !important;
}

.cyber-hud-drawer .level-tag.level-1 {
  background: rgba(16, 185, 129, 0.15) !important;
  color: #10b981 !important;
  border: 1px solid rgba(16, 185, 129, 0.3) !important;
}

.cyber-hud-drawer .level-tag.level-2 {
  background: rgba(204, 255, 0, 0.12) !important;
  color: #ccff00 !important;
  border: 1px solid rgba(204, 255, 0, 0.3) !important;
}

.cyber-hud-drawer .level-tag.level-3 {
  background: rgba(255, 51, 102, 0.12) !important;
  color: #ff3366 !important;
  border: 1px solid rgba(255, 51, 102, 0.3) !important;
}

.cyber-hud-drawer .roster-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  gap: 14px;
}

.cyber-hud-drawer .roster-grid * {
  color: inherit;
}

.cyber-hud-drawer .member-card * {
  color: inherit;
}

.cyber-hud-drawer .member-avatar {
  border: 1.5px solid rgba(204, 255, 0, 0.3) !important;
  background: #1a1a1a !important;
  overflow: hidden !important;
  border-radius: 50% !important;
  width: 48px !important;
  height: 48px !important;
  position: relative !important;
}

.cyber-hud-drawer .member-avatar img {
  width: 100% !important;
  height: 100% !important;
  object-fit: cover !important;
  border-radius: 50% !important;
  display: block !important;
}

.cyber-hud-drawer .member-name {
  color: #999 !important;
  font-size: 0.8rem !important;
  text-align: center !important;
  line-height: 1.2 !important;
  word-break: break-all !important;
  margin-top: 4px !important;
}

.cyber-hud-drawer .host-badge {
  background: #111 !important;
  color: #ccff00 !important;
  border: 1px solid rgba(204, 255, 0, 0.5) !important;
  box-shadow: 0 0 8px rgba(204, 255, 0, 0.4) !important;
  font-size: 9px !important;
  font-weight: 700 !important;
  padding: 2px 5px !important;
  border-radius: 2px !important;
  font-family: 'Russo One', 'Inter', sans-serif !important;
  letter-spacing: 0.06em !important;
  white-space: nowrap !important;
  z-index: 2 !important;
  position: absolute !important;
  bottom: -4px !important;
  left: 50% !important;
  transform: translateX(-50%) !important;
}

.cyber-hud-drawer .btn-action {
  color: #ccc !important;
}

.cyber-hud-drawer .btn-action.btn-join {
  background: #ccff00 !important;
  color: #0a0a0a !important;
  border: none !important;

  &:hover {
    box-shadow:
      0 0 24px rgba(204, 255, 0, 0.5),
      0 0 48px rgba(204, 255, 0, 0.2),
      0 6px 20px rgba(0, 0, 0, 0.4) !important;
    transform: translateY(-2px) !important;
  }

  &:active {
    transform: translateY(0) !important;
  }
}

.cyber-hud-drawer .btn-action.btn-disband,
.cyber-hud-drawer .btn-action.btn-abort {
  background: transparent !important;
  color: #ff3366 !important;
  border: 1.5px solid rgba(255, 51, 102, 0.4) !important;

  &:hover {
    color: #ff3366 !important;
    border-color: #ff3366 !important;
    background: rgba(255, 51, 102, 0.06) !important;
    box-shadow:
      0 0 16px rgba(255, 51, 102, 0.2),
      inset 0 0 16px rgba(255, 51, 102, 0.04) !important;
    text-shadow: 0 0 8px rgba(255, 51, 102, 0.4) !important;
    transform: translateY(-2px) !important;
  }
}

.cyber-hud-drawer .actions-section * {
  color: #ccc;
}

.cyber-hud-drawer .locked-message {
  background: rgba(255, 51, 102, 0.05) !important;
  border: 1px solid rgba(255, 51, 102, 0.2) !important;
  border-radius: 6px !important;
  padding: 16px !important;
  color: #ff3366 !important;
}

.cyber-hud-drawer .locked-warning {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  padding: 10px 14px;
  background: rgba(255, 51, 102, 0.08) !important;
  border: 1px solid rgba(255, 51, 102, 0.25) !important;
  border-radius: 6px !important;
  color: #ff3366 !important;
  font-size: 0.8rem;
  font-family: 'Inter', 'Noto Sans SC', sans-serif;
}

.cyber-hud-drawer .locked-warning .warning-icon {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
  color: #ff3366;
}

.cyber-hud-drawer .empty-detail {
  color: #555 !important;
}

.cyber-hud-drawer .el-divider {
  background: #222 !important;
}

.cyber-hud-drawer .el-space {
  background: transparent !important;
}

.cyber-hud-drawer .el-overlay {
  background: transparent !important;
}

/* ========================================
   ABSOLUTE NUCLEAR OVERRIDE
   Force dark background on EVERYTHING in the drawer
   Must be at the END to win CSS cascade
   ======================================== */

/* 1. Force ALL possible Element Plus drawer elements to dark */
body .cyber-hud-drawer.el-drawer,
body .cyber-hud-drawer .el-drawer,
body .cyber-hud-drawer .el-drawer__wrapper,
body .cyber-hud-drawer .el-drawer__body,
body .cyber-hud-drawer .el-drawer__header {
  background-color: #1a1a1a !important;
  background: #1a1a1a !important;
}

/* 2. Force ALL direct children to transparent */
body .cyber-hud-drawer > * {
  background-color: transparent !important;
}

/* 3. Force ALL nested divs that might be white to dark */
body .cyber-hud-drawer .el-drawer__body > *,
body .cyber-hud-drawer .el-drawer__body > * > *,
body .cyber-hud-drawer .el-drawer__body > * > * > *,
body .cyber-hud-drawer .el-drawer__body > * > * > * > * {
  background-color: transparent !important;
}

/* 4. Re-apply dark backgrounds to key structural elements */
body .cyber-hud-drawer .el-drawer__body {
  background: #1a1a1a !important;
}

body .cyber-hud-drawer .squad-detail-content {
  background: #1a1a1a !important;
}

/* 5. Force status-section to have its semi-transparent bg */
body .cyber-hud-drawer .status-section {
  background: rgba(255, 255, 255, 0.03) !important;
}

/* 6. Force member-cards to have their bg */
body .cyber-hud-drawer .member-card {
  background: rgba(255, 255, 255, 0.02) !important;
}

/* 7. Force actions-section bg */
body .cyber-hud-drawer .actions-section {
  background: #1a1a1a !important;
}

/* 8. Force roster-section bg */
body .cyber-hud-drawer .roster-section {
  background: #1a1a1a !important;
}

/* 9. Force the overlay to be transparent */
body .cyber-hud-drawer + .el-overlay,
body .el-overlay {
  background: transparent !important;
}

/* 10. Force drawer wrapper which sits inside overlay */
body .el-drawer__wrapper {
  background: #1a1a1a !important;
}

/* 11. Force ALL el-drawer elements anywhere */
.el-drawer {
  background: #1a1a1a !important;
}

/* 12. Direct body level drawer styles */
body .el-drawer.cyber-hud-drawer {
  background: #1a1a1a !important;
}

.cyber-confirm-box {
  background: rgba(20, 20, 20, 0.95) !important;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(204, 255, 0, 0.12) !important;
  border-radius: 4px !important;
  box-shadow: 0 0 60px rgba(0, 0, 0, 0.6), 0 0 30px rgba(204, 255, 0, 0.05) !important;
}

.cyber-confirm-box .el-message-box__header {
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  padding: 20px 24px 16px;
}

.cyber-confirm-box .el-message-box__title {
  color: #ffffff !important;
  font-family: 'Russo One', 'Inter', sans-serif;
  font-size: 1.1rem;
  font-weight: 700;
}

.cyber-confirm-box .el-message-box__content {
  color: #e0e0e0 !important;
  padding: 24px;
  font-family: 'Inter', 'Noto Sans SC', sans-serif;
}

.cyber-confirm-box .el-message-box__footer {
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  padding: 16px 24px 20px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cyber-confirm-box .el-button--primary {
  background: #ccff00 !important;
  border-color: #ccff00 !important;
  color: #0a0a0a !important;
  font-weight: 700 !important;
  border-radius: 4px !important;
  padding: 8px 20px !important;

  &:hover {
    background: #b3e600 !important;
    border-color: #b3e600 !important;
    box-shadow: 0 0 20px rgba(204, 255, 0, 0.4) !important;
  }
}

.cyber-confirm-box .el-button--default {
  background: transparent !important;
  border-color: rgba(204, 255, 0, 0.35) !important;
  color: #ccff00 !important;
  border-radius: 4px !important;
  padding: 8px 20px !important;

  &:hover {
    border-color: #ccff00 !important;
    color: #ccff00 !important;
    box-shadow: 0 0 12px rgba(204, 255, 0, 0.2) !important;
  }
}
</style>
