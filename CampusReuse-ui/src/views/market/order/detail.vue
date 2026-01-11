<template>
  <div class="app-container" v-loading="loading">
    <el-card v-if="orderInfo" class="order-detail-card">
      <!-- 订单状态条 -->
      <div class="order-status-bar" :class="'status-' + orderInfo.orderStatus">
        <div class="status-icon">
          <el-icon :size="40" v-if="orderInfo.orderStatus === '0'"><Wallet /></el-icon>
          <el-icon :size="40" v-else-if="orderInfo.orderStatus === '1'"><Box /></el-icon>
          <el-icon :size="40" v-else-if="orderInfo.orderStatus === '2'"><Van /></el-icon>
          <el-icon :size="40" v-else-if="orderInfo.orderStatus === '3'"><CircleCheck /></el-icon>
          <el-icon :size="40" v-else-if="orderInfo.orderStatus === '4'"><CircleClose /></el-icon>
          <el-icon :size="40" v-else-if="orderInfo.orderStatus === '5'"><RefreshLeft /></el-icon>
          <el-icon :size="40" v-else><Coin /></el-icon>
        </div>
        <div class="status-text">
          <h2>{{ statusText }}</h2>
          <p>{{ statusDesc }}</p>
        </div>
        <!-- 倒计时显示 -->
        <div class="countdown-box" v-if="orderInfo.orderStatus === '0' && countdown > 0">
          <div class="countdown-label">剩余支付时间</div>
          <div class="countdown-time">
            <span class="countdown-num">{{ countdownMinutes }}</span>
            <span class="countdown-unit">分</span>
            <span class="countdown-num">{{ countdownSeconds }}</span>
            <span class="countdown-unit">秒</span>
          </div>
        </div>
        <div class="countdown-box expired" v-else-if="orderInfo.orderStatus === '0' && countdown <= 0">
          <div class="countdown-label">支付已超时</div>
          <div class="countdown-time">订单将自动取消</div>
        </div>
      </div>

      <el-divider />

      <!-- 订单信息 -->
      <el-row :gutter="20">
        <!-- 商品信息 -->
        <el-col :span="16">
          <div class="section-title">商品信息</div>
          <div class="goods-info">
            <el-image
              v-if="orderInfo.goodsImage"
              :src="getFullImageUrl(orderInfo.goodsImage)"
              fit="cover"
              class="goods-image"
            />
            <div v-else class="goods-image no-image">暂无图片</div>
            <div class="goods-detail">
              <h3 class="goods-title">{{ orderInfo.goodsTitle }}</h3>
              <div class="goods-meta">
                <span>单价：¥{{ orderInfo.price }}</span>
                <span>数量：{{ orderInfo.quantity || 1 }}</span>
              </div>
            </div>
          </div>

          <el-divider />

          <!-- 订单详情 -->
          <div class="section-title">订单详情</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单编号">{{ orderInfo.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ parseTime(orderInfo.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="卖家">{{ orderInfo.sellerNickName }}</el-descriptions-item>
            <el-descriptions-item label="买家">{{ orderInfo.buyerNickName }}</el-descriptions-item>
            <el-descriptions-item label="支付状态">
              <el-tag v-if="orderInfo.payStatus === '0'" type="danger">未支付</el-tag>
              <el-tag v-else type="success">已支付</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="支付方式" v-if="orderInfo.payWay">
              {{ payWayText }}
            </el-descriptions-item>
            <el-descriptions-item label="支付时间" v-if="orderInfo.payTime">
              {{ parseTime(orderInfo.payTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="发货时间" v-if="orderInfo.shipTime">
              {{ parseTime(orderInfo.shipTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="收货时间" v-if="orderInfo.receiveTime">
              {{ parseTime(orderInfo.receiveTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="完成时间" v-if="orderInfo.finishTime">
              {{ parseTime(orderInfo.finishTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="退款原因" v-if="orderInfo.orderStatus === '5' || orderInfo.orderStatus === '6'">
              <span style="color: #f56c6c; font-weight: bold;">{{ orderInfo.refundReason || '未填写' }}</span>
            </el-descriptions-item>
          </el-descriptions>

          <!-- 收货信息 -->
          <div class="section-title" style="margin-top: 20px;">收货信息</div>
          <el-descriptions :column="1" border v-if="orderInfo.receiverName || orderInfo.receiverPhone || orderInfo.receiverAddress">
            <el-descriptions-item label="收货人">{{ orderInfo.receiverName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ maskPhone(orderInfo.receiverPhone) || '-' }}</el-descriptions-item>
            <el-descriptions-item label="收货地址">{{ orderInfo.receiverAddress || '-' }}</el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="暂无收货信息" :image-size="60" />
        </el-col>

        <!-- 价格和操作 -->
        <el-col :span="8">
          <div class="price-summary">
            <div class="price-row">
              <span>商品金额</span>
              <span>¥{{ orderInfo.price }}</span>
            </div>
            <div class="price-row" v-if="orderInfo.quantity > 1">
              <span>数量</span>
              <span>x{{ orderInfo.quantity }}</span>
            </div>
            <el-divider />
            <div class="price-row total">
              <span>实付款</span>
              <span class="price-total">¥{{ orderInfo.totalAmount }}</span>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons">
            <!-- 待付款状态 -->
            <template v-if="orderInfo.orderStatus === '0'">
              <el-button type="primary" size="large" @click="handlePay" style="width: 100%" :disabled="countdown <= 0">
                <el-icon><Wallet /></el-icon> 立即支付
                <span v-if="countdown > 0" class="btn-countdown">({{ countdownMinutes }}:{{ countdownSecondsStr }})</span>
              </el-button>
              <el-button type="danger" plain size="large" @click="handleCancel" style="width: 100%">
                取消订单
              </el-button>
            </template>

            <!-- 待发货状态（卖家操作） -->
            <template v-if="orderInfo.orderStatus === '1' && isSeller">
              <el-button type="primary" size="large" @click="handleShip" style="width: 100%">
                <el-icon><Van /></el-icon> 确认发货
              </el-button>
            </template>

            <!-- 待收货状态（买家操作） -->
            <template v-if="orderInfo.orderStatus === '2' && isBuyer">
              <el-button type="success" size="large" @click="handleReceive" style="width: 100%">
                <el-icon><CircleCheck /></el-icon> 确认收货
              </el-button>
              <el-button type="warning" plain size="large" @click="handleRefund" style="width: 100%">
                申请退款
              </el-button>
            </template>

            <!-- 退款处理状态（卖家操作） -->
            <template v-if="orderInfo.orderStatus === '5' && isSeller">
              <el-button type="success" size="large" @click="handleAgreeRefund" style="width: 100%">
                <el-icon><CircleCheck /></el-icon> 同意退款
              </el-button>
              <el-button type="danger" plain size="large" @click="handleRejectRefund" style="width: 100%">
                <el-icon><CircleClose /></el-icon> 拒绝退款
              </el-button>
            </template>

            <!-- 已完成状态 - 只有买家可以再次购买 -->
            <template v-if="orderInfo.orderStatus === '3' && isBuyer">
              <el-button type="primary" size="large" @click="goToGoods" style="width: 100%">
                再次购买
              </el-button>
            </template>

            <!-- 返回按钮 -->
            <el-button size="large" @click="goBack" style="width: 100%">
              返回
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 支付对话框 -->
    <el-dialog v-model="payDialogVisible" title="选择支付方式" width="400px">
      <el-radio-group v-model="payWay" class="pay-way-group">
        <el-radio-button label="wechat">
          <el-icon><ChatDotRound /></el-icon> 微信支付
        </el-radio-button>
        <el-radio-button label="alipay">
          <el-icon><Wallet /></el-icon> 支付宝
        </el-radio-button>
        <el-radio-button label="cash">
          <el-icon><Coin /></el-icon> 现金支付
        </el-radio-button>
      </el-radio-group>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="payDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmPay">确认支付</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 取消订单对话框 -->
    <el-dialog v-model="cancelDialogVisible" title="取消订单" width="400px">
      <el-form>
        <el-form-item label="取消原因">
          <el-input v-model="cancelReason" type="textarea" :rows="3" placeholder="请输入取消原因（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmCancel">确认取消</el-button>
      </template>
    </el-dialog>

    <!-- 申请退款对话框 -->
    <el-dialog v-model="refundDialogVisible" title="申请退款" width="400px">
      <el-form>
        <el-form-item label="退款原因">
          <el-input v-model="refundReason" type="textarea" :rows="3" placeholder="请输入退款原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="confirmRefund">确认申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="OrderDetail">
import { getOrder, payOrder, cancelOrder, shipOrder, confirmReceive, applyRefund, processRefund } from "@/api/market/order"
import { Wallet, Box, Van, CircleCheck, CircleClose, RefreshLeft, Coin, ChatDotRound } from '@element-plus/icons-vue'
import { maskPhone } from "@/utils/mask"
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const orderInfo = ref(null)
const payDialogVisible = ref(false)
const cancelDialogVisible = ref(false)
const refundDialogVisible = ref(false)
const payWay = ref('wechat')
const cancelReason = ref('')
const refundReason = ref('')

// 倒计时相关 - 10分钟 = 600秒
const PAYMENT_TIMEOUT = 10 * 60 // 10分钟（秒）
const countdown = ref(0)
const countdownTimer = ref(null)

// 图片服务器地址
const baseUrl = import.meta.env.VITE_APP_BASE_API

// 计算属性
const isBuyer = computed(() => {
  return orderInfo.value && orderInfo.value.buyerId == userStore.id
})

const isSeller = computed(() => {
  return orderInfo.value && orderInfo.value.sellerId == userStore.id
})

const statusText = computed(() => {
  const statusMap = {
    '0': '待付款',
    '1': '待发货',
    '2': '待收货',
    '3': '已完成',
    '4': '已取消',
    '5': '退款中',
    '6': '已退款'
  }
  return statusMap[orderInfo.value?.orderStatus] || '未知状态'
})

const statusDesc = computed(() => {
  if (orderInfo.value?.orderStatus === '0') {
    if (countdown.value > 0) {
      return '请在 ' + countdownMinutes.value + ' 分 ' + countdownSeconds.value + ' 秒内完成支付，超时订单将自动取消'
    } else {
      return '支付已超时，订单将自动取消'
    }
  }
  const descMap = {
    '1': '买家已付款，请卖家尽快发货',
    '2': '卖家已发货，请注意查收',
    '3': '交易已完成，感谢您的信任',
    '4': '订单已取消',
    '5': '退款申请处理中，请耐心等待',
    '6': '退款已完成'
  }
  return descMap[orderInfo.value?.orderStatus] || ''
})

const payWayText = computed(() => {
  const payWayMap = {
    'wechat': '微信支付',
    'alipay': '支付宝',
    'cash': '现金支付',
    'other': '其他'
  }
  return payWayMap[orderInfo.value?.payWay] || orderInfo.value?.payWay
})

// 倒计时分钟
const countdownMinutes = computed(() => {
  return Math.floor(countdown.value / 60)
})

// 倒计时秒数
const countdownSeconds = computed(() => {
  return countdown.value % 60
})

// 格式化的秒数（两位数）
const countdownSecondsStr = computed(() => {
  return String(countdownSeconds.value).padStart(2, '0')
})

/** 获取完整图片URL */
function getFullImageUrl(imagePath) {
  if (!imagePath) return ''
  if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
    return imagePath
  }
  return baseUrl + imagePath
}

/** 计算剩余支付时间 */
function calculateCountdown() {
  if (!orderInfo.value || orderInfo.value.orderStatus !== '0') {
    countdown.value = 0
    return
  }
  
  // 解析订单创建时间
  const createTime = new Date(orderInfo.value.createTime).getTime()
  const now = Date.now()
  const expireTime = createTime + PAYMENT_TIMEOUT * 1000
  const remaining = Math.floor((expireTime - now) / 1000)
  
  countdown.value = remaining > 0 ? remaining : 0
}

/** 开始倒计时 */
function startCountdown() {
  // 清除之前的定时器
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
  }
  
  calculateCountdown()
  
  if (countdown.value > 0) {
    countdownTimer.value = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(countdownTimer.value)
        // 倒计时结束，自动取消订单
        handleAutoCancel()
      }
    }, 1000)
  } else if (orderInfo.value?.orderStatus === '0') {
    // 已超时，自动取消
    handleAutoCancel()
  }
}

/** 自动取消订单 */
function handleAutoCancel() {
  if (orderInfo.value && orderInfo.value.orderStatus === '0') {
    cancelOrder(orderInfo.value.orderId, '支付超时自动取消').then(() => {
      proxy.$modal.msgWarning('订单已超时，已自动取消')
      getOrderInfo()
    }).catch(() => {
      // 可能后端已取消，刷新页面
      getOrderInfo()
    })
  }
}

/** 获取订单详情 */
function getOrderInfo() {
  const orderId = route.params.orderId
  loading.value = true
  getOrder(orderId).then(response => {
    orderInfo.value = response.data
    loading.value = false
    // 如果是待付款状态，启动倒计时
    if (orderInfo.value.orderStatus === '0') {
      startCountdown()
    }
  }).catch(() => {
    loading.value = false
    proxy.$modal.msgError('获取订单信息失败')
  })
}

/** 支付订单 */
function handlePay() {
  if (countdown.value <= 0) {
    proxy.$modal.msgError('订单已超时，无法支付')
    return
  }
  payDialogVisible.value = true
}

function confirmPay() {
  payOrder(orderInfo.value.orderId, payWay.value).then(() => {
    proxy.$modal.msgSuccess('支付成功')
    payDialogVisible.value = false
    // 清除倒计时
    if (countdownTimer.value) {
      clearInterval(countdownTimer.value)
    }
    getOrderInfo()
  })
}

/** 取消订单 */
function handleCancel() {
  cancelDialogVisible.value = true
}

function confirmCancel() {
  cancelOrder(orderInfo.value.orderId, cancelReason.value || '买家主动取消').then(() => {
    proxy.$modal.msgSuccess('订单已取消')
    cancelDialogVisible.value = false
    // 清除倒计时
    if (countdownTimer.value) {
      clearInterval(countdownTimer.value)
    }
    getOrderInfo()
  })
}

/** 发货 */
function handleShip() {
  proxy.$modal.confirm('确认已发货？').then(() => {
    shipOrder(orderInfo.value.orderId).then(() => {
      proxy.$modal.msgSuccess('发货成功')
      getOrderInfo()
    })
  }).catch(() => {})
}

/** 确认收货 */
function handleReceive() {
  proxy.$modal.confirm('确认已收到商品？').then(() => {
    confirmReceive(orderInfo.value.orderId).then(() => {
      proxy.$modal.msgSuccess('收货成功，交易完成')
      getOrderInfo()
    })
  }).catch(() => {})
}

/** 申请退款 */
function handleRefund() {
  refundDialogVisible.value = true
}

function confirmRefund() {
  if (!refundReason.value) {
    proxy.$modal.msgWarning('请输入退款原因')
    return
  }
  applyRefund(orderInfo.value.orderId, refundReason.value).then(() => {
    proxy.$modal.msgSuccess('退款申请已提交')
    refundDialogVisible.value = false
    getOrderInfo()
  })
}

/** 同意退款 */
function handleAgreeRefund() {
  proxy.$modal.confirm('确认同意退款吗？同意后订单将取消且款项原路返回。').then(() => {
    processRefund(orderInfo.value.orderId, true).then(() => {
      proxy.$modal.msgSuccess('已同意退款')
      getOrderInfo()
    })
  }).catch(() => {})
}

/** 拒绝退款 */
function handleRejectRefund() {
  proxy.$modal.confirm('确认拒绝该退款申请吗？').then(() => {
    processRefund(orderInfo.value.orderId, false).then(() => {
      proxy.$modal.msgSuccess('已拒绝退款')
      getOrderInfo()
    })
  }).catch(() => {})
}

/** 再次购买 - 跳转到商品详情 */
function goToGoods() {
  if (orderInfo.value.goodsId) {
    router.push('/mall/detail/' + orderInfo.value.goodsId)
  }
}

/** 返回 */
function goBack() {
  router.back()
}

onMounted(() => {
  getOrderInfo()
})

// 组件销毁时清除定时器
onUnmounted(() => {
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
  }
})
</script>

<style scoped lang="scss">
.order-detail-card {
  max-width: 1000px;
  margin: 0 auto;
}

.order-status-bar {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;

  &.status-0 {
    background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  }
  &.status-1 {
    background: linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%);
    color: #333;
  }
  &.status-2 {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
  &.status-3 {
    background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  }
  &.status-4 {
    background: linear-gradient(135deg, #bdc3c7 0%, #2c3e50 100%);
  }
  &.status-5, &.status-6 {
    background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
    color: #333;
  }

  .status-icon {
    margin-right: 20px;
  }

  .status-text {
    flex: 1;
    h2 {
      margin: 0 0 5px 0;
      font-size: 24px;
    }
    p {
      margin: 0;
      opacity: 0.9;
    }
  }

  .countdown-box {
    background: rgba(255, 255, 255, 0.2);
    padding: 15px 25px;
    border-radius: 8px;
    text-align: center;
    backdrop-filter: blur(10px);

    &.expired {
      background: rgba(255, 0, 0, 0.3);
    }

    .countdown-label {
      font-size: 12px;
      opacity: 0.9;
      margin-bottom: 5px;
    }

    .countdown-time {
      font-size: 14px;
      font-weight: bold;

      .countdown-num {
        font-size: 28px;
        font-family: 'Monaco', 'Menlo', monospace;
        margin: 0 2px;
      }

      .countdown-unit {
        font-size: 14px;
        margin: 0 5px 0 2px;
        opacity: 0.8;
      }
    }
  }
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  padding-left: 10px;
  border-left: 3px solid #409eff;
}

.goods-info {
  display: flex;
  gap: 20px;

  .goods-image {
    width: 120px;
    height: 120px;
    border-radius: 8px;
    flex-shrink: 0;

    &.no-image {
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f5f5f5;
      color: #999;
    }
  }

  .goods-detail {
    flex: 1;

    .goods-title {
      font-size: 18px;
      margin: 0 0 10px 0;
      color: #333;
    }

    .goods-meta {
      color: #666;
      span {
        margin-right: 20px;
      }
    }
  }
}

.price-summary {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;

  .price-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 10px;
    color: #666;

    &.total {
      font-size: 18px;
      font-weight: bold;
      color: #333;
    }

    .price-total {
      color: #f56c6c;
      font-size: 24px;
    }
  }
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;

  .btn-countdown {
    margin-left: 8px;
    font-size: 12px;
    opacity: 0.9;
  }
}

.pay-way-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;

  .el-radio-button {
    width: 100%;
    
    :deep(.el-radio-button__inner) {
      width: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
    }
  }
}
</style>
