import apiClient from './api'
import type { LoginCredentials, RegisterData, LoginResponse, User } from '../types/auth.types'

export const authService = {
  login: async (credentials: LoginCredentials): Promise<LoginResponse> => {
    console.log('[authService DEBUG] === LOGIN START ===')
    console.log('[authService DEBUG] Credentials:', { email: credentials.email, passwordLength: credentials.password.length })
    console.log('[authService DEBUG] API base URL:', import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1')
    console.log('[authService DEBUG] Request endpoint: /auth/login')
    
    try {
      const response = await apiClient.post('/auth/login', credentials)
      console.log('[authService DEBUG] Raw API response status:', response.status)
      console.log('[authService DEBUG] Raw API response headers:', response.headers)
      console.log('[authService DEBUG] Raw API response data:', response.data)
      
      const data = response.data.data as LoginResponse
      console.log('[authService DEBUG] Extracted LoginResponse:', {
        hasAccessToken: !!data.accessToken,
        accessTokenLength: data.accessToken?.length,
        hasRefreshToken: !!data.refreshToken,
        refreshTokenLength: data.refreshToken?.length,
        hasUser: !!data.user,
        user: data.user,
        userRole: data.user?.role,
        userRoleType: typeof data.user?.role,
      })
      
      // Store tokens in localStorage
      localStorage.setItem('accessToken', data.accessToken)
      localStorage.setItem('refreshToken', data.refreshToken)
      localStorage.setItem('user', JSON.stringify(data.user))
      console.log('[authService DEBUG] Tokens stored in localStorage')
      console.log('[authService DEBUG] localStorage after storage:', {
        accessToken: localStorage.getItem('accessToken')?.substring(0, 20) + '...',
        refreshToken: localStorage.getItem('refreshToken')?.substring(0, 20) + '...',
        user: localStorage.getItem('user'),
      })
      
      console.log('[authService DEBUG] === LOGIN SUCCESS ===')
      return data
    } catch (error: any) {
      console.error('[authService DEBUG] === LOGIN ERROR ===')
      console.error('[authService DEBUG] Error:', error)
      console.error('[authService DEBUG] Error message:', error.message)
      console.error('[authService DEBUG] Error response:', error.response)
      console.error('[authService DEBUG] Error response status:', error.response?.status)
      console.error('[authService DEBUG] Error response data:', error.response?.data)
      throw error
    }
  },

  register: async (userData: RegisterData): Promise<User> => {
    const response = await apiClient.post('/auth/register', userData)
    return response.data.data
  },

  logout: async (): Promise<void> => {
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('user')
  },

  refreshToken: async (refreshToken: string): Promise<string> => {
    const response = await apiClient.post('/auth/refresh', refreshToken)
    const newToken = response.data.data
    localStorage.setItem('accessToken', newToken)
    return newToken
  },

  getCurrentUser: (): User | null => {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      return JSON.parse(userStr)
    }
    return null
  },

  isAuthenticated: (): boolean => {
    return !!localStorage.getItem('accessToken')
  },

  changePassword: async (passwordData: { currentPassword: string; newPassword: string; confirmPassword: string }): Promise<void> => {
    try {
      const response = await apiClient.post('/auth/change-password', passwordData)
      // After successful password change, update the user in localStorage to clear passwordChangeRequired flag
      const userStr = localStorage.getItem('user')
      if (userStr) {
        const user = JSON.parse(userStr)
        user.passwordChangeRequired = false
        user.passwordChangedAt = new Date().toISOString()
        localStorage.setItem('user', JSON.stringify(user))
      }
      return response.data
    } catch (error) {
      console.error('[authService] Failed to change password:', error)
      throw error
    }
  },
}
