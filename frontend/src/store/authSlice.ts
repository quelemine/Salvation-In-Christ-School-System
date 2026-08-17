import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'
import { authService } from '../services/authService'
import type { User, LoginCredentials, RegisterData, UserRole } from '../types/auth.types'

interface AuthState {
  isAuthenticated: boolean
  user: User | null
  token: string | null
  refreshToken: string | null
  role: UserRole | null
  loading: boolean
  error: string | null
}

const initialState: AuthState = {
  isAuthenticated: false,
  user: null,
  token: null,
  refreshToken: null,
  role: null,
  loading: false,
  error: null,
}

export const login = createAsyncThunk(
  'auth/login',
  async (credentials: LoginCredentials, { rejectWithValue }) => {
    console.log('[authSlice DEBUG] === LOGIN THUNK START ===')
    console.log('[authSlice DEBUG] Credentials:', { email: credentials.email, passwordLength: credentials.password.length })
    try {
      console.log('[authSlice DEBUG] Calling authService.login...')
      const response = await authService.login(credentials)
      console.log('[authSlice DEBUG] authService.login response:', response)
      console.log('[authSlice DEBUG] === LOGIN THUNK SUCCESS ===')
      return response
    } catch (error: any) {
      console.error('[authSlice DEBUG] === LOGIN THUNK ERROR ===')
      console.error('[authSlice DEBUG] Error:', error)
      console.error('[authSlice DEBUG] Error message:', error.message)
      console.error('[authSlice DEBUG] Error response:', error.response)
      console.error('[authSlice DEBUG] Error response status:', error.response?.status)
      console.error('[authSlice DEBUG] Error response data:', error.response?.data)
      const errorMessage = error.response?.data?.message || error.message || 'Login failed'
      console.error('[authSlice DEBUG] Rejecting with:', errorMessage)
      return rejectWithValue(errorMessage)
    }
  }
)

export const register = createAsyncThunk(
  'auth/register',
  async (userData: RegisterData, { rejectWithValue }) => {
    try {
      const user = await authService.register(userData)
      return user
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Registration failed')
    }
  }
)

export const logout = createAsyncThunk(
  'auth/logout',
  async (_, { rejectWithValue }) => {
    try {
      await authService.logout()
      return null
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Logout failed')
    }
  }
)

export const refreshToken = createAsyncThunk(
  'auth/refreshToken',
  async (_, { rejectWithValue }) => {
    try {
      const refreshToken = localStorage.getItem('refreshToken')
      if (!refreshToken) {
        throw new Error('No refresh token available')
      }
      const newToken = await authService.refreshToken(refreshToken)
      return newToken
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Token refresh failed')
    }
  }
)

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setUser: (state, action: PayloadAction<User>) => {
      state.user = action.payload
      state.role = action.payload.role
      state.isAuthenticated = true
    },
    updateUser: (state, action: PayloadAction<Partial<User>>) => {
      if (state.user) {
        state.user = { ...state.user, ...action.payload }
      }
    },
    clearError: (state) => {
      state.error = null
    },
    setLoading: (state, action: PayloadAction<boolean>) => {
      state.loading = action.payload
    },
    restoreSession: (state) => {
      const token = localStorage.getItem('accessToken')
      const userStr = localStorage.getItem('user')
      if (token && userStr) {
        state.token = token
        state.refreshToken = localStorage.getItem('refreshToken')
        state.user = JSON.parse(userStr)
        state.role = state.user?.role || null
        state.isAuthenticated = true
      }
    },
    clearAuth: (state) => {
      state.isAuthenticated = false
      state.user = null
      state.token = null
      state.refreshToken = null
      state.role = null
      state.error = null
    },
  },
  extraReducers: (builder) => {
    builder
      // Login
      .addCase(login.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(login.fulfilled, (state, action) => {
        state.loading = false
        state.isAuthenticated = true
        state.user = action.payload.user
        state.token = action.payload.accessToken
        state.refreshToken = action.payload.refreshToken
        state.role = action.payload.user.role
        state.error = null
        console.log('[authSlice] Login fulfilled - User role:', action.payload.user.role)
        console.log('[authSlice] Login fulfilled - State role:', state.role)
      })
      .addCase(login.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Register
      .addCase(register.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(register.fulfilled, (state) => {
        state.loading = false
        state.error = null
      })
      .addCase(register.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Logout
      .addCase(logout.fulfilled, (state) => {
        state.isAuthenticated = false
        state.user = null
        state.token = null
        state.refreshToken = null
        state.role = null
        state.error = null
      })
      // Refresh Token
      .addCase(refreshToken.fulfilled, (state, action) => {
        state.token = action.payload
      })
      .addCase(refreshToken.rejected, (state) => {
        state.isAuthenticated = false
        state.user = null
        state.token = null
        state.refreshToken = null
        state.role = null
      })
  },
})

export const { setUser, updateUser, clearError, setLoading, restoreSession, clearAuth } = authSlice.actions
export default authSlice.reducer
