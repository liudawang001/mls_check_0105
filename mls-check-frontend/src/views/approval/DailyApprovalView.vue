<template>
  <div class="daily-approval-container">
    <!-- 左侧侧边栏：员工列表 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <h2>员工列表</h2>
      </div>
      <div class="sidebar-list">
        <button
          v-for="emp in employeeList"
          :key="emp.employeeId"
          @click="handleEmployeeSelect(emp.employeeId)"
          class="employee-item"
          :class="{ 'active': queryParams.employeeId === emp.employeeId }"
        >
          <div class="avatar">
             <img v-if="emp.avatar" :src="emp.avatar" />
             <span v-else>{{ emp.name.charAt(0) }}</span>
          </div>
          <span class="name">{{ emp.name }}</span>
          <el-icon v-if="queryParams.employeeId === emp.employeeId" class="check-icon"><Check /></el-icon>
        </button>
      </div>
    </aside>

    <!-- 右侧主要内容区 -->
    <main class="main-content">
      <!-- 顶部工具栏 -->
      <header class="top-bar">
        <div class="header-info">
          <h2 class="employee-title">
            <span v-if="currentEmployee">{{ currentEmployee.name }}</span>
            <span v-else>全部员工</span>
            <span v-if="currentEmployee" class="position-badge">{{ currentEmployee.position || '员工' }}</span>
          </h2>
          <p class="subtitle">每日工作进度与质量反馈</p>
        </div>

        <div class="header-actions">
           <!-- 批量操作按钮 -->
           <div v-if="isAuditMode" class="batch-actions">
              <el-button type="success" size="small" @click="handleBatchApprove" :disabled="selectedRecords.length === 0">
                <el-icon class="mr-1"><CircleCheck /></el-icon> 确认审核 ({{ selectedRecords.length }})
              </el-button>
              <el-button type="warning" size="small" @click="handleBatchCancel" :disabled="selectedRecords.length === 0">
                <el-icon class="mr-1"><CircleClose /></el-icon> 取消审核
              </el-button>
              <el-button size="small" @click="exitAuditMode">
                退出
              </el-button>
           </div>
           <div v-else class="batch-actions">
              <el-button type="primary" size="small" @click="enterAuditMode">
                <el-icon class="mr-1"><Check /></el-icon> 批量审核
              </el-button>
           </div>

           <!-- 日期选择器 -->
           <div class="date-navigator">
              <button @click="changeDate(-1)" class="nav-btn">
                <el-icon><ArrowLeft /></el-icon>
              </button>
              <el-date-picker
                v-model="queryParams.workDate"
                type="date"
                :clearable="false"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                class="date-picker-custom"
                :prefix-icon="Calendar"
                @change="handleQuery"
              />
              <button @click="changeDate(1)" class="nav-btn">
                <el-icon><ArrowRight /></el-icon>
              </button>
           </div>
        </div>
      </header>

      <!-- 内容滚动区 -->
      <div class="content-area" v-loading="loading">
        <div v-if="reportList.length > 0">
          <!-- 日常任务区域 -->
          <div v-if="dailyTasks.length > 0" class="section-container">
            <div class="section-header">
              <span class="title">日常任务</span>
              <span class="count">{{ dailyTasks.length }}</span>
            </div>
            <div class="report-grid">
              <div
                v-for="report in dailyTasks"
                :key="report.recordId"
                class="report-card"
                :class="{'selected': isSelected(report)}"
              >
                <!-- 选择框 -->
                <div v-if="isAuditMode" class="card-checkbox">
                   <el-checkbox
                     :model-value="isSelected(report)"
                     @change="(val) => toggleSelection(report, val)"
                   />
                </div>

                <!-- 操作按钮 -->
                <div class="card-actions">
                  <el-button type="primary" circle size="small" @click.stop="handleEdit(report)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="danger" circle size="small" @click.stop="handleDelete(report)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>

                <!-- 图片区 -->
                <div
                  class="card-image"
                  @click="previewImage(report.imageUrl)"
                >
                  <template v-if="report.imageUrl">
                    <img v-lazy="report.imageUrl" />
                    <div class="hover-overlay"></div>
                  </template>
                  <template v-else>
                    <div class="no-image">
                      <el-icon class="icon"><Picture /></el-icon>
                      <span>无图片</span>
                    </div>
                  </template>

                  <!-- 难度 Badge -->
                  <div
                    v-if="report.difficulty"
                    class="difficulty-badge"
                    :class="getDifficultyClass(report.difficulty)"
                  >
                    {{ getDifficultyText(report.difficulty) }}
                  </div>
                </div>

                <!-- 内容区 -->
                <div class="card-content">
                  <div class="tags">
                    <span class="tag tag-blue">日常任务</span>
                    <span
                       class="tag"
                       :class="report.isApproved === 1 ? 'tag-green' : 'tag-yellow'"
                    >
                      {{ report.isApproved === 1 ? '已审核' : '未审核' }}
                    </span>
                  </div>

                  <div class="info-grid">
                    <div class="info-item" title="客户">
                      <span class="label">客户:</span>
                      <span class="value">{{ report.customer || '-' }}</span>
                    </div>
                    <div class="info-item" title="理单">
                      <span class="label">理单:</span>
                      <span class="value">{{ report.orderType || '-' }}</span>
                    </div>
                    <div class="info-item" title="类型">
                      <span class="label">类型:</span>
                      <span class="value">{{ report.patternType || '-' }}</span>
                    </div>
                    <div class="info-item" title="工艺">
                      <span class="label">工艺:</span>
                      <span class="value">{{ report.processType || '-' }}</span>
                    </div>
                  </div>

                  <div class="note-area">
                    <p>{{ report.remark || '无说明' }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 分割线 -->
          <div v-if="dailyTasks.length > 0 && otherWorks.length > 0" class="section-divider"></div>

          <!-- 其他事项区域 -->
          <div v-if="otherWorks.length > 0" class="section-container">
            <div class="section-header">
              <span class="title">其他事项</span>
              <span class="count">{{ otherWorks.length }}</span>
            </div>
            <div class="report-grid">
              <div
                v-for="report in otherWorks"
                :key="report.recordId"
                class="report-card is-other-work"
                :class="{'selected': isSelected(report)}"
              >
                <!-- 选择框 -->
                <div class="card-checkbox">
                   <el-checkbox
                     :model-value="isSelected(report)"
                     @change="(val) => toggleSelection(report, val)"
                   />
                </div>

                <!-- 操作按钮 -->
                <div class="card-actions">
                  <el-button type="primary" circle size="small" @click.stop="handleEdit(report)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="danger" circle size="small" @click.stop="handleDelete(report)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>

                <!-- 其他工作头部 -->
                <div class="other-work-header">
                   <div class="other-work-icon">
                     <el-icon><Document /></el-icon>
                   </div>
                   <span>其他工作</span>
                </div>

                <!-- 内容区 -->
                <div class="card-content">
                  <div class="tags">
                    <span class="tag tag-purple">其他事项</span>
                    <span
                       class="tag"
                       :class="report.isApproved === 1 ? 'tag-green' : 'tag-yellow'"
                    >
                      {{ report.isApproved === 1 ? '已审核' : '未审核' }}
                    </span>
                  </div>

                  <div class="note-area expanded">
                    <p>{{ report.otherWorkContent }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-state">
          <div class="empty-icon">
             <el-icon><Box /></el-icon>
          </div>
          <p>该日期无上传记录</p>
        </div>
      </div>
    </main>

    <!-- 图片预览模态框 -->
    <transition name="fade">
      <div v-if="previewUrl" class="modal-overlay" @click="closePreview">
        <button class="close-btn" @click="closePreview">
          <el-icon><Close /></el-icon>
        </button>
        <img :src="previewUrl" class="modal-image" @click.stop>
      </div>
    </transition>

    <!-- 编辑弹窗 -->
    <AddTaskDialog
      v-model:visible="showEditTaskDialog"
      :work-date="queryParams.workDate"
      :edit-data="currentEditData"
      @success="handleQuery"
    />

    <AddOtherWorkDialog
      v-model:visible="showEditOtherWorkDialog"
      :work-date="queryParams.workDate"
      :edit-data="currentEditData"
      @success="handleQuery"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, CircleCheck, CircleClose,
  ArrowLeft, ArrowRight, Picture, Check, Close, Box, Calendar,
  Edit, Delete, Document
} from '@element-plus/icons-vue'
import { getDailyReports, batchApprove, cancelApproval } from '@/api/approval'
import { deleteWorkRecord } from '@/api/workRecord'
import { getEmployeeList } from '@/api/employee'
import AddTaskDialog from '@/components/work-report/AddTaskDialog.vue'
import AddOtherWorkDialog from '@/components/work-report/AddOtherWorkDialog.vue'

// 查询参数
const queryParams = ref({
  workDate: new Date().toISOString().split('T')[0],
  employeeId: null,
  isApproved: null
})

// 数据列表
const reportList = ref([])
const employeeList = ref([])
const selectedRecords = ref([])
const loading = ref(false)
const previewUrl = ref(null)
const isAuditMode = ref(false)

// 编辑状态
const showEditTaskDialog = ref(false)
const showEditOtherWorkDialog = ref(false)
const currentEditData = ref(null)

// 当前用户信息
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

// 计算当前选中的员工对象
const currentEmployee = computed(() => {
  return employeeList.value.find(e => e.employeeId === queryParams.value.employeeId)
})

// 计算日常任务和其他事项
const dailyTasks = computed(() => {
  return reportList.value.filter(r => r.isOtherWork === 0)
})

const otherWorks = computed(() => {
  return reportList.value.filter(r => r.isOtherWork === 1)
})

// 加载员工列表（排除系统管理员）
const loadEmployeeList = async () => {
  try {
    const res = await getEmployeeList({ isActive: 1 })
    if (res.code === 200) {
      // 过滤掉角色为 admin 的员工
      employeeList.value = (res.data || []).filter(emp => emp.role !== 'admin')

      // 默认选中第一位员工
      if (employeeList.value.length > 0 && !queryParams.value.employeeId) {
        queryParams.value.employeeId = employeeList.value[0].employeeId
      }
    }
  } catch (error) {
    console.error('查询员工列表失败:', error)
  }
}

// 查询日报列表
const loadReportList = async () => {
  loading.value = true
  try {
    const res = await getDailyReports(queryParams.value)
    if (res.code === 200) {
      reportList.value = res.data || []
      selectedRecords.value = [] // 清空选择
    } else {
      ElMessage.error(res.message || '查询失败')
    }
  } catch (error) {
    console.error('查询日报列表失败:', error)
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 事件处理
const handleQuery = () => {
  loadReportList()
}

const handleEmployeeSelect = (id) => {
  queryParams.value.employeeId = id;
  handleQuery();
}

const changeDate = (days) => {
  const date = new Date(queryParams.value.workDate);
  date.setDate(date.getDate() + days);
  queryParams.value.workDate = date.toISOString().split('T')[0];
  handleQuery();
}

// 批量选择逻辑
const isSelected = (report) => {
  return selectedRecords.value.some(r => r.recordId === report.recordId);
}

const toggleSelection = (report, isChecked) => {
  if (isChecked) {
    selectedRecords.value.push(report);
  } else {
    const index = selectedRecords.value.findIndex(r => r.recordId === report.recordId);
    if (index > -1) selectedRecords.value.splice(index, 1);
  }
}

const enterAuditMode = () => {
  isAuditMode.value = true
  selectedRecords.value = []
}

const exitAuditMode = () => {
  isAuditMode.value = false
  selectedRecords.value = []
}

// 批量审核
const handleBatchApprove = async () => {
  if (selectedRecords.value.length === 0) return;
  try {
    await ElMessageBox.confirm(
      `确定要审核选中的 ${selectedRecords.value.length} 条记录吗？`,
      '确认审核',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const recordIds = selectedRecords.value.map(item => item.recordId)
    const res = await batchApprove({ recordIds, approverId: userInfo.employeeId })
    if (res.code === 200) {
      ElMessage.success('审核成功')
      loadReportList()
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('审核失败')
  }
}

// 取消审核
const handleBatchCancel = async () => {
  if (selectedRecords.value.length === 0) return;
  try {
    await ElMessageBox.confirm(
      `确定要取消选中的 ${selectedRecords.value.length} 条记录的审核吗？`,
      '确认取消',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const recordIds = selectedRecords.value.map(item => item.recordId)
    const res = await cancelApproval({ recordIds })
    if (res.code === 200) {
      ElMessage.success('取消审核成功')
      loadReportList()
    } else {
      ElMessage.error(res.message || '取消审核失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('取消审核失败')
  }
}

// 删除记录
const handleDelete = async (report) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条记录吗？此操作不可恢复。',
      '确认删除',
      { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
    )
    const res = await deleteWorkRecord(report.recordId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadReportList()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

// 编辑记录
const handleEdit = (report) => {
  currentEditData.value = { ...report } // 复制一份数据
  if (report.isOtherWork === 1) {
    showEditOtherWorkDialog.value = true
  } else {
    showEditTaskDialog.value = true
  }
}

// 图片预览
const previewImage = (url) => { if(url) previewUrl.value = url; }
const closePreview = () => { previewUrl.value = null; }

// 辅助函数
const getDifficultyClass = (diff) => {
  if (diff >= 3.0) return 'badge-red';
  if (diff >= 2.0) return 'badge-orange';
  return 'badge-green';
};

const getDifficultyText = (diff) => {
  return Number(diff).toFixed(1);
};

onMounted(async () => {
  await loadEmployeeList()
  loadReportList()
})
</script>

<style scoped lang="scss">
.daily-approval-container {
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
    padding: 1rem;
    border-bottom: 1px solid #f3f4f6;
    h2 {
      font-size: 0.75rem;
      font-weight: 600;
      color: #9ca3af;
      text-transform: uppercase;
      letter-spacing: 0.05em;
    }
  }

  .sidebar-list {
    flex: 1;
    overflow-y: auto;
    padding: 0.5rem;
    display: flex;
    flex-direction: column;
    gap: 0.25rem;
  }

  .employee-item {
    width: 100%;
    display: flex;
    align-items: center;
    gap: 0.75rem;
    padding: 0.625rem;
    border-radius: 0.5rem;
    transition: all 0.2s;
    cursor: pointer;
    border: none;
    background: none;
    color: #6b7280;

    &:hover {
      background-color: #f9fafb;
    }

    &.active {
      background-color: #eff6ff;
      color: #1d4ed8;
      font-weight: 500;
    }

    .avatar {
      width: 2rem;
      height: 2rem;
      border-radius: 9999px;
      background-color: #e5e7eb;
      display: flex;
      align-items: center;
      justify-content: center;
      overflow: hidden;
      font-size: 0.75rem;
      color: #6b7280;
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }

    .name {
      flex: 1;
      text-align: left;
      font-size: 0.875rem;
    }

    .check-icon {
      color: #2563eb;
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
  background-color: rgba(249, 250, 251, 0.5);

  .top-bar {
    background-color: #ffffff;
    border-bottom: 1px solid #e5e7eb;
    padding: 1rem 1.5rem;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
    z-index: 10;
    position: sticky;
    top: 0;

    .header-info {
      .employee-title {
        font-size: 1.25rem;
        font-weight: 700;
        color: #1f2937;
        display: flex;
        align-items: center;
        gap: 0.5rem;

        .position-badge {
          font-size: 0.875rem;
          font-weight: 400;
          color: #9ca3af;
          background-color: #f3f4f6;
          padding: 0.125rem 0.5rem;
          border-radius: 9999px;
        }
      }
      .subtitle {
        font-size: 0.875rem;
        color: #6b7280;
        margin-top: 0.125rem;
      }
    }

    .header-actions {
      display: flex;
      align-items: center;
      gap: 1rem;

      .batch-actions {
        display: flex;
        gap: 0.5rem;
      }

      .date-navigator {
        display: flex;
        align-items: center;
        background-color: #ffffff;
        border: 1px solid #e5e7eb;
        border-radius: 0.5rem;
        padding: 0.25rem;
        box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);

        .nav-btn {
          width: 2rem;
          height: 2rem;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #6b7280;
          border-radius: 0.25rem;
          border: none;
          background: none;
          cursor: pointer;
          transition: background-color 0.2s;

          &:hover {
            background-color: #f9fafb;
            color: #2563eb;
          }
        }

        .date-picker-custom {
          width: 9rem !important;
          :deep(.el-input__wrapper) {
            box-shadow: none !important;
            padding: 0;
            background: transparent;
          }
          :deep(.el-input__inner) {
            text-align: center;
            font-family: monospace;
            font-weight: 500;
            color: #374151;
            height: 2rem;
          }
        }
      }
    }
  }

  .content-area {
    flex: 1;
    overflow-y: auto;
    padding: 1.5rem;

    .section-container {
      margin-bottom: 1rem;
    }

    .section-header {
      display: flex;
      align-items: center;
      margin-bottom: 1rem;
      padding-left: 0.5rem;
      
      .title {
        font-size: 1rem;
        font-weight: 600;
        color: #374151;
        margin-right: 0.5rem;
      }
      
      .count {
        background-color: #f3f4f6;
        color: #6b7280;
        font-size: 0.75rem;
        padding: 0.125rem 0.5rem;
        border-radius: 9999px;
        font-weight: 500;
      }
    }

    .section-divider {
      height: 1px;
      background-color: #e5e7eb;
      margin: 2rem 0;
      position: relative;
      
      &::after {
        content: '';
        position: absolute;
        left: 50%;
        top: 50%;
        transform: translate(-50%, -50%);
        width: 0.5rem;
        height: 0.5rem;
        background-color: #e5e7eb;
        border-radius: 50%;
      }
    }

    .report-grid {
      display: grid;
      grid-template-columns: repeat(1, minmax(0, 1fr));
      gap: 1.5rem;

      @media (min-width: 768px) {
        grid-template-columns: repeat(2, minmax(0, 1fr));
      }
      @media (min-width: 1280px) {
        grid-template-columns: repeat(3, minmax(0, 1fr));
      }
    }

    .report-card {
      background-color: #ffffff;
      border-radius: 0.75rem;
      border: 1px solid #e5e7eb;
      box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
      overflow: hidden;
      display: flex;
      flex-direction: column;
      height: 100%;
      position: relative;
      transition: all 0.3s;

      &:hover {
        box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
        
        .card-actions {
          opacity: 1;
        }
      }

      &.selected {
        box-shadow: 0 0 0 2px #3b82f6;
      }

      &.is-other-work {
        border-color: #e9d5ff;
        background-color: #faf5ff;
      }

      .card-checkbox {
        position: absolute;
        top: 0.5rem;
        left: 0.5rem;
        z-index: 20;
      }

      .card-actions {
        position: absolute;
        top: 0.5rem;
        right: 0.5rem;
        z-index: 20;
        opacity: 0;
        transition: opacity 0.2s;
        display: flex;
        gap: 0.25rem;
      }

      .card-image {
        position: relative;
        background-color: #f3f4f6;
        height: 12rem;
        cursor: zoom-in;
        overflow: hidden;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          transition: transform 0.5s;
        }

        .hover-overlay {
          position: absolute;
          inset: 0;
          background-color: rgba(0, 0, 0, 0);
          transition: background-color 0.3s;
        }

        &:hover {
          img {
            transform: scale(1.05);
          }
          .hover-overlay {
            background-color: rgba(0, 0, 0, 0.1);
          }
        }

        .no-image {
          width: 100%;
          height: 100%;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          color: #9ca3af;
          background-color: #f9fafb;
          .icon {
            font-size: 1.875rem;
            margin-bottom: 0.25rem;
            opacity: 0.5;
          }
          span {
            font-size: 0.625rem;
          }
        }

        .difficulty-badge {
          position: absolute;
          bottom: 0.5rem;
          right: 0.5rem;
          padding: 0.125rem 0.5rem;
          border-radius: 0.25rem;
          font-size: 0.625rem;
          font-weight: 700;
          color: #ffffff;
          box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
          backdrop-filter: blur(12px);
          border: 1px solid rgba(255, 255, 255, 0.2);

          &.badge-red { background-color: #ef4444; }
          &.badge-orange { background-color: #fb923c; }
          &.badge-green { background-color: #10b981; }
        }
      }

      .other-work-header {
        height: 6rem;
        background: linear-gradient(135deg, #e9d5ff 0%, #f3e8ff 100%);
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        color: #7e22ce;
        
        .other-work-icon {
          width: 2.5rem;
          height: 2.5rem;
          background-color: rgba(255, 255, 255, 0.6);
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-bottom: 0.5rem;
          font-size: 1.25rem;
        }
        span {
          font-size: 0.875rem;
          font-weight: 600;
        }
      }

      .card-content {
        flex: 1;
        display: flex;
        flex-direction: column;
        padding: 1rem;

        .tags {
          display: flex;
          gap: 0.375rem;
          margin-bottom: 0.75rem;
          flex-wrap: wrap;

          .tag {
            padding: 0.125rem 0.375rem;
            border-radius: 0.25rem;
            font-size: 0.625rem;
            font-weight: 500;
            border: 1px solid transparent;

            &.tag-gray { background-color: #f9fafb; color: #4b5563; border-color: #f3f4f6; }
            &.tag-blue { background-color: #eff6ff; color: #2563eb; border-color: #dbeafe; }
            &.tag-purple { background-color: #f3e8ff; color: #7e22ce; border-color: #e9d5ff; }
            &.tag-green { background-color: #ecfdf5; color: #059669; border-color: #d1fae5; }
            &.tag-yellow { background-color: #fefce8; color: #ca8a04; border-color: #fef9c3; }
          }
        }

        .info-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 0.5rem;
          margin-bottom: 0.75rem;
          font-size: 0.75rem;
          color: #4b5563;

          .info-item {
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            display: flex;
            align-items: center;
            
            .label {
              color: #9ca3af;
              margin-right: 0.25rem;
              font-size: 0.7rem;
            }
            .value {
              font-weight: 500;
            }
          }
        }

        .note-area {
          margin-top: auto;
          padding-top: 0.5rem;
          border-top: 1px solid #f3f4f6;
          p {
            color: #6b7280;
            font-size: 0.875rem;
            line-height: 1.5;
            overflow: hidden;
            display: -webkit-box;
            -webkit-box-orient: vertical;
            -webkit-line-clamp: 2;
            line-clamp: 2;
          }
          
          &.expanded p {
             -webkit-line-clamp: 5;
             line-clamp: 5;
          }
        }
      }
    }

    .empty-state {
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #9ca3af;
      margin-top: -3rem;

      .empty-icon {
        width: 6rem;
        height: 6rem;
        background-color: #f3f4f6;
        border-radius: 9999px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 1.875rem;
        margin-bottom: 1rem;
        color: #d1d5db;
      }
      p {
        font-size: 1.125rem;
        font-weight: 500;
        color: #6b7280;
      }
    }
  }
}

/* Modal */
.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(0, 0, 0, 0.9);
  backdrop-filter: blur(4px);
  padding: 1rem;

  .close-btn {
    position: absolute;
    top: 1.5rem;
    right: 1.5rem;
    color: rgba(255, 255, 255, 0.7);
    background: none;
    border: none;
    font-size: 1.875rem;
    cursor: pointer;
    transition: color 0.2s;
    &:hover {
      color: #ffffff;
    }
  }

  .modal-image {
    max-width: 100%;
    max-height: 100%;
    border-radius: 0.25rem;
    box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  }
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
