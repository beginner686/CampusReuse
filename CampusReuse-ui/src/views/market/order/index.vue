<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="订单编号" prop="orderNo">
        <el-input
          v-model="queryParams.orderNo"
          placeholder="请输入订单编号"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="订单状态" prop="orderStatus">
        <el-select v-model="queryParams.orderStatus" placeholder="订单状态" clearable>
          <el-option label="待付款" value="0" />
          <el-option label="待发货" value="1" />
          <el-option label="待收货" value="2" />
          <el-option label="已完成" value="3" />
          <el-option label="已取消" value="4" />
          <el-option label="退款中" value="5" />
          <el-option label="已退款" value="6" />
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
          v-hasPermi="['market:order:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['market:order:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="订单编号" align="center" prop="orderNo" width="180" />
      <el-table-column label="商品标题" align="center" prop="goodsTitle" :show-overflow-tooltip="true" min-width="150" />
      <el-table-column label="买家" align="center" prop="buyerNickName" width="100" />
      <el-table-column label="卖家" align="center" prop="sellerNickName" width="100" />
      <el-table-column label="订单金额" align="center" prop="totalAmount" width="100">
        <template #default="scope">
          <span>¥{{ scope.row.totalAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" prop="orderStatus" width="100">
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
      <el-table-column label="支付状态" align="center" prop="payStatus" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.payStatus === '0'" type="danger">未支付</el-tag>
          <el-tag v-else type="success">已支付</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="280" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdateStatus(scope.row)" v-hasPermi="['market:order:edit']">修改状态</el-button>
          <el-button link type="primary" icon="Truck" @click="handleShip(scope.row)" v-hasPermi="['market:order:ship']" v-if="scope.row.orderStatus === '1'">发货</el-button>
          <el-button link type="primary" icon="Money" @click="handleRefund(scope.row)" v-hasPermi="['market:order:refund']" v-if="scope.row.orderStatus === '5'">处理退款</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['market:order:remove']">删除</el-button>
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

    <!-- 修改订单状态对话框 -->
    <el-dialog title="修改订单状态" v-model="statusOpen" width="500px" append-to-body>
      <el-form ref="statusRef" :model="statusForm" label-width="100px">
        <el-form-item label="订单编号">
          <span>{{ statusForm.orderNo }}</span>
        </el-form-item>
        <el-form-item label="订单状态" prop="orderStatus">
          <el-select v-model="statusForm.orderStatus" style="width: 100%">
            <el-option label="待付款" value="0" />
            <el-option label="待发货" value="1" />
            <el-option label="待收货" value="2" />
            <el-option label="已完成" value="3" />
            <el-option label="已取消" value="4" />
            <el-option label="退款中" value="5" />
            <el-option label="已退款" value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付状态" prop="payStatus">
          <el-select v-model="statusForm.payStatus" style="width: 100%">
            <el-option label="未支付" value="0" />
            <el-option label="已支付" value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitStatus">确 定</el-button>
          <el-button @click="statusOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 添加或修改订单对话框 -->
    <el-dialog :title="title" v-model="open" width="800px" append-to-body>
      <el-form ref="orderRef" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <!-- 第一行：订单编号、商品标题 -->
          <el-col :span="12">
            <el-form-item label="订单编号" prop="orderNo">
              <el-input v-model="form.orderNo" placeholder="留空则自动生成" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品标题" prop="goodsId">
              <el-select
                v-model="form.goodsId"
                placeholder="请选择商品"
                filterable
                style="width: 100%"
                @change="handleGoodsChange"
              >
                <el-option
                  v-for="item in goodsOptions"
                  :key="item.goodsId"
                  :label="item.goodsTitle + ' (¥' + item.price + ')'"
                  :value="item.goodsId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <!-- 第二行：买家、卖家 -->
          <el-col :span="12">
            <el-form-item label="买家" prop="buyerId">
              <el-select
                v-model="form.buyerId"
                placeholder="请选择买家"
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="item in userOptions"
                  :key="item.userId"
                  :label="item.nickName + ' (' + item.userName + ')'"
                  :value="item.userId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="卖家" prop="sellerId">
              <el-select
                v-model="form.sellerId"
                placeholder="选择商品后自动填充，也可手动选择"
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="item in userOptions"
                  :key="item.userId"
                  :label="item.nickName + ' (' + item.userName + ')'"
                  :value="item.userId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <!-- 第三行：订单金额、订单状态 -->
          <el-col :span="12">
            <el-form-item label="订单金额" prop="totalAmount">
              <el-input-number
                v-model="form.totalAmount"
                :min="0"
                :precision="2"
                :step="0.01"
                placeholder="总金额"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单状态" prop="orderStatus">
              <el-select v-model="form.orderStatus" style="width: 100%">
                <el-option label="待付款" value="0" />
                <el-option label="待发货" value="1" />
                <el-option label="待收货" value="2" />
                <el-option label="已完成" value="3" />
                <el-option label="已取消" value="4" />
                <el-option label="退款中" value="5" />
                <el-option label="已退款" value="6" />
              </el-select>
            </el-form-item>
          </el-col>
          <!-- 第四行：支付状态、数量（辅助字段） -->
          <el-col :span="12">
            <el-form-item label="支付状态" prop="payStatus">
              <el-select v-model="form.payStatus" style="width: 100%">
                <el-option label="未支付" value="0" />
                <el-option label="已支付" value="1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="1" :max="999" style="width: 100%" />
            </el-form-item>
          </el-col>
          <!-- 第五行：订单价格（单价，辅助字段）、支付方式 -->
          <el-col :span="12">
            <el-form-item label="订单价格" prop="price">
              <el-input-number
                v-model="form.price"
                :min="0"
                :precision="2"
                :step="0.01"
                placeholder="单价"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="支付方式">
              <el-select v-model="form.payWay" style="width: 100%" placeholder="选择支付方式">
                <el-option label="微信支付" value="wechat" />
                <el-option label="支付宝" value="alipay" />
                <el-option label="现金" value="cash" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
          <!-- 收货信息 -->
          <el-col :span="12">
            <el-form-item label="收货人姓名">
              <el-input v-model="form.receiverName" placeholder="请输入收货人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收货人电话">
              <el-input v-model="form.receiverPhone" placeholder="请输入收货人电话" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="收货地址">
              <el-input v-model="form.receiverAddress" type="textarea" :rows="2" placeholder="请输入收货地址" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MarketOrder">
import { listOrder, getOrder, delOrder, createOrder, updateOrder, shipOrder, processRefund, exportOrder } from "@/api/market/order"
import { listGoods } from "@/api/market/goods"
import { listUser } from "@/api/system/user"

const { proxy } = getCurrentInstance()

const orderList = ref([])
const goodsOptions = ref([])
const userOptions = ref([])
const open = ref(false)
const statusOpen = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref("")

const statusForm = ref({})

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    orderNo: null,
    orderStatus: null,
  },
  rules: {
    goodsId: [
      { required: true, message: "请选择商品", trigger: "change" }
    ],
    buyerId: [
      { required: true, message: "请选择买家", trigger: "change" }
    ],
    sellerId: [
      { required: true, message: "请选择卖家", trigger: "change" }
    ],
    quantity: [
      { required: true, message: "请输入数量", trigger: "blur" }
    ],
    price: [
      { required: true, message: "请输入订单价格", trigger: "blur" }
    ],
    totalAmount: [
      { required: true, message: "请输入订单金额", trigger: "blur" }
    ]
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询订单列表 */
function getList() {
  loading.value = true
  listOrder(queryParams.value).then(response => {
    orderList.value = response.rows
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
  ids.value = selection.map(item => item.orderId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  loadGoodsOptions()
  loadUserOptions()
  open.value = true
  title.value = "添加订单"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  loadGoodsOptions()
  loadUserOptions()
  const orderId = row.orderId || ids.value[0]
  getOrder(orderId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "修改订单"
  })
}

/** 加载商品选项 */
function loadGoodsOptions() {
  listGoods({ pageNum: 1, pageSize: 100, auditStatus: '1', goodsStatus: '0' }).then(response => {
    goodsOptions.value = response.rows || []
  })
}

/** 加载用户选项 */
function loadUserOptions() {
  listUser({ pageNum: 1, pageSize: 100 }).then(response => {
    userOptions.value = response.rows || []
  })
}

/** 商品选择变化 */
function handleGoodsChange(goodsId) {
  const goods = goodsOptions.value.find(item => item.goodsId === goodsId)
  if (goods) {
    form.value.price = goods.price
    form.value.sellerId = goods.sellerId || goods.userId
    form.value.goodsTitle = goods.goodsTitle
    form.value.goodsImage = goods.images ? (Array.isArray(goods.images) ? goods.images[0] : goods.images.split(',')[0]) : ''
    // 自动计算总金额
    if (form.value.price && form.value.quantity) {
      form.value.totalAmount = form.value.price * form.value.quantity
    }
  }
}

/** 监听数量变化，自动计算总金额 */
watch(() => form.value.quantity, (newVal) => {
  if (form.value.price && newVal) {
    form.value.totalAmount = form.value.price * newVal
  }
})

/** 提交按钮 */
function submitForm() {
  proxy.$refs["orderRef"].validate(valid => {
    if (valid) {
      // 确保总金额计算正确
      if (form.value.price && form.value.quantity && !form.value.totalAmount) {
        form.value.totalAmount = form.value.price * form.value.quantity
      }
      if (form.value.orderId != null) {
        updateOrder(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        createOrder(form.value).then(response => {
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
    orderId: null,
    orderNo: null,
    goodsId: null,
    buyerId: null,
    sellerId: null,
    price: null,
    quantity: 1,
    totalAmount: null,
    orderStatus: "0",
    payStatus: "0",
    payWay: null,
    receiverName: null,
    receiverPhone: null,
    receiverAddress: null
  }
  proxy.resetForm("orderRef")
}

/** 查看详情 */
function handleView(row) {
  reset()
  getOrder(row.orderId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "订单详情"
  })
}

/** 修改状态 */
function handleUpdateStatus(row) {
  getOrder(row.orderId).then(response => {
    statusForm.value = {
      orderId: response.data.orderId,
      orderNo: response.data.orderNo,
      orderStatus: response.data.orderStatus,
      payStatus: response.data.payStatus
    }
    statusOpen.value = true
  })
}

/** 提交状态修改 */
function submitStatus() {
  updateOrder({
    orderId: statusForm.value.orderId,
    orderStatus: statusForm.value.orderStatus,
    payStatus: statusForm.value.payStatus
  }).then(() => {
    proxy.$modal.msgSuccess("修改成功")
    statusOpen.value = false
    getList()
  })
}

/** 发货操作 */
function handleShip(row) {
  proxy.$modal.confirm('确认要发货订单"' + row.orderNo + '"吗？').then(function() {
    return shipOrder(row.orderId)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("发货成功")
  }).catch(() => {})
}

/** 处理退款 */
function handleRefund(row) {
  proxy.$modal.confirm('确认同意退款订单"' + row.orderNo + '"吗？').then(function() {
    return processRefund(row.orderId, true)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("退款处理成功")
  }).catch(() => {})
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.orderId || ids.value
  proxy.$modal.confirm('是否确认删除订单编号为"' + _ids + '"的数据项？').then(function() {
    return delOrder(_ids)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('market/order/export', {
    ...queryParams.value
  }, `order_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList()
  loadGoodsOptions()
  loadUserOptions()
})
</script>

