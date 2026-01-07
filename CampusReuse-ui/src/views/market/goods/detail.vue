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
                    <span class="label">浏览次数：</span>
                    <span>{{ goodsInfo.viewCount || 0 }}</span>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="meta-item">
                    <span class="label">收藏次数：</span>
                    <span>{{ goodsInfo.favoriteCount || 0 }}</span>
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
                  <div class="meta-item">
                    <span class="label">联系方式：</span>
                    <span>{{ goodsInfo.contactWay || '未提供' }}</span>
                  </div>
                </el-col>
              </el-row>
            </div>
            <div class="action-buttons">
              <el-button type="primary" size="large" @click="handleAddToCart" :disabled="goodsInfo.goodsStatus !== '0'">
                <i class="el-icon-shopping-cart-full"></i> 加入购物车
              </el-button>
              <el-button size="large" @click="handleFavorite" :type="isFavorited ? 'danger' : ''">
                <i class="el-icon-star-on"></i> {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
              <el-button type="success" size="large" @click="handleBuyNow" :disabled="goodsInfo.goodsStatus !== '0'">
                立即购买
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>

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
            <el-rate v-model="commentForm.rating" show-score text-color="#ff9900" />
            <el-button type="primary" @click="handleSubmitComment" style="margin-left: 20px">提交评论</el-button>
          </el-form-item>
        </el-form>

        <div class="comment-list">
          <div v-for="comment in commentList" :key="comment.commentId" class="comment-item">
            <div class="comment-header">
              <span class="user-name">{{ comment.userNickName }}</span>
              <el-rate v-model="comment.rating" disabled size="small" />
              <span class="comment-time">{{ parseTime(comment.createTime) }}</span>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            <div class="comment-actions">
              <el-button link @click="handleReply(comment)">回复</el-button>
              <el-button link><i class="el-icon-thumb"></i> 点赞 ({{ comment.likeCount || 0 }})</el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup name="GoodsDetail">
import { getGoods, addGoods, addFavorite, delFavorite } from "@/api/market/goods"
import { recordHistory } from "@/api/market/history"
import { listComment, addComment, delComment, getCommentsByGoodsId } from "@/api/market/comment"
import { addCart } from "@/api/market/cart"
import { toggleFavorite, checkFavorite } from "@/api/market/favorite"
import { createOrder } from "@/api/market/order"

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()

const loading = ref(true)
const goodsInfo = ref(null)
const commentList = ref([])
const isFavorited = ref(false)
const currentImage = ref('')
const imageList = ref([])
const commentInputRef = ref(null)

const commentForm = reactive({
  goodsId: null,
  content: '',
  rating: 5,
  parentId: 0
})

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

/** 添加到购物车 */
function handleAddToCart() {
  addCart({
    goodsId: goodsInfo.value.goodsId,
    quantity: 1
  }).then(() => {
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

/** 立即购买 */
function handleBuyNow() {
  createOrder({
    goodsId: goodsInfo.value.goodsId,
    quantity: 1,
    price: goodsInfo.value.price,
    totalAmount: goodsInfo.value.price
  }).then(response => {
    router.push('/market/order/detail/' + response.data)
  })
}

/** 提交评论 */
function handleSubmitComment() {
  if (!commentForm.content) {
    proxy.$modal.msgWarning('请输入评论内容')
    return
  }
  addComment(commentForm).then(() => {
    proxy.$modal.msgSuccess('评论成功')
    commentForm.content = ''
    commentForm.rating = 5
    getComments()
  })
}

/** 回复评论 */
function handleReply(comment) {
  commentForm.parentId = comment.commentId
  proxy.$modal.msgInfo('回复功能开发中')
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
  }
}
</style>


