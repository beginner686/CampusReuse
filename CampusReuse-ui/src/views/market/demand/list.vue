<template>
  <div class="demand-hall-container">
    <!-- 顶部横幅 -->
    <div class="mall-banner">
      <div class="banner-content">
        <h1>校园求购大厅</h1>
        <p>发布你的心愿，让同学帮你实现 ~</p>
        <el-button type="warning" round icon="Plus" class="btn-publish" @click="handlePublish">发布求购</el-button>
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
            <div class="demand-contact" v-if="isValid(item.status)">
               <el-icon><Phone /></el-icon> 联系方式: {{ item.contactWay }}
            </div>
          </div>
          <div class="demand-footer">
             <el-button type="primary" link icon="ChatDotRound" @click="handleComment(item)">我以此评论回应</el-button>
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
                        <img :src="comment.userAvatar || defMsgAvatar" class="user-avatar">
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
          <el-button type="primary" @click="submitPublish">发 布</el-button>
          <el-button @click="publishDialog.visible = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DemandList">
import { listDemand, addDemand } from "@/api/market/demand"
import { listComment, addComment, delComment } from "@/api/market/comment"
import request from '@/utils/request'
import defAvatar from "@/assets/images/profile.jpg"
import useUserStore from '@/store/modules/user'
import { ArrowRight, ArrowDown } from '@element-plus/icons-vue'

const { proxy } = getCurrentInstance()
const loading = ref(true)
const demandList = ref([])
const total = ref(0)
const defMsgAvatar = defAvatar
const userStore = useUserStore()
const route = useRoute()
const publishFormRef = ref(null)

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

function getList() {
  loading.value = true
  listDemand(queryParams.value).then(response => {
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
      addDemand(publishDialog.form).then(res => {
        proxy.$modal.msgSuccess("发布成功")
        publishDialog.visible = false
        getList() // 刷新列表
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

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.demand-hall-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.mall-banner {
  background: linear-gradient(135deg, #1ca7ec 0%, #1f2f98 100%);
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 20px;
  color: #fff;
  text-align: center;

  .banner-content {
    h1 {
      font-size: 28px;
      margin-bottom: 10px;
      font-weight: bold;
    }
    p {
      font-size: 14px;
      opacity: 0.9;
      margin-bottom: 15px;
    }
    .btn-publish {
      font-size: 14px;
    }
  }
}

.demand-card {
    margin-bottom: 15px;
    
    .demand-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
        .demand-title {
            font-size: 18px;
            font-weight: bold;
            color: #303133;
        }
    }
    
    .demand-body {
        margin-bottom: 15px;
        .demand-desc {
            color: #606266;
            margin-bottom: 10px;
            font-size: 14px;
            line-height: 1.5;
        }
        .demand-meta {
            display: flex;
            gap: 20px;
            color: #909399;
            font-size: 12px;
            span {
                display: flex;
                align-items: center;
                gap: 5px;
            }
        }
         .demand-contact {
            margin-top: 10px;
            font-weight: bold;
            color: #e6a23c;
            display: flex;
            align-items: center;
            gap: 5px;
            font-size: 14px;
        }
    }
    
    .demand-footer {
        border-top: 1px solid #ebeef5;
        padding-top: 10px;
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
