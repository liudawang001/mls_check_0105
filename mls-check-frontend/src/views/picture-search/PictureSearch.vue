<template>
  <div class="picture-search-page">
    <div class="picture-search-container">
      <div class="search-controls">
        <div class="control-buttons">
          <el-button type="primary" @click="openImageSearchDialog">以图搜图</el-button>
          <el-button @click="openParameterDialog">参数调整</el-button>

          <div class="search-input-group">
            <el-input
              v-model="productId"
              placeholder="输入商品编号"
              @keyup.enter.native="handleSearch"
            />
            <el-button type="success" @click="handleSearch" :loading="loading">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </div>
        </div>
      </div>

      <div class="main-content">
        <div class="category-sidebar">
          <div class="category-title">图片类别</div>
          <div class="category-list">
            <div class="category-item"
                 :class="{ active: currentCategory === '' }"
                 @click="selectCategory('')">
              <span class="category-name">全部</span>
              <span class="category-count">{{ totalCount }}</span>
            </div>
            <div v-for="cat in categories" :key="cat.name"
                 :class="['category-item', { active: currentCategory === cat.name }]"
                 @click="selectCategory(cat.name)">
              <span class="category-name">{{ cat.name }}</span>
              <span class="category-count">{{ cat.count }}</span>
            </div>
          </div>
        </div>

        <div class="picture-display-area">
          <div v-if="searchMode" class="search-info">
            {{ searchDescription }}
            <span class="result-count">找到 {{ pictures.length }} 张图片</span>
          </div>

          <div class="picture-grid" v-loading="loading">
            <div class="picture-item" v-for="p in displayPictures" :key="p.id">
              <div class="picture-wrapper">
                <img :src="p.imageUrl" :alt="p.filename" class="picture-image" />
                <div class="picture-overlay">
                  <div class="picture-filename">{{ p.filename }}</div>
                  <el-button size="mini" @click="toggleSelection(p.id)">{{ p.selected ? '已选' : '+' }}</el-button>
                </div>
              </div>
            </div>
          </div>

          <div v-if="totalCount > 0" class="pagination-wrapper">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="totalCount"
              @current-change="changePage" />
          </div>
        </div>
      </div>

      <!-- 以图搜图弹窗 -->
      <el-dialog title="以图搜图" :visible.sync="imageDialogVisible" width="680px">
        <div class="upload-area">
          <el-upload
            drag
            action=""
            :auto-upload="false"
            :on-change="onFileChange"
            :limit="1"
            :show-file-list="false"
            accept="image/*"
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">将图片拖拽到此处或者点击上传</div>
          </el-upload>
        </div>
        <template #footer>
          <el-button @click="imageDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmImageSearch">开始搜索</el-button>
        </template>
      </el-dialog>

      <!-- 参数弹窗 -->
      <el-dialog title="参数查询" :visible.sync="parameterDialogVisible" width="720px">
        <el-form :model="parameters" label-width="110px">
          <el-form-item label="商品编号">
            <el-input v-model="parameters.field01" />
          </el-form-item>
          <el-form-item label="客户名">
            <el-input v-model="parameters.field05" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="parameterDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmParameterSearch">确定</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { pictureSearchApi } from '@/api/pictureSearch'

const loading = ref(false)
const pictures = ref([])
const categories = ref([])
const currentCategory = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const totalCount = ref(0)
const productId = ref('')
const searchMode = ref(false)
const searchDescription = ref('')

const imageDialogVisible = ref(false)
const parameterDialogVisible = ref(false)
const selectedFile = ref(null)

const parameters = ref({
  field01: '',
  field05: ''
})

const displayPictures = computed(() => pictures.value)

const loadCategories = async () => {
  try {
    const res = await pictureSearchApi.getCategories()
    if (res && res.data) categories.value = res.data
  } catch (e) {
    // ignore, fallback to empty
  }
}

const handleSearch = async () => {
  loading.value = true
  try {
    const data = {
      searchType: determineSearchType(),
      productId: productId.value,
      parameters: parameters.value,
      referenceImage: selectedFile.value,
      page: currentPage.value,
      size: pageSize.value
    }
    const res = await pictureSearchApi.search(data)
    if (res && res.data) {
      pictures.value = res.data.pictures || []
      totalCount.value = res.data.pageInfo ? res.data.pageInfo.total : (pictures.value.length || 0)
      searchMode.value = true
      searchDescription.value = res.data.metadata ? res.data.metadata.description : '搜索结果'
    } else {
      pictures.value = []
      totalCount.value = 0
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

const determineSearchType = () => {
  if (productId.value && productId.value.trim()) return 'product'
  if (selectedFile.value && parameters.value && Object.values(parameters.value).some(v => v)) return 'combined'
  if (selectedFile.value) return 'image'
  if (parameters.value && Object.values(parameters.value).some(v => v)) return 'parameter'
  return 'all'
}

const handleReset = () => {
  productId.value = ''
  parameters.value = { field01: '', field05: '' }
  selectedFile.value = null
  pictures.value = []
  totalCount.value = 0
  searchMode.value = false
  currentPage.value = 1
}

const selectCategory = (name) => {
  currentCategory.value = name
  currentPage.value = 1
  // optionally trigger loadPictures with category filter
}

const changePage = (page) => {
  currentPage.value = page
  handleSearch()
}

const toggleSelection = (id) => {
  const p = pictures.value.find(x => x.id === id)
  if (p) p.selected = !p.selected
}

const onFileChange = (file) => {
  // el-upload passes file object; convert to File if needed
  selectedFile.value = file.raw ? file.raw : file
}

const confirmImageSearch = () => {
  imageDialogVisible.value = false
  handleSearch()
}

const confirmParameterSearch = () => {
  parameterDialogVisible.value = false
  handleSearch()
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
/* reuse simplified styles from demo for consistent look */
.picture-search-page { padding: 16px; }
.picture-search-container { background: #fff; border-radius: 8px; overflow: hidden; }
.search-controls { padding: 12px 16px; display:flex; justify-content:space-between; align-items:center; border-bottom:1px solid #f0f0f0; }
.control-buttons { display:flex; gap:12px; align-items:center; }
.search-input-group { display:flex; gap:8px; align-items:center; }
.main-content { display:flex; min-height: 420px; }
.category-sidebar { width:220px; border-right:1px solid #f0f0f0; padding:12px; }
.picture-display-area { flex:1; padding:16px; }
.picture-grid { display:grid; grid-template-columns: repeat(auto-fill, minmax(200px,1fr)); gap:16px; }
.picture-item { background:#fff; border-radius:8px; overflow:hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.04); }
.picture-image { width:100%; height:140px; object-fit:cover; display:block; }
.picture-overlay { padding:8px; display:flex; justify-content:space-between; align-items:center; }
.pagination-wrapper { padding:12px 16px; border-top:1px solid #f0f0f0; display:flex; justify-content:center; }
</style>



