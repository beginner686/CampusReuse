<template>
  <div class="demand-hall-container">
    <!-- 顶部横幅 -->
    <div class="mall-banner">
      <div class="banner-content">
        <h1>校园求购大厅</h1>
        <p>发布你的心愿，让同学帮你实现 ~</p>
        <div class="banner-actions">
           <el-button type="warning" round icon="Plus" class="btn-publish" @click="handlePublish">发布求购</el-button>
           <el-button 
             :type="isMyDemandView ? 'success' : 'info'" 
             round 
             icon="User" 
             @click="toggleMyDemandView"
           >{{ isMyDemandView ? '返回求购大厅' : '管理我的求购' }}</el-button>
        </div>
      </div>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="求购标题">
          <el-input v-model="queryParams.title" placeholder="搜索求购信息" clearable style="width: 200px" @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 求购列表 -->
    <el-row :gutter="20" v-loading="loading">
      <el-col :span="24" v-for="item in demandList" :key="item.demandId" :id="'demand-' + item.demandId" style="margin-bottom: 15px">
        <el-card shadow="hover" class="demand-card">
          <div class="demand-header">
            <span class="demand-title">{{ item.title }}</span>
            <el-tag :type="statusType(item.status)">{{ statusLabel(item.status) }}</el-tag>
          </div>
          <div class="demand-body">
            <div class="demand-desc">{{ item.description }}</div>
            <div class="demand-meta">
              <span><el-icon><Money /></el-icon> 预算: ¥{{ item.budget }}</span>
              <span><el-icon><User /></el-icon> {{ item.nickName }}</span>
              <span><el-icon><Clock /></el-icon> {{ parseTime(item.createTime) }}</span>
            </div>
            <div class="demand-contact flex-between" v-if="isValid(item.status)">
               <div>
                  <el-icon><Phone /></el-icon> 联系方式: {{ maskPhone(item.contactWay) }}
               </div>
               <el-button 
                 v-if="userStore.id !== item.userId" 
                 type="primary" 
                 link 
                 icon="ChatDotRound"
                 size="small"
                 @click="handleContact(item)"
               >私信联系</el-button>
            </div>
          </div>
          <div class="demand-footer">
             <template v-if="isMyDemandView">
                <el-button type="primary" link icon="Edit" @click="handleEdit(item)">编辑</el-button>
                <el-button type="danger" link icon="Delete" @click="handleDelete(item)">删除</el-button>
                <el-button v-if="item.status === '0'" type="success" link icon="Check" @click="handleFinish(item)">标记完成</el-button>
             </template>
             <template v-else>
                <el-button type="primary" link icon="ChatDotRound" @click="handleComment(item)">我以此评论回应</el-button>
             </template>
             <el-button link @click="toggleComments(item)">
                查看评论 {{ item.commentCount ? `(${item.commentCount})` : '' }}
                <el-icon><ArrowDown v-if="!item.showComments"/><ArrowUp v-else/></el-icon>
             </el-button>
          </div>
          
          <!-- 评论区 (折叠) -->
          <div class="comment-section" v-if="item.showComments">
             <div class="comment-list" v-loading="item.loadingComments">
                <div v-if="!item.comments || item.comments.length === 0" class="no-comment">暂无评论</div>
                <div v-else v-for="comment in getTopLevelComments(item)" :key="comment.commentId" class="comment-item">
                    <div class="comment-user">
                        <img :src="getAvatarUrl(comment.userAvatar)" class="user-avatar">
                        <span class="user-name">{{ comment.userNickName }}</span>
                        <span class="comment-time">{{ parseTime(comment.createTime) }}</span>
                    </div>
                    <div class="comment-content">{{ comment.content }}</div>
                    <div class="comment-actions">
                        <el-button link type="primary" size="small" @click="handleReply(item, comment)">回复</el-button>
                        <el-button 
                          v-if="userStore.id === comment.userId" 
                          link 
                          type="danger" 
                          size="small" 
                          @click="handleDeleteComment(comment, item)"
                        >删除</el-button>
                    </div>

                    <!-- 内联回复框 -->
                    <div class="inline-reply-box" v-if="item.replyingTo === comment.commentId">
                      <el-input v-model="item.replyContent" placeholder="回复该评论..." size="small" @keyup.enter="submitInlineReply(item, comment)">
                        <template #append>
                          <el-button type="primary" @click="submitInlineReply(item, comment)">发送</el-button>
                        </template>
                      </el-input>
                      <el-button link size="small" @click="cancelReply(item)" style="margin-left: 10px;">取消</el-button>
                    </div>

                    <!-- 回复区域 -->
                    <div class="reply-section" v-if="getReplyCount(item, comment.commentId) > 0">
                      <el-button link type="primary" @click="toggleReplies(item, comment.commentId)" class="toggle-replies-btn" style="padding-left: 0;">
                        <el-icon v-if="!item.expandedComments || !item.expandedComments[comment.commentId]"><ArrowRight /></el-icon>
                        <el-icon v-else><ArrowDown /></el-icon>
                        {{ (item.expandedComments && item.expandedComments[comment.commentId]) ? '收起回复' : `展开${getReplyCount(item, comment.commentId)}条回复` }}
                      </el-button>
                      
                      <div class="reply-list" v-if="item.expandedComments && item.expandedComments[comment.commentId]">
                        <div v-for="reply in getReplies(item, comment.commentId)" :key="reply.commentId" class="reply-item">
                          <div class="reply-header">
                            <span class="user-name">{{ reply.userNickName }}</span>
                            <span class="reply-time">{{ parseTime(reply.createTime) }}</span>
                          </div>
                          <div class="reply-content">{{ reply.content }}</div>
                          <div class="reply-actions">
                            <el-button link type="primary" size="small" @click="handleReply(item, reply)">回复</el-button>
                            <el-button v-if="userStore.id === reply.userId" link type="danger" size="small" @click="handleDeleteComment(reply, item)">删除</el-button>
                          </div>
                          
                          <!-- 回复的内联回复框 -->
                          <div class="inline-reply-box" v-if="item.replyingTo === reply.commentId">
                            <el-input v-model="item.replyContent" placeholder="回复该评论..." size="small" @keyup.enter="submitInlineReply(item, reply)">
                              <template #append>
                                <el-button type="primary" @click="submitInlineReply(item, reply)">发送</el-button>
                              </template>
                            </el-input>
                            <el-button link size="small" @click="cancelReply(item)" style="margin-left: 10px;">取消</el-button>
                          </div>
                        </div>
                      </div>
                    </div>
                </div>
             </div>
             <div class="comment-input">
                <el-input v-model="item.newComment" placeholder="我有闲置，联系我..." class="input-with-select" @keyup.enter="submitComment(item)">
                   <template #append>
                     <el-button icon="Position" @click="submitComment(item)"></el-button>
                   </template>
                </el-input>
             </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 空状态 -->
    <el-empty v-if="!loading && demandList.length === 0" description="暂无求购信息，快去发布一个心愿吧~">
      <el-button type="warning" @click="handlePublish">发布求购</el-button>
    </el-empty>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 发布求购弹窗 -->
    <el-dialog title="发布求购" v-model="publishDialog.visible" width="500px" append-to-body>
      <el-form ref="publishFormRef" :model="publishDialog.form" :rules="publishRules" label-width="80px">
        <el-form-item label="求购标题" prop="title">
          <el-input v-model="publishDialog.form.title" placeholder="例如：求购一本二手数分教材" maxlength="50" />
        </el-form-item>
        <el-form-item label="期望价格" prop="budget">
          <el-input-number v-model="publishDialog.form.budget" :min="0" :precision="2" :step="1" style="width: 200px" />
        </el-form-item>
        <el-form-item label="联系方式" prop="contactWay">
          <el-input v-model="publishDialog.form.contactWay" placeholder="QQ / 微信 / 手机号" maxlength="50" />
        </el-form-item>
        <el-form-item label="详细描述" prop="description">
          <el-input v-model="publishDialog.form.description" type="textarea" :rows="4" placeholder="描述越详细，越容易买到心仪的物品哦~" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="submitLoading" @click="submitPublish">发布</el-button>
          <el-button @click="publishDialog.visible = false">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DemandList">
import { listDemand, addDemand, updateDemand, delDemand } from "@/api/market/demand"
import { listComment, addComment, delComment } from "@/api/market/comment"
import request from '@/utils/request'
import defAvatar from "@/assets/images/profile.jpg"
import useUserStore from '@/store/modules/user'
import { ArrowLeft, ArrowRight, ArrowDown, ArrowUp, Money, User, Clock, Phone, Position, ChatDotRound } from '@element-plus/icons-vue'
import { maskPhone } from "@/utils/mask"
import { nextTick } from 'vue'

const { proxy } = getCurrentInstance()
const loading = ref(true)
const demandList = ref([])
const total = ref(0)
const defMsgAvatar = defAvatar
const userStore = useUserStore()
const route = useRoute()
const publishFormRef = ref(null)
const baseUrl = import.meta.env.VITE_APP_BASE_API

// 获取头像完整 URL
function getAvatarUrl(avatar) {
  if (!avatar) return defMsgAvatar
  if (avatar.startsWith('http://') || avatar.startsWith('https://') || avatar.startsWith('data:')) {
    return avatar
  }
  return baseUrl + avatar
}

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    title: null,
    status: '0' 
  }
})

// 发布弹窗数据
const publishDialog = reactive({
  visible: false,
  loading: false, // 提交状态
  form: {
    title: null,
    budget: null,
    contactWay: null,
    description: null
  }
})

const publishRules = {
  title: [{ required: true, message: "求购标题不能为空", trigger: "blur" }],
  description: [{ required: true, message: "详细描述不能为空", trigger: "blur" }],
  contactWay: [{ required: true, message: "联系方式不能为空", trigger: "blur" }]
}

const { queryParams } = toRefs(data)
const submitLoading = ref(false) // 发布按钮loading
const isMyDemandView = ref(false)

/** 切换我的求购视图 */
function toggleMyDemandView() {
    isMyDemandView.value = !isMyDemandView.value
    queryParams.value.pageNum = 1
    if (isMyDemandView.value) {
        queryParams.value.status = null // 显示所有状态的旧有求购
    } else {
        queryParams.value.status = '0'
    }
    getList()
}

function getList() {
  loading.value = true
  const listApi = isMyDemandView.value ? '/market/demand/myList' : '/market/demand/list'
  request({
      url: listApi,
      method: 'get',
      params: queryParams.value
  }).then(response => {
    demandList.value = response.rows
    total.value = response.total
    loading.value = false
    
    // 检查是否有高亮请求（来自通知跳转）
    if (route.query.highlightId) {
        nextTick(() => {
            const item = demandList.value.find(d => d.demandId == route.query.highlightId);
            if (item) {
                 // 自动展开评论
                 if (!item.showComments) {
                     handleComment(item);
                 }
                 // 滚动到该位置
                 const el = document.getElementById(`demand-${item.demandId}`);
                 if (el) el.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }
        });
    }
  })
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.value.title = null
  handleQuery()
}

// 发布求购 - 打开弹窗
function handlePublish() {
  publishDialog.form = {
    title: null,
    budget: null,
    contactWay: null,
    description: null
  }
  publishDialog.visible = true
}

// 提交发布
function submitPublish() {
  publishFormRef.value.validate(valid => {
    if (valid) {
      submitLoading.value = true
      addDemand(publishDialog.form).then(res => {
        proxy.$modal.msgSuccess("发布成功")
        publishDialog.visible = false
        getList() // 刷新列表
      }).finally(() => {
        submitLoading.value = false
      })
    }
  })
}

function statusType(status) {
   if (status === '0') return 'success'
   if (status === '1') return 'info'
   return 'danger'
}

function statusLabel(status) {
   if (status === '0') return '求购中'
   if (status === '1') return '已完成'
   return '已下架'
}

function isValid(status) {
    return status === '0';
}

function handleComment(item) {
    item.showComments = true;
    // Load comments if not loaded?
    if (!item.comments) {
        loadComments(item);
    }
}

function toggleComments(item) {
    item.showComments = !item.showComments;
    if (item.showComments && !item.comments) {
        loadComments(item);
    }
}

function loadComments(item) {
    item.loadingComments = true;
    request({
        url: '/market/comment/demand/' + item.demandId,
        method: 'get'
    }).then(res => {
        item.comments = res.data;
        item.loadingComments = false;
        if (!item.expandedComments) item.expandedComments = {};
    })
}

function submitComment(item) {
    if (!item.newComment || !item.newComment.trim()) {
        proxy.$modal.msgWarning("请输入评论内容");
        return;
    }
    const data = {
        demandId: item.demandId,
        content: item.newComment.trim(),
        parentId: 0
    };
    addComment(data).then(res => {
        proxy.$modal.msgSuccess("评论成功");
        item.newComment = "";
        loadComments(item);
    })
}

function handleDeleteComment(comment, item) {
    proxy.$modal.confirm('是否确认删除这条评论？').then(function() {
      return delComment(comment.commentId);
    }).then(() => {
      proxy.$modal.msgSuccess("删除成功");
      loadComments(item);
    }).catch(() => {});
}

// 辅助函数：获取顶级评论
function getTopLevelComments(item) {
  if (!item.comments) return [];
  return item.comments.filter(c => !c.parentId || c.parentId === 0);
}

// 辅助函数：获取回复列表
function getReplies(item, parentId) {
  if (!item.comments) return [];
  return item.comments
    .filter(c => c.parentId === parentId)
    .sort((a, b) => new Date(a.createTime) - new Date(b.createTime));
}

// 辅助函数：获取回复数量
function getReplyCount(item, parentId) {
  if (!item.comments) return 0;
  return item.comments.filter(c => c.parentId === parentId).length;
}

// 切换回复展开/收起
function toggleReplies(item, commentId) {
  if (!item.expandedComments) item.expandedComments = {};
  item.expandedComments[commentId] = !item.expandedComments[commentId];
}

// 点击回复按钮
function handleReply(item, comment) {
    item.replyingTo = comment.commentId;
    item.replyContent = ''; 
}

// 取消回复
function cancelReply(item) {
    item.replyingTo = null;
    item.replyContent = '';
}

// 提交内联回复
function submitInlineReply(item, parentComment) {
    if (!item.replyContent || !item.replyContent.trim()) {
        proxy.$modal.msgWarning("请输入回复内容");
        return;
    }
    
    let parentId = parentComment.commentId;
    // 如果回复的是一个回复（parent_id != 0），则新的回复parent_id应该设为顶层评论的ID
    if (parentComment.parentId && parentComment.parentId !== 0) {
        parentId = parentComment.parentId;
    }
    
    const data = {
        demandId: item.demandId,
        content: item.replyContent.trim(),
        parentId: parentId
    };
    
    addComment(data).then(res => {
        proxy.$modal.msgSuccess("回复成功");
        item.replyContent = "";
        item.replyingTo = null;
        loadComments(item); 
        // 自动展开
        if (!item.expandedComments) item.expandedComments = {};
        item.expandedComments[parentId] = true;
    })
}

/** 编辑求购 */
function handleEdit(item) {
    publishDialog.form = { ...item }
    publishDialog.visible = true
}

/** 删除求购 */
function handleDelete(item) {
    proxy.$modal.confirm('是否确认删除该求购信息？').then(function() {
        return delDemand(item.demandId);
    }).then(() => {
        proxy.$modal.msgSuccess("删除成功");
        getList();
    }).catch(() => {});
}

/** 标记完成 */
function handleFinish(item) {
    proxy.$modal.confirm('确定已买到心仪物品并标记该求购为完成吗？').then(function() {
        return updateDemand({ demandId: item.demandId, status: '1' });
    }).then(() => {
        proxy.$modal.msgSuccess("更新成功");
        getList();
    }).catch(() => {});
}

/** 私信联系发帖人 */
function handleContact(item) {
    if (!item.userId) {
        proxy.$modal.msgWarning("用户信息不完整");
        return;
    }
    router.push({
        path: '/user/profile',
        query: {
            activeTab: 'myMessage',
            chatUserId: item.userId,
            chatUserName: item.nickName || '求购者',
            chatUserAvatar: item.avatar
        }
    });
}

onMounted(() => {
  getList()
  
  // 如果是通过发布求购路由进入，自动打开发布弹窗
  if (route.meta.showPublishDialog || route.path.includes('publish')) {
    handlePublish()
  }
})
</script>

<style scoped lang="scss">
.demand-hall-container {
  background: #f5f7fa;
  min-height: calc(100vh - 64px);
}

.mall-banner {
  background: linear-gradient(135deg, #1ca7ec 0%, #1f2f98 100%);
  padding: 60px 40px;
  margin: -20px -20px 25px -20px;
  color: #fff;
  text-align: center;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -20%;
    width: 500px;
    height: 500px;
    background: rgba(255,255,255,0.08);
    border-radius: 50%;
    animation: pulse 8s ease-in-out infinite;
  }

  &::after {
    content: '';
    position: absolute;
    bottom: -30%;
    left: -10%;
    width: 300px;
    height: 300px;
    background: rgba(255,255,255,0.05);
    border-radius: 50%;
    animation: pulse 10s ease-in-out infinite reverse;
  }

  @keyframes pulse {
    0%, 100% { transform: scale(1); opacity: 0.5; }
    50% { transform: scale(1.1); opacity: 0.8; }
  }

  .banner-content {
    position: relative;
    z-index: 1;

    h1 {
      font-size: 36px;
      margin-bottom: 12px;
      font-weight: bold;
      text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
    }
    p {
      font-size: 18px;
      opacity: 0.95;
      margin-bottom: 20px;
    }
    .btn-publish {
      font-size: 15px;
      padding: 12px 30px;
      font-weight: 500;
      box-shadow: 0 4px 15px rgba(0,0,0,0.2);
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 20px rgba(0,0,0,0.3);
      }
    }
  }
}

.search-card {
  border-radius: 12px;
  margin-bottom: 20px;
  border: none;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.demand-card {
    margin-bottom: 16px;
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 12px rgba(0,0,0,0.08);
    transition: all 0.3s;

    &:hover {
        box-shadow: 0 8px 24px rgba(0,0,0,0.12);
        transform: translateY(-2px);
    }

    :deep(.el-card__body) {
        padding: 20px;
    }
    
    .demand-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 12px;

        .demand-title {
            font-size: 18px;
            font-weight: 600;
            color: #303133;
            flex: 1;
            line-height: 1.4;
        }
    }
    
    .demand-body {
        margin-bottom: 15px;

        .demand-desc {
            color: #606266;
            margin-bottom: 15px;
            font-size: 14px;
            line-height: 1.6;
            overflow: hidden;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
        }

        .demand-meta {
            display: flex;
            flex-wrap: wrap;
            gap: 20px;
            color: #909399;
            font-size: 13px;

            span {
                display: flex;
                align-items: center;
                gap: 6px;

                &:first-child {
                    color: #f56c6c;
                    font-weight: 600;
                    font-size: 16px;
                }
            }
        }

        .demand-contact {
            margin-top: 12px;
            padding: 10px 15px;
            background: linear-gradient(135deg, #fff7e6 0%, #fff3cd 100%);
            border-radius: 8px;
            font-weight: 500;
            color: #e6a23c;
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 14px;

            &.flex-between {
                justify-content: space-between;
            }
        }
    }
    
    .demand-footer {
        border-top: 1px solid #f0f2f5;
        padding-top: 12px;
        display: flex;
        justify-content: flex-end;
        gap: 15px;
    }
    
    .comment-section {
        background: #f9fafc;
        margin-top: 15px;
        padding: 15px;
        border-radius: 4px;
        
        .comment-list {
            margin-bottom: 15px;
            max-height: 300px;
            overflow-y: auto;
            
            .no-comment {
                text-align: center;
                color: #909399;
                font-size: 12px;
                padding: 10px;
            }
            
            .comment-item {
                margin-bottom: 10px;
                padding-bottom: 10px;
                border-bottom: 1px solid #ebeef5;
                
                &:last-child {
                    border-bottom: none;
                }
                
                .comment-user {
                    display: flex;
                    align-items: center;
                    margin-bottom: 5px;
                    
                    .user-avatar {
                        width: 24px;
                        height: 24px;
                        border-radius: 50%;
                        margin-right: 8px;
                    }
                    .user-name {
                        font-size: 13px;
                        color: #303133;
                        font-weight: 500;
                    }
                    .comment-time {
                        margin-left: auto;
                        font-size: 12px;
                        color: #909399;
                    }
                }
                .comment-content {
                    font-size: 13px;
                    color: #606266;
                    padding-left: 32px;
                }

            
            /* 新增样式 */
            .comment-actions {
                margin-top: 5px;
                display: flex;
                gap: 10px;
                padding-left: 32px;
            }

            .inline-reply-box {
                margin-top: 10px;
                display: flex;
                align-items: center;
                padding-left: 32px;
            }

            .reply-section {
                margin-top: 10px;
                margin-left: 32px;
                background-color: rgba(245, 247, 250, 0.5);
                padding: 10px;
                border-radius: 4px; border-left: 2px solid #e4e7ed;
                
                .reply-list {
                    margin-top: 10px;
                }

                .reply-item {
                    margin-bottom: 10px;
                    padding-bottom: 10px;
                    border-bottom: 1px dashed #ebeef5;
                    
                    &:last-child {
                        border-bottom: none;
                        margin-bottom: 0;
                        padding-bottom: 0;
                    }

                    .reply-header {
                        display: flex;
                        justify-content: space-between;
                        font-size: 12px;
                        color: #606266;
                        margin-bottom: 5px;
                        
                        .user-name {
                            font-weight: bold;
                             color: #409EFF;
                        }
                    }
                    
                    .reply-content {
                        font-size: 13px;
                        color: #303133;
                        margin-bottom: 5px;
                    }
                    
                    .reply-actions {
                        display: flex;
                        gap: 10px;
                        font-size: 12px;
                    }
                }
            }
        }
    }
}
}
</style>
