<template>
  <div class="param-container">
    <!-- 左侧侧边栏：参数类型 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <h2>参数类型</h2>
      </div>
      <div class="sidebar-list">
        <button
          v-for="type in paramTypes"
          :key="type.value"
          @click="handleTypeSelect(type)"
          class="type-item"
          :class="{ 'active': currentType.value === type.value }"
        >
          <div class="icon-wrapper">
             <el-icon><component :is="type.icon" /></el-icon>
          </div>
          <span class="name">{{ type.label }}</span>
          <el-icon v-if="currentType.value === type.value" class="check-icon"><ArrowRight /></el-icon>
        </button>
      </div>
    </aside>

    <!-- 右侧主要内容区 -->
    <main class="main-content">
      <!-- 顶部工具栏 -->
      <header class="top-bar">
        <div class="header-info">
          <h2 class="page-title">{{ currentType.label }}配置</h2>
          <p class="subtitle">管理{{ currentType.label }}的可选项</p>
        </div>

        <div class="header-actions">
           <el-button type="primary" @click="handleAdd">
             <el-icon class="mr-1"><Plus /></el-icon> 新增参数
           </el-button>
        </div>
      </header>

      <!-- 内容滚动区 -->
      <div class="content-area" v-loading="loading">
        <div v-if="paramList.length > 0" class="param-grid">
          <div
            v-for="param in paramList"
            :key="param.paramId"
            class="param-card"
          >
            <div class="card-content">
              <div class="param-info">
                <span class="label">名称</span>
                <h3 class="value">{{ param.paramLabel }}</h3>
              </div>
              
              <div class="param-meta">
                <div class="meta-item">
                  <span class="label">参数值:</span>
                  <span class="text">{{ param.paramValue }}</span>
                </div>
                <div class="meta-item">
                  <span class="label">排序:</span>
                  <span class="text">{{ param.sortOrder || 0 }}</span>
                </div>
              </div>
            </div>

            <div class="card-actions">
              <el-button type="primary" link @click="handleEdit(param)">
                <el-icon><Edit /></el-icon> 编辑
              </el-button>
              <el-button type="danger" link @click="handleDelete(param)">
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-state">
          <div class="empty-icon">
             <el-icon><Box /></el-icon>
          </div>
          <p>暂无参数数据</p>
          <el-button type="primary" plain size="small" @click="handleAdd" class="mt-4">
            立即添加
          </el-button>
        </div>
      </div>
    </main>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
      class="param-dialog"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        class="param-form"
      >
        <el-form-item label="参数名称" prop="paramLabel">
          <el-input
            v-model="form.paramLabel"
            placeholder="请输入参数名称"
            @input="handleParamLabelChange"
          />
          
        </el-form-item>

        <!-- 编辑模式下才显示参数值和排序号 -->
        <template v-if="isEdit">
          <el-form-item label="参数值" prop="paramValue">
            <el-input v-model="form.paramValue" placeholder="请输入实际值，如：1" />
            <div class="form-tip">系统内部使用的值，通常为数字或编码</div>
          </el-form-item>

          <el-form-item label="排序号" prop="sortOrder">
            <el-input-number v-model="form.sortOrder" :min="0" :max="999" controls-position="right" />
            <div class="form-tip">数值越小越靠前</div>
          </el-form-item>
        </template>

        
      </el-form>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            确定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Edit, Delete, Box, ArrowRight,
  Operation, Grid, List, User
} from '@element-plus/icons-vue'
import { getParamsByType, addSystemParam, updateSystemParam, deleteSystemParam } from '@/api/systemParam'

// 参数类型定义
const paramTypes = [
  { label: '难易程度', value: 'difficulty', icon: 'Operation' },
  { label: '花型类型', value: 'pattern_type', icon: 'Grid' },
  { label: '工艺类型', value: 'process_type', icon: 'List' },
  { label: '理单人员', value: 'order_type', icon: 'User' }
]

// 状态
const currentType = ref(paramTypes[0])
const paramList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 表单数据
const form = ref({
  paramId: null,
  paramType: '',
  paramLabel: '',
  paramValue: '',
  sortOrder: 0
})

// 验证规则
const rules = {
  paramLabel: [
    { required: true, message: '请输入参数名称', trigger: 'blur' }
  ],
  paramValue: [
    { required: true, message: '请输入参数值', trigger: 'blur' }
  ]
}

// 计算属性
const dialogTitle = computed(() => isEdit.value ? '编辑参数' : '新增参数')

// 加载参数列表
const loadParams = async () => {
  loading.value = true
  try {
    const res = await getParamsByType(currentType.value.value)
    if (res.code === 200) {
      paramList.value = res.data || []
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error) {
    console.error('加载参数失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 切换类型
const handleTypeSelect = (type) => {
  currentType.value = type
  loadParams()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  form.value = {
    paramId: null,
    paramType: currentType.value.value,
    paramLabel: '',
    paramValue: '',
    sortOrder: null  // 新增时不需要排序号，后端自动生成
  }
  dialogVisible.value = true
}

// 参数名称变化时，自动设置参数值（仅新增模式）
const handleParamLabelChange = (value) => {
  if (!isEdit.value) {
    // 新增模式下，参数值自动取参数名称的值
    form.value.paramValue = value
  }
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除参数 "${row.paramLabel}" 吗？`,
      '确认删除',
      { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
    )
    
    const res = await deleteSystemParam(row.paramId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadParams()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 准备提交数据
        const submitData = { ...form.value }

        // 新增模式下，不传递sortOrder（后端自动生成）
        if (!isEdit.value) {
          delete submitData.sortOrder
        }

        const api = isEdit.value ? updateSystemParam : addSystemParam
        const res = await api(submitData)

        if (res.code === 200) {
          ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
          dialogVisible.value = false
          loadParams()
        } else {
          ElMessage.error(res.message || '提交失败')
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  loadParams()
})
</script>

<style scoped lang="scss">
.param-container {
  display: flex;
  height: calc(100vh - 100px);
  background-color: #f9fafb;
  border-radius: 0.75rem;
  border: 1px solid #e5e7eb;
  overflow: hidden;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
}

/* Sidebar */
.sidebar {
  width: 16rem;
  background-color: #ffffff;
  border-right: 1px solid #e5e7eb;
  display: flex;
  flex-direction: column;
  z-index: 10;

  .sidebar-header {
    padding: 1.5rem 1rem 1rem;
    border-bottom: 1px solid #f3f4f6;
    h2 {
      font-size: 1rem;
      font-weight: 700;
      color: #1f2937;
      display: flex;
      align-items: center;
      gap: 0.5rem;
      &::before {
        content: '';
        width: 4px;
        height: 16px;
        background-color: #2563eb;
        border-radius: 2px;
      }
    }
  }

  .sidebar-list {
    flex: 1;
    overflow-y: auto;
    padding: 1rem 0.75rem;
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
  }

  .type-item {
    width: 100%;
    display: flex;
    align-items: center;
    gap: 0.75rem;
    padding: 0.875rem 1rem;
    border-radius: 0.5rem;
    transition: all 0.2s;
    cursor: pointer;
    border: none;
    background: none;
    color: #4b5563;
    font-size: 0.875rem;
    font-weight: 500;

    &:hover {
      background-color: #f9fafb;
      color: #1f2937;
    }

    &.active {
      background-color: #eff6ff;
      color: #2563eb;
      
      .icon-wrapper {
        background-color: #2563eb;
        color: #ffffff;
      }
    }

    .icon-wrapper {
      width: 2rem;
      height: 2rem;
      border-radius: 0.375rem;
      background-color: #f3f4f6;
      color: #6b7280;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 1rem;
      transition: all 0.2s;
    }

    .name {
      flex: 1;
      text-align: left;
    }

    .check-icon {
      font-size: 1rem;
    }
  }
}

/* Main Content */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;
  background-color: #f9fafb;

  .top-bar {
    background-color: #ffffff;
    border-bottom: 1px solid #e5e7eb;
    padding: 1.25rem 2rem;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);

    .header-info {
      .page-title {
        font-size: 1.5rem;
        font-weight: 700;
        color: #111827;
        margin-bottom: 0.25rem;
      }
      .subtitle {
        font-size: 0.875rem;
        color: #6b7280;
      }
    }
  }

  .content-area {
    flex: 1;
    overflow-y: auto;
    padding: 2rem;

    .param-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 1.5rem;
    }

    .param-card {
      background-color: #ffffff;
      border-radius: 0.75rem;
      border: 1px solid #e5e7eb;
      box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
      transition: all 0.3s;
      display: flex;
      flex-direction: column;
      overflow: hidden;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
        border-color: #dbeafe;
      }

      .card-content {
        padding: 1.5rem;
        flex: 1;

        .param-info {
          margin-bottom: 1.5rem;
          .label {
            font-size: 0.75rem;
            color: #9ca3af;
            text-transform: uppercase;
            letter-spacing: 0.05em;
            margin-bottom: 0.25rem;
            display: block;
          }
          .value {
            font-size: 1.25rem;
            font-weight: 700;
            color: #1f2937;
          }
        }

        .param-meta {
          display: flex;
          flex-direction: column;
          gap: 0.5rem;
          
          .meta-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 0.875rem;
            
            .label {
              color: #6b7280;
            }
            .text {
              font-family: monospace;
              color: #374151;
              background-color: #f3f4f6;
              padding: 0.125rem 0.375rem;
              border-radius: 0.25rem;
            }
          }
        }
      }

      .card-actions {
        background-color: #f9fafb;
        border-top: 1px solid #f3f4f6;
        padding: 0.75rem 1.5rem;
        display: flex;
        justify-content: flex-end;
        gap: 1rem;
      }
    }

    .empty-state {
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #9ca3af;
      
      .empty-icon {
        width: 5rem;
        height: 5rem;
        background-color: #f3f4f6;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 2rem;
        margin-bottom: 1rem;
        color: #d1d5db;
      }
      p {
        font-size: 1rem;
        color: #6b7280;
      }
    }
  }
}

/* Dialog */
.param-form {
  padding: 1rem 0;
  
  .form-tip {
    font-size: 0.75rem;
    color: #9ca3af;
    margin-top: 0.25rem;
    line-height: 1.4;
  }
}
</style>
