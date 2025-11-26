<script setup>
/**
 * 工作汇报主页面
 * 支持按日期查询任务列表，支持新增、查看详情
 * 优化版本：增强视觉效果和用户体验
 */
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, Plus, List, Document, FolderOpened } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useWorkRecordStore } from '@/stores/workRecord'
import TaskCard from '@/components/work-report/TaskCard.vue'
import OtherWorkCard from '@/components/work-report/OtherWorkCard.vue'
import AddTaskDialog from '@/components/work-report/AddTaskDialog.vue'
import AddOtherWorkDialog from '@/components/work-report/AddOtherWorkDialog.vue'
import TaskDetailDialog from '@/components/work-report/TaskDetailDialog.vue'

const userStore = useUserStore()
const workRecordStore = useWorkRecordStore()

// 选择的日期（默认当天）
const selectedDate = ref(new Date())

// 新增任务弹窗
const addDialogVisible = ref(false)

// 新增其他工作弹窗
const addOtherWorkDialogVisible = ref(false)

// 详情弹窗
const detailDialogVisible = ref(false)
const currentRecordId = ref(null)

// 格式化选择的日期为字符串 (yyyy-MM-dd)
const selectedDateStr = computed(() => {
  const date = selectedDate.value
  if (!date) return ''
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
})

// 判断是否是今天
const isToday = computed(() => {
  const today = new Date()
  const selected = selectedDate.value
  return today.toDateString() === selected.toDateString()
})

/**
 * 加载指定日期的工作记录
 */
async function loadRecords() {
  if (!userStore.employeeId) return
  await workRecordStore.fetchRecordsByDate(userStore.employeeId, selectedDateStr.value)
}

/**
 * 日期变化处理
 */
function handleDateChange() {
  loadRecords()
}

/**
 * 打开新增任务弹窗
 */
function openAddDialog() {
  addDialogVisible.value = true
}

/**
 * 打开新增其他工作弹窗
 */
function openAddOtherWorkDialog() {
  addOtherWorkDialogVisible.value = true
}

/**
 * 新增成功回调
 */
function onAddSuccess() {
  addDialogVisible.value = false
  ElMessage.success('任务添加成功')
  loadRecords()
}

/**
 * 新增其他工作成功回调
 */
function onAddOtherWorkSuccess() {
  addOtherWorkDialogVisible.value = false
  ElMessage.success('其他工作添加成功')
  loadRecords()
}

/**
 * 打开任务详情弹窗
 */
function openDetailDialog(recordId) {
  currentRecordId.value = recordId
  detailDialogVisible.value = true
}

/**
 * 详情弹窗更新成功回调
 */
function onDetailUpdate() {
  detailDialogVisible.value = false
  loadRecords()
}

// 页面加载时获取数据
onMounted(async () => {
  await workRecordStore.loadSystemParams()
  await loadRecords()
})
</script>

<template>
  <div class="work-report-page">
    <!-- 页面头部卡片 -->
    <div class="page-header-card">
      <div class="header-content">
        <div class="header-left">
          <div class="title-section">
            <div class="title-icon">
              <el-icon><List /></el-icon>
            </div>
            <div class="title-text">
              <h2 class="page-title">工作汇报</h2>
              <p class="page-subtitle">记录和管理您的工作任务</p>
            </div>
          </div>
        </div>
        <div class="header-right">
          <!-- 日期选择器 -->
          <div class="date-picker-wrapper">
            <el-date-picker
              v-model="selectedDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              :clearable="false"
              :prefix-icon="Calendar"
              class="date-picker"
              @change="handleDateChange"
            />
            <el-tag v-if="isToday" type="success" effect="dark" size="small" class="today-tag">
              今天
            </el-tag>
          </div>
          <!-- 新增任务按钮 -->
          <el-button type="primary" class="add-task-btn" @click="openAddDialog">
            <el-icon><Plus /></el-icon>
            新增任务
          </el-button>
          <!-- 新增其他工作按钮 -->
          <el-button type="primary" class="add-other-btn" @click="openAddOtherWorkDialog">
            <el-icon><Document /></el-icon>
            其他工作
          </el-button>
        </div>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 加载状态 -->
      <div v-if="workRecordStore.loading" class="loading-container">
        <el-skeleton :rows="4" animated />
      </div>

      <!-- 任务列表 -->
      <template v-else>
        <!-- 普通任务区域 -->
        <div class="task-section">
          <div class="section-header">
            <div class="section-title">
              <el-icon><FolderOpened /></el-icon>
              <span>任务列表</span>
              <el-tag type="primary" size="small" effect="plain" class="count-tag">
                {{ workRecordStore.taskList.length }}
              </el-tag>
            </div>
          </div>
          <div v-if="workRecordStore.taskList.length > 0" class="task-grid">
            <transition-group name="task-fade">
              <TaskCard
                v-for="task in workRecordStore.taskList"
                :key="task.recordId"
                :task="task"
                @click="openDetailDialog(task.recordId)"
              />
            </transition-group>
          </div>
          <div v-else class="empty-state">
            <el-empty description="暂无任务记录">
              <template #image>
                <div class="empty-icon">
                  <el-icon :size="48"><FolderOpened /></el-icon>
                </div>
              </template>
              <el-button type="primary" plain @click="openAddDialog">
                <el-icon><Plus /></el-icon>
                添加第一个任务
              </el-button>
            </el-empty>
          </div>
        </div>

        <!-- 其他任务区域 -->
        <div v-if="workRecordStore.otherWorkList.length > 0" class="task-section other-section">
          <div class="section-header">
            <div class="section-title other">
              <el-icon><Document /></el-icon>
              <span>其他工作</span>
              <el-tag type="warning" size="small" effect="plain" class="count-tag">
                {{ workRecordStore.otherWorkList.length }}
              </el-tag>
            </div>
          </div>
          <div class="other-work-list">
            <transition-group name="task-fade">
              <OtherWorkCard
                v-for="work in workRecordStore.otherWorkList"
                :key="work.recordId"
                :work="work"
                @click="openDetailDialog(work.recordId)"
              />
            </transition-group>
          </div>
        </div>
      </template>
    </div>

    <!-- 新增任务弹窗 -->
    <AddTaskDialog
      v-model:visible="addDialogVisible"
      :work-date="selectedDateStr"
      @success="onAddSuccess"
    />

    <!-- 新增其他工作弹窗 -->
    <AddOtherWorkDialog
      v-model:visible="addOtherWorkDialogVisible"
      :work-date="selectedDateStr"
      @success="onAddOtherWorkSuccess"
    />

    <!-- 任务详情弹窗 -->
    <TaskDetailDialog
      v-model:visible="detailDialogVisible"
      :record-id="currentRecordId"
      @update="onDetailUpdate"
    />
  </div>
</template>

<style lang="scss" scoped>
.work-report-page {
  min-height: 100%;
  background-color: #f5f7fa;
  padding: 20px;
}

// 页面头部卡片
.page-header-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 24px 28px;
  margin-bottom: 24px;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.25);

  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 16px;
  }

  .header-left {
    .title-section {
      display: flex;
      align-items: center;
      gap: 16px;
    }

    .title-icon {
      width: 52px;
      height: 52px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;

      .el-icon {
        font-size: 26px;
        color: white;
      }
    }

    .title-text {
      .page-title {
        margin: 0 0 4px 0;
        font-size: 22px;
        font-weight: 600;
        color: white;
      }

      .page-subtitle {
        margin: 0;
        font-size: 13px;
        color: rgba(255, 255, 255, 0.8);
      }
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
  }
}

// 日期选择器包装
.date-picker-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;

  .date-picker {
    width: 160px;

    :deep(.el-input__wrapper) {
      border-radius: 10px;
      background: rgba(255, 255, 255, 0.95);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      border: none;
      padding: 4px 12px;
      transition: all 0.3s ease;

      &:hover {
        background: white;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      &.is-focus {
        background: white;
        box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
      }
    }

    :deep(.el-input__inner) {
      font-size: 14px;
      font-weight: 500;
      color: #303133;
    }

    :deep(.el-input__prefix) {
      color: #667eea;
    }
  }

  .today-tag {
    background: rgba(255, 255, 255, 0.25);
    border: none;
    color: white;
    font-weight: 500;
  }
}

// 新增任务按钮
.add-task-btn {
  padding: 12px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 10px;
  background: white;
  color: #667eea;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
    background: white;
    color: #764ba2;
  }

  &:active {
    transform: translateY(0);
  }

  .el-icon {
    margin-right: 6px;
    font-size: 16px;
  }
}

// 新增其他工作按钮
.add-other-btn {
  padding: 12px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 2px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    background: rgba(255, 255, 255, 0.3);
    border-color: white;
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
  }

  &:active {
    transform: translateY(0);
  }

  .el-icon {
    margin-right: 6px;
    font-size: 16px;
  }
}

// 主内容区域
.main-content {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.loading-container {
  padding: 40px 0;
}

// 任务区块
.task-section {
  margin-bottom: 28px;

  &:last-child {
    margin-bottom: 0;
  }

  .section-header {
    margin-bottom: 20px;
  }

  .section-title {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 17px;
    font-weight: 600;
    color: #303133;
    padding: 12px 16px;
    background: linear-gradient(135deg, #f0f4ff 0%, #e8ecff 100%);
    border-radius: 10px;
    border-left: 4px solid #667eea;

    .el-icon {
      font-size: 20px;
      color: #667eea;
    }

    &.other {
      background: linear-gradient(135deg, #fff8e6 0%, #fff3d6 100%);
      border-left-color: #e6a23c;

      .el-icon {
        color: #e6a23c;
      }
    }

    .count-tag {
      margin-left: auto;
      font-weight: 600;
    }
  }
}

// 任务网格
.task-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 18px;
}

// 其他工作列表
.other-work-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

// 空状态
.empty-state {
  padding: 40px 0;

  .empty-icon {
    width: 80px;
    height: 80px;
    margin: 0 auto 16px;
    background: linear-gradient(135deg, #f0f4ff 0%, #e8ecff 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;

    .el-icon {
      color: #a0aec0;
    }
  }

  :deep(.el-empty__description) {
    margin-top: 12px;
    color: #909399;
  }

  .el-button {
    margin-top: 16px;
    border-radius: 8px;
  }
}

// 任务淡入动画
.task-fade-enter-active,
.task-fade-leave-active {
  transition: all 0.3s ease;
}

.task-fade-enter-from,
.task-fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

// 响应式适配
@media (max-width: 768px) {
  .page-header-card {
    padding: 20px;

    .header-content {
      flex-direction: column;
      align-items: flex-start;
    }

    .header-right {
      width: 100%;
      justify-content: space-between;
    }
  }

  .task-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 12px;
  }
}
</style>

