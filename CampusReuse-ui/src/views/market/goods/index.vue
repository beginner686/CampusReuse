<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商品标题" prop="goodsTitle">
        <el-input
          v-model="queryParams.goodsTitle"
          placeholder="请输入商品标题"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="商品状态" prop="goodsStatus">
        <el-select v-model="queryParams.goodsStatus" placeholder="商品状态" clearable>
          <el-option label="在售" value="0" />
          <el-option label="已售" value="1" />
          <el-option label="下架" value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态" prop="auditStatus">
        <el-select v-model="queryParams.auditStatus" placeholder="审核状态" clearable>
          <el-option label="待审核" value="0" />
          <el-option label="已通过" value="1" />
          <el-option label="已拒绝" value="2" />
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
          v-hasPermi="['market:goods:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['market:goods:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="goodsList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="商品ID" align="center" prop="goodsId" width="80" />
      <el-table-column label="商品标题" align="center" prop="goodsTitle" :show-overflow-tooltip="true" min-width="150" />
      <el-table-column label="分类" align="center" prop="categoryName" width="100" />
      <el-table-column label="价格" align="center" prop="price" width="100">
        <template #default="scope">
          <span>¥{{ scope.row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column label="卖家" align="center" prop="sellerNickName" width="100" />
      <el-table-column label="商品状态" align="center" prop="goodsStatus" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.goodsStatus === '0'" type="success">在售</el-tag>
          <el-tag v-else-if="scope.row.goodsStatus === '1'" type="info">已售</el-tag>
          <el-tag v-else type="danger">下架</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审核状态" align="center" prop="auditStatus" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.auditStatus === '0'" type="warning">待审核</el-tag>
          <el-tag v-else-if="scope.row.auditStatus === '1'" type="success">已通过</el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="浏览次数" align="center" prop="viewCount" width="100" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="250" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdateStatus(scope.row)" v-hasPermi="['market:goods:edit']">修改状态</el-button>
          <el-button link type="primary" icon="Check" @click="handleAudit(scope.row)" v-hasPermi="['market:goods:audit']" v-if="scope.row.auditStatus === '0'">审核</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['market:goods:remove']">删除</el-button>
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

    <!-- 查看商品详情对话框 -->
    <el-dialog :title="title" v-model="viewOpen" width="800px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="商品标题" :span="2">{{ viewForm.goodsTitle }}</el-descriptions-item>
        <el-descriptions-item label="商品分类">{{ viewForm.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="商品价格">¥{{ viewForm.price }}</el-descriptions-item>
        <el-descriptions-item label="卖家">{{ viewForm.sellerNickName }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ viewForm.contactWay }}</el-descriptions-item>
        <el-descriptions-item label="交易地点" :span="2">{{ viewForm.location }}</el-descriptions-item>
        <el-descriptions-item label="商品描述" :span="2">{{ viewForm.goodsDesc }}</el-descriptions-item>
        <el-descriptions-item label="商品图片" :span="2">
          <div class="goods-images" v-if="viewForm.images && viewForm.images.length > 0">
            <el-image
              v-for="(img, index) in parseImages(viewForm.images)"
              :key="index"
              :src="img"
              :preview-src-list="parseImages(viewForm.images)"
              :initial-index="index"
              fit="cover"
              style="width: 100px; height: 100px; margin-right: 10px; border-radius: 4px;"
            />
          </div>
          <span v-else style="color: #999;">暂无图片</span>
        </el-descriptions-item>
        <el-descriptions-item label="商品状态">
          <el-tag v-if="viewForm.goodsStatus === '0'" type="success">在售</el-tag>
          <el-tag v-else-if="viewForm.goodsStatus === '1'" type="info">已售</el-tag>
          <el-tag v-else type="danger">下架</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag v-if="viewForm.auditStatus === '0'" type="warning">待审核</el-tag>
          <el-tag v-else-if="viewForm.auditStatus === '1'" type="success">已通过</el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="浏览次数">{{ viewForm.viewCount }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ parseTime(viewForm.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewOpen = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 修改状态对话框 -->
    <el-dialog title="修改商品状态" v-model="statusOpen" width="500px" append-to-body>
      <el-form ref="statusRef" :model="statusForm" label-width="100px">
        <el-form-item label="商品标题">
          <span>{{ statusForm.goodsTitle }}</span>
        </el-form-item>
        <el-form-item label="商品状态" prop="goodsStatus">
          <el-radio-group v-model="statusForm.goodsStatus">
            <el-radio value="0">在售</el-radio>
            <el-radio value="1">已售</el-radio>
            <el-radio value="2">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核状态" prop="auditStatus">
          <el-radio-group v-model="statusForm.auditStatus">
            <el-radio value="0">待审核</el-radio>
            <el-radio value="1">已通过</el-radio>
            <el-radio value="2">已拒绝</el-radio>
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

    <!-- 审核对话框 -->
    <el-dialog title="商品审核" v-model="auditOpen" width="500px" append-to-body>
      <el-form ref="auditRef" :model="auditForm" :rules="auditRules" label-width="80px">
        <el-form-item label="审核状态" prop="auditStatus">
          <el-radio-group v-model="auditForm.auditStatus">
            <el-radio value="1">通过</el-radio>
            <el-radio value="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注" prop="auditRemark">
          <el-input v-model="auditForm.auditRemark" type="textarea" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitAudit">确 定</el-button>
          <el-button @click="auditOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MarketGoods">
import { listGoods, getGoods, delGoods, addGoods, updateGoods, auditGoods, exportGoods, batchAuditGoods } from "@/api/market/goods"
import { getCategoryTree } from "@/api/market/category"
import eventBus from '@/utils/eventBus'

const { proxy } = getCurrentInstance()

const goodsList = ref([])
const categoryTree = ref([])
const viewOpen = ref(false)
const statusOpen = ref(false)
const auditOpen = ref(false)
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
    goodsTitle: null,
    goodsStatus: null,
    auditStatus: null,
  },
  auditForm: {
    goodsId: null,
    auditStatus: null,
    auditRemark: null
  },
  auditRules: {
    auditStatus: [
      { required: true, message: "请选择审核状态", trigger: "change" }
    ]
  }
})

const { queryParams, auditForm, auditRules } = toRefs(data)

/** 查询商品列表 */
function getList() {
  loading.value = true
  listGoods(queryParams.value).then(response => {
    goodsList.value = response.rows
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
  ids.value = selection.map(item => item.goodsId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 查看详情 */
function handleView(row) {
  getGoods(row.goodsId).then(response => {
    viewForm.value = response.data
    title.value = "商品详情"
    viewOpen.value = true
  })
}

/** 解析图片列表 */
function parseImages(images) {
  if (!images) return []
  let imgList = []
  if (Array.isArray(images)) {
    imgList = images
  } else if (typeof images === 'string') {
    imgList = images.split(',').filter(img => img.trim())
  }
  // 添加服务器前缀
  return imgList.map(img => {
    if (img.startsWith('http')) return img
    return import.meta.env.VITE_APP_BASE_API + img
  })
}

/** 修改状态 */
function handleUpdateStatus(row) {
  getGoods(row.goodsId).then(response => {
    statusForm.value = {
      goodsId: response.data.goodsId,
      goodsTitle: response.data.goodsTitle,
      goodsStatus: response.data.goodsStatus,
      auditStatus: response.data.auditStatus
    }
    statusOpen.value = true
  })
}

/** 提交状态修改 */
function submitStatus() {
  updateGoods({
    goodsId: statusForm.value.goodsId,
    goodsStatus: statusForm.value.goodsStatus,
    auditStatus: statusForm.value.auditStatus
  }).then(() => {
    proxy.$modal.msgSuccess("修改成功")
    statusOpen.value = false
    getList()
  })
}

/** 审核按钮操作 */
function handleAudit(row) {
  auditForm.value = {
    goodsId: row.goodsId,
    auditStatus: null,
    auditRemark: null
  }
  auditOpen.value = true
}

/** 提交审核 */
function submitAudit() {
  proxy.$refs["auditRef"].validate(valid => {
    if (valid) {
      auditGoods(auditForm.value.goodsId, auditForm.value.auditStatus, auditForm.value.auditRemark).then(() => {
        proxy.$modal.msgSuccess("审核成功")
        auditOpen.value = false
        getList()
      })
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.goodsId || ids.value
  proxy.$modal.confirm('是否确认删除商品编号为"' + _ids + '"的数据项？').then(function() {
    return delGoods(_ids)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('market/goods/export', {
    ...queryParams.value
  }, `goods_${new Date().getTime()}.xlsx`)
}

/** 批量 AI 审核 */
function handleBatchAiAudit() {
  if (!ids.value || ids.value.length === 0) {
    proxy.$modal.msgError("请先在表格中勾选需要审核的商品！")
    return
  }
  
  proxy.$modal.confirm('确认要让 AI 对选中的 ' + ids.value.length + ' 个商品进行批量审核吗？').then(function() {
    const loading = proxy.$loading({
      lock: true,
      text: "🤖 正在批量请求 AI 判官...",
      background: "rgba(0, 0, 0, 0.7)",
    })
    
    return batchAuditGoods(ids.value).then(response => {
      loading.close()
      proxy.$modal.msgSuccess(response.msg)
      getList()
    }).catch(() => {
      loading.close()
    })
  }).catch(() => {})
}

onMounted(() => {
  getList()
  getCategoryTree().then(response => {
    categoryTree.value = response.data
  })
  // 监听批量审核事件
  eventBus.on('ai-audit', handleBatchAiAudit)
})

onUnmounted(() => {
  eventBus.off('ai-audit', handleBatchAiAudit)
})
</script>

