<template>
  <div class="my-goods-detail-container" v-loading="loading">
    <el-page-header @back="goBack" :title="'返回'" :content="'商品详情'" style="margin-bottom: 20px;" />

    <el-card v-if="goods" class="goods-card">
      <!-- 商品图片轮播 -->
      <div class="image-section">
        <el-carousel v-if="imageList.length > 0" :autoplay="false" height="300px" indicator-position="outside">
          <el-carousel-item v-for="(img, index) in imageList" :key="index">
            <el-image :src="img" fit="contain" style="width: 100%; height: 100%">
              <template #error>
                <div class="image-error">
                  <el-icon :size="40"><Picture /></el-icon>
                  <span>图片加载失败</span>
                </div>
              </template>
            </el-image>
          </el-carousel-item>
        </el-carousel>
        <div v-else class="no-image">
          <el-icon :size="60"><Picture /></el-icon>
          <span>暂无图片</span>
        </div>
      </div>

      <!-- 商品信息 -->
      <el-descriptions title="商品信息" :column="2" border class="goods-descriptions">
        <el-descriptions-item label="商品标题" :span="2">
          <span class="goods-title">{{ goods.goodsTitle }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="售价">
          <span class="price">¥{{ goods.price }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="原价">
          <span class="original-price" v-if="goods.originalPrice">¥{{ goods.originalPrice }}</span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="商品分类">
          {{ goods.categoryName || '未分类' }}
        </el-descriptions-item>
        <el-descriptions-item label="商品状态">
          <el-tag :type="getStatusType(goods.goodsStatus)">{{ getStatusText(goods.goodsStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="交易地点">
          {{ goods.location || '未指定' }}
        </el-descriptions-item>
        <el-descriptions-item label="联系方式">
          {{ goods.contactWay || '未提供' }}
        </el-descriptions-item>
        <el-descriptions-item label="浏览次数">
          {{ goods.viewCount || 0 }} 次
        </el-descriptions-item>
        <el-descriptions-item label="收藏次数">
          {{ goods.favoriteCount || 0 }} 次
        </el-descriptions-item>
        <el-descriptions-item label="发布时间" :span="2">
          {{ goods.createTime }}
        </el-descriptions-item>
        <el-descriptions-item label="商品描述" :span="2">
          <div v-html="goods.goodsDesc || '暂无描述'" class="goods-desc"></div>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 操作按钮区域 -->
      <div class="action-section">
        <!-- 在售状态：显示下架按钮 -->
        <el-button 
          v-if="goods.goodsStatus === '0'" 
          type="warning" 
          size="large"
          :loading="statusLoading"
          @click="handleOffShelf"
        >
          <el-icon><SoldOut /></el-icon>
          下架商品
        </el-button>

        <!-- 已下架状态：显示上架按钮 -->
        <el-button 
          v-if="goods.goodsStatus === '2'" 
          type="success" 
          size="large"
          :loading="statusLoading"
          @click="handleOnShelf"
        >
          <el-icon><Sell /></el-icon>
          重新上架
        </el-button>

        <!-- 编辑按钮 -->
        <el-button 
          type="primary" 
          size="large"
          @click="handleEdit"
        >
          <el-icon><Edit /></el-icon>
          编辑商品
        </el-button>

        <!-- 已售状态提示 -->
        <el-alert 
          v-if="goods.goodsStatus === '1'" 
          title="该商品已售出，无法操作" 
          type="info" 
          :closable="false" 
          show-icon 
        />

        <!-- 待审核状态提示 -->
        <el-alert 
          v-if="goods.goodsStatus === '3'" 
          title="该商品正在审核中，请耐心等待" 
          type="warning" 
          :closable="false" 
          show-icon 
        />
      </div>
    </el-card>

    <!-- 空状态 -->
    <el-empty v-if="!loading && !goods" description="商品不存在或已被删除">
      <el-button type="primary" @click="goBack">返回列表</el-button>
    </el-empty>
  </div>
</template>

<script setup name="MyGoodsDetail">
import { getGoods, updateGoodsStatus } from "@/api/market/goods"
import { Picture, SoldOut, Sell, Edit } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const statusLoading = ref(false)
const goods = ref(null)
const imageList = ref([])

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

/** 获取商品详情 */
async function fetchGoodsDetail() {
  const goodsId = route.params.goodsId
  if (!goodsId) {
    loading.value = false
    return
  }

  try {
    loading.value = true
    const res = await getGoods(goodsId)
    if (res.data) {
      goods.value = res.data
      // 处理图片列表
      if (goods.value.images) {
        imageList.value = goods.value.images.split(',').map(img => getFullImageUrl(img))
      }
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
    ElMessage.error('获取商品详情失败')
  } finally {
    loading.value = false
  }
}

/** 获取状态标签类型 */
function getStatusType(status) {
  const map = {
    '0': 'success',  // 在售
    '1': 'info',     // 已售
    '2': 'danger',   // 已下架
    '3': 'warning'   // 待审核
  }
  return map[status] || 'info'
}

/** 获取状态文本 */
function getStatusText(status) {
  const map = {
    '0': '在售中',
    '1': '已售出',
    '2': '已下架',
    '3': '待审核'
  }
  return map[status] || '未知'
}

/** 下架商品 */
async function handleOffShelf() {
  try {
    await ElMessageBox.confirm(
      '确定要下架该商品吗？下架后该商品将不会在商品大厅中展示。',
      '下架确认',
      {
        confirmButtonText: '确认下架',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    statusLoading.value = true
    await updateGoodsStatus(goods.value.goodsId, '2')
    
    // 即时更新状态
    goods.value.goodsStatus = '2'
    ElMessage.success('商品已下架')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('下架失败:', error)
      ElMessage.error('下架失败，请稍后重试')
    }
  } finally {
    statusLoading.value = false
  }
}

/** 上架商品 */
async function handleOnShelf() {
  try {
    await ElMessageBox.confirm(
      '确定要重新上架该商品吗？上架后该商品将在商品大厅中展示。',
      '上架确认',
      {
        confirmButtonText: '确认上架',
        cancelButtonText: '取消',
        type: 'success'
      }
    )

    statusLoading.value = true
    await updateGoodsStatus(goods.value.goodsId, '0')
    
    // 即时更新状态
    goods.value.goodsStatus = '0'
    ElMessage.success('商品已上架')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('上架失败:', error)
      ElMessage.error('上架失败，请稍后重试')
    }
  } finally {
    statusLoading.value = false
  }
}

/** 编辑商品 */
function handleEdit() {
  router.push({ path: '/member/goods/edit/' + goods.value.goodsId })
}

/** 返回上一页 */
function goBack() {
  router.push({ path: '/user/profile', query: { activeTab: 'myGoods' } })
}

onMounted(() => {
  fetchGoodsDetail()
})
</script>

<style scoped lang="scss">
.my-goods-detail-container {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.goods-card {
  border-radius: 12px;
  overflow: hidden;
}

.image-section {
  margin-bottom: 20px;
  
  .el-carousel {
    border-radius: 8px;
    overflow: hidden;
  }
  
  .image-error,
  .no-image {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 300px;
    background: #f5f7fa;
    color: #909399;
    gap: 10px;
  }
}

.goods-descriptions {
  :deep(.el-descriptions__label) {
    width: 100px;
    font-weight: 600;
    background: #fafafa;
  }
  
  .goods-title {
    font-size: 18px;
    font-weight: bold;
    color: #303133;
  }
  
  .price {
    font-size: 24px;
    font-weight: bold;
    color: #f56c6c;
  }
  
  .original-price {
    font-size: 14px;
    color: #909399;
    text-decoration: line-through;
  }
  
  .goods-desc {
    line-height: 1.6;
    color: #606266;
  }
}

.action-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 15px;
  align-items: center;
  flex-wrap: wrap;
  
  .el-button {
    min-width: 140px;
  }
  
  .el-alert {
    flex: 1;
    min-width: 200px;
  }
}
</style>
