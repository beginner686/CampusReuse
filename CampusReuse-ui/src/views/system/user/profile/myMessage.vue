<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Check"
          :disabled="multiple"
          @click="handleRead"
        >标记已读</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
        >删除</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="messageList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="状态" align="center" width="80">
        <template #default="scope">
          <el-badge is-dot class="item" v-if="scope.row.isRead === '0'">
             <span>未读</span>
          </el-badge>
          <span v-else style="color: #909399">已读</span>
        </template>
      </el-table-column>
      <el-table-column label="类型" align="center" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.messageType === '1'">系统通知</el-tag>
          <el-tag v-else-if="scope.row.messageType === '2'" type="success">订单通知</el-tag>
          <el-tag v-else-if="scope.row.messageType === '3'" type="warning">评论通知</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="标题" prop="title" min-width="150" show-overflow-tooltip>
        <template #default="scope">
           <span class="link-type" @click="handleView(scope.row)">{{ scope.row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column label="内容" prop="content" min-width="200" show-overflow-tooltip>
        <template #default="scope">
           <span style="cursor: pointer" @click="handleView(scope.row)">{{ scope.row.content }}</span>
        </template>
      </el-table-column>
      <el-table-column label="时间" prop="createTime" width="160" align="center">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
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
  </div>
</template>

<script setup>
import { listMessage, readMessage, delMessage } from "@/api/market/message"

const { proxy } = getCurrentInstance()
const router = useRouter()

const loading = ref(true)
const messageList = ref([])
const total = ref(0)
const ids = ref([])
const multiple = ref(true)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  isRead: undefined
})

/** 查询消息列表 */
function getList() {
  loading.value = true
  listMessage(queryParams).then(response => {
    messageList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.messageId)
  multiple.value = !selection.length
}

/** 查看详情并跳转 */
function handleView(row) {
  // 标记已读
  if (row.isRead === '0') {
    readMessage(row.messageId).then(() => {
      row.isRead = '1'
      // 触发全局未读数更新（需结合全局状态，这里暂时略过）
    })
  }

  // 根据类型跳转
  if (row.messageType === '2' && row.targetId) {
    // 订单详情，假设路由是 /market/order/detail/:orderId
    // 实际上订单详情页面可能还未开发完善，这里先保留逻辑
    // router.push('/market/order/detail/' + row.targetId)
    proxy.$modal.msgSuccess("跳转到订单详情: " + row.targetId)
  } else if (row.messageType === '3' && row.targetId) {
    // 商品详情与评论，带上 anchor 参数方便定位
    router.push({
      path: '/mall/detail/' + row.targetId,
      query: { action: 'comment' }
    })
  } else {
    // 系统通知，仅弹窗显示
    proxy.$alert(row.content, row.title, {
      confirmButtonText: '确定'
    })
  }
}

/** 标记已读 */
function handleRead() {
  const messageIds = ids.value.join(",")
  readMessage(messageIds).then(() => {
    getList()
    proxy.$modal.msgSuccess("标记成功")
  })
}

/** 删除消息 */
function handleDelete(row) {
  const messageIds = row.messageId || ids.value.join(",")
  proxy.$modal.confirm('确认要删除选中的消息吗？').then(function() {
    return delMessage(messageIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>
