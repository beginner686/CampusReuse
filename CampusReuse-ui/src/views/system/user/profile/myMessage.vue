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
          <dict-tag :options="message" :value="scope.row.messageType" />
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
const { message } = proxy.useDict("message")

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
      // 触发全局未读数更新
      window.dispatchEvent(new CustomEvent('unread-update'))
    })
  }

  // 根据类型跳转 (0=商品消息, 1=求购消息, 2=公告消息)
  // 兼容旧数据: 3=商品评论, 4=求购评论, 2=旧订单
  const type = row.messageType;
  
  if (type === '0') {
      // 商品消息，可能是订单或评论
      if (row.title.includes('订单') || row.content.includes('订单')) {
          proxy.$modal.msgSuccess("跳转到订单详情: " + row.targetId)
      } else {
          router.push({
            path: '/mall/detail/' + row.targetId,
            query: { action: 'comment' }
          })
      }
  } else if (type === '1') {
      // 求购消息
      router.push({
        path: '/market/demand',
        query: { highlightId: row.targetId }
      })
  } else if (type === '2') {
     // 公告消息 (及旧订单数据，如果旧订单是2，会在这里弹窗显示)
     // 为兼容旧订单，尝试判断是否有targetId且标题含订单
     if (row.targetId && (row.title.includes('订单') || row.content.includes('订单'))) {
          proxy.$modal.msgSuccess("跳转到订单详情: " + row.targetId)
     } else {
          proxy.$alert(row.content, row.title, {
            confirmButtonText: '确定'
          })
     }
  } else if (type === '3') {
     // 旧商品评论
      router.push({
        path: '/mall/detail/' + row.targetId,
        query: { action: 'comment' }
      })
  } else if (type === '4') {
     // 旧求购评论
      router.push({
        path: '/market/demand',
        query: { highlightId: row.targetId }
      })
  } else {
    // 其他系统通知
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
    window.dispatchEvent(new CustomEvent('unread-update'))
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
    window.dispatchEvent(new CustomEvent('unread-update'))
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>
