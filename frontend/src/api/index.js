import { http } from './http'

export const api = {
  login: (data) => http.post('/api/auth/login', data),
  admin: {
    departments: () => http.get('/api/admin/departments'),
    createDepartment: (data) => http.post('/api/admin/departments', data),
    majors: () => http.get('/api/admin/majors'),
    createMajor: (data) => http.post('/api/admin/majors', data),
    students: () => http.get('/api/admin/students'),
    createStudent: (data) => http.post('/api/admin/students', data),
    teachers: () => http.get('/api/admin/teachers'),
    createTeacher: (data) => http.post('/api/admin/teachers', data),
    courses: () => http.get('/api/admin/courses'),
    createCourse: (data) => http.post('/api/admin/courses', data),
    offerings: () => http.get('/api/admin/offerings'),
    createOffering: (data) => http.post('/api/admin/offerings', data),
    stats: () => http.get('/api/admin/stats/offerings')
  },
  student: {
    offerings: (params) => http.get('/api/student/offerings', { params }),
    select: (offeringId) => http.post(`/api/student/offerings/${offeringId}/select`),
    selections: () => http.get('/api/student/selections'),
    drop: (selectionId) => http.delete(`/api/student/selections/${selectionId}`)
  },
  teacher: {
    offerings: () => http.get('/api/teacher/offerings'),
    roster: (offeringId) => http.get(`/api/teacher/offerings/${offeringId}/roster`),
    grade: (selectionId, score) => http.put(`/api/teacher/selections/${selectionId}/grade`, { score })
  }
}
