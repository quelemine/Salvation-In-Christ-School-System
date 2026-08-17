import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'
import { financeService } from '../../services/financeService'
import type { FinanceDashboard } from '../../types/finance'

interface FinanceState {
  dashboard: FinanceDashboard | null
  loading: boolean
  error: string | null
}

const initialState: FinanceState = {
  dashboard: null,
  loading: false,
  error: null,
}

export const fetchFinanceDashboard = createAsyncThunk(
  'finance/fetchDashboard',
  async (_, { rejectWithValue }) => {
    try {
      const dashboard = await financeService.getFinanceDashboard()
      return dashboard
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch finance dashboard')
    }
  }
)

const financeSlice = createSlice({
  name: 'finance',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchFinanceDashboard.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchFinanceDashboard.fulfilled, (state, action: PayloadAction<FinanceDashboard>) => {
        state.loading = false
        state.dashboard = action.payload
        state.error = null
      })
      .addCase(fetchFinanceDashboard.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
  },
})

export const { clearError } = financeSlice.actions
export default financeSlice.reducer
