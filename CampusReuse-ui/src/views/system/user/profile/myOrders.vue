<template>
  <div class="my-orders-container">
    <!-- 角色筛选 -->
    <div class="filter-bar">
      <el-radio-group v-model="roleType" @change="handleRoleChange">
        <el-radio-button label="all">全部</el-radio-button>
        <el-radio-button label="buyer">我买的</el-radio-button>
        <el-radio-button label="seller">我卖的</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 订单列表 -->
    <el-table v-loading="loading" :data="orderList" style="width: 100%">
      <el-table-column label="商品名称" prop="goodsTitle" min-width="180" show-overflow-tooltip />
      <el-table-column label="交易对象" width="120" align="center">
        <template #default="scope">
          <span v-if="scope.row.buyerId == userStore.id">{{ scope.row.sellerNickName }}</span>
          <span v-else>{{ scope.row.buyerNickName }}</span>
        </template>
      </el-table-column>
      <el-table-column label="交易角色" width="80" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.buyerId == userStore.id" type="success" size="small">买家</el-tag>
          <el-tag v-else type="warning" size="small">卖家</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="交易状态" prop="orderStatus" width="100" align="center">
        <template #default="scope">
          <dict-tag :options="market_order_status" :value="scope.row.orderStatus" />
        </template>
      </el-table-column>
      <el-table-column label="交易时间" prop="createTime" width="160" align="center" />
      <el-table-column label="操作" width="150" align="center" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <el-empty v-if="!loading && orderList.length === 0" description="暂无交易记录" />

    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script setup name="MyOrders">
import { listOrder, delOrder } from "@/api/market/order"
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const orderList = ref([])
const total = ref(0)
const roleType = ref('all')  // all | buyer | seller
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  buyerId: null,
  sellerId: null
})

// 订单状态字典
const { market_order_status } = proxy.useDict("market_order_status")

/** 查询我的订单列表 */
function getList() {
  loading.value = true
  const userId = userStore.id
  // 根据角色类型设置查询参数
  if (roleType.value === 'buyer') {
    queryParams.value.buyerId = userId
    queryParams.value.sellerId = null
  } else if (roleType.value === 'seller') {
    queryParams.value.buyerId = null
    queryParams.value.sellerId = userId
  } else {
    // 全部订单：买家或卖家都是当前用户
    queryParams.value.buyerId = userId
    queryParams.value.sellerId = userId
  }
  
  listOrder(queryParams.value).then(response => {
    orderList.value = response.rows
    total.value = response.total
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 角色筛选变化 */
function handleRoleChange() {
  queryParams.value.pageNum = 1
  getList()
}

/** 查看订单详情 */
function handleView(row) {
  router.push('/market/order/detail/' + row.orderId)
}

/** 删除订单 */
function handleDelete(row) {
  proxy.$modal.confirm('确定要删除该订单吗？').then(() => {
    return delOrder(row.orderId)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.my-orders-container {
  padding: 10px 0;
}
.filter-bar {
  margin-bottom: 15px;
}
</style>
