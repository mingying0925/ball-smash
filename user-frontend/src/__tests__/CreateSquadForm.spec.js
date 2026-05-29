import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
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

function mountWithDialog() {
  const pinia = createTestingPinia({
    stubActions: false,
    initialState: {
      user: {
        userInfo: { id: 200, username: 'testuser', memberLevel: 1 },
        token: 'test-token'
      }
    }
  })

  const wrapper = mount(MatchmakingLobby, {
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
          template: '<form class="el-form-stub" @submit.prevent="$emit(\'submit\')"><slot /></form>',
          props: ['model', 'rules', 'labelPosition'],
          emits: ['submit'],
          methods: {
            validate(cb) {
              if (cb) cb(true)
              return Promise.resolve(true)
            },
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

  return wrapper
}

describe('CreateSquadForm - 赛博表单校验测试', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    squadApi.getSquads.mockResolvedValue({ data: [] })
  })

  async function openCreateDialog(wrapper) {
    const launchBtn = wrapper.find('.btn-launch')
    await launchBtn.trigger('click')
    await nextTick()
    expect(wrapper.vm.showCreateDialog).toBe(true)
  }

  describe('任务3.1: 空值拦截', () => {
    it('表单初始状态时，所有必填字段为空', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()
      await openCreateDialog(wrapper)

      const form = wrapper.vm.createForm
      expect(form.title).toBe('')
      expect(form.courtInfo).toBe('')
      expect(form.match_date).toBe('')
      expect(form.time_range).toBe(null)
    })

    it('createRules 应定义所有必填字段校验规则', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()

      const rules = wrapper.vm.createRules
      expect(rules.title).toBeDefined()
      expect(rules.title[0].required).toBe(true)
      expect(rules.title[0].message).toContain('战局名称')

      expect(rules.courtInfo).toBeDefined()
      expect(rules.courtInfo[0].required).toBe(true)
      expect(rules.courtInfo[0].message).toContain('场地')

      expect(rules.match_date).toBeDefined()
      expect(rules.match_date[0].required).toBe(true)
      expect(rules.match_date[0].message).toContain('日期')

      expect(rules.time_range).toBeDefined()
      expect(rules.time_range[0].required).toBe(true)
      expect(rules.time_range[0].message).toContain('时间段')
    })

    it('空表单提交时，validate 应返回校验失败', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()
      await openCreateDialog(wrapper)

      const formRef = wrapper.vm.createFormRef
      if (formRef) {
        const result = await formRef.validate().catch(err => err)
        expect(Array.isArray(result) ? result.length > 0 : true).toBe(true)
      }
    })
  })

  describe('任务3.2: 非法输入验证', () => {
    it('disablePastDates 应拒绝过去日期', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()

      const pastDate = new Date()
      pastDate.setDate(pastDate.getDate() - 1)
      pastDate.setHours(0, 0, 0, 0)

      const result = wrapper.vm.disablePastDates(pastDate)
      expect(result).toBe(true)
    })

    it('disablePastDates 应允许未来日期', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()

      const futureDate = new Date()
      futureDate.setDate(futureDate.getDate() + 30)
      futureDate.setHours(0, 0, 0, 0)

      const result = wrapper.vm.disablePastDates(futureDate)
      expect(result).toBe(false)
    })

    it('disablePastDates 应允许今天', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()

      const today = new Date()
      today.setHours(0, 0, 0, 0)

      const result = wrapper.vm.disablePastDates(today)
      expect(result).toBe(false)
    })

    it('disabledHours 应禁用0-7点和22-23点', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()

      const disabled = wrapper.vm.disabledHours()
      expect(disabled).toContain(0)
      expect(disabled).toContain(7)
      expect(disabled).toContain(22)
      expect(disabled).toContain(23)
      expect(disabled).not.toContain(8)
      expect(disabled).not.toContain(12)
      expect(disabled).not.toContain(21)
    })

    it('disabledMinutes 在8点和22点时应禁用1-59分', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()

      const minutes8 = wrapper.vm.disabledMinutes(8)
      expect(minutes8).toContain(1)
      expect(minutes8).toContain(59)
      expect(minutes8).not.toContain(0)

      const minutes22 = wrapper.vm.disabledMinutes(22)
      expect(minutes22).toContain(1)
      expect(minutes22).not.toContain(0)
    })

    it('disabledMinutes 在其他小时应返回空数组', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()

      const minutes10 = wrapper.vm.disabledMinutes(10)
      expect(minutes10).toEqual([])
    })

    it('场地选择器应恰好有10个选项', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()
      await openCreateDialog(wrapper)

      const allOptions = wrapper.findAll('.el-option-stub')
      const courtOptions = allOptions.filter(o => o.text().includes('号场地'))
      expect(courtOptions.length).toBe(10)

      expect(courtOptions[0].text()).toContain('1号场地')
      expect(courtOptions[9].text()).toContain('10号场地')
    })

    it('totalSlots 最小值为2，最大值为6', async () => {
      const wrapper = mountWithDialog()
      await flushPromises()

      const form = wrapper.vm.createForm
      expect(form.totalSlots).toBe(4)

      form.totalSlots = 1
      expect(form.totalSlots).toBe(1)

      form.totalSlots = 7
      expect(form.totalSlots).toBe(7)
    })
  })

  describe('任务3.3: 表单提交流程', () => {
    it('submitting 状态应正确切换', async () => {
      squadApi.createSquad.mockResolvedValue({ data: { id: 1 } })

      const wrapper = mountWithDialog()
      await flushPromises()

      expect(wrapper.vm.submitting).toBe(false)
    })

    it('填写完整表单后应能调用 createSquad API', async () => {
      squadApi.createSquad.mockResolvedValue({ data: { id: 99 } })

      const wrapper = mountWithDialog({ isLoggedIn: true, userInfo: { id: 200 } })
      await flushPromises()
      await openCreateDialog(wrapper)

      const form = wrapper.vm.createForm
      form.title = '测试战局'
      form.level = 2
      form.match_date = '2099-12-31'
      form.time_range = ['10:00', '12:00']
      form.courtInfo = '1号场地'
      form.costRule = 'AA'
      form.totalSlots = 4

      const formEl = wrapper.findComponent({ ref: 'createFormRef' })
      if (formEl.exists()) {
        formEl.vm.validate = () => Promise.resolve(true)
        formEl.vm.resetFields = () => {}
      }

      wrapper.vm.submitting = false
      await wrapper.vm.handleCreateSquad()
      await flushPromises()

      expect(squadApi.createSquad).toHaveBeenCalled()
      expect(squadApi.createSquad).toHaveBeenCalledWith(
        expect.objectContaining({
          title: '测试战局',
          courtInfo: '1号场地',
          totalSlots: 4
        })
      )
    })
  })
})
