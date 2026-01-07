<template>
  <div class="my-goods-container">
    <!-- 商品列表 -->
    <el-table v-loading="loading" :data="goodsList" style="width: 100%">
      <el-table-column label="商品名称" prop="goodsTitle" min-width="180" show-overflow-tooltip />
      <el-table-column label="价格" prop="price" width="100" align="center">
        <template #default="scope">
          <span class="price-text">¥{{ scope.row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商品状态" prop="goodsStatus" width="100" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.goodsStatus === '0'" type="success">在售</el-tag>
          <el-tag v-else-if="scope.row.goodsStatus === '1'" type="info">已售</el-tag>
          <el-tag v-else-if="scope.row.goodsStatus === '2'" type="danger">下架</el-tag>
          <el-tag v-else type="warning">待审核</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" prop="createTime" width="160" align="center" />
      <el-table-column label="操作" width="120" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="primary" @click="handleEdit(scope.row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <el-empty v-if="!loading && goodsList.length === 0" description="您还没有发布任何商品">
      <el-button type="primary" @click="handlePublish">发布商品</el-button>
    </el-empty>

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

<script setup name="MyGoods">
import { listGoods } from "@/api/market/goods"
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const goodsList = ref([])
const total = ref(0)
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  createBy: null
})

/** 查询我的商品列表 */
function getList() {
  loading.value = true
  // 使用Pinia获取当前登录用户名
  queryParams.value.createBy = userStore.name
  
  listGoods(queryParams.value).then(response => {
    goodsList.value = response.rows
    total.value = response.total
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 查看商品详情 */
function handleView(row) {
  router.push({ path: '/member/goods/detail/' + row.goodsId })
}

/** 编辑商品 */
function handleEdit(row) {
  router.push({ path: '/member/goods/edit/' + row.goodsId })
}

/** 发布商品 */
function handlePublish() {
  router.push({ path: '/member/goods/add' })
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.my-goods-container {
  padding: 10px 0;
}
.price-text {
  color: #f56c6c;
  font-weight: bold;
}
</style>
