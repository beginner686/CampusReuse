<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商品ID" prop="goodsId">
        <el-input
          v-model="queryParams.goodsId"
          placeholder="请输入商品ID"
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

    <el-table v-loading="loading" :data="commentList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column :label="activeTab === 'goods' ? '商品ID' : '求购ID'" align="center" width="80">
        <template #default="scope">
          <span v-if="activeTab === 'goods'">{{ scope.row.goodsId }}</span>
          <span v-else>{{ scope.row.demandId }}</span>
        </template>
      </el-table-column>
      <el-table-column label="用户ID" align="center" prop="userId" width="80" />
      <el-table-column :label="activeTab === 'goods' ? '商品标题' : '求购标题'" align="center" :show-overflow-tooltip="true" min-width="150">
        <template #default="scope">
          <span>{{ activeTab === 'goods' ? scope.row.goodsTitle : scope.row.demandTitle }}</span>
        </template>
      </el-table-column>
      <el-table-column label="用户" align="center" prop="userNickName" width="100" />
      <el-table-column label="评论内容" align="center" prop="content" :show-overflow-tooltip="true" min-width="200" />


      <el-table-column label="评论时间" align="center" prop="createTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['market:comment:remove']">删除</el-button>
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

    <!-- 查看评论详情对话框 -->
    <el-dialog title="评论详情" v-model="viewOpen" width="600px" append-to-body>
      <el-descriptions :column="1" border>
        <el-descriptions-item :label="activeTab === 'goods' ? '商品标题' : '求购标题'">
          {{ activeTab === 'goods' ? viewForm.goodsTitle : viewForm.demandTitle }}
        </el-descriptions-item>
        <el-descriptions-item label="评论用户">{{ viewForm.userNickName }}</el-descriptions-item>

        <el-descriptions-item label="评论内容">{{ viewForm.content }}</el-descriptions-item>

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
import { listComment, getComment, delComment } from "@/api/market/comment"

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

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  goodsId: null,
  commentType: 'goods'
})

/** 查询评论列表 */
function getList() {
  loading.value = true
  listComment(queryParams.value).then(response => {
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
  handleQuery()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef")
  handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.commentId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 查看详情 */
function handleView(row) {
  getComment(row.commentId).then(response => {
    viewForm.value = response.data
    viewOpen.value = true
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.commentId || ids.value
  proxy.$modal.confirm('是否确认删除评论编号为"' + _ids + '"的数据项？').then(function() {
    return delComment(_ids)
  }).then(() => {
    getList()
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


