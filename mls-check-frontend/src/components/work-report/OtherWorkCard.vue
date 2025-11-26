<script setup>
/**
 * 其他工作卡片组件
 * 显示其他工作内容，支持点击查看详情
 */
defineProps({
  work: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['click'])

/**
 * 点击卡片
 */
function handleClick() {
  emit('click')
}
</script>

<template>
  <div class="other-work-card" :class="{ 'is-approved': work.isApproved === 1 }" @click="handleClick">
    <div class="card-icon">
      <el-icon><Memo /></el-icon>
    </div>
    <div class="card-content">
      <p class="work-content">{{ work.otherWorkContent }}</p>
      <span class="work-time">{{ work.createdAt }}</span>
    </div>
    <!-- 审核状态标签 -->
    <el-tag
      class="approve-tag"
      :type="work.isApproved === 1 ? 'success' : 'warning'"
      size="small"
    >
      {{ work.isApproved === 1 ? '已审核' : '未审核' }}
    </el-tag>
    <!-- 点击提示 -->
    <div class="card-action">
      <el-icon><ArrowRight /></el-icon>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.other-work-card {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  border: 2px solid #e4e7ed;
  transition: all 0.3s ease;
  cursor: pointer;

  &:hover {
    border-color: #409eff;
    box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);

    .card-action {
      opacity: 1;
      color: #409eff;
    }
  }

  // 已审核状态的卡片样式
  &.is-approved {
    border-color: #67c23a;
    background: linear-gradient(to right, #f0f9eb, #fff 20%);
  }
}

.approve-tag {
  margin-left: 12px;
  flex-shrink: 0;
}

.card-icon {
  width: 40px;
  height: 40px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #ecf5ff;
  border-radius: 8px;
  margin-right: 16px;
  flex-shrink: 0;

  .el-icon {
    font-size: 20px;
    color: #409eff;
  }
}

.card-content {
  flex: 1;
  min-width: 0;

  .work-content {
    margin: 0 0 8px;
    font-size: 14px;
    color: #303133;
    line-height: 1.6;
  }

  .work-time {
    font-size: 12px;
    color: #909399;
  }
}

.card-action {
  display: flex;
  align-items: center;
  margin-left: 12px;
  opacity: 0.5;
  transition: all 0.3s ease;
  color: #909399;

  .el-icon {
    font-size: 16px;
  }
}
</style>

