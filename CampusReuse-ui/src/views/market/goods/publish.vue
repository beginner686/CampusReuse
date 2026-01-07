<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑商品' : '发布商品' }}</span>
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

        <el-form-item label="商品状态">
          <el-switch
            v-model="form.goodsStatus"
            active-value="0"
            inactive-value="2"
            active-text="上架"
            inactive-text="下架"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">{{ isEdit ? '保存修改' : '提交发布' }}</el-button>
          <el-button @click="resetForm" v-if="!isEdit">重置</el-button>
          <el-button @click="$router.push('/user/profile?activeTab=myGoods')" v-else>返回</el-button>
          <el-button @click="saveDraft" :loading="submitting" v-if="!isEdit">保存草稿</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="GoodsPublish">
import { addGoods, updateGoods, getGoods } from "@/api/market/goods"
import { getCategoryTree } from "@/api/market/category"

const { proxy } = getCurrentInstance()
const router = useRouter()
const route = useRoute()

const submitting = ref(false)
const categoryTree = ref([])
const isEdit = ref(false)
const goodsId = ref(null)
// 图片服务器地址
const baseUrl = import.meta.env.VITE_APP_BASE_API

const data = reactive({
  form: {
    goodsId: null,
    goodsTitle: null,
    categoryId: null,
    price: null,
    originalPrice: null,
    images: null,
    goodsDesc: null,
    location: null,
    contactWay: null,
    goodsStatus: '0'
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

/** 获取完整图片URL */
function getFullImageUrl(imagePath) {
  if (!imagePath) return ''
  if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
    return imagePath
  }
  return baseUrl + imagePath
}

/** 查询分类树 */
function getCategoryData() {
  getCategoryTree().then(response => {
    categoryTree.value = response.data || []
  })
}

/** 初始化表单数据 */
function initForm() {
  goodsId.value = route.params.goodsId
  if (goodsId.value) {
    isEdit.value = true
    getGoods(goodsId.value).then(response => {
      const goods = response.data
      form.value = {
        ...goods,
        // 如果是编辑模式，确保goodsStatus有值，默认为'0'
        goodsStatus: goods.goodsStatus || '0'
      }
    })
  }
}

/** 提交表单 */
function submitForm() {
  proxy.$refs["goodsFormRef"].validate(valid => {
    if (valid) {
      submitting.value = true
      // ImageUpload组件v-model绑定的值通常是逗号分隔的字符串或数组
      // 假设ImageUpload处理好了路径问题（即value是相对路径或完整路径）
      // 如果ImageUpload组件内部处理了baseUrl的移除，那么这里直接提交即可
      // 如果form.images是数组，转换为字符串
      const submitData = {
        ...form.value,
        images: Array.isArray(form.value.images) ? form.value.images.join(',') : form.value.images
      }
      
      if (isEdit.value) {
        updateGoods(submitData).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          submitting.value = false
          router.push('/user/profile?activeTab=myGoods')
        }).catch(() => {
          submitting.value = false
        })
      } else {
        addGoods(submitData).then(() => {
          // 发布成功后跳转回我的商品列表
          proxy.$modal.msgSuccess("发布成功，等待审核")
          submitting.value = false
          router.push('/user/profile?activeTab=myGoods')
        }).catch(() => {
          submitting.value = false
        })
      }
    }
  })
}

/** 重置表单 */
function resetForm() {
  proxy.resetForm("goodsFormRef")
  form.value = {
    goodsId: null,
    goodsTitle: null,
    categoryId: null,
    price: null,
    originalPrice: null,
    images: null,
    goodsDesc: null,
    location: null,
    contactWay: null,
    goodsStatus: '0'
  }
}

/** 保存草稿 */
function saveDraft() {
  proxy.$modal.msgInfo("草稿功能开发中")
}

onMounted(() => {
  getCategoryData()
  initForm()
})
</script>

<style scoped lang="scss">
.card-header {
  font-size: 18px;
  font-weight: bold;
}
</style>


