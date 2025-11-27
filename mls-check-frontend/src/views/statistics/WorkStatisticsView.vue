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
          type="primary"
          :icon="Download"
          @click="exportToPDF"
          :loading="exporting"
          class="export-btn"
        >
          导出PDF
        </el-button>
      </div>
    </header>

    <!-- 内容区域 -->
    <div class="content-area" v-loading="loading">
      <div class="stats-card-container">
        <!-- 表头 -->
        <div class="stats-header">
          <div class="col-employee">员工信息</div>
          <div class="col-tasks">总任务数</div>
          <div class="col-difficulty">
            <span>简单</span>
            <span>中等</span>
            <span>困难</span>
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
          <div class="col-action">详情</div>
        </div>

        <!-- 员工列表循环 -->
        <div v-if="statisticsList.length > 0">
          <div v-for="stat in statisticsList" :key="stat.employeeId" class="stats-row-wrapper">
            <!-- 统计行 -->
            <div class="stats-row" @click="toggleExpand(stat.employeeId)" :class="{'expanded': expandedRows.includes(stat.employeeId)}">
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
                        <img :src="report.imageUrl" />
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Calendar, InfoFilled, ArrowDown, List, Picture, Close, Download
} from '@element-plus/icons-vue'
import { getWorkloadStatistics } from '@/api/statistics'
import { getEmployeeList } from '@/api/employee'
import jsPDF from 'jspdf'
import html2canvas from 'html2canvas'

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

// 设置当天
const setToday = () => {
  const today = new Date()
  const todayStr = today.toISOString().split('T')[0]

  queryParams.value.startDate = todayStr
  queryParams.value.endDate = todayStr
  handleQuery()
}

// 设置最近7天
const setLast7Days = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 6) // 包含今天共7天

  queryParams.value.endDate = end.toISOString().split('T')[0]
  queryParams.value.startDate = start.toISOString().split('T')[0]
  handleQuery()
}

// 设置最近30天
const setLast30Days = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 29) // 包含今天共30天

  queryParams.value.endDate = end.toISOString().split('T')[0]
  queryParams.value.startDate = start.toISOString().split('T')[0]
  handleQuery()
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

// 事件处理
const handleQuery = () => {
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

// 导出PDF功能（使用html2canvas解决中文显示问题）
const exportToPDF = async () => {
  if (statisticsList.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }

  exporting.value = true
  try {
    // 临时展开所有行以便截图
    const originalExpandedRows = [...expandedRows.value]
    expandedRows.value = statisticsList.value.map(s => s.employeeId)

    // 等待DOM更新
    await new Promise(resolve => setTimeout(resolve, 500))

    // 创建PDF文档 (A4尺寸)
    const pdf = new jsPDF('p', 'mm', 'a4')
    const pageWidth = pdf.internal.pageSize.getWidth()
    const pageHeight = pdf.internal.pageSize.getHeight()
    const margin = 15
    let currentY = 15

    // ========== 创建标题区域的HTML元素并转换为图片 ==========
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

    // 将标题转换为图片
    const titleCanvas = await html2canvas(titleDiv, {
      scale: 2,
      backgroundColor: '#ffffff',
      logging: false,
      useCORS: true
    })
    const titleImgData = titleCanvas.toDataURL('image/png')
    const titleImgWidth = pageWidth - 2 * margin
    const titleImgHeight = (titleCanvas.height * titleImgWidth) / titleCanvas.width
    pdf.addImage(titleImgData, 'PNG', margin, currentY, titleImgWidth, titleImgHeight)
    currentY += titleImgHeight + 10
    document.body.removeChild(titleDiv)

    // 遍历每个员工的统计数据（优化版：合并HTML减少渲染次数）
    for (let i = 0; i < statisticsList.value.length; i++) {
      const stat = statisticsList.value[i]

      // 检查是否需要新页面
      if (currentY > pageHeight - 80) {
        pdf.addPage()
        currentY = 15
      }

      // ========== 构建员工完整信息的HTML（包括统计表格和详细记录文本） ==========
      let employeeHTML = `
        <h2 style="font-size: 20px; color: #2563eb; margin: 0 0 15px 0; font-weight: bold;">${i + 1}. ${stat.employeeName} (${getRoleName(stat.employeeRole)})</h2>
        <table style="width: 100%; border-collapse: collapse; font-size: 15px; margin-bottom: 15px;">
          <thead>
            <tr style="background-color: #f3f4f6;">
              <th style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold;">总任务数</th>
              <th style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; font-weight: bold;">简单</th>
              <th style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; font-weight: bold;">中等</th>
              <th style="padding: 12px; text-align: center; border: 1px solid #e5e7eb; font-weight: bold;">困难</th>
              <th style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold;">总工作量</th>
              <th style="padding: 12px; text-align: left; border: 1px solid #e5e7eb; font-weight: bold;">日均工作量</th>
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

      // 一次性将员工所有文本信息转换为图片
      const employeeCanvas = await html2canvas(employeeDiv, {
        scale: 2,
        backgroundColor: '#ffffff',
        logging: false,
        useCORS: true
      })
      const employeeImgData = employeeCanvas.toDataURL('image/png')
      const employeeImgWidth = pageWidth - 2 * margin
      const employeeImgHeight = (employeeCanvas.height * employeeImgWidth) / employeeCanvas.width

      // 检查是否需要新页面
      if (currentY + employeeImgHeight > pageHeight - 20) {
        pdf.addPage()
        currentY = 15
      }

      pdf.addImage(employeeImgData, 'PNG', margin, currentY, employeeImgWidth, employeeImgHeight)
      currentY += employeeImgHeight + 5
      document.body.removeChild(employeeDiv)

      // ========== 添加任务图片（网格布局：每行3张） ==========
      if (stat.details && stat.details.length > 0) {
        // 筛选出有图片的记录
        const detailsWithImages = stat.details.filter(d => d.imagePath)

        if (detailsWithImages.length > 0) {
          // 预加载所有图片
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
          const successImages = loadedImages.filter(item => item.success)

          // 按每行3张的方式分组
          const imagesPerRow = 3
          const rowHeight = 75    // 每行高度(mm)，包含图片和文字

          for (let i = 0; i < successImages.length; i += imagesPerRow) {
            const rowImages = successImages.slice(i, i + imagesPerRow)

            // 检查是否需要新页面
            if (currentY + rowHeight > pageHeight - 20) {
              pdf.addPage()
              currentY = 15
            }

            // 创建当前行的HTML（包含图片和详细信息）
            let rowHTML = '<div style="display: flex; gap: 15px; margin-bottom: 10px;">'

            for (let j = 0; j < rowImages.length; j++) {
              const { detail, img } = rowImages[j]
              const imgIndex = i + j + 1

              // 将图片转换为base64（平衡质量和速度）
              const canvas = document.createElement('canvas')
              const maxSize = 400 // 图片最大尺寸(像素) - 平衡质量和速度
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
              ctx.imageSmoothingQuality = 'high'
              ctx.drawImage(img, 0, 0, width, height)

              // 使用JPEG格式，质量0.85（平衡质量和文件大小）
              const imgBase64 = canvas.toDataURL('image/jpeg', 0.85)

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

            // 转换为canvas（平衡质量和速度）
            const rowCanvas = await html2canvas(rowDiv, {
              scale: 2,  // 2倍分辨率（平衡质量和速度）
              backgroundColor: '#ffffff',
              logging: false,
              useCORS: true,
              allowTaint: true,
              imageTimeout: 0
            })
            const rowImgData = rowCanvas.toDataURL('image/png')
            const rowImgWidth = pageWidth - 2 * margin
            const rowImgHeight = (rowCanvas.height * rowImgWidth) / rowCanvas.width

            // 再次检查是否需要新页面
            if (currentY + rowImgHeight > pageHeight - 20) {
              pdf.addPage()
              currentY = 15
            }

            pdf.addImage(rowImgData, 'PNG', margin, currentY, rowImgWidth, rowImgHeight)
            currentY += rowImgHeight + 3
            document.body.removeChild(rowDiv)
          }
        }
      }

      currentY += 8
    }

    // 保存PDF
    const filename = `工时统计_${queryParams.value.startDate}_${queryParams.value.endDate}.pdf`
    pdf.save(filename)

    ElMessage.success('PDF导出成功')

    // 恢复原始展开状态
    expandedRows.value = originalExpandedRows
  } catch (error) {
    console.error('导出PDF失败:', error)
    ElMessage.error('导出PDF失败，请稍后重试')
  } finally {
    exporting.value = false
  }
}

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
  if (diff >= 3.0) return '困难';
  if (diff >= 2.0) return '中等';
  return '简单';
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
  grid-template-columns: 3fr 2fr 4fr 2fr 2fr 1fr;
  padding: 1rem 1.5rem;
  background-color: #f9fafb;
  border-bottom: 1px solid #f3f4f6;
  font-size: 0.75rem;
  font-weight: 600;
  color: #6b7280;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  align-items: center;

  .col-difficulty {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    text-align: center;
  }

  .col-tasks, .col-workload, .col-avg-workload, .col-action {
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

/* Stats Row */
.stats-row-wrapper {
  border-bottom: 1px solid #f3f4f6;
  &:last-child {
    border-bottom: none;
  }
}

.stats-row {
  display: grid;
  grid-template-columns: 3fr 2fr 4fr 2fr 2fr 1fr;
  padding: 1rem 1.5rem;
  align-items: center;
  cursor: pointer;
  transition: background-color 0.2s;

  &:hover {
    background-color: rgba(59, 130, 246, 0.05);
  }

  &.expanded {
    background-color: #f8fafc;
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

.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.expand-enter-active, .expand-leave-active { transition: all 0.3s ease; max-height: 1000px; opacity: 1; overflow: hidden; }
.expand-enter-from, .expand-leave-to { max-height: 0; opacity: 0; }
</style>
