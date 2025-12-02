<template>
  <div class="statistics-container">
    <!-- 顶部工具栏 -->
    <header class="top-bar">
      <div class="header-info">
        <h2 class="page-title">工时与绩效统计</h2>
        <p class="subtitle">查看团队在该时间段内的任务产出概况</p>
      </div>

      <div class="header-actions">
        <div class="date-range-picker">
          <span class="label">统计范围:</span>
          <div class="picker-wrapper">
            <el-date-picker
              v-model="queryParams.startDate"
              type="date"
              :clearable="false"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="date-input"
              :prefix-icon="Calendar"
              @change="handleQuery"
            />
            <span class="separator">至</span>
            <el-date-picker
              v-model="queryParams.endDate"
              type="date"
              :clearable="false"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              class="date-input"
              :prefix-icon="Calendar"
              @change="handleQuery"
            />
          </div>
          <button @click="setToday" class="quick-btn" :class="{ active: isToday }">
            当天
          </button>
          <button @click="setLast7Days" class="quick-btn" :class="{ active: isLast7Days }">
            7天
          </button>
          <button @click="setLast30Days" class="quick-btn" :class="{ active: isLast30Days }">
            30天
          </button>
        </div>

        <!-- 导出PDF按钮 -->
        <el-button
          v-if="!showExportSelection"
          type="primary"
          :icon="Download"
          @click="showExportSelectionMode"
          class="export-btn"
        >
          导出PDF
        </el-button>

        <!-- 导出选择模式下的按钮组 -->
        <div v-else class="export-actions">
          <el-button
            type="success"
            :icon="Download"
            @click="confirmExportToPDF"
            :loading="exporting"
            :disabled="selectedEmployees.length === 0"
          >
            确认导出 ({{ selectedEmployees.length }})
          </el-button>
          <el-button
            @click="cancelExportSelection"
          >
            取消
          </el-button>
        </div>
      </div>
    </header>

    <!-- PDF导出进度条 -->
    <div v-if="exporting" class="export-progress-bar">
      <div class="progress-content">
        <div class="progress-info">
          <span class="progress-text">{{ exportStage }}</span>
          <span class="progress-percentage">{{ exportProgress }}%</span>
        </div>
        <el-progress
          :percentage="exportProgress"
          :stroke-width="8"
          :show-text="false"
          status="success"
        />
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content-area" v-loading="loading">
      <div class="stats-card-container">
        <!-- 表头 -->
        <div class="stats-header" :class="{ 'no-checkbox': !showExportSelection }">
          <div v-if="showExportSelection" class="col-checkbox">
            <el-checkbox
              v-model="isAllSelected"
              :indeterminate="isIndeterminate"
              @change="handleSelectAll"
            />
          </div>
          <div class="col-employee">员工信息</div>
          <div class="col-tasks">总任务数</div>
          <div class="col-difficulty">
            <span>1.0</span>
            <span>2.0</span>
            <span>3.0</span>
          </div>
          <div class="col-workload">
            总工作量
            <el-tooltip content="难度 × 数量的总和" placement="top">
              <el-icon class="info-icon"><InfoFilled /></el-icon>
            </el-tooltip>
          </div>
          <div class="col-avg-workload">
            日均工作量
            <el-tooltip content="总工作量 ÷ 天数" placement="top">
              <el-icon class="info-icon"><InfoFilled /></el-icon>
            </el-tooltip>
          </div>
          <div class="col-other-work">其他工作</div>
          <div class="col-action">详情</div>
        </div>

        <!-- 员工列表循环 -->
        <div v-if="statisticsList.length > 0">
          <div v-for="stat in statisticsList" :key="stat.employeeId" class="stats-row-wrapper">
            <!-- 统计行 -->
            <div class="stats-row" @click="toggleExpand(stat.employeeId)" :class="{'expanded': expandedRows.includes(stat.employeeId), 'no-checkbox': !showExportSelection}">
              <!-- 选择框 -->
              <div v-if="showExportSelection" class="col-checkbox" @click.stop>
                <el-checkbox
                  :model-value="selectedEmployees.includes(stat.employeeId)"
                  @change="(val) => handleSelectEmployee(stat.employeeId, val)"
                />
              </div>

              <!-- 员工信息 -->
              <div class="col-employee">
                <div class="avatar">
                  <img v-if="stat.avatar" :src="stat.avatar" />
                  <span v-else>{{ (stat.employeeName || '').charAt(0) }}</span>
                </div>
                <div class="info">
                  <div class="name">{{ stat.employeeName }}</div>
                  <div class="role">{{ getRoleName(stat.employeeRole) }}</div>
                </div>
              </div>

              <!-- 总任务 -->
              <div class="col-tasks">
                <span class="count">{{ stat.totalTasks }}</span>
                <span class="unit">个</span>
              </div>

              <!-- 难度分布 -->
              <div class="col-difficulty">
                <div class="diff-badge green">{{ stat.diff1Count || 0 }}</div>
                <div class="diff-badge orange">{{ stat.diff2Count || 0 }}</div>
                <div class="diff-badge red">{{ stat.diff3Count || 0 }}</div>
              </div>

              <!-- 总工作量 -->
              <div class="col-workload">
                <div class="workload-badge">{{ stat.totalWorkload.toFixed(1) }}</div>
              </div>

              <!-- 日均工作量 -->
              <div class="col-avg-workload">
                <div class="avg-workload-badge">{{ stat.avgWorkloadPerDay.toFixed(2) }}</div>
              </div>

              <!-- 其他工作 -->
              <div class="col-other-work" @click.stop>
                <el-popover
                  v-if="stat.otherWorkContents"
                  placement="bottom"
                  :width="280"
                  trigger="click"
                >
                  <template #reference>
                    <div class="other-work-trigger">
                      <span class="other-work-preview">{{ getOtherWorkPreview(stat.otherWorkContents) }}</span>
                      <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
                    </div>
                  </template>
                  <div class="other-work-dropdown">
                    <div class="other-work-title">其他工作内容</div>
                    <div class="other-work-list">
                      {{ stat.otherWorkContents }}
                    </div>
                  </div>
                </el-popover>
                <span v-else class="no-other-work">-</span>
              </div>

              <!-- 展开按钮 -->
              <div class="col-action">
                <button class="expand-btn" :class="{'rotated': expandedRows.includes(stat.employeeId)}">
                  <el-icon><ArrowDown /></el-icon>
                </button>
              </div>
            </div>

            <!-- 展开详情区域 -->
            <transition name="expand">
              <div v-if="expandedRows.includes(stat.employeeId)" class="details-panel">
                <div class="details-header">
                  <h4>
                    <el-icon><List /></el-icon>
                    任务明细列表 ({{ queryParams.startDate }} ~ {{ queryParams.endDate }})
                  </h4>
                </div>
                
                <div v-if="stat.details && stat.details.length > 0" class="details-grid">
                  <!-- 复用任务卡片样式 -->
                  <div
                    v-for="report in stat.details"
                    :key="report.recordId"
                    class="detail-card"
                    @click="previewImage(report.imageUrl)"
                  >
                    <!-- 图片区 -->
                    <div class="card-image">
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

                      <!-- 日期标签 -->
                      <div class="date-badge">
                        {{ report.workDate }}
                      </div>
                    </div>

                    <!-- 内容区 -->
                    <div class="card-content">
                      <div class="tags">
                        <span class="tag tag-blue">{{ report.patternType || '未分类' }}</span>
                        <span class="tag tag-purple">{{ report.processType || '普通' }}</span>
                      </div>
                      
                      <div class="info-row">
                        <div class="info-item" title="客户"><span>客:</span> {{ report.customer || '-' }}</div>
                        <div class="info-item" title="理单"><span>理:</span> {{ report.orderType || '-' }}</div>
                      </div>

                      <div class="remark">
                        {{ report.remark || '无说明' }}
                      </div>
                    </div>
                  </div>
                </div>
                <div v-else class="empty-details">
                  此时间段无详细记录
                </div>
              </div>
            </transition>
          </div>
        </div>

        <!-- 汇总行 -->
        <div v-if="statisticsList.length > 0 && summaryData" class="summary-row-wrapper">
          <div class="summary-row no-checkbox">
            <!-- 汇总标识 -->
            <div class="col-employee">
              <div class="avatar">
                <span>Σ</span>
              </div>
              <div class="info">
                <div class="name">汇总</div>
                <div class="role">共 {{ summaryData.employeeCount }} 人</div>
              </div>
            </div>

            <!-- 总任务 -->
            <div class="col-tasks">
              <span class="count">{{ summaryData.totalTasks }}</span>
              <span class="unit">个</span>
            </div>

            <!-- 难度分布 -->
            <div class="col-difficulty">
              <div class="diff-badge green">{{ summaryData.diff1Count }}</div>
              <div class="diff-badge orange">{{ summaryData.diff2Count }}</div>
              <div class="diff-badge red">{{ summaryData.diff3Count }}</div>
            </div>

            <!-- 总工作量 -->
            <div class="col-workload">
              <div class="workload-badge">{{ summaryData.totalWorkload.toFixed(1) }}</div>
            </div>

            <!-- 日均工作量 -->
            <div class="col-avg-workload">
              <div class="avg-workload-badge">{{ summaryData.avgWorkloadPerDay.toFixed(2) }}</div>
            </div>

            <!-- 其他工作占位 -->
            <div class="col-other-work">
              <span class="no-other-work">-</span>
            </div>

            <!-- 占位 -->
            <div class="col-action"></div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-state">
          <el-empty description="暂无统计数据" />
        </div>
      </div>
    </div>

    <!-- 图片预览模态框 -->
    <transition name="fade">
      <div v-if="previewUrl" class="modal-overlay" @click="closePreview">
        <button class="close-btn" @click="closePreview">
          <el-icon><Close /></el-icon>
        </button>
        <img :src="previewUrl" class="modal-image" @click.stop>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Calendar, InfoFilled, ArrowDown, List, Picture, Close, Download
} from '@element-plus/icons-vue'
import { getWorkloadStatistics } from '@/api/statistics'
import { getEmployeeList } from '@/api/employee'
import jsPDF from 'jspdf'
import html2canvas from 'html2canvas'
import { getPDFImageProcessor, cleanupPDFImageProcessor, PDFImageProcessor } from '@/utils/pdfExportHelper'

// ============================================
// 防抖工具函数（避免频繁请求）
// ============================================
const debounce = (fn, delay = 300) => {
  let timer = null
  return (...args) => {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

// 查询参数
const queryParams = ref({
  startDate: '',
  endDate: '',
  employeeId: null
})

// 数据列表
const statisticsList = ref([])
const employeeList = ref([])
const loading = ref(false)
const expandedRows = ref([])
const previewUrl = ref(null)
const exporting = ref(false)
const exportProgress = ref(0) // PDF导出进度（0-100）
const exportStage = ref('') // 当前导出阶段描述
const showExportSelection = ref(false) // 是否显示导出选择模式
const selectedEmployees = ref([]) // 选中的员工ID列表

// 初始化日期（默认当天）
const initDate = () => {
  const today = new Date()
  const todayStr = today.toISOString().split('T')[0]

  queryParams.value.startDate = todayStr
  queryParams.value.endDate = todayStr
}

// 判断当前选择的日期范围
const isToday = computed(() => {
  const today = new Date().toISOString().split('T')[0]
  return queryParams.value.startDate === today && queryParams.value.endDate === today
})

const isLast7Days = computed(() => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 6) // 包含今天共7天

  const endStr = end.toISOString().split('T')[0]
  const startStr = start.toISOString().split('T')[0]

  return queryParams.value.startDate === startStr && queryParams.value.endDate === endStr
})

const isLast30Days = computed(() => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 29) // 包含今天共30天

  const endStr = end.toISOString().split('T')[0]
  const startStr = start.toISOString().split('T')[0]

  return queryParams.value.startDate === startStr && queryParams.value.endDate === endStr
})

// 汇总数据计算
const summaryData = computed(() => {
  if (!statisticsList.value || statisticsList.value.length === 0) {
    return null
  }

  const summary = {
    totalTasks: 0,
    diff1Count: 0,
    diff2Count: 0,
    diff3Count: 0,
    totalWorkload: 0,
    avgWorkloadPerDay: 0,
    employeeCount: statisticsList.value.length
  }

  statisticsList.value.forEach(stat => {
    summary.totalTasks += stat.totalTasks || 0
    summary.diff1Count += stat.diff1Count || 0
    summary.diff2Count += stat.diff2Count || 0
    summary.diff3Count += stat.diff3Count || 0
    summary.totalWorkload += stat.totalWorkload || 0
  })

  // 计算日均工作量（总工作量 / 工作人数）
  if (summary.employeeCount > 0) {
    summary.avgWorkloadPerDay = summary.totalWorkload / summary.employeeCount
  }

  return summary
})

// 获取其他工作预览文本（截取前15个字符）
const getOtherWorkPreview = (content) => {
  if (!content) return ''
  // 取第一行，最多15个字符
  const firstLine = content.split('\n')[0]
  if (firstLine.length > 15) {
    return firstLine.substring(0, 15) + '...'
  }
  return firstLine + (content.includes('\n') ? '...' : '')
}

// 设置当天（使用立即执行，按钮点击是明确意图）
const setToday = () => {
  const today = new Date()
  const todayStr = today.toISOString().split('T')[0]

  queryParams.value.startDate = todayStr
  queryParams.value.endDate = todayStr
  handleQueryImmediate()
}

// 设置最近7天（使用立即执行）
const setLast7Days = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 6) // 包含今天共7天

  queryParams.value.endDate = end.toISOString().split('T')[0]
  queryParams.value.startDate = start.toISOString().split('T')[0]
  handleQueryImmediate()
}

// 设置最近30天（使用立即执行）
const setLast30Days = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 29) // 包含今天共30天

  queryParams.value.endDate = end.toISOString().split('T')[0]
  queryParams.value.startDate = start.toISOString().split('T')[0]
  handleQueryImmediate()
}

// 查询统计数据（排除系统管理员）
const loadStatistics = async () => {
  if (!queryParams.value.startDate || !queryParams.value.endDate) {
    ElMessage.warning('请选择日期范围')
    return
  }

  loading.value = true
  try {
    const res = await getWorkloadStatistics(queryParams.value)
    if (res.code === 200) {
      // 过滤掉角色为 admin 的员工统计数据
      const allData = res.data || []
      statisticsList.value = allData.filter(stat => stat.employeeRole !== 'admin')
      // 默认全选
      selectedEmployees.value = statisticsList.value.map(s => s.employeeId)
    } else {
      ElMessage.error(res.message || '查询失败')
    }
  } catch (error) {
    console.error('查询统计数据失败:', error)
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 加载员工列表（排除系统管理员）
const loadEmployeeList = async () => {
  try {
    const res = await getEmployeeList({ isActive: 1 })
    if (res.code === 200) {
      // 过滤掉角色为 admin 的员工
      employeeList.value = (res.data || []).filter(emp => emp.role !== 'admin')
    }
  } catch (error) {
    console.error('查询员工列表失败:', error)
  }
}

// 事件处理（防抖版本：避免日期快速切换时发送过多请求）
const handleQuery = debounce(() => {
  loadStatistics()
}, 300)

// 立即执行查询（用于按钮点击等需要立即响应的场景）
const handleQueryImmediate = () => {
  loadStatistics()
}

const toggleExpand = (empId) => {
  const idx = expandedRows.value.indexOf(empId)
  if (idx > -1) {
    expandedRows.value.splice(idx, 1)
  } else {
    expandedRows.value.push(empId)
  }
}

const previewImage = (url) => { if(url) previewUrl.value = url; }
const closePreview = () => { previewUrl.value = null; }

// 全选/反选逻辑
const isAllSelected = computed({
  get: () => statisticsList.value.length > 0 && selectedEmployees.value.length === statisticsList.value.length,
  set: (val) => {
    handleSelectAll(val)
  }
})

const isIndeterminate = computed(() => {
  return selectedEmployees.value.length > 0 && selectedEmployees.value.length < statisticsList.value.length
})

const handleSelectAll = (val) => {
  if (val) {
    selectedEmployees.value = statisticsList.value.map(s => s.employeeId)
  } else {
    selectedEmployees.value = []
  }
}

const handleSelectEmployee = (id, val) => {
  if (val) {
    selectedEmployees.value.push(id)
  } else {
    const index = selectedEmployees.value.indexOf(id)
    if (index > -1) {
      selectedEmployees.value.splice(index, 1)
    }
  }
}

// 显示导出选择模式
const showExportSelectionMode = () => {
  if (statisticsList.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  showExportSelection.value = true
  // 默认全选
  selectedEmployees.value = statisticsList.value.map(s => s.employeeId)
}

// 取消导出选择
const cancelExportSelection = () => {
  showExportSelection.value = false
  selectedEmployees.value = []
}

// 确认导出PDF
const confirmExportToPDF = async () => {
  if (selectedEmployees.value.length === 0) {
    ElMessage.warning('请至少选择一个员工')
    return
  }
  await exportToPDF()
  // 导出成功后退出选择模式
  showExportSelection.value = false
}

// 导出PDF功能（Web Worker优化版：图片处理在后台线程，不阻塞主线程）
const exportToPDF = async () => {
  if (statisticsList.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }

  if (selectedEmployees.value.length === 0) {
    ElMessage.warning('请至少选择一名员工进行导出')
    return
  }

  // 检查浏览器支持
  const useWorker = PDFImageProcessor.isSupported()
  if (!useWorker) {
    ElMessage.warning('您的浏览器不支持Web Worker加速，将使用传统方式导出（可能较慢）')
  }

  exporting.value = true
  exportProgress.value = 0
  exportStage.value = '准备导出...'

  // 显示进度提示
  const loadingMsg = ElMessage({
    message: '正在生成PDF，请稍候...',
    type: 'info',
    duration: 0,
    showClose: false
  })

  try {
    // 临时展开所有行以便截图
    const originalExpandedRows = [...expandedRows.value]
    expandedRows.value = statisticsList.value.map(s => s.employeeId)

    // 等待DOM更新（减少等待时间）
    exportStage.value = '渲染页面...'
    exportProgress.value = 5
    await new Promise(resolve => setTimeout(resolve, 300))

    // 创建PDF文档 (A4尺寸)
    const pdf = new jsPDF('p', 'mm', 'a4')
    const pageWidth = pdf.internal.pageSize.getWidth()
    const pageHeight = pdf.internal.pageSize.getHeight()
    const margin = 15
    let currentY = 15

    // ========== 创建标题区域的HTML元素并转换为图片 ==========
    exportStage.value = '生成标题...'
    exportProgress.value = 10

    const titleDiv = document.createElement('div')
    titleDiv.style.cssText = `
      width: 800px;
      padding: 25px;
      background: white;
      font-family: 'Microsoft YaHei', 'SimHei', Arial, sans-serif;
    `
    titleDiv.innerHTML = `
      <h1 style="text-align: center; font-size: 28px; margin: 0 0 18px 0; color: #1e40af; font-weight: bold;">工时与绩效统计报表</h1>
      <p style="text-align: center; font-size: 16px; margin: 0 0 10px 0; color: #555;">统计时间: ${queryParams.value.startDate} 至 ${queryParams.value.endDate}</p>
      <p style="text-align: center; font-size: 14px; margin: 0; color: #888;">导出时间: ${new Date().toLocaleString('zh-CN')}</p>
    `
    document.body.appendChild(titleDiv)

    // 将标题转换为图片（保持高质量）
    const titleCanvas = await html2canvas(titleDiv, {
      scale: 2,  // 使用2倍scale保证清晰度
      backgroundColor: '#ffffff',
      logging: false,
      useCORS: true
    })
    const titleImgData = titleCanvas.toDataURL('image/jpeg', 0.92)  // 使用高质量JPEG
    const titleImgWidth = pageWidth - 2 * margin
    const titleImgHeight = (titleCanvas.height * titleImgWidth) / titleCanvas.width
    pdf.addImage(titleImgData, 'JPEG', margin, currentY, titleImgWidth, titleImgHeight)
    currentY += titleImgHeight + 10
    document.body.removeChild(titleDiv)

    // 遍历每个员工的统计数据（优化版：合并HTML减少渲染次数）
    // 过滤出选中的员工
    const targetList = statisticsList.value.filter(s => selectedEmployees.value.includes(s.employeeId))
    
    for (let i = 0; i < targetList.length; i++) {
      const stat = targetList[i]

      // 检查是否需要新页面
      if (currentY > pageHeight - 80) {
        pdf.addPage()
        currentY = 15
      }

      // ========== 构建员工完整信息的HTML（包括统计表格和详细记录文本） ==========
      // 格式化其他工作内容用于PDF显示
      const otherWorkForPDF = stat.otherWorkContents
        ? stat.otherWorkContents.replace(/\n/g, '<br>')
        : '-'

      let employeeHTML = `
        <h2 style="font-size: 20px; color: #2563eb; margin: 0 0 15px 0; font-weight: bold;">${i + 1}. ${stat.employeeName} (${getRoleName(stat.employeeRole)})</h2>
        <table style="width: 100%; border-collapse: collapse; font-size: 15px; margin-bottom: 15px;">
          <thead>
            <tr style="background-color: #f3f4f6;">
              <th style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold;">总任务数</th>
              <th style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; font-weight: bold;">1.0</th>
              <th style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; font-weight: bold;">2.0</th>
              <th style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; font-weight: bold;">3.0</th>
              <th style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold;">总工作量</th>
              <th style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold;">日均工作量</th>
              <th style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold;">其他工作</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td style="padding: 12px; text-align: left; border: 1px solid #e5e7eb;">${stat.totalTasks} 个</td>
              <td style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; background-color: #dbeafe;">${stat.diff1Count || 0}</td>
              <td style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; background-color: #fed7aa;">${stat.diff2Count || 0}</td>
              <td style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; background-color: #fecaca;">${stat.diff3Count || 0}</td>
              <td style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold; color: #2563eb;">${stat.totalWorkload.toFixed(1)}</td>
              <td style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold; color: #15803d;">${stat.avgWorkloadPerDay.toFixed(2)}</td>
              <td style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-size: 13px; color: #4b5563;">${otherWorkForPDF}</td>
            </tr>
          </tbody>
        </table>
      `

      // 如果有详细记录，只添加标题（图片将单独处理）
      if (stat.details && stat.details.length > 0) {
        employeeHTML += `<p style="font-size: 16px; color: #555; margin: 10px 0 8px 0; font-weight: bold;">详细记录:</p>`
      }

      // 创建包含所有文本信息的DOM元素
      const employeeDiv = document.createElement('div')
      employeeDiv.style.cssText = `
        width: 900px;
        padding: 20px;
        background: white;
        font-family: 'Microsoft YaHei', 'SimHei', Arial, sans-serif;
      `
      employeeDiv.innerHTML = employeeHTML
      document.body.appendChild(employeeDiv)

      // 一次性将员工所有文本信息转换为图片（保持高质量）
      const employeeCanvas = await html2canvas(employeeDiv, {
        scale: 2,  // 使用2倍scale保证文字清晰
        backgroundColor: '#ffffff',
        logging: false,
        useCORS: true
      })
      const employeeImgData = employeeCanvas.toDataURL('image/jpeg', 0.92)  // 使用高质量JPEG
      const employeeImgWidth = pageWidth - 2 * margin
      const employeeImgHeight = (employeeCanvas.height * employeeImgWidth) / employeeCanvas.width

      // 检查是否需要新页面
      if (currentY + employeeImgHeight > pageHeight - 20) {
        pdf.addPage()
        currentY = 15
      }

      pdf.addImage(employeeImgData, 'JPEG', margin, currentY, employeeImgWidth, employeeImgHeight)
      currentY += employeeImgHeight + 5
      document.body.removeChild(employeeDiv)

      // ========== 添加任务图片（使用Web Worker处理） ==========
      if (stat.details && stat.details.length > 0) {
        // 筛选出有图片的记录
        const detailsWithImages = stat.details.filter(d => d.imagePath)

        if (detailsWithImages.length > 0) {
          exportStage.value = `处理 ${stat.employeeName} 的图片...`

          let processedImages = []

          if (useWorker) {
            // 使用Web Worker处理图片（后台线程，不阻塞UI）
            const processor = getPDFImageProcessor()

            // 准备可序列化的数据（只传递必要字段）
            const imageDataList = detailsWithImages.map(detail => ({
              imagePath: detail.imagePath,
              workDate: detail.workDate,
              customer: detail.customer,
              patternType: detail.patternType,
              difficulty: detail.difficulty,
              orderType: detail.orderType
            }))

            processedImages = await processor.processImages(
              imageDataList,
              {
                maxSize: 600,      // 从300提升到600，提高清晰度
                quality: 0.85,     // 从0.75提升到0.85，减少压缩损失
                baseUrl: 'http://localhost:8082'
              },
              (progress) => {
                // 更新进度：15-85%区间分配给图片处理
                const baseProgress = 15
                const progressRange = 70
                const employeeProgress = (targetList.indexOf(stat) / targetList.length) * progressRange
                const imageProgress = (progress.percentage / 100) * (progressRange / targetList.length)
                exportProgress.value = Math.round(baseProgress + employeeProgress + imageProgress)
              }
            )

            // 过滤成功的图片
            processedImages = processedImages.filter(item => item.success)
          } else {
            // 降级方案：使用传统方式加载图片
            const imagePromises = detailsWithImages.map(detail => {
              return new Promise((resolve) => {
                const imgUrl = `http://localhost:8082/api/files/image/${detail.imagePath}`
                const img = new Image()
                img.crossOrigin = 'anonymous'

                img.onload = () => resolve({ detail, img, success: true })
                img.onerror = () => {
                  console.warn(`图片加载失败: ${imgUrl}`)
                  resolve({ detail, img: null, success: false })
                }
                img.src = imgUrl
              })
            })

            const loadedImages = await Promise.all(imagePromises)
            processedImages = loadedImages.filter(item => item.success)
          }

          // 按每行3张的方式分组
          const imagesPerRow = 3
          const rowHeight = 75    // 每行高度(mm)，包含图片和文字

          for (let i = 0; i < processedImages.length; i += imagesPerRow) {
            const rowImages = processedImages.slice(i, i + imagesPerRow)

            // 检查是否需要新页面
            if (currentY + rowHeight > pageHeight - 20) {
              pdf.addPage()
              currentY = 15
            }

            // 创建当前行的HTML（包含图片和详细信息）
            let rowHTML = '<div style="display: flex; gap: 15px; margin-bottom: 10px;">'

            for (let j = 0; j < rowImages.length; j++) {
              const imageItem = rowImages[j]
              const imgIndex = i + j + 1

              // 获取图片base64数据
              let imgBase64
              let detail

              if (useWorker) {
                // Worker已经处理好的base64数据
                imgBase64 = imageItem.base64
                detail = imageItem
              } else {
                // 传统方式：需要手动处理图片
                const { detail: itemDetail, img } = imageItem
                detail = itemDetail

                // 将图片转换为base64（平衡质量和性能）
                const canvas = document.createElement('canvas')
                const maxSize = 600 // 提升到600，保持清晰度
                let width = img.width
                let height = img.height

                // 保持宽高比缩放
                if (width > height) {
                  if (width > maxSize) {
                    height = (maxSize / width) * height
                    width = maxSize
                  }
                } else {
                  if (height > maxSize) {
                    width = (maxSize / height) * width
                    height = maxSize
                  }
                }

                canvas.width = width
                canvas.height = height
                const ctx = canvas.getContext('2d')

                // 使用高质量图像渲染
                ctx.imageSmoothingEnabled = true
                ctx.imageSmoothingQuality = 'high'  // 使用high质量
                ctx.drawImage(img, 0, 0, width, height)

                // 使用JPEG格式，质量0.85（平衡文件大小和清晰度）
                imgBase64 = canvas.toDataURL('image/jpeg', 0.85)
              }

              rowHTML += `
                <div style="flex: 1; text-align: center;">
                  <img src="${imgBase64}" style="width: 100%; height: auto; border: 1px solid #ddd; border-radius: 4px;" />
                  <p style="font-size: 11px; margin: 5px 0 2px 0; color: #333; font-weight: bold;">[${imgIndex}] ${detail.workDate}</p>
                  <p style="font-size: 10px; margin: 2px 0; color: #666;">${detail.customer || '无客户'}</p>
                  <p style="font-size: 10px; margin: 2px 0; color: #666;">${detail.patternType || '无类型'} - 难度:${detail.difficulty}</p>
                </div>
              `
            }

            rowHTML += '</div>'

            // 创建DOM元素并转换为图片
            const rowDiv = document.createElement('div')
            rowDiv.style.cssText = `
              width: 900px;
              padding: 15px;
              background: white;
              font-family: 'Microsoft YaHei', 'SimHei', Arial, sans-serif;
            `
            rowDiv.innerHTML = rowHTML
            document.body.appendChild(rowDiv)

            // 转换为canvas（平衡质量和性能）
            const rowCanvas = await html2canvas(rowDiv, {
              scale: 2,  // 提升到2，保证清晰度
              backgroundColor: '#ffffff',
              logging: false,
              useCORS: true,
              allowTaint: true,
              imageTimeout: 0
            })
            const rowImgData = rowCanvas.toDataURL('image/jpeg', 0.90)  // 提升JPEG质量到0.90
            const rowImgWidth = pageWidth - 2 * margin
            const rowImgHeight = (rowCanvas.height * rowImgWidth) / rowCanvas.width

            // 再次检查是否需要新页面
            if (currentY + rowImgHeight > pageHeight - 20) {
              pdf.addPage()
              currentY = 15
            }

            pdf.addImage(rowImgData, 'JPEG', margin, currentY, rowImgWidth, rowImgHeight)
            currentY += rowImgHeight + 3
            document.body.removeChild(rowDiv)
          }
        }
      }

      currentY += 8
    }

    // 保存PDF
    exportStage.value = '保存文件...'
    exportProgress.value = 95

    const filename = `工时统计_${queryParams.value.startDate}_${queryParams.value.endDate}.pdf`
    pdf.save(filename)

    exportProgress.value = 100

    // 关闭加载提示
    loadingMsg.close()
    ElMessage.success(`PDF导出成功！${useWorker ? '（已使用Web Worker加速）' : ''}`)

    // 恢复原始展开状态
    expandedRows.value = originalExpandedRows
  } catch (error) {
    console.error('导出PDF失败:', error)
    loadingMsg.close()
    ElMessage.error('导出PDF失败，请稍后重试')
  } finally {
    exporting.value = false
    exportProgress.value = 0
    exportStage.value = ''

    // 清理Worker资源（如果使用了）
    if (useWorker) {
      cleanupPDFImageProcessor()
    }
  }
}

// 组件卸载时清理Worker
onBeforeUnmount(() => {
  cleanupPDFImageProcessor()
})

// 辅助函数
const getRoleName = (role) => {
  const map = {
    'admin': '管理员',
    'manager': '主管',
    'employee': '员工'
  }
  return map[role] || '员工'
}

const getDifficultyClass = (diff) => {
  if (diff >= 3.0) return 'badge-red';
  if (diff >= 2.0) return 'badge-orange';
  return 'badge-green';
};

const getDifficultyText = (diff) => {
  return Number(diff).toFixed(1);
};

onMounted(() => {
  initDate()
  loadEmployeeList()
  loadStatistics()
})
</script>

<style scoped lang="scss">
.statistics-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 100px);
  background-color: #f9fafb;
  border-radius: 0.75rem;
  border: 1px solid #e5e7eb;
  overflow: hidden;
}

/* Top Bar */
.top-bar {
  background-color: #ffffff;
  border-bottom: 1px solid #e5e7eb;
  padding: 1rem 1.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
  z-index: 10;

  .header-info {
    .page-title {
      font-size: 1.25rem;
      font-weight: 700;
      color: #1f2937;
      margin-bottom: 0.25rem;
    }
    .subtitle {
      font-size: 0.875rem;
      color: #6b7280;
    }
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 1rem;

    .date-range-picker {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      font-size: 0.875rem;

      .label {
        color: #6b7280;
      }

      .picker-wrapper {
        display: flex;
        align-items: center;
        background-color: #ffffff;
        border: 1px solid #e5e7eb;
        border-radius: 0.5rem;
        padding: 0.25rem;
        box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);

        .separator {
          color: #9ca3af;
          padding: 0 0.5rem;
        }

        .date-input {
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

      .quick-btn {
        color: #2563eb;
        font-weight: 500;
        cursor: pointer;
        padding: 0.5rem 1rem;
        border-radius: 0.375rem;
        transition: all 0.2s;
        border: 1px solid #e5e7eb;
        background: #ffffff;
        font-size: 0.875rem;

        &:hover {
          background-color: #eff6ff;
          border-color: #2563eb;
        }

        &.active {
          background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
          color: #ffffff;
          border-color: #2563eb;
          box-shadow: 0 2px 4px rgba(37, 99, 235, 0.2);
        }
      }
    }

    .export-btn {
      background: linear-gradient(135deg, #10b981 0%, #059669 100%);
      border: none;
      box-shadow: 0 2px 4px rgba(16, 185, 129, 0.3);
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 8px rgba(16, 185, 129, 0.4);
      }

      &:active {
        transform: translateY(0);
      }
    }

    .export-actions {
      display: flex;
      gap: 0.5rem;
      align-items: center;
    }
  }
}

/* PDF导出进度条 */
.export-progress-bar {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border-bottom: 1px solid #bfdbfe;
  padding: 1rem 1.5rem;
  animation: slideDown 0.3s ease-out;

  .progress-content {
    max-width: 600px;
    margin: 0 auto;

    .progress-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 0.5rem;

      .progress-text {
        font-size: 0.875rem;
        color: #1e40af;
        font-weight: 500;
      }

      .progress-percentage {
        font-size: 0.875rem;
        color: #3b82f6;
        font-weight: 600;
        font-family: monospace;
      }
    }
  }
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Content Area */
.content-area {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
  background-color: #f9fafb;
}

.stats-card-container {
  background-color: #ffffff;
  border-radius: 0.75rem;
  border: 1px solid #e5e7eb;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

/* Header Row */
.stats-header {
  display: grid;
  grid-template-columns: 50px 2.5fr 1.5fr 3fr 1.5fr 1.5fr 2.5fr 1fr;
  padding: 1rem 1.5rem;
  background-color: #f9fafb;
  border-bottom: 1px solid #f3f4f6;
  font-size: 0.75rem;
  font-weight: 600;
  color: #6b7280;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  align-items: center;

  /* 没有勾选框时的布局 */
  &.no-checkbox {
    grid-template-columns: 2.5fr 1.5fr 3fr 1.5fr 1.5fr 2.5fr 1fr;
  }

  .col-checkbox {
    display: flex;
    justify-content: center;
  }

  .col-difficulty {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    text-align: center;
  }

  .col-tasks, .col-workload, .col-avg-workload, .col-other-work, .col-action {
    text-align: center;
  }

  .col-workload, .col-avg-workload {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.25rem;
    .info-icon {
      color: #9ca3af;
      cursor: help;
    }
  }
}

/* Summary Row - 汇总行样式 */
.summary-row-wrapper {
  border-top: 2px solid #e5e7eb;
  background-color: #f0f9ff;
}

.summary-row {
  display: grid;
  grid-template-columns: 50px 2.5fr 1.5fr 3fr 1.5fr 1.5fr 2.5fr 1fr;
  padding: 1rem 1.5rem;
  align-items: center;

  &.no-checkbox {
    grid-template-columns: 2.5fr 1.5fr 3fr 1.5fr 1.5fr 2.5fr 1fr;
  }

  .col-employee {
    display: flex;
    align-items: center;
    gap: 0.75rem;
    padding-left: 1rem;

    .avatar {
      width: 2.5rem;
      height: 2.5rem;
      border-radius: 9999px;
      background-color: #3b82f6;
      display: flex;
      align-items: center;
      justify-content: center;
      overflow: hidden;
      color: #fff;
      font-weight: 600;
    }

    .info {
      .name {
        font-weight: 500;
        color: #1f2937;
      }
      .role {
        font-size: 0.75rem;
        color: #6b7280;
      }
    }
  }

  .col-tasks {
    text-align: center;
    .count {
      font-size: 1.125rem;
      font-weight: 700;
      color: #374151;
    }
    .unit {
      font-size: 0.75rem;
      color: #9ca3af;
      margin-left: 0.125rem;
    }
  }

  .col-difficulty {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 0.5rem;
    padding: 0 1rem;

    .diff-badge {
      text-align: center;
      padding: 0.25rem;
      border-radius: 0.25rem;
      font-size: 0.875rem;
      font-weight: 500;

      &.green { background-color: #ecfdf5; color: #059669; border: 1px solid #d1fae5; }
      &.orange { background-color: #fff7ed; color: #ea580c; border: 1px solid #ffedd5; }
      &.red { background-color: #fef2f2; color: #dc2626; border: 1px solid #fee2e2; }
    }
  }

  .col-workload {
    text-align: center;
    .workload-badge {
      display: inline-block;
      padding: 0.25rem 0.75rem;
      background-color: #eff6ff;
      color: #1d4ed8;
      border-radius: 9999px;
      font-weight: 700;
      font-size: 0.875rem;
    }
  }

  .col-avg-workload {
    text-align: center;
    .avg-workload-badge {
      display: inline-block;
      padding: 0.25rem 0.75rem;
      background-color: #f0fdf4;
      color: #15803d;
      border-radius: 9999px;
      font-weight: 700;
      font-size: 0.875rem;
    }
  }

  .col-other-work {
    text-align: center;
    .no-other-work {
      color: #9ca3af;
    }
  }

  .col-action {
    text-align: center;
  }
}

/* Stats Row */
.stats-row-wrapper {
  border-bottom: 1px solid #f3f4f6;
  &:last-child {
    border-bottom: none;
  }
}

.stats-row {
  display: grid;
  grid-template-columns: 50px 2.5fr 1.5fr 3fr 1.5fr 1.5fr 2.5fr 1fr;
  padding: 1rem 1.5rem;
  align-items: center;
  cursor: pointer;
  transition: background-color 0.2s;

  /* 没有勾选框时的布局 */
  &.no-checkbox {
    grid-template-columns: 2.5fr 1.5fr 3fr 1.5fr 1.5fr 2.5fr 1fr;
  }

  &:hover {
    background-color: rgba(59, 130, 246, 0.05);
  }

  &.expanded {
    background-color: #f8fafc;
  }

  .col-checkbox {
    display: flex;
    justify-content: center;
  }

  .col-employee {
    display: flex;
    align-items: center;
    gap: 0.75rem;
    padding-left: 1rem;

    .avatar {
      width: 2.5rem;
      height: 2.5rem;
      border-radius: 9999px;
      background-color: #e5e7eb;
      display: flex;
      align-items: center;
      justify-content: center;
      overflow: hidden;
      color: #6b7280;
      img { width: 100%; height: 100%; object-fit: cover; }
    }

    .info {
      .name {
        font-weight: 500;
        color: #1f2937;
      }
      .role {
        font-size: 0.75rem;
        color: #6b7280;
      }
    }
  }

  .col-tasks {
    text-align: center;
    .count {
      font-size: 1.125rem;
      font-weight: 700;
      color: #374151;
    }
    .unit {
      font-size: 0.75rem;
      color: #9ca3af;
      margin-left: 0.125rem;
    }
  }

  .col-difficulty {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 0.5rem;
    padding: 0 1rem;

    .diff-badge {
      text-align: center;
      padding: 0.25rem;
      border-radius: 0.25rem;
      font-size: 0.875rem;
      font-weight: 500;
      
      &.green { background-color: #ecfdf5; color: #059669; border: 1px solid #d1fae5; }
      &.orange { background-color: #fff7ed; color: #ea580c; border: 1px solid #ffedd5; }
      &.red { background-color: #fef2f2; color: #dc2626; border: 1px solid #fee2e2; }
    }
  }

  .col-workload {
    text-align: center;
    .workload-badge {
      display: inline-block;
      padding: 0.25rem 0.75rem;
      background-color: #eff6ff;
      color: #1d4ed8;
      border-radius: 9999px;
      font-weight: 700;
      font-size: 0.875rem;
    }
  }

  .col-avg-workload {
    text-align: center;
    .avg-workload-badge {
      display: inline-block;
      padding: 0.25rem 0.75rem;
      background-color: #f0fdf4;
      color: #15803d;
      border-radius: 9999px;
      font-weight: 700;
      font-size: 0.875rem;
    }
  }

  .col-other-work {
    text-align: center;
    padding: 0 0.5rem;
    display: flex;
    justify-content: center;
    align-items: center;

    .other-work-trigger {
      display: inline-flex;
      align-items: center;
      gap: 0.25rem;
      padding: 0.25rem 0.5rem;
      background-color: #f0f9ff;
      border: 1px solid #bae6fd;
      border-radius: 4px;
      cursor: pointer;
      transition: all 0.2s;

      &:hover {
        background-color: #e0f2fe;
        border-color: #7dd3fc;
      }

      .other-work-preview {
        font-size: 0.75rem;
        color: #0369a1;
        max-width: 120px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .dropdown-icon {
        font-size: 12px;
        color: #0ea5e9;
      }
    }

    .no-other-work {
      color: #9ca3af;
      font-size: 0.875rem;
    }
  }

  .col-action {
    text-align: center;
    .expand-btn {
      width: 2rem;
      height: 2rem;
      border-radius: 50%;
      border: none;
      background: transparent;
      color: #9ca3af;
      cursor: pointer;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      transition: all 0.3s;

      &:hover {
        background-color: #e5e7eb;
      }

      &.rotated {
        transform: rotate(180deg);
      }
    }
  }
}

/* Details Panel */
.details-panel {
  background-color: #f8fafc;
  border-top: 1px solid #f1f5f9;
  padding: 1.5rem;
  box-shadow: inset 0 2px 4px 0 rgba(0, 0, 0, 0.05);

  .details-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 1rem;
    
    h4 {
      font-size: 0.875rem;
      font-weight: 700;
      color: #374151;
      display: flex;
      align-items: center;
      gap: 0.5rem;
      .el-icon { color: #3b82f6; }
    }
  }

  .details-grid {
    display: grid;
    grid-template-columns: repeat(1, minmax(0, 1fr));
    gap: 1rem;

    @media (min-width: 768px) {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
    @media (min-width: 1024px) {
      grid-template-columns: repeat(3, minmax(0, 1fr));
    }
    @media (min-width: 1280px) {
      grid-template-columns: repeat(4, minmax(0, 1fr));
    }
  }
  
  .empty-details {
    text-align: center;
    padding: 2rem;
    color: #9ca3af;
    font-size: 0.875rem;
  }
}

/* Detail Card (Mini version of Report Card) */
.detail-card {
  background-color: #ffffff;
  border-radius: 0.5rem;
  border: 1px solid #e5e7eb;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: all 0.3s;
  cursor: pointer;

  &:hover {
    box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }

  .card-image {
    position: relative;
    height: 8rem;
    background-color: #f3f4f6;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .hover-overlay {
      position: absolute;
      inset: 0;
      background-color: rgba(0, 0, 0, 0);
      transition: background-color 0.3s;
      &:hover { background-color: rgba(0, 0, 0, 0.1); }
    }

    .no-image {
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #9ca3af;
      .icon { font-size: 1.5rem; margin-bottom: 0.25rem; opacity: 0.5; }
      span { font-size: 0.625rem; }
    }

    .difficulty-badge {
      position: absolute;
      top: 0.5rem;
      right: 0.5rem;
      padding: 0.125rem 0.375rem;
      border-radius: 0.25rem;
      font-size: 0.625rem;
      font-weight: 700;
      color: #ffffff;
      backdrop-filter: blur(4px);
      
      &.badge-red { background-color: rgba(239, 68, 68, 0.9); }
      &.badge-orange { background-color: rgba(251, 146, 60, 0.9); }
      &.badge-green { background-color: rgba(16, 185, 129, 0.9); }
    }

    .date-badge {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      background: linear-gradient(to top, rgba(0,0,0,0.6), transparent);
      padding: 1rem 0.5rem 0.25rem;
      color: white;
      font-size: 0.75rem;
      font-family: monospace;
    }
  }

  .card-content {
    padding: 0.75rem;
    font-size: 0.75rem;

    .tags {
      display: flex;
      gap: 0.25rem;
      margin-bottom: 0.5rem;
      
      .tag {
        padding: 0.125rem 0.375rem;
        border-radius: 0.25rem;
        font-size: 0.625rem;
        font-weight: 500;
        
        &.tag-blue { background-color: #eff6ff; color: #2563eb; }
        &.tag-purple { background-color: #f3e8ff; color: #7e22ce; }
      }
    }

    .info-row {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 0.5rem;
      margin-bottom: 0.5rem;
      color: #4b5563;
      
      .info-item {
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        span { color: #9ca3af; margin-right: 0.125rem; transform: scale(0.9); display: inline-block; }
      }
    }

    .remark {
      color: #6b7280;
      overflow: hidden;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      line-clamp: 2;
      line-height: 1.4;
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
    &:hover { color: #ffffff; }
  }

  .modal-image {
    max-width: 100%;
    max-height: 100%;
    border-radius: 0.25rem;
    box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  }
}

/* 其他工作下拉框样式 */
.other-work-dropdown {
  .other-work-title {
    font-size: 0.75rem;
    font-weight: 600;
    color: #374151;
    padding-bottom: 0.5rem;
    margin-bottom: 0.5rem;
    border-bottom: 1px solid #e5e7eb;
  }

  .other-work-list {
    font-size: 0.8rem;
    color: #4b5563;
    line-height: 1.6;
    white-space: pre-wrap;
    word-break: break-all;
    max-height: 200px;
    overflow-y: auto;

    /* 自定义滚动条 */
    &::-webkit-scrollbar {
      width: 4px;
    }
    &::-webkit-scrollbar-track {
      background: #f1f5f9;
      border-radius: 2px;
    }
    &::-webkit-scrollbar-thumb {
      background: #cbd5e1;
      border-radius: 2px;
    }
    &::-webkit-scrollbar-thumb:hover {
      background: #94a3b8;
    }
  }
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.expand-enter-active, .expand-leave-active { transition: all 0.3s ease; max-height: 1000px; opacity: 1; overflow: hidden; }
.expand-enter-from, .expand-leave-to { max-height: 0; opacity: 0; }
</style>
