import { paginatedApi, api } from './api'
import type { User } from '../types/auth.types'
import type { PageResponse } from '../types/auth.types'

export const userService = {
  getUsers: async (page: number = 0, size: number = 20): Promise<PageResponse<User>> => {
    return paginatedApi.get<User>(`/users?page=${page}&size=${size}`)
  },

  getUserById: async (id: string): Promise<User> => {
    return api.get<User>(`/users/${id}`)
  },

  getUserByEmail: async (email: string): Promise<User> => {
    return api.get<User>(`/users/email/${email}`)
  },

  createUser: async (userData: any): Promise<User> => {
    return api.post<User>('/users', userData)
  },

  updateUser: async (id: string, userData: any): Promise<User> => {
    return api.put<User>(`/users/${id}`, userData)
  },

  deleteUser: async (id: string): Promise<void> => {
    return api.delete<void>(`/users/${id}`)
  },
}
