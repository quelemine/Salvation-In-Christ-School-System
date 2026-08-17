import apiClient from './api'
import type { DashboardStatistics } from '../types/dashboard.types'

export const dashboardService = {
  getDashboardStatistics: async (): Promise<DashboardStatistics> => {
    try {
      // Get students count
      let totalStudents = 0
      try {
        const studentsResponse = await apiClient.get('/students?page=0&size=1')
        totalStudents = studentsResponse.data.data?.totalElements || 0
      } catch (error) {
        console.error('[DashboardService] Failed to fetch students count:', error)
      }

      // Get teachers count - using correct endpoint
      let totalTeachers = 0
      try {
        const teachersResponse = await apiClient.get('/users/role/TEACHER')
        totalTeachers = Array.isArray(teachersResponse.data.data) ? teachersResponse.data.data.length : 0
      } catch (error) {
        console.error('[DashboardService] Failed to fetch teachers count:', error)
      }

      // Get classes count
      let totalClasses = 0
      try {
        const classesResponse = await apiClient.get('/classes')
        totalClasses = Array.isArray(classesResponse.data.data) ? classesResponse.data.data.length : 0
      } catch (error) {
        console.error('[DashboardService] Failed to fetch classes count:', error)
      }

      // Get departments count
      let totalDepartments = 0
      try {
        const departmentsResponse = await apiClient.get('/departments')
        totalDepartments = Array.isArray(departmentsResponse.data.data) ? departmentsResponse.data.data.length : 0
      } catch (error) {
        console.error('[DashboardService] Failed to fetch departments count:', error)
      }

      // Get active academic year
      let currentAcademicYear = null
      try {
        const academicYearResponse = await apiClient.get('/academic-years/active')
        currentAcademicYear = academicYearResponse.data.data?.name || null
      } catch (error) {
        console.error('[DashboardService] Failed to fetch academic year:', error)
      }

      return {
        totalStudents,
        activeStudents: totalStudents,
        totalTeachers,
        activeTeachers: totalTeachers,
        totalClasses,
        activeClasses: totalClasses,
        totalDepartments,
        activeDepartments: totalDepartments,
        currentAcademicYear,
      }
    } catch (error: any) {
      console.error('[DashboardService] Fatal error fetching dashboard statistics:', error)
      throw new Error(error.response?.data?.message || 'Failed to fetch dashboard statistics')
    }
  },
}
