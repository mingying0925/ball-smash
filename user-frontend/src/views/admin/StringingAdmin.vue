<template>
  <div class="stringing-admin">
    <div class="admin-header">
      <h1 class="page-title">穿线服务管理</h1>
      <div class="header-line" />
    </div>

    <!-- 标签页 -->
    <div class="cyber-tabs">
      <div
        class="tab-item"
        :class="{ active: activeTab === 'orders' }"
        @click="activeTab = 'orders'"
      >
        穿线订单管理
      </div>
      <div
        class="tab-item"
        :class="{ active: activeTab === 'materials' }"
        @click="activeTab = 'materials'"
      >
        线材管理
      </div>
    </div>

    <!-- 订单管理面板 -->
    <div v-show="activeTab === 'orders'" class="tab-panel">
      <div class="panel-toolbar">
        <h3 class="panel-title">穿线订单列表</h3>
        <el-select
          v-model="statusFilter"
          class="cyber-select"
          popper-class="cyber-select-dropdown"
          placeholder="订单状态"
          @change="handleStatusFilterChange"
        >
          <el-option label="全部" value="" />
          <el-option label="待处理" value="pending" />
          <el-option label="穿线中" value="processing" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
      </div>

      <div class="cyber-table-wrapper">
        <el-table
          :data="orders"
          class="cyber-table"
          header-cell-class-name="cyber-table-header"
          row-class-name="cyber-table-row"
        >
          <el-table-column prop="orderNo" label="订单号" width="170" />
          <el-table-column label="用户姓名" width="120">
            <template #default="scope">
              {{ scope.row.user?.username || '未知用户' }}
            </template>
          </el-table-column>
          <el-table-column label="用户电话" width="130">
            <template #default="scope">
              {{ scope.row.user?.phone || '未知电话' }}
            </template>
          </el-table-column>
          <el-table-column prop="racketBrand" label="球拍品牌" width="120" />
          <el-table-column prop="stringType" label="线材类型" width="120" />
          <el-table-column label="横/竖磅数" width="110">
            <template #default="scope">
              {{ scope.row.horizontalTension }}/{{ scope.row.verticalTension }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="scope">
              <span
                class="status-tag"
                :class="`status-${scope.row.status}`"
              >
                {{ getStatusText(scope.row.status) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="160">
            <template #default="scope">
              {{ formatDate(scope.row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
              <button class="btn-cyber btn-cyber-ghost" @click="openDetail(scope.row.id)">
                详情
              </button>
              <button class="btn-cyber btn-cyber-primary" @click="openStatusUpdate(scope.row.id)">
                更新状态
              </button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分页 -->
      <div class="cyber-pagination">
        <span class="page-info">{{ pageInfoText }}</span>
        <div class="page-buttons">
          <button
            class="btn-cyber btn-cyber-ghost"
            :disabled="currentPage <= 0"
            @click="changePage(currentPage - 1)"
          >
            上一页
          </button>
          <button
            v-for="page in totalPages"
            :key="page"
            class="btn-cyber"
            :class="{ 'btn-cyber-active': page - 1 === currentPage, 'btn-cyber-ghost': page - 1 !== currentPage }"
            @click="changePage(page - 1)"
          >
            {{ page }}
          </button>
          <button
            class="btn-cyber btn-cyber-ghost"
            :disabled="currentPage >= totalPages - 1"
            @click="changePage(currentPage + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </div>

    <!-- 线材管理面板 -->
    <div v-show="activeTab === 'materials'" class="tab-panel">
      <div class="panel-toolbar">
        <h3 class="panel-title">线材列表</h3>
        <button class="btn-cyber btn-cyber-primary" @click="showAddMaterial">
          添加线材
        </button>
      </div>

      <div class="cyber-table-wrapper">
        <el-table
          :data="materials"
          class="cyber-table"
          header-cell-class-name="cyber-table-header"
          row-class-name="cyber-table-row"
        >
          <el-table-column prop="name" label="线材名称" width="150" />
          <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
          <el-table-column label="价格" width="100">
            <template #default="scope">¥{{ scope.row.price?.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="scope">
              <span
                class="status-tag"
                :class="scope.row.status === 'active' ? 'status-completed' : 'status-cancelled'"
              >
                {{ scope.row.status === 'active' ? '可用' : '不可用' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <button class="btn-cyber btn-cyber-ghost" @click="editMaterial(scope.row.id)">
                编辑
              </button>
              <button class="btn-cyber btn-cyber-ghost" @click="updateStock(scope.row.id)">
                更新库存
              </button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 工单详情 HUD 弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="穿线工单详情"
      width="680px"
      :close-on-click-modal="true"
      :destroy-on-close="true"
      custom-class="cyber-hud-dialog"
    >
      <div v-if="currentOrder" class="hud-content">
        <div class="hud-section">
          <div class="hud-section-title">工单标识</div>
          <div class="hud-grid">
            <div class="hud-item">
              <div class="hud-label">订单编号</div>
              <div class="hud-value">{{ currentOrder.orderNo }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">当前状态</div>
              <div class="hud-value" :class="`text-status-${currentOrder.status}`">
                {{ getStatusText(currentOrder.status) }}
              </div>
            </div>
            <div class="hud-item">
              <div class="hud-label">创建时间</div>
              <div class="hud-value">{{ formatDate(currentOrder.createdAt) }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">更新时间</div>
              <div class="hud-value">{{ formatDate(currentOrder.updatedAt) }}</div>
            </div>
          </div>
        </div>

        <div class="hud-divider" />

        <div class="hud-section">
          <div class="hud-section-title">客户信息</div>
          <div class="hud-grid">
            <div class="hud-item">
              <div class="hud-label">客户姓名</div>
              <div class="hud-value">{{ currentOrder.user?.username || '未知用户' }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">联系电话</div>
              <div class="hud-value">{{ currentOrder.user?.phone || '未知电话' }}</div>
            </div>
          </div>
        </div>

        <div class="hud-divider" />

        <div class="hud-section">
          <div class="hud-section-title">球拍与线材</div>
          <div class="hud-grid">
            <div class="hud-item">
              <div class="hud-label">球拍品牌</div>
              <div class="hud-value">{{ currentOrder.racketBrand || '-' }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">球拍型号</div>
              <div class="hud-value">{{ currentOrder.racketModel || '-' }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">线材型号</div>
              <div class="hud-value">{{ currentOrder.stringType || '-' }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">颜色</div>
              <div class="hud-value">{{ currentOrder.color || '未指定' }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">横线磅数</div>
              <div class="hud-value neon">{{ currentOrder.horizontalTension }} lbs</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">竖线磅数</div>
              <div class="hud-value neon">{{ currentOrder.verticalTension }} lbs</div>
            </div>
            <div class="hud-item full-width">
              <div class="hud-label">剪旧线</div>
              <div
                class="hud-value"
                :class="{ 'cyber-red': currentOrder.needCutOldString }"
              >
                {{ currentOrder.needCutOldString ? '需剪旧线' : '否' }}
              </div>
            </div>
          </div>
        </div>

        <div class="hud-divider" />

        <div class="hud-section">
          <div class="hud-section-title">服务信息</div>
          <div class="hud-grid">
            <div class="hud-item">
              <div class="hud-label">服务方式</div>
              <div class="hud-value">{{ currentOrder.serviceType || '-' }}</div>
            </div>
            <div v-if="currentOrder.serviceType === '邮寄服务'" class="hud-item full-width">
              <div class="hud-label">邮寄地址</div>
              <div class="hud-value">{{ currentOrder.deliveryAddress || '-' }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">期望完成</div>
              <div class="hud-value">{{ currentOrder.expectedCompletionTime || '-' }}</div>
            </div>
            <div class="hud-item">
              <div class="hud-label">总价</div>
              <div class="hud-value neon">¥{{ currentOrder.totalPrice }}</div>
            </div>
          </div>
        </div>

        <div v-if="currentOrder.userNotes" class="hud-divider" />
        <div v-if="currentOrder.userNotes" class="hud-section">
          <div class="hud-section-title">用户备注</div>
          <div class="hud-notes">{{ currentOrder.userNotes }}</div>
        </div>

        <div v-if="currentOrder.adminNotes" class="hud-divider" />
        <div v-if="currentOrder.adminNotes" class="hud-section">
          <div class="hud-section-title">管理员备注</div>
          <div class="hud-notes">{{ currentOrder.adminNotes }}</div>
        </div>
      </div>
    </el-dialog>

    <!-- 更新状态弹窗 -->
    <el-dialog
      v-model="statusUpdateVisible"
      title="状态流转"
      width="420px"
      :close-on-click-modal="true"
      custom-class="cyber-hud-dialog status-dialog"
    >
      <div class="status-form">
        <div class="form-row">
          <label class="form-label">目标状态</label>
          <el-select
            v-model="newStatus"
            class="cyber-select"
            popper-class="cyber-select-dropdown"
            placeholder="请选择新状态"
          >
            <el-option label="待处理" value="pending" />
            <el-option label="穿线中" value="processing" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </div>
        <div class="form-row">
          <label class="form-label">备注（可选）</label>
          <el-input
            v-model="statusNotes"
            type="textarea"
            :rows="3"
            placeholder="输入状态变更备注..."
            class="cyber-textarea"
          />
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn-cyber btn-cyber-ghost" @click="statusUpdateVisible = false">
            取消
          </button>
          <button class="btn-cyber btn-cyber-primary" @click="submitStatusUpdate">
            确认更新
          </button>
        </div>
      </template>
    </el-dialog>

    <!-- 添加/编辑线材弹窗 -->
    <el-dialog
      v-model="materialModalVisible"
      :title="editingMaterial ? '编辑线材' : '添加线材'"
      width="480px"
      :close-on-click-modal="true"
      custom-class="cyber-hud-dialog"
    >
      <el-form
        ref="materialFormRef"
        :model="materialForm"
        :rules="materialRules"
        label-position="top"
        class="cyber-form"
      >
        <el-form-item label="线材名称" prop="name">
          <el-input v-model="materialForm.name" class="cyber-input" placeholder="输入线材名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="materialForm.description"
            type="textarea"
            :rows="3"
            class="cyber-textarea"
            placeholder="输入线材描述"
          />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="materialForm.price"
            :min="0"
            :precision="2"
            class="cyber-input-number"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="materialForm.stock"
            :min="0"
            :precision="0"
            class="cyber-input-number"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="materialForm.status" class="cyber-select" popper-class="cyber-select-dropdown">
            <el-option label="可用" value="active" />
            <el-option label="不可用" value="inactive" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn-cyber btn-cyber-ghost" @click="materialModalVisible = false">
            取消
          </button>
          <button class="btn-cyber btn-cyber-primary" @click="submitMaterial">
            保存
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post, put } from '@/utils/request'

const activeTab = ref('orders')
const orders = ref([])
const materials = ref([])
const currentPage = ref(0)
const pageSize = ref(10)
const totalElements = ref(0)
const totalPages = ref(0)
const statusFilter = ref('')

const detailVisible = ref(false)
const currentOrder = ref(null)

const statusUpdateVisible = ref(false)
const updatingOrderId = ref(null)
const newStatus = ref('')
const statusNotes = ref('')

const materialModalVisible = ref(false)
const editingMaterial = ref(false)
const materialFormRef = ref(null)
const materialForm = ref({
  name: '',
  description: '',
  price: 0,
  stock: 0,
  status: 'active'
})

const materialRules = {
  name: [{ required: true, message: '请输入线材名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const pageInfoText = computed(() => {
  const start = totalElements.value === 0 ? 0 : currentPage.value * pageSize.value + 1
  const end = Math.min((currentPage.value + 1) * pageSize.value, totalElements.value)
  return `显示 ${start}-${end} 条，共 ${totalElements.value} 条`
})

const getStatusText = (status) => {
  const map = {
    pending: '待处理',
    processing: '穿线中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return map[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  return d.toLocaleString('zh-CN')
}

const loadOrders = async (page = 0, status = '') => {
  currentPage.value = page
  try {
    const res = await get('/admin/stringing/orders', {
      page,
      size: pageSize.value,
      status
    })
    if (res.success) {
      orders.value = res.data.content || []
      totalElements.value = res.data.totalElements || 0
      totalPages.value = res.data.totalPages || 0
    }
  } catch (err) {
    console.error('加载订单失败:', err)
    ElMessage.error('加载订单失败')
  }
}

const handleStatusFilterChange = (val) => {
  loadOrders(0, val)
}

const changePage = (page) => {
  if (page < 0 || page >= totalPages.value) return
  loadOrders(page, statusFilter.value)
}

const openDetail = async (id) => {
  try {
    const res = await get(`/admin/stringing/orders/${id}`)
    if (res.success) {
      currentOrder.value = res.data
      detailVisible.value = true
    }
  } catch (err) {
    console.error('获取订单详情失败:', err)
    ElMessage.error('获取订单详情失败')
  }
}

const openStatusUpdate = (id) => {
  updatingOrderId.value = id
  newStatus.value = ''
  statusNotes.value = ''
  statusUpdateVisible.value = true
}

const submitStatusUpdate = async () => {
  if (!newStatus.value) {
    ElMessage.warning('请选择新状态')
    return
  }
  try {
    const res = await put(`/admin/stringing/orders/${updatingOrderId.value}/status`, {
      status: newStatus.value,
      notes: statusNotes.value
    })
    if (res.success) {
      ElMessage.success({
        message: '状态更新成功',
        customClass: 'cyber-message'
      })
      statusUpdateVisible.value = false
      loadOrders(currentPage.value, statusFilter.value)
    }
  } catch (err) {
    console.error('更新状态失败:', err)
    ElMessage.error('更新状态失败')
  }
}

const loadMaterials = async () => {
  try {
    const res = await get('/admin/stringing/materials')
    if (res.success) {
      materials.value = res.data || []
    }
  } catch (err) {
    console.error('加载线材失败:', err)
    ElMessage.error('加载线材失败')
  }
}

const showAddMaterial = () => {
  editingMaterial.value = false
  materialForm.value = {
    name: '',
    description: '',
    price: 0,
    stock: 0,
    status: 'active'
  }
  materialModalVisible.value = true
}

const editMaterial = async (id) => {
  try {
    const res = await get(`/admin/stringing/materials/${id}`)
    if (res.success) {
      materialForm.value = { ...res.data }
      editingMaterial.value = true
      materialModalVisible.value = true
    }
  } catch (err) {
    console.error('获取线材详情失败:', err)
    ElMessage.error('获取线材详情失败')
  }
}

const updateStock = async (id) => {
  const input = window.prompt('请输入新库存数量：')
  if (input === null) return
  const quantity = parseInt(input, 10)
  if (isNaN(quantity)) {
    ElMessage.warning('请输入有效的数字')
    return
  }
  try {
    const res = await put(`/admin/stringing/materials/${id}/stock`, { quantity })
    if (res.success) {
      ElMessage.success('库存更新成功')
      loadMaterials()
    }
  } catch (err) {
    console.error('更新库存失败:', err)
    ElMessage.error('更新库存失败')
  }
}

const submitMaterial = async () => {
  const valid = await materialFormRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    if (editingMaterial.value) {
      const { id, ...payload } = materialForm.value
      const res = await put(`/admin/stringing/materials/${id}`, payload)
      if (res.success) {
        ElMessage.success('线材更新成功')
        materialModalVisible.value = false
        loadMaterials()
      }
    } else {
      const res = await post('/admin/stringing/materials', materialForm.value)
      if (res.success) {
        ElMessage.success('线材添加成功')
        materialModalVisible.value = false
        loadMaterials()
      }
    }
  } catch (err) {
    console.error('保存线材失败:', err)
    ElMessage.error('保存线材失败')
  }
}

onMounted(() => {
  loadOrders()
  loadMaterials()
})
</script>

<style scoped>
.stringing-admin {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
  color: #e0e0e0;
}

.admin-header {
  margin-bottom: 24px;
}

.page-title {
  font-family: 'Russo One', sans-serif;
  font-size: 1.6rem;
  color: #ccff00;
  text-shadow: 0 0 10px rgba(204, 255, 0, 0.3);
  margin: 0 0 12px;
  letter-spacing: 0.05em;
}

.header-line {
  height: 1px;
  background: linear-gradient(90deg, rgba(204, 255, 0, 0.4), transparent 70%);
}

.cyber-tabs {
  display: flex;
  gap: 0;
  border-bottom: 1px solid #333;
  margin-bottom: 20px;
}

.tab-item {
  padding: 12px 24px;
  cursor: pointer;
  color: #666;
  font-weight: 500;
  font-size: 1.05rem;
  border-bottom: 2px solid transparent;
  transition: all 0.15s ease;
  user-select: none;
}

.tab-item:hover {
  color: #a0a0a0;
  border-bottom-color: rgba(255, 255, 255, 0.2);
}

.tab-item.active {
  color: #fff;
  border-bottom-color: #ccff00;
  font-weight: 600;
}

.panel-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.panel-title {
  font-size: 1.15rem;
  color: #e0e0e0;
  margin: 0;
  font-weight: 600;
}

.cyber-table-wrapper {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 8px;
  overflow: hidden;
}

.btn-cyber {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 5px 14px;
  font-size: 0.82rem;
  font-weight: 500;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.15s ease;
  border: 1px solid transparent;
  background: transparent;
  color: #e0e0e0;
  margin-right: 8px;
}

.btn-cyber:last-child {
  margin-right: 0;
}

.btn-cyber-ghost {
  border-color: rgba(255, 255, 255, 0.12);
  color: #a0a0a0;
}

.btn-cyber-ghost:hover:not(:disabled) {
  color: #ccff00;
  border-color: rgba(204, 255, 0, 0.4);
  background: rgba(204, 255, 0, 0.06);
  box-shadow: 0 0 10px rgba(204, 255, 0, 0.08);
}

.btn-cyber-primary {
  background: rgba(204, 255, 0, 0.1);
  border-color: rgba(204, 255, 0, 0.35);
  color: #ccff00;
}

.btn-cyber-primary:hover {
  background: rgba(204, 255, 0, 0.18);
  border-color: rgba(204, 255, 0, 0.6);
  box-shadow: 0 0 12px rgba(204, 255, 0, 0.15);
}

.btn-cyber-active {
  background: rgba(204, 255, 0, 0.15);
  border-color: #ccff00;
  color: #ccff00;
}

.btn-cyber:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.status-tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 4px;
  font-size: 0.78rem;
  font-weight: 500;
}

.status-pending {
  background: rgba(230, 162, 60, 0.12);
  color: #e6a23c;
}

.status-processing {
  background: rgba(64, 158, 255, 0.12);
  color: #409eff;
}

.status-completed {
  background: rgba(103, 194, 58, 0.12);
  color: #67c23a;
}

.status-cancelled {
  background: rgba(245, 108, 108, 0.12);
  color: #f56c6c;
}

.cyber-pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding: 0 4px;
}

.page-info {
  color: #888;
  font-size: 0.88rem;
}

.page-buttons {
  display: flex;
  gap: 6px;
}

.hud-content {
  padding: 4px;
}

.hud-section {
  margin-bottom: 16px;
}

.hud-section-title {
  font-size: 0.85rem;
  color: #ccff00;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #ccff00;
}

.hud-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 20px;
}

.hud-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.hud-item.full-width {
  grid-column: 1 / -1;
}

.hud-label {
  font-size: 0.78rem;
  color: #888;
  font-weight: 400;
}

.hud-value {
  font-size: 0.95rem;
  color: #f0f0f0;
  font-weight: 500;
  word-break: break-all;
}

.hud-value.neon {
  color: #ccff00;
  font-weight: 600;
}

.hud-value.cyber-red {
  color: #ff4d4f;
  font-weight: 700;
  text-shadow: 0 0 6px rgba(255, 77, 79, 0.4);
}

.text-status-pending {
  color: #e6a23c;
}

.text-status-processing {
  color: #409eff;
}

.text-status-completed {
  color: #67c23a;
}

.text-status-cancelled {
  color: #f56c6c;
}

.hud-divider {
  height: 1px;
  background: linear-gradient(90deg, rgba(204, 255, 0, 0.15), transparent);
  margin: 14px 0;
}

.hud-notes {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 6px;
  padding: 12px;
  color: #c0c0c0;
  font-size: 0.9rem;
  line-height: 1.6;
}

.status-form {
  padding: 8px 4px;
}

.form-row {
  margin-bottom: 16px;
}

.form-row:last-child {
  margin-bottom: 0;
}

.form-label {
  display: block;
  font-size: 0.85rem;
  color: #a0a0a0;
  margin-bottom: 8px;
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.cyber-form :deep(.el-form-item__label) {
  color: #a0a0a0 !important;
  font-weight: 500;
}
</style>

<style>
/* 全局深度覆盖：el-dialog 暗黑赛博风格 */
.cyber-hud-dialog {
  background: #1a1a1a !important;
  border: 1px solid #333 !important;
  border-radius: 12px !important;
  box-shadow: 0 0 40px rgba(0, 0, 0, 0.6), 0 0 15px rgba(204, 255, 0, 0.08) !important;
}

.cyber-hud-dialog .el-dialog__header {
  background: linear-gradient(90deg, rgba(204, 255, 0, 0.08), transparent) !important;
  border-bottom: 1px solid #333 !important;
  padding: 16px 20px !important;
  margin-right: 0 !important;
}

.cyber-hud-dialog .el-dialog__title {
  color: #ccff00 !important;
  font-family: 'Russo One', sans-serif !important;
  font-size: 1.05rem !important;
  letter-spacing: 0.06em !important;
  text-shadow: 0 0 8px rgba(204, 255, 0, 0.25) !important;
}

.cyber-hud-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #888 !important;
}

.cyber-hud-dialog .el-dialog__headerbtn:hover .el-dialog__close {
  color: #ccff00 !important;
}

.cyber-hud-dialog .el-dialog__body {
  background: #1a1a1a !important;
  color: #e0e0e0 !important;
  padding: 20px !important;
}

.cyber-hud-dialog .el-dialog__footer {
  background: #1a1a1a !important;
  border-top: 1px solid #333 !important;
  padding: 12px 20px !important;
}

/* el-table 暗黑覆盖 */
.cyber-hud-dialog .el-table,
.cyber-table {
  background: transparent !important;
  --el-table-header-bg-color: rgba(255, 255, 255, 0.04) !important;
  --el-table-row-hover-bg-color: rgba(204, 255, 0, 0.04) !important;
  --el-table-border-color: rgba(255, 255, 255, 0.06) !important;
  --el-table-text-color: #d0d0d0 !important;
  --el-table-header-text-color: #ccff00 !important;
}

.cyber-table .el-table__header-wrapper th {
  background: rgba(255, 255, 255, 0.04) !important;
  color: #ccff00 !important;
  font-weight: 600 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08) !important;
}

.cyber-table .el-table__body-wrapper td {
  background: transparent !important;
  color: #d0d0d0 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.04) !important;
}

.cyber-table .el-table__body tr:hover > td {
  background: rgba(204, 255, 0, 0.04) !important;
}

/* el-select 与下拉面板覆盖 */
.cyber-select .el-input__wrapper {
  background: rgba(255, 255, 255, 0.05) !important;
  box-shadow: 0 0 0 1px #444 inset !important;
  border-radius: 6px !important;
}

.cyber-select .el-input__inner {
  color: #e0e0e0 !important;
  background: transparent !important;
}

.cyber-select .el-input__inner::placeholder {
  color: #666 !important;
}

.cyber-select-dropdown {
  background: #1f1f1f !important;
  border: 1px solid #333 !important;
  border-radius: 8px !important;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.5) !important;
}

.cyber-select-dropdown .el-select-dropdown__item {
  color: #c0c0c0 !important;
  background: transparent !important;
}

.cyber-select-dropdown .el-select-dropdown__item.hover,
.cyber-select-dropdown .el-select-dropdown__item:hover {
  background: rgba(204, 255, 0, 0.1) !important;
  color: #ccff00 !important;
}

.cyber-select-dropdown .el-select-dropdown__item.selected {
  background: rgba(204, 255, 0, 0.15) !important;
  color: #ccff00 !important;
  font-weight: 600 !important;
}

.cyber-select-dropdown .el-select-dropdown__list {
  padding: 6px !important;
}

/* el-input / textarea 覆盖 */
.cyber-input .el-input__wrapper,
.cyber-textarea .el-textarea__inner {
  background: rgba(255, 255, 255, 0.05) !important;
  box-shadow: 0 0 0 1px #444 inset !important;
  border-radius: 6px !important;
  color: #e0e0e0 !important;
}

.cyber-textarea .el-textarea__inner {
  padding: 10px 12px !important;
  line-height: 1.5 !important;
}

.cyber-input .el-input__wrapper:hover,
.cyber-textarea .el-textarea__inner:hover {
  box-shadow: 0 0 0 1px #555 inset !important;
}

.cyber-input .el-input__wrapper.is-focus,
.cyber-textarea .el-textarea__inner:focus {
  box-shadow: 0 0 0 1px #ccff00 inset !important;
}

/* input-number 覆盖 */
.cyber-input-number .el-input__wrapper {
  background: rgba(255, 255, 255, 0.05) !important;
  box-shadow: 0 0 0 1px #444 inset !important;
}

.cyber-input-number .el-input-number__decrease,
.cyber-input-number .el-input-number__increase {
  background: rgba(255, 255, 255, 0.06) !important;
  border-color: #444 !important;
  color: #888 !important;
}

.cyber-input-number .el-input-number__decrease:hover,
.cyber-input-number .el-input-number__increase:hover {
  color: #ccff00 !important;
  background: rgba(204, 255, 0, 0.08) !important;
}

/* Message 暗黑样式 */
.cyber-message {
  background: #1a1a1a !important;
  border: 1px solid #ccff00 !important;
  color: #ccff00 !important;
  box-shadow: 0 0 20px rgba(204, 255, 0, 0.15) !important;
}

.cyber-message .el-message__content {
  color: #ccff00 !important;
}
</style>
