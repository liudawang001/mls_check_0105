<template>
  <div class="user-management-container">
    <!-- 顶部工具栏 -->
    <header class="top-bar">
      <div class="header-info">
        <h2 class="page-title">用户账号管理</h2>
        <p class="subtitle">管理系统用户账号与权限配置</p>
      </div>

      <div class="header-actions">
        <div class="search-box">
          <el-input
            v-model="searchQuery"
            placeholder="搜索姓名或账号..."
            :prefix-icon="Search"
            clearable
            @input="handleSearch"
          />
        </div>
        <el-button type="primary" @click="handleAdd">
          <el-icon class="mr-1"><Plus /></el-icon> 新增用户
        </el-button>
        <el-button @click="loadUserList" circle>
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </header>

    <!-- 内容区域 -->
    <div class="content-area" v-loading="loading">
      <div v-if="filteredUserList.length > 0" class="user-grid">
        <div
          v-for="user in filteredUserList"
          :key="user.employeeId"
          class="user-card"
          :class="{ 'is-disabled': user.isActive === 0 }"
        >
          <!-- 卡片头部：头像与状态 -->
          <div class="card-header">
            <div class="avatar-wrapper">
              <el-avatar :size="56" :src="user.avatar" class="user-avatar">
                {{ user.name ? user.name.charAt(0) : 'U' }}
              </el-avatar>
              <div class="status-indicator" :class="user.isActive === 1 ? 'online' : 'offline'"></div>
            </div>
            <div class="role-badge" :class="user.role">
              {{ getRoleName(user.role) }}
            </div>
          </div>

          <!-- 卡片内容：信息 -->
          <div class="card-content">
            <h3 class="user-name">{{ user.name }}</h3>
            <p class="user-account">@{{ user.loginAccount }}</p>
            
            <div class="info-row">
              <span class="label">状态:</span>
              <span class="value" :class="user.isActive === 1 ? 'text-success' : 'text-danger'">
                {{ user.isActive === 1 ? '启用' : '禁用' }}
              </span>
            </div>
            <div class="info-row">
              <span class="label">备注:</span>
              <span class="value remark" :title="user.remark">{{ user.remark || '-' }}</span>
            </div>
          </div>

          <!-- 卡片底部：操作 -->
          <div class="card-actions">
            <el-button type="primary" link @click="handleEdit(user)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button type="danger" link @click="handleDelete(user)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">
           <el-icon><User /></el-icon>
        </div>
        <p>暂无用户数据</p>
        <el-button type="primary" plain size="small" @click="handleAdd" class="mt-4">
          添加第一个用户
        </el-button>
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
      class="user-dialog"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
        class="user-form"
      >
        <el-form-item label="姓名" prop="name">
          <el-input v-model="formData.name" placeholder="请输入真实姓名" />
        </el-form-item>
        
        <el-form-item label="账号" prop="loginAccount">
          <el-input v-model="formData.loginAccount" placeholder="用于登录的账号" />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="formData.password"
            type="password"
            :placeholder="isEdit ? '留空则不修改密码' : '设置登录密码'"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="角色" prop="role">
          <el-select v-model="formData.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="普通员工" value="employee" />
            <el-option label="部门主管" value="manager" />
            <el-option label="系统管理员" value="admin" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态" prop="isActive">
          <el-radio-group v-model="formData.isActive">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="可选填备注信息"
          />
        </el-form-item>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Plus, Refresh, Edit, Delete, Search } from '@element-plus/icons-vue'
import { getEmployeeList, createEmployee, updateEmployee, deleteEmployee } from '@/api/employee'

// 状态管理
const loading = ref(false)
const userList = ref([])
const searchQuery = ref('')
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)

// 表单数据
const formData = reactive({
  employeeId: null,
  name: '',
  loginAccount: '',
  password: '',
  role: 'employee',
  isActive: 1,
  remark: ''
})

// 计算属性
const isEdit = computed(() => !!formData.employeeId)
const dialogTitle = computed(() => isEdit.value ? '编辑用户' : '新增用户')

// 过滤后的用户列表
const filteredUserList = computed(() => {
  if (!searchQuery.value) return userList.value
  const query = searchQuery.value.toLowerCase()
  return userList.value.filter(user => 
    (user.name && user.name.toLowerCase().includes(query)) ||
    (user.loginAccount && user.loginAccount.toLowerCase().includes(query))
  )
})

// 表单验证规则
const formRules = computed(() => ({
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  loginAccount: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [{ required: !isEdit.value, message: '请输入密码', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}))

// 加载用户列表
const loadUserList = async () => {
  loading.value = true
  try {
    // 只查询启用状态的用户（is_active=1），已删除的用户不显示
    const res = await getEmployeeList({ isActive: 1 })
    if (res.code === 200) {
      userList.value = res.data || []
    } else {
      ElMessage.error(res.message || '查询失败')
    }
  } catch (error) {
    console.error('查询用户列表失败:', error)
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  // 实际上由 computed 属性 filteredUserList 自动处理
}

// 辅助函数
const getRoleName = (role) => {
  const map = { employee: '员工', manager: '主管', admin: '管理员' }
  return map[role] || role
}

// 表单操作
const resetForm = () => {
  formData.employeeId = null
  formData.name = ''
  formData.loginAccount = ''
  formData.password = ''
  formData.role = 'employee'
  formData.isActive = 1
  formData.remark = ''
  if (formRef.value) formRef.value.clearValidate()
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(formData, row)
  formData.password = '' // 编辑时不回显密码
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    const submitData = { ...formData }
    if (isEdit.value && !submitData.password) delete submitData.password
    
    submitting.value = true
    try {
      const apiFunc = isEdit.value ? updateEmployee : createEmployee
      const res = await apiFunc(submitData)
      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        loadUserList()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    } finally {
      submitting.value = false
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除用户 "${row.name}" 吗？`,
    '删除确认',
    { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      const res = await deleteEmployee(row.employeeId)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadUserList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadUserList()
})
</script>

<style scoped lang="scss">
.user-management-container {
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

    .search-box {
      width: 240px;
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

.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
}

.user-card {
  background-color: #ffffff;
  border-radius: 0.75rem;
  border: 1px solid #e5e7eb;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
    border-color: #dbeafe;
  }

  &.is-disabled {
    opacity: 0.7;
    background-color: #f3f4f6;
    .user-avatar { filter: grayscale(100%); }
  }

  .card-header {
    padding: 1.5rem;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;

    .avatar-wrapper {
      position: relative;
      .user-avatar {
        background-color: #e5e7eb;
        color: #6b7280;
        font-size: 1.25rem;
        font-weight: 600;
      }
      .status-indicator {
        position: absolute;
        bottom: 2px;
        right: 2px;
        width: 12px;
        height: 12px;
        border-radius: 50%;
        border: 2px solid #ffffff;
        
        &.online { background-color: #10b981; }
        &.offline { background-color: #9ca3af; }
      }
    }

    .role-badge {
      font-size: 0.75rem;
      padding: 0.125rem 0.625rem;
      border-radius: 9999px;
      font-weight: 500;
      text-transform: uppercase;

      &.admin { background-color: #fee2e2; color: #dc2626; }
      &.manager { background-color: #ffedd5; color: #ea580c; }
      &.employee { background-color: #eff6ff; color: #2563eb; }
    }
  }

  .card-content {
    padding: 0 1.5rem 1.5rem;
    flex: 1;

    .user-name {
      font-size: 1.125rem;
      font-weight: 700;
      color: #1f2937;
      margin-bottom: 0.25rem;
    }

    .user-account {
      font-size: 0.875rem;
      color: #6b7280;
      margin-bottom: 1rem;
      font-family: monospace;
    }

    .info-row {
      display: flex;
      justify-content: space-between;
      font-size: 0.875rem;
      margin-bottom: 0.5rem;
      
      .label { color: #9ca3af; }
      .value { 
        color: #4b5563; 
        font-weight: 500;
        
        &.text-success { color: #059669; }
        &.text-danger { color: #dc2626; }
        
        &.remark {
          max-width: 150px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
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
}
</style>
