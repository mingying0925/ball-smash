import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createTestingPinia } from '@pinia/testing'
import { nextTick } from 'vue'
import MatchmakingLobby from '@/views/MatchmakingLobby.vue'
import * as squadApi from '@/api/squad'

vi.mock('@/api/squad', () => ({
  getSquads: vi.fn(),
  createSquad: vi.fn(),
  joinSquad: vi.fn(),
  getSquadDetail: vi.fn(),
  quitSquad: vi.fn(),
  cancelSquad: vi.fn()
}))

vi.mock('gsap', () => ({
  default: {
    fromTo: vi.fn(),
    to: vi.fn(),
    timeline: vi.fn(() => ({
      fromTo: vi.fn(),
      to: vi.fn()
    }))
  }
}))

function createMockSquad(overrides = {}) {
  return {
    id: 1,
    title: '测试战局',
    level: 1,
    matchTime: '2099-12-31 10:00 - 12:00',
    courtInfo: '1号场地',
    costRule: '场地费AA',
    totalSlots: 6,
    joinedSlots: 4,
    status: 0,
    creatorId: 100,
    ...overrides
  }
}

function createMockDetail(overrides = {}) {
  return {
    data: {
      squad: {
        id: 1,
        title: '测试战局',
        level: 1,
        matchTime: '2099-12-31 10:00 - 12:00',
        courtInfo: '1号场地',
        costRule: '场地费AA',
        totalSlots: 6,
        joinedSlots: 4,
        status: 0,
        creatorId: 100,
        ...overrides.squad
      },
      members: [
        { id: 100, username: '队长', avatar: '', isHost: true },
        { id: 101, username: '队员1', avatar: '', isHost: false },
        { id: 102, username: '队员2', avatar: '', isHost: false },
        { id: 103, username: '队员3', avatar: '', isHost: false },
        ...(overrides.members || [])
      ]
    }
  }
}

function mountComponent() {
  const pinia = createTestingPinia({
    stubActions: false,
    initialState: {
      user: {
        userInfo: { id: 200, username: 'testuser', memberLevel: 1 },
        token: 'test-token'
      }
    }
  })

  return mount(MatchmakingLobby, {
    global: {
      plugins: [pinia],
      stubs: {
        'el-dialog': {
          template: '<div v-if="modelValue" class="el-dialog-stub" data-testid="create-dialog"><slot /><slot name="header" :close="() => {}" /><slot name="footer" /></div>',
          props: ['modelValue', 'title', 'width', 'closeOnClickModal', 'customClass', 'showClose', 'destroyOnClose']
        },
        'el-drawer': {
          template: '<div v-if="modelValue" class="el-drawer-stub" data-testid="squad-drawer"><slot /><slot name="header" /></div>',
          props: ['modelValue', 'title', 'size', 'closeOnClickModal', 'direction', 'customClass']
        },
        'el-form': {
          template: '<form class="el-form-stub"><slot /></form>',
          props: ['model', 'rules', 'labelPosition'],
          methods: {
            validate(cb) { if (cb) cb(true); return Promise.resolve(true) },
            resetFields() {}
          }
        },
        'el-form-item': {
          template: '<div class="el-form-item-stub" :data-prop="prop"><slot /></div>',
          props: ['label', 'prop']
        },
        'el-input': {
          template: '<input class="el-input-stub" :value="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)" />',
          props: ['modelValue', 'placeholder', 'maxlength'],
          emits: ['update:modelValue']
        },
        'el-select': {
          template: '<select class="el-select-stub" :value="modelValue" @change="$emit(\'update:modelValue\', $event)"><slot /></select>',
          props: ['modelValue', 'placeholder', 'popperClass'],
          emits: ['update:modelValue']
        },
        'el-option': {
          template: '<option class="el-option-stub" :value="value">{{ label }}</option>',
          props: ['value', 'label']
        },
        'el-input-number': {
          template: '<input class="el-input-number-stub" type="number" :value="modelValue" />',
          props: ['modelValue', 'min', 'max', 'step'],
          emits: ['update:modelValue']
        },
        'el-date-picker': {
          template: '<input class="el-date-picker-stub" :value="modelValue" />',
          props: ['modelValue', 'type', 'placeholder', 'format', 'valueFormat', 'disabledDate', 'popperClass'],
          emits: ['update:modelValue']
        },
        'el-time-picker': {
          template: '<input class="el-time-picker-stub" :value="modelValue" />',
          props: ['modelValue', 'isRange', 'rangeSeparator', 'startPlaceholder', 'endPlaceholder', 'format', 'valueFormat', 'disabledHours', 'disabledMinutes', 'popperClass'],
          emits: ['update:modelValue']
        }
      }
    }
  })
}

describe('MatchmakingLobby.vue', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    squadApi.getSquads.mockResolvedValue({ data: [] })
  })

  describe('任务2.1: 能量槽渲染验证 (Slot Rendering)', () => {
    it('total_slots=6, joined_slots=4 时，应渲染6个slot-shape，其中4个为slot-filled', async () => {
      const mockSquad = createMockSquad({ totalSlots: 6, joinedSlots: 4 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const allSlots = wrapper.findAll('.slot-shape')
      expect(allSlots.length).toBe(6)

      const filledSlots = wrapper.findAll('.slot-filled')
      expect(filledSlots.length).toBe(4)

      const emptySlots = wrapper.findAll('.slot-shape:not(.slot-filled)')
      expect(emptySlots.length).toBe(2)
    })

    it('total_slots=4, joined_slots=0 时，所有格子应为空', async () => {
      const mockSquad = createMockSquad({ totalSlots: 4, joinedSlots: 0, status: 0, creatorId: null })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const allSlots = wrapper.findAll('.slot-shape')
      expect(allSlots.length).toBe(4)

      const filledSlots = wrapper.findAll('.slot-filled')
      expect(filledSlots.length).toBe(0)
    })

    it('total_slots=2, joined_slots=2 时，所有格子应填满', async () => {
      const mockSquad = createMockSquad({ totalSlots: 2, joinedSlots: 2, status: 1 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const allSlots = wrapper.findAll('.slot-shape')
      expect(allSlots.length).toBe(2)

      const filledSlots = wrapper.findAll('.slot-filled')
      expect(filledSlots.length).toBe(2)
    })

    it('slots-count 文本应显示 joinedSlots/totalSlots', async () => {
      const mockSquad = createMockSquad({ totalSlots: 6, joinedSlots: 4 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      expect(wrapper.find('.slots-count').text()).toBe('4/6')
    })
  })

  describe('任务2.2: 满员拦截验证 (Full Squad Logic)', () => {
    it('status=1(满员)时，按钮应显示"集结完毕"且包含disabled属性', async () => {
      const mockSquad = createMockSquad({ status: 1, joinedSlots: 6, totalSlots: 6 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const disabledBtn = wrapper.find('.btn-join-disabled')
      expect(disabledBtn.exists()).toBe(true)
      expect(disabledBtn.attributes('disabled')).toBeDefined()
      expect(disabledBtn.text()).toBe('集结完毕')
    })

    it('status=0(招募中)且未满员时，按钮应显示"立即加入"', async () => {
      const mockSquad = createMockSquad({ status: 0, joinedSlots: 3, totalSlots: 6 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const joinBtn = wrapper.find('.btn-join')
      expect(joinBtn.exists()).toBe(true)
      expect(joinBtn.text()).toContain('立即加入')
      expect(joinBtn.attributes('disabled')).toBeUndefined()
    })

    it('status=0但joinedSlots>=totalSlots时，按钮应显示"集结完毕"', async () => {
      const mockSquad = createMockSquad({ status: 0, joinedSlots: 6, totalSlots: 6 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const disabledBtn = wrapper.find('.btn-join-disabled')
      expect(disabledBtn.exists()).toBe(true)
      expect(disabledBtn.text()).toBe('集结完毕')
    })
  })

  describe('任务2.3: 状态颜色关联 (Level Tag)', () => {
    it('level=1 时应应用 level-1 类名', async () => {
      const mockSquad = createMockSquad({ level: 1 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const levelTag = wrapper.find('.level-tag')
      expect(levelTag.classes()).toContain('level-1')
      expect(levelTag.text()).toContain('Lv.1')
      expect(levelTag.text()).toContain('入门局')
    })

    it('level=2 时应应用 level-2 类名', async () => {
      const mockSquad = createMockSquad({ level: 2 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const levelTag = wrapper.find('.level-tag')
      expect(levelTag.classes()).toContain('level-2')
      expect(levelTag.text()).toContain('Lv.2')
      expect(levelTag.text()).toContain('进阶局')
    })

    it('level=3 时应应用 level-3 类名', async () => {
      const mockSquad = createMockSquad({ level: 3 })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const wrapper = mountComponent()
      await flushPromises()

      const levelTag = wrapper.find('.level-tag')
      expect(levelTag.classes()).toContain('level-3')
      expect(levelTag.text()).toContain('Lv.3')
      expect(levelTag.text()).toContain('精英局')
    })
  })

  describe('任务4.1: 弹窗开关逻辑', () => {
    it('点击"发起战局"按钮后 showCreateDialog 应变为 true', async () => {
      squadApi.getSquads.mockResolvedValue({ data: [] })

      const wrapper = mountComponent()
      await flushPromises()

      expect(wrapper.vm.showCreateDialog).toBe(false)

      const launchBtn = wrapper.find('.btn-launch')
      await launchBtn.trigger('click')
      await nextTick()

      expect(wrapper.vm.showCreateDialog).toBe(true)
      expect(wrapper.find('[data-testid="create-dialog"]').exists()).toBe(true)
    })
  })

  describe('任务4.2: 抽屉面板触发', () => {
    it('点击战局卡片后应打开详情抽屉并加载正确数据', async () => {
      const mockSquad = createMockSquad({ id: 42, title: '抽屉测试战局' })
      squadApi.getSquads.mockResolvedValue({ data: [mockSquad] })

      const mockDetail = createMockDetail({
        squad: { id: 42, title: '抽屉测试战局' }
      })
      squadApi.getSquadDetail.mockResolvedValue(mockDetail)

      const wrapper = mountComponent()
      await flushPromises()

      expect(wrapper.vm.showSquadDetail).toBe(false)

      const squadCard = wrapper.find('.squad-card')
      await squadCard.trigger('click')
      await flushPromises()

      expect(wrapper.vm.showSquadDetail).toBe(true)
      expect(wrapper.vm.currentSquadId).toBe(42)
      expect(squadApi.getSquadDetail).toHaveBeenCalledWith(42)
    })
  })

  describe('空状态与加载状态', () => {
    it('loading=true 时应显示加载动画', async () => {
      squadApi.getSquads.mockResolvedValue({ data: [] })

      const wrapper = mountComponent()

      wrapper.vm.loading = true
      await nextTick()

      expect(wrapper.find('.loader-ring').exists()).toBe(true)
    })

    it('战局列表为空时应显示空状态提示', async () => {
      squadApi.getSquads.mockResolvedValue({ data: [] })

      const wrapper = mountComponent()
      await flushPromises()

      expect(wrapper.find('.empty-state').exists()).toBe(true)
      expect(wrapper.find('.empty-text').text()).toContain('暂无战局')
    })
  })
})
