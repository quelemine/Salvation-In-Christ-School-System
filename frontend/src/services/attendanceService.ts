import apiClient from './api'
import type {
  Attendance,
  AttendanceCreate,
  AttendanceUpdate,
  AttendanceStats
} from '../types/attendance.types'
import type { PageResponse } from '../types/auth.types'

export const attendanceService = {
  // Create attendance
  createAttendance: async (data: AttendanceCreate): Promise<Attendance> => {
    const response = await apiClient.post('/attendance', data)
    return response.data.data
  },

  // Get attendance by ID
  getAttendanceById: async (id: string): Promise<Attendance> => {
    const response = await apiClient.get(`/attendance/${id}`)
    return response.data.data
  },

  // Get all attendance with pagination
  getAllAttendance: async (params: {
    page?: number
    size?: number
    sortBy?: string
    sortDir?: string
  } = {}): Promise<PageResponse<Attendance>> => {
    const response = await apiClient.get('/attendance', { params })
    return response.data.data
  },

  // Get attendance by student
  getAttendanceByStudent: async (studentId: string): Promise<Attendance[]> => {
    const response = await apiClient.get(`/attendance/student/${studentId}`)
    return response.data.data
  },

  // Get attendance by class
  getAttendanceByClass: async (classId: string): Promise<Attendance[]> => {
    const response = await apiClient.get(`/attendance/class/${classId}`)
    return response.data.data
  },

  // Get attendance by date
  getAttendanceByDate: async (date: string): Promise<Attendance[]> => {
    const response = await apiClient.get(`/attendance/date/${date}`)
    return response.data.data
  },

  // Get attendance by class and date
  getAttendanceByClassAndDate: async (classId: string, date: string): Promise<Attendance[]> => {
    const response = await apiClient.get(`/attendance/class/${classId}/date/${date}`)
    return response.data.data
  },

  // Get attendance by student and date range
  getAttendanceByStudentAndDateRange: async (
    studentId: string,
    startDate: string,
    endDate: string
  ): Promise<Attendance[]> => {
    const response = await apiClient.get(`/attendance/student/${studentId}/range`, {
      params: { startDate, endDate }
    })
    return response.data.data
  },

  // Get attendance by class and date range
  getAttendanceByClassAndDateRange: async (
    classId: string,
    startDate: string,
    endDate: string
  ): Promise<Attendance[]> => {
    const response = await apiClient.get(`/attendance/class/${classId}/range`, {
      params: { startDate, endDate }
    })
    return response.data.data
  },

  // Get attendance by status
  getAttendanceByStatus: async (status: string): Promise<Attendance[]> => {
    const response = await apiClient.get(`/attendance/status/${status}`)
    return response.data.data
  },

  // Update attendance
  updateAttendance: async (id: string, data: AttendanceUpdate): Promise<Attendance> => {
    const response = await apiClient.put(`/attendance/${id}`, data)
    return response.data.data
  },

  // Delete attendance
  deleteAttendance: async (id: string): Promise<void> => {
    await apiClient.delete(`/attendance/${id}`)
  },

  // Get student attendance statistics
  getStudentAttendanceStats: async (
    studentId: string,
    startDate: string,
    endDate: string
  ): Promise<AttendanceStats> => {
    const response = await apiClient.get(`/attendance/student/${studentId}/stats`, {
      params: { startDate, endDate }
    })
    return response.data.data
  },

  // Get class attendance statistics
  getClassAttendanceStats: async (classId: string, date: string): Promise<AttendanceStats> => {
    const response = await apiClient.get(`/attendance/class/${classId}/stats`, {
      params: { date }
    })
    return response.data.data
  }
}
