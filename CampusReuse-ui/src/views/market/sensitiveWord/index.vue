<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="敏感词" prop="word">
        <el-input
          v-model="queryParams.word"
          placeholder="请输入敏感词"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="类型" prop="wordType">
        <el-select v-model="queryParams.wordType" placeholder="请选择类型" clearable>
          <el-option label="普通" value="common" />
          <el-option label="涉黄" value="porn" />
          <el-option label="政治" value="politics" />
          <el-option label="辱骂" value="abuse" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="isEnabled">
        <el-select v-model="queryParams.isEnabled" placeholder="请选择状态" clearable>
          <el-option label="启用" value="0" />
          <el-option label="停用" value="1" />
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
          v-hasPermi="['market:sensitiveWord:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['market:sensitiveWord:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Refresh"
          @click="handleRefreshCache"
          v-hasPermi="['market:sensitiveWord:edit']"
        >刷新缓存</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="wordList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="敏感词" align="center" prop="word" min-width="120" />
      <el-table-column label="类型" align="center" prop="wordType" width="100">
        <template #default="scope">
          <el-tag :type="getTypeTagColor(scope.row.wordType)">{{ getTypeName(scope.row.wordType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="替换字符" align="center" prop="replaceChar" width="100" />
      <el-table-column label="状态" align="center" prop="isEnabled" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.isEnabled === '0' ? 'success' : 'danger'">
            {{ scope.row.isEnabled === '0' ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true" min-width="150" />
      <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['market:sensitiveWord:edit']">修改</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['market:sensitiveWord:remove']">删除</el-button>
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

    <!-- 添加或修改敏感词对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="敏感词" prop="word">
          <el-input v-model="form.word" placeholder="请输入敏感词" />
        </el-form-item>
        <el-form-item label="类型" prop="wordType">
          <el-select v-model="form.wordType" placeholder="请选择类型" style="width: 100%">
            <el-option label="普通" value="common" />
            <el-option label="涉黄" value="porn" />
            <el-option label="政治" value="politics" />
            <el-option label="辱骂" value="abuse" />
          </el-select>
        </el-form-item>
        <el-form-item label="替换字符" prop="replaceChar">
          <el-input v-model="form.replaceChar" placeholder="请输入替换字符" />
        </el-form-item>
        <el-form-item label="状态" prop="isEnabled">
          <el-radio-group v-model="form.isEnabled">
            <el-radio label="0">启用</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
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

<script setup name="SensitiveWord">
import { listSensitiveWord, getSensitiveWord, addSensitiveWord, updateSensitiveWord, delSensitiveWord, refreshSensitiveWordCache } from "@/api/market/sensitiveWord"

const { proxy } = getCurrentInstance()

const wordList = ref([])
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
    word: null,
    wordType: null,
    isEnabled: null
  },
  rules: {
    word: [{ required: true, message: "敏感词不能为空", trigger: "blur" }]
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询敏感词列表 */
function getList() {
  loading.value = true
  listSensitiveWord(queryParams.value).then(response => {
    wordList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 获取类型名称 */
function getTypeName(type) {
  const typeMap = { common: '普通', porn: '涉黄', politics: '政治', abuse: '辱骂' }
  return typeMap[type] || type
}

/** 获取类型标签颜色 */
function getTypeTagColor(type) {
  const colorMap = { common: 'info', porn: 'danger', politics: 'warning', abuse: '' }
  return colorMap[type] || 'info'
}

/** 取消按钮 */
function cancel() {
  open.value = false
  reset()
}

/** 表单重置 */
function reset() {
  form.value = {
    wordId: null,
    word: null,
    wordType: 'common',
    replaceChar: '***',
    isEnabled: "0",
    remark: null
  }
  proxy.resetForm("formRef")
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
  ids.value = selection.map(item => item.wordId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "添加敏感词"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const wordId = row.wordId || ids.value
  getSensitiveWord(wordId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "修改敏感词"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["formRef"].validate(valid => {
    if (valid) {
      if (form.value.wordId != null) {
        updateSensitiveWord(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addSensitiveWord(form.value).then(response => {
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
  const wordIds = row.wordId || ids.value
  proxy.$modal.confirm('是否确认删除敏感词编号为"' + wordIds + '"的数据项？').then(function() {
    return delSensitiveWord(wordIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 刷新缓存 */
function handleRefreshCache() {
  refreshSensitiveWordCache().then(response => {
    proxy.$modal.msgSuccess("缓存刷新成功")
  })
}

getList()
</script>
