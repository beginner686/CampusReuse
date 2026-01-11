<template>
  <div class="app-container" v-loading="loading">
    <el-card v-if="goodsInfo">
      <el-row :gutter="20">
        <!-- 商品图片 -->
        <el-col :span="8">
          <el-image
            v-if="goodsInfo.images"
            :src="currentImage"
            fit="cover"
            style="width: 100%; max-height: 400px; border-radius: 8px"
            :preview-src-list="imageList"
          />
          <div v-else class="no-image">暂无图片</div>
          
          <!-- 缩略图 -->
          <div class="thumbnail-list" v-if="imageList.length > 1">
            <el-image
              v-for="(img, index) in imageList"
              :key="index"
              :src="img"
              fit="cover"
              class="thumbnail"
              :class="{ active: img === currentImage }"
              @click="currentImage = img"
            />
          </div>
        </el-col>

        <!-- 商品信息 -->
        <el-col :span="16">
          <div class="goods-detail">
            <h1>{{ goodsInfo.goodsTitle }}</h1>
            <div class="price-info">
              <span class="current-price">¥{{ goodsInfo.price }}</span>
              <span v-if="goodsInfo.originalPrice" class="original-price">原价：¥{{ goodsInfo.originalPrice }}</span>
            </div>
            <div class="meta-info">
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="meta-item">
                    <span class="label">分类：</span>
                    <span>{{ goodsInfo.categoryName || '未分类' }}</span>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="meta-item">
                    <span class="label">卖家：</span>
                    <span>{{ goodsInfo.sellerNickName || '未知' }}</span>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="meta-item">
                    <span class="label">交易地点：</span>
                    <span>{{ goodsInfo.location || '未指定' }}</span>
                  </div>
                </el-col>
                <el-col :span="12">
                    <div class="meta-item flex-between">
                      <div>
                        <span class="label">联系方式：</span>
                        <span>{{ maskPhone(goodsInfo.contactWay) || '未提供' }}</span>
                      </div>
                      <el-button 
                        v-if="!isOwnGoods" 
                        type="primary" 
                        link 
                        icon="ChatDotRound"
                        @click="handleContactSeller"
                      >私信联系</el-button>
                    </div>
                </el-col>
              </el-row>
              <!-- 浏览和收藏统计 -->
              <div class="stats-row">
                <span class="stat-item"><el-icon><View /></el-icon> {{ goodsInfo.viewCount || 0 }}</span>
                <span class="stat-item"><el-icon><StarFilled /></el-icon> {{ goodsInfo.favoriteCount || 0 }}</span>
              </div>
            </div>
            <div class="action-buttons">
              <!-- 自己的商品提示 -->
              <el-alert
                v-if="isOwnGoods"
                title="这是您发布的商品"
                type="info"
                :closable="false"
                show-icon
                style="margin-bottom: 10px"
              />
              <el-button :type="isInCart ? 'info' : 'primary'" size="large" @click="handleAddToCart" :disabled="goodsInfo.goodsStatus !== '0' || isOwnGoods || isInCart">
                <i class="el-icon-shopping-cart-full"></i> {{ isInCart ? '已加入购物车' : '加入购物车' }}
              </el-button>
              <el-button size="large" @click="handleFavorite" :type="isFavorited ? 'danger' : ''">
                <i class="el-icon-star-on"></i> {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
              <el-button type="success" size="large" @click="openBuyDialog" :disabled="goodsInfo.goodsStatus !== '0' || isOwnGoods" :loading="buying">
                {{ buying ? '订单创建中...' : '立即购买' }}
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 购买弹窗：填写收货地址 -->
      <el-dialog v-model="buyDialogVisible" title="确认订单" width="500px">
        <el-form :model="orderForm" label-width="100px">
          <el-form-item label="商品名称">
            <span>{{ goodsInfo?.goodsTitle }}</span>
          </el-form-item>
          <el-form-item label="商品价格">
            <span style="color: #f56c6c; font-weight: bold">¥{{ goodsInfo?.price }}</span>
          </el-form-item>
          <el-form-item label="收货人" required>
            <el-input v-model="orderForm.receiverName" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="联系电话" required>
            <el-input v-model="orderForm.receiverPhone" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="收货地址" required>
            <el-input v-model="orderForm.receiverAddress" type="textarea" :rows="2" placeholder="请输入详细收货地址" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="buyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleBuyNow" :loading="buying">确认购买</el-button>
        </template>
      </el-dialog>

      <!-- 商品描述 -->
      <el-divider content-position="left">商品描述</el-divider>
      <div class="goods-desc" v-html="goodsInfo.goodsDesc || '暂无描述'"></div>

      <!-- 评论区域 -->
      <el-divider content-position="left">商品评论</el-divider>
      <div class="comment-section">
        <el-form :model="commentForm" style="margin-bottom: 20px">
          <el-form-item>
            <el-input
              v-model="commentForm.content"
              type="textarea"
              :rows="3"
              placeholder="请输入评论内容"
              ref="commentInputRef"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="commentLoading" @click="handleSubmitComment">提交评论</el-button>
          </el-form-item>
        </el-form>

        <div class="comment-list">
          <el-empty v-if="topLevelComments.length === 0" description="暂无评论，快来抢沙发吧~" />
          <!-- 只显示顶级评论 -->
          <div v-for="comment in topLevelComments" :key="comment.commentId" class="comment-item">
            <div class="comment-header">
              <span class="user-name">{{ comment.userNickName }}</span>
              <span class="comment-time">{{ parseTime(comment.createTime) }}</span>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            <div class="comment-actions">
              <el-button link @click="handleReply(comment)">回复</el-button>
              <el-button link @click="handleLike(comment)">点赞 ({{ comment.likeCount || 0 }})</el-button>
              <el-button link type="danger" @click="handleDeleteComment(comment)" v-if="canDeleteComment(comment)">删除</el-button>
            </div>
            
            <!-- 内联回复输入框 -->
            <div class="inline-reply-box" v-if="replyingTo === comment.commentId">
              <el-input v-model="replyContent" placeholder="回复该评论..." size="small" @keyup.enter="submitReply(comment)">
                <template #append>
                  <el-button type="primary" @click="submitReply(comment)">发送</el-button>
                </template>
              </el-input>
              <el-button link size="small" @click="cancelReply" style="margin-left: 10px;">取消</el-button>
            </div>
            
            <!-- 回复区域（折叠） -->
            <div class="reply-section" v-if="getReplyCount(comment.commentId) > 0">
              <el-button link type="primary" @click="toggleReplies(comment.commentId)" class="toggle-replies-btn">
                <el-icon v-if="!expandedComments[comment.commentId]"><ArrowRight /></el-icon>
                <el-icon v-else><ArrowDown /></el-icon>
                {{ expandedComments[comment.commentId] ? '收起回复' : `展开${getReplyCount(comment.commentId)}条回复` }}
              </el-button>
              
              <!-- 展开后的回复列表 -->
              <div class="reply-list" v-show="expandedComments[comment.commentId]">
                <div v-for="reply in getReplies(comment.commentId)" :key="reply.commentId" class="reply-item">
                  <div class="reply-header">
                    <span class="user-name">{{ reply.userNickName }}</span>
                    <span class="reply-time">{{ parseTime(reply.createTime) }}</span>
                  </div>
                  <div class="reply-content">{{ reply.content }}</div>
                  <div class="reply-actions">
                    <el-button link size="small" @click="handleReply(reply)">回复</el-button>
                    <el-button link size="small" @click="handleLike(reply)">点赞 ({{ reply.likeCount || 0 }})</el-button>
                    <el-button link size="small" type="danger" @click="handleDeleteComment(reply)" v-if="canDeleteComment(reply)">删除</el-button>
                  </div>
                  
                  <!-- 回复的内联回复输入框 -->
                  <div class="inline-reply-box" v-if="replyingTo === reply.commentId">
                    <el-input v-model="replyContent" placeholder="回复该评论..." size="small" @keyup.enter="submitReply(reply)">
                      <template #append>
                        <el-button type="primary" @click="submitReply(reply)">发送</el-button>
                      </template>
                    </el-input>
                    <el-button link size="small" @click="cancelReply" style="margin-left: 10px;">取消</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup name="GoodsDetail">
import { getGoods, addGoods } from "@/api/market/goods"
import { recordHistory } from "@/api/market/history"
import { listComment, addComment, delComment, getCommentsByGoodsId } from "@/api/market/comment"
import { addCart, checkCart } from "@/api/market/cart"
import { toggleFavorite, checkFavorite } from "@/api/market/favorite"
import { createOrder } from "@/api/market/order"
import { View, StarFilled, ArrowRight, ArrowDown, ChatDotRound } from '@element-plus/icons-vue'
import useUserStore from '@/store/modules/user'
import { maskPhone } from "@/utils/mask"

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const goodsInfo = ref(null)
const commentList = ref([])
const isFavorited = ref(false)
const currentImage = ref('')
const imageList = ref([])
const commentInputRef = ref(null)
const expandedComments = ref({})  // 控制评论展开/收起状态
const replyingTo = ref(null)      // 当前正在回复的评论ID
const replyContent = ref('')      // 内联回复框内容
const buying = ref(false)         // 防止重复点击购买按钮
const buyDialogVisible = ref(false)  // 购买弹窗显示
const isInCart = ref(false)          // 是否已加入购物车
const commentLoading = ref(false)    // 评论发表加载状态

// 订单表单（包含收货信息）
const orderForm = reactive({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: ''
})

const commentForm = reactive({
  goodsId: null,
  content: '',
  rating: 5,
  parentId: 0
})

// 计算属性：判断是否是自己发布的商品
const isOwnGoods = computed(() => {
  return goodsInfo.value && goodsInfo.value.sellerId == userStore.id
})

// 计算属性：获取顶级评论（parentId为0或null）
const topLevelComments = computed(() => {
  return commentList.value.filter(c => !c.parentId || c.parentId === 0)
})

// 获取某个评论的回复列表（按时间正序，最新在下面）
function getReplies(parentId) {
  return commentList.value
    .filter(c => c.parentId === parentId)
    .sort((a, b) => new Date(a.createTime) - new Date(b.createTime))
}

// 获取某个评论的回复数量
function getReplyCount(parentId) {
  return commentList.value.filter(c => c.parentId === parentId).length
}

// 切换回复展开/收起
function toggleReplies(commentId) {
  expandedComments.value[commentId] = !expandedComments.value[commentId]
}

// 图片服务器地址
const baseUrl = import.meta.env.VITE_APP_BASE_API

/** 获取完整图片URL */
function getFullImageUrl(imagePath) {
  if (!imagePath) return ''
  if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
    return imagePath
  }
  return baseUrl + imagePath
}

/** 查询商品详情 */
function getGoodsInfo() {
  const goodsId = route.params.goodsId
  loading.value = true
  getGoods(goodsId).then(response => {
    if (response.data) {
      goodsInfo.value = response.data
      if (goodsInfo.value.images) {
        // 拆分并添加baseUrl前缀
        imageList.value = goodsInfo.value.images.split(',').map(img => getFullImageUrl(img))
        currentImage.value = imageList.value[0]
      }
      commentForm.goodsId = goodsId
      checkFavoriteStatus()
      getComments()
      // 记录浏览历史
      recordHistory(goodsId)
      // 检查购物车状态
      checkCartStatus(goodsId)
    }
    

    
    loading.value = false

    // 处理跳转动作（如定位到评论区）
    nextTick(() => {
      const action = route.query.action
      if (action === 'comment') {
        const commentSection = document.querySelector('.comment-section')
        if (commentSection) {
          commentSection.scrollIntoView({ behavior: 'smooth' })
          if (commentInputRef.value) {
            commentInputRef.value.focus()
          }
        }
      }
    })
  })
}

/** 查询评论 */
function getComments() {
  getCommentsByGoodsId(route.params.goodsId).then(response => {
    commentList.value = response.data || []
  })
}

/** 检查收藏状态 */
function checkFavoriteStatus() {
  checkFavorite(route.params.goodsId).then(response => {
    isFavorited.value = response.data
  })
}

/** 检查购物车状态 */
function checkCartStatus(goodsId) {
  checkCart(goodsId).then(response => {
    isInCart.value = response.data
  }).catch(() => {
    // 忽略错误，默认不在购物车中
    isInCart.value = false
  })
}

/** 添加到购物车 */
function handleAddToCart() {
  if (isInCart.value) return
  addCart({
    goodsId: goodsInfo.value.goodsId,
    quantity: 1
  }).then(() => {
    isInCart.value = true
    proxy.$modal.msgSuccess('已添加到购物车')
  })
}

/** 收藏/取消收藏 */
function handleFavorite() {
  toggleFavorite({
    goodsId: goodsInfo.value.goodsId
  }).then(() => {
    isFavorited.value = !isFavorited.value
    proxy.$modal.msgSuccess(isFavorited.value ? '收藏成功' : '取消收藏成功')
    if (isFavorited.value) {
      goodsInfo.value.favoriteCount = (goodsInfo.value.favoriteCount || 0) + 1
    } else {
      goodsInfo.value.favoriteCount = Math.max(0, (goodsInfo.value.favoriteCount || 0) - 1)
    }
  })
}

/** 打开购买弹窗 */
function openBuyDialog() {
  // 清空表单
  orderForm.receiverName = ''
  orderForm.receiverPhone = ''
  orderForm.receiverAddress = ''
  buyDialogVisible.value = true
}

/** 立即购买 */
function handleBuyNow() {
  // 防止重复点击
  if (buying.value) {
    return
  }
  
  // 表单校验
  if (!orderForm.receiverName) {
    proxy.$modal.msgWarning('请输入收货人姓名')
    return
  }
  if (!orderForm.receiverPhone) {
    proxy.$modal.msgWarning('请输入联系电话')
    return
  }
  if (!orderForm.receiverAddress) {
    proxy.$modal.msgWarning('请输入收货地址')
    return
  }
  
  buying.value = true
  
  createOrder({
    goodsId: goodsInfo.value.goodsId,
    quantity: 1,
    price: goodsInfo.value.price,
    totalAmount: goodsInfo.value.price,
    receiverName: orderForm.receiverName,
    receiverPhone: orderForm.receiverPhone,
    receiverAddress: orderForm.receiverAddress
  }).then(response => {
    buyDialogVisible.value = false
    router.push('/market/order/detail/' + response.data)
  }).catch(() => {
    proxy.$modal.msgError('创建订单失败')
  }).finally(() => {
    buying.value = false
  })
}

/** 提交评论 */
function handleSubmitComment() {
  if (!commentForm.content) {
    proxy.$modal.msgWarning('请输入评论内容')
    return
  }
  commentLoading.value = true
  addComment(commentForm).then(() => {
    proxy.$modal.msgSuccess('评论成功')
    commentForm.content = ''
    commentForm.rating = 5
    commentForm.parentId = 0  // 重置parentId
    getComments()
  }).finally(() => {
    commentLoading.value = false
  })
}

/** 回复评论 - 显示内联回复框 */
function handleReply(comment) {
  replyingTo.value = comment.commentId
  replyContent.value = ''
  // 展开回复列表（如果是回复顶级评论）
  if (!comment.parentId || comment.parentId === 0) {
    expandedComments.value[comment.commentId] = true
  }
}

/** 提交内联回复 */
function submitReply(comment) {
  if (!replyContent.value.trim()) {
    proxy.$modal.msgWarning('请输入回复内容')
    return
  }
  
  // 获取顶级评论的ID（如果当前评论有parentId，说明它是回复，需要找到顶级评论）
  const topParentId = comment.parentId && comment.parentId !== 0 ? comment.parentId : comment.commentId
  
  const replyData = {
    goodsId: goodsInfo.value.goodsId,
    content: replyContent.value,
    parentId: topParentId,  // 始终使用顶级评论的ID
    rating: 5
  }
  
  addComment(replyData).then(() => {
    proxy.$modal.msgSuccess('回复成功')
    replyContent.value = ''
    replyingTo.value = null
    getComments()
    // 展开回复列表
    expandedComments.value[topParentId] = true
  })
}

/** 取消回复 */
function cancelReply() {
  replyingTo.value = null
  replyContent.value = ''
}

/** 点赞评论（切换模式） */
function handleLike(comment) {
  // 检查是否已点赞（使用本地状态）
  if (comment.isLiked) {
    // 取消点赞
    comment.likeCount = Math.max(0, (comment.likeCount || 0) - 1)
    comment.isLiked = false
    proxy.$modal.msgSuccess('已取消点赞')
  } else {
    // 点赞
    comment.likeCount = (comment.likeCount || 0) + 1
    comment.isLiked = true
    proxy.$modal.msgSuccess('点赞成功')
  }
}

/** 判断是否可以删除评论（评论作者或管理员） */
function canDeleteComment(comment) {
  const currentUserId = userStore.userId || userStore.id
  const isAdmin = userStore.roles && userStore.roles.includes('admin')
  return comment.userId == currentUserId || isAdmin
}

/** 删除评论 */
function handleDeleteComment(comment) {
  proxy.$modal.confirm('确定要删除这条评论吗？').then(() => {
    delComment(comment.commentId).then(() => {
      proxy.$modal.msgSuccess('删除成功')
      getComments()
    })
  }).catch(() => {})
}

/** 私信联系卖家 */
function handleContactSeller() {
  if (!goodsInfo.value || !goodsInfo.value.sellerId) {
    proxy.$modal.msgWarning('卖家信息不完整')
    return
  }
  router.push({
    path: '/user/profile',
    query: {
      activeTab: 'myMessage',
      chatUserId: goodsInfo.value.sellerId,
      chatUserName: goodsInfo.value.sellerNickName || '卖家',
      chatUserAvatar: goodsInfo.value.sellerAvatar
    }
  })
}

onMounted(() => {
  getGoodsInfo()
})
</script>

<style scoped lang="scss">
.goods-detail {
  h1 {
    font-size: 24px;
    margin-bottom: 20px;
  }

  .price-info {
    margin-bottom: 20px;

    .current-price {
      font-size: 32px;
      color: #f56c6c;
      font-weight: bold;
      margin-right: 15px;
    }

    .original-price {
      font-size: 16px;
      color: #999;
      text-decoration: line-through;
    }
  }

  .meta-info {
    background: #f5f5f5;
    padding: 15px;
    border-radius: 4px;
    margin-bottom: 20px;

    .meta-item {
      margin-bottom: 10px;

      &.flex-between {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .label {
        color: #666;
        font-weight: bold;
      }
    }
  }

  .action-buttons {
    margin-top: 30px;

    .el-button {
      margin-right: 10px;
    }
  }

  .stats-row {
    display: flex;
    justify-content: flex-end;
    gap: 20px;
    margin-top: 15px;
    color: #909399;
    font-size: 14px;

    .stat-item {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
}

.no-image {
  width: 100%;
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
  color: #999;
  border-radius: 8px;
}

.thumbnail-list {
  display: flex;
  gap: 10px;
  margin-top: 10px;

  .thumbnail {
    width: 80px;
    height: 80px;
    border: 2px solid transparent;
    border-radius: 4px;
    cursor: pointer;

    &.active {
      border-color: #409eff;
    }
  }
}

.goods-desc {
  padding: 20px;
  background: #f9f9f9;
  border-radius: 4px;
  min-height: 100px;
}

.comment-section {
  .comment-item {
    padding: 15px;
    border-bottom: 1px solid #eee;
    margin-bottom: 15px;

    .comment-header {
      display: flex;
      align-items: center;
      gap: 15px;
      margin-bottom: 10px;

      .user-name {
        font-weight: bold;
      }

      .comment-time {
        color: #999;
        font-size: 12px;
        margin-left: auto;
      }
    }

    .comment-content {
      margin-bottom: 10px;
      line-height: 1.6;
    }

    .comment-actions {
      display: flex;
      gap: 15px;
    }
    
    // 内联回复框样式
    .inline-reply-box {
      display: flex;
      align-items: center;
      margin-top: 10px;
      padding: 10px;
      background: #f5f7fa;
      border-radius: 6px;
      
      .el-input {
        flex: 1;
      }
    }
    // 回复区域样式
    .reply-section {
      margin-top: 10px;
      padding-left: 20px;
      border-left: 2px solid #e4e7ed;
      
      .toggle-replies-btn {
        margin-bottom: 10px;
        font-size: 13px;
      }
      
      .reply-list {
        .reply-item {
          background: #fafafa;
          padding: 12px;
          border-radius: 6px;
          margin-bottom: 8px;
          
          .reply-header {
            display: flex;
            align-items: center;
            gap: 10px;
            margin-bottom: 6px;
            
            .user-name {
              font-weight: 500;
              font-size: 13px;
              color: #409eff;
            }
            
            .reply-time {
              color: #999;
              font-size: 11px;
              margin-left: auto;
            }
          }
          
          .reply-content {
            font-size: 13px;
            line-height: 1.5;
            color: #606266;
            margin-bottom: 6px;
          }
          
          .reply-actions {
            display: flex;
            gap: 10px;
          }
        }
      }
    }
  }
}
</style>


