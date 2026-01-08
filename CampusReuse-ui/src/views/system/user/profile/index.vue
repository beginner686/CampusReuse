<template>
   <div class="app-container">
      <el-row :gutter="20">
         <el-col :span="6" :xs="24">
            <el-card class="box-card">
               <template v-slot:header>
                 <div class="clearfix">
                   <span>个人信息</span>
                 </div>
               </template>
               <div>
                  <div class="text-center">
                     <userAvatar />
                  </div>
                  <ul class="list-group list-group-striped">
                     <li class="list-group-item">
                        <svg-icon icon-class="user" />昵称
                        <div class="pull-right">{{ state.user.nickName || state.user.userName }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="phone" />联系方式
                        <div class="pull-right">{{ state.user.phonenumber || '未设置' }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="email" />联系邮箱
                        <div class="pull-right">{{ state.user.email || '未设置' }}</div>
                     </li>
                     <li class="list-group-item">
                        <svg-icon icon-class="date" />注册时间
                        <div class="pull-right">{{ state.user.createTime }}</div>
                     </li>
                  </ul>
               </div>
            </el-card>
         </el-col>
         <el-col :span="18" :xs="24">
            <el-card>
               <template v-slot:header>
                 <div class="clearfix">
                   <span>基本资料</span>
                 </div>
               </template>
               <el-tabs v-model="selectedTab">
                  <el-tab-pane label="基本资料" name="userinfo">
                     <userInfo :user="state.user" />
                  </el-tab-pane>
                  <el-tab-pane label="修改密码" name="resetPwd">
                     <resetPwd />
                  </el-tab-pane>
                  <el-tab-pane label="我的商品" name="myGoods">
                     <myGoods />
                  </el-tab-pane>
                  <el-tab-pane label="我的订单" name="myOrders">
                     <myOrders />
                  </el-tab-pane>
                  <el-tab-pane label="我的收藏" name="myFavorites">
                     <myFavorites />
                  </el-tab-pane>
                  <el-tab-pane label="浏览记录" name="myHistory">
                     <myHistory />
                  </el-tab-pane>
                  <el-tab-pane label="消息通知" name="myMessage">
                     <myMessage />
                  </el-tab-pane>
                  <el-tab-pane label="我的求购" name="myDemand">
                     <myDemand />
                  </el-tab-pane>
               </el-tabs>
            </el-card>
         </el-col>
      </el-row>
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
import { getUserProfile } from "@/api/system/user"

const route = useRoute()
const selectedTab = ref("userinfo")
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
</script>
