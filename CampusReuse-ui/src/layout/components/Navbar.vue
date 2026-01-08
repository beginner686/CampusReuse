<template>
  <div class="navbar">
    <hamburger id="hamburger-container" :is-active="appStore.sidebar.opened" class="hamburger-container" @toggleClick="toggleSideBar" />
    <breadcrumb v-if="!settingsStore.topNav" id="breadcrumb-container" class="breadcrumb-container" />
    <top-nav v-if="settingsStore.topNav" id="topmenu-container" class="topmenu-container" />

    <div class="right-menu">
      <template v-if="appStore.device !== 'mobile'">
        <header-search id="header-search" class="right-menu-item" />

        <screenfull id="screenfull" class="right-menu-item hover-effect" />

        <el-tooltip content="主题模式" effect="dark" placement="bottom">
          <div class="right-menu-item hover-effect theme-switch-wrapper" @click="toggleTheme">
            <svg-icon v-if="settingsStore.isDark" icon-class="sunny" />
            <svg-icon v-if="!settingsStore.isDark" icon-class="moon" />
          </div>
        </el-tooltip>

        <el-tooltip content="布局大小" effect="dark" placement="bottom">
          <size-select id="size-select" class="right-menu-item hover-effect" />
        </el-tooltip>
        
        <!-- 消息通知铃铛 -->
        <el-tooltip content="消息通知" effect="dark" placement="bottom">
          <div class="right-menu-item hover-effect notification-bell" @click="goToMessages">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
              <el-icon :size="18"><Bell /></el-icon>
            </el-badge>
          </div>
        </el-tooltip>
      </template>

      <el-dropdown @command="handleCommand" class="avatar-container right-menu-item hover-effect" trigger="hover">
        <div class="avatar-wrapper">
          <img :src="userStore.avatar" class="user-avatar" />
          <span class="user-nickname"> {{ userStore.nickName }} </span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <router-link to="/user/profile">
              <el-dropdown-item>个人中心</el-dropdown-item>
            </router-link>
            <el-dropdown-item divided command="logout">
              <span>退出登录</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      <div class="right-menu-item hover-effect setting" @click="setLayout" v-if="settingsStore.showSettings">
        <svg-icon icon-class="more-up" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ElMessageBox, ElNotification } from 'element-plus'
import { Bell } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'
import Breadcrumb from '@/components/Breadcrumb'
import TopNav from '@/components/TopNav'
import Hamburger from '@/components/Hamburger'
import Screenfull from '@/components/Screenfull'
import SizeSelect from '@/components/SizeSelect'
import HeaderSearch from '@/components/HeaderSearch'
import useAppStore from '@/store/modules/app'
import useUserStore from '@/store/modules/user'
import useSettingsStore from '@/store/modules/settings'
import { getUnreadCount as fetchUnreadCount } from '@/api/market/message'

const appStore = useAppStore()
const userStore = useUserStore()
const settingsStore = useSettingsStore()
const router = useRouter()

// 未读消息数量
const unreadCount = ref(0)

// 获取未读消息数量
function loadUnreadCount() {
  if (getToken()) {
    fetchUnreadCount().then(res => {
      unreadCount.value = res.data || 0
    }).catch(() => {})
  }
}

// 跳转到消息中心
function goToMessages() {
  router.push('/user/profile?activeTab=myMessage')
}

function toggleSideBar() {
  appStore.toggleSideBar()
}

function handleCommand(command) {
  switch (command) {
    case "setLayout":
      setLayout()
      break
    case "logout":
      logout()
      break
    default:
      break
  }
}

function logout() {
  ElMessageBox.confirm('确定注销并退出系统吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logOut().then(() => {
      location.href = '/index'
    })
  }).catch(() => { })
}

const emits = defineEmits(['setLayout'])
function setLayout() {
  emits('setLayout')
}

function toggleTheme() {
  settingsStore.toggleTheme()
}

// WebSocket 逻辑
const socketUrl = ref("")
const socket = ref(null)
const lockReconnect = ref(false)
const tt = ref(null)

function initWebSocket() {
  if (socket.value != null) {
    socket.value.close()
    socket.value = null
  }
  const token = getToken()
  if (!token) return

  // 动态获取 websocket 地址
  const wsProtocol = location.protocol === 'https:' ? 'wss' : 'ws'
  const wsHost = location.host
  // 注意：这里假设后端 websocket 路径直接挂载在根路径下，或者需要通过代理转发
  // 如果是前后端分离开发，通常需要根据 VITE_APP_BASE_API 或手动指定后端地址
  // 这里暂时硬编码 ws://localhost:8080/websocket/message/{token} 用于演示，实际应从环境变量获取
  const backendHost = "localhost:8081" 
  socketUrl.value = `${wsProtocol}://${backendHost}/websocket/message/${token}`
  
  socket.value = new WebSocket(socketUrl.value)
  socket.value.onopen = websocketOnOpen
  socket.value.onerror = websocketOnError
  socket.value.onmessage = websocketOnMessage
  socket.value.onclose = websocketOnClose
}

function websocketOnOpen() {
  console.log("WebSocket连接成功")
  // 心跳检测重置
  // heartCheck.reset().start()
}

function websocketOnError(e) {
  console.log("WebSocket连接发生错误", e)
  reconnect()
}

function websocketOnMessage(e) {
  console.log("WebSocket收到消息:", e.data)
  // 心跳响应
  if (e.data === 'pong') {
    return
  }
  try {
    const msgObj = JSON.parse(e.data)
    if (msgObj.type === 'notification') {
       const content = msgObj.data.content
       const title = msgObj.data.title || '新消息提醒'
       // 增加未读数
       unreadCount.value++
       ElNotification({
         title: title,
         message: content,
         type: 'info',
         duration: 5000,
         onClick: () => {
            // 点击通知跳转到消息中心
            router.push('/user/profile?activeTab=myMessage')
         }
       })
    }
  } catch (err) {
     console.error("解析消息失败", err)
  }
}

function websocketOnClose(e) {
  console.log("WebSocket连接关闭", e)
  reconnect()
}

function reconnect() {
  if (lockReconnect.value) return
  lockReconnect.value = true
  // 没连接上会一直重连，设置延迟避免请求过多
  tt.value && clearTimeout(tt.value)
  tt.value = setTimeout(function () {
    initWebSocket()
    lockReconnect.value = false
  }, 2000)
}

onMounted(() => {
  if (getToken()) {
    initWebSocket()
    loadUnreadCount()  // 获取未读消息数量
    // 监听全局未读数更新事件
    window.addEventListener('unread-update', loadUnreadCount)
  }
})

onUnmounted(() => {
  window.removeEventListener('unread-update', loadUnreadCount)
})

// 监听路由变化或登录状态变化可能需要重新连接，这里简单处理

</script>

<style lang='scss' scoped>
.navbar {
  height: 50px;
  overflow: hidden;
  position: relative;
  background: var(--navbar-bg);
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);

  .hamburger-container {
    line-height: 46px;
    height: 100%;
    float: left;
    cursor: pointer;
    transition: background 0.3s;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgba(0, 0, 0, 0.025);
    }
  }

  .breadcrumb-container {
    float: left;
  }

  .topmenu-container {
    position: absolute;
    left: 50px;
  }

  .errLog-container {
    display: inline-block;
    vertical-align: top;
  }

  .right-menu {
    float: right;
    height: 100%;
    line-height: 50px;
    display: flex;

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }

      &.theme-switch-wrapper {
        display: flex;
        align-items: center;

        svg {
          transition: transform 0.3s;
          
          &:hover {
            transform: scale(1.15);
          }
        }
      }
      
      &.notification-bell {
        display: flex;
        align-items: center;
        
        .el-badge {
          line-height: 1;
        }
        
        .el-icon {
          color: #606266;
          transition: color 0.3s;
          
          &:hover {
            color: #409eff;
          }
        }
      }
    }

    .avatar-container {
      margin-right: 0px;
      padding-right: 0px;

      .avatar-wrapper {
        margin-top: 10px;
        right: 5px;
        position: relative;

        .user-avatar {
          cursor: pointer;
          width: 30px;
          height: 30px;
          border-radius: 50%;
        }

        .user-nickname{
          position: relative;
          left: 5px;
          bottom: 10px;
          font-size: 14px;
          font-weight: bold;
        }

        i {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }
}
</style>
