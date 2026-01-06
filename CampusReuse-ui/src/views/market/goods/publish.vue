<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>发布商品</span>
        </div>
      </template>

      <el-form ref="goodsFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="商品标题" prop="goodsTitle">
          <el-input v-model="form.goodsTitle" placeholder="请输入商品标题" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="商品分类" prop="categoryId">
          <el-tree-select
            v-model="form.categoryId"
            :data="categoryTree"
            :props="{ value: 'categoryId', label: 'categoryName', children: 'children' }"
            placeholder="请选择分类"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="商品价格" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :precision="2"
            :step="0.01"
            placeholder="请输入商品价格"
            style="width: 200px"
          />
          <span style="margin-left: 10px">元</span>
        </el-form-item>

        <el-form-item label="原价（可选）">
          <el-input-number
            v-model="form.originalPrice"
            :min="0"
            :precision="2"
            :step="0.01"
            placeholder="请输入原价"
            style="width: 200px"
          />
          <span style="margin-left: 10px">元</span>
        </el-form-item>

        <el-form-item label="商品图片" prop="images">
          <image-upload v-model="form.images" :limit="9" />
        </el-form-item>

        <el-form-item label="商品描述" prop="goodsDesc">
          <el-input
            v-model="form.goodsDesc"
            type="textarea"
            :rows="6"
            placeholder="请详细描述商品信息（成色、使用情况、购买时间等）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="交易地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入交易地点（如：学校门口、宿舍楼下等）" />
        </el-form-item>

        <el-form-item label="联系方式" prop="contactWay">
          <el-input v-model="form.contactWay" placeholder="请输入联系方式（手机号、QQ、微信等）" />
        </el-form-item>

        <el-form-item label="是否新品">
          <el-radio-group v-model="form.isNew">
            <el-radio label="1">是</el-radio>
            <el-radio label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">提交发布</el-button>
          <el-button @click="resetForm">重置</el-button>
          <el-button @click="saveDraft" :loading="submitting">保存草稿</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="GoodsPublish">
import { addGoods, updateGoods } from "@/api/market/goods"
import { getCategoryTree } from "@/api/market/category"

const { proxy } = getCurrentInstance()
const router = useRouter()

const submitting = ref(false)
const categoryTree = ref([])

const data = reactive({
  form: {
    goodsTitle: null,
    categoryId: null,
    price: null,
    originalPrice: null,
    images: null,
    goodsDesc: null,
    location: null,
    contactWay: null,
    isNew: '1'
  },
  rules: {
    goodsTitle: [
      { required: true, message: "商品标题不能为空", trigger: "blur" }
    ],
    categoryId: [
      { required: true, message: "请选择商品分类", trigger: "change" }
    ],
    price: [
      { required: true, message: "商品价格不能为空", trigger: "blur" },
      { type: 'number', min: 0, message: "价格必须大于0", trigger: "blur" }
    ],
    goodsDesc: [
      { required: true, message: "商品描述不能为空", trigger: "blur" }
    ],
    location: [
      { required: true, message: "交易地点不能为空", trigger: "blur" }
    ],
    contactWay: [
      { required: true, message: "联系方式不能为空", trigger: "blur" }
    ]
  }
})

const { form, rules } = toRefs(data)

/** 查询分类树 */
function getCategoryData() {
  getCategoryTree().then(response => {
    categoryTree.value = response.data || []
  })
}

/** 提交表单 */
function submitForm() {
  proxy.$refs["goodsFormRef"].validate(valid => {
    if (valid) {
      submitting.value = true
      // 处理图片（如果是数组，转换为逗号分隔的字符串）
      const submitData = {
        ...form.value,
        images: Array.isArray(form.value.images) ? form.value.images.join(',') : form.value.images
      }
      
      addGoods(submitData).then(() => {
        proxy.$modal.msgSuccess("商品发布成功，等待审核")
        submitting.value = false
        router.push('/market/goods/list')
      }).catch(() => {
        submitting.value = false
      })
    }
  })
}

/** 重置表单 */
function resetForm() {
  proxy.resetForm("goodsFormRef")
  form.value = {
    goodsTitle: null,
    categoryId: null,
    price: null,
    originalPrice: null,
    images: null,
    goodsDesc: null,
    location: null,
    contactWay: null,
    isNew: '1'
  }
}

/** 保存草稿 */
function saveDraft() {
  proxy.$modal.msgInfo("草稿功能开发中")
}

onMounted(() => {
  getCategoryData()
})
</script>

<style scoped lang="scss">
.card-header {
  font-size: 18px;
  font-weight: bold;
}
</style>


