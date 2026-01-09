<template>
  <div class="goods-mall-container">
    <!-- 顶部横幅 -->
    <div class="mall-banner">
      <div class="banner-content">
        <h1>校园闲置物品交易平台</h1>
        <p>发现好物，低价入手，让闲置流动起来</p>
      </div>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="商品标题">
          <el-input v-model="queryParams.goodsTitle" placeholder="搜索商品" clearable style="width: 200px" @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="选择分类" clearable style="width: 150px">
            <el-option v-for="item in categoryList" :key="item.categoryId" :label="item.categoryName" :value="item.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格区间">
          <el-input v-model="queryParams.minPrice" placeholder="最低价" style="width: 100px" />
          <span style="margin: 0 10px">-</span>
          <el-input v-model="queryParams.maxPrice" placeholder="最高价" style="width: 100px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 排序栏 -->
    <div class="sort-bar">
      <span class="sort-label">排序：</span>
      <el-radio-group v-model="sortType" @change="handleSort">
        <el-radio-button value="default">默认</el-radio-button>
        <el-radio-button value="price_asc">价格↑</el-radio-button>
        <el-radio-button value="price_desc">价格↓</el-radio-button>
        <el-radio-button value="time">最新</el-radio-button>
        <el-radio-button value="hot">热度</el-radio-button>
      </el-radio-group>
      <span class="goods-count">共 {{ total }} 件商品</span>
      <el-button type="primary" icon="Plus" class="publish-btn" @click="handlePublish">发布商品</el-button>
    </div>

    <!-- 商品列表 -->
    <el-row :gutter="20" v-loading="loading">
      <el-col :span="6" v-for="item in goodsList" :key="item.goodsId" style="margin-bottom: 20px">
        <el-card shadow="hover" class="goods-card" @click="handleView(item.goodsId)">
          <div class="goods-image">
            <el-image
              v-if="item.images"
              :src="getFirstImage(item.images)"
              fit="cover"
              style="width: 100%; height: 200px"
            />
            <div v-else class="no-image">暂无图片</div>
            <div class="goods-tag" v-if="isNew(item.createTime)">
              <el-tag type="danger" size="small">新品</el-tag>
            </div>
          </div>
          <div class="goods-info">
            <div class="goods-title">{{ item.goodsTitle }}</div>
            <div class="goods-category">
              <el-tag size="small" type="info">{{ item.categoryName || '未分类' }}</el-tag>
            </div>
            <div class="goods-bottom">
              <div class="goods-price">¥{{ item.price }}</div>
              <div class="goods-meta">
                <span><el-icon><View /></el-icon> {{ item.viewCount || 0 }}</span>
                <span><el-icon><StarFilled /></el-icon> {{ item.favoriteCount || 0 }}</span>
              </div>
            </div>
            <div class="goods-footer">
              <span class="goods-time">{{ formatTime(item.createTime) }}</span>
              <span class="goods-seller">{{ item.sellerNickName || '匿名' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty v-if="!loading && goodsList.length === 0" description="暂无商品，快去发布吧~">
      <el-button type="primary" @click="handlePublish">发布商品</el-button>
    </el-empty>

    <!-- 分页 -->
    <div class="pagination-container">
      <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
      />
    </div>

    <!-- 发布商品弹窗 -->
    <el-dialog v-model="publishOpen" title="发布商品" width="600px" append-to-body :close-on-click-modal="false">
      <el-form ref="publishFormRef" :model="publishForm" :rules="publishRules" label-width="100px">
        <el-form-item label="商品名称" prop="goodsTitle">
          <el-input v-model="publishForm.goodsTitle" placeholder="请输入商品名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-tree-select
            v-model="publishForm.categoryId"
            :data="categoryTree"
            :props="{ value: 'categoryId', label: 'categoryName', children: 'children' }"
            placeholder="请选择分类"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input-number
            v-model="publishForm.price"
            :min="0"
            :precision="2"
            :step="1"
            placeholder="请输入价格"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399">元</span>
        </el-form-item>
        <el-form-item label="商品图片" prop="images">
          <image-upload v-model="publishForm.images" :limit="5" />
          <div class="upload-tip">最多上传5张图片，建议尺寸800x800</div>
        </el-form-item>
        <el-form-item label="商品描述" prop="goodsDesc">
          <el-input
            v-model="publishForm.goodsDesc"
            type="textarea"
            :rows="4"
            placeholder="请描述商品的品牌、规格、新旧程度等信息"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="交易地点">
          <el-input v-model="publishForm.location" placeholder="请输入您方便的交易地点，如：学校东门" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="publishForm.contactWay" placeholder="请输入您的联系方式，如：微信号、手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelPublish">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitPublish">发 布</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="GoodsMall">
import { listMallGoods, addGoods } from "@/api/market/goods"
import { getCategoryTree } from "@/api/market/category"
import { generateAssist, estimatePrice } from "@/api/market/ai"
import { View, StarFilled } from '@element-plus/icons-vue'
import eventBus from '@/utils/eventBus'

const { proxy } = getCurrentInstance()
const router = useRouter()
const route = useRoute()

const goodsList = ref([])
const categoryList = ref([])
const categoryTree = ref([])
const loading = ref(true)
const total = ref(0)
const sortType = ref('default')

// 发布商品相关
const publishOpen = ref(false)
const submitLoading = ref(false)
const aiGenerating = ref(false)
const aiEstimating = ref(false)
const publishFormRef = ref(null)
const publishForm = ref({
  goodsTitle: '',
  categoryId: null,
  price: null,
  images: [],
  goodsDesc: '',
  location: '',
  contactWay: ''
})
const publishRules = {
  goodsTitle: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 50, message: '商品名称长度2-50个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入商品价格', trigger: 'blur' }
  ]
}

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 12,
    goodsTitle: null,
    categoryId: null,
    minPrice: null,
    maxPrice: null,
    orderByColumn: null,
    isAsc: null
  }
})

const { queryParams } = toRefs(data)

/** 查询商品列表 */
function getList() {
  loading.value = true
  listMallGoods(queryParams.value).then(response => {
    goodsList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 查询分类列表 */
function getCategoryData() {
  getCategoryTree().then(response => {
    categoryList.value = response.data
  })
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  queryParams.value.goodsTitle = null
  queryParams.value.categoryId = null
  queryParams.value.minPrice = null
  queryParams.value.maxPrice = null
  sortType.value = 'default'
  queryParams.value.orderByColumn = null
  queryParams.value.isAsc = null
  handleQuery()
}

/** 排序处理 */
function handleSort() {
  switch (sortType.value) {
    case 'price_asc':
      queryParams.value.orderByColumn = 'price'
      queryParams.value.isAsc = 'asc'
      break
    case 'price_desc':
      queryParams.value.orderByColumn = 'price'
      queryParams.value.isAsc = 'desc'
      break
    case 'time':
      queryParams.value.orderByColumn = 'create_time'
      queryParams.value.isAsc = 'desc'
      break
    case 'hot':
      queryParams.value.orderByColumn = 'view_count'
      queryParams.value.isAsc = 'desc'
      break
    default:
      queryParams.value.orderByColumn = null
      queryParams.value.isAsc = null
  }
  handleQuery()
}

/** 查看商品详情 */
function handleView(goodsId) {
  router.push('/mall/detail/' + goodsId)
}

// 图片服务器地址
const baseUrl = import.meta.env.VITE_APP_BASE_API

/** 获取第一张图片 */
function getFirstImage(images) {
  if (!images) return ''
  const imageList = images.split(',')
  const firstImage = imageList[0]
  // 如果已经是完整URL则直接返回，否则拼接baseUrl
  if (firstImage.startsWith('http://') || firstImage.startsWith('https://')) {
    return firstImage
  }
  return baseUrl + firstImage
}

/** 判断是否为新品（7天内） */
function isNew(createTime) {
  if (!createTime) return false
  const now = new Date()
  const create = new Date(createTime)
  const diff = now.getTime() - create.getTime()
  return diff < 7 * 24 * 60 * 60 * 1000
}

/** 格式化发布时间 */
function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (24 * 60 * 60 * 1000))
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return days + '天前'
  if (days < 30) return Math.floor(days / 7) + '周前'
  return (date.getMonth() + 1) + '月' + date.getDate() + '日'
}

/** 打开发布商品弹窗 */
function handlePublish() {
  resetPublishForm()
  // 获取分类树数据
  getCategoryTree().then(response => {
    categoryTree.value = response.data
  })
  publishOpen.value = true
}

/** 重置发布表单 */
function resetPublishForm() {
  publishForm.value = {
    goodsTitle: '',
    categoryId: null,
    price: null,
    images: [],
    goodsDesc: '',
    location: '',
    contactWay: ''
  }
  if (publishFormRef.value) {
    publishFormRef.value.resetFields()
  }
}

/** 取消发布 */
function cancelPublish() {
  publishOpen.value = false
  resetPublishForm()
}

/** 提交发布商品 */
function submitPublish() {
  publishFormRef.value.validate(valid => {
    if (valid) {
      submitLoading.value = true
      // 处理图片数据
      const formData = { ...publishForm.value }
      if (Array.isArray(formData.images)) {
        formData.images = formData.images.join(',')
      }
      addGoods(formData).then(() => {
        proxy.$modal.msgSuccess('发布成功！商品将在审核通过后展示')
        publishOpen.value = false
        resetPublishForm()
        getList() // 刷新列表
      }).finally(() => {
        submitLoading.value = false
      })
    }
  })
}

/** AI 生成文案 */
function handleAIGenerate() {
  if (!publishForm.value.goodsTitle) {
    proxy.$modal.msgWarning("请先输入商品名称")
    return
  }
  
  aiGenerating.value = true
  
  // 获取分类名称
  let categoryName = "其他"
  if (publishForm.value.categoryId && categoryTree.value.length > 0) {
    const findCategory = (list, id) => {
      for (const item of list) {
        if (item.categoryId === id) return item.categoryName
        if (item.children) {
          const found = findCategory(item.children, id)
          if (found) return found
        }
      }
      return null
    }
    categoryName = findCategory(categoryTree.value, publishForm.value.categoryId) || "其他"
  }
  
  const loading = proxy.$loading({
    lock: true,
    text: "✨ AI 正在为您生成文案，请稍等...",
    background: "rgba(0, 0, 0, 0.7)",
  })

  generateAssist({
    keyword: publishForm.value.goodsTitle,
    category: categoryName
  }).then(response => {
    loading.close()
    const data = response.data
    if (data) {
      // 填充描述
      if (data.description && !publishForm.value.goodsDesc) {
        publishForm.value.goodsDesc = data.description
      }
      // 填充价格
      if (data.priceRange && !publishForm.value.price) {
        const prices = data.priceRange.match(/\d+/g)
        if (prices && prices.length > 0) {
          publishForm.value.price = parseFloat(prices[0])
        }
      }
      proxy.$modal.msgSuccess("AI 文案生成成功")
    }
    aiGenerating.value = false
  }).catch(() => {
    loading.close()
    aiGenerating.value = false
  })
}

/** AI 帮我估价 */
function handleAIEstimate() {
  if (!publishForm.value.goodsTitle) {
    proxy.$modal.msgWarning("请先输入商品名称")
    return
  }
  
  aiEstimating.value = true
  
  // 获取分类名称
  let categoryName = "其他"
  if (publishForm.value.categoryId && categoryTree.value.length > 0) {
    const findCategory = (list, id) => {
      for (const item of list) {
        if (item.categoryId === id) return item.categoryName
        if (item.children) {
          const found = findCategory(item.children, id)
          if (found) return found
        }
      }
      return null
    }
    categoryName = findCategory(categoryTree.value, publishForm.value.categoryId) || "其他"
  }
  
  const loading = proxy.$loading({
    lock: true,
    text: "💰 AI 正在查询全网价格为您估价，请稍等...",
    background: "rgba(0, 0, 0, 0.7)",
  })

  estimatePrice({
    keyword: publishForm.value.goodsTitle,
    category: categoryName,
    condition: "九成新"
  }).then(response => {
    loading.close()
    const data = response.data
    if (data) {
      let message = "AI 估价结果："
      if (data.priceRange) {
        message += `建议价格 ${data.priceRange} 元`
      }
      if (data.reasoning) {
        message += `\n理由：${data.reasoning}`
      }
      proxy.$modal.alert(message, "智能估价结果")
      
      // 如果还没填价格，自动填充
      if (!publishForm.value.price && data.priceRange) {
        const prices = data.priceRange.match(/\d+/g)
        if (prices && prices.length > 0) {
          publishForm.value.price = parseFloat(prices[0])
        }
      }
    }
    aiEstimating.value = false
  }).catch(() => {
    loading.close()
    aiEstimating.value = false
  })
}

onMounted(() => {
  const queryId = route.query.categoryId
  if (queryId) {
    queryParams.value.categoryId = parseInt(queryId)
  }
  getList()
  getCategoryData()
  
  // 监听悬浮球事件
  eventBus.on('ai-generate', handleAIGenerate)
  eventBus.on('ai-estimate', handleAIEstimate)
})

onUnmounted(() => {
  // 移除事件监听
  eventBus.off('ai-generate', handleAIGenerate)
  eventBus.off('ai-estimate', handleAIEstimate)
})
</script>

<style scoped lang="scss">
.goods-mall-container {
  background: #f5f7fa;
  min-height: calc(100vh - 64px);
}

.mall-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 40px;
  margin: -20px -20px 20px -20px;
  color: #fff;
  text-align: center;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><circle cx="50" cy="50" r="40" fill="rgba(255,255,255,0.05)"/></svg>');
    background-size: 300px 300px;
    animation: float 20s ease-in-out infinite;
  }

  @keyframes float {
    0%, 100% { transform: translateY(0) rotate(0deg); }
    50% { transform: translateY(-20px) rotate(5deg); }
  }

  .banner-content {
    position: relative;
    z-index: 1;
    
    h1 {
      font-size: 36px;
      margin-bottom: 15px;
      font-weight: bold;
      text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
    }
    p {
      font-size: 18px;
      opacity: 0.95;
      margin-bottom: 0;
    }
  }
}

.search-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.sort-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px 20px;
  background: #fff;
  border-radius: 8px;

  .sort-label {
    margin-right: 15px;
    color: #606266;
  }

  .goods-count {
    margin-left: auto;
    color: #909399;
    font-size: 14px;
  }

  .publish-btn {
    margin-left: 20px;
  }
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.goods-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 12px;
  overflow: hidden;

  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
  }

  :deep(.el-card__body) {
    padding: 0;
  }
}

.goods-image {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;

  .no-image {
    width: 100%;
    height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #f5f5f5;
    color: #999;
  }

  .goods-tag {
    position: absolute;
    top: 10px;
    left: 10px;
  }
}

.goods-info {
  padding: 15px;

  .goods-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    color: #303133;
  }

  .goods-category {
    margin-bottom: 10px;
  }

  .goods-bottom {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
  }

  .goods-price {
    font-size: 22px;
    color: #f56c6c;
    font-weight: bold;
  }

  .goods-meta {
    display: flex;
    gap: 12px;
    color: #909399;
    font-size: 12px;

    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }

  .goods-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 12px;
    color: #909399;
    padding-top: 10px;
    border-top: 1px solid #eee;

    .goods-time {
      color: #c0c4cc;
    }

    .goods-seller {
      color: #606266;
    }
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
