<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商品ID" prop="goodsId" v-show="activeTab === 'goods'">
        <el-input
          v-model="queryParams.goodsId"
          placeholder="请输入商品ID"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="求购ID" prop="demandId" v-show="activeTab === 'demand'">
        <el-input
          v-model="queryParams.demandId"
          placeholder="请输入求购ID"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-tabs v-model="activeTab" @tab-click="handleTabClick" class="mb10">
      <el-tab-pane label="商品评论" name="goods"></el-tab-pane>
      <el-tab-pane label="求购留言" name="demand"></el-tab-pane>
    </el-tabs>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['market:comment:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['market:comment:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <!-- 主评论表格 -->
    <el-table v-loading="loading" :data="commentList" @selection-change="handleSelectionChange" row-key="commentId">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="activeTab === 'goods' ? '商品ID' : '求购ID'" align="center" width="80">
        <template #default="scope">
          <span v-if="activeTab === 'goods'">{{ scope.row.goodsId }}</span>
          <span v-else>{{ scope.row.demandId }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="activeTab === 'goods' ? '商品标题' : '求购标题'" align="center" :show-overflow-tooltip="true" min-width="120">
        <template #default="scope">
          <span>{{ activeTab === 'goods' ? scope.row.goodsTitle : scope.row.demandTitle }}</span>
        </template>
      </el-table-column>
      <el-table-column label="评论用户" align="center" prop="userNickName" width="100" />
      <el-table-column label="评论内容" align="center" prop="content" :show-overflow-tooltip="true" min-width="200" />
      <el-table-column label="回复数" align="center" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.replyCount > 0" type="primary" size="small">{{ scope.row.replyCount }}</el-tag>
          <span v-else class="text-muted">0</span>
        </template>
      </el-table-column>
      <el-table-column label="评论时间" align="center" prop="createTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button 
            v-if="scope.row.replyCount > 0" 
            link 
            :type="expandedRows[scope.row.commentId] ? 'warning' : 'success'" 
            :icon="expandedRows[scope.row.commentId] ? 'ArrowUp' : 'ArrowDown'" 
            @click="handleToggleExpand(scope.row)"
          >{{ expandedRows[scope.row.commentId] ? '收起' : '展开' }}</el-button>
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['market:comment:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 子回复展开区域 -->
    <template v-for="comment in commentList" :key="'reply-' + comment.commentId">
      <div v-if="expandedRows[comment.commentId]" class="reply-container">
        <div class="reply-header">
          <el-icon><ChatDotRound /></el-icon>
          <span>「{{ comment.userNickName }}」的评论回复（共 {{ comment.replyCount }} 条）</span>
        </div>
        <div v-loading="replyLoading[comment.commentId]" class="reply-content">
          <el-timeline v-if="replyData[comment.commentId] && replyData[comment.commentId].length > 0">
            <el-timeline-item 
              v-for="reply in replyData[comment.commentId]" 
              :key="reply.commentId"
              :timestamp="parseTime(reply.createTime)"
              placement="top"
            >
              <el-card shadow="hover" class="reply-card">
                <div class="reply-user">
                  <el-avatar :size="24" :src="reply.userAvatar || defaultAvatar">{{ reply.userNickName?.charAt(0) }}</el-avatar>
                  <span class="reply-user-name">{{ reply.userNickName }}</span>
                  <span v-if="reply.replyUserNickName" class="reply-to">
                    回复 <el-tag size="small" type="info">@{{ reply.replyUserNickName }}</el-tag>
                  </span>
                </div>
                <div class="reply-text">{{ reply.content }}</div>
                <div class="reply-actions">
                  <el-button link type="danger" size="small" @click="handleDeleteReply(reply)">删除</el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无回复" :image-size="60" />
        </div>
      </div>
    </template>
    
    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 查看评论详情对话框 -->
    <el-dialog title="评论详情" v-model="viewOpen" width="600px" append-to-body>
      <el-descriptions :column="1" border>
        <el-descriptions-item :label="activeTab === 'goods' ? '商品标题' : '求购标题'">
          {{ activeTab === 'goods' ? viewForm.goodsTitle : viewForm.demandTitle }}
        </el-descriptions-item>
        <el-descriptions-item label="评论用户">{{ viewForm.userNickName }}</el-descriptions-item>
        <el-descriptions-item label="评论内容">{{ viewForm.content }}</el-descriptions-item>
        <el-descriptions-item label="评分" v-if="viewForm.rating">
          <el-rate v-model="viewForm.rating" disabled />
        </el-descriptions-item>
        <el-descriptions-item label="回复数量">{{ viewForm.replyCount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="评论时间">{{ parseTime(viewForm.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewOpen = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MarketComment">
import { listMainComment, listReplyComment, getComment, delComment } from "@/api/market/comment"
import { ChatDotRound } from '@element-plus/icons-vue'

const { proxy } = getCurrentInstance()

const commentList = ref([])
const activeTab = ref('goods')
const viewOpen = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)

const viewForm = ref({})
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 展开状态管理
const expandedRows = ref({})
// 回复数据缓存
const replyData = ref({})
// 回复加载状态
const replyLoading = ref({})

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  goodsId: null,
  demandId: null,
  commentType: 'goods'
})

/** 查询主评论列表 */
function getList() {
  loading.value = true
  // 重置展开状态
  expandedRows.value = {}
  listMainComment(queryParams.value).then(response => {
    commentList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** Tab 切换 */
function handleTabClick(tab) {
  queryParams.value.commentType = tab.props.name
  queryParams.value.goodsId = null
  queryParams.value.demandId = null
  handleQuery()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef")
  queryParams.value.goodsId = null
  queryParams.value.demandId = null
  handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.commentId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 展开/收起回复 */
function handleToggleExpand(row) {
  const commentId = row.commentId
  if (expandedRows.value[commentId]) {
    // 收起
    expandedRows.value[commentId] = false
  } else {
    // 展开
    expandedRows.value[commentId] = true
    // 如果还没加载过回复数据，则加载
    if (!replyData.value[commentId]) {
      loadReplyData(commentId)
    }
  }
}

/** 加载子回复数据 */
function loadReplyData(parentId) {
  replyLoading.value[parentId] = true
  listReplyComment(parentId).then(response => {
    replyData.value[parentId] = response.data || []
    replyLoading.value[parentId] = false
  }).catch(() => {
    replyLoading.value[parentId] = false
  })
}

/** 查看详情 */
function handleView(row) {
  getComment(row.commentId).then(response => {
    viewForm.value = response.data
    viewForm.value.replyCount = row.replyCount
    viewOpen.value = true
  })
}

/** 删除主评论 */
function handleDelete(row) {
  const _ids = row.commentId || ids.value
  proxy.$modal.confirm('是否确认删除评论编号为"' + _ids + '"的数据项？').then(function() {
    return delComment(_ids)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 删除子回复 */
function handleDeleteReply(reply) {
  proxy.$modal.confirm('是否确认删除该回复？').then(function() {
    return delComment(reply.commentId)
  }).then(() => {
    // 重新加载该主评论的回复
    loadReplyData(reply.parentId)
    // 更新主评论的回复数量
    const mainComment = commentList.value.find(c => c.commentId === reply.parentId)
    if (mainComment && mainComment.replyCount > 0) {
      mainComment.replyCount--
    }
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('market/comment/export', {
    ...queryParams.value
  }, `comment_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.reply-container {
  background: #f5f7fa;
  border-left: 4px solid #409eff;
  margin: 10px 0 20px 55px;
  padding: 15px;
  border-radius: 4px;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
  margin-bottom: 15px;
  font-weight: 500;
}

.reply-content {
  min-height: 80px;
}

.reply-card {
  margin-bottom: 0;
}

.reply-card :deep(.el-card__body) {
  padding: 12px 15px;
}

.reply-user {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.reply-user-name {
  font-weight: 500;
  color: #303133;
}

.reply-to {
  font-size: 12px;
  color: #909399;
}

.reply-text {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 8px;
}

.reply-actions {
  text-align: right;
}

.text-muted {
  color: #c0c4cc;
}

:deep(.el-timeline-item__wrapper) {
  padding-left: 20px;
}

:deep(.el-timeline-item__timestamp) {
  font-size: 12px;
}
</style>
