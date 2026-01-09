<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="求购标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入求购标题"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option label="发布中" value="0" />
          <el-option label="已完成" value="1" />
          <el-option label="已下架" value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['market:demand:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['market:demand:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="demandList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="demandId" width="80" />
      <el-table-column label="求购标题" align="center" prop="title" :show-overflow-tooltip="true" min-width="150" />
      <el-table-column label="期望价格" align="center" prop="budget" width="100">
        <template #default="scope">
          <span v-if="scope.row.budget">¥{{ scope.row.budget }}</span>
          <span v-else>面议</span>
        </template>
      </el-table-column>
      <el-table-column label="发布者" align="center" prop="nickName" width="100" />
      <el-table-column label="联系方式" align="center" prop="contactWay" width="120" :show-overflow-tooltip="true" />
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === '0'" type="success">发布中</el-tag>
          <el-tag v-else-if="scope.row.status === '1'" type="info">已完成</el-tag>
          <el-tag v-else type="danger">已下架</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdateStatus(scope.row)" v-hasPermi="['market:demand:edit']">修改状态</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['market:demand:remove']">删除</el-button>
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

    <!-- 查看详情对话框 -->
    <el-dialog :title="title" v-model="viewOpen" width="600px" append-to-body>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="求购标题">{{ viewForm.title }}</el-descriptions-item>
        <el-descriptions-item label="期望价格">{{ viewForm.budget ? '¥' + viewForm.budget : '面议' }}</el-descriptions-item>
        <el-descriptions-item label="详细描述">{{ viewForm.description }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ viewForm.contactWay }}</el-descriptions-item>
        <el-descriptions-item label="发布者">{{ viewForm.nickName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="viewForm.status === '0'" type="success">发布中</el-tag>
          <el-tag v-else-if="viewForm.status === '1'" type="info">已完成</el-tag>
          <el-tag v-else type="danger">已下架</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ parseTime(viewForm.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewOpen = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 修改状态对话框 -->
    <el-dialog title="修改求购状态" v-model="statusOpen" width="400px" append-to-body>
      <el-form ref="statusRef" :model="statusForm" label-width="80px">
        <el-form-item label="求购标题">
          <span>{{ statusForm.title }}</span>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="statusForm.status">
            <el-radio value="0">发布中</el-radio>
            <el-radio value="1">已完成</el-radio>
            <el-radio value="2">已下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitStatus">确 定</el-button>
          <el-button @click="statusOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DemandManage">
import { listDemand, getDemand, delDemand, updateDemand } from "@/api/market/demand"

const { proxy } = getCurrentInstance()

const demandList = ref([])
const viewOpen = ref(false)
const statusOpen = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref("")

const viewForm = ref({})
const statusForm = ref({})

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    title: null,
    status: null,
  }
})

const { queryParams } = toRefs(data)

/** 查询求购列表 */
function getList() {
  loading.value = true
  listDemand(queryParams.value).then(response => {
    demandList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef")
  handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.demandId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 查看详情 */
function handleView(row) {
  getDemand(row.demandId).then(response => {
    viewForm.value = response.data
    title.value = "求购详情"
    viewOpen.value = true
  })
}

/** 修改状态 */
function handleUpdateStatus(row) {
  getDemand(row.demandId).then(response => {
    statusForm.value = {
      demandId: response.data.demandId,
      title: response.data.title,
      status: response.data.status
    }
    statusOpen.value = true
  })
}

/** 提交状态修改 */
function submitStatus() {
  updateDemand({
    demandId: statusForm.value.demandId,
    status: statusForm.value.status
  }).then(() => {
    proxy.$modal.msgSuccess("修改成功")
    statusOpen.value = false
    getList()
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.demandId || ids.value
  proxy.$modal.confirm('是否确认删除求购编号为"' + _ids + '"的数据项？').then(function() {
    return delDemand(_ids)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('market/demand/export', {
    ...queryParams.value
  }, `demand_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList()
})
</script>
