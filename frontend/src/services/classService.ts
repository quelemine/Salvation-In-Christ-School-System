import { api } from './api'
import type { SchoolClass } from '../types/school.types'

export const classService = {
  getClasses: async (): Promise<SchoolClass[]> => {
    return api.get<SchoolClass[]>('/classes')
  },

  getClassById: async (id: string): Promise<SchoolClass> => {
    return api.get<SchoolClass>(`/classes/${id}`)
  },

  getClassesByDepartment: async (departmentId: string): Promise<SchoolClass[]> => {
    return api.get<SchoolClass[]>(`/classes/department/${departmentId}`)
  },

  createClass: async (classData: any): Promise<SchoolClass> => {
    return api.post<SchoolClass>('/classes', classData)
  },

  updateClass: async (id: string, classData: any): Promise<SchoolClass> => {
    return api.put<SchoolClass>(`/classes/${id}`, classData)
  },

  deleteClass: async (id: string): Promise<void> => {
    return api.delete<void>(`/classes/${id}`)
  },

  activateClass: async (id: string): Promise<SchoolClass> => {
    return api.patch<SchoolClass>(`/classes/${id}/activate`)
  },

  deactivateClass: async (id: string): Promise<SchoolClass> => {
    return api.patch<SchoolClass>(`/classes/${id}/deactivate`)
  },
}
