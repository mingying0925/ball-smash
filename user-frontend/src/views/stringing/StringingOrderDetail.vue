<template>
  <div class="stringing-order-detail">
    <h1 class="page-title">穿线订单详情</h1>
    
    <el-card v-if="order" class="order-card">
      <template #header>
        <div class="card-header">
          <h2>订单号：{{ order.orderNo }}</h2>
          <el-tag 
            :type="getStatusTagType(order.status)"
            effect="dark"
            size="large"
          >
            {{ getStatusText(order.status) }}
          </el-tag>
        </div>
      </template>
      
      <div class="order-content">
        <div class="section">
          <h3>基本信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span>{{ order.createdAt }}</span>
            </div>
            <div class="info-item">
              <span class="label">更新时间：</span>
              <span>{{ order.updatedAt }}</span>
            </div>
          </div>
        </div>
        
        <div class="section">
          <h3>拍子信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">品牌：</span>
              <span>{{ order.racketBrand }}</span>
            </div>
            <div class="info-item">
              <span class="label">型号：</span>
              <span>{{ order.racketModel }}</span>
            </div>
            <div class="info-item">
              <span class="label">需要剪旧线：</span>
              <span>{{ order.needCutOldString ? '是' : '否' }}</span>
            </div>
          </div>
        </div>
        
        <div class="section">
          <h3>穿线信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">线材类型：</span>
              <span>{{ order.stringType }}</span>
            </div>
            <div class="info-item">
              <span class="label">颜色：</span>
              <span>{{ order.color || '未指定' }}</span>
            </div>
            <div class="info-item">
              <span class="label">横线磅数：</span>
              <span>{{ order.horizontalTension }}磅</span>
            </div>
            <div class="info-item">
              <span class="label">竖线磅数：</span>
              <span>{{ order.verticalTension }}磅</span>
            </div>
          </div>
        </div>
        
        <div class="section">
          <h3>服务信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">服务方式：</span>
              <span>{{ order.serviceType }}</span>
            </div>
            <div class="info-item" v-if="order.serviceType === '邮寄服务'">
              <span class="label">邮寄地址：</span>
              <span class="address">{{ order.deliveryAddress }}</span>
            </div>
            <div class="info-item">
              <span class="label">期望完成时间：</span>
              <span>{{ order.expectedCompletionTime }}</span>
            </div>
          </div>
        </div>
        
        <div class="section">
          <h3>价格信息</h3>
          <div class="info-grid">
            <div class="info-item total-price">
              <span class="label">总价：</span>
              <span class="price">¥{{ order.totalPrice }}</span>
            </div>
          </div>
        </div>
        
        <div class="section" v-if="order.adminNotes">
          <h3>管理员备注</h3>
          <div class="notes">
            {{ order.adminNotes }}
          </div>
        </div>
      </div>
      
      <div class="action-buttons">
        <el-button type="primary" @click="goBack">返回列表</el-button>
        <el-button 
          v-if="order.status === 'pending'"
          type="danger" 
          @click="cancelOrder"
        >
          取消订单
        </el-button>
      </div>
    </el-card>
    
    <el-empty v-else description="订单不存在或已被删除" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderDetail, cancelOrder as cancelOrderApi } from '@/api/stringing'

const route = useRoute()
const router = useRouter()

// 订单详情
const order = ref(null)

// 获取订单详情
const fetchOrderDetail = async () => {
  try {
    const orderId = route.params.id
    const response = await getOrderDetail(orderId)
    if (response.code === 200) {
      order.value = response.data
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败，请稍后重试')
  }
}

// 返回列表
const goBack = () => {
  router.push('/stringing/my-orders')
}

// 取消订单
const cancelOrder = async () => {
  try {
    const response = await cancelOrderApi(order.value.id)
    if (response.code === 200) {
      ElMessage.success('订单已取消')
      fetchOrderDetail() // 刷新订单详情
    }
  } catch (error) {
    console.error('取消订单失败:', error)
    ElMessage.error('取消订单失败，请稍后重试')
  }
}

// 根据状态获取标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'processing': 'primary',
    'completed': 'success',
    'cancelled': 'danger'
  }
  return typeMap[status] || ''
}

// 根据状态获取中文文本
const getStatusText = (status) => {
  const textMap = {
    'pending': '待处理',
    'processing': '处理中',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return textMap[status] || status
}

onMounted(() => {
  fetchOrderDetail()
})
</script>

<style scoped>
.stringing-order-detail {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.order-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 24px;
  color: #1a202c;
}

.order-content {
  margin-top: 20px;
}

.section {
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}

.section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.section h3 {
  margin-bottom: 15px;
  font-size: 18px;
  color: #1a202c;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 15px;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-item .label {
  width: 100px;
  font-weight: bold;
  color: #333;
}

.info-item .address {
  flex: 1;
  word-break: break-all;
}

.total-price {
  grid-column: 1 / -1;
}

.total-price .price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.notes {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  color: #4a5568;
  line-height: 1.6;
}

.action-buttons {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
