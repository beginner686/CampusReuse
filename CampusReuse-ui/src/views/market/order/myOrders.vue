<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的订单</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all"></el-tab-pane>
        <el-tab-pane label="待付款" name="0"></el-tab-pane>
        <el-tab-pane label="待发货" name="1"></el-tab-pane>
        <el-tab-pane label="待收货" name="2"></el-tab-pane>
        <el-tab-pane label="已完成" name="3"></el-tab-pane>
        <el-tab-pane label="已取消" name="4"></el-tab-pane>
      </el-tabs>

      <el-table v-loading="loading" :data="orderList" style="margin-top: 20px">
        <el-table-column label="订单编号" prop="orderNo" width="180" />
        <el-table-column label="商品" width="300">
          <template #default="scope">
            <div class="goods-cell">
              <el-image
                :src="scope.row.goodsImage || '/src/assets/images/no-image.png'"
                fit="cover"
                style="width: 60px; height: 60px; border-radius: 4px"
              />
              <div class="goods-title">{{ scope.row.goodsTitle }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数量" align="center" prop="quantity" width="80" />
        <el-table-column label="订单金额" align="center" prop="totalAmount" width="120">
          <template #default="scope">
            <span class="amount">¥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" align="center" prop="orderStatus" width="120">
          <template #default="scope">
            <el-tag v-if="scope.row.orderStatus === '0'" type="warning">待付款</el-tag>
            <el-tag v-else-if="scope.row.orderStatus === '1'" type="info">待发货</el-tag>
            <el-tag v-else-if="scope.row.orderStatus === '2'" type="primary">待收货</el-tag>
            <el-tag v-else-if="scope.row.orderStatus === '3'" type="success">已完成</el-tag>
            <el-tag v-else-if="scope.row.orderStatus === '4'" type="info">已取消</el-tag>
            <el-tag v-else-if="scope.row.orderStatus === '5'" type="warning">退款中</el-tag>
            <el-tag v-else type="danger">已退款</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" width="160">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="handleView(scope.row)">查看详情</el-button>
            <el-button
              v-if="scope.row.orderStatus === '0'"
              link
              type="primary"
              @click="handlePay(scope.row)"
            >立即支付</el-button>
            <el-button
              v-if="scope.row.orderStatus === '0'"
              link
              type="danger"
              @click="handleCancel(scope.row)"
            >取消订单</el-button>
            <el-button
              v-if="scope.row.orderStatus === '2'"
              link
              type="success"
              @click="handleConfirmReceive(scope.row)"
            >确认收货</el-button>
            <el-button
              v-if="scope.row.orderStatus === '3'"
              link
              type="primary"
              @click="handleComment(scope.row)"
            >评价</el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>
  </div>
</template>

<script setup name="MyOrders">
import { listOrder, getOrder, payOrder, cancelOrder, confirmReceive } from "@/api/market/order"

const { proxy } = getCurrentInstance()

const orderList = ref([])
const loading = ref(true)
const activeTab = ref('all')
const total = ref(0)

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    orderStatus: null
  }
})

const { queryParams } = toRefs(data)

/** 查询订单列表 */
function getList() {
  loading.value = true
  // 只查询当前用户的订单（后端会自动过滤）
  listOrder(queryParams.value).then(response => {
    orderList.value = response.rows || []
    total.value = response.total
    loading.value = false
  })
}

/** 切换标签 */
function handleTabChange(tab) {
  if (tab === 'all') {
    queryParams.value.orderStatus = null
  } else {
    queryParams.value.orderStatus = tab
  }
  queryParams.value.pageNum = 1
  getList()
}

/** 查看详情 */
function handleView(row) {
  getOrder(row.orderId).then(response => {
    proxy.$modal.msgSuccess("订单编号: " + response.data.orderNo)
    // 可以打开详情对话框
  })
}

/** 支付订单 */
function handlePay(row) {
  proxy.$modal.confirm('确认支付订单"' + row.orderNo + '"吗？').then(function() {
    return payOrder(row.orderId, '支付宝')
  }).then(() => {
    proxy.$modal.msgSuccess("支付成功")
    getList()
  }).catch(() => {})
}

/** 取消订单 */
function handleCancel(row) {
  proxy.$modal.prompt('请输入取消原因', '取消订单', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S/,
    inputErrorMessage: '取消原因不能为空'
  }).then(({ value }) => {
    return cancelOrder(row.orderId, value)
  }).then(() => {
    proxy.$modal.msgSuccess("订单已取消")
    getList()
  }).catch(() => {})
}

/** 确认收货 */
function handleConfirmReceive(row) {
  proxy.$modal.confirm('确认已收到商品吗？').then(function() {
    return confirmReceive(row.orderId)
  }).then(() => {
    proxy.$modal.msgSuccess("确认收货成功")
    getList()
  }).catch(() => {})
}

/** 评价 */
function handleComment(row) {
  proxy.$modal.msgInfo("评价功能，跳转到评价页面")
  // router.push('/market/comment/add?orderId=' + row.orderId)
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.card-header {
  font-size: 18px;
  font-weight: bold;
}

.goods-cell {
  display: flex;
  align-items: center;
  gap: 15px;

  .goods-title {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.amount {
  font-size: 16px;
  color: #f56c6c;
  font-weight: bold;
}
</style>


