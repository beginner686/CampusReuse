<template>
  <div class="app-container">
    <el-table v-loading="loading" :data="favoriteList" style="width: 100%">
      <el-table-column label="商品图片" width="120" align="center">
        <template #default="scope">
          <el-image
            style="width: 80px; height: 80px"
            :src="getFirstImage(scope.row.images)"
            :preview-src-list="[getFirstImage(scope.row.images)]"
            fit="cover"
          />
        </template>
      </el-table-column>
      <el-table-column label="商品名称" prop="goodsTitle" min-width="180" show-overflow-tooltip>
        <template #default="scope">
          <router-link :to="'/mall/detail/' + scope.row.goodsId" class="link-type">
            <span>{{ scope.row.goodsTitle || '商品不存在' }}</span>
          </router-link>
        </template>
      </el-table-column>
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
          <el-tag v-else type="warning">未知</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="收藏时间" prop="createTime" width="160" align="center">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleView(scope.row)">查看</el-button>
          <el-button link type="danger" @click="handleRemove(scope.row)">取消收藏</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无收藏，快去寻找心仪好物吧~" />
      </template>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script setup>
import { listFavorite, delFavorite } from "@/api/market/favorite"

const { proxy } = getCurrentInstance()
const router = useRouter()
// 图片服务器地址
const baseUrl = import.meta.env.VITE_APP_BASE_API

const loading = ref(true)
const favoriteList = ref([])
const total = ref(0)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

/** 获取第一张图片 */
function getFirstImage(images) {
  if (!images) return ''
  const imageList = images.split(',')
  const firstImage = imageList[0]
  if (firstImage.startsWith('http://') || firstImage.startsWith('https://')) {
    return firstImage
  }
  return baseUrl + firstImage
}

/** 查询收藏列表 */
function getList() {
  loading.value = true
  listFavorite(queryParams).then(response => {
    favoriteList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 查看详情 */
function handleView(row) {
  router.push('/mall/detail/' + row.goodsId)
}

/** 取消收藏 */
function handleRemove(row) {
  proxy.$modal.confirm('确认要取消收藏"' + row.goodsTitle + '"吗？').then(function() {
    return delFavorite(row.favoriteId)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("取消收藏成功")
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.price-text {
  color: #f56c6c;
  font-weight: bold;
}
.link-type {
  color: #409eff;
  &:hover {
    text-decoration: underline;
  }
}
</style>
