import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'
import { academicYearService } from '../services/academicYearService'
import type { AcademicYear, AcademicYearCreateRequest, AcademicYearUpdateRequest } from '../types/school.types'

interface AcademicYearState {
  academicYears: AcademicYear[]
  currentAcademicYear: AcademicYear | null
  activeAcademicYear: AcademicYear | null
  loading: boolean
  error: string | null
  operationLoading: boolean
  operationSuccess: boolean
}

const initialState: AcademicYearState = {
  academicYears: [],
  currentAcademicYear: null,
  activeAcademicYear: null,
  loading: false,
  error: null,
  operationLoading: false,
  operationSuccess: false,
}

export const fetchAcademicYears = createAsyncThunk(
  'academicYears/fetchAcademicYears',
  async (_, { rejectWithValue }) => {
    try {
      return await academicYearService.getAcademicYears()
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch academic years')
    }
  }
)

export const fetchAcademicYearById = createAsyncThunk(
  'academicYears/fetchAcademicYearById',
  async (id: string, { rejectWithValue }) => {
    try {
      return await academicYearService.getAcademicYearById(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch academic year')
    }
  }
)

export const fetchActiveAcademicYear = createAsyncThunk(
  'academicYears/fetchActiveAcademicYear',
  async (_, { rejectWithValue }) => {
    try {
      return await academicYearService.getActiveAcademicYear()
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch active academic year')
    }
  }
)

export const createAcademicYear = createAsyncThunk(
  'academicYears/createAcademicYear',
  async (data: AcademicYearCreateRequest, { rejectWithValue }) => {
    try {
      return await academicYearService.createAcademicYear(data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create academic year')
    }
  }
)

export const updateAcademicYear = createAsyncThunk(
  'academicYears/updateAcademicYear',
  async ({ id, data }: { id: string; data: AcademicYearUpdateRequest }, { rejectWithValue }) => {
    try {
      return await academicYearService.updateAcademicYear(id, data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to update academic year')
    }
  }
)

export const deleteAcademicYear = createAsyncThunk(
  'academicYears/deleteAcademicYear',
  async (id: string, { rejectWithValue }) => {
    try {
      await academicYearService.deleteAcademicYear(id)
      return id
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete academic year')
    }
  }
)

export const setActiveAcademicYear = createAsyncThunk(
  'academicYears/setActiveAcademicYear',
  async (id: string, { rejectWithValue }) => {
    try {
      return await academicYearService.setActiveAcademicYear(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to set active academic year')
    }
  }
)

const academicYearSlice = createSlice({
  name: 'academicYears',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null
    },
    clearOperationSuccess: (state) => {
      state.operationSuccess = false
    },
    setCurrentAcademicYear: (state, action: PayloadAction<AcademicYear | null>) => {
      state.currentAcademicYear = action.payload
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch Academic Years
      .addCase(fetchAcademicYears.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAcademicYears.fulfilled, (state, action) => {
        state.loading = false
        state.academicYears = action.payload
      })
      .addCase(fetchAcademicYears.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch Academic Year By ID
      .addCase(fetchAcademicYearById.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAcademicYearById.fulfilled, (state, action) => {
        state.loading = false
        state.currentAcademicYear = action.payload
      })
      .addCase(fetchAcademicYearById.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch Active Academic Year
      .addCase(fetchActiveAcademicYear.fulfilled, (state, action) => {
        state.activeAcademicYear = action.payload
      })
      // Create Academic Year
      .addCase(createAcademicYear.pending, (state) => {
        state.operationLoading = true
        state.error = null
        state.operationSuccess = false
      })
      .addCase(createAcademicYear.fulfilled, (state, action) => {
        state.operationLoading = false
        state.operationSuccess = true
        state.academicYears.push(action.payload)
      })
      .addCase(createAcademicYear.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Update Academic Year
      .addCase(updateAcademicYear.pending, (state) => {
        state.operationLoading = true
        state.error = null
        state.operationSuccess = false
      })
      .addCase(updateAcademicYear.fulfilled, (state, action) => {
        state.operationLoading = false
        state.operationSuccess = true
        const index = state.academicYears.findIndex((ay) => ay.id === action.payload.id)
        if (index !== -1) {
          state.academicYears[index] = action.payload
        }
        if (state.currentAcademicYear?.id === action.payload.id) {
          state.currentAcademicYear = action.payload
        }
        if (state.activeAcademicYear?.id === action.payload.id) {
          state.activeAcademicYear = action.payload
        }
      })
      .addCase(updateAcademicYear.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Delete Academic Year
      .addCase(deleteAcademicYear.pending, (state) => {
        state.operationLoading = true
        state.error = null
      })
      .addCase(deleteAcademicYear.fulfilled, (state, action) => {
        state.operationLoading = false
        state.academicYears = state.academicYears.filter((ay) => ay.id !== action.payload)
        if (state.currentAcademicYear?.id === action.payload) {
          state.currentAcademicYear = null
        }
        if (state.activeAcademicYear?.id === action.payload) {
          state.activeAcademicYear = null
        }
      })
      .addCase(deleteAcademicYear.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Set Active Academic Year
      .addCase(setActiveAcademicYear.fulfilled, (state, action) => {
        const index = state.academicYears.findIndex((ay) => ay.id === action.payload.id)
        if (index !== -1) {
          state.academicYears[index] = action.payload
        }
        state.activeAcademicYear = action.payload
      })
  },
})

export const { clearError, clearOperationSuccess, setCurrentAcademicYear } = academicYearSlice.actions
export default academicYearSlice.reducer
