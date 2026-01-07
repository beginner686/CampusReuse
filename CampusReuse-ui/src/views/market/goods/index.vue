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
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['market:goods:add']"
        >新增</el-button>
      </el-col>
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
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['market:goods:edit']">修改</el-button>
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="primary" icon="Check" @click="handleAudit(scope.row)" v-hasPermi="['market:goods:audit']" v-if="scope.row.auditStatus === '0'">审核</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['market:goods:remove']">删除</el-button>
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

    <!-- 添加或修改商品对话框 -->
    <el-dialog :title="title" v-model="open" width="800px" append-to-body>
      <el-form ref="goodsRef" :model="form" :rules="rules" label-width="100px" :disabled="isView">
        <el-form-item label="商品标题" prop="goodsTitle">
          <el-input v-model="form.goodsTitle" placeholder="请输入商品标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-tree-select
            v-model="form.categoryId"
            :data="categoryTree"
            :props="{ value: 'categoryId', label: 'categoryName', children: 'children' }"
            placeholder="请选择分类"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :precision="2"
            :step="0.01"
            placeholder="请输入商品价格"
            style="width: 200px"
          />
          <span style="margin-left: 10px">元</span>
        </el-form-item>
        <el-form-item label="商品图片" prop="images">
          <image-upload v-model="form.images" :limit="9" />
        </el-form-item>
        <el-form-item label="商品描述" prop="goodsDesc">
          <el-input
            v-model="form.goodsDesc"
            type="textarea"
            :rows="4"
            placeholder="请详细描述商品信息"
            maxlength="500"
          />
        </el-form-item>
        <el-form-item label="交易地点">
          <el-input v-model="form.location" placeholder="请输入交易地点" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="form.contactWay" placeholder="请输入联系方式" />
        </el-form-item>
        <el-form-item label="商品状态" prop="goodsStatus">
          <el-radio-group v-model="form.goodsStatus">
            <el-radio value="0">在售</el-radio>
            <el-radio value="1">已售</el-radio>
            <el-radio value="2">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核状态" prop="auditStatus">
          <el-radio-group v-model="form.auditStatus">
            <el-radio value="0">待审核</el-radio>
            <el-radio value="1">已通过</el-radio>
            <el-radio value="2">已拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm" v-if="!isView">确 定</el-button>
          <el-button @click="cancel">关 闭</el-button>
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
import { listGoods, getGoods, delGoods, addGoods, updateGoods, auditGoods, exportGoods } from "@/api/market/goods"
import { getCategoryTree } from "@/api/market/category"

const { proxy } = getCurrentInstance()

const goodsList = ref([])
const categoryTree = ref([])
const open = ref(false)
const auditOpen = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref("")
const isView = ref(false)

const data = reactive({
  form: {},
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
  },
  rules: {
    goodsTitle: [
      { required: true, message: "商品标题不能为空", trigger: "blur" }
    ],
    categoryId: [
      { required: true, message: "商品分类不能为空", trigger: "change" }
    ],
    price: [
      { required: true, message: "商品价格不能为空", trigger: "blur" }
    ]
  }
})

const { queryParams, form, rules, auditForm, auditRules } = toRefs(data)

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

/** 新增按钮操作 */
function handleAdd() {
  reset()
  isView.value = false
  getCategoryTree().then(response => {
    categoryTree.value = response.data
  })
  open.value = true
  title.value = "添加商品"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  isView.value = false
  getCategoryTree().then(response => {
    categoryTree.value = response.data
  })
  const goodsId = row.goodsId || ids.value[0]
  getGoods(goodsId).then(response => {
    form.value = response.data
    if (form.value.images && typeof form.value.images === 'string') {
      form.value.images = form.value.images.split(',')
    }
    open.value = true
    title.value = "修改商品"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["goodsRef"].validate(valid => {
    if (valid) {
      const formData = { ...form.value }
      if (Array.isArray(formData.images)) {
        formData.images = formData.images.join(',')
      }
      if (form.value.goodsId != null) {
        updateGoods(formData).then(response => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addGoods(formData).then(response => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 取消按钮 */
function cancel() {
  open.value = false
  reset()
}

/** 表单重置 */
function reset() {
  form.value = {
    goodsId: null,
    goodsTitle: null,
    categoryId: null,
    price: null,
    images: [],
    goodsDesc: null,
    location: null,
    contactWay: null,
    goodsStatus: "0",
    auditStatus: "1"
  }
  proxy.resetForm("goodsRef")
}

/** 查看详情 */
function handleView(row) {
  reset()
  isView.value = true
  getCategoryTree().then(response => {
    categoryTree.value = response.data
  })
  const goodsId = row.goodsId
  getGoods(goodsId).then(response => {
    form.value = response.data
    if (form.value.images && typeof form.value.images === 'string') {
      form.value.images = form.value.images.split(',')
    }
    open.value = true
    title.value = "商品详情"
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

onMounted(() => {
  getList()
  getCategoryTree().then(response => {
    categoryTree.value = response.data
  })
})
</script>

