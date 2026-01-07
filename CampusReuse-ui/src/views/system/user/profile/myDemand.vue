<template>
  <div class="my-demand-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
        >发布求购</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="demandList" border>
      <el-table-column label="求购标题" align="center" prop="title" show-overflow-tooltip />
      <el-table-column label="期望价格" align="center" prop="budget">
        <template #default="scope">
          <span>{{ scope.row.budget }} 元</span>
        </template>
      </el-table-column>
      <el-table-column label="联系方式" align="center" prop="contactWay" />
      <el-table-column label="状态" align="center" prop="status">
        <template #default="scope">
          <el-tag v-if="scope.row.status === '0'" type="success">发布中</el-tag>
          <el-tag v-else-if="scope.row.status === '1'" type="info">已完成</el-tag>
          <el-tag v-else type="danger">已下架</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" align="center" prop="createTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(scope.row)"
            v-if="scope.row.status === '0'"
          >修改</el-button>
          <el-button
            link
            type="success"
            icon="Check"
            @click="handleFinish(scope.row)"
             v-if="scope.row.status === '0'"
          >完成</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(scope.row)"
          >删除</el-button>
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

    <!-- 添加或修改求购对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="demandRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="求购标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入求购标题" maxlength="50" />
        </el-form-item>
        <el-form-item label="期望价格" prop="budget">
          <el-input-number v-model="form.budget" :min="0" :precision="2" :step="1" style="width: 200px" />
        </el-form-item>
         <el-form-item label="联系方式" prop="contactWay">
          <el-input v-model="form.contactWay" placeholder="请输入联系方式" maxlength="50" />
        </el-form-item>
        <el-form-item label="详细描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入详细描述" maxlength="500" show-word-limit />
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
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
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

getList();
</script>
