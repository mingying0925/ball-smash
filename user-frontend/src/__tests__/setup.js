import { config } from '@vue/test-utils'

config.global.stubs = {
  'el-dialog': {
    template: '<div v-if="modelValue" class="el-dialog-stub"><slot /><slot name="header" /><slot name="footer" /></div>',
    props: ['modelValue', 'title', 'width', 'closeOnClickModal', 'customClass', 'showClose', 'destroyOnClose']
  },
  'el-drawer': {
    template: '<div v-if="modelValue" class="el-drawer-stub"><slot /><slot name="header" /></div>',
    props: ['modelValue', 'title', 'size', 'closeOnClickModal', 'direction', 'customClass']
  },
  'el-form': {
    template: '<form class="el-form-stub"><slot /></form>',
    props: ['model', 'rules', 'labelPosition'],
    methods: {
      validate(cb) {
        if (cb) cb(true)
        return Promise.resolve(true)
      },
      resetFields() {}
    }
  },
  'el-form-item': {
    template: '<div class="el-form-item-stub"><slot /><slot name="error" /></div>',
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
    template: '<input class="el-input-number-stub" type="number" :value="modelValue" @input="$emit(\'update:modelValue\', Number($event.target.value))" />',
    props: ['modelValue', 'min', 'max', 'step'],
    emits: ['update:modelValue']
  },
  'el-date-picker': {
    template: '<input class="el-date-picker-stub" :value="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)" />',
    props: ['modelValue', 'type', 'placeholder', 'format', 'valueFormat', 'disabledDate', 'popperClass'],
    emits: ['update:modelValue']
  },
  'el-time-picker': {
    template: '<input class="el-time-picker-stub" :value="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)" />',
    props: ['modelValue', 'isRange', 'rangeSeparator', 'startPlaceholder', 'endPlaceholder', 'format', 'valueFormat', 'disabledHours', 'disabledMinutes', 'popperClass'],
    emits: ['update:modelValue']
  },
  'el-message': {
    success: () => {},
    error: () => {},
    warning: () => {},
    info: () => {}
  },
  'el-message-box': {
    confirm: () => Promise.resolve('confirm')
  }
}
