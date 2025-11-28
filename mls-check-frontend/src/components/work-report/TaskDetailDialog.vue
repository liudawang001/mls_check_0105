<script setup>
/**
 * 任务详情弹窗组件
 * 支持查看和修改任务信息（包括图片和其他工作记录）
 * 支持删除记录
 * 优化版本：增强视觉效果和用户体验
 */
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Picture, Upload, Delete, Edit, Check, Close,
  Calendar, User, Document, View, CircleCheck,
  Warning, InfoFilled, RefreshLeft, ZoomIn
} from '@element-plus/icons-vue'
import { getWorkRecordById } from '@/api/workRecord'
import { useWorkRecordStore } from '@/stores/workRecord'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  recordId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'update'])

const workRecordStore = useWorkRecordStore()

// 加载状态
const loading = ref(false)
// 是否编辑模式
const isEditing = ref(false)
// 提交加载状态
const submitting = ref(false)

// 任务详情数据
const detail = ref(null)

// 新上传的图片
const newImageFile = ref(null)
const newImagePreviewUrl = ref('')

// 编辑表单数据
const form = reactive({
  workDate: '',         // 工作日期
  patternType: '',
  processType: '',
  difficulty: '',
  customer: '',
  orderType: '',
  remark: '',
  otherWorkContent: ''  // 其他任务内容
})

// 删除加载状态
const deleting = ref(false)

// 当前显示的图片URL（优先显示新上传的图片）
const displayImageUrl = computed(() => {
  if (newImagePreviewUrl.value) {
    return newImagePreviewUrl.value
  }
  if (detail.value?.imageUrl) {
    const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
    return baseUrl + detail.value.imageUrl
  }
  return ''
})

// 原始图片URL（用于预览列表）
const imageUrl = computed(() => {
  if (detail.value?.imageUrl) {
    const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
    return baseUrl + detail.value.imageUrl
  }
  return ''
})

// 是否已审核（已审核则不允许修改和删除）
const isApproved = computed(() => detail.value?.isApproved === 1)

// 下拉选项
const patternTypeOptions = computed(() => workRecordStore.systemParams.pattern_type)
const processTypeOptions = computed(() => workRecordStore.systemParams.process_type)
const difficultyOptions = computed(() => workRecordStore.systemParams.difficulty)
const orderTypeOptions = computed(() => workRecordStore.systemParams.order_type)

// 监听recordId变化，加载详情
watch(() => props.recordId, async (id) => {
  if (id && props.visible) {
    await loadDetail(id)
  }
})

// 监听弹窗显示
watch(() => props.visible, async (val) => {
  if (val && props.recordId) {
    await loadDetail(props.recordId)
  } else {
    isEditing.value = false
    detail.value = null
  }
})

/**
 * 加载任务详情
 */
async function loadDetail(id) {
  loading.value = true
  try {
    const res = await getWorkRecordById(id)
    detail.value = res.data
    // 初始化表单数据
    form.workDate = detail.value.workDate || ''
    form.patternType = detail.value.patternType || ''
    form.processType = detail.value.processType || ''
    form.difficulty = detail.value.difficulty ? String(detail.value.difficulty) : ''
    form.customer = detail.value.customer || ''
    form.orderType = detail.value.orderType || ''
    form.remark = detail.value.remark || ''
    form.otherWorkContent = detail.value.otherWorkContent || ''
  } catch (error) {
    console.error('加载详情失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 进入编辑模式
 */
function enableEdit() {
  isEditing.value = true
}

/**
 * 取消编辑
 */
function cancelEdit() {
  isEditing.value = false
  // 清除新上传的图片
  newImageFile.value = null
  newImagePreviewUrl.value = ''
  // 恢复表单数据
  if (detail.value) {
    form.workDate = detail.value.workDate || ''
    form.patternType = detail.value.patternType || ''
    form.processType = detail.value.processType || ''
    form.difficulty = detail.value.difficulty ? String(detail.value.difficulty) : ''
    form.customer = detail.value.customer || ''
    form.orderType = detail.value.orderType || ''
    form.remark = detail.value.remark || ''
    form.otherWorkContent = detail.value.otherWorkContent || ''
  }
}

/**
 * 处理图片选择
 */
function handleImageChange(file) {
  newImageFile.value = file.raw
  // 创建预览URL
  newImagePreviewUrl.value = URL.createObjectURL(file.raw)
  return false // 阻止自动上传
}

/**
 * 移除新上传的图片（恢复显示原图）
 */
function removeNewImage() {
  newImageFile.value = null
  newImagePreviewUrl.value = ''
}

/**
 * 保存修改
 */
async function handleSave() {
  submitting.value = true
  try {
    const formData = new FormData()

    // 工作日期（两种类型都需要）
    if (form.workDate) formData.append('workDate', form.workDate)

    // 判断是否为其他任务
    const isOtherWork = detail.value?.isOtherWork === 1

    if (isOtherWork) {
      // 其他任务：保存工作内容
      if (form.otherWorkContent) {
        formData.append('otherWorkContent', form.otherWorkContent)
      }
    } else {
      // 普通任务：保存图片和其他字段
      if (newImageFile.value) {
        formData.append('image', newImageFile.value)
      }
      if (form.patternType) formData.append('patternType', form.patternType)
      if (form.processType) formData.append('processType', form.processType)
      if (form.difficulty) formData.append('difficulty', form.difficulty)
      if (form.customer) formData.append('customer', form.customer)
      if (form.orderType) formData.append('orderType', form.orderType)
    }

    // 备注字段两种类型都可以有
    if (form.remark) formData.append('remark', form.remark)

    await workRecordStore.editRecord(props.recordId, formData)
    ElMessage.success('修改成功')
    isEditing.value = false
    // 清除新图片状态
    newImageFile.value = null
    newImagePreviewUrl.value = ''
    emit('update')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    submitting.value = false
  }
}

/**
 * 删除记录
 */
async function handleDelete() {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条记录吗？删除后无法恢复。',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )

    deleting.value = true
    await workRecordStore.removeRecord(props.recordId)
    ElMessage.success('删除成功')
    emit('update:visible', false)
    emit('update')
  } catch (error) {
    // 用户点击取消时不处理
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  } finally {
    deleting.value = false
  }
}

/**
 * 关闭弹窗
 */
function handleClose() {
  emit('update:visible', false)
}

/**
 * 根据难度值返回标签类型
 */
function getDifficultyTagType(difficulty) {
  const val = parseFloat(difficulty)
  if (val >= 3) return 'danger'
  if (val >= 2) return 'warning'
  return 'success'
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    width="720px"
    :close-on-click-modal="false"
    class="task-detail-dialog"
    @update:model-value="$emit('update:visible', $event)"
    @close="handleClose"
  >
    <!-- 自定义标题 -->
    <template #header>
      <div class="dialog-header" :class="{ 'editing-mode': isEditing }">
        <div class="header-icon">
          <el-icon v-if="!isEditing"><View /></el-icon>
          <el-icon v-else><Edit /></el-icon>
        </div>
        <div class="header-text">
          <h3>{{ isEditing ? '编辑任务' : '任务详情' }}</h3>
          <p>{{ isEditing ? '修改任务信息，保存更改' : '查看任务完整信息' }}</p>
        </div>
        <!-- 模式标签 -->
        <div class="mode-badge" v-if="isEditing">
          <el-tag type="warning" effect="dark" size="small">
            <el-icon><Edit /></el-icon>
            编辑模式
          </el-tag>
        </div>
      </div>
    </template>

    <div v-loading="loading" class="detail-content">
      <template v-if="detail">
        <!-- 图片展示区域（普通任务） -->
        <div v-if="detail.isOtherWork === 0" class="image-section">
          <!-- 编辑模式：支持更换图片 -->
          <template v-if="isEditing">
            <div class="image-edit-wrapper">
              <el-image :src="displayImageUrl" fit="contain">
                <template #error>
                  <div class="image-error">
                    <el-icon :size="64"><Picture /></el-icon>
                    <span>图片加载失败</span>
                  </div>
                </template>
              </el-image>
              <!-- 图片操作遮罩层 -->
              <div class="image-edit-mask">
                <el-upload
                  class="image-change-upload"
                  :auto-upload="false"
                  :show-file-list="false"
                  accept="image/*"
                  :on-change="handleImageChange"
                >
                  <el-button type="primary" round>
                    <el-icon><Upload /></el-icon>
                    更换图片
                  </el-button>
                </el-upload>
                <el-button
                  v-if="newImagePreviewUrl"
                  type="warning"
                  round
                  @click="removeNewImage"
                  style="margin-left: 12px;"
                >
                  <el-icon><RefreshLeft /></el-icon>
                  恢复原图
                </el-button>
              </div>
              <!-- 新图片提示 -->
              <div v-if="newImagePreviewUrl" class="new-image-tip">
                <el-tag type="success" effect="dark">
                  <el-icon><Check /></el-icon>
                  已选择新图片
                </el-tag>
              </div>
            </div>
          </template>
          <!-- 查看模式：可预览大图 -->
          <template v-else>
            <div class="image-view-wrapper">
              <el-image :src="displayImageUrl" fit="contain" :preview-src-list="[imageUrl]" lazy>
                <template #error>
                  <div class="image-error">
                    <el-icon :size="64"><Picture /></el-icon>
                    <span>图片加载失败</span>
                  </div>
                </template>
              </el-image>
              <div class="image-overlay">
                <el-icon><ZoomIn /></el-icon>
                <span>点击查看大图</span>
              </div>
            </div>
          </template>
        </div>

        <!-- 其他工作类型提示 -->
        <div v-else class="other-work-banner">
          <el-icon><Document /></el-icon>
          <span>其他工作记录</span>
        </div>

        <!-- 详细信息表单 -->
        <div class="form-container">
          <!-- 状态栏 -->
          <div class="status-bar">
            <div class="status-item">
              <el-icon><Calendar /></el-icon>
              <span class="label">工作日期</span>
              <template v-if="isEditing">
                <el-date-picker
                  v-model="form.workDate"
                  type="date"
                  size="small"
                  placeholder="选择日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  :clearable="false"
                  style="width: 140px"
                />
              </template>
              <span v-else class="value">{{ detail.workDate }}</span>
            </div>
            <div class="status-item">
              <el-icon><User /></el-icon>
              <span class="label">负责人员</span>
              <span class="value">{{ detail.employeeName }}</span>
            </div>
            <div class="status-item">
              <el-icon v-if="isApproved"><CircleCheck /></el-icon>
              <el-icon v-else><Warning /></el-icon>
              <span class="label">审核状态</span>
              <el-tag :type="isApproved ? 'success' : 'warning'" effect="plain" size="small">
                {{ isApproved ? '已审核' : '待审核' }}
              </el-tag>
            </div>
          </div>

          <!-- 图片名称（如有） -->
          <div v-if="detail.imageName && detail.isOtherWork === 0" class="info-card image-name-card">
            <div class="card-header">
              <el-icon><Picture /></el-icon>
              <span>图片信息</span>
            </div>
            <div class="card-content">
              <span class="file-name">{{ newImageFile ? newImageFile.name : detail.imageName }}</span>
              <el-tag v-if="newImageFile" type="success" effect="dark" size="small" class="new-badge">新</el-tag>
            </div>
          </div>

          <!-- 其他任务内容 -->
          <div v-if="detail.isOtherWork === 1" class="info-card other-work-card">
            <div class="card-header">
              <el-icon><Document /></el-icon>
              <span>工作内容</span>
            </div>
            <div class="card-content">
              <el-input
                v-if="isEditing"
                v-model="form.otherWorkContent"
                type="textarea"
                :rows="4"
                placeholder="请输入工作内容"
                show-word-limit
                maxlength="500"
              />
              <p v-else class="content-text">{{ detail.otherWorkContent }}</p>
            </div>
          </div>

          <!-- 普通任务详细信息 -->
          <template v-if="detail.isOtherWork === 0">
            <el-form label-width="90px" class="detail-form" :class="{ 'editing': isEditing }">
              <div class="form-section-title">
                <el-icon><InfoFilled /></el-icon>
                <span>任务详情</span>
              </div>

              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="花型类型">
                    <el-select v-if="isEditing" v-model="form.patternType" placeholder="请选择" clearable>
                      <el-option v-for="item in patternTypeOptions" :key="item.paramValue"
                        :label="item.paramLabel" :value="item.paramValue" />
                    </el-select>
                    <div v-else class="display-value">{{ detail.patternType || '-' }}</div>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="工艺">
                    <el-select v-if="isEditing" v-model="form.processType" placeholder="请选择" clearable>
                      <el-option v-for="item in processTypeOptions" :key="item.paramValue"
                        :label="item.paramLabel" :value="item.paramValue" />
                    </el-select>
                    <div v-else class="display-value">{{ detail.processType || '-' }}</div>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="难易程度">
                    <el-select v-if="isEditing" v-model="form.difficulty" placeholder="请选择" clearable>
                      <el-option v-for="item in difficultyOptions" :key="item.paramValue"
                        :label="item.paramLabel" :value="item.paramValue" />
                    </el-select>
                    <div v-else class="display-value">
                      <el-tag
                        v-if="detail.difficulty"
                        :type="getDifficultyTagType(detail.difficulty)"
                        effect="plain"
                        size="small"
                      >
                        {{ Number(detail.difficulty).toFixed(1) }}
                      </el-tag>
                      <span v-else>-</span>
                    </div>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="理单人员">
                    <el-select v-if="isEditing" v-model="form.orderType" placeholder="请选择" clearable>
                      <el-option v-for="item in orderTypeOptions" :key="item.paramValue"
                        :label="item.paramLabel" :value="item.paramValue" />
                    </el-select>
                    <div v-else class="display-value">{{ detail.orderType || '-' }}</div>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="客户名称">
                <el-input v-if="isEditing" v-model="form.customer" placeholder="请输入客户名称" clearable />
                <div v-else class="display-value">{{ detail.customer || '-' }}</div>
              </el-form-item>

              <el-form-item label="备注信息">
                <el-input
                  v-if="isEditing"
                  v-model="form.remark"
                  type="textarea"
                  :rows="2"
                  placeholder="请输入备注信息"
                  show-word-limit
                  maxlength="200"
                />
                <div v-else class="display-value remark-text">{{ detail.remark || '-' }}</div>
              </el-form-item>
            </el-form>
          </template>
        </div>
      </template>
    </div>

    <template #footer>
      <div class="dialog-footer" :class="{ 'editing': isEditing }">
        <!-- 左侧区域 -->
        <div class="footer-left">
          <template v-if="isApproved">
            <div class="approved-notice">
              <el-icon><CircleCheck /></el-icon>
              <span>已审核，不可修改删除</span>
            </div>
          </template>
          <template v-else-if="!isEditing">
            <el-button
              type="danger"
              plain
              :loading="deleting"
              @click="handleDelete"
            >
              <el-icon><Delete /></el-icon>
              删除记录
            </el-button>
          </template>
        </div>
        <!-- 右侧区域 -->
        <div class="footer-right">
          <template v-if="isEditing">
            <el-button size="large" @click="cancelEdit">
              <el-icon><Close /></el-icon>
              取消编辑
            </el-button>
            <el-button type="primary" size="large" :loading="submitting" @click="handleSave">
              <el-icon v-if="!submitting"><Check /></el-icon>
              {{ submitting ? '保存中...' : '确认保存' }}
            </el-button>
          </template>
          <template v-else>
            <el-button v-if="!isApproved" type="primary" size="large" @click="enableEdit">
              <el-icon><Edit /></el-icon>
              编辑任务
            </el-button>
            <el-button size="large" @click="handleClose">关闭</el-button>
          </template>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<style lang="scss" scoped>
// 弹窗整体样式
.task-detail-dialog {
  :deep(.el-dialog) {
    border-radius: 12px;
    overflow: hidden;
  }

  :deep(.el-dialog__header) {
    padding: 0;
    margin: 0;
  }

  :deep(.el-dialog__body) {
    padding: 0;
    max-height: 55vh;
    overflow-y: auto;
  }

  :deep(.el-dialog__footer) {
    padding: 12px 20px 16px;
    border-top: 1px solid #f0f0f0;
  }
}

// 弹窗头部样式
.dialog-header {
  display: flex;
  align-items: center;
  padding: 14px 20px;
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: white;
  position: relative;

  &.editing-mode {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  }

  .header-icon {
    width: 40px;
    height: 40px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;

    .el-icon {
      font-size: 20px;
    }
  }

  .header-text {
    flex: 1;

    h3 {
      margin: 0 0 2px 0;
      font-size: 16px;
      font-weight: 600;
    }

    p {
      margin: 0;
      font-size: 12px;
      opacity: 0.85;
    }
  }

  .mode-badge {
    .el-tag {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

// 内容区域
.detail-content {
  min-height: 150px;
}

// 图片展示区域
.image-section {
  width: 100%;
  height: 220px;
  background: linear-gradient(180deg, #f8f9fa 0%, #e9ecef 100%);
  position: relative;
  overflow: hidden;

  .el-image {
    width: 100%;
    height: 100%;
  }

  .image-error {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    color: #adb5bd;
    gap: 8px;

    span {
      font-size: 13px;
    }
  }
}

// 查看模式图片包装
.image-view-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: pointer;

  .image-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: white;
    gap: 8px;
    opacity: 0;
    transition: opacity 0.3s ease;
    pointer-events: none; // 允许点击事件穿透到下方的el-image

    .el-icon {
      font-size: 32px;
    }

    span {
      font-size: 14px;
    }
  }

  &:hover .image-overlay {
    opacity: 1;
  }
}

// 编辑模式图片包装
.image-edit-wrapper {
  position: relative;
  width: 100%;
  height: 100%;

  .el-image {
    width: 100%;
    height: 100%;
  }

  .image-edit-mask {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 16px;
    background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
    display: flex;
    justify-content: center;
    align-items: center;
  }

  .new-image-tip {
    position: absolute;
    top: 12px;
    right: 12px;

    .el-tag {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

.image-change-upload {
  display: inline-block;
}

// 其他工作横幅
.other-work-banner {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 14px;
  font-weight: 500;

  .el-icon {
    font-size: 16px;
  }
}

// 表单容器
.form-container {
  padding: 14px 20px;
}

// 状态栏
.status-bar {
  display: flex;
  gap: 16px;
  padding: 10px 14px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;

  .status-item {
    display: flex;
    align-items: center;
    gap: 6px;

    .el-icon {
      color: #667eea;
      font-size: 16px;
    }

    .label {
      font-size: 13px;
      color: #6c757d;
      font-weight: 500;
    }

    .value {
      font-size: 15px;
      font-weight: 600;
      color: #212529;
    }
  }
}

// 信息卡片
.info-card {
  background: #fff;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  margin-bottom: 10px;
  overflow: hidden;

  .card-header {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 12px;
    background: #f8f9fa;
    border-bottom: 1px solid #e9ecef;
    font-size: 14px;
    font-weight: 600;
    color: #495057;

    .el-icon {
      color: #667eea;
    }
  }

  .card-content {
    padding: 10px 12px;

    .file-name {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
    }

    .new-badge {
      margin-left: 6px;
    }

    .content-text {
      margin: 0;
      font-size: 15px;
      font-weight: 500;
      color: #303133;
      line-height: 1.5;
      white-space: pre-wrap;
    }
  }
}

// 详情表单样式
.detail-form {
  .form-section-title {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 10px;
    padding-bottom: 8px;
    border-bottom: 1px dashed #dee2e6;
    font-size: 15px;
    font-weight: 600;
    color: #495057;

    .el-icon {
      color: #667eea;
    }
  }

  &.editing {
    .el-form-item {
      margin-bottom: 12px;
    }
  }

  .el-form-item {
    margin-bottom: 10px;
  }

  :deep(.el-form-item__label) {
    font-size: 14px;
    font-weight: 600;
    color: #495057;
    line-height: 30px;
  }

  :deep(.el-select) {
    width: 100%;
  }

  :deep(.el-input__wrapper),
  :deep(.el-select__wrapper),
  :deep(.el-textarea__inner) {
    border-radius: 6px;
    transition: all 0.3s ease;
  }

  :deep(.el-input__wrapper:hover),
  :deep(.el-select__wrapper:hover),
  :deep(.el-textarea__inner:hover) {
    box-shadow: 0 0 0 1px #667eea inset;
  }

  .display-value {
    font-size: 15px;
    font-weight: 600;
    color: #212529;
    line-height: 30px;
    padding: 0 4px;

    &.remark-text {
      line-height: 1.5;
      white-space: pre-wrap;
    }
  }
}

// 底部按钮
.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;

  &.editing {
    background: linear-gradient(90deg, #fff5f5 0%, #fff 50%);
  }

  .footer-left {
    .approved-notice {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #28a745;
      font-size: 14px;

      .el-icon {
        font-size: 18px;
      }
    }
  }

  .footer-right {
    display: flex;
    gap: 12px;

    .el-button {
      min-width: 100px;
      border-radius: 8px;
    }

    .el-button--primary {
      background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
      border: none;

      &:hover {
        background: linear-gradient(135deg, #0f8a7f 0%, #32d971 100%);
      }
    }
  }
}
</style>

