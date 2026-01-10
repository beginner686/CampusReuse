<template>
  <div class="my-cart-container">
    <!-- 购物车列表 -->
    <div class="cart-list" v-if="cartList.length > 0">
      <div 
        v-for="item in cartList" 
        :key="item.cartId" 
        class="cart-item-card"
        :class="{ 'is-checked': item.checked }"
      >
        <!-- 左侧：多选框 -->
        <div class="cart-checkbox">
          <el-checkbox v-model="item.checked" @change="handleItemCheck" />
        </div>
        
        <!-- 中间：商品信息 -->
        <div class="cart-content">
          <div class="goods-image" @click="goToDetail(item.goodsId)">
            <el-image 
              v-if="item.goodsImage"
              :key="item.cartId + '-' + item.goodsImage"
              :src="getImageUrl(item.goodsImage)" 
              fit="cover"
            >
              <template #error>
                <div class="image-placeholder">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div v-else class="image-placeholder">
              <el-icon><Picture /></el-icon>
            </div>
          </div>
          
          <div class="goods-info">
            <div class="goods-title" @click="goToDetail(item.goodsId)">
              {{ item.goodsTitle }}
            </div>
            <div class="seller-info">
              <el-avatar :size="20" :src="getImageUrl(item.sellerAvatar)">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="seller-name">{{ item.sellerNickName }}</span>
            </div>
            <div class="goods-status">
              <el-tag 
                :type="item.goodsStatus === '0' ? 'success' : 'info'" 
                size="small"
              >
                {{ item.goodsStatus === '0' ? '在售' : item.goodsStatus === '1' ? '已售' : '下架' }}
              </el-tag>
            </div>
          </div>
        </div>
        
        <!-- 右侧：价格与操作 -->
        <div class="cart-actions">
          <div class="goods-price">¥{{ item.goodsPrice }}</div>
          <div class="action-buttons">
            <el-tooltip content="移入收藏" placement="top">
              <el-button 
                :icon="Star" 
                circle 
                size="small"
                @click="handleMoveToFavorite(item)"
              />
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button 
                :icon="Delete" 
                circle 
                size="small" 
                type="danger"
                @click="handleDelete(item)"
              />
            </el-tooltip>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div v-else class="empty-state">
      <el-empty description="购物车空空如也~">
        <template #image>
          <div class="empty-icon">🛒</div>
        </template>
        <el-button type="primary" round @click="goShopping">
          去逛逛
        </el-button>
      </el-empty>
    </div>
    
    <!-- 底部结算栏 -->
    <div class="checkout-bar" v-if="cartList.length > 0">
      <div class="bar-left">
        <el-checkbox 
          v-model="isAllChecked" 
          :indeterminate="isIndeterminate"
          @change="handleCheckAll"
        >
          全选
        </el-checkbox>
        <span class="selected-count">已选 {{ selectedCount }} 件</span>
      </div>
      <div class="bar-right">
        <span class="total-label">合计：</span>
        <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
        <el-button 
          type="primary" 
          round 
          size="large"
          :disabled="selectedCount === 0"
          @click="handleCheckout"
        >
          去结算
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Picture, User, Star, Delete } from '@element-plus/icons-vue'
import { listCart, delCart } from '@/api/market/cart'
import { toggleFavorite } from '@/api/market/favorite'

const router = useRouter()

// 购物车列表
const cartList = ref([])
const loading = ref(false)

// 获取图片完整URL
function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  // 如果路径以 /profile 开头，说明是上传的文件，直接拼接 base API
  if (path.startsWith('/profile')) {
    return import.meta.env.VITE_APP_BASE_API + path
  }
  // 否则默认添加 base API 前缀
  return import.meta.env.VITE_APP_BASE_API + path
}

// 加载购物车数据
async function loadCartList() {
  loading.value = true
  try {
    const res = await listCart()
    console.log('购物车原始数据:', res.rows) // 调试：查看 goodsImage 字段
    // 调试：逐项打印 goodsImage
    if (res.rows && res.rows.length > 0) {
      res.rows.forEach((item, i) => {
        console.log(`商品${i} goodsImage:`, item.goodsImage, '-> URL:', getImageUrl(item.goodsImage))
      })
    }
    // 为每项添加checked属性
    cartList.value = (res.rows || []).map(item => ({
      ...item,
      checked: false
    }))
  } catch (error) {
    console.error('加载购物车失败:', error)
  } finally {
    loading.value = false
  }
}

// 计算属性：选中数量
const selectedCount = computed(() => {
  return cartList.value.filter(item => item.checked).length
})

// 计算属性：总价
const totalPrice = computed(() => {
  return cartList.value
    .filter(item => item.checked)
    .reduce((sum, item) => sum + parseFloat(item.goodsPrice || 0), 0)
})

// 计算属性：是否全选
const isAllChecked = computed({
  get() {
    return cartList.value.length > 0 && cartList.value.every(item => item.checked)
  },
  set(val) {
    cartList.value.forEach(item => {
      item.checked = val
    })
  }
})

// 计算属性：半选状态
const isIndeterminate = computed(() => {
  const checkedCount = selectedCount.value
  return checkedCount > 0 && checkedCount < cartList.value.length
})

// 处理单项选中
function handleItemCheck() {
  // 触发响应式更新
}

// 全选/取消全选
function handleCheckAll(val) {
  cartList.value.forEach(item => {
    item.checked = val
  })
}

// 跳转到商品详情
function goToDetail(goodsId) {
  router.push(`/mall/detail/${goodsId}`)
}

// 去逛逛
function goShopping() {
  router.push('/market/goods/list')
}

// 移入收藏
async function handleMoveToFavorite(item) {
  try {
    await toggleFavorite({ goodsId: item.goodsId })
    await delCart(item.cartId)
    ElMessage.success('已移入收藏')
    loadCartList()
  } catch (error) {
    console.error('移入收藏失败:', error)
  }
}

// 删除商品
function handleDelete(item) {
  ElMessageBox.confirm(
    `确定要删除「${item.goodsTitle}」吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await delCart(item.cartId)
      ElMessage.success('删除成功')
      loadCartList()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

// 去结算
function handleCheckout() {
  const selectedItems = cartList.value.filter(item => item.checked)
  if (selectedItems.length === 0) {
    ElMessage.warning('请先选择商品')
    return
  }
  // 跳转到结算页面（暂时跳转到第一个商品详情页）
  if (selectedItems.length === 1) {
    router.push(`/mall/detail/${selectedItems[0].goodsId}`)
  } else {
    ElMessage.info('批量结算功能开发中，请逐个购买')
  }
}

onMounted(() => {
  loadCartList()
})
</script>

<style scoped>
.my-cart-container {
  padding-bottom: 80px;
  min-height: 400px;
}

.cart-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.cart-item-card {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.cart-item-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.cart-item-card.is-checked {
  background: linear-gradient(135deg, #f0f9ff 0%, #fff 100%);
  border: 1px solid #409eff;
}

.cart-checkbox {
  margin-right: 16px;
}

.cart-content {
  display: flex;
  flex: 1;
  gap: 16px;
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
}

.goods-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 24px;
}

.goods-info {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  flex: 1;
  min-width: 0;
}

.goods-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}

.goods-title:hover {
  color: #409eff;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #909399;
  font-size: 13px;
}

.seller-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-status {
  margin-top: 4px;
}

.cart-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: space-between;
  margin-left: 16px;
  min-width: 100px;
}

.goods-price {
  font-size: 20px;
  font-weight: 700;
  color: #f56c6c;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

/* 空状态 */
.empty-state {
  padding: 60px 0;
  text-align: center;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
}

/* 底部结算栏 */
.checkout-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: #fff;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  z-index: 100;
}

.bar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.selected-count {
  color: #909399;
  font-size: 14px;
}

.bar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.total-label {
  color: #606266;
  font-size: 14px;
}

.total-price {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c;
}

.bar-right .el-button {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border: none;
  padding: 12px 32px;
  font-size: 16px;
}

.bar-right .el-button:hover {
  background: linear-gradient(135deg, #66b1ff 0%, #409eff 100%);
}
</style>
