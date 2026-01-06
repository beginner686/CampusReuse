<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="商品标题">
          <el-input v-model="queryParams.goodsTitle" placeholder="请输入商品标题" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="选择分类" clearable style="width: 150px">
            <el-option v-for="item in categoryList" :key="item.categoryId" :label="item.categoryName" :value="item.categoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格区间">
          <el-input v-model="queryParams.params.beginPrice" placeholder="最低价" style="width: 100px" />
          <span style="margin: 0 10px">-</span>
          <el-input v-model="queryParams.params.endPrice" placeholder="最高价" style="width: 100px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 商品列表 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6" v-for="item in goodsList" :key="item.goodsId" style="margin-bottom: 20px">
        <el-card shadow="hover" class="goods-card" @click="handleView(item.goodsId)">
          <div class="goods-image">
            <el-image
              v-if="item.images"
              :src="getFirstImage(item.images)"
              fit="cover"
              style="width: 100%; height: 200px"
              :preview-src-list="getImageList(item.images)"
            />
            <div v-else class="no-image">暂无图片</div>
          </div>
          <div class="goods-info">
            <div class="goods-title">{{ item.goodsTitle }}</div>
            <div class="goods-price">¥{{ item.price }}</div>
            <div class="goods-meta">
              <span><i class="el-icon-view"></i> {{ item.viewCount || 0 }}</span>
              <span><i class="el-icon-star-on"></i> {{ item.favoriteCount || 0 }}</span>
            </div>
            <div class="goods-status">
              <el-tag v-if="item.goodsStatus === '0'" type="success" size="small">在售</el-tag>
              <el-tag v-else-if="item.goodsStatus === '1'" type="info" size="small">已售</el-tag>
              <el-tag v-else type="danger" size="small">下架</el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script setup name="GoodsList">
import { listGoods, getGoods } from "@/api/market/goods"
import { getCategoryTree } from "@/api/market/category"

const { proxy } = getCurrentInstance()
const router = useRouter()

const goodsList = ref([])
const categoryList = ref([])
const loading = ref(true)
const total = ref(0)

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 12,
    goodsTitle: null,
    categoryId: null,
    goodsStatus: '0', // 只显示在售商品
    auditStatus: '1', // 只显示已审核通过的商品
    params: {
      beginPrice: null,
      endPrice: null
    }
  }
})

const { queryParams } = toRefs(data)

/** 查询商品列表 */
function getList() {
  loading.value = true
  listGoods(queryParams.value).then(response => {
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
  queryParams.value.params.beginPrice = null
  queryParams.value.params.endPrice = null
  handleQuery()
}

/** 查看商品详情 */
function handleView(goodsId) {
  router.push('/market/goods/detail/' + goodsId)
}

/** 获取第一张图片 */
function getFirstImage(images) {
  if (!images) return ''
  const imageList = images.split(',')
  return imageList[0]
}

/** 获取图片列表 */
function getImageList(images) {
  if (!images) return []
  return images.split(',')
}

onMounted(() => {
  getList()
  getCategoryData()
})
</script>

<style scoped lang="scss">
.search-card {
  margin-bottom: 20px;
}

.goods-card {
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
}

.goods-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  border-radius: 4px;
  margin-bottom: 10px;

  .no-image {
    width: 100%;
    height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #f5f5f5;
    color: #999;
  }
}

.goods-info {
  .goods-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 10px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .goods-price {
    font-size: 20px;
    color: #f56c6c;
    font-weight: bold;
    margin-bottom: 10px;
  }

  .goods-meta {
    display: flex;
    justify-content: space-between;
    color: #999;
    font-size: 12px;
    margin-bottom: 10px;

    span {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }

  .goods-status {
    text-align: right;
  }
}
</style>


