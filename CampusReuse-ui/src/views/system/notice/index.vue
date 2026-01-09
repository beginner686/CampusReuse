<template>
   <div class="app-container">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
         <el-form-item label="公告标题" prop="noticeTitle">
            <el-input
               v-model="queryParams.noticeTitle"
               placeholder="请输入公告标题"
               clearable
               style="width: 200px"
               @keyup.enter="handleQuery"
            />
         </el-form-item>
         <el-form-item label="操作人员" prop="createBy">
            <el-input
               v-model="queryParams.createBy"
               placeholder="请输入操作人员"
               clearable
               style="width: 200px"
               @keyup.enter="handleQuery"
            />
         </el-form-item>
         <el-form-item label="类型" prop="noticeType">
            <el-select v-model="queryParams.noticeType" placeholder="公告类型" clearable style="width: 200px">
               <el-option
                  v-for="dict in sys_notice_type"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
               />
            </el-select>
         </el-form-item>
         <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
         </el-form-item>
      </el-form>

      <el-row :gutter="10" class="mb8">
         <el-col :span="1.5">
            <el-button
               type="primary"
               plain
               icon="Plus"
               @click="handleAdd"
               v-hasPermi="['system:notice:add']"
            >新增</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button
               type="success"
               plain
               icon="Edit"
               :disabled="single"
               @click="handleUpdate"
               v-hasPermi="['system:notice:edit']"
            >修改</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button
               type="danger"
               plain
               icon="Delete"
               :disabled="multiple"
               @click="handleDelete"
               v-hasPermi="['system:notice:remove']"
            >删除</el-button>
         </el-col>
         <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="loading" :data="noticeList" @selection-change="handleSelectionChange">
         <el-table-column type="selection" width="55" align="center" />
         <el-table-column label="序号" align="center" prop="noticeId" width="100" />
         <el-table-column
            label="公告标题"
            align="center"
            prop="noticeTitle"
            :show-overflow-tooltip="true"
         />
         <el-table-column label="公告类型" align="center" prop="noticeType" width="100">
            <template #default="scope">
               <dict-tag :options="sys_notice_type" :value="scope.row.noticeType" />
            </template>
         </el-table-column>
         <el-table-column label="状态" align="center" prop="status" width="100">
            <template #default="scope">
               <dict-tag :options="sys_notice_status" :value="scope.row.status" />
            </template>
         </el-table-column>
         <el-table-column label="创建者" align="center" prop="createBy" width="100" />
         <el-table-column label="创建时间" align="center" prop="createTime" width="100">
            <template #default="scope">
               <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
            </template>
         </el-table-column>
         <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
            <template #default="scope">
               <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:notice:edit']">修改</el-button>
               <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:notice:remove']" >删除</el-button>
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

      <!-- 添加或修改公告对话框 -->
      <el-dialog :title="title" v-model="open" width="780px" append-to-body>
         <el-form ref="noticeRef" :model="form" :rules="rules" label-width="80px">
            <el-row>
               <el-col :span="12">
                  <el-form-item label="公告标题" prop="noticeTitle">
                     <el-input v-model="form.noticeTitle" placeholder="请输入公告标题" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="公告类型" prop="noticeType">
                     <el-select v-model="form.noticeType" placeholder="请选择">
                        <el-option
                           v-for="dict in sys_notice_type"
                           :key="dict.value"
                           :label="dict.label"
                           :value="dict.value"
                        ></el-option>
                     </el-select>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item label="状态">
                     <el-radio-group v-model="form.status">
                        <el-radio
                           v-for="dict in sys_notice_status"
                           :key="dict.value"
                           :value="dict.value"
                        >{{ dict.label }}</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
               <el-col :span="24">
                  <el-form-item label="内容">
                    <editor v-model="form.noticeContent" :min-height="192"/>
                  </el-form-item>
               </el-col>
            </el-row>
         </el-form>
         <template #footer>
            <div class="dialog-footer">
               <el-button type="primary" @click="submitForm">确 定</el-button>
               <el-button @click="cancel">取 消</el-button>
            </div>
         </template>
      </el-dialog>
   </div>
</template>

<script setup name="Notice">
import { listNotice, getNotice, delNotice, addNotice, updateNotice } from "@/api/system/notice"
import { sendMsg, getContactList, getChatHistory } from "@/api/system/chat"
import { ref, reactive, toRefs, getCurrentInstance, computed, nextTick, onMounted, onUnmounted } from 'vue'
import useUserStore from '@/store/modules/user'
import bus from '@/utils/eventBus'

const { proxy } = getCurrentInstance()
const { sys_notice_status, sys_notice_type } = proxy.useDict("sys_notice_status", "sys_notice_type")
const userStore = useUserStore()

// --- Tab & Chat Logic Start ---
const activeTab = ref('notice')
const unreadCount = computed(() => {
   // 计算所有联系人的未读数之和
   if (!chatContactList.value) return 0
   return chatContactList.value.reduce((sum, c) => sum + (c.unreadCount || 0), 0)
})

// Chat Data
const contactSearch = ref('')
const currentChatUser = ref(null)
const inputMessage = ref('')
const messageScrollRef = ref(null)
const myAvatar = computed(() => userStore.avatar || "https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png")

// Real Data
const chatContactList = ref([])
const chatMessageList = ref([])

const filteredContacts = computed(() => {
   if (!contactSearch.value) return chatContactList.value
   return chatContactList.value.filter(c => (c.senderNickName && c.senderNickName.includes(contactSearch.value)))
})

// 初始化加载联系人
function initContacts() {
   getContactList().then(res => {
      // 这里的 res.data 是 SysChatMsg 对象列表，其中 sender_id 是对方ID
      chatContactList.value = res.data.map(item => ({
         id: item.senderId, // 对方ID (Mapper里做了处理)
         nickname: item.senderNickName || '未知用户',
         avatar: item.senderAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
         lastMsg: item.msgType === 'image' ? '[图片]' : item.content,
         lastTime: item.createTime, // 这里可以格式化时间
         unreadCount: item.unreadCount || 0
      }))
   })
}

function handleContactSelect(contact) {
   currentChatUser.value = contact
   // 选中后清空未读
   contact.unreadCount = 0
   
   // 加载历史记录
   getChatHistory(contact.id).then(res => {
      chatMessageList.value = res.data.map(item => ({
         // 判断 senderId 是否等于当前用户ID
         isMe: item.senderId === userStore.id,
         content: item.content,
         time: item.createTime // 简单处理
      }))
      scrollToBottom()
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
          time: new Date().toLocaleString()
       })
       inputMessage.value = ''
       scrollToBottom()
       
       // 更新联系人列表的“最新消息”
       const contact = chatContactList.value.find(c => c.id === currentChatUser.value.id)
       if(contact) {
          contact.lastMsg = text
          contact.lastTime = '刚刚'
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

// 监听 WebSocket 消息
function handleSocketMessage(payload) {
   // payload 结构: { type: 'CHAT_MSG', payload: SysChatMsg }
   if (payload.type === 'CHAT_MSG') {
      const msg = payload.payload
      const senderId = msg.senderId
      
      // 1. 如果当前正在和这个人聊天，直接上屏
      if (currentChatUser.value && currentChatUser.value.id === senderId) {
         chatMessageList.value.push({
            isMe: false,
            content: msg.content,
            time: msg.createTime
         })
         scrollToBottom()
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
         // 新联系人，重新刷新列表或者手动 push
         initContacts() 
      }
   }
}
// --- Tab & Chat Logic End ---

// --- Existing Notice Logic ---
const noticeList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref("")

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    noticeTitle: undefined,
    createBy: undefined,
    status: undefined
  },
  rules: {
    noticeTitle: [{ required: true, message: "公告标题不能为空", trigger: "blur" }],
    noticeType: [{ required: true, message: "公告类型不能为空", trigger: "change" }]
  },
})

const { queryParams, form, rules } = toRefs(data)

/** 查询公告列表 */
function getList() {
  loading.value = true
  listNotice(queryParams.value).then(response => {
    noticeList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 取消按钮 */
function cancel() {
  open.value = false
  reset()
}

/** 表单重置 */
function reset() {
  form.value = {
    noticeId: undefined,
    noticeTitle: undefined,
    noticeType: undefined,
    noticeContent: undefined,
    status: "0"
  }
  proxy.resetForm("noticeRef")
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef")
  handleQuery()
}

/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.noticeId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "添加公告"
}

/**修改按钮操作 */
function handleUpdate(row) {
  reset()
  const noticeId = row.noticeId || ids.value
  getNotice(noticeId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "修改公告"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["noticeRef"].validate(valid => {
    if (valid) {
      if (form.value.noticeId != undefined) {
        updateNotice(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addNotice(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const noticeIds = row.noticeId || ids.value
  proxy.$modal.confirm('是否确认删除公告编号为"' + noticeIds + '"的数据项？').then(function() {
    return delNotice(noticeIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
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
