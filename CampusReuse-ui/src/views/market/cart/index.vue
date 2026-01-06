<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>购物车</span>
          <el-button type="danger" size="small" @click="handleClearCart" :disabled="cartList.length === 0">清空购物车</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="cartList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="商品" width="300">
          <template #default="scope">
            <div class="goods-cell">
              <el-image
                :src="scope.row.goodsImage || '/src/assets/images/no-image.png'"
                fit="cover"
                style="width: 80px; height: 80px; border-radius: 4px"
              />
              <div class="goods-info">
                <div class="goods-title">{{ scope.row.goodsTitle }}</div>
                <div class="goods-price">¥{{ scope.row.goodsPrice }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" align="center" prop="goodsPrice" width="100">
          <template #default="scope">
            <span>¥{{ scope.row.goodsPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" align="center" width="150">
          <template #default="scope">
            <el-input-number
              v-model="scope.row.quantity"
              :min="1"
              :max="99"
              @change="handleQuantityChange(scope.row)"
              size="small"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" align="center" width="120">
          <template #default="scope">
            <span class="subtotal">¥{{ (scope.row.goodsPrice * scope.row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="100">
          <template #default="scope">
            <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-footer" v-if="cartList.length > 0">
        <div class="footer-left">
          <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
          <span>已选择 {{ selectedCount }} 件商品</span>
        </div>
        <div class="footer-right">
          <span class="total-info">
            合计：<span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </span>
          <el-button type="primary" size="large" @click="handleCheckout" :disabled="selectedCount === 0">
            结算({{ selectedCount }})
          </el-button>
        </div>
      </div>

      <el-empty v-if="!loading && cartList.length === 0" description="购物车是空的" />
    </el-card>
  </div>
</template>

<script setup name="Cart">
import { listCart, delCart, updateCartQuantity, clearCart } from "@/api/market/cart"
import { createOrder } from "@/api/market/order"

const { proxy } = getCurrentInstance()
const router = useRouter()

const cartList = ref([])
const loading = ref(true)
const selectAll = ref(false)
const selectedItems = ref([])

/** 查询购物车列表 */
function getList() {
  loading.value = true
  listCart({}).then(response => {
    cartList.value = response.rows || []
    loading.value = false
  })
}

// 多选框选中数据
function handleSelectionChange(selection) {
  selectedItems.value = selection
  selectAll.value = selection.length === cartList.value.length && cartList.value.length > 0
}

// 全选/取消全选
function handleSelectAll(val) {
  // 这里需要实现全选逻辑
  proxy.$modal.msgInfo("全选功能开发中")
}

// 计算选中数量
const selectedCount = computed(() => {
  return selectedItems.value.length
})

// 计算总价
const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    return sum + (item.goodsPrice * item.quantity)
  }, 0)
})

/** 更新数量 */
function handleQuantityChange(row) {
  updateCartQuantity(row.cartId, row.quantity).then(() => {
    proxy.$modal.msgSuccess("更新成功")
  })
}

/** 删除商品 */
function handleDelete(row) {
  proxy.$modal.confirm('确认要删除该商品吗？').then(function() {
    return delCart(row.cartId)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 清空购物车 */
function handleClearCart() {
  proxy.$modal.confirm('确认要清空购物车吗？').then(function() {
    return clearCart()
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("清空成功")
  }).catch(() => {})
}

/** 结算 */
function handleCheckout() {
  if (selectedItems.value.length === 0) {
    proxy.$modal.msgWarning("请选择要结算的商品")
    return
  }
  
  // 批量创建订单或跳转到结算页面
  proxy.$modal.msgInfo("结算功能开发中，将跳转到订单确认页面")
  // router.push('/market/order/checkout')
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.goods-cell {
  display: flex;
  align-items: center;
  gap: 15px;

  .goods-info {
    flex: 1;

    .goods-title {
      font-size: 14px;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .goods-price {
      font-size: 16px;
      color: #f56c6c;
      font-weight: bold;
    }
  }
}

.subtotal {
  font-size: 16px;
  color: #f56c6c;
  font-weight: bold;
}

.cart-footer {
  margin-top: 20px;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 4px;
  display: flex;
  justify-content: space-between;
  align-items: center;

  .footer-left {
    display: flex;
    align-items: center;
    gap: 20px;
  }

  .footer-right {
    display: flex;
    align-items: center;
    gap: 20px;

    .total-info {
      font-size: 16px;

      .total-price {
        font-size: 24px;
        color: #f56c6c;
        font-weight: bold;
      }
    }
  }
}
</style>


