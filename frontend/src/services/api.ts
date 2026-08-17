import axios from 'axios'
import type { ApiResponse, PageResponse } from '../types/auth.types'

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081/api/v1'

const apiClient = axios.create({
  baseURL: API_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor to add JWT token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    console.log('[api] Request:', {
      url: config.url,
      method: config.method,
      baseURL: config.baseURL,
      data: config.data,
      headers: config.headers
    })
    return config
  },
  (error) => {
    console.error('[api] Request error:', error)
    return Promise.reject(error)
  }
)

// Response interceptor for error handling
apiClient.interceptors.response.use(
  (response) => {
    console.log('[api] Response:', {
      status: response.status,
      data: response.data,
      headers: response.headers
    })
    return response
  },
  async (error) => {
    console.error('[api] Response error:', {
      status: error.response?.status,
      data: error.response?.data,
      message: error.message
    })
    const originalRequest = error.config

    // Handle 401 Unauthorized - Token expired
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true

      try {
        const refreshToken = localStorage.getItem('refreshToken')
        if (refreshToken) {
          const response = await axios.post(`${API_URL}/auth/refresh`, refreshToken) as any

          const newAccessToken = response.data.data
          localStorage.setItem('accessToken', newAccessToken)

          originalRequest.headers.Authorization = `Bearer ${newAccessToken}`
          return apiClient(originalRequest)
        }
      } catch (refreshError) {
        // Refresh failed, logout user
        localStorage.removeItem('accessToken')
        localStorage.removeItem('refreshToken')
        window.location.href = '/login'
        return Promise.reject(refreshError)
      }
    }

    return Promise.reject(error)
  }
)

export default apiClient

export const api = {
  get: <T>(url: string) => apiClient.get<ApiResponse<T>>(url).then(res => res.data.data),
  post: <T>(url: string, data?: any) => apiClient.post<ApiResponse<T>>(url, data).then(res => res.data.data),
  put: <T>(url: string, data?: any) => apiClient.put<ApiResponse<T>>(url, data).then(res => res.data.data),
  delete: <T>(url: string) => apiClient.delete<ApiResponse<T>>(url).then(res => res.data.data),
  patch: <T>(url: string, data?: any) => apiClient.patch<ApiResponse<T>>(url, data).then(res => res.data.data),
}

export const paginatedApi = {
  get: <T>(url: string) => apiClient.get<ApiResponse<PageResponse<T>>>(url).then(res => res.data.data),
}
