<template>
  <div class="layout-front">
    <!-- 顶部导航栏 -->
    <header class="front-header">
      <div class="header-inner">
        <!-- 左侧 Logo + 系统名称 -->
        <div class="header-left" @click="goHome">
          <img src="@/assets/logo/logo.png" alt="Logo" class="logo" />
          <span class="site-name">校园闲置物品智能管理</span>
        </div>

        <!-- 中间导航菜单 -->
        <nav class="header-nav">
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            :ellipsis="false"
            router
            class="nav-menu"
          >
            <el-menu-item index="/index">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="/market/goods/list">
              <el-icon><Goods /></el-icon>
              <span>闲置大厅</span>
            </el-menu-item>
            <el-menu-item index="/market/demand">
              <el-icon><Collection /></el-icon>
              <span>求购广场</span>
            </el-menu-item>
            <el-menu-item index="/market/goods/publish">
              <el-icon><Plus /></el-icon>
              <span>发布闲置</span>
            </el-menu-item>
            <el-menu-item index="/market/demand/publish">
              <el-icon><Edit /></el-icon>
              <span>发布求购</span>
            </el-menu-item>
          </el-menu>
        </nav>

        <!-- 右侧功能区 -->
        <div class="header-right">
          <!-- 搜索框 -->
          <div class="search-box">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索商品..."
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>

          <!-- 消息铃铛 -->
          <div class="message-bell" @click="goToMessages">
            <el-badge :value="totalUnreadCount" :hidden="totalUnreadCount === 0" :max="99">
              <el-icon :size="22"><Bell /></el-icon>
            </el-badge>
          </div>

          <!-- 用户头像下拉菜单 -->
          <el-dropdown class="user-dropdown" trigger="click" @command="handleCommand">
            <div class="user-avatar-wrap">
              <img :src="userAvatar" alt="avatar" class="user-avatar" />
              <span class="user-name">{{ userName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="orders">
                  <el-icon><Document /></el-icon>我的订单
                </el-dropdown-item>
                <el-dropdown-item command="favorites">
                  <el-icon><Star /></el-icon>我的收藏
                </el-dropdown-item>
                <el-dropdown-item v-if="isAdmin" command="admin">
                  <el-icon><Setting /></el-icon>管理后台
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主内容区域 -->
    <main class="front-main" :class="{ 'full-width': isHomePage }">
      <router-view v-slot="{ Component, route }">
        <transition name="fade-slide" mode="out-in">
          <keep-alive :include="cachedViews">
            <component :is="Component" :key="route.path" />
          </keep-alive>
        </transition>
      </router-view>
    </main>

    <!-- 底部 Footer（可选） -->
    <footer class="front-footer">
      <p>© 2026 校园闲置物品智能管理 · 让闲置流转，让校园更美好</p>
    </footer>

    <!-- AI 悬浮球 -->
    <FloatingAIButton 
      v-if="showFloatingAI"
      :icon-url="aiIconUrl"
      :is-admin="isAdmin"
      @generate-copy="handleAIGenerate"
      @estimate-price="handleAIEstimate"
      @audit-batch="handleAIAudit"
    />
  </div>
</template>

<script setup name="LayoutFront">
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import useUserStore from '@/store/modules/user'
import { HomeFilled, Goods, Collection, Plus, Edit, Search, Bell, ArrowDown, User, Document, Star, SwitchButton, Setting } from '@element-plus/icons-vue'
import defAvatar from '@/assets/images/profile.jpg'
import FloatingAIButton from '@/components/FloatingAIButton/index.vue'
import eventBus from '@/utils/eventBus'
import { getUnreadCount as fetchUnreadCount } from '@/api/market/message'
import { getUnreadChatCount } from '@/api/system/chat'
import { getToken } from '@/utils/auth'
import bus from '@/utils/eventBus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const unreadCount = ref(0) // 通知未读数
const unreadChatCount = ref(0) // 私聊未读数

// 总未读数（通知 + 私聊）
const totalUnreadCount = computed(() => {
  return unreadCount.value + unreadChatCount.value
})

// 获取未读消息数量
function loadUnreadCount() {
  if (getToken()) {
    // 获取通知未读数
    fetchUnreadCount().then(res => {
      unreadCount.value = res.data || 0
    }).catch(() => {})
    
    // 获取私聊未读数
    if (typeof getUnreadChatCount === 'function') {
      getUnreadChatCount().then(res => {
        unreadChatCount.value = res.data || 0
      }).catch(() => {})
    }
  }
}

// WebSocket 相关
const socket = ref(null)
const lockReconnect = ref(false)
const reconnectTimer = ref(null)

function initWebSocket() {
  if (socket.value != null) {
    socket.value.close()
    socket.value = null
  }
  const token = getToken()
  if (!token) return

  const wsProtocol = location.protocol === 'https:' ? 'wss' : 'ws'
  const backendHost = "localhost:8081"
  const socketUrl = `${wsProtocol}://${backendHost}/websocket/message/${token}`
  
  socket.value = new WebSocket(socketUrl)
  socket.value.onopen = () => console.log("WebSocket连接成功")
  socket.value.onerror = () => reconnect()
  socket.value.onmessage = (e) => {
    // 广播消息
    try {
      const data = JSON.parse(e.data)
      bus.emit('socket-message', data)
      
      // 收到新消息时刷新未读数
      if (data.type === 'notification' || data.type === 'chat') {
        loadUnreadCount()
      }
    } catch(err) {}
  }
  socket.value.onclose = () => reconnect()
}

function reconnect() {
  if (lockReconnect.value) return
  lockReconnect.value = true
  reconnectTimer.value && clearTimeout(reconnectTimer.value)
  reconnectTimer.value = setTimeout(() => {
    initWebSocket()
    lockReconnect.value = false
  }, 2000)
}

// AI 悬浮球相关
const aiIconUrl = '/src/assets/images/ai-robot.png'

// 判断是否为管理员
const isAdmin = computed(() => {
  const roles = userStore.roles || []
  return roles.includes('admin')
})

// 需要显示悬浮球的路由路径
const aiRoutes = [
  '/market/goods',
  '/market/demand',
  '/mall/detail',
  '/member/goods',
  '/member/demand'
]

// 是否显示悬浮球
const showFloatingAI = computed(() => {
  const currentPath = route.path
  return aiRoutes.some(path => currentPath.startsWith(path))
})

// AI 功能处理 - 通过事件总线通知页面组件
function handleAIGenerate() {
  eventBus.emit('ai-generate')
}

function handleAIEstimate() {
  eventBus.emit('ai-estimate')
}

function handleAIAudit() {
  eventBus.emit('ai-audit')
}

// 计算属性
const activeMenu = computed(() => {
  const { meta, path } = route
  if (meta.activeMenu) {
    return meta.activeMenu
  }
  return path
})

const isHomePage = computed(() => {
  return route.path === '/' || route.path === '/index'
})

const userName = computed(() => {
  return userStore.nickName || userStore.name || '用户'
})

const userAvatar = computed(() => {
  return userStore.avatar || defAvatar
})

const cachedViews = computed(() => {
  return []
})

// 方法
function goHome() {
  router.push('/index')
}

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/market/goods/list', query: { keyword: searchKeyword.value } })
  }
}

function goToMessages() {
  router.push({ name: 'Profile', query: { activeTab: 'myMessage' } })
}

function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'orders':
      router.push({ name: 'Profile', query: { activeTab: 'myOrders' } })
      break
    case 'favorites':
      router.push({ name: 'Profile', query: { activeTab: 'myFavorites' } })
      break
    case 'logout':
      userStore.logOut().then(() => {
        router.push('/login')
      })
      break
    case 'admin':
      router.push('/admin/index')
      break
  }
}

// 组件挂载时初始化
onMounted(() => {
  if (getToken()) {
    initWebSocket()
    loadUnreadCount()
    // 监听全局未读数更新事件
    window.addEventListener('unread-update', loadUnreadCount)
  }
})

// 组件卸载时清理
onUnmounted(() => {
  window.removeEventListener('unread-update', loadUnreadCount)
  if (socket.value) {
    socket.value.close()
    socket.value = null
  }
  if (reconnectTimer.value) {
    clearTimeout(reconnectTimer.value)
  }
})
</script>

<style lang="scss" scoped>
.layout-front {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
  padding-top: 80px;
}

/* 顶部导航栏 */
.front-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  height: 80px;
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

/* 左侧 Logo */
.header-left {
  display: flex;
  align-items: center;
  cursor: pointer;
  flex-shrink: 0;

  .logo {
    height: 64px;
    width: auto;
    max-width: 180px;
    object-fit: contain;
    margin-right: 12px;
  }

  .site-name {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    white-space: nowrap;
  }
}

/* 中间导航菜单 */
.header-nav {
  flex: 1;
  display: flex;
  justify-content: center;
  margin: 0 40px;

  .nav-menu {
    border-bottom: none;
    background: transparent;

    .el-menu-item {
      font-size: 15px;
      font-weight: 500;
      padding: 0 20px;
      height: 80px;
      line-height: 80px;

      &:hover {
        background: rgba(64, 158, 255, 0.08);
      }

      &.is-active {
        color: #409eff;
        border-bottom: 2px solid #409eff;
      }

      .el-icon {
        margin-right: 4px;
      }
    }
  }
}

/* 右侧功能区 */
.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-shrink: 0;
}

.search-box {
  width: 200px;

  :deep(.el-input__wrapper) {
    border-radius: 20px;
    background: #f5f7fa;
    box-shadow: none;

    &:hover, &:focus-within {
      background: #fff;
      box-shadow: 0 0 0 1px #dcdfe6 inset;
    }
  }
}

.message-bell {
  cursor: pointer;
  padding: 8px;
  border-radius: 50%;
  transition: background 0.3s;

  &:hover {
    background: rgba(64, 158, 255, 0.1);
  }

  .el-icon {
    color: #606266;
  }
}

.user-dropdown {
  cursor: pointer;
}

.user-avatar-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 20px;
  transition: background 0.3s;

  &:hover {
    background: rgba(64, 158, 255, 0.08);
  }

  .user-avatar {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    object-fit: cover;
  }

  .user-name {
    font-size: 14px;
    color: #303133;
    max-width: 80px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .el-icon {
    font-size: 12px;
    color: #909399;
  }
}

/* 主内容区域 */
.front-main {
  flex: 1;
  margin-top: 64px;
  padding: 20px;
  max-width: 1200px;
  width: 100%;
  margin-left: auto;
  margin-right: auto;

  &.full-width {
    max-width: 100%;
    padding: 0;
  }
}

/* 底部 Footer */
.front-footer {
  background: #303133;
  color: #909399;
  text-align: center;
  padding: 20px;
  font-size: 13px;

  p {
    margin: 0;
  }
}

/* 页面切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 响应式 */
@media screen and (max-width: 1024px) {
  .header-nav {
    margin: 0 20px;

    .nav-menu .el-menu-item {
      padding: 0 12px;
    }
  }

  .search-box {
    width: 160px;
  }

  .user-name {
    display: none;
  }
}

@media screen and (max-width: 768px) {
  .header-nav {
    display: none;
  }

  .front-main {
    padding: 10px;
  }
}
</style>
