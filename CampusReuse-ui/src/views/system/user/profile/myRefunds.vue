<template>
  <div class="my-refunds-container">
    <!-- 退款列表 -->
    <el-table v-loading="loading" :data="refundList" style="width: 100%">
      <el-table-column label="订单编号" prop="orderNo" width="180" align="center" />

      <el-table-column label="身份" width="100" align="center">
        <template #default="scope">
           <el-tag :type="scope.row.buyerId === userStore.id ? 'success' : 'warning'">
              {{ scope.row.buyerId === userStore.id ? '我的申请' : '待我处理' }}
           </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column label="商品名称" prop="goodsTitle" min-width="180" show-overflow-tooltip />
      
      <el-table-column label="退款类型" width="100" align="center">
        <template #default="scope">
           <!-- 暂时没有专门的type字段，根据 status 判断或者默认为退货退款 -->
           <el-tag effect="plain" type="info">{{ scope.row.orderStatus === '5' ? '退款中' : '已退款' }}</el-tag>
        </template>
      </el-table-column>
      
      <el-table-column label="退款金额" width="120" align="center">
        <template #default="scope">
           <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.totalAmount }}</span>
        </template>
      </el-table-column>
      
      <el-table-column label="当前状态" prop="orderStatus" width="100" align="center">
        <template #default="scope">
           <el-tag v-if="scope.row.orderStatus === '5'" type="warning">处理中</el-tag>
           <el-tag v-else-if="scope.row.orderStatus === '6'" type="success">退款成功</el-tag>
           <el-tag v-else type="info">{{ scope.row.orderStatus }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="申请时间" prop="createTime" width="160" align="center" />
      
      <el-table-column label="操作" width="150" align="center" fixed="right">
        <template #default="scope">
           <el-button link type="primary" @click="handleView(scope.row)">查看详情</el-button>
            <el-button 
             v-if="scope.row.orderStatus === '5' && scope.row.buyerId === userStore.id" 
             link 
             type="warning" 
             @click="handleCancel(scope.row)"
           >
             撤销申请
           </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <el-empty v-if="!loading && refundList.length === 0" description="暂无售后记录" />
  </div>
</template>

<script setup name="MyRefunds">
import { ref, onMounted, getCurrentInstance } from 'vue'
import { useRouter } from 'vue-router'
import { listOrder, cancelOrder } from "@/api/market/order"
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const refundList = ref([])

// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  buyerId: userStore.id,
  sellerId: userStore.id, // 同时查询买家或卖家是我的记录
  params: {
    isRefundQuery: true // 仅查询售后订单 (5=退款中, 6=已退款)
  }
})

function getList() {
  loading.value = true
  listOrder(queryParams.value).then(response => {
    refundList.value = response.rows
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

function handleView(row) {
  // 跳转到订单详情页
  router.push('/market/order/detail/' + row.orderId)
}

function handleCancel(row) {
  proxy.$modal.prompt('请输入撤销原因', '撤销申请', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
  }).then(({ value }) => {
    // 这里如果后端没有专门的“撤销”状态，可能需要变更为“已完成”或者其他逻辑
    // 假设调用 updateOrder 或 cancelOrder 变更为正常状态？
    // 暂时不做实际变更，或者根据业务逻辑实现
    // 如果要“撤销申请”，通常意味着回到“已完成”或者“待收货”状态，视业务而定
    // 暂时用 cancelOrder 模拟或仅仅提示
     proxy.$modal.msgWarning("暂未实现撤销接口逻辑，需后端支持还原状态")
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.my-refunds-container {
  padding: 10px 0;
}
</style>
