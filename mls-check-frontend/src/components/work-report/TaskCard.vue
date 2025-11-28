<script setup>
/**
 * 任务卡片组件
 * 显示单个任务的图片和基本信息
 */
import { computed } from 'vue'

const props = defineProps({
  task: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['click'])

// 图片URL（如果没有图片则使用占位图）
const imageUrl = computed(() => {
  if (props.task.imageUrl) {
    // 开发环境需要加上baseURL
    const baseUrl = import.meta.env.VITE_API_BASE_URL || ''
    return baseUrl + props.task.imageUrl
  }
  return '/placeholder.png'
})

// 难度标签颜色
const difficultyColor = computed(() => {
  const difficulty = props.task.difficulty
  if (!difficulty) return 'info'
  if (difficulty >= 3) return 'danger'
  if (difficulty >= 2) return 'warning'
  return 'success'
})

/**
 * 点击卡片
 */
function handleClick() {
  emit('click', props.task.recordId)
}
</script>

<template>
  <div class="task-card" :class="{ 'is-approved': task.isApproved === 1 }" @click="handleClick">
    <!-- 图片区域 -->
    <div class="card-image">
      <el-image
        :src="imageUrl"
        fit="cover"
        :preview-src-list="[]"
        lazy
      >
        <template #error>
          <div class="image-error">
            <el-icon><Picture /></el-icon>
          </div>
        </template>
      </el-image>

      <!-- 审核状态标签 -->
      <el-tag
        class="approve-tag"
        :type="task.isApproved === 1 ? 'success' : 'warning'"
        size="small"
      >
        {{ task.isApproved === 1 ? '已审核' : '未审核' }}
      </el-tag>

      <!-- 难度标签 -->
      <el-tag
        v-if="task.difficulty"
        class="difficulty-tag"
        :type="difficultyColor"
        size="small"
      >
        {{ Number(task.difficulty).toFixed(1) }}
      </el-tag>
    </div>

    <!-- 信息区域 -->
    <div class="card-info">
      <p class="image-name" :title="task.imageName">
        {{ task.imageName || '未命名' }}
      </p>
      <div class="card-meta">
        <span v-if="task.patternType" class="meta-item">
          {{ task.patternType }}
        </span>
        <span v-if="task.processType" class="meta-item">
          {{ task.processType }}
        </span>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.task-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
  }

  // 已审核状态的卡片样式
  &.is-approved {
    border-color: #67c23a;
    background: linear-gradient(to bottom, #f0f9eb, #fff 30%);
  }
}

.card-image {
  position: relative;
  width: 100%;
  height: 160px;

  .el-image {
    width: 100%;
    height: 100%;
  }

  .image-error {
    width: 100%;
    height: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
    background: #f5f7fa;
    color: #c0c4cc;

    .el-icon {
      font-size: 40px;
    }
  }

  // 审核状态标签（左上角）
  .approve-tag {
    position: absolute;
    top: 8px;
    left: 8px;
  }

  // 难度标签（右上角）
  .difficulty-tag {
    position: absolute;
    top: 8px;
    right: 8px;
  }
}

.card-info {
  padding: 12px;

  .image-name {
    font-size: 14px;
    color: #303133;
    margin: 0 0 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .card-meta {
    display: flex;
    gap: 8px;
    font-size: 12px;
    color: #909399;

    .meta-item {
      padding: 2px 6px;
      background: #f5f7fa;
      border-radius: 2px;
    }
  }
}
</style>

