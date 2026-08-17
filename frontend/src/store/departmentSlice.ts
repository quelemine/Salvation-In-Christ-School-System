import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'
import { departmentService } from '../services/departmentService'
import type { Department, DepartmentCreateRequest, DepartmentUpdateRequest } from '../types/school.types'

interface DepartmentState {
  departments: Department[]
  currentDepartment: Department | null
  loading: boolean
  error: string | null
  operationLoading: boolean
  operationSuccess: boolean
}

const initialState: DepartmentState = {
  departments: [],
  currentDepartment: null,
  loading: false,
  error: null,
  operationLoading: false,
  operationSuccess: false,
}

export const fetchDepartments = createAsyncThunk(
  'departments/fetchDepartments',
  async (_, { rejectWithValue }) => {
    try {
      return await departmentService.getDepartments()
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch departments')
    }
  }
)

export const fetchDepartmentById = createAsyncThunk(
  'departments/fetchDepartmentById',
  async (id: string, { rejectWithValue }) => {
    try {
      return await departmentService.getDepartmentById(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch department')
    }
  }
)

export const createDepartment = createAsyncThunk(
  'departments/createDepartment',
  async (data: DepartmentCreateRequest, { rejectWithValue }) => {
    try {
      return await departmentService.createDepartment(data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create department')
    }
  }
)

export const updateDepartment = createAsyncThunk(
  'departments/updateDepartment',
  async ({ id, data }: { id: string; data: DepartmentUpdateRequest }, { rejectWithValue }) => {
    try {
      return await departmentService.updateDepartment(id, data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to update department')
    }
  }
)

export const deleteDepartment = createAsyncThunk(
  'departments/deleteDepartment',
  async (id: string, { rejectWithValue }) => {
    try {
      await departmentService.deleteDepartment(id)
      return id
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete department')
    }
  }
)

export const activateDepartment = createAsyncThunk(
  'departments/activateDepartment',
  async (id: string, { rejectWithValue }) => {
    try {
      return await departmentService.activateDepartment(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to activate department')
    }
  }
)

export const deactivateDepartment = createAsyncThunk(
  'departments/deactivateDepartment',
  async (id: string, { rejectWithValue }) => {
    try {
      return await departmentService.deactivateDepartment(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to deactivate department')
    }
  }
)

const departmentSlice = createSlice({
  name: 'departments',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null
    },
    clearOperationSuccess: (state) => {
      state.operationSuccess = false
    },
    setCurrentDepartment: (state, action: PayloadAction<Department | null>) => {
      state.currentDepartment = action.payload
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch Departments
      .addCase(fetchDepartments.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchDepartments.fulfilled, (state, action) => {
        state.loading = false
        state.departments = action.payload
      })
      .addCase(fetchDepartments.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch Department By ID
      .addCase(fetchDepartmentById.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchDepartmentById.fulfilled, (state, action) => {
        state.loading = false
        state.currentDepartment = action.payload
      })
      .addCase(fetchDepartmentById.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Create Department
      .addCase(createDepartment.pending, (state) => {
        state.operationLoading = true
        state.error = null
        state.operationSuccess = false
      })
      .addCase(createDepartment.fulfilled, (state, action) => {
        state.operationLoading = false
        state.operationSuccess = true
        state.departments.push(action.payload)
      })
      .addCase(createDepartment.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Update Department
      .addCase(updateDepartment.pending, (state) => {
        state.operationLoading = true
        state.error = null
        state.operationSuccess = false
      })
      .addCase(updateDepartment.fulfilled, (state, action) => {
        state.operationLoading = false
        state.operationSuccess = true
        const index = state.departments.findIndex((d) => d.id === action.payload.id)
        if (index !== -1) {
          state.departments[index] = action.payload
        }
        if (state.currentDepartment?.id === action.payload.id) {
          state.currentDepartment = action.payload
        }
      })
      .addCase(updateDepartment.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Delete Department
      .addCase(deleteDepartment.pending, (state) => {
        state.operationLoading = true
        state.error = null
      })
      .addCase(deleteDepartment.fulfilled, (state, action) => {
        state.operationLoading = false
        state.departments = state.departments.filter((d) => d.id !== action.payload)
        if (state.currentDepartment?.id === action.payload) {
          state.currentDepartment = null
        }
      })
      .addCase(deleteDepartment.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Activate Department
      .addCase(activateDepartment.fulfilled, (state, action) => {
        const index = state.departments.findIndex((d) => d.id === action.payload.id)
        if (index !== -1) {
          state.departments[index] = action.payload
        }
        if (state.currentDepartment?.id === action.payload.id) {
          state.currentDepartment = action.payload
        }
      })
      // Deactivate Department
      .addCase(deactivateDepartment.fulfilled, (state, action) => {
        const index = state.departments.findIndex((d) => d.id === action.payload.id)
        if (index !== -1) {
          state.departments[index] = action.payload
        }
        if (state.currentDepartment?.id === action.payload.id) {
          state.currentDepartment = action.payload
        }
      })
  },
})

export const { clearError, clearOperationSuccess, setCurrentDepartment } = departmentSlice.actions
export default departmentSlice.reducer
