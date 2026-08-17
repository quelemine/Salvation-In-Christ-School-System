import { api } from './api'
import type { Department } from '../types/school.types'

export const departmentService = {
  getDepartments: async (): Promise<Department[]> => {
    return api.get<Department[]>('/departments')
  },

  getDepartmentById: async (id: string): Promise<Department> => {
    return api.get<Department>(`/departments/${id}`)
  },

  createDepartment: async (departmentData: any): Promise<Department> => {
    return api.post<Department>('/departments', departmentData)
  },

  updateDepartment: async (id: string, departmentData: any): Promise<Department> => {
    return api.put<Department>(`/departments/${id}`, departmentData)
  },

  deleteDepartment: async (id: string): Promise<void> => {
    return api.delete<void>(`/departments/${id}`)
  },

  activateDepartment: async (id: string): Promise<Department> => {
    return api.patch<Department>(`/departments/${id}/activate`)
  },

  deactivateDepartment: async (id: string): Promise<Department> => {
    return api.patch<Department>(`/departments/${id}/deactivate`)
  },
}
