import apiClient from './api'
import type { Student } from '../types/school.types'
import type { PageResponse } from '../types/auth.types'
import type { ReportCardData } from '../components/DynamicReportCard'

export const studentService = {
  getStudents: async (page: number = 0, size: number = 20): Promise<PageResponse<Student>> => {
    try {
      const response = await apiClient.get(`/students?page=${page}&size=${size}`)
      // Handle both response formats: direct data or nested in .data
      return response.data?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to fetch students:', error)
      throw error
    }
  },

  getStudentById: async (id: string): Promise<Student> => {
    try {
      const response = await apiClient.get<Student>(`/students/${id}`)
      // Handle both response formats: direct data or nested in .data
      return (response.data as any)?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to fetch student by ID:', error)
      throw error
    }
  },

  getStudentByStudentId: async (studentId: string): Promise<Student> => {
    try {
      const response = await apiClient.get<Student>(`/students/student-id/${studentId}`)
      // Handle both response formats: direct data or nested in .data
      return (response.data as any)?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to fetch student by student ID:', error)
      throw error
    }
  },

  createStudent: async (studentData: any): Promise<Student> => {
    try {
      const response = await apiClient.post<Student>('/students', studentData)
      // Handle both response formats: direct data or nested in .data
      return (response.data as any)?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to create student:', error)
      throw error
    }
  },

  updateStudent: async (id: string, studentData: any): Promise<Student> => {
    try {
      const response = await apiClient.put<Student>(`/students/${id}`, studentData)
      // Handle both response formats: direct data or nested in .data
      return (response.data as any)?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to update student:', error)
      throw error
    }
  },

  deleteStudent: async (id: string): Promise<void> => {
    try {
      await apiClient.delete<void>(`/students/${id}`)
    } catch (error) {
      console.error('[studentService] Failed to delete student:', error)
      throw error
    }
  },

  changeStudentStatus: async (id: string, statusData: any): Promise<Student> => {
    try {
      const response = await apiClient.put<Student>(`/students/${id}/status`, statusData)
      // Handle both response formats: direct data or nested in .data
      return (response.data as any)?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to change student status:', error)
      throw error
    }
  },

  getChildrenByParent: async (parentId: string): Promise<Student[]> => {
    try {
      const response = await apiClient.get<Student[]>(`/students/parent/${parentId}`)
      // Handle both response formats: direct data or nested in .data
      return (response.data as any)?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to fetch children by parent:', error)
      throw error
    }
  },

  registerStudent: async (studentData: any): Promise<Student & { temporaryPassword?: string }> => {
    try {
      const response = await apiClient.post<Student & { temporaryPassword?: string }>('/students/register', studentData)
      // Handle both response formats: direct data or nested in .data
      return (response.data as any)?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to register student:', error)
      throw error
    }
  },

  getStudentReportCard: async (studentId: string): Promise<ReportCardData> => {
    try {
      const response = await apiClient.get<ReportCardData>(`/students/${studentId}/report-card`)
      // Handle both response formats: direct data or nested in .data
      return (response.data as any)?.data || response.data
    } catch (error) {
      console.error('[studentService] Failed to fetch student report card:', error)
      throw error
    }
  },
}
