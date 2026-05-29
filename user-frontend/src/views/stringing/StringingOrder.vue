<template>
  <div class="stringing-order min-h-screen">
    <!-- 背景 -->
    <div class="fixed inset-0 bg-gradient-to-br from-[#0a0a0a] via-[#111111] to-[#0a0a0a] pointer-events-none z-0"></div>
    
    <!-- 页面内容 -->
    <div class="relative z-10 py-12 px-6">
      <!-- 标题 -->
      <h1 class="page-title text-4xl font-black text-white mb-12 text-center tracking-tight">
        穿线<span class="text-neon-glow text-[#ccff00]">预约</span>
      </h1>
      
      <!-- 步骤条 -->
      <div class="steps-container max-w-4xl mx-auto mb-12">
        <el-steps :active="activeStep" finish-status="success" class="cyber-steps">
          <el-step title="拍子信息" />
          <el-step title="线材磅数" />
          <el-step title="服务方式" />
          <el-step title="确认订单" />
        </el-steps>
      </div>
      
      <!-- 步骤内容 -->
      <div class="step-content max-w-2xl mx-auto">
        
        <!-- 第一步：拍子信息 -->
        <div v-show="activeStep === 0" class="step-panel glass-card-dark p-8">
          <h3 class="step-title text-xl font-bold text-white mb-8 flex items-center gap-3">
            <span class="step-number">01</span>
            球拍信息
          </h3>
          
          <el-form :model="orderForm" label-position="top" class="cyber-form">
            <el-form-item label="球拍品牌" required>
              <el-select v-model="orderForm.racketBrand" placeholder="选择品牌" class="w-full">
                <el-option label="YONEX" value="YONEX" />
                <el-option label="VICTOR" value="VICTOR" />
                <el-option label="LI-NING" value="LI-NING" />
                <el-option label="KAWASAKI" value="KAWASAKI" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="球拍型号" required>
              <el-input v-model="orderForm.racketModel" placeholder="输入型号" />
            </el-form-item>
            
            <el-form-item>
              <el-checkbox v-model="orderForm.needCutOldString" class="cyber-checkbox">
                需要剪旧线 (+¥10)
              </el-checkbox>
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 第二步：线材和磅数 -->
        <div v-show="activeStep === 1" class="step-panel glass-card-dark p-8">
          <h3 class="step-title text-xl font-bold mb-8 flex items-center gap-3">
            <span class="step-number">02</span>
            线材与磅数
          </h3>
          
          <el-form :model="orderForm" label-position="top" class="cyber-form">
            <el-form-item label="线材选择" required>
              <el-select v-model="orderForm.stringType" placeholder="选择线材" class="w-full" @change="updatePrice">
                <el-option 
                  v-for="m in materials" 
                  :key="m.id" 
                  :label="`${m.name} - ¥${m.price}`" 
                  :value="m.name" 
                />
              </el-select>
            </el-form-item>
            
            <el-form-item label="线材颜色（可选）">
              <el-input v-model="orderForm.color" placeholder="白色/黑色/其他" />
            </el-form-item>
            
            <!-- 磅数调节刻度盘 -->
            <div class="tension-dial">
              <div class="tension-item">
                <label class="tension-label">横线磅数</label>
                <div class="tension-control">
                  <el-slider 
                    v-model="orderForm.horizontalTension"
                    :min="20"
                    :max="30"
                    :step="0.5"
                    :show-tooltip="true"
                    class="cyber-slider"
                  />
                  <span class="tension-value">{{ orderForm.horizontalTension }}磅</span>
                </div>
              </div>
              
              <div class="tension-item">
                <label class="tension-label">竖线磅数</label>
                <div class="tension-control">
                  <el-slider 
                    v-model="orderForm.verticalTension"
                    :min="20"
                    :max="30"
                    :step="0.5"
                    :show-tooltip="true"
                    class="cyber-slider"
                  />
                  <span class="tension-value">{{ orderForm.verticalTension }}磅</span>
                </div>
              </div>
            </div>
          </el-form>
        </div>
        
        <!-- 第三步：服务方式 -->
        <div v-show="activeStep === 2" class="step-panel glass-card-dark p-8">
          <h3 class="step-title text-xl font-bold mb-8 flex items-center gap-3">
            <span class="step-number">03</span>
            服务方式
          </h3>
          
          <el-form :model="orderForm" label-position="top" class="cyber-form">
            <el-form-item label="服务类型" required>
              <el-radio-group v-model="orderForm.serviceType" @change="updatePrice" class="service-radio-group">
                <el-radio label="到店穿线" class="service-radio">到店穿线</el-radio>
                <el-radio label="邮寄服务" class="service-radio">邮寄服务</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item v-if="orderForm.serviceType === '邮寄服务'" label="邮寄地址" required>
              <el-input 
                v-model="orderForm.deliveryAddress" 
                type="textarea" 
                :rows="3" 
                placeholder="详细收货地址"
              />
            </el-form-item>
            
            <el-form-item label="期望完成时间">
              <el-date-picker 
                v-model="orderForm.expectedCompletionTime" 
                type="date" 
                placeholder="选择日期"
                class="w-full"
                :disabled-date="disablePastDates"
              />
            </el-form-item>
            
            <el-form-item>
              <el-checkbox v-model="orderForm.isRush" @change="updatePrice" class="cyber-checkbox">
                加急服务 (+¥15)
              </el-checkbox>
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 第四步：确认订单 -->
        <div v-show="activeStep === 3" class="step-panel glass-card-dark p-8">
          <h3 class="step-title text-xl font-bold mb-8 flex items-center gap-3">
            <span class="step-number">04</span>
            订单确认
          </h3>
          
          <div class="order-summary">
            <div class="summary-row">
              <span class="summary-label">球拍信息</span>
              <span class="summary-value">{{ orderForm.racketBrand }} {{ orderForm.racketModel }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">剪旧线</span>
              <span class="summary-value">{{ orderForm.needCutOldString ? '是' : '否' }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">线材</span>
              <span class="summary-value">{{ orderForm.stringType }}</span>
            </div>
            <div v-if="orderForm.color" class="summary-row">
              <span class="summary-label">颜色</span>
              <span class="summary-value">{{ orderForm.color }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">磅数</span>
              <span class="summary-value">横{{ orderForm.horizontalTension }} / 竖{{ orderForm.verticalTension }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">服务方式</span>
              <span class="summary-value">{{ orderForm.serviceType }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">期望时间</span>
              <span class="summary-value">{{ formatDate(orderForm.expectedCompletionTime) }}</span>
            </div>
            <div class="summary-row total">
              <span class="summary-label">总价</span>
              <span class="summary-value price">¥{{ totalPrice }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 步骤按钮 -->
      <div class="step-actions max-w-2xl mx-auto mt-8 flex justify-between">
        <el-button 
          size="large" 
          class="!bg-transparent !border-gray-700 !text-gray-400 hover:!border-gray-500 hover:!text-white"
          @click="prevStep"
          :disabled="activeStep === 0"
        >
          上一步
        </el-button>
        
        <el-button 
          v-if="activeStep < 3"
          type="primary"
          size="large"
          class="cyber-btn !bg-[#ccff00] !text-black !border-none"
          @click="nextStep"
          :disabled="!canProceed"
        >
          下一步
        </el-button>
        
        <el-button 
          v-else
          type="success"
          size="large"
          class="cyber-btn !bg-[#ccff00] !text-black !border-none"
          @click="submitOrder"
        >
          提交订单
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMaterials, calculatePrice, createOrder } from '@/api/stringing'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

const activeStep = ref(0)
const materials = ref([])
const totalPrice = ref(0)

const orderForm = reactive({
  racketBrand: '',
  racketModel: '',
  needCutOldString: false,
  stringType: '',
  color: '',
  horizontalTension: 25,
  verticalTension: 27,
  serviceType: '到店穿线',
  deliveryAddress: '',
  expectedCompletionTime: '',
  isRush: false,
  userNotes: ''
})

const canProceed = computed(() => {
  switch (activeStep.value) {
    case 0:
      return orderForm.racketBrand && orderForm.racketModel
    case 1:
      return orderForm.stringType && orderForm.horizontalTension && orderForm.verticalTension
    case 2:
      return orderForm.serviceType && orderForm.expectedCompletionTime && 
             (orderForm.serviceType !== '邮寄服务' || orderForm.deliveryAddress)
    default:
      return true
  }
})

const disablePastDates = (date) => {
  return date < new Date()
}

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD')
}

const prevStep = () => {
  if (activeStep.value > 0) activeStep.value--
}

const nextStep = () => {
  if (canProceed.value && activeStep.value < 3) activeStep.value++
}

const updatePrice = async () => {
  if (!orderForm.stringType) {
    totalPrice.value = 0
    return
  }
  
  try {
    const response = await calculatePrice({
      stringType: orderForm.stringType,
      serviceType: orderForm.serviceType,
      isRush: orderForm.isRush
    })
    if (response.code === 200) {
      totalPrice.value = response.data || 0
    }
  } catch (error) {
    console.error('计算价格失败:', error)
    ElMessage.warning('价格计算失败，请稍后重试')
  }
}

const fetchMaterials = async () => {
  try {
    const response = await getMaterials()
    if (response.code === 200) {
      materials.value = response.data || []
    }
  } catch (error) {
    console.error('获取线材列表失败:', error)
    ElMessage.warning('获取线材列表失败，使用默认数据')
    materials.value = [
      { id: 1, name: 'YONEX BG80', price: 45 },
      { id: 2, name: 'YONEX BG65', price: 35 },
      { id: 3, name: 'VICTOR VBS-70', price: 28 },
    ]
  }
}

const submitOrder = async () => {
  try {
    const response = await createOrder(orderForm)
    if (response.code === 200) {
      ElMessage.success('订单提交成功！')
      router.push('/stringing/orders')
    }
  } catch (error) {
    ElMessage.error('提交失败，请重试')
  }
}

onMounted(() => {
  fetchMaterials()
})
</script>

<style lang="scss" scoped>
.stringing-order {
  position: relative;
  background: #0a0a0a;
  min-height: 100vh;
}

// 霓虹发光
.text-neon-glow {
  text-shadow: 
    0 0 10px rgba(204, 255, 0, 0.5),
    0 0 20px rgba(204, 255, 0, 0.3);
}

// 步骤条
.cyber-steps {
  :deep(.el-step__head) {
    background: transparent;
    border-color: rgba(255, 255, 255, 0.2);
    
    &.is-finish {
      color: #ccff00;
      border-color: #ccff00;
    }
    
    &.is-process {
      color: #ccff00;
      border-color: #ccff00;
    }
  }
  
  :deep(.el-step__title) {
    background: transparent;
    color: #666;
    
    &.is-finish, &.is-process {
      color: #ccff00;
    }
  }
  
  :deep(.el-step__icon) {
    background: transparent;
  }
}

// 步骤面板
.step-panel {
  animation: panel-fade 0.3s ease;
}

@keyframes panel-fade {
  from { opacity: 0; transform: translateX(20px); }
  to { opacity: 1; transform: translateX(0); }
}

.step-title {
  .step-number {
    font-size: 14px;
    color: #ccff00;
    font-weight: 400;
  }
}

// 表单
.cyber-form {
  :deep(.el-form-item__label) {
    color: #a0a0a0;
  }
  
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.05);
    border-color: rgba(255, 255, 255, 0.1);
    box-shadow: none;
    
    &:hover {
      border-color: rgba(204, 255, 0, 0.3);
    }
    
    &.is-focus {
      border-color: #ccff00;
      box-shadow: 0 0 10px rgba(204, 255, 0, 0.2);
    }
  }
  
  :deep(.el-input__inner) {
    color: #fff;
  }
  
  :deep(.el-select .el-input__wrapper) {
    background: rgba(255, 255, 255, 0.05);
  }
}

// 磅数刻度盘
.tension-dial {
  margin-top: 24px;
}

.tension-item {
  margin-bottom: 24px;
}

.tension-label {
  display: block;
  color: #a0a0a0;
  margin-bottom: 12px;
  font-size: 14px;
}

.tension-control {
  display: flex;
  align-items: center;
  gap: 16px;
}

.tension-value {
  min-width: 60px;
  color: #ccff00;
  font-weight: 700;
  font-size: 18px;
}

.cyber-slider {
  flex: 1;
  
  :deep(.el-slider__runway) {
    background: rgba(255, 255, 255, 0.1);
  }
  
  :deep(.el-slider__bar) {
    background: linear-gradient(90deg, #ccff00, rgba(204, 255, 0, 0.7));
  }
  
  :deep(.el-slider__button) {
    border-color: #ccff00;
    background: #0a0a0a;
    
    &:hover {
      background: #ccff00;
    }
  }
}

// 订单摘要
.order-summary {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  
  &.total {
    border-bottom: none;
    padding-top: 16px;
    border-top: 1px solid rgba(204, 255, 0, 0.3);
  }
}

.summary-label {
  color: #666;
}

.summary-value {
  color: #fff;
  font-weight: 500;
  
  &.price {
    color: #ccff00;
    font-size: 24px;
    font-weight: 700;
  }
}

// 电子按钮
.cyber-btn {
  &:active {
    transform: scale(0.96);
  }
}

// 玻璃暗黑卡片
.glass-card-dark {
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
}
</style>