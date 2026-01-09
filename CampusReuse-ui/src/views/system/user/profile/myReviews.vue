<template>
  <div class="my-reviews-container">
    <!-- 信用分仪表盘 -->
    <div class="credit-dashboard-card" v-loading="creditLoading">
      <div class="dashboard-left">
        <el-progress 
          type="dashboard" 
          :percentage="Math.min(creditScore, 100)" 
          :color="creditColor"
          :width="150"
          :stroke-width="12"
        >
          <template #default="{ percentage }">
             <div class="score-text-group">
                <span class="score-num" :style="{color: creditColor}">{{ creditScore }}</span>
                <span class="score-label">{{ creditLevel }}</span>
             </div>
          </template>
        </el-progress>
        <div class="credit-desc">
            <p>信用即财富</p>
            <p style="font-size: 12px; color: #999; margin-top: 5px">初始分80，好评+2，差评-10</p>
        </div>
      </div>
      
      <div class="dashboard-right">
         <div class="timeline-title">信用记录</div>
         <el-scrollbar height="180px">
            <el-timeline>
               <el-timeline-item
                 v-for="(log, index) in creditLogs"
                 :key="index"
                 :timestamp="log.createTime"
                 :color="log.scoreChange > 0 ? '#67C23A' : '#F56C6C'"
                 placement="top">
                 <el-card shadow="hover" :body-style="{ padding: '10px' }">
                   <h4>{{ log.reason }} <span :style="{color: log.scoreChange > 0 ? '#67C23A' : '#F56C6C', fontWeight: 'bold'}">{{ log.scoreChange > 0 ? '+' + log.scoreChange : log.scoreChange }}</span></h4>
                 </el-card>
               </el-timeline-item>
               <el-timeline-item v-if="creditLogs.length === 0" timestamp="暂无记录" placement="top">
               </el-timeline-item>
            </el-timeline>
         </el-scrollbar>
      </div>
    </div>

    <el-divider><i class="el-icon-s-comment"></i> 评价管理</el-divider>

    <!-- 筛选 -->
    <div class="filter-bar">
      <el-radio-group v-model="reviewType" @change="handleTypeChange">
        <el-radio-button label="received">我收到的评价</el-radio-button>
        <el-radio-button label="sent">我发出的评价</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 评价列表 -->
    <el-table v-loading="loading" :data="reviewList" style="width: 100%">
      <el-table-column label="相关商品/求购" min-width="180" show-overflow-tooltip>
        <template #default="scope">
           <span style="color: #409eff; cursor: pointer">{{ scope.row.goodsTitle || scope.row.demandTitle || '未知商品/求购' }}</span>
        </template>
      </el-table-column>
      
      <el-table-column label="评价对象" width="120" align="center">
        <template #default="scope">
           <!-- 如果是收到评价，显示评价人(userNickName)；如果是发出评价，显示卖家(sellerNickName) -->
           <span>{{ reviewType === 'received' ? scope.row.userNickName : (scope.row.sellerNickName || '卖家') }}</span>
        </template>
      </el-table-column>
      
      <el-table-column label="评分" width="160" align="center">
        <template #default="scope">
           <el-rate
             v-model="scope.row.rating"
             disabled
             show-score
             text-color="#ff9900"
             score-template="{value}">
           </el-rate>
        </template>
      </el-table-column>

      <el-table-column label="评价内容" prop="content" min-width="200" show-overflow-tooltip />
      
      <el-table-column label="评价时间" prop="createTime" width="160" align="center" />
      
      <el-table-column label="操作" width="100" align="center" fixed="right">
        <template #default="scope">
           <el-button 
             v-if="reviewType === 'sent'" 
             link 
             type="danger" 
             @click="handleDelete(scope.row)"
           >
             删除
           </el-button>
           <span v-else style="color: #999; font-size: 12px">不可操作</span>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <el-empty v-if="!loading && reviewList.length === 0" description="暂无评价记录" />
  </div>
</template>

<script setup name="MyReviews">
import { ref, reactive, onMounted, getCurrentInstance, computed } from 'vue'
import { listComment, delComment } from "@/api/market/comment"
import { getUserProfile, getCreditLogs } from "@/api/system/user"
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const loading = ref(false)
const reviewType = ref('received')
const reviewList = ref([])

// Credit Data
const creditLoading = ref(false)
const userProfile = ref({})
const creditLogs = ref([])

const creditScore = computed(() => userProfile.value.creditScore || 80)
const creditLevel = computed(() => {
  const score = creditScore.value
  if (score >= 800) return '极好'
  if (score >= 700) return '优秀'
  if (score >= 600) return '良好'
  return '中等'
})
const creditColor = computed(() => {
  const score = creditScore.value
  if (score >= 80) return '#67C23A' // Green/Goldish
  if (score >= 60) return '#409EFF' // Blue
  return '#F56C6c' // Red
})

function getCreditData() {
  creditLoading.value = true
  getUserProfile().then(response => {
    userProfile.value = response.data
  })
  getCreditLogs().then(response => {
    creditLogs.value = response.rows
    creditLoading.value = false
  })
}

function getList() {
  loading.value = true
  const queryParams = {
    pageNum: 1,
    pageSize: 100 // 暂时获取前100条，后续可加分页
  }
  
  if (reviewType.value === 'received') {
    // 我收到的评价：查询条件为我是卖家 (params.sellerId = myId)
    // 注意：需要在后端 MarketCommentMapper.xml 中支持 params.sellerId 查询
    queryParams.params = {
      sellerId: userStore.id,
      onlyReview: true // 仅查询评价（有评分的）
    }
  } else {
    // 我发出的评价：查询条件为如果不传 userId，默认查所有？通常是 userId=myId
    queryParams.userId = userStore.id
    if (!queryParams.params) queryParams.params = {}
    queryParams.params.onlyReview = true // 仅查询评价
  }

  listComment(queryParams).then(response => {
    reviewList.value = response.rows
    loading.value = false
  })
}

function handleTypeChange() {
  getList()
}

function handleDelete(row) {
  proxy.$modal.confirm('确定要删除这条评价吗？').then(() => {
    return delComment(row.commentId);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

onMounted(() => {
  getCreditData()
  getList()
})
</script>

<style scoped lang="scss">
.my-reviews-container {
  padding: 10px 0;
}
.filter-bar {
  margin-bottom: 20px;
}

.credit-dashboard-card {
   display: flex;
   background: #fff;
   border-radius: 12px;
   padding: 20px;
   margin-bottom: 25px;
   box-shadow: 0 4px 12px rgba(0,0,0,0.05);
   align-items: flex-start;
   gap: 40px;
   border: 1px solid #ebeef5;

   .dashboard-left {
      flex: 0 0 200px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding-right: 30px;
      border-right: 1px solid #f0f0f0;
      
      .score-text-group {
         display: flex;
         flex-direction: column;
         align-items: center;
         line-height: 1.2;
         .score-num { font-size: 32px; font-weight: bold; font-family: 'DIN Alternate', sans-serif; }
         .score-label { font-size: 14px; color: #666; margin-top: 5px; }
      }
      
      .credit-desc {
         margin-top: 15px;
         text-align: center;
         font-size: 14px;
         font-weight: bold;
         color: #333;
      }
   }
   
   .dashboard-right {
      flex: 1;
      .timeline-title {
         font-size: 16px;
         font-weight: bold;
         margin-bottom: 15px;
         color: #303133;
         padding-left: 5px;
         border-left: 4px solid #409EFF;
         line-height: 1;
      }
   }
}
</style>
