<template>
  <div class="my-stringing-orders">
    <h1 class="page-title">我的穿线订单</h1>
    
    <div class="filter-section">
      <el-select v-model="statusFilter" placeholder="筛选状态">
        <el-option label="全部" value="" />
        <el-option label="待处理" value="pending" />
        <el-option label="处理中" value="processing" />
        <el-option label="已完成" value="completed" />
        <el-option label="已取消" value="cancelled" />
      </el-select>
      <el-button type="primary" @click="refreshOrders">刷新</el-button>
    </div>
    
    <div class="orders-list">
      <el-table :data="filteredOrders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column label="球拍信息" width="200">
          <template #default="scope">
            {{ scope.row.racketBrand }} {{ scope.row.racketModel }}
          </template>
        </el-table-column>
        <el-table-column label="线材" width="150">
          <template #default="scope">
            {{ scope.row.stringType }} {{ scope.row.horizontalTension }}/{{ scope.row.verticalTension }}磅
          </template>
        </el-table-column>
        <el-table-column prop="serviceType" label="服务方式" width="120" />
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag 
              :type="getStatusTagType(scope.row.status)"
              effect="dark"
            >
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalPrice" label="总价" width="100">
          <template #default="scope">
            ¥{{ scope.row.totalPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="viewOrderDetail(scope.row.id)"
            >
              查看详情
            </el-button>
            <el-button 
              v-if="scope.row.status === 'pending'"
              type="danger" 
              size="small" 
              @click="handleCancelOrder(scope.row.id)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div v-if="filteredOrders.length === 0" class="empty-state">
      <el-empty description="暂无穿线订单" />
      <el-button type="primary" style="margin-top: 20px" @click="toOrderPage">去预约</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMyOrders, cancelOrder as cancelOrderApi } from '@/api/stringing'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

// 订单列表
const orders = ref([])

// 状态筛选
const statusFilter = ref('')

// 获取我的订单
const fetchMyOrders = async () => {
  try {
    const response = await getMyOrders(userStore.userInfo.id)
    if (response.code === 200) {
      orders.value = response.data
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败，请稍后重试')
  }
}

// 刷新订单列表
const refreshOrders = () => {
  fetchMyOrders()
}

// 跳转到预约页面
const toOrderPage = () => {
  router.push('/stringing/order')
}

// 查看订单详情
const viewOrderDetail = (id) => {
  router.push(`/stringing/orders/${id}`)
}

// 取消订单
const handleCancelOrder = async (id) => {
  try {
    const response = await cancelOrderApi(id)
    if (response.code === 200) {
      ElMessage.success('订单已取消')
      fetchMyOrders()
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

// 筛选后的订单列表
const filteredOrders = computed(() => {
  if (!statusFilter.value) {
    return orders.value
  }
  return orders.value.filter(order => order.status === statusFilter.value)
})

onMounted(() => {
  fetchMyOrders()
})
</script>

<style scoped>
.my-stringing-orders {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.filter-section {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.orders-list {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.empty-state {
  text-align: center;
  margin-top: 50px;
}
</style>
