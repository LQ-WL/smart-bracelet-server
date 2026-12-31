const { createApp, ref, reactive, computed, onMounted, onUnmounted, nextTick } = Vue
const { ElMessage, ElMessageBox } = ElementPlus

const apiBaseUrl = '/api'

const app = createApp({
  setup() {
    const isLoggedIn = ref(false)
    const activeMenu = ref('statistics')
    const loading = ref(false)
    const currentUser = ref({ role: 'admin', name: '' })

    const loginForm = reactive({
      username: '',
      password: ''
    })

    const menus = [
      { id: 'statistics', name: '数据统计', icon: '📊', roles: ['admin', 'school_admin', 'teacher'] },
      { id: 'schools', name: '学校管理', icon: '🏫', roles: ['admin'] },
      { id: 'classes', name: '班级管理', icon: '👨‍🏫', roles: ['admin', 'school_admin'] },
      { id: 'students', name: '学生管理', icon: '👨‍🎓', roles: ['admin', 'school_admin', 'teacher'] },
      { id: 'parents', name: '家长管理', icon: '👨‍👩‍👧', roles: ['admin', 'school_admin', 'teacher'] },
      { id: 'devices', name: '设备管理', icon: '📱', roles: ['admin', 'school_admin'] },
      { id: 'health', name: '健康数据', icon: '❤️', roles: ['admin', 'school_admin', 'teacher'] },
      { id: 'alerts', name: '异常预警', icon: '⚠️', roles: ['admin', 'school_admin', 'teacher'] },
      { id: 'users', name: '账号管理', icon: '👤', roles: ['admin'] }
    ]

    const visibleMenus = computed(() => {
      if (!isLoggedIn.value || !currentUser.value.role) return []
      return menus.filter(menu => menu.roles.includes(currentUser.value.role))
    })

    const applyUserInfo = (userData) => {
      isLoggedIn.value = true
      currentUser.value = userData
      currentUser.value.name = userData.name || userData.username || '用户'
      currentUser.value.role = (userData.role || 'admin').toLowerCase()
    }

    const handleLogin = async () => {
      if (!loginForm.username || !loginForm.password) {
        ElMessage.warning('请输入用户名和密码')
        return
      }
      loading.value = true
      try {
        const response = await axios.post(`${apiBaseUrl}/auth/login`, {
          username: loginForm.username,
          password: loginForm.password
        })
        if (response.data.code === 200) {
          applyUserInfo(response.data.data)
          ElMessage.success('登录成功')
        } else {
          ElMessage.error(response.data.message || '登录失败')
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '登录失败，请稍后重试')
      }
      loading.value = false
    }

    const handleLogout = () => {
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await axios.post(`${apiBaseUrl}/auth/logout`)
        } catch (e) {
          console.error(e)
        }
        isLoggedIn.value = false
        currentUser.value = { role: 'admin', name: '' }
        loginForm.username = ''
        loginForm.password = ''
        activeMenu.value = 'statistics'
        ElMessage.success('退出成功')
      }).catch(() => {})
    }

    const restoreSession = async () => {
      try {
        const response = await axios.get(`${apiBaseUrl}/auth/me`)
        if (response.data.code === 200) {
          applyUserInfo(response.data.data)
        }
      } catch (e) {
        isLoggedIn.value = false
      }
    }

    onMounted(restoreSession)

    return {
      isLoggedIn,
      activeMenu,
      loading,
      loginForm,
      menus,
      visibleMenus,
      handleLogin,
      handleLogout,
      currentUser
    }
  },
  template: `
    <div v-if="!isLoggedIn" class="login-container">
      <div class="login-box">
        <div class="login-header">
          <div class="logo-wrapper">
            <span class="logo">💚</span>
          </div>
          <h1>健康智能手环管理后台</h1>
          <p>守护每一个孩子的健康成长</p>
        </div>
        <el-form :model="loginForm" class="login-form">
          <el-form-item label="用户名">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleLogin" :loading="loading" style="width:100%">登录</el-button>
          </el-form-item>
        </el-form>
        <div class="login-tips">
          <p>测试账号：<code>admin</code> / <code>admin</code></p>
          <p>教师：<code>teacher</code> / <code>teacher</code></p>
          <p>学校管理员：<code>school_admin</code> / <code>school123</code></p>
        </div>
      </div>
    </div>
    <div v-else class="main-container">
      <aside class="sidebar">
        <div class="sidebar-header">
          <div class="logo-wrapper">
            <span class="logo">💚</span>
          </div>
          <div class="title-section">
            <span class="title">手环管理后台</span>
            <span class="subtitle">Health Bracelet</span>
          </div>
        </div>
        <el-menu :default-active="activeMenu" class="sidebar-menu">
          <el-menu-item 
            v-for="menu in visibleMenus" 
            :key="menu.id" 
            :index="menu.id"
            @click="activeMenu = menu.id"
          >
            <span class="icon">{{ menu.icon }}</span>
            <span>{{ menu.name }}</span>
          </el-menu-item>
        </el-menu>
      </aside>
      <main class="main-content">
        <header class="header">
          <div class="header-left">
            <span class="menu-toggle">☰</span>
            <span class="welcome">欢迎, {{ currentUser.name }}</span>
          </div>
          <div class="header-right">
            <div class="user-info">
              <div class="user-avatar">{{ currentUser.name.charAt(0).toUpperCase() }}</div>
              <span>{{ currentUser.name }}</span>
            </div>
            <el-button type="text" @click="handleLogout">退出登录</el-button>
          </div>
        </header>
        <div class="content-body">
          <StatisticsPanel v-if="activeMenu === 'statistics'" @navigate="activeMenu = $event" />
          <SchoolPanel v-else-if="activeMenu === 'schools'" />
          <ClassPanel v-else-if="activeMenu === 'classes'" />
          <StudentPanel v-else-if="activeMenu === 'students'" />
          <ParentPanel v-else-if="activeMenu === 'parents'" />
          <DevicePanel v-else-if="activeMenu === 'devices'" />
          <HealthPanel v-else-if="activeMenu === 'health'" />
          <AlertPanel v-else-if="activeMenu === 'alerts'" />
          <UserPanel v-else-if="activeMenu === 'users'" />
        </div>
      </main>
    </div>
  `
})

app.config.globalProperties.$api = axios.create({
  baseURL: apiBaseUrl,
  timeout: 10000
})

app.config.globalProperties.$api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      setTimeout(() => window.location.reload(), 1000)
    } else if (error.response?.status === 403) {
      ElMessage.error(error.response?.data?.message || '没有权限执行该操作')
    } else {
      ElMessage.error(error.response?.data?.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

const StatisticsPanel = {
  setup() {
    const stats = reactive({
      totalStudents: 0,
      totalDevices: 0,
      onlineDevices: 0,
      offlineDevices: 0,
      unprocessedAnomalies: 0,
      highRiskAlerts: 0,
      todayAnomalies: 0
    })

    const loadStats = async () => {
      try {
        const res = await app.config.globalProperties.$api.get('/statistics/overall')
        Object.assign(stats, res.data.data)
      } catch (e) {
        console.error(e)
      }
    }

    let refreshTimer = null
    onMounted(() => {
      loadStats()
      refreshTimer = setInterval(loadStats, 30000)
    })
    onUnmounted(() => {
      if (refreshTimer) clearInterval(refreshTimer)
    })

    const statCards = computed(() => [
      { label: '学生总数', value: stats.totalStudents, type: 'primary', icon: '👨‍🎓' },
      { label: '设备总数', value: stats.totalDevices, type: 'primary', icon: '📱' },
      { label: '在线设备', value: stats.onlineDevices, type: 'success', icon: '🟢' },
      { label: '离线设备', value: stats.offlineDevices, type: 'danger', icon: '🔴' },
      { label: '未处理预警', value: stats.unprocessedAnomalies, type: 'warning', icon: '⚠️' },
      { label: '高危预警', value: stats.highRiskAlerts, type: 'danger', icon: '🔺' }
    ])

    return { stats, statCards }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>📊 数据统计概览</h2>
      </div>
      <div class="stats-grid">
        <div v-for="stat in statCards" :key="stat.label" :class="['stat-card', stat.type]">
          <div class="stat-icon-wrapper">{{ stat.icon }}</div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>
      <div class="quick-actions">
        <el-button type="primary" @click="$emit('navigate', 'health')">查看实时数据</el-button>
        <el-button type="warning" @click="$emit('navigate', 'alerts')">查看异常预警</el-button>
        <el-button type="info" @click="$emit('navigate', 'devices')">设备状态</el-button>
      </div>
    </div>
  `
}

const SchoolPanel = {
  setup() {
    const schools = ref([])
    const loading = ref(false)
    const showForm = ref(false)
    const currentSchool = reactive({
      id: null,
      name: '',
      address: '',
      contactPerson: '',
      contactPhone: ''
    })

    const loadSchools = async () => {
      loading.value = true
      try {
        const res = await app.config.globalProperties.$api.get('/schools')
        schools.value = res.data.data
      } catch (e) {
        console.error(e)
      }
      loading.value = false
    }

    const openAddForm = () => {
      currentSchool.id = null
      currentSchool.name = ''
      currentSchool.address = ''
      currentSchool.contactPerson = ''
      currentSchool.contactPhone = ''
      showForm.value = true
    }

    const openEditForm = (school) => {
      Object.assign(currentSchool, school)
      showForm.value = true
    }

    const saveSchool = async () => {
      if (!currentSchool.name) {
        ElMessage.warning('请输入学校名称')
        return
      }
      try {
        if (currentSchool.id) {
          await app.config.globalProperties.$api.put(`/schools/${currentSchool.id}`, currentSchool)
          ElMessage.success('修改成功')
        } else {
          await app.config.globalProperties.$api.post('/schools', currentSchool)
          ElMessage.success('添加成功')
        }
        showForm.value = false
        loadSchools()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '操作失败')
      }
    }

    const deleteSchool = (id) => {
      ElMessageBox.confirm('确定要删除该学校吗？', '提示', { type: 'warning' }).then(async () => {
        try {
          await app.config.globalProperties.$api.delete(`/schools/${id}`)
          ElMessage.success('删除成功')
          loadSchools()
        } catch (e) {
          ElMessage.error(e.response?.data?.message || '删除失败')
        }
      }).catch(() => {})
    }

    onMounted(loadSchools)

    return { schools, loading, showForm, currentSchool, openAddForm, openEditForm, saveSchool, deleteSchool }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>🏫 学校管理</h2>
        <el-button type="primary" @click="openAddForm">添加学校</el-button>
      </div>
      <el-table :data="schools" v-loading="loading" border>
        <el-table-column prop="name" label="学校名称" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="contactPerson" label="联系人" />
        <el-table-column prop="contactPhone" label="联系电话" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click="openEditForm(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteSchool(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog :title="currentSchool.id ? '编辑学校' : '添加学校'" :visible="showForm">
        <el-form :model="currentSchool" label-width="100px">
          <el-form-item label="学校名称">
            <el-input v-model="currentSchool.name" />
          </el-form-item>
          <el-form-item label="地址">
            <el-input v-model="currentSchool.address" />
          </el-form-item>
          <el-form-item label="联系人">
            <el-input v-model="currentSchool.contactPerson" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="currentSchool.contactPhone" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showForm = false">取消</el-button>
          <el-button type="primary" @click="saveSchool">确定</el-button>
        </template>
      </el-dialog>
    </div>
  `
}

const ClassPanel = {
  setup() {
    const classes = ref([])
    const schools = ref([])
    const loading = ref(false)
    const showForm = ref(false)
    const currentClass = reactive({
      id: null,
      className: '',
      grade: '',
      schoolId: null,
      teacherName: '',
      teacherPhone: ''
    })

    const loadSchools = async () => {
      try {
        const res = await app.config.globalProperties.$api.get('/schools')
        schools.value = res.data.data
      } catch (e) {
        console.error(e)
      }
    }

    const loadClasses = async () => {
      loading.value = true
      try {
        const res = await app.config.globalProperties.$api.get('/classes')
        classes.value = res.data.data
      } catch (e) {
        console.error(e)
      }
      loading.value = false
    }

    const openAddForm = () => {
      currentClass.id = null
      currentClass.className = ''
      currentClass.grade = ''
      currentClass.schoolId = null
      currentClass.teacherName = ''
      currentClass.teacherPhone = ''
      showForm.value = true
    }

    const openEditForm = (cls) => {
      currentClass.id = cls.id
      currentClass.className = cls.className
      currentClass.grade = cls.grade
      currentClass.schoolId = cls.school?.id
      currentClass.teacherName = cls.teacherName
      currentClass.teacherPhone = cls.teacherPhone
      showForm.value = true
    }

    const saveClass = async () => {
      if (!currentClass.className || !currentClass.schoolId) {
        ElMessage.warning('请填写班级名称和所属学校')
        return
      }
      try {
        if (currentClass.id) {
          await app.config.globalProperties.$api.put(`/classes/${currentClass.id}`, currentClass)
          ElMessage.success('修改成功')
        } else {
          await app.config.globalProperties.$api.post(`/classes?schoolId=${currentClass.schoolId}`, currentClass)
          ElMessage.success('添加成功')
        }
        showForm.value = false
        loadClasses()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '操作失败')
      }
    }

    const deleteClass = (id) => {
      ElMessageBox.confirm('确定要删除该班级吗？', '提示', { type: 'warning' }).then(async () => {
        try {
          await app.config.globalProperties.$api.delete(`/classes/${id}`)
          ElMessage.success('删除成功')
          loadClasses()
        } catch (e) {
          ElMessage.error(e.response?.data?.message || '删除失败')
        }
      }).catch(() => {})
    }

    onMounted(() => {
      loadSchools()
      loadClasses()
    })

    return { classes, schools, loading, showForm, currentClass, openAddForm, openEditForm, saveClass, deleteClass }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>👨‍🏫 班级管理</h2>
        <el-button type="primary" @click="openAddForm">添加班级</el-button>
      </div>
      <el-table :data="classes" v-loading="loading" border>
        <el-table-column prop="className" label="班级名称" />
        <el-table-column prop="grade" label="年级" />
        <el-table-column label="所属学校" :formatter="(row) => row.school?.name || ''" />
        <el-table-column prop="teacherName" label="班主任" />
        <el-table-column prop="teacherPhone" label="联系电话" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click="openEditForm(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteClass(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog :title="currentClass.id ? '编辑班级' : '添加班级'" :visible="showForm">
        <el-form :model="currentClass" label-width="100px">
          <el-form-item label="班级名称">
            <el-input v-model="currentClass.className" />
          </el-form-item>
          <el-form-item label="年级">
            <el-input v-model="currentClass.grade" />
          </el-form-item>
          <el-form-item label="所属学校">
            <el-select v-model="currentClass.schoolId">
              <el-option v-for="s in schools" :key="s.id" :label="s.name" :value="s.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="班主任">
            <el-input v-model="currentClass.teacherName" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="currentClass.teacherPhone" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showForm = false">取消</el-button>
          <el-button type="primary" @click="saveClass">确定</el-button>
        </template>
      </el-dialog>
    </div>
  `
}

const StudentPanel = {
  setup() {
    const students = ref([])
    const classes = ref([])
    const loading = ref(false)
    const showForm = ref(false)
    const searchStudentId = ref('')
    const currentStudent = reactive({
      id: null,
      studentId: '',
      name: '',
      gender: '',
      classId: null,
      parentName: '',
      parentPhone: ''
    })

    const loadClasses = async () => {
      try {
        const res = await app.config.globalProperties.$api.get('/classes')
        classes.value = res.data.data
      } catch (e) {
        console.error(e)
      }
    }

    const loadStudents = async () => {
      loading.value = true
      try {
        const res = await app.config.globalProperties.$api.get('/students')
        students.value = res.data.data
      } catch (e) {
        console.error(e)
      }
      loading.value = false
    }

    const searchStudents = async () => {
      if (!searchStudentId.value) {
        loadStudents()
        return
      }
      loading.value = true
      try {
        const res = await app.config.globalProperties.$api.get(`/students/studentId/${searchStudentId.value}`)
        students.value = res.data.data ? [res.data.data] : []
      } catch (e) {
        students.value = []
      }
      loading.value = false
    }

    const openAddForm = () => {
      currentStudent.id = null
      currentStudent.studentId = ''
      currentStudent.name = ''
      currentStudent.gender = ''
      currentStudent.classId = null
      currentStudent.parentName = ''
      currentStudent.parentPhone = ''
      showForm.value = true
    }

    const openEditForm = (student) => {
      currentStudent.id = student.id
      currentStudent.studentId = student.studentId
      currentStudent.name = student.name
      currentStudent.gender = student.gender
      currentStudent.classId = student.classInfo?.id
      currentStudent.parentName = student.parentName
      currentStudent.parentPhone = student.parentPhone
      showForm.value = true
    }

    const saveStudent = async () => {
      if (!currentStudent.studentId || !currentStudent.name || !currentStudent.classId) {
        ElMessage.warning('请填写学号、姓名和班级')
        return
      }
      try {
        if (currentStudent.id) {
          await app.config.globalProperties.$api.put(`/students/${currentStudent.id}`, currentStudent)
          ElMessage.success('修改成功')
        } else {
          await app.config.globalProperties.$api.post('/students', currentStudent)
          ElMessage.success('添加成功')
        }
        showForm.value = false
        loadStudents()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '操作失败')
      }
    }

    const deleteStudent = (id) => {
      ElMessageBox.confirm('确定要删除该学生吗？', '提示', { type: 'warning' }).then(async () => {
        try {
          await app.config.globalProperties.$api.delete(`/students/${id}`)
          ElMessage.success('删除成功')
          loadStudents()
        } catch (e) {
          ElMessage.error(e.response?.data?.message || '删除失败')
        }
      }).catch(() => {})
    }

    onMounted(() => {
      loadClasses()
      loadStudents()
    })

    return { 
      students, classes, loading, showForm, searchStudentId, 
      currentStudent, openAddForm, openEditForm, saveStudent, deleteStudent, searchStudents 
    }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>👨‍🎓 学生管理</h2>
        <el-button type="primary" @click="openAddForm">添加学生</el-button>
      </div>
      <div class="search-bar">
        <el-input 
          v-model="searchStudentId" 
          placeholder="搜索学号" 
          @keyup.enter="searchStudents"
        />
        <el-button @click="searchStudents">搜索</el-button>
        <el-button @click="searchStudentId=''; loadStudents()">重置</el-button>
      </div>
      <el-table :data="students" v-loading="loading" border>
        <el-table-column prop="studentId" label="学号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="gender" label="性别" />
        <el-table-column label="班级" :formatter="(row) => row.classInfo?.className || ''" />
        <el-table-column prop="parentName" label="家长姓名" />
        <el-table-column prop="parentPhone" label="家长电话" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click="openEditForm(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteStudent(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog :title="currentStudent.id ? '编辑学生' : '添加学生'" :visible="showForm">
        <el-form :model="currentStudent" label-width="100px">
          <el-form-item label="学号">
            <el-input v-model="currentStudent.studentId" :disabled="!!currentStudent.id" />
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="currentStudent.name" />
          </el-form-item>
          <el-form-item label="性别">
            <el-select v-model="currentStudent.gender">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
          <el-form-item label="班级">
            <el-select v-model="currentStudent.classId">
              <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="家长姓名">
            <el-input v-model="currentStudent.parentName" />
          </el-form-item>
          <el-form-item label="家长电话">
            <el-input v-model="currentStudent.parentPhone" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showForm = false">取消</el-button>
          <el-button type="primary" @click="saveStudent">确定</el-button>
        </template>
      </el-dialog>
    </div>
  `
}

const ParentPanel = {
  setup() {
    const parents = ref([])
    const students = ref([])
    const loading = ref(false)
    const showForm = ref(false)
    const showBindForm = ref(false)
    const currentParent = reactive({
      id: null,
      name: '',
      phone: '',
      relation: '',
      address: ''
    })
    const bindData = reactive({
      parentId: null,
      studentId: null
    })

    const loadParents = async () => {
      loading.value = true
      try {
        const res = await app.config.globalProperties.$api.get('/parents')
        parents.value = res.data.data
      } catch (e) {
        console.error(e)
      }
      loading.value = false
    }

    const loadStudents = async () => {
      try {
        const res = await app.config.globalProperties.$api.get('/students')
        students.value = res.data.data
      } catch (e) {
        console.error(e)
      }
    }

    const openAddForm = () => {
      currentParent.id = null
      currentParent.name = ''
      currentParent.phone = ''
      currentParent.relation = ''
      currentParent.address = ''
      showForm.value = true
    }

    const openEditForm = (parent) => {
      Object.assign(currentParent, parent)
      showForm.value = true
    }

    const openBindForm = (parentId) => {
      bindData.parentId = parentId
      bindData.studentId = null
      showBindForm.value = true
    }

    const saveParent = async () => {
      if (!currentParent.name || !currentParent.phone) {
        ElMessage.warning('请填写姓名和手机号')
        return
      }
      try {
        if (currentParent.id) {
          await app.config.globalProperties.$api.put(`/parents/${currentParent.id}`, currentParent)
          ElMessage.success('修改成功')
        } else {
          await app.config.globalProperties.$api.post('/parents', currentParent)
          ElMessage.success('添加成功')
        }
        showForm.value = false
        loadParents()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '操作失败')
      }
    }

    const bindStudent = async () => {
      if (!bindData.parentId || !bindData.studentId) {
        ElMessage.warning('请选择学生')
        return
      }
      try {
        await app.config.globalProperties.$api.post(`/parents/${bindData.parentId}/students/${bindData.studentId}`)
        ElMessage.success('绑定成功')
        showBindForm.value = false
        loadParents()
      } catch (e) {
        ElMessage.error('绑定失败')
      }
    }

    const unbindStudent = (parentId, studentId) => {
      ElMessageBox.confirm('确定要解绑吗？', '提示', { type: 'warning' }).then(async () => {
        try {
          await app.config.globalProperties.$api.delete(`/parents/${parentId}/students/${studentId}`)
          ElMessage.success('解绑成功')
          loadParents()
        } catch (e) {
          ElMessage.error(e.response?.data?.message || '解绑失败')
        }
      }).catch(() => {})
    }

    const deleteParent = (id) => {
      ElMessageBox.confirm('确定要删除该家长吗？', '提示', { type: 'warning' }).then(async () => {
        try {
          await app.config.globalProperties.$api.delete(`/parents/${id}`)
          ElMessage.success('删除成功')
          loadParents()
        } catch (e) {
          ElMessage.error(e.response?.data?.message || '删除失败')
        }
      }).catch(() => {})
    }

    onMounted(() => {
      loadParents()
      loadStudents()
    })

    return { 
      parents, students, loading, showForm, showBindForm, 
      currentParent, bindData, openAddForm, openEditForm, openBindForm, 
      saveParent, bindStudent, unbindStudent, deleteParent 
    }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>👨‍👩‍👧 家长管理</h2>
        <el-button type="primary" @click="openAddForm">添加家长</el-button>
      </div>
      <el-table :data="parents" v-loading="loading" border>
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="relation" label="与学生关系" />
        <el-table-column prop="address" label="地址" />
        <el-table-column label="关联学生">
          <template #default="scope">
            <div v-if="scope.row.students?.length">
              <el-tag 
                v-for="s in scope.row.students" 
                :key="s.id" 
                closable 
                @close="unbindStudent(scope.row.id, s.id)"
              >
                {{ s.name }}({{ s.studentId }})
              </el-tag>
            </div>
            <span v-else class="text-gray">未关联</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click="openBindForm(scope.row.id)">绑定学生</el-button>
            <el-button size="small" @click="openEditForm(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteParent(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog :title="currentParent.id ? '编辑家长' : '添加家长'" :visible="showForm">
        <el-form :model="currentParent" label-width="100px">
          <el-form-item label="姓名">
            <el-input v-model="currentParent.name" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="currentParent.phone" :disabled="!!currentParent.id" />
          </el-form-item>
          <el-form-item label="与学生关系">
            <el-select v-model="currentParent.relation">
              <el-option label="父亲" value="父亲" />
              <el-option label="母亲" value="母亲" />
              <el-option label="祖父" value="祖父" />
              <el-option label="祖母" value="祖母" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          <el-form-item label="地址">
            <el-input v-model="currentParent.address" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showForm = false">取消</el-button>
          <el-button type="primary" @click="saveParent">确定</el-button>
        </template>
      </el-dialog>

      <el-dialog title="绑定学生" :visible="showBindForm">
        <el-form :model="bindData" label-width="100px">
          <el-form-item label="选择学生">
            <el-select v-model="bindData.studentId">
              <el-option v-for="s in students" :key="s.id" :label="s.name + '(' + s.studentId + ')'" :value="s.id" />
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showBindForm = false">取消</el-button>
          <el-button type="primary" @click="bindStudent">确定绑定</el-button>
        </template>
      </el-dialog>
    </div>
  `
}

const DevicePanel = {
  setup() {
    const devices = ref([])
    const students = ref([])
    const loading = ref(false)
    const showBindForm = ref(false)
    const currentDevice = reactive({
      deviceId: '',
      studentId: null
    })

    const loadDevices = async () => {
      loading.value = true
      try {
        const res = await app.config.globalProperties.$api.get('/devices')
        devices.value = res.data.data
      } catch (e) {
        console.error(e)
      }
      loading.value = false
    }

    const loadStudents = async () => {
      try {
        const res = await app.config.globalProperties.$api.get('/students')
        students.value = res.data.data
      } catch (e) {
        console.error(e)
      }
    }

    const openBindForm = () => {
      currentDevice.deviceId = ''
      currentDevice.studentId = null
      showBindForm.value = true
    }

    const bindDevice = async () => {
      if (!currentDevice.deviceId || !currentDevice.studentId) {
        ElMessage.warning('请填写设备ID和选择学生')
        return
      }
      try {
        await app.config.globalProperties.$api.post(`/devices/bind?deviceId=${currentDevice.deviceId}&studentId=${currentDevice.studentId}`)
        ElMessage.success('绑定成功')
        showBindForm.value = false
        loadDevices()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '绑定失败')
      }
    }

    const unbindDevice = (deviceId) => {
      ElMessageBox.confirm('确定要解绑该设备吗？', '提示', { type: 'warning' }).then(async () => {
        try {
          await app.config.globalProperties.$api.post(`/devices/unbind?deviceId=${deviceId}`)
          ElMessage.success('解绑成功')
          loadDevices()
        } catch (e) {
          ElMessage.error(e.response?.data?.message || '解绑失败')
        }
      }).catch(() => {})
    }

    const registerDevice = async () => {
      ElMessageBox.prompt('请输入设备ID', '注册设备', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(async ({ value }) => {
        const deviceId = (value || '').trim()
        if (!deviceId) {
          ElMessage.warning('请输入设备ID')
          return
        }
        try {
          await app.config.globalProperties.$api.post('/devices/register', { deviceId })
          ElMessage.success('注册成功')
          loadDevices()
        } catch (e) {
          ElMessage.error(e.response?.data?.message || '注册失败')
        }
      }).catch(() => {})
    }

    let refreshTimer = null
    onMounted(() => {
      loadDevices()
      loadStudents()
      refreshTimer = setInterval(loadDevices, 30000)
    })
    onUnmounted(() => {
      if (refreshTimer) clearInterval(refreshTimer)
    })

    return { 
      devices, students, loading, showBindForm, currentDevice, 
      openBindForm, bindDevice, unbindDevice, registerDevice 
    }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>📱 设备管理</h2>
        <div class="btn-group">
          <el-button type="primary" @click="openBindForm">绑定设备</el-button>
          <el-button type="success" @click="registerDevice">注册设备</el-button>
        </div>
      </div>
      <el-table :data="devices" v-loading="loading" border>
        <el-table-column prop="deviceId" label="设备ID" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="deviceModel" label="设备型号" />
        <el-table-column label="绑定学生">
          <template #default="scope">
            <span v-if="scope.row.student">{{ scope.row.student.name }}({{ scope.row.student.studentId }})</span>
            <span v-else class="text-gray">未绑定</span>
          </template>
        </el-table-column>
        <el-table-column prop="battery" label="电量">
          <template #default="scope">
            <el-progress :percentage="scope.row.battery" :color="scope.row.battery < 20 ? '#F56C6C' : '#67C23A'" :show-text="false" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="在线状态">
          <template #default="scope">
            <span :class="scope.row.status === 'ONLINE' ? 'status-online' : 'status-offline'">
              {{ scope.row.status === 'ONLINE' ? '在线' : '离线' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="lastOnlineTime" label="最后在线时间" />
        <el-table-column prop="bindTime" label="绑定时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <template v-if="scope.row.student">
              <el-button size="small" type="danger" @click="unbindDevice(scope.row.deviceId)">解绑</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog title="绑定设备" :visible="showBindForm">
        <el-form :model="currentDevice" label-width="100px">
          <el-form-item label="设备ID">
            <el-input v-model="currentDevice.deviceId" placeholder="请输入设备ID" />
          </el-form-item>
          <el-form-item label="选择学生">
            <el-select v-model="currentDevice.studentId">
              <el-option v-for="s in students" :key="s.id" :label="s.name + '(' + s.studentId + ')'" :value="s.id" />
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showBindForm = false">取消</el-button>
          <el-button type="primary" @click="bindDevice">确定绑定</el-button>
        </template>
      </el-dialog>
    </div>
  `
}

const HealthPanel = {
  setup() {
    const healthData = ref([])
    const students = ref([])
    const loading = ref(false)
    const selectedStudentId = ref('')
    const showUploadForm = ref(false)
    const uploadData = reactive({
      deviceId: '',
      studentId: '',
      studentName: '',
      heartRate: null,
      temperature: null,
      steps: null,
      battery: null,
      location: ''
    })

    const loadStudents = async () => {
      try {
        const res = await app.config.globalProperties.$api.get('/students')
        students.value = res.data.data
      } catch (e) {
        console.error(e)
      }
    }

    const loadHealthData = async () => {
      loading.value = true
      try {
        if (selectedStudentId.value) {
          const res = await app.config.globalProperties.$api.get(`/health/student/${selectedStudentId.value}/recent?limit=50`)
          healthData.value = res.data.data
        } else {
          const res = await app.config.globalProperties.$api.get('/health/page?page=0&size=50')
          healthData.value = res.data.data
        }
      } catch (e) {
        console.error(e)
      }
      loading.value = false
    }

    const openUploadForm = () => {
      uploadData.deviceId = ''
      uploadData.studentId = ''
      uploadData.studentName = ''
      uploadData.heartRate = null
      uploadData.temperature = null
      uploadData.steps = null
      uploadData.battery = null
      uploadData.location = ''
      showUploadForm.value = true
    }

    const uploadDataSubmit = async () => {
      if (!uploadData.deviceId || !uploadData.studentId) {
        ElMessage.warning('请填写设备ID和学号')
        return
      }
      try {
        await app.config.globalProperties.$api.post('/health/upload', uploadData)
        ElMessage.success('上传成功')
        showUploadForm.value = false
        if (!selectedStudentId.value || selectedStudentId.value === uploadData.studentId) {
          loadHealthData()
        }
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '上传失败')
      }
    }

    const checkAnomaly = (heartRate, temperature) => {
      const anomalies = []
      if (heartRate) {
        if (heartRate > 120 || heartRate < 50) {
          anomalies.push('心率异常')
        }
      }
      if (temperature) {
        if (temperature > 37.5 || temperature < 35.5) {
          anomalies.push('体温异常')
        }
      }
      return anomalies.length ? anomalies.join(',') : '正常'
    }

    const getAnomalyClass = (heartRate, temperature) => {
      if (heartRate && (heartRate > 150 || heartRate < 40)) return 'anomaly-high'
      if (temperature && (temperature > 38.0 || temperature < 35.0)) return 'anomaly-high'
      if (heartRate && (heartRate > 120 || heartRate < 50)) return 'anomaly-medium'
      if (temperature && (temperature > 37.5 || temperature < 35.5)) return 'anomaly-medium'
      return 'anomaly-normal'
    }

    onMounted(() => {
      loadStudents()
      loadHealthData()
    })

    return { 
      healthData, students, loading, selectedStudentId, showUploadForm, uploadData, 
      loadHealthData, openUploadForm, uploadDataSubmit, checkAnomaly, getAnomalyClass 
    }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>❤️ 健康数据</h2>
        <el-button type="primary" @click="openUploadForm">上传数据</el-button>
      </div>
      <div class="search-bar">
        <el-select v-model="selectedStudentId" placeholder="选择学生" @change="loadHealthData">
          <el-option value="" label="全部学生" />
          <el-option v-for="s in students" :key="s.studentId" :label="s.name + '(' + s.studentId + ')'" :value="s.studentId" />
        </el-select>
      </div>
      <el-table v-loading="loading" :data="healthData" border empty-text="暂无健康数据">
        <el-table-column prop="deviceId" label="设备ID" />
        <el-table-column prop="studentId" label="学号" />
        <el-table-column prop="studentName" label="姓名" />
        <el-table-column prop="heartRate" label="心率(bpm)" />
        <el-table-column prop="temperature" label="体温(°C)" />
        <el-table-column prop="steps" label="步数" />
        <el-table-column prop="battery" label="电量(%)" />
        <el-table-column prop="location" label="位置" />
        <el-table-column label="状态">
          <template #default="scope">
            <span :class="getAnomalyClass(scope.row.heartRate, scope.row.temperature)">
              {{ checkAnomaly(scope.row.heartRate, scope.row.temperature) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="dataTime" label="数据时间" />
      </el-table>

      <el-dialog title="上传健康数据" :visible="showUploadForm">
        <el-form :model="uploadData" label-width="100px">
          <el-form-item label="设备ID">
            <el-input v-model="uploadData.deviceId" />
          </el-form-item>
          <el-form-item label="学号">
            <el-input v-model="uploadData.studentId" />
          </el-form-item>
          <el-form-item label="心率">
            <el-input v-model.number="uploadData.heartRate" type="number" />
          </el-form-item>
          <el-form-item label="体温">
            <el-input v-model.number="uploadData.temperature" type="number" step="0.1" />
          </el-form-item>
          <el-form-item label="步数">
            <el-input v-model.number="uploadData.steps" type="number" />
          </el-form-item>
          <el-form-item label="电量">
            <el-input v-model.number="uploadData.battery" type="number" />
          </el-form-item>
          <el-form-item label="位置">
            <el-input v-model="uploadData.location" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showUploadForm = false">取消</el-button>
          <el-button type="primary" @click="uploadDataSubmit">确定上传</el-button>
        </template>
      </el-dialog>
    </div>
  `
}

const AlertPanel = {
  setup() {
    const alerts = ref([])
    const loading = ref(false)
    const filterLevel = ref('all')

    const loadAlerts = async () => {
      loading.value = true
      try {
        if (filterLevel.value === 'all') {
          const res = await app.config.globalProperties.$api.get('/alerts/unprocessed')
          alerts.value = res.data.data
        } else if (filterLevel.value === 'processed') {
          const res = await app.config.globalProperties.$api.get('/alerts/processed')
          alerts.value = res.data.data
        } else {
          const res = await app.config.globalProperties.$api.get(`/alerts/level/${filterLevel.value}`)
          alerts.value = res.data.data
        }
      } catch (e) {
        console.error(e)
      }
      loading.value = false
    }

    const processAlert = (id) => {
      ElMessageBox.prompt('请输入处理备注', '处理预警', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(async ({ value }) => {
        const note = (value || '').trim()
        try {
          await app.config.globalProperties.$api.put(`/alerts/${id}/process?note=${encodeURIComponent(note)}`)
          ElMessage.success('处理成功')
          loadAlerts()
        } catch (e) {
          ElMessage.error('处理失败')
        }
      }).catch(() => {})
    }

    const getLevelClass = (level) => {
      return level === 'HIGH' ? 'alert-high' : 'alert-medium'
    }

    let refreshTimer = null
    onMounted(() => {
      loadAlerts()
      refreshTimer = setInterval(loadAlerts, 30000)
    })
    onUnmounted(() => {
      if (refreshTimer) clearInterval(refreshTimer)
    })

    return { alerts, loading, filterLevel, loadAlerts, processAlert, getLevelClass }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>⚠️ 异常预警</h2>
        <el-select v-model="filterLevel" @change="loadAlerts">
          <el-option value="all" label="全部待处理" />
          <el-option value="processed" label="已处理" />
          <el-option value="HIGH" label="高危" />
          <el-option value="MEDIUM" label="中危" />
        </el-select>
      </div>
      <div class="alert-summary">
        <div class="summary-item">
          <span class="summary-value">{{ alerts.length }}</span>
          <span class="summary-label">当前列表预警</span>
        </div>
        <div class="summary-item alert-high">
          <span class="summary-value">{{ alerts.filter(a => a.alertLevel === 'HIGH').length }}</span>
          <span class="summary-label">高危预警</span>
        </div>
        <div class="summary-item alert-medium">
          <span class="summary-value">{{ alerts.filter(a => a.alertLevel === 'MEDIUM').length }}</span>
          <span class="summary-label">中危预警</span>
        </div>
      </div>
      <el-table v-loading="loading" :data="alerts" border empty-text="暂无异常预警">
        <el-table-column prop="studentId" label="学号" />
        <el-table-column prop="studentName" label="姓名" />
        <el-table-column prop="className" label="班级" />
        <el-table-column prop="alertType" label="预警类型" />
        <el-table-column prop="alertLevel" label="预警级别">
          <template #default="scope">
            <span :class="getLevelClass(scope.row.alertLevel)">
              {{ scope.row.alertLevel === 'HIGH' ? '高危' : '中危' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="alertMessage" label="预警信息" />
        <el-table-column prop="heartRate" label="心率" />
        <el-table-column prop="temperature" label="体温" />
        <el-table-column prop="alertTime" label="预警时间" />
        <el-table-column label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.processed ? 'info' : 'warning'">
              {{ scope.row.processed ? '已处理' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="processedBy" label="处理人" />
        <el-table-column prop="processedTime" label="处理时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button v-if="!scope.row.processed" size="small" type="success" @click="processAlert(scope.row.id)">处理</el-button>
            <span v-else class="processed-text">已完成</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  `
}

const UserPanel = {
  setup() {
    const users = ref([])
    const loading = ref(false)
    const showForm = ref(false)
    const showPasswordForm = ref(false)
    const currentUser = reactive({
      id: null,
      username: '',
      password: '',
      name: '',
      phone: '',
      email: '',
      role: 'admin',
      enabled: true
    })
    const changePasswordData = reactive({
      userId: null,
      password: ''
    })

    const roles = [
      { label: '超级管理员', value: 'admin' },
      { label: '学校管理员', value: 'school_admin' },
      { label: '教师', value: 'teacher' }
    ]

    const loadUsers = async () => {
      loading.value = true
      try {
        const res = await app.config.globalProperties.$api.get('/users')
        users.value = res.data.data
      } catch (e) {
        console.error(e)
      }
      loading.value = false
    }

    const openAddForm = () => {
      currentUser.id = null
      currentUser.username = ''
      currentUser.password = ''
      currentUser.name = ''
      currentUser.phone = ''
      currentUser.email = ''
      currentUser.role = 'admin'
      currentUser.enabled = true
      showForm.value = true
    }

    const openEditForm = (user) => {
      currentUser.id = user.id
      currentUser.username = user.username
      currentUser.password = ''
      currentUser.name = user.name
      currentUser.phone = user.phone
      currentUser.email = user.email
      currentUser.role = user.role
      currentUser.enabled = user.enabled
      showForm.value = true
    }

    const openChangePasswordForm = (userId, username) => {
      changePasswordData.userId = userId
      changePasswordData.password = ''
      showPasswordForm.value = true
    }

    const saveUser = async () => {
      if (!currentUser.username) {
        ElMessage.warning('请输入用户名')
        return
      }
      if (!currentUser.id && !currentUser.password) {
        ElMessage.warning('请输入密码')
        return
      }
      try {
        if (currentUser.id) {
          await app.config.globalProperties.$api.put(`/users/${currentUser.id}`, currentUser)
          ElMessage.success('修改成功')
        } else {
          await app.config.globalProperties.$api.post('/users', currentUser)
          ElMessage.success('添加成功')
        }
        showForm.value = false
        loadUsers()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '操作失败')
      }
    }

    const deleteUser = (id) => {
      ElMessageBox.confirm('确定要删除该用户吗？', '提示', { type: 'warning' }).then(async () => {
        try {
          await app.config.globalProperties.$api.delete(`/users/${id}`)
          ElMessage.success('删除成功')
          loadUsers()
        } catch (e) {
          ElMessage.error(e.response?.data?.message || '删除失败')
        }
      }).catch(() => {})
    }

    const changePassword = async () => {
      if (!changePasswordData.password) {
        ElMessage.warning('请输入新密码')
        return
      }
      try {
        await app.config.globalProperties.$api.put(`/users/${changePasswordData.userId}/password`, { newPassword: changePasswordData.password })
        ElMessage.success('密码修改成功')
        showPasswordForm.value = false
      } catch (e) {
        ElMessage.error('修改失败')
      }
    }

    const toggleEnable = async (user) => {
      try {
        await app.config.globalProperties.$api.put(`/users/${user.id}/toggle`)
        user.enabled = !user.enabled
        ElMessage.success(user.enabled ? '用户已启用' : '用户已禁用')
      } catch (e) {
        ElMessage.error('操作失败')
      }
    }

    const getRoleLabel = (role) => {
      const roleMap = {
        'admin': '超级管理员',
        'school_admin': '学校管理员',
        'teacher': '教师'
      }
      return roleMap[role] || role
    }

    const getRoleClass = (role) => {
      const classMap = {
        'admin': 'role-admin',
        'school_admin': 'role-school',
        'teacher': 'role-teacher'
      }
      return classMap[role] || ''
    }

    onMounted(loadUsers)

    return { 
      users, loading, showForm, showPasswordForm, currentUser, changePasswordData, 
      roles, openAddForm, openEditForm, openChangePasswordForm, saveUser, 
      deleteUser, changePassword, toggleEnable, getRoleLabel, getRoleClass 
    }
  },
  template: `
    <div class="panel">
      <div class="panel-header">
        <h2>👤 账号管理</h2>
        <el-button type="primary" @click="openAddForm">添加账号</el-button>
      </div>
      <el-table :data="users" v-loading="loading" border>
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="name" label="真实姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="role" label="角色">
          <template #default="scope">
            <span :class="getRoleClass(scope.row.role)">
              {{ getRoleLabel(scope.row.role) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="enabled" label="状态">
          <template #default="scope">
            <span :class="scope.row.enabled ? 'status-online' : 'status-offline'">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click="openEditForm(scope.row)">编辑</el-button>
            <el-button size="small" type="info" @click="openChangePasswordForm(scope.row.id, scope.row.username)">修改密码</el-button>
            <el-button size="small" :type="scope.row.enabled ? 'warning' : 'success'" @click="toggleEnable(scope.row)">
              {{ scope.row.enabled ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="deleteUser(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog :title="currentUser.id ? '编辑账号' : '添加账号'" :visible="showForm">
        <el-form :model="currentUser" label-width="100px">
          <el-form-item label="用户名">
            <el-input v-model="currentUser.username" :disabled="!!currentUser.id" />
          </el-form-item>
          <el-form-item label="密码" v-if="!currentUser.id">
            <el-input v-model="currentUser.password" type="password" />
          </el-form-item>
          <el-form-item label="真实姓名">
            <el-input v-model="currentUser.name" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="currentUser.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="currentUser.email" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="currentUser.role">
              <el-option v-for="r in roles" :key="r.value" :label="r.label" :value="r.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-switch v-model="currentUser.enabled" active-text="启用" inactive-text="禁用" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showForm = false">取消</el-button>
          <el-button type="primary" @click="saveUser">确定</el-button>
        </template>
      </el-dialog>

      <el-dialog title="修改密码" :visible="showPasswordForm">
        <el-form :model="changePasswordData" label-width="100px">
          <el-form-item label="新密码">
            <el-input v-model="changePasswordData.password" type="password" placeholder="请输入新密码" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showPasswordForm = false">取消</el-button>
          <el-button type="primary" @click="changePassword">确定修改</el-button>
        </template>
      </el-dialog>
    </div>
  `
}

app.component('StatisticsPanel', StatisticsPanel)
app.component('SchoolPanel', SchoolPanel)
app.component('ClassPanel', ClassPanel)
app.component('StudentPanel', StudentPanel)
app.component('ParentPanel', ParentPanel)
app.component('DevicePanel', DevicePanel)
app.component('HealthPanel', HealthPanel)
app.component('AlertPanel', AlertPanel)
app.component('UserPanel', UserPanel)

app.use(ElementPlus)

app.mount('#app')
