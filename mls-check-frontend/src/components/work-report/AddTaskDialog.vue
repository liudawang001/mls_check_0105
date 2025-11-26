<script setup>
/**
 * 新增任务弹窗组件
 * 优化版本：增强视觉效果和用户体验
 */
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Calendar, User, Picture, Document, EditPen, Delete, Check } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useWorkRecordStore } from '@/stores/workRecord'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  workDate: {
    type: String,
    default: ''  // 格式：yyyy-MM-dd，为空时使用当天日期
  }
})

const emit = defineEmits(['update:visible', 'success'])

const userStore = useUserStore()
const workRecordStore = useWorkRecordStore()

// 表单引用
const formRef = ref(null)

// 上传的图片文件
const imageFile = ref(null)
const imagePreviewUrl = ref('')

// 表单数据
const form = reactive({
  workDate: '',
  employeeName: '',
  imageName: '',
  patternType: '',
  processType: '',
  difficulty: '',
  customer: '',
  orderType: '',
  remark: '',
  otherWorkContent: ''
})

// 表单验证规则
const rules = {
  workDate: [
    { required: true, message: '请选择工作日期', trigger: 'change' }
  ]
}

// 提交加载状态
const submitting = ref(false)

// 当前日期格式化
const todayStr = computed(() => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
})

// 使用的工作日期（优先使用传入的日期，否则使用当天）
const workDateStr = computed(() => {
  return props.workDate || todayStr.value
})

// 下拉选项
const patternTypeOptions = computed(() => workRecordStore.systemParams.pattern_type)
const processTypeOptions = computed(() => workRecordStore.systemParams.process_type)
const difficultyOptions = computed(() => workRecordStore.systemParams.difficulty)
const orderTypeOptions = computed(() => workRecordStore.systemParams.order_type)

// 监听弹窗打开，初始化表单
watch(() => props.visible, (val) => {
  if (val) {
    resetForm()
  }
})

/**
 * 重置表单
 */
function resetForm() {
  form.workDate = workDateStr.value
  form.employeeName = userStore.employeeName
  form.imageName = ''
  form.patternType = ''
  form.processType = ''
  form.difficulty = ''
  form.customer = ''
  form.orderType = ''
  form.remark = ''
  form.otherWorkContent = ''
  imageFile.value = null
  imagePreviewUrl.value = ''
}

/**
 * 处理图片选择
 */
function handleImageChange(file) {
  imageFile.value = file.raw
  form.imageName = file.name
  // 创建预览URL
  imagePreviewUrl.value = URL.createObjectURL(file.raw)
  return false // 阻止自动上传
}

/**
 * 移除图片
 */
function removeImage() {
  imageFile.value = null
  imagePreviewUrl.value = ''
  form.imageName = ''
}

/**
 * 关闭弹窗
 */
function handleClose() {
  emit('update:visible', false)
}

/**
 * 提交表单
 */
async function handleSubmit() {
  // 判断任务类型
  const isOtherWork = form.otherWorkContent && form.otherWorkContent.trim() !== ''
  
  // 如果是普通任务，需要验证图片
  if (!isOtherWork && !imageFile.value) {
    ElMessage.warning('请上传图片')
    return
  }

  submitting.value = true
  try {
    // 构建FormData
    const formData = new FormData()
    formData.append('employeeId', userStore.employeeId)
    formData.append('workDate', form.workDate)
    
    if (isOtherWork) {
      formData.append('isOtherWork', 1)
      formData.append('otherWorkContent', form.otherWorkContent)
    } else {
      formData.append('isOtherWork', 0)
      formData.append('image', imageFile.value)
      if (form.patternType) formData.append('patternType', form.patternType)
      if (form.processType) formData.append('processType', form.processType)
      if (form.difficulty) formData.append('difficulty', form.difficulty)
      if (form.customer) formData.append('customer', form.customer)
      if (form.orderType) formData.append('orderType', form.orderType)
    }
    
    if (form.remark) formData.append('remark', form.remark)

    await workRecordStore.addRecord(formData)
    emit('success')
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    width="680px"
    :close-on-click-modal="false"
    class="add-task-dialog"
    @update:model-value="$emit('update:visible', $event)"
    @close="handleClose"
  >
    <!-- 自定义标题 -->
    <template #header>
      <div class="dialog-header">
        <div class="header-icon">
          <el-icon><EditPen /></el-icon>
        </div>
        <div class="header-text">
          <h3>新增任务</h3>
          <p>填写任务信息，记录工作内容</p>
        </div>
      </div>
    </template>

    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="task-form">
      <!-- 基本信息区块 -->
      <div class="form-section">
        <div class="section-title">
          <el-icon><Document /></el-icon>
          <span>基本信息</span>
        </div>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="日期" prop="workDate">
              <el-date-picker
                v-model="form.workDate"
                type="date"
                placeholder="选择日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                :clearable="false"
                :prefix-icon="Calendar"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="人员">
              <el-input v-model="form.employeeName" disabled :prefix-icon="User" />
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <!-- 图片上传区块 -->
      <div class="form-section">
        <div class="section-title">
          <el-icon><Picture /></el-icon>
          <span>任务图片</span>
          <el-tag size="small" type="info" class="optional-tag">任务必填</el-tag>
        </div>
        <div class="image-upload-area">
          <el-upload
            v-if="!imagePreviewUrl"
            class="image-uploader"
            :auto-upload="false"
            :show-file-list="false"
            accept="image/*"
            :on-change="handleImageChange"
            drag
          >
            <div class="upload-trigger">
              <div class="upload-icon">
                <el-icon :size="48"><Plus /></el-icon>
              </div>
              <div class="upload-text">
                <p class="main-text">点击或拖拽上传图片</p>
                <p class="sub-text">支持 JPG、PNG、GIF 格式，最大 10MB</p>
              </div>
            </div>
          </el-upload>
          <div v-else class="image-preview">
            <el-image :src="imagePreviewUrl" fit="contain" />
            <div class="image-info">
              <el-icon><Picture /></el-icon>
              <span class="image-name">{{ form.imageName }}</span>
            </div>
            <div class="image-actions">
              <el-button type="danger" size="small" round @click="removeImage">
                <el-icon><Delete /></el-icon>
                删除图片
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 任务详细信息区块 -->
      <div class="form-section">
        <div class="section-title">
          <el-icon><Document /></el-icon>
          <span>任务详情</span>
          <el-tag size="small" type="info" class="optional-tag">选填</el-tag>
        </div>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="类型">
              <el-select v-model="form.patternType" placeholder="请选择花型类型" clearable>
                <el-option
                  v-for="item in patternTypeOptions"
                  :key="item.paramValue"
                  :label="item.paramLabel"
                  :value="item.paramValue"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工艺">
              <el-select v-model="form.processType" placeholder="请选择工艺" clearable>
                <el-option
                  v-for="item in processTypeOptions"
                  :key="item.paramValue"
                  :label="item.paramLabel"
                  :value="item.paramValue"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="难易程度">
              <el-select v-model="form.difficulty" placeholder="请选择难易程度" clearable>
                <el-option
                  v-for="item in difficultyOptions"
                  :key="item.paramValue"
                  :label="item.paramLabel"
                  :value="item.paramValue"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="理单">
              <el-select v-model="form.orderType" placeholder="请选择理单人员" clearable>
                <el-option
                  v-for="item in orderTypeOptions"
                  :key="item.paramValue"
                  :label="item.paramLabel"
                  :value="item.paramValue"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="客户">
          <el-input v-model="form.customer" placeholder="请输入客户名称" clearable />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注信息"
            show-word-limit
            maxlength="200"
          />
        </el-form-item>
      </div>

      <!-- 其他任务区块 -->
      <div class="form-section other-work-section">
        <div class="section-title">
          <el-icon><Document /></el-icon>
          <span>其他任务</span>
          <el-tag size="small" type="warning" class="optional-tag">填写后作为其他任务提交</el-tag>
        </div>
        <el-form-item label="">
          <el-input
            v-model="form.otherWorkContent"
            type="textarea"
            :rows="3"
            placeholder="如有其他工作内容请在此填写（填写后将作为其他任务提交，无需上传图片）"
            show-word-limit
            maxlength="500"
          />
        </el-form-item>
      </div>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button size="large" @click="handleClose">
          取消
        </el-button>
        <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
          <el-icon v-if="!submitting"><Check /></el-icon>
          {{ submitting ? '提交中...' : '确认提交' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style lang="scss" scoped>
// 弹窗整体样式
.add-task-dialog {
  :deep(.el-dialog) {
    border-radius: 12px;
    overflow: hidden;
  }

  :deep(.el-dialog__header) {
    padding: 0;
    margin: 0;
  }

  :deep(.el-dialog__body) {
    padding: 0 20px 16px;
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;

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
}

// 表单区块样式
.form-section {
  margin-bottom: 14px;
  padding: 12px 14px;
  background: #fafbfc;
  border-radius: 8px;
  border: 1px solid #eef2f7;
  transition: all 0.3s ease;

  &:hover {
    border-color: #d0d7e2;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.03);
  }

  &:last-child {
    margin-bottom: 0;
  }
}

.other-work-section {
  background: #fffbf0;
  border-color: #ffeeba;

  &:hover {
    border-color: #ffc107;
  }
}

.section-title {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px dashed #e8e8e8;

  .el-icon {
    font-size: 16px;
    color: #667eea;
    margin-right: 6px;
  }

  span {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
  }

  .optional-tag {
    margin-left: auto;
  }
}

// 表单样式优化
.task-form {
  padding-top: 14px;

  :deep(.el-form-item) {
    margin-bottom: 12px;
  }

  :deep(.el-form-item__label) {
    font-size: 13px;
    font-weight: 500;
    color: #606266;
    line-height: 28px;
  }

  :deep(.el-form-item__content) {
    font-size: 13px;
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

  :deep(.el-select) {
    width: 100%;
  }
}

// 图片上传区域
.image-upload-area {
  width: 100%;
}

.image-uploader {
  width: 100%;

  :deep(.el-upload) {
    width: 100%;
  }

  :deep(.el-upload-dragger) {
    width: 100%;
    height: auto;
    padding: 0;
    border: none;
    background: transparent;
  }
}

.upload-trigger {
  width: 100%;
  min-height: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;

  &:hover {
    border-color: #667eea;
    background: #f8f9ff;

    .upload-icon {
      transform: scale(1.1);
      background: #667eea;

      .el-icon {
        color: white;
      }
    }
  }

  .upload-icon {
    width: 56px;
    height: 56px;
    background: #f0f2f5;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 10px;
    transition: all 0.3s ease;

    .el-icon {
      color: #8c939d;
      font-size: 28px;
      transition: all 0.3s ease;
    }
  }

  .upload-text {
    text-align: center;

    .main-text {
      font-size: 13px;
      color: #303133;
      margin-bottom: 4px;
    }

    .sub-text {
      font-size: 11px;
      color: #909399;
    }
  }
}

.image-preview {
  position: relative;
  width: 100%;
  height: 150px;
  border-radius: 8px;
  overflow: hidden;
  background: white;
  border: 1px solid #e8e8e8;

  .el-image {
    width: 100%;
    height: 100%;
  }

  .image-info {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 8px 12px;
    background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
    display: flex;
    align-items: center;
    color: white;

    .el-icon {
      margin-right: 6px;
    }

    .image-name {
      font-size: 12px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .image-actions {
    position: absolute;
    top: 8px;
    right: 8px;
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  &:hover .image-actions {
    opacity: 1;
  }
}

// 底部按钮
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;

  .el-button {
    min-width: 90px;
    border-radius: 6px;
  }

  .el-button--primary {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;

    &:hover {
      background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
    }
  }
}
</style>

