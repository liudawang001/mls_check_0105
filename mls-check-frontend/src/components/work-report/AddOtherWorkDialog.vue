<script setup>
/**
 * 新增其他工作弹窗组件
 * 专门用于录入其他工作类型的记录（isOtherWork=1）
 */
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Calendar, Check, Close } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useWorkRecordStore } from '@/stores/workRecord'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  workDate: {
    type: String,
    default: ''
  },
  editData: {
    type: Object,
    default: null  // 编辑数据，如果有值则为编辑模式
  }
})

const emit = defineEmits(['update:visible', 'success'])

const userStore = useUserStore()
const workRecordStore = useWorkRecordStore()

// 表单数据
const form = ref({
  workDate: '',
  otherWorkContent: ''
})

// 表单验证规则
const rules = {
  workDate: [
    { required: true, message: '请选择工作日期', trigger: 'change' }
  ],
  otherWorkContent: [
    { required: true, message: '请输入工作内容', trigger: 'blur' },
    { min: 2, message: '工作内容至少2个字符', trigger: 'blur' }
  ]
}

// 表单引用
const formRef = ref(null)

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

// 使用的工作日期
const workDateStr = computed(() => {
  return props.workDate || todayStr.value
})

// 是否为编辑模式
const isEditMode = computed(() => !!props.editData)

// 弹窗标题
const dialogTitle = computed(() => isEditMode.value ? '编辑其他工作' : '新增其他工作')

// 监听弹窗打开，初始化表单
watch(() => props.visible, (val) => {
  if (val) {
    // 使用 nextTick 确保 DOM 渲染完成后再清除验证状态
    nextTick(() => {
      resetForm()
    })
  }
})

/**
 * 重置表单
 */
function resetForm() {
  // 先清除表单验证状态（重要：避免上次验证错误残留）
  formRef.value?.clearValidate()

  if (isEditMode.value && props.editData) {
    // 编辑模式：填充现有数据
    form.value.workDate = props.editData.workDate || workDateStr.value
    form.value.otherWorkContent = props.editData.otherWorkContent || ''
  } else {
    // 新增模式：清空表单
    form.value.workDate = workDateStr.value
    form.value.otherWorkContent = ''
  }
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
  // 验证表单
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 构建FormData
    const formData = new FormData()
    formData.append('employeeId', userStore.employeeId)
    formData.append('workDate', form.value.workDate)
    formData.append('isOtherWork', 1)
    formData.append('otherWorkContent', form.value.otherWorkContent)

    if (isEditMode.value) {
      // 编辑模式：调用更新接口
      await workRecordStore.editRecord(props.editData.recordId, formData)
      ElMessage.success('修改成功')
    } else {
      // 新增模式：调用新增接口
      await workRecordStore.addRecord(formData)
      ElMessage.success('新增成功')
    }

    emit('success')
    handleClose()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error(isEditMode.value ? '修改失败' : '新增失败')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    title=""
    width="500px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :show-close="false"
    class="other-work-dialog"
    @update:model-value="$emit('update:visible', $event)"
  >
    <!-- 自定义头部 -->
    <template #header>
      <div class="dialog-header">
        <div class="header-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="header-text">
          <h3>{{ dialogTitle }}</h3>
          <p>{{ isEditMode ? '修改其他工作内容' : '记录其他类型的工作内容' }}</p>
        </div>
        <el-button class="close-btn" :icon="Close" circle @click="handleClose" />
      </div>
    </template>

    <!-- 表单内容 -->
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      label-position="left"
      class="other-work-form"
    >
      <!-- 日期选择 -->
      <el-form-item label="工作日期" prop="workDate">
        <el-date-picker
          v-model="form.workDate"
          type="date"
          placeholder="选择工作日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          :prefix-icon="Calendar"
          style="width: 100%"
        />
      </el-form-item>

      <!-- 工作内容 -->
      <el-form-item label="工作内容" prop="otherWorkContent">
        <el-input
          v-model="form.otherWorkContent"
          type="textarea"
          :rows="5"
          placeholder="请详细描述您的工作内容..."
          show-word-limit
          maxlength="500"
        />
      </el-form-item>
    </el-form>

    <!-- 底部按钮 -->
    <template #footer>
      <div class="dialog-footer">
        <el-button size="large" @click="handleClose">取消</el-button>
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
.other-work-dialog {
  :deep(.el-dialog) {
    border-radius: 12px;
    overflow: hidden;
  }

  :deep(.el-dialog__header) {
    padding: 0;
    margin: 0;
  }

  :deep(.el-dialog__body) {
    padding: 20px 24px;
  }

  :deep(.el-dialog__footer) {
    padding: 12px 24px 20px;
  }
}

// 自定义头部
.dialog-header {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  position: relative;

  .header-icon {
    width: 44px;
    height: 44px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 14px;

    .el-icon {
      font-size: 22px;
      color: white;
    }
  }

  .header-text {
    flex: 1;

    h3 {
      margin: 0 0 4px 0;
      font-size: 17px;
      font-weight: 600;
    }

    p {
      margin: 0;
      font-size: 12px;
      opacity: 0.85;
    }
  }

  .close-btn {
    position: absolute;
    right: 12px;
    top: 50%;
    transform: translateY(-50%);
    background: rgba(255, 255, 255, 0.15);
    border: none;
    color: white;

    &:hover {
      background: rgba(255, 255, 255, 0.25);
    }
  }
}

// 表单样式
.other-work-form {
  :deep(.el-form-item__label) {
    font-size: 14px;
    font-weight: 500;
    color: #495057;
  }

  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner) {
    border-radius: 8px;
    transition: all 0.3s ease;
  }

  :deep(.el-input__wrapper:hover),
  :deep(.el-textarea__inner:hover) {
    box-shadow: 0 0 0 1px #f093fb inset;
  }

  :deep(.el-textarea__inner) {
    padding: 12px;
    font-size: 14px;
    line-height: 1.6;
  }
}

// 底部按钮
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;

  .el-button--primary {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    border: none;
    padding: 12px 24px;
    border-radius: 8px;
    font-weight: 500;
    box-shadow: 0 4px 12px rgba(240, 147, 251, 0.35);

    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 6px 16px rgba(240, 147, 251, 0.45);
    }
  }
}
</style>

