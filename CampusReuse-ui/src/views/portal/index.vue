<template>
  <div class="home-container">
    <!-- 1. 顶部轮播图 -->
    <div class="banner-section">
      <el-carousel height="400px" motion-blur>
        <el-carousel-item v-for="(item, index) in banners" :key="index">
          <div class="banner-item" :style="{ backgroundImage: `url(${item.url})` }">
            <div class="banner-content" v-if="item.showText">
              <h2>{{ item.title }}</h2>
              <p>{{ item.subtitle }}</p>
              <el-button type="primary" size="large" round @click="goMarket">立即前往</el-button>
            </div>
            <!-- 如果图片自带文字，只放一个透明的点击区域或跳转按钮 -->
            <div class="banner-click-area" v-else @click="goMarket"></div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 2. 统计与公告栏 -->
    <div class="info-bar-wrapper">
      <div class="info-bar">
        <div class="stats-box">
          <div class="stat-item">
            <el-icon><ShoppingBag /></el-icon>
            <div class="stat-info">
              <span class="label">累计交易</span>
              <span class="value">1,203</span>
            </div>
          </div>
          <el-divider direction="vertical" />
          <div class="stat-item">
            <el-icon><Promotion /></el-icon>
            <div class="stat-info">
              <span class="label">昨日发布</span>
              <span class="value">56</span>
            </div>
          </div>
        </div>
        <div class="notice-box">
          <el-icon class="notice-icon"><Bell /></el-icon>
          <div class="notice-swipe">
            <transition name="up" mode="out-in">
              <span :key="activeNoticeIndex" class="notice-text">{{ notices[activeNoticeIndex] }}</span>
            </transition>
          </div>
        </div>
      </div>
    </div>

    <!-- 3. 分类导航 -->
    <div class="section-container category-section">
      <div class="category-grid">
        <div 
          v-for="item in categoryList" 
          :key="item.categoryId" 
          class="category-item"
          @click="handleCategoryClick(item)"
        >
          <div class="icon-wrap" :style="{ backgroundColor: item.color }">
            <el-icon><component :is="item.icon || 'Menu'" /></el-icon>
          </div>
          <span class="cat-name">{{ item.categoryName }}</span>
        </div>
      </div>
    </div>

    <!-- 4. 推荐商品流 -->
    <div class="section-container featured-section">
      <div class="section-header">
        <h3 class="section-title">校友都在卖</h3>
        <el-link class="more-link" @click="$router.push('/market/goods/list')">查看更多 <el-icon><ArrowRight /></el-icon></el-link>
      </div>

      <el-tabs v-model="activeTab" class="featured-tabs">
        <el-tab-pane label="最新发布" name="new">
          <div class="goods-grid" v-if="goodsList.length > 0">
            <el-card 
              v-for="item in goodsList" 
              :key="item.goodsId" 
              class="goods-card" 
              :body-style="{ padding: '0px' }"
              shadow="hover"
              @click="$router.push('/mall/detail/' + item.goodsId)"
            >
              <div class="card-img-wrap">
                <el-image :src="getFirstImage(item.images)" class="card-img" fit="cover">
                  <template #error><div class="image-slot"><el-icon><Picture /></el-icon></div></template>
                </el-image>
              </div>
              <div class="card-content">
                <h4 class="goods-title">{{ item.goodsTitle }}</h4>
                <div class="price-row">
                  <span class="price-symbol">￥</span>
                  <span class="price-value">{{ item.price }}</span>
                </div>
                <div class="user-info">
                  <el-avatar :size="20" :src="item.avatar ? baseUrl + item.avatar : ''" />
                  <span class="nickname">{{ item.sellerNickName }}</span>
                  <el-tag v-if="item.categoryName" size="small" effect="plain" type="info">{{ item.categoryName }}</el-tag>
                </div>
              </div>
            </el-card>
          </div>
          <div v-else class="empty-state">暂无最新发布商品</div>
        </el-tab-pane>
        <el-tab-pane label="降价急售" name="sale">
          <div class="empty-state">精选降价好物加载中...</div>
        </el-tab-pane>
        <el-tab-pane label="免费赠送" name="free">
          <div class="empty-state">校友爱心赠送加载中...</div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 5. 求购专区 -->
    <div class="demand-section">
      <div class="section-container">
        <el-row :gutter="40" align="middle">
          <el-col :span="10">
            <div class="demand-intro">
              <h2 class="demand-title">他们正在找...</h2>
              <p class="demand-desc">发布你的求购需求，让全校同学帮你搜寻</p>
              <img src="https://img.js.design/assets/illustration/6397022026852e430af55243/content/1670845348398.png" class="demand-illustration">
              <el-button type="primary" round @click="$router.push('/market/demand/list')">去帮帮他们</el-button>
            </div>
          </el-col>
          <el-col :span="14">
            <el-carousel 
              height="320px" 
              direction="vertical" 
              indicator-position="none"
              :interval="4000"
              v-if="demandGroups.length > 0"
            >
              <el-carousel-item v-for="(group, idx) in demandGroups" :key="idx">
                <div class="demand-card-group">
                  <el-card 
                    v-for="demand in group" 
                    :key="demand.demandId" 
                    class="demand-card"
                    shadow="hover"
                    @click="$router.push('/market/demand/list')"
                  >
                    <div class="demand-card-header">
                      <span class="demand-budget">预算：￥{{ demand.budget }}</span>
                      <el-tag size="small" type="warning">急求</el-tag>
                    </div>
                    <h4 class="demand-name">{{ demand.title }}</h4>
                    <p class="demand-summary">{{ demand.description }}</p>
                  </el-card>
                </div>
              </el-carousel-item>
            </el-carousel>
            <div v-else class="empty-state">暂无最新求购需求</div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup name="Index">
// 首页重构 - 已成功对接真实 API 与 自定义 Banner 海报
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { 
  ShoppingBag, Promotion, Bell, ArrowRight, Picture,
  Notebook, Monitor, House, CoffeeCup, 
  Bicycle, MagicStick, Collection, Menu 
} from '@element-plus/icons-vue'
import { listMallGoods } from '@/api/market/goods'
import { listDemand } from '@/api/market/demand'
import { listCategory } from '@/api/market/category'
import { getTopNotices } from '@/api/market/notice'
import banner1 from '@/assets/banner/banner1.png'
import banner2 from '@/assets/banner/banner2.png'

const router = useRouter()
const baseUrl = import.meta.env.VITE_APP_BASE_API

// 1. 轮播图数据
const banners = [
  { url: banner1, title: '', subtitle: '', showText: false },
  { url: banner2, title: '', subtitle: '', showText: false },
  { url: 'https://images.unsplash.com/photo-1541339907198-e08756ebafe1?auto=format&fit=crop&q=80&w=1400', title: '毕业带不走', subtitle: '给心爱的物品找个校内新主人', showText: true }
]

// 2. 公告数据（从后端获取）
const notices = ref([
  '提醒：谨防线下交易诈骗，大额交易请在公共区域进行', // 默认公告
])
const activeNoticeIndex = ref(0)
let noticeTimer = null

// 获取公告列表（从校园二手交易公告管理获取）
const getNotices = () => {
  getTopNotices().then(res => {
    if (res.data && res.data.length > 0) {
      notices.value = res.data.map(item => item.noticeTitle)
    }
  }).catch(() => {
    // 获取失败时保留默认公告
  })
}

// 3. 分类导航数据
const categoryList = ref([])
// 预设背景色循环使用
const colorList = ['#E1F5FE', '#F3E5F5', '#E8F5E9', '#FFF3E0', '#FCE4EC', '#E0F2F1', '#EFEBE9', '#ECEFF1']

// 4. 推荐商品数据
const activeTab = ref('new')
const goodsList = ref([])

// 获取图片路径（处理多张图情况）
const getFirstImage = (images) => {
  if (!images) return ''
  const imgArray = images.split(',')
  if (imgArray.length > 0) {
    const firstImg = imgArray[0]
    if (firstImg.startsWith('http')) return firstImg
    return baseUrl + firstImg
  }
  return ''
}

// 获取热门商品
const getHotGoods = () => {
  listMallGoods({
    pageNum: 1,
    pageSize: 8,
    orderByColumn: 'createTime',
    isAsc: 'desc'
  }).then(res => {
    goodsList.value = res.rows
  })
}

// 获取分类列表
const getCategories = () => {
  listCategory({ 
    status: '0', 
    pageNum: 1, 
    pageSize: 8, 
    orderByColumn: 'orderNum', 
    isAsc: 'asc' 
  }).then(res => {
    categoryList.value = res.rows.map((item, index) => ({
      ...item,
      color: colorList[index % colorList.length]
    }))
  })
}

// 5. 求购专区数据
const requestList = ref([])
const demandGroups = computed(() => {
  const groups = []
  for (let i = 0; i < requestList.value.length; i += 2) {
    groups.push(requestList.value.slice(i, i + 2))
  }
  return groups
})

// 获取求购信息
const getRecentRequests = () => {
  listDemand({
    pageNum: 1,
    pageSize: 4,
    orderByColumn: 'createTime',
    isAsc: 'desc'
  }).then(res => {
    requestList.value = res.rows
  })
}

// 路由跳转方法
const goMarket = () => router.push('/market/goods/list')
const goDemand = () => router.push('/market/demand/list')
const handleCategoryClick = (item) => {
  router.push({ path: '/market/goods/list', query: { categoryId: item.categoryId } })
}

onMounted(() => {
  getHotGoods()
  getRecentRequests()
  getCategories()
  getNotices()  // 获取后端公告
  noticeTimer = setInterval(() => {
    if (notices.value.length > 0) {
      activeNoticeIndex.value = (activeNoticeIndex.value + 1) % notices.value.length
    }
  }, 5000)
})

onUnmounted(() => {
  if (noticeTimer) clearInterval(noticeTimer)
})
</script>

<style scoped lang="scss">
.home-container {
  background-color: #f7f9fb;
  padding-bottom: 60px;
}

/* 轮播图样式 */
.banner-section {
  .banner-item {
    height: 100%;
    background-size: cover;
    background-position: center;
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;

    &::after {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.3);
    }

    .banner-content {
      position: relative;
      z-index: 10;
      text-align: center;
      color: #fff;

      h2 {
        font-size: 42px;
        margin-bottom: 16px;
        font-weight: 600;
        letter-spacing: 2px;
      }

      p {
        font-size: 18px;
        margin-bottom: 30px;
        opacity: 0.9;
      }
    }

    .banner-click-area {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      z-index: 5;
      cursor: pointer;
    }
  }
}

/* 统计与公告栏 */
.info-bar-wrapper {
  max-width: 1200px;
  margin: -40px auto 0;
  position: relative;
  z-index: 100;
  padding: 0 20px;
}

.info-bar {
  background: #fff;
  height: 80px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  padding: 0 30px;

  .stats-box {
    display: flex;
    align-items: center;
    gap: 40px;

    .stat-item {
      display: flex;
      align-items: center;
      gap: 12px;

      .el-icon {
        font-size: 28px;
        color: #409eff;
        background: rgba(64, 158, 255, 0.1);
        padding: 8px;
        border-radius: 50%;
      }

      .stat-info {
        .label {
          display: block;
          font-size: 13px;
          color: #909399;
          margin-bottom: 2px;
        }
        .value {
          font-size: 18px;
          font-weight: 600;
          color: #303133;
        }
      }
    }

    .el-divider {
      height: 30px;
    }
  }

  .notice-box {
    margin-left: auto;
    display: flex;
    align-items: center;
    gap: 12px;
    background: #fdf6ec;
    padding: 10px 20px;
    border-radius: 20px;
    max-width: 500px;

    .notice-icon {
      color: #e6a23c;
      font-size: 18px;
    }

    .notice-swipe {
      flex: 1;
      height: 20px;
      overflow: hidden;

      .notice-text {
        font-size: 14px;
        color: #e6a23c;
        white-space: nowrap;
        display: block;
      }
    }
  }
}

/* 分类导航 */
.category-section {
  margin-top: 40px;
  margin-bottom: 40px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 20px;

  .category-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    cursor: pointer;
    transition: transform 0.3s;

    &:hover {
      transform: translateY(-5px);

      .icon-wrap {
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
      }
    }

    .icon-wrap {
      width: 64px;
      height: 64px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 12px;
      background: #fff;
      transition: all 0.3s;

      .el-icon {
        font-size: 28px;
        color: #303133;
      }
    }

    .cat-name {
      font-size: 14px;
      color: #606266;
      font-weight: 500;
    }
  }
}

/* 推荐商品 */
.section-container {
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
}

.section-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 24px;

  .section-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin: 0;
    position: relative;
    padding-left: 15px;

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 4px;
      height: 20px;
      background: #409eff;
      border-radius: 2px;
    }
  }

  .more-link {
    font-size: 14px;
    color: #909399;
    
    &:hover {
      color: #409eff;
    }
  }
}

.featured-tabs {
  :deep(.el-tabs__nav-wrap::after) {
    display: none;
  }
  :deep(.el-tabs__item) {
    font-size: 16px;
    height: 50px;
    line-height: 50px;
  }
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
  margin-top: 20px;
}

.goods-card {
  border: none;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;

  .card-img-wrap {
    height: 180px;
    overflow: hidden;

    .card-img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.5s;
    }
  }

  &:hover {
    transform: translateY(-8px);
    .card-img {
      transform: scale(1.1);
    }
  }

  .card-content {
    padding: 12px;

    .goods-title {
      font-size: 14px;
      color: #303133;
      margin: 0 0 10px;
      height: 20px;
      line-height: 20px;
      overflow: hidden;
      white-space: nowrap;
      text-overflow: ellipsis;
      font-weight: 500;
    }

    .price-row {
      margin-bottom: 12px;
      color: #f56c6c;

      .price-symbol {
        font-size: 12px;
        font-weight: bold;
      }
      .price-value {
        font-size: 20px;
        font-weight: bold;
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 6px;

      .nickname {
        font-size: 12px;
        color: #909399;
        flex: 1;
        overflow: hidden;
        white-space: nowrap;
        text-overflow: ellipsis;
      }
    }
  }
}

/* 求购专区 */
.demand-section {
  background: #edf5ff;
  padding: 80px 0;
  margin-top: 60px;
}

.demand-intro {
  .demand-title {
    font-size: 32px;
    color: #303133;
    margin-bottom: 16px;
  }
  .demand-desc {
    font-size: 16px;
    color: #606266;
    margin-bottom: 30px;
    line-height: 1.6;
  }
  .demand-illustration {
    width: 280px;
    display: block;
    margin-bottom: 30px;
  }
}

.demand-card-group {
  display: flex;
  flex-direction: column;
  gap: 20px;
  height: 100%;
  padding: 10px;
}

.demand-card {
  border: none;
  border-radius: 12px;

  .demand-card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .demand-budget {
      color: #e6a23c;
      font-weight: 600;
      font-size: 15px;
    }
  }

  .demand-name {
    margin: 0 0 10px;
    font-size: 16px;
    color: #303133;
  }

  .demand-summary {
    font-size: 13px;
    color: #909399;
    margin: 0;
    line-height: 1.5;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

.empty-state {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-style: italic;
}

/* 公告文字过渡动画 */
.up-enter-active, .up-leave-active {
  transition: all 0.5s ease;
}
.up-enter-from {
  transform: translateY(20px);
  opacity: 0;
}
.up-leave-to {
  transform: translateY(-20px);
  opacity: 0;
}
</style>
