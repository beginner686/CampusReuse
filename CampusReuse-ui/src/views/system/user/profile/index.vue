<template>
   <div class="campus-profile-container">
      <!-- 头部：学生证风格卡片 -->
      <div class="student-id-card">
         <div class="card-bg-decoration"></div>
         <div class="id-card-content">
            <!-- 左侧：身份信息 -->
            <div class="id-left">
               <div class="avatar-wrapper">
                  <userAvatar :user="state.user" />
               </div>
               <div class="info-text">
                  <div class="nick-name">
                     {{ state.user.nickName || state.user.userName }}
                  </div>
                  <div class="campus-identity" v-if="state.user.dept">
                     <span class="dept-name"><i class="el-icon-school"></i> {{ state.user.dept.deptName }}</span>
                  </div>
               </div>
            </div>
            
            <!-- 右侧：信用与数据 -->
            <div class="id-right">
               <div class="credit-score-box">
                  <div class="score-label">校园信用分</div>
                  <div class="score-value">{{ state.user.creditScore || 720 }}</div>
                  <div class="score-level">
                     {{ !state.user.creditScore ? '极好' : state.user.creditScore >= 800 ? '极好' : state.user.creditScore >= 700 ? '优秀' : state.user.creditScore >= 650 ? '良好' : '中等' }}
                  </div>
               </div>
               <div class="data-stats">
                  <div class="stat-item">
                     <div class="num">{{ state.user.tradeCount || 0 }}</div>
                     <div class="label">交易</div>
                  </div>
                  <div class="stat-item">
                     <div class="num">{{ state.user.goodCount || 0 }}</div>
                     <div class="label">好评</div>
                  </div>
                  <div class="stat-item">
                     <div class="num">{{ state.user.visitCount || 0 }}</div>
                     <div class="label">访客</div>
                  </div>
               </div>
            </div>
         </div>
      </div>

      <!-- 主体内容：Tabs 导航 -->
      <div class="main-content-layout">
         <el-card class="content-card" :body-style="{ padding: '20px 30px' }">
            <el-tabs v-model="selectedTab" class="campus-tabs">
               <el-tab-pane label="基本资料" name="userinfo">
                  <userInfo :user="state.user" />
               </el-tab-pane>
               <el-tab-pane label="修改密码" name="resetPwd">
                  <resetPwd />
               </el-tab-pane>
               <el-tab-pane label="我的动态" name="myOrders">
                  <myOrders />
               </el-tab-pane>
               <el-tab-pane label="我的求购" name="myDemand">
                  <myDemand />
               </el-tab-pane>
               <el-tab-pane label="我的评价" name="myReviews">
                  <myReviews />
               </el-tab-pane>
               <el-tab-pane label="我的购物车" name="myCart">
                  <myCart />
               </el-tab-pane>
               <el-tab-pane label="售后服务" name="myRefunds">
                  <myRefunds />
               </el-tab-pane>
               <el-tab-pane label="我的收藏" name="myFavorites">
                  <myFavorites />
               </el-tab-pane>
               <!-- 隐藏较少使用的 Browsing History/Msg/Goods to simplify -->
               <el-tab-pane label="消息通知" name="myMessage">
                  <myMessage />
               </el-tab-pane>
            </el-tabs>
         </el-card>
      </div>
   </div>
</template>

<script setup name="Profile">
import userAvatar from "./userAvatar"
import userInfo from "./userInfo"
import resetPwd from "./resetPwd"
import myGoods from "./myGoods"
import myOrders from "./myOrders"
import myFavorites from "./myFavorites"
import myHistory from "./myHistory"
import myMessage from "./myMessage"
import myDemand from "./myDemand"
import myReviews from "./myReviews"
import myRefunds from "./myRefunds"
import myCart from "./myCart"
import { getUserProfile } from "@/api/system/user"

const route = useRoute()
const selectedTab = ref("myOrders") // 默认展示“我的动态”，符合社交属性
const state = reactive({
  user: {},
  roleGroup: {},
  postGroup: {}
})

function getUser() {
  getUserProfile().then(response => {
    state.user = response.data
    state.roleGroup = response.roleGroup
    state.postGroup = response.postGroup
  })
}

onMounted(() => {
  const activeTab = (route.query && route.query.activeTab) || (route.params && route.params.activeTab)
  if (activeTab) {
    selectedTab.value = activeTab
  }
  getUser()
})

// 监听路由参数变化（解决同一页面跳转不刷新问题）
watch(() => route.query, (val) => {
  if (val && val.activeTab) {
    selectedTab.value = val.activeTab
  }
}, { deep: true })
</script>

<style scoped lang="scss">
.campus-profile-container {
   min-height: 100vh;
   background-color: #f7f9fc; /* 极淡的灰白背景 */
   padding-bottom: 40px;
}

/* 学生证风格 Header */
.student-id-card {
   position: relative;
   width: 100%;
   height: 220px;
   background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%); /* 天空蓝渐变 */
   /* 或者薄荷绿: background: linear-gradient(135deg, #42b983 0%, #6dd5a6 100%); */
   margin-bottom: -50px; /* 让下方卡片浮动上来 */
   overflow: hidden;

   .card-bg-decoration {
      position: absolute;
      top: 0; right: 0; bottom: 0; left: 0;
      background-image: radial-gradient(circle at 90% 10%, rgba(255,255,255,0.2) 0%, transparent 20%),
                        radial-gradient(circle at 10% 90%, rgba(255,255,255,0.1) 0%, transparent 30%);
   }

   .id-card-content {
      position: relative;
      max-width: 1200px;
      margin: 0 auto;
      height: 100%;
      padding: 40px 20px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      color: #fff;
      
      .id-left {
         display: flex;
         align-items: center;
         gap: 25px;
         
         .avatar-wrapper {
            padding: 4px;
            background: rgba(255,255,255,0.3);
            border-radius: 50%;
         }
         
         .info-text {
            .nick-name {
               font-size: 28px;
               font-weight: bold;
               margin-bottom: 10px;
               display: flex;
               align-items: center;
               gap: 10px;
               text-shadow: 0 2px 4px rgba(0,0,0,0.1);
            }
            .campus-identity {
               display: flex;
               align-items: center;
               gap: 12px;
               font-size: 15px;
               opacity: 0.9;
               margin-bottom: 8px;
               
               .role-badge {
                  background: rgba(255,255,255,0.2);
                  padding: 2px 10px;
                  border-radius: 12px;
                  font-size: 12px;
                  border: 1px solid rgba(255,255,255,0.4);
               }
            }
            .bio {
               font-size: 13px;
               opacity: 0.7;
               max-width: 400px;
            }
         }
      }

      .id-right {
         display: flex;
         align-items: center;
         gap: 60px;
         
         .credit-score-box {
            text-align: center;
            background: rgba(255,255,255,0.15);
            padding: 15px 25px;
            border-radius: 16px;
            backdrop-filter: blur(5px);
            
            .score-label { font-size: 12px; opacity: 0.8; margin-bottom: 5px; }
            .score-value { font-size: 32px; font-weight: bold; font-family: 'DIN Alternate', sans-serif; }
            .score-level { font-size: 12px; background: #fff; color: #409EFF; padding: 2px 8px; border-radius: 10px; display: inline-block; }
         }
         
         .data-stats {
            display: flex;
            gap: 40px;
            
            .stat-item {
               text-align: center;
               .num { font-size: 24px; font-weight: bold; margin-bottom: 5px; }
               .label { font-size: 12px; opacity: 0.8; }
            }
         }
      }
   }
}

/* 主内容区 */
.main-content-layout {
   max-width: 1200px;
   margin: 0 auto;
   padding: 0 20px;
   position: relative;
   z-index: 10;
}

.content-card {
   border-radius: 20px;
   border: none;
   box-shadow: 0 10px 40px rgba(0,0,0,0.05); /* 柔和的大阴影 */
   min-height: 600px;
}

/* Tabs 样式覆盖 */
::v-deep .el-tabs__header {
   margin-bottom: 30px;
}
::v-deep .el-tabs__nav-wrap::after {
   height: 1px;
   background-color: #f0f0f0;
}
::v-deep .el-tabs__item {
   font-size: 16px;
   color: #606266;
   padding: 0 25px !important;
   height: 50px;
   line-height: 50px;
   
   &.is-active {
      color: #409EFF;
      font-weight: bold;
      font-size: 17px;
   }
   &:hover { color: #409EFF; }
}
::v-deep .el-tabs__active-bar {
   height: 3px;
   border-radius: 3px;
   background-color: #409EFF;
}
</style>
