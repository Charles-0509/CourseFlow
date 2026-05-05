<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { BookOpen, GraduationCap, LogOut, Plus, RefreshCw, Save, Search, Users } from 'lucide-vue-next'
import { api } from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const loading = ref(false)
const active = ref('offerings')
const adminActive = ref('students')
const gradeDialog = ref(false)
const createDialog = ref(false)
const createType = ref('')
const currentSelection = ref(null)
const gradeScore = ref(null)

const roleName = computed(() => ({ ADMIN: '管理员', STUDENT: '学生', TEACHER: '教师' }[auth.user?.role] || '用户'))
const stats = computed(() => {
  const totalSelected = admin.stats.reduce((sum, item) => sum + Number(item.selectedCount || 0), 0)
  const fullCount = admin.offerings.filter((item) => item.remaining === 0).length
  return { courses: admin.courses.length, selected: totalSelected, full: fullCount }
})

const student = reactive({
  query: { courseName: '', teacherName: '', courseType: '', semester: '2025-2026-2' },
  offerings: [],
  selections: []
})

const teacher = reactive({
  offerings: [],
  selectedOffering: null,
  roster: []
})

const admin = reactive({
  departments: [],
  majors: [],
  students: [],
  teachers: [],
  courses: [],
  offerings: [],
  stats: []
})

const createForm = reactive({})
const courseTypes = ['专业必修', '专业选修', '公共基础']
const statuses = ['OPEN', 'CLOSED']

onMounted(refresh)

async function refresh() {
  loading.value = true
  try {
    if (auth.user.role === 'STUDENT') await loadStudent()
    if (auth.user.role === 'TEACHER') await loadTeacher()
    if (auth.user.role === 'ADMIN') await loadAdmin()
  } finally {
    loading.value = false
  }
}

async function loadStudent() {
  const [offerings, selections] = await Promise.all([
    api.student.offerings(student.query),
    api.student.selections()
  ])
  student.offerings = offerings
  student.selections = selections
}

async function searchOfferings() {
  student.offerings = await api.student.offerings(student.query)
}

async function selectCourse(row) {
  await api.student.select(row.offeringId)
  ElMessage.success('选课成功')
  await loadStudent()
}

async function dropCourse(row) {
  await api.student.drop(row.selectionId)
  ElMessage.success('退课成功')
  await loadStudent()
}

async function loadTeacher() {
  teacher.offerings = await api.teacher.offerings()
  if (!teacher.selectedOffering && teacher.offerings.length) teacher.selectedOffering = teacher.offerings[0]
  if (teacher.selectedOffering) await loadRoster(teacher.selectedOffering)
}

async function loadRoster(row) {
  teacher.selectedOffering = row
  teacher.roster = await api.teacher.roster(row.offeringId)
}

function openGrade(row) {
  currentSelection.value = row
  gradeScore.value = row.score
  gradeDialog.value = true
}

async function submitGrade() {
  await api.teacher.grade(currentSelection.value.selectionId, gradeScore.value)
  ElMessage.success('成绩已保存')
  gradeDialog.value = false
  await loadRoster(teacher.selectedOffering)
}

async function loadAdmin() {
  const [departments, majors, students, teachers, courses, offerings, statRows] = await Promise.all([
    api.admin.departments(),
    api.admin.majors(),
    api.admin.students(),
    api.admin.teachers(),
    api.admin.courses(),
    api.admin.offerings(),
    api.admin.stats()
  ])
  Object.assign(admin, { departments, majors, students, teachers, courses, offerings, stats: statRows })
}

function openCreate(type) {
  createType.value = type
  Object.keys(createForm).forEach((key) => delete createForm[key])
  Object.assign(createForm, defaultsFor(type))
  createDialog.value = true
}

function defaultsFor(type) {
  const defaults = {
    department: { name: '' },
    major: { departmentId: admin.departments[0]?.id, name: '' },
    student: { username: '', password: '', studentNo: '', name: '', gender: '男', majorId: admin.majors[0]?.id, grade: '2024', className: '' },
    teacher: { username: '', password: '', teacherNo: '', name: '', gender: '女', title: '讲师', departmentId: admin.departments[0]?.id },
    course: { courseCode: '', name: '', credit: 2.0, courseType: '专业选修', description: '' },
    offering: { courseId: admin.courses[0]?.id, teacherId: admin.teachers[0]?.id, semester: '2025-2026-2', capacity: 40, classTime: '', location: '', status: 'OPEN' }
  }
  return defaults[type]
}

async function submitCreate() {
  const actions = {
    department: api.admin.createDepartment,
    major: api.admin.createMajor,
    student: api.admin.createStudent,
    teacher: api.admin.createTeacher,
    course: api.admin.createCourse,
    offering: api.admin.createOffering
  }
  await actions[createType.value]({ ...createForm })
  ElMessage.success('已新增')
  createDialog.value = false
  await loadAdmin()
}

function canSelect(row) {
  return row.status === 'OPEN' && row.remaining > 0
}
</script>

<template>
  <div class="page">
    <header class="topbar">
      <div class="brand">
        <span class="brand-mark">选</span>
        <span>学生选课管理系统</span>
      </div>
      <div class="nav-pills">
        <button class="pill soft">{{ roleName }} · {{ auth.user.displayName }}</button>
        <button class="pill" @click="refresh"><RefreshCw :size="15" />刷新</button>
        <button class="pill primary" @click="auth.logout"><LogOut :size="15" />退出</button>
      </div>
    </header>

    <main class="main" v-loading="loading">
      <template v-if="auth.user.role === 'STUDENT'">
        <div class="section-head">
          <h1 class="section-title">学生工作台</h1>
          <div class="nav-pills">
            <button class="pill" :class="{ active: active === 'offerings' }" @click="active = 'offerings'"><Search :size="15" />可选课程</button>
            <button class="pill" :class="{ active: active === 'selected' }" @click="active = 'selected'"><BookOpen :size="15" />我的课程</button>
          </div>
        </div>

        <section v-if="active === 'offerings'" class="panel">
          <div class="toolbar">
            <el-input v-model="student.query.courseName" placeholder="课程名" style="width: 180px" />
            <el-input v-model="student.query.teacherName" placeholder="教师" style="width: 160px" />
            <el-select v-model="student.query.courseType" clearable placeholder="类型" style="width: 160px">
              <el-option v-for="type in courseTypes" :key="type" :label="type" :value="type" />
            </el-select>
            <el-input v-model="student.query.semester" placeholder="学期" style="width: 170px" />
            <el-button type="primary" @click="searchOfferings"><Search :size="15" />查询</el-button>
          </div>
          <el-table :data="student.offerings" border>
            <el-table-column prop="courseCode" label="编号" width="100" />
            <el-table-column prop="courseName" label="课程" min-width="160" />
            <el-table-column prop="teacherName" label="教师" width="100" />
            <el-table-column prop="credit" label="学分" width="80" />
            <el-table-column prop="courseType" label="类型" width="110" />
            <el-table-column prop="classTime" label="时间" min-width="130" />
            <el-table-column prop="location" label="地点" width="120" />
            <el-table-column label="名额" width="110">
              <template #default="{ row }">{{ row.selectedCount }}/{{ row.capacity }}</template>
            </el-table-column>
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" :disabled="!canSelect(row)" @click="selectCourse(row)">选课</el-button>
              </template>
            </el-table-column>
          </el-table>
        </section>

        <section v-else class="panel">
          <el-table :data="student.selections" border>
            <el-table-column prop="courseCode" label="编号" width="100" />
            <el-table-column prop="courseName" label="课程" min-width="160" />
            <el-table-column prop="teacherName" label="教师" width="100" />
            <el-table-column prop="semester" label="学期" width="130" />
            <el-table-column prop="classTime" label="时间" min-width="130" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column prop="score" label="成绩" width="90" />
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button size="small" :disabled="row.status !== 'SELECTED' || row.score !== null" @click="dropCourse(row)">退课</el-button>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </template>

      <template v-else-if="auth.user.role === 'TEACHER'">
        <div class="section-head">
          <h1 class="section-title">教师工作台</h1>
          <button class="pill active"><GraduationCap :size="15" />成绩管理</button>
        </div>
        <section class="panel">
          <div class="toolbar">
            <el-button v-for="item in teacher.offerings" :key="item.offeringId" :type="teacher.selectedOffering?.offeringId === item.offeringId ? 'primary' : ''" @click="loadRoster(item)">
              {{ item.courseName }}
            </el-button>
          </div>
          <el-table :data="teacher.roster" border>
            <el-table-column prop="studentNo" label="学号" width="120" />
            <el-table-column prop="studentName" label="姓名" width="120" />
            <el-table-column prop="courseName" label="课程" min-width="160" />
            <el-table-column prop="score" label="成绩" width="100" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="openGrade(row)"><Save :size="14" />录入</el-button>
              </template>
            </el-table-column>
          </el-table>
        </section>
      </template>

      <template v-else>
        <div class="section-head">
          <h1 class="section-title">管理工作台</h1>
          <div class="nav-pills">
            <button class="pill" :class="{ active: adminActive === 'students' }" @click="adminActive = 'students'"><Users :size="15" />学生</button>
            <button class="pill" :class="{ active: adminActive === 'teachers' }" @click="adminActive = 'teachers'">教师</button>
            <button class="pill" :class="{ active: adminActive === 'courses' }" @click="adminActive = 'courses'">课程</button>
            <button class="pill" :class="{ active: adminActive === 'offerings' }" @click="adminActive = 'offerings'">开课</button>
            <button class="pill" :class="{ active: adminActive === 'base' }" @click="adminActive = 'base'">基础</button>
          </div>
        </div>

        <div class="stat-grid">
          <div class="stat"><strong>{{ stats.courses }}</strong><span>课程总数</span></div>
          <div class="stat"><strong>{{ stats.selected }}</strong><span>当前选课人次</span></div>
          <div class="stat"><strong>{{ stats.full }}</strong><span>满员课程</span></div>
        </div>

        <section class="panel">
          <div class="toolbar">
            <el-button v-if="adminActive === 'students'" type="primary" @click="openCreate('student')"><Plus :size="15" />新增学生</el-button>
            <el-button v-if="adminActive === 'teachers'" type="primary" @click="openCreate('teacher')"><Plus :size="15" />新增教师</el-button>
            <el-button v-if="adminActive === 'courses'" type="primary" @click="openCreate('course')"><Plus :size="15" />新增课程</el-button>
            <el-button v-if="adminActive === 'offerings'" type="primary" @click="openCreate('offering')"><Plus :size="15" />新增开课</el-button>
            <el-button v-if="adminActive === 'base'" @click="openCreate('department')"><Plus :size="15" />院系</el-button>
            <el-button v-if="adminActive === 'base'" @click="openCreate('major')"><Plus :size="15" />专业</el-button>
          </div>

          <el-table v-if="adminActive === 'students'" :data="admin.students" border>
            <el-table-column prop="studentNo" label="学号" width="120" />
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="gender" label="性别" width="80" />
            <el-table-column prop="grade" label="年级" width="100" />
            <el-table-column prop="className" label="班级" min-width="140" />
          </el-table>

          <el-table v-if="adminActive === 'teachers'" :data="admin.teachers" border>
            <el-table-column prop="teacherNo" label="工号" width="120" />
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="gender" label="性别" width="80" />
            <el-table-column prop="title" label="职称" min-width="120" />
          </el-table>

          <el-table v-if="adminActive === 'courses'" :data="admin.courses" border>
            <el-table-column prop="courseCode" label="编号" width="120" />
            <el-table-column prop="name" label="课程" min-width="180" />
            <el-table-column prop="credit" label="学分" width="90" />
            <el-table-column prop="courseType" label="类型" width="120" />
            <el-table-column prop="description" label="说明" min-width="220" />
          </el-table>

          <el-table v-if="adminActive === 'offerings'" :data="admin.offerings" border>
            <el-table-column prop="courseName" label="课程" min-width="160" />
            <el-table-column prop="teacherName" label="教师" width="110" />
            <el-table-column prop="semester" label="学期" width="130" />
            <el-table-column prop="classTime" label="时间" min-width="130" />
            <el-table-column prop="location" label="地点" width="130" />
            <el-table-column label="容量" width="110"><template #default="{ row }">{{ row.selectedCount }}/{{ row.capacity }}</template></el-table-column>
            <el-table-column prop="status" label="状态" width="90" />
          </el-table>

          <div v-if="adminActive === 'base'" style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px">
            <el-table :data="admin.departments" border><el-table-column prop="name" label="院系" /></el-table>
            <el-table :data="admin.majors" border><el-table-column prop="name" label="专业" /><el-table-column prop="departmentId" label="院系ID" width="90" /></el-table>
          </div>
        </section>

        <section class="panel" style="margin-top: 24px">
          <h2 style="font-size: 20px; font-weight: 500; margin: 0 0 16px">选课统计</h2>
          <el-table :data="admin.stats" border>
            <el-table-column prop="courseName" label="课程" min-width="160" />
            <el-table-column prop="teacherName" label="教师" width="110" />
            <el-table-column prop="semester" label="学期" width="130" />
            <el-table-column prop="selectedCount" label="人数" width="90" />
            <el-table-column prop="capacity" label="容量" width="90" />
            <el-table-column prop="averageScore" label="平均分" width="100" />
          </el-table>
        </section>
      </template>
    </main>

    <el-dialog v-model="gradeDialog" title="录入成绩" width="360px">
      <el-input-number v-model="gradeScore" :min="0" :max="100" :precision="2" style="width: 100%" />
      <template #footer>
        <el-button @click="gradeDialog = false">取消</el-button>
        <el-button type="primary" @click="submitGrade">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="createDialog" title="新增数据" width="520px">
      <el-form label-position="top">
        <template v-if="createType === 'department'">
          <el-form-item label="院系名称"><el-input v-model="createForm.name" /></el-form-item>
        </template>
        <template v-if="createType === 'major'">
          <el-form-item label="院系"><el-select v-model="createForm.departmentId" style="width: 100%"><el-option v-for="item in admin.departments" :key="item.id" :label="item.name" :value="item.id" /></el-select></el-form-item>
          <el-form-item label="专业名称"><el-input v-model="createForm.name" /></el-form-item>
        </template>
        <template v-if="createType === 'student'">
          <el-form-item label="登录用户名"><el-input v-model="createForm.username" /></el-form-item>
          <el-form-item label="初始密码"><el-input v-model="createForm.password" /></el-form-item>
          <el-form-item label="学号"><el-input v-model="createForm.studentNo" /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="createForm.name" /></el-form-item>
          <el-form-item label="专业"><el-select v-model="createForm.majorId" style="width: 100%"><el-option v-for="item in admin.majors" :key="item.id" :label="item.name" :value="item.id" /></el-select></el-form-item>
          <el-form-item label="年级"><el-input v-model="createForm.grade" /></el-form-item>
          <el-form-item label="班级"><el-input v-model="createForm.className" /></el-form-item>
        </template>
        <template v-if="createType === 'teacher'">
          <el-form-item label="登录用户名"><el-input v-model="createForm.username" /></el-form-item>
          <el-form-item label="初始密码"><el-input v-model="createForm.password" /></el-form-item>
          <el-form-item label="工号"><el-input v-model="createForm.teacherNo" /></el-form-item>
          <el-form-item label="姓名"><el-input v-model="createForm.name" /></el-form-item>
          <el-form-item label="职称"><el-input v-model="createForm.title" /></el-form-item>
          <el-form-item label="院系"><el-select v-model="createForm.departmentId" style="width: 100%"><el-option v-for="item in admin.departments" :key="item.id" :label="item.name" :value="item.id" /></el-select></el-form-item>
        </template>
        <template v-if="createType === 'course'">
          <el-form-item label="课程编号"><el-input v-model="createForm.courseCode" /></el-form-item>
          <el-form-item label="课程名称"><el-input v-model="createForm.name" /></el-form-item>
          <el-form-item label="学分"><el-input-number v-model="createForm.credit" :min="0.5" :step="0.5" style="width: 100%" /></el-form-item>
          <el-form-item label="类型"><el-select v-model="createForm.courseType" style="width: 100%"><el-option v-for="type in courseTypes" :key="type" :label="type" :value="type" /></el-select></el-form-item>
          <el-form-item label="说明"><el-input v-model="createForm.description" type="textarea" /></el-form-item>
        </template>
        <template v-if="createType === 'offering'">
          <el-form-item label="课程"><el-select v-model="createForm.courseId" style="width: 100%"><el-option v-for="item in admin.courses" :key="item.id" :label="item.name" :value="item.id" /></el-select></el-form-item>
          <el-form-item label="教师"><el-select v-model="createForm.teacherId" style="width: 100%"><el-option v-for="item in admin.teachers" :key="item.id" :label="item.name" :value="item.id" /></el-select></el-form-item>
          <el-form-item label="学期"><el-input v-model="createForm.semester" /></el-form-item>
          <el-form-item label="容量"><el-input-number v-model="createForm.capacity" :min="1" style="width: 100%" /></el-form-item>
          <el-form-item label="时间"><el-input v-model="createForm.classTime" /></el-form-item>
          <el-form-item label="地点"><el-input v-model="createForm.location" /></el-form-item>
          <el-form-item label="状态"><el-select v-model="createForm.status" style="width: 100%"><el-option v-for="item in statuses" :key="item" :label="item" :value="item" /></el-select></el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="createDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
