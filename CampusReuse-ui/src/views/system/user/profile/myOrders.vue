<template>
  <div class="my-orders-container">
    <!-- 顶部状态筛选（胶囊样式） -->
    <div class="filter-capsule">
      <div 
        v-for="type in ['all', 'buyer', 'seller']" 
        :key="type"
        :class="['capsule-item', { active: roleType === type }]"
        @click="switchRole(type)"
      >
        {{ type === 'all' ? '全部动态' : (type === 'buyer' ? '我买到的' : '我卖出的') }}
      </div>
    </div>

    <!-- 社交卡片流 -->
    <div v-loading="loading" class="card-flow">
      <div v-for="item in orderList" :key="item.orderId" class="order-card">
        <!-- 卡片头部：用户信息 -->
        <div class="card-header">
          <div class="user-info">
            <!-- 头像逻辑：商品显示卖家，订单显示对方 -->
            <el-avatar :size="40" :src="item.isOrder ? getImageUrl(item.buyerId == userStore.id ? item.sellerAvatar : item.buyerAvatar) : getImageUrl(item.sellerAvatar)" class="user-avatar">
              {{ (item.isOrder ? (item.buyerId == userStore.id ? item.sellerNickName : item.buyerNickName) : (item.sellerNickName || userStore.nickName))?.charAt(0) }}
            </el-avatar>
            <div class="user-meta">
              <div class="user-name">
                {{ item.isOrder ? (item.buyerId == userStore.id ? item.sellerNickName : item.buyerNickName) : (item.sellerNickName || userStore.nickName || userStore.name) }}
              </div>
              <div class="post-time">{{ item.dynamicTime }} · {{ item.isOrder ? (item.buyerId == userStore.id ? '买入' : '卖出') : '发布的宝贝' }}</div>
            </div>
          </div>
          <!-- 交易状态标签 -->
          <div class="status-badge" :class="getStatusClass(item.orderStatus)">
             {{ getStatusText(item.orderStatus) }}
          </div>
        </div>

        <!-- 卡片中部：商品内容 -->
        <div class="card-content" @click="handleView(item)">
          <div class="goods-img-box">
            <el-image :src="getImageUrl(item.goodsImage)" class="goods-img" fit="cover">
              <div slot="error" class="image-slot"><i class="el-icon-picture-outline"></i></div>
            </el-image>
          </div>
          <div class="goods-detail">
            <div class="goods-title">{{ item.goodsTitle }}</div>
            <div class="trade-tags">
               <span class="trade-tag location" v-if="item.isOrder">
                 <i class="el-icon-location-outline"></i> {{ item.tradeType === '1' ? (item.meetLocation || '约定地点面交') : '快递发货' }}
               </span>
               <span class="trade-tag type" v-if="item.isOrder">
                 {{ item.buyerId == userStore.id ? '买入' : '卖出' }}
               </span>
               <span class="trade-tag type" v-else>
                 发布
               </span>
            </div>
            <div class="goods-price">¥ <span class="price-num">{{ item.totalAmount }}</span></div>
          </div>
        </div>

        <!-- 卡片底部：操作栏 -->
        <div class="card-footer" v-if="item.isOrder">
          <div class="footer-tip">
             <i class="el-icon-chat-dot-round"></i> 
             {{ item.orderStatus === '0' ? '等待买家付款' : '对方信用良好' }}
          </div>
          <div class="action-group">
            <el-button round size="small" class="btn-contact" @click="handleContact(item)">联系同学</el-button>
            <el-button round size="small" @click="handleView(item)">查看详情</el-button>
            
            <!-- 动态状态按钮 -->
            <el-button 
              v-if="item.orderStatus === '2'" 
              round size="small" type="primary" 
              @click="handleConfirmReceipt(item)"
            >确认收货</el-button>
            
            <el-button 
              v-else-if="item.orderStatus === '3' && item.isCommented !== '1'" 
              round size="small" type="warning" plain 
              @click="handleReview(item)"
            >去评价</el-button>
            
            <el-button 
              v-else-if="item.orderStatus === '3' && item.isCommented === '1'" 
              round size="small" type="info" link 
              @click="handleViewRating(item)"
            >查看评价</el-button>

            <el-button v-if="['0','3','4'].includes(item.orderStatus)" round size="small" type="text" class="btn-text" @click="handleDelete(item)">删除记录</el-button>
          </div>
        </div>
        <div class="card-footer" v-else>
           <div class="footer-tip">
             <i class="el-icon-info"></i> {{ item.orderStatus === 'goods_0' ? '正在售卖中' : (item.orderStatus === 'goods_3' ? '审核中' : '已入库') }}
           </div>
           <div class="action-group">
             <el-button round size="small" @click="handleView(item)">查看详情</el-button>
             <el-button 
               v-if="item.sellerId == userStore.id" 
               round size="small" 
               type="primary" 
               @click="handleEditGoods(item)"
             >编辑商品</el-button>
           </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && orderList.length === 0" description="暂无相关动态" />

    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 评价弹窗 -->
    <el-dialog :title="'交易评价'" v-model="reviewDialog.visible" width="500px" append-to-body>
      <el-form ref="reviewForm" :model="reviewDialog.form" :rules="reviewDialog.rules" label-width="0">
        <!-- 商品简要显示 -->
        <div style="display: flex; gap: 10px; margin-bottom: 20px; background: #f8f8f8; padding: 10px; border-radius: 8px;">
           <img :src="getImageUrl(reviewDialog.form.goodsImage)" style="width: 50px; height: 50px; border-radius: 4px; object-fit: cover;"/>
           <div style="font-size: 14px; font-weight: bold; line-height: 50px;">{{ reviewDialog.form.goodsTitle }}</div>
        </div>

        <el-form-item prop="rating">
           <div style="text-align: center; width: 100%;">
             <div style="margin-bottom: 5px; color: #666;">您对这次交易满意吗？</div>
             <el-rate 
               v-model="reviewDialog.form.rating" 
               allow-half 
               show-text
               :colors="['#99A9BF', '#F7BA2A', '#F7BA2A']"
             ></el-rate>
           </div>
        </el-form-item>

        <el-form-item prop="content">
          <el-input 
            type="textarea" 
            v-model="reviewDialog.form.content" 
            :rows="4" 
            placeholder="这个同学守时吗？东西符合描述吗？（最多200字）"
            maxlength="200"
            show-word-limit
          ></el-input>
        </el-form-item>

        <el-form-item>
           <el-checkbox v-model="reviewDialog.form.isAnonymous">匿名评价</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="reviewDialog.visible = false">取 消</el-button>
          <el-button type="primary" :loading="reviewLoading" @click="submitReview" style="background: #409EFF; border-color: #409EFF;">发布评价</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MyOrders">
import { listOrder, delOrder, confirmReceive, updateOrder } from "@/api/market/order"
import { listGoods } from "@/api/market/goods"
import { addComment } from "@/api/market/comment"
import useUserStore from '@/store/modules/user'
import defAvatar from '@/assets/images/profile.jpg'

const { proxy } = getCurrentInstance()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const orderList = ref([])
const total = ref(0)
const roleType = ref('all')  // all | buyer | seller
const reviewLoading = ref(false) // 评价发布加载状态
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  buyerId: null,
  sellerId: null
})

// 评价弹窗数据
const reviewDialog = reactive({
  visible: false,
  form: {
    orderId: null,
    goodsId: null,
    goodsTitle: '',
    goodsImage: '',
    rating: 5,
    content: '',
    isAnonymous: false
  },
  rules: {
    rating: [{ required: true, message: '请打分', trigger: 'change' }],
    content: [{ required: true, message: '请输入评语', trigger: 'blur' }]
  }
})

// 订单状态字典
const { market_order_status } = proxy.useDict("market_order_status")

/** 查询我的动态列表（合并订单与商品） */
async function getList() {
  loading.value = true
  const userId = userStore.id
  const userName = userStore.name
  
  try {
    let combinedData = []
    let ordersRows = []
    let goodsRows = []

    // 1. 获取订单数据
    if (roleType.value === 'buyer') {
      queryParams.value.buyerId = userId
      queryParams.value.sellerId = null
    } else if (roleType.value === 'seller') {
      queryParams.value.buyerId = null
      queryParams.value.sellerId = userId
    } else {
      queryParams.value.buyerId = userId
      queryParams.value.sellerId = userId
    }
    const orderRes = await listOrder(queryParams.value)
    ordersRows = orderRes.rows.map(item => ({
      ...item,
      isOrder: true,
      dynamicTime: item.createTime
    }))

    // 2. 如果是“全部”或“我卖出的”，且是第一页，则注入用户发布的宝贝（未生成订单的）
    if ((roleType.value === 'all' || roleType.value === 'seller') && queryParams.value.pageNum === 1) {
      const goodsRes = await listGoods({ createBy: userName })
      // 过滤掉已经在订单中显示的商品（逻辑：如果商品状态是已售'1'，通常已有订单，动态里以订单为准）
      goodsRows = goodsRes.rows
        .filter(g => g.goodsStatus !== '1') 
        .map(item => ({
          ...item,
          isOrder: false,
          dynamicTime: item.createTime,
          // 适配卡片渲染字段
          orderId: `g_${item.goodsId}`,
          goodsImage: item.images?.split(',')[0],
          totalAmount: item.price,
          orderStatus: 'goods_' + item.goodsStatus,
          // 确保卖家信息透传
          sellerNickName: item.sellerNickName,
          sellerAvatar: item.sellerAvatar
        }))
    }

    combinedData = [...ordersRows, ...goodsRows]
    // 按时间降序排序
    combinedData.sort((a, b) => new Date(b.dynamicTime) - new Date(a.dynamicTime))
    
    orderList.value = combinedData
    total.value = orderRes.total + goodsRows.length // 粗略计算，实际上分页逻辑会因合并变得复杂，此处暂作简单处理
    loading.value = false
  } catch (err) {
    console.error(err)
    loading.value = false
  }
}

/** 角色筛选变化 */
function switchRole(val) {
  roleType.value = val
  queryParams.value.pageNum = 1
  getList()
}

/** 获取状态样式 */
function getStatusClass(status) {
  if (status?.startsWith('goods_')) {
    const s = status.replace('goods_', '')
    if (s === '0') return 'status-active'
    if (s === '3') return 'status-pending'
    return 'status-closed'
  }
  if (['0'].includes(status)) return 'status-pending'
  if (['1', '2'].includes(status)) return 'status-active'
  if (['3', '5', '6'].includes(status)) return 'status-success'
  return 'status-closed'
}

/** 获取图片地址 */
function getImageUrl(url) {
  if (!url) return defAvatar
  if (url.startsWith('http') || url.startsWith('https')) {
    return url
  }
  return import.meta.env.VITE_APP_BASE_API + url
}

/** 获取状态文本 */
function getStatusText(status) {
  if (status?.startsWith('goods_')) {
    const s = status.replace('goods_', '')
    const gMap = { '0': '在售中', '1': '已售出', '2': '已下架', '3': '待审核' }
    return gMap[s] || '未知'
  }
  const map = {
    '0': '待付款', '1': '待发货', '2': '待收货', '3': '已完成',
    '4': '已取消', '5': '售后中', '6': '已退款'
  }
  return map[status] || '未知状态'
}

/** 联系同学 */
function handleContact(row) {
  // 判断对方ID: 如果我是买家(buyerId=me), 对方是seller; 否则对方是buyer
  const targetId = (row.buyerId == userStore.id) ? row.sellerId : row.buyerId
  const targetName = (row.buyerId == userStore.id) ? row.sellerNickName : row.buyerNickName
  const targetAvatar = (row.buyerId == userStore.id) ? row.sellerAvatar : row.buyerAvatar
  
  router.push({
    path: '/user/profile',
    query: { 
      activeTab: 'myMessage',
      chatUserId: targetId,
      chatUserName: targetName,
      chatUserAvatar: targetAvatar // 传递头像
    }
  })
}

/** 查看详情 (区分商品或订单) */
function handleView(row) {
  if (row.isOrder) {
    router.push('/market/order/detail/' + row.orderId)
  } else {
    router.push('/mall/detail/' + row.goodsId)
  }
}

/** 编辑商品 */
function handleEditGoods(row) {
  router.push({ path: '/member/goods/edit/' + row.goodsId })
}

/** 确认收货 */
function handleConfirmReceipt(row) {
  proxy.$modal.confirm('确认已收到商品且无误？').then(() => {
    return confirmReceive(row.orderId);
  }).then(() => {
    proxy.$modal.msgSuccess("确认收货成功");
    getList();
    // 自动打开评价弹窗
    setTimeout(() => {
       handleReview(row);
    }, 500);
  }).catch(() => {});
}

/** 打开评价弹窗 */
function handleReview(row) {
  reviewDialog.form = {
    orderId: row.orderId,
    goodsId: row.goodsId,
    goodsTitle: row.goodsTitle,
    goodsImage: row.goodsImage,
    rating: 5,
    content: '',
    isAnonymous: false
  }
  reviewDialog.visible = true
}

/** 提交评价 */
function submitReview() {
  proxy.$refs["reviewForm"].validate(valid => {
    if (valid) {
      reviewLoading.value = true
      const data = {
        goodsId: reviewDialog.form.goodsId,
        rating: reviewDialog.form.rating,
        content: reviewDialog.form.content,
        // 这里可以扩展匿名、订单ID等字段，如果后端支持
      };
      addComment(data).then(response => {
        proxy.$modal.msgSuccess("评价发布成功");
        reviewDialog.visible = false;
        // 更新订单为已评价
        return updateOrder({ 
            orderId: reviewDialog.form.orderId, 
            isCommented: '1' 
        });
      }).then(() => {
        getList();
      }).finally(() => {
        reviewLoading.value = false
      });
    }
  });
}

/** 查看评价 (跳转到我的评价Tab) */
function handleViewRating(row) {
    // 可以在这里跳转到 My Reviews tab，或者只提示
    // router.push({ path: '/profile', query: { activeTab: 'myReviews' } }) // 需配合 index.vue 逻辑
    // 暂时简单提示
    proxy.$modal.msgSuccess("请在“我的评价”标签页查看详情");
}

/** 删除订单 */
function handleDelete(row) {
  proxy.$modal.confirm('确定要删除该订单吗？').then(() => {
    return delOrder(row.orderId)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.my-orders-container {
  padding: 10px 0;
  
  /* 胶囊筛选器 */
  .filter-capsule {
    display: flex;
    justify-content: center;
    margin-bottom: 25px;
    gap: 15px;
    
    .capsule-item {
      padding: 8px 20px;
      border-radius: 20px;
      background: #f0f2f5;
      color: #606266;
      font-size: 14px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: #e6ebf5;
      }
      
      &.active {
        background: #e1f3d8; /* 薄荷绿背景 */
        color: #409EFF; /* 天空蓝文字，形成清新对比 */
        color: #19be6b; /* 或者也都用薄荷绿 */
        background: rgba(64, 158, 255, 0.1);
        color: #409EFF;
        font-weight: bold;
      }
    }
  }

  /* 卡片流 */
  .card-flow {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  /* 单个订单卡片 */
  .order-card {
    background: #fff;
    border-radius: 16px;
    padding: 20px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03); /* 弥散阴影 */
    transition: all 0.3s;
    border: 1px solid #f5f7fa;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(0, 0, 0, 0.06);
    }

    /* 头部 */
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;
      
      .user-info {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .user-name {
          font-weight: 600;
          font-size: 15px;
          color: #303133;
          display: flex;
          align-items: center;
          gap: 8px;
        }
        
        .post-time {
          font-size: 12px;
          color: #909399;
          margin-top: 4px;
        }
      }
      
      .status-badge {
        padding: 4px 12px;
        border-radius: 12px;
        font-size: 12px;
        font-weight: 500;
        
        &.status-pending { background: #fdf6ec; color: #e6a23c; }
        &.status-active { background: #ecf5ff; color: #409EFF; }
        &.status-success { background: #f0f9eb; color: #67c23a; }
        &.status-closed { background: #f4f4f5; color: #909399; }
      }
    }

    /* 中部 */
    .card-content {
      display: flex;
      gap: 15px;
      padding: 15px;
      background: #fafafa;
      border-radius: 12px;
      cursor: pointer;
      
      .goods-img {
        width: 100px;
        height: 100px;
        border-radius: 8px;
      }
      
      .goods-detail {
        flex: 1;
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        
        .goods-title {
          font-size: 16px;
          font-weight: bold;
          color: #303133;
          line-height: 1.4;
        }
        
        .trade-tags {
          display: flex;
          gap: 10px;
          
          .trade-tag {
            font-size: 12px;
            padding: 2px 8px;
            border-radius: 4px;
            
            &.location { background: #f0f9eb; color: #67c23a; }
            &.type { background: #ecf5ff; color: #409EFF; }
          }
        }
        
        .goods-price {
          font-size: 14px;
          color: #f56c6c;
          
          .price-num {
             font-size: 20px;
             font-weight: bold;
          }
        }
      }
    }

    /* 底部 */
    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 15px;
      padding-top: 15px;
      border-top: 1px dashed #ebeef5;
      
      .footer-tip {
        font-size: 13px;
        color: #909399;
        display: flex;
        align-items: center;
        gap: 5px;
      }
      
      .action-group {
        display: flex;
        gap: 10px;
        
        .btn-contact {
          background: #f4f4f5;
          border: none;
          color: #606266;
          &:hover { background: #e9e9eb; }
        }
        
        .btn-primary {
          background: #409EFF; /* 天空蓝 */
          border-color: #409EFF;
          box-shadow: 0 2px 8px rgba(64, 158, 255, 0.4);
          &:hover { background: #66b1ff; }
        }
        
        .btn-text {
          color: #909399;
          &:hover { color: #f56c6c; }
        }
      }
    }
  }
}
</style>
