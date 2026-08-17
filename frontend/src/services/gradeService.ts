import apiClient from './api'
import type {
  Subject,
  SubjectCreate,
  Assessment,
  AssessmentCreate,
  Grade,
  GradeCreate,
  StudentStatistics,
  ClassStatistics
} from '../types/grade.types'
import type { PageResponse } from '../types/auth.types'

export const gradeService = {
  // Subject operations
  createSubject: async (data: SubjectCreate): Promise<Subject> => {
    const response = await apiClient.post('/subjects', data)
    return response.data.data
  },

  getSubjectById: async (id: string): Promise<Subject> => {
    const response = await apiClient.get(`/subjects/${id}`)
    return response.data.data
  },

  getAllSubjects: async (): Promise<Subject[]> => {
    const response = await apiClient.get('/subjects')
    return response.data.data
  },

  getActiveSubjects: async (): Promise<Subject[]> => {
    const response = await apiClient.get('/subjects/active')
    return response.data.data
  },

  getSubjectsByDepartment: async (departmentId: string): Promise<Subject[]> => {
    const response = await apiClient.get(`/subjects/department/${departmentId}`)
    return response.data.data
  },

  deleteSubject: async (id: string): Promise<void> => {
    await apiClient.delete(`/subjects/${id}`)
  },

  // Assessment operations
  createAssessment: async (data: AssessmentCreate): Promise<Assessment> => {
    const response = await apiClient.post('/assessments', data)
    return response.data.data
  },

  getAssessmentById: async (id: string): Promise<Assessment> => {
    const response = await apiClient.get(`/assessments/${id}`)
    return response.data.data
  },

  getAllAssessments: async (params: {
    page?: number
    size?: number
    sortBy?: string
    sortDir?: string
  } = {}): Promise<PageResponse<Assessment>> => {
    const response = await apiClient.get('/assessments', { params })
    return response.data.data
  },

  getAssessmentsBySubject: async (subjectId: string): Promise<Assessment[]> => {
    const response = await apiClient.get(`/assessments/subject/${subjectId}`)
    return response.data.data
  },

  getAssessmentsByClass: async (classId: string): Promise<Assessment[]> => {
    const response = await apiClient.get(`/assessments/class/${classId}`)
    return response.data.data
  },

  getAssessmentsByClassAndAcademicYear: async (
    classId: string,
    academicYearId: string
  ): Promise<Assessment[]> => {
    const response = await apiClient.get(`/assessments/class/${classId}/academic-year/${academicYearId}`)
    return response.data.data
  },

  getAssessmentsByStatus: async (status: string): Promise<Assessment[]> => {
    const response = await apiClient.get(`/assessments/status/${status}`)
    return response.data.data
  },

  updateAssessmentStatus: async (id: string, status: string): Promise<Assessment> => {
    const response = await apiClient.put(`/assessments/${id}/status`, status)
    return response.data.data
  },

  deleteAssessment: async (id: string): Promise<void> => {
    await apiClient.delete(`/assessments/${id}`)
  },

  // Grade operations
  createGrade: async (data: GradeCreate): Promise<Grade> => {
    const response = await apiClient.post('/grades', data)
    return response.data.data
  },

  getGradeById: async (id: string): Promise<Grade> => {
    const response = await apiClient.get(`/grades/${id}`)
    return response.data.data
  },

  getAllGrades: async (params: {
    page?: number
    size?: number
    sortBy?: string
    sortDir?: string
  } = {}): Promise<PageResponse<Grade>> => {
    const response = await apiClient.get('/grades', { params })
    return response.data.data
  },

  getGradesByAssessment: async (assessmentId: string): Promise<Grade[]> => {
    const response = await apiClient.get(`/grades/assessment/${assessmentId}`)
    return response.data.data
  },

  getGradesByStudent: async (studentId: string): Promise<Grade[]> => {
    const response = await apiClient.get(`/grades/student/${studentId}`)
    return response.data.data
  },

  getGradesByStudentAndSubject: async (
    studentId: string,
    subjectId: string
  ): Promise<Grade[]> => {
    const response = await apiClient.get(`/grades/student/${studentId}/subject/${subjectId}`)
    return response.data.data
  },

  getGradesByClassAndSubject: async (
    classId: string,
    subjectId: string
  ): Promise<Grade[]> => {
    const response = await apiClient.get(`/grades/class/${classId}/subject/${subjectId}`)
    return response.data.data
  },

  updateGradeStatus: async (id: string, status: string): Promise<Grade> => {
    const response = await apiClient.put(`/grades/${id}/status`, status)
    return response.data.data
  },

  deleteGrade: async (id: string): Promise<void> => {
    await apiClient.delete(`/grades/${id}`)
  },

  getStudentStatistics: async (studentId: string): Promise<StudentStatistics> => {
    const response = await apiClient.get(`/grades/student/${studentId}/statistics`)
    return response.data.data
  },

  getClassStatistics: async (classId: string): Promise<ClassStatistics> => {
    const response = await apiClient.get(`/grades/class/${classId}/statistics`)
    return response.data.data
  }
}
