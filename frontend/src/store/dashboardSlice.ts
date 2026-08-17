import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'
import { dashboardService } from '../services/dashboardService'
import type { DashboardStatistics } from '../types/dashboard.types'

interface DashboardState {
  statistics: DashboardStatistics | null
  loading: boolean
  error: string | null
}

const initialState: DashboardState = {
  statistics: null,
  loading: false,
  error: null,
}

export const fetchDashboardStatistics = createAsyncThunk(
  'dashboard/fetchStatistics',
  async (_, { rejectWithValue }) => {
    try {
      const statistics = await dashboardService.getDashboardStatistics()
      return statistics
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch dashboard statistics')
    }
  }
)

const dashboardSlice = createSlice({
  name: 'dashboard',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchDashboardStatistics.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchDashboardStatistics.fulfilled, (state, action: PayloadAction<DashboardStatistics>) => {
        state.loading = false
        state.statistics = action.payload
        state.error = null
      })
      .addCase(fetchDashboardStatistics.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
  },
})

export const { clearError } = dashboardSlice.actions
export default dashboardSlice.reducer
