<template>
  <div class="my-demand-container">
    <!-- 社交卡片流 -->
    <div v-loading="loading" class="card-flow">
      <div v-for="item in demandList" :key="item.demandId" class="demand-card">
        <!-- 卡片头部：状态与时间 -->
        <div class="card-header">
           <div class="time-info">{{ parseTime(item.createTime, '{m}月{d}日 {h}:{i}') }} 发布</div>
           <div class="status-badge" :class="getStatusClass(item.status)">
              {{ item.status === '0' ? '正在求购' : (item.status === '1' ? '已完成' : '已下架') }}
           </div>
        </div>

        <!-- 卡片中部：内容 -->
        <div class="card-content">
           <div class="demand-title">{{ item.title }}</div>
           <div class="demand-desc">{{ item.description || '暂无详细描述...' }}</div>
           <div class="demand-budget">
              <span class="label">期望价格</span>
              <span class="price">¥ {{ item.budget }}</span>
           </div>
           <div class="contact-info">
              <i class="el-icon-phone-outline"></i> 联系方式：{{ item.contactWay }}
           </div>
        </div>

        <!-- 卡片底部：操作 -->
        <div class="card-footer">
           <div class="view-stats">
              <!-- 这里可以后续加浏览量等数据 -->
              <span><i class="el-icon-view"></i> 0</span>
           </div>
           <div class="action-group">
              <el-button 
                v-if="item.status === '0'"
                round size="small" 
                icon="Edit"
                class="btn-action"
                @click="handleUpdate(item)"
              >修改</el-button>
              <el-button 
                v-if="item.status === '0'" 
                round size="small" 
                type="success"
                icon="Check" 
                class="btn-action success" 
                @click="handleFinish(item)"
              >标记完成</el-button>
              <el-button 
                round size="small" 
                type="text" 
                class="btn-text" 
                icon="Delete"
                @click="handleDelete(item)"
              >删除</el-button>
           </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && demandList.length === 0" description="还没有发布过求购哦 ~" />

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改求购对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body custom-class="campus-dialog">
      <el-form ref="demandRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="求购标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：求购一本二手数分教材" maxlength="50" />
        </el-form-item>
        <el-form-item label="期望价格" prop="budget">
          <el-input-number v-model="form.budget" :min="0" :precision="2" :step="1" style="width: 200px" />
        </el-form-item>
         <el-form-item label="联系方式" prop="contactWay">
          <el-input v-model="form.contactWay" placeholder="QQ / 微信 / 手机号" maxlength="50" />
        </el-form-item>
        <el-form-item label="详细描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="描述越详细，越容易买到心仪的物品哦~" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="form.demandId">
           <el-radio-group v-model="form.status">
            <el-radio value="0">发布中</el-radio>
            <el-radio value="1">已完成</el-radio>
            <el-radio value="2">已下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm" round>确 定</el-button>
          <el-button @click="cancel" round>取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MyDemand">
import { listMyDemand, getDemand, addDemand, updateDemand, delDemand } from "@/api/market/demand";

const { proxy } = getCurrentInstance();

const demandList = ref([]);
const open = ref(false);
const loading = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    title: null,
    status: null
  },
  rules: {
    title: [
      { required: true, message: "求购标题不能为空", trigger: "blur" }
    ],
    description: [
      { required: true, message: "详细描述不能为空", trigger: "blur" }
    ],
    contactWay: [
      { required: true, message: "联系方式不能为空", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询我的求购列表 */
function getList() {
  loading.value = true;
  listMyDemand(queryParams.value).then(response => {
    demandList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

/** 取消按钮 */
function cancel() {
  open.value = false;
  reset();
}

/** 表单重置 */
function reset() {
  form.value = {
    demandId: null,
    title: null,
    budget: null,
    description: null,
    contactWay: null,
    status: "0"
  };
  proxy.resetForm("demandRef");
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "发布求购";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const demandId = row.demandId || ids.value;
  getDemand(demandId).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改求购";
  });
}

/** 完成按钮操作 */
function handleFinish(row) {
    const data = { demandId: row.demandId, status: '1' };
    proxy.$modal.confirm('确认将该求购标记为已完成吗？').then(function() {
        return updateDemand(data);
    }).then(() => {
        getList();
        proxy.$modal.msgSuccess("操作成功");
    }).catch(() => {});
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["demandRef"].validate(valid => {
    if (valid) {
      if (form.value.demandId != null) {
        updateDemand(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addDemand(form.value).then(response => {
          proxy.$modal.msgSuccess("发布成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const demandIds = row.demandId;
  proxy.$modal.confirm('是否确认删除该求购信息？').then(function() {
    return delDemand(demandIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 获取状态样式 */
function getStatusClass(status) {
  if (status === '0') return 'status-active'
  if (status === '1') return 'status-finished'
  return 'status-closed'
}

getList();
</script>

<style scoped lang="scss">
.my-demand-container {
  padding: 10px 0;
  
  .operation-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding: 0 10px;
    
    .btn-publish {
      padding: 10px 25px;
      font-weight: bold;
      background: linear-gradient(90deg, #409EFF, #66b1ff);
      border: none;
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
      &:hover { transform: translateY(-1px); }
    }
    
    .bar-tip {
      font-size: 13px;
      color: #909399;
      font-style: italic;
    }
  }

  /* 卡片流 */
  .card-flow {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  /* 单个求购卡片 */
  .demand-card {
    background: #fff;
    border-radius: 16px;
    padding: 25px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
    transition: all 0.3s;
    border: 1px solid #f5f7fa;
    position: relative;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      top: 0; left: 0; width: 4px; height: 100%;
      background: #409EFF; /* 左侧装饰条 */
      opacity: 0.5;
    }

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(0, 0, 0, 0.06);
    }

    /* 头部 */
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;
      padding-bottom: 15px;
      border-bottom: 1px dashed #f0f2f5;
      
      .time-info {
        font-size: 12px;
        color: #909399;
      }
      
      .status-badge {
        padding: 4px 12px;
        border-radius: 12px;
        font-size: 12px;
        font-weight: 500;
        
        &.status-active { background: #ecf5ff; color: #409EFF; }
        &.status-finished { background: #f0f9eb; color: #67c23a; }
        &.status-closed { background: #fef0f0; color: #f56c6c; text-decoration: line-through; opacity: 0.7; }
      }
    }

    /* 中部 */
    .card-content {
      margin-bottom: 20px;
      
      .demand-title {
        font-size: 18px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 10px;
      }
      
      .demand-desc {
        font-size: 14px;
        color: #606266;
        line-height: 1.6;
        margin-bottom: 15px;
        background: #fafafa;
        padding: 10px;
        border-radius: 8px;
      }
      
      .demand-budget {
        display: flex;
        align-items: baseline;
        gap: 10px;
        margin-bottom: 10px;
        
        .label { font-size: 13px; color: #909399; }
        .price { font-size: 20px; font-weight: bold; color: #ff9900; }
      }
      
      .contact-info {
        font-size: 13px;
        color: #409EFF;
        background: #ecf5ff;
        display: inline-block;
        padding: 4px 10px;
        border-radius: 4px;
      }
    }

    /* 底部 */
    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .view-stats {
        font-size: 12px;
        color: #c0c4cc;
      }
      
      .action-group {
        display: flex;
        gap: 12px;
        
        .btn-action {
          /* background: #f4f4f5; border: none; color: #606266; */
          /* &:hover { background: #e9e9eb; } */
          /* &.success { color: #67c23a; background: #f0f9eb; &:hover { background: #e1f3d8; } } */
        }
        
        .btn-text {
          color: #909399;
          &:hover { color: #f56c6c; }
        }
      }
    }
  }
}
</style>
