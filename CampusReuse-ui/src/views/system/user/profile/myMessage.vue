<template>
  <div class="app-container">
     <!-- 顶部切换 Tab -->
     <div class="top-nav-tabs">
        <el-radio-group v-model="activeTab" fill="#409EFF">
           <el-radio-button value="notice">系统通知</el-radio-button>
           <el-radio-button value="chat">
              私信聊天
              <el-badge v-if="unreadCount > 0" :value="unreadCount" class="badge-dot" />
           </el-radio-button>
        </el-radio-group>
     </div>

     <!-- Tab 1: 系统通知 (原有内容) -->
     <div v-show="activeTab === 'notice'" class="notice-tab-content">
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              icon="Check"
              :disabled="multiple"
              @click="handleRead"
            >标记已读</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="multiple"
              @click="handleDelete"
            >删除</el-button>
          </el-col>
        </el-row>

        <el-table v-loading="loading" :data="messageList" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="状态" align="center" width="80">
            <template #default="scope">
              <el-badge is-dot class="item" v-if="scope.row.isRead === '0'">
                 <span>未读</span>
              </el-badge>
              <span v-else style="color: #909399">已读</span>
            </template>
          </el-table-column>
          <el-table-column label="类型" align="center" width="100">
            <template #default="scope">
              <dict-tag :options="message" :value="scope.row.messageType" />
            </template>
          </el-table-column>
          <el-table-column label="标题" prop="title" min-width="150" show-overflow-tooltip>
            <template #default="scope">
               <span class="link-type" @click="handleView(scope.row)">{{ scope.row.title }}</span>
            </template>
          </el-table-column>
          <el-table-column label="内容" prop="content" min-width="200" show-overflow-tooltip>
            <template #default="scope">
               <span style="cursor: pointer" @click="handleView(scope.row)">{{ scope.row.content }}</span>
            </template>
          </el-table-column>
          <el-table-column label="时间" prop="createTime" width="160" align="center">
            <template #default="scope">
              <span>{{ parseTime(scope.row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template #default="scope">
              <el-button link type="primary" @click="handleView(scope.row)">查看</el-button>
              <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="total > 0"
          :total="total"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          @pagination="getList"
        />
     </div>

     <!-- Tab 2: 私信聊天 -->
     <div v-show="activeTab === 'chat'" class="chat-container">
        <!-- 左侧联系人列表 -->
        <div class="chat-sidebar">
           <div class="sidebar-search">
              <el-input placeholder="搜索联系人" prefix-icon="Search" v-model="contactSearch" clearable />
           </div>
           <el-scrollbar class="contact-list">
              <div 
                 v-for="contact in filteredContacts" 
                 :key="contact.id" 
                 class="contact-item"
                 :class="{ active: currentChatUser && currentChatUser.id === contact.id }"
                 @click="handleContactSelect(contact)"
                 @mouseenter="contact.showDel = true"
                 @mouseleave="contact.showDel = false"
              >
                 <el-avatar :src="getImageUrl(contact.avatar)" shape="square" :size="40">
                    <img :src="defAvatar" />
                 </el-avatar>
                 <div class="contact-info">
                    <div class="contact-top">
                       <span class="nickname">{{ contact.nickname }}</span>
                       <span class="time">{{ formatTime(contact.lastTime) }}</span>
                    </div>
                    <div class="last-msg text-ellipsis">{{ contact.lastMsg }}</div>
                 </div>
                 <el-badge v-if="contact.unreadCount > 0" :value="contact.unreadCount" class="unread-badge" />
                 
                 <!-- 删除按钮 (悬浮显示) -->
                 <div class="contact-del" v-show="contact.showDel" @click.stop="handleDeleteChat(contact)">
                    <el-icon><Delete /></el-icon>
                 </div>
              </div>
           </el-scrollbar>
        </div>

        <!-- 右侧聊天窗口 -->
        <div class="chat-main">
           <div v-if="currentChatUser" class="chat-window">
              <div class="chat-header">
                 <span class="title">{{ currentChatUser.nickname }}</span>
              </div>
              
              <div class="chat-messages" ref="messageScrollRef">
                 <div v-for="(msg, index) in chatMessageList" :key="index" class="message-row" :class="{ 'my-message': msg.isMe }">
                    <el-avatar v-if="!msg.isMe" :src="getImageUrl(currentChatUser.avatar)" class="msg-avatar" :size="36">
                       <img :src="defAvatar" />
                    </el-avatar>
                    <div class="msg-content">
                       <div class="bubble">{{ msg.content }}</div>
                       <div class="msg-time">{{ formatTime(msg.time) }}</div>
                    </div>
                    <el-avatar v-if="msg.isMe" :src="getImageUrl(userStore.avatar)" class="msg-avatar" :size="36">
                       <img :src="defAvatar" />
                    </el-avatar>
                 </div>
              </div>

              <div class="chat-input-area">
                 <el-input
                    v-model="inputMessage"
                    type="textarea"
                    :rows="3"
                    placeholder="按 Enter 发送消息"
                    resize="none"
                    @keyup.enter.exact="handleSend"
                 />
                 <div class="input-actions">
                    <el-button type="primary" size="small" @click="handleSend" :disabled="!inputMessage.trim()">发送</el-button>
                 </div>
              </div>
           </div>
           
           <div v-else class="empty-chat">
              <el-empty description="请选择联系人开始聊天" />
           </div>
        </div>
     </div>
  </div>
</template>

<script setup>
import { listMessage, readMessage, delMessage } from "@/api/market/message"
import { sendMsg, getContactList, getChatHistory, delConversation, markAsRead } from "@/api/system/chat"
import { ref, reactive, toRefs, getCurrentInstance, computed, nextTick, onMounted, onUnmounted, watch } from 'vue'
import useUserStore from '@/store/modules/user'
import bus from '@/utils/eventBus'
import { useRouter, useRoute } from 'vue-router'
import defAvatar from '@/assets/images/profile.jpg'

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()
const { message } = proxy.useDict("message")
const userStore = useUserStore()

// 监听路由参数变化，处理跳转
watch(() => route.query.chatUserId, (val) => {
    if (val) {
        handleUrlJump()
    }
})

// --- Tab & Chat Logic Start ---
const activeTab = ref('notice')

// Chat Data
const contactSearch = ref('')
const currentChatUser = ref(null)
const inputMessage = ref('')
const messageScrollRef = ref(null)

// Real Data
const chatContactList = ref([])
const chatMessageList = ref([])

const unreadCount = computed(() => {
   if (!chatContactList.value) return 0
   return chatContactList.value.reduce((sum, c) => sum + (c.unreadCount || 0), 0)
})

const filteredContacts = computed(() => {
   if (!contactSearch.value) return chatContactList.value
   return chatContactList.value.filter(c => (c.nickname && c.nickname.includes(contactSearch.value)))
})

// 获取图片地址
function getImageUrl(url) {
  if (!url) {
    return defAvatar
  }

  const baseApi = import.meta.env.VITE_APP_BASE_API || ''

  // 远程地址或 data/blob 直接返回
  if (
    url.startsWith('http://') ||
    url.startsWith('https://') ||
    url.startsWith('data:') ||
    url.startsWith('blob:')
  ) {
    return url
  }

  // 前端打包后的静态资源路径
  if (url.startsWith('/assets/')) {
    return url
  }

  // 后端静态映射资源，保持 /profile/** 访问（该路径可匿名访问）
  if (url.startsWith('/profile/')) {
    return `${baseApi}${url}`
  }

  // 已经带 baseApi 前缀时避免重复拼接
  if (baseApi && url.startsWith(baseApi + '/')) {
    return url
  }

  return `${baseApi}${url.startsWith('/') ? url : `/${url}`}`
}

// 初始化加载联系人
function initContacts() {
   getContactList().then(res => {
      // 这里的 res.data 是 SysChatMsg 对象列表，其中 sender_id 是对方ID
      chatContactList.value = res.data.map(item => ({
         id: item.senderId, // 对方ID
         nickname: item.senderNickName || '未知用户',
         avatar: item.senderAvatar, // 这里可能是相对路径
         lastMsg: item.msgType === 'image' ? '[图片]' : item.content,
         lastTime: item.createTime, 
         unreadCount: item.unreadCount || 0,
         showDel: false
      }))
      
      // 联系人加载完毕后，处理 URL 跳转逻辑
      handleUrlJump()
   })
}

// 处理从订单页面跳转过来的聊天请求
function handleUrlJump() {
    const targetId = route.query.chatUserId
    const targetName = route.query.chatUserName
    const targetAvatar = route.query.chatUserAvatar
    
    if (!targetId) return
    
    // 切换到私信 Tab
    activeTab.value = 'chat'
    
    // 用 Number 比较以避免类型不一致
    const numTargetId = Number(targetId)
    
    // 如果已经在和这个人聊天，清除URL参数后直接返回
    if (currentChatUser.value && Number(currentChatUser.value.id) === numTargetId) {
        // 清除URL参数，防止重复触发
        router.replace({ path: route.path, query: { activeTab: 'myMessage' } })
        return
    }
    
    // 查找联系人是否存在于列表中（用Number比较）
    let contact = chatContactList.value.find(c => Number(c.id) === numTargetId)
    
    if (!contact) {
        // 如果不在列表里，创建一个临时联系人并置顶
        contact = {
            id: numTargetId,
            nickname: targetName || '新朋友',
            avatar: targetAvatar,
            lastMsg: '', // 不显示假消息
            lastTime: new Date(),
            unreadCount: 0,
            showDel: false
        }
        chatContactList.value.unshift(contact)
    }
    
    // 自动选中该联系人
    handleContactSelect(contact)
    
    // 清除URL参数，防止刷新后重复触发
    router.replace({ path: route.path, query: { activeTab: 'myMessage' } })
}

/** 删除会话（仅从列表隐藏，不删除聊天记录） */
function handleDeleteChat(contact) {
    if (!contact) return
    proxy.$modal.confirm('确认从列表中移除与 "' + contact.nickname + '" 的对话吗？（聊天记录会保留）').then(() => {
        // 仅从本地列表移除，不调用后端删除API
        chatContactList.value = chatContactList.value.filter(c => c.id !== contact.id)
        // 如果当前选中的就是该联系人，则清空右侧
        if (currentChatUser.value && currentChatUser.value.id === contact.id) {
            currentChatUser.value = null
            chatMessageList.value = []
        }
        proxy.$modal.msgSuccess("已从列表移除")
    }).catch(() => {})
}

function handleContactSelect(contact) {
   currentChatUser.value = contact
   contact.unreadCount = 0
   
   // 调用后端标记消息已读
   if (contact.id) {
      markAsRead(contact.id).then(() => {
         window.dispatchEvent(new CustomEvent('unread-update'))
      }).catch(() => {})
   }
   
   getChatHistory(contact.id).then(res => {
      if (!res.data || res.data.length === 0) {
         chatMessageList.value = []
         return
      }
      
      chatMessageList.value = res.data.map(item => ({
         isMe: Number(item.senderId) === Number(userStore.id),
         content: item.content,
         time: item.createTime 
      }))
      scrollToBottom()
   }).catch(err => {
      console.error('加载聊天记录失败:', err)
   })
}


function handleSend() {
   const text = inputMessage.value.trim()
   if (!text || !currentChatUser.value) return
   
   const msgData = {
      receiverId: currentChatUser.value.id,
      content: text,
      msgType: 'text'
   }

   sendMsg(msgData).then(res => {
       // 发送成功后，手动推入列表
       chatMessageList.value.push({
          isMe: true,
          content: text,
          time: new Date()
       })
       inputMessage.value = ''
       scrollToBottom()
       
       // 更新联系人列表的“最新消息”
       const contact = chatContactList.value.find(c => c.id === currentChatUser.value.id)
       if(contact) {
          contact.lastMsg = text
          contact.lastTime = new Date()
       }
   })
}

function scrollToBottom() {
   nextTick(() => {
      if (messageScrollRef.value) {
         messageScrollRef.value.scrollTop = messageScrollRef.value.scrollHeight
      }
   })
}

// 格式化时间
function formatTime(timeVal) {
   if (!timeVal) return ''
   // 简单处理，可引入 parseTime
   const d = new Date(timeVal)
   return !isNaN(d) ? d.toLocaleString([], {month:'2-digit', day:'2-digit', hour:'2-digit', minute:'2-digit'}) : timeVal
}

// 监听 WebSocket 消息
function handleSocketMessage(payload) {
   // payload 结构: { type: 'CHAT_MSG', payload: SysChatMsg }
   if (payload.type === 'CHAT_MSG') {
      const msg = payload.payload
      const senderId = msg.senderId // 发送者ID (即对方ID)
      
      // 1. 如果当前正在和这个人聊天，直接上屏
      if (currentChatUser.value && currentChatUser.value.id === senderId) {
         chatMessageList.value.push({
            isMe: false, // 对方发的
            content: msg.content,
            time: msg.createTime
         })
         scrollToBottom()
         // 正在聊天中，立即标记为已读并刷新铃铛
         markAsRead(senderId).then(() => {
            window.dispatchEvent(new CustomEvent('unread-update'))
         }).catch(() => {})
      }
      
      // 2. 更新/新增联系人列表
      let contact = chatContactList.value.find(c => c.id === senderId)
      if (contact) {
         contact.lastMsg = msg.content
         contact.lastTime = msg.createTime
         if (!currentChatUser.value || currentChatUser.value.id !== senderId) {
            contact.unreadCount = (contact.unreadCount || 0) + 1
         }
      } else {
         // 新联系人
         initContacts() 
      }
   }
}
// --- Tab & Chat Logic End ---

// --- Existing System Notice Logic ---
const loading = ref(true)
const messageList = ref([])
const total = ref(0)
const ids = ref([])
const multiple = ref(true)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  isRead: undefined
})

function getList() {
  loading.value = true
  listMessage(queryParams).then(response => {
    messageList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.messageId)
  multiple.value = !selection.length
}

function handleView(row) {
  if (row.isRead === '0') {
    readMessage(row.messageId).then(() => {
      row.isRead = '1'
      window.dispatchEvent(new CustomEvent('unread-update'))
    })
  }

  const type = row.messageType; 
  console.log('Viewing message:', row);

  // 1. 基础校验：如果没有关联ID，直接弹窗显示内容
  if (!row.targetId || row.targetId === '0' || row.targetId === 0 || row.targetId === '?') {
    proxy.$alert(row.content, row.title, { confirmButtonText: '确定' });
    return;
  }

  // 2. 根据类型进行跳转
  // 0=商品/系统通知, 2=订单通知
  if (type === '0' || type === '2') {
    // 兼容逻辑：通过标题/内容关键字识别是否为订单相关
    const isOrder = row.title.includes('订单') || row.content.includes('订单') || 
                    row.title.includes('退款') || row.content.includes('退款') ||
                    row.title.includes('发货') || row.content.includes('发货') ||
                    row.title.includes('收货');
    
    if (isOrder) {
      router.push('/market/order/detail/' + row.targetId);
    } else {
      // 默认跳往商品详情
      router.push({
        path: '/mall/detail/' + row.targetId,
        query: { action: 'comment' }
      });
    }
  } 
  // 1=求购相关通知 (或者是 type 4 也是求购相关)
  else if (type === '1' || type === '4') {
    router.push({
      path: '/market/demand',
      query: { highlightId: row.targetId }
    });
  } 
  // 3=纯商品评价通知
  else if (type === '3') {
    router.push({
      path: '/mall/detail/' + row.targetId,
      query: { action: 'comment' }
    });
  } 
  // 其他情况：弹窗显示
  else {
    proxy.$alert(row.content, row.title, { confirmButtonText: '确定' });
  }
}

function handleRead() {
  const messageIds = ids.value.join(",")
  readMessage(messageIds).then(() => {
    getList()
    proxy.$modal.msgSuccess("标记成功")
    window.dispatchEvent(new CustomEvent('unread-update'))
  })
}

function handleDelete(row) {
  const messageIds = row.messageId || ids.value.join(",")
  proxy.$modal.confirm('确认要删除选中的消息吗？').then(function() {
    return delMessage(messageIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
    window.dispatchEvent(new CustomEvent('unread-update'))
  }).catch(() => {})
}

onMounted(() => {
  getList()
  initContacts()
  bus.on('socket-message', handleSocketMessage)
})

onUnmounted(() => {
  bus.off('socket-message', handleSocketMessage)
})
</script>

<style scoped lang="scss">
.top-nav-tabs {
   margin-bottom: 20px;
   text-align: center;
   .badge-dot {
      margin-left: 5px;
      :deep(.el-badge__content) {
         border: none;
      }
   }
}

// Chat Styles
.chat-container {
   display: flex;
   height: 600px;
   background: #fff;
   border: 1px solid #dcdfe6;
   border-radius: 12px;
   box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
   overflow: hidden;

   .chat-sidebar {
      width: 250px;
      border-right: 1px solid #ebeef5;
      display: flex;
      flex-direction: column;
      background: #fcfcfc;

      .sidebar-search {
         padding: 15px;
         border-bottom: 1px solid #ebeef5;
      }

      .contact-list {
         flex: 1;
         .contact-item {
            display: flex;
            align-items: center;
            padding: 12px 15px;
            cursor: pointer;
            transition: all 0.2s;
            position: relative;

            &:hover {
               background: #f0f2f5;
            }
            &.active {
               background: #e6f1fc;
               &::before {
                  content: '';
                  position: absolute;
                  left: 0;
                  top: 0;
                  bottom: 0;
                  width: 3px;
                  background: #409EFF;
               }
            }

            .contact-info {
               flex: 1;
               margin-left: 10px;
               overflow: hidden;
               .contact-top {
                  display: flex;
                  justify-content: space-between;
                  margin-bottom: 4px;
                  .nickname { font-size: 14px; font-weight: bold; color: #333; }
                  .time { font-size: 12px; color: #999; }
               }
               .last-msg {
                  font-size: 12px;
                  color: #888;
               }
            }
            
            .unread-badge {
               margin-left: 5px;
            }

            .contact-del {
               position: absolute;
               right: 10px;
               top: 50%;
               transform: translateY(-50%);
               color: #f56c6c;
               padding: 5px;
               border-radius: 50%;
               background: #fff;
               box-shadow: 0 2px 5px rgba(0,0,0,0.1);
               
               &:hover {
                  background: #fef0f0;
               }
            }
         }
      }
   }

   .chat-main {
      flex: 1;
      display: flex;
      flex-direction: column;
      background: #fff;
      min-width: 0;
      min-height: 0;
      
      .empty-chat {
         flex: 1;
         display: flex;
         align-items: center;
         justify-content: center;
      }

      .chat-window {
         flex: 1;
         display: flex;
         flex-direction: column;
         min-height: 0;
         
         .chat-header {
            height: 60px;
            border-bottom: 1px solid #ebeef5;
            display: flex;
            align-items: center;
            padding: 0 20px;
            font-size: 16px;
            font-weight: bold;
            color: #333;
         }

         .chat-messages {
            flex: 1;
            min-height: 0;
            padding: 20px;
            overflow-y: auto;
            background: #f9f9f9;
            
            .message-row {
               display: flex;
               margin-bottom: 20px;
               
               .msg-avatar {
                  flex-shrink: 0;
               }

               .msg-content {
                  max-width: 70%;
                  margin: 0 10px;
                  display: flex;
                  flex-direction: column;
                  
                  .bubble {
                     padding: 10px 14px;
                     border-radius: 8px;
                     font-size: 14px;
                     line-height: 1.5;
                     position: relative;
                     word-break: break-all;
                  }
                  
                  .msg-time {
                     font-size: 12px;
                     color: #999;
                     margin-top: 5px;
                  }
               }

               // 对方消息
               &:not(.my-message) {
                  .msg-content {
                     align-items: flex-start;
                     .bubble {
                        background: #fff;
                        border: 1px solid #ebeef5;
                        border-top-left-radius: 2px;
                     }
                  }
               }

               // 我方消息
               &.my-message {
                  justify-content: flex-end;
                  .msg-content {
                     align-items: flex-end;
                     .bubble {
                        background: #409EFF;
                        color: #fff;
                        border-top-right-radius: 2px;
                     }
                  }
               }
            }
         }

         .chat-input-area {
            height: 140px;
            flex-shrink: 0;
            border-top: 1px solid #ebeef5;
            padding: 15px;
            display: flex;
            flex-direction: column;
            
            :deep(.el-textarea__inner) {
               border: none;
               resize: none;
               padding: 0;
               box-shadow: none;
               background: transparent;
            }
            
            .input-actions {
               display: flex;
               justify-content: flex-end;
               margin-top: 10px;
            }
         }
      }
   }
}

.text-ellipsis {
   white-space: nowrap;
   overflow: hidden;
   text-overflow: ellipsis;
}
</style>
