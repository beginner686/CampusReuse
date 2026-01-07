<template>
  <div class="demand-hall-container">
     <!-- 顶部横幅 -->
    <div class="mall-banner">
      <div class="banner-content">
        <h1>校园求购大厅</h1>
        <p>发布你的需求，让闲置找到新主人</p>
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
      <el-col :span="24" v-for="item in demandList" :key="item.demandId" style="margin-bottom: 15px">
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
                <div v-else class="comment-item" v-for="comment in item.comments" :key="comment.commentId">
                    <div class="comment-user">
                        <img :src="comment.userAvatar || defMsgAvatar" class="user-avatar">
                        <span class="user-name">{{ comment.userNickName }}</span>
                        <span class="comment-time">{{ parseTime(comment.createTime) }}</span>
                    </div>
                    <div class="comment-content">{{ comment.content }}</div>
                </div>
             </div>
             <div class="comment-input">
                <el-input v-model="item.newComment" placeholder="我有闲置，联系我..." class="input-with-select">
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
  </div>
</template>

<script setup name="DemandList">
import { listDemand } from "@/api/market/demand"
import { listComment, addComment } from "@/api/market/comment" // Need request for specific demand comments via generic list or new API?
// Actually I added /market/comment/demand/{demandId} in Controller. I should use that.
import request from '@/utils/request'
import defAvatar from "@/assets/images/profile.jpg" // Using default profile image if needed

const loading = ref(true)
const demandList = ref([])
const total = ref(0)
const defMsgAvatar = defAvatar

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    title: null,
    status: '0' // Only show active demands by default? Or all? Let's show all but highlight status. Actually user usually wants active.
  }
})

const { queryParams } = toRefs(data)

function getList() {
  loading.value = true
  listDemand(queryParams.value).then(response => {
    demandList.value = response.rows
    total.value = response.total
    loading.value = false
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
    // Use the new API
    request({
        url: '/market/comment/demand/' + item.demandId,
        method: 'get'
    }).then(res => {
        item.comments = res.data;
        item.loadingComments = false;
    })
}

function submitComment(item) {
    if (!item.newComment) {
        ElMessage.warning("请输入评论内容");
        return;
    }
    const data = {
        demandId: item.demandId,
        content: item.newComment,
        parentId: 0
    };
    addComment(data).then(res => {
        ElMessage.success("评论成功");
        item.newComment = "";
        loadComments(item);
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
            }
        }
    }
}
</style>
