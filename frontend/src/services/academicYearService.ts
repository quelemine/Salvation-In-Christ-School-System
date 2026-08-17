import { api } from './api'
import type { AcademicYear } from '../types/school.types'

export const academicYearService = {
  getAcademicYears: async (): Promise<AcademicYear[]> => {
    return api.get<AcademicYear[]>('/academic-years')
  },

  getAcademicYearById: async (id: string): Promise<AcademicYear> => {
    return api.get<AcademicYear>(`/academic-years/${id}`)
  },

  getActiveAcademicYear: async (): Promise<AcademicYear> => {
    return api.get<AcademicYear>('/academic-years/active')
  },

  createAcademicYear: async (yearData: any): Promise<AcademicYear> => {
    return api.post<AcademicYear>('/academic-years', yearData)
  },

  updateAcademicYear: async (id: string, yearData: any): Promise<AcademicYear> => {
    return api.put<AcademicYear>(`/academic-years/${id}`, yearData)
  },

  deleteAcademicYear: async (id: string): Promise<void> => {
    return api.delete<void>(`/academic-years/${id}`)
  },

  setActiveAcademicYear: async (id: string): Promise<AcademicYear> => {
    return api.patch<AcademicYear>(`/academic-years/${id}/set-active`)
  },
}
