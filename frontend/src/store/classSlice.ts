import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'
import { classService } from '../services/classService'
import type { SchoolClass, ClassCreateRequest, ClassUpdateRequest } from '../types/school.types'

interface ClassState {
  classes: SchoolClass[]
  currentClass: SchoolClass | null
  loading: boolean
  error: string | null
  operationLoading: boolean
  operationSuccess: boolean
}

const initialState: ClassState = {
  classes: [],
  currentClass: null,
  loading: false,
  error: null,
  operationLoading: false,
  operationSuccess: false,
}

export const fetchClasses = createAsyncThunk(
  'classes/fetchClasses',
  async (_, { rejectWithValue }) => {
    try {
      return await classService.getClasses()
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch classes')
    }
  }
)

export const fetchClassById = createAsyncThunk(
  'classes/fetchClassById',
  async (id: string, { rejectWithValue }) => {
    try {
      return await classService.getClassById(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch class')
    }
  }
)

export const fetchClassesByDepartment = createAsyncThunk(
  'classes/fetchClassesByDepartment',
  async (departmentId: string, { rejectWithValue }) => {
    try {
      return await classService.getClassesByDepartment(departmentId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch classes')
    }
  }
)

export const createClass = createAsyncThunk(
  'classes/createClass',
  async (data: ClassCreateRequest, { rejectWithValue }) => {
    try {
      return await classService.createClass(data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create class')
    }
  }
)

export const updateClass = createAsyncThunk(
  'classes/updateClass',
  async ({ id, data }: { id: string; data: ClassUpdateRequest }, { rejectWithValue }) => {
    try {
      return await classService.updateClass(id, data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to update class')
    }
  }
)

export const deleteClass = createAsyncThunk(
  'classes/deleteClass',
  async (id: string, { rejectWithValue }) => {
    try {
      await classService.deleteClass(id)
      return id
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete class')
    }
  }
)

export const activateClass = createAsyncThunk(
  'classes/activateClass',
  async (id: string, { rejectWithValue }) => {
    try {
      return await classService.activateClass(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to activate class')
    }
  }
)

export const deactivateClass = createAsyncThunk(
  'classes/deactivateClass',
  async (id: string, { rejectWithValue }) => {
    try {
      return await classService.deactivateClass(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to deactivate class')
    }
  }
)

const classSlice = createSlice({
  name: 'classes',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null
    },
    clearOperationSuccess: (state) => {
      state.operationSuccess = false
    },
    setCurrentClass: (state, action: PayloadAction<SchoolClass | null>) => {
      state.currentClass = action.payload
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch Classes
      .addCase(fetchClasses.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchClasses.fulfilled, (state, action) => {
        state.loading = false
        state.classes = action.payload
      })
      .addCase(fetchClasses.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch Class By ID
      .addCase(fetchClassById.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchClassById.fulfilled, (state, action) => {
        state.loading = false
        state.currentClass = action.payload
      })
      .addCase(fetchClassById.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch Classes By Department
      .addCase(fetchClassesByDepartment.fulfilled, (state, action) => {
        state.classes = action.payload
      })
      // Create Class
      .addCase(createClass.pending, (state) => {
        state.operationLoading = true
        state.error = null
        state.operationSuccess = false
      })
      .addCase(createClass.fulfilled, (state, action) => {
        state.operationLoading = false
        state.operationSuccess = true
        state.classes.push(action.payload)
      })
      .addCase(createClass.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Update Class
      .addCase(updateClass.pending, (state) => {
        state.operationLoading = true
        state.error = null
        state.operationSuccess = false
      })
      .addCase(updateClass.fulfilled, (state, action) => {
        state.operationLoading = false
        state.operationSuccess = true
        const index = state.classes.findIndex((c) => c.id === action.payload.id)
        if (index !== -1) {
          state.classes[index] = action.payload
        }
        if (state.currentClass?.id === action.payload.id) {
          state.currentClass = action.payload
        }
      })
      .addCase(updateClass.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Delete Class
      .addCase(deleteClass.pending, (state) => {
        state.operationLoading = true
        state.error = null
      })
      .addCase(deleteClass.fulfilled, (state, action) => {
        state.operationLoading = false
        state.classes = state.classes.filter((c) => c.id !== action.payload)
        if (state.currentClass?.id === action.payload) {
          state.currentClass = null
        }
      })
      .addCase(deleteClass.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Activate Class
      .addCase(activateClass.fulfilled, (state, action) => {
        const index = state.classes.findIndex((c) => c.id === action.payload.id)
        if (index !== -1) {
          state.classes[index] = action.payload
        }
        if (state.currentClass?.id === action.payload.id) {
          state.currentClass = action.payload
        }
      })
      // Deactivate Class
      .addCase(deactivateClass.fulfilled, (state, action) => {
        const index = state.classes.findIndex((c) => c.id === action.payload.id)
        if (index !== -1) {
          state.classes[index] = action.payload
        }
        if (state.currentClass?.id === action.payload.id) {
          state.currentClass = action.payload
        }
      })
  },
})

export const { clearError, clearOperationSuccess, setCurrentClass } = classSlice.actions
export default classSlice.reducer
