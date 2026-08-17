import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'
import { studentService } from '../services/studentService'
import type { Student, StudentCreateRequest, StudentUpdateRequest } from '../types/school.types'

interface StudentState {
  students: Student[]
  currentStudent: Student | null
  pagination: {
    page: number
    size: number
    totalElements: number
    totalPages: number
  }
  loading: boolean
  error: string | null
  operationLoading: boolean
  operationSuccess: boolean
}

const initialState: StudentState = {
  students: [],
  currentStudent: null,
  pagination: {
    page: 0,
    size: 20,
    totalElements: 0,
    totalPages: 0,
  },
  loading: false,
  error: null,
  operationLoading: false,
  operationSuccess: false,
}

export const fetchStudents = createAsyncThunk(
  'students/fetchStudents',
  async ({ page = 0, size = 20 }: { page?: number; size?: number } = {}, { rejectWithValue }) => {
    try {
      return await studentService.getStudents(page, size)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch students')
    }
  }
)

export const fetchStudentById = createAsyncThunk(
  'students/fetchStudentById',
  async (id: string, { rejectWithValue }) => {
    try {
      return await studentService.getStudentById(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch student')
    }
  }
)

export const fetchStudentByStudentId = createAsyncThunk(
  'students/fetchStudentByStudentId',
  async (studentId: string, { rejectWithValue }) => {
    try {
      return await studentService.getStudentByStudentId(studentId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch student')
    }
  }
)

export const createStudent = createAsyncThunk(
  'students/createStudent',
  async (data: StudentCreateRequest, { rejectWithValue }) => {
    try {
      return await studentService.createStudent(data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create student')
    }
  }
)

export const updateStudent = createAsyncThunk(
  'students/updateStudent',
  async ({ id, data }: { id: string; data: StudentUpdateRequest }, { rejectWithValue }) => {
    try {
      return await studentService.updateStudent(id, data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to update student')
    }
  }
)

export const deleteStudent = createAsyncThunk(
  'students/deleteStudent',
  async (id: string, { rejectWithValue }) => {
    try {
      await studentService.deleteStudent(id)
      return id
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete student')
    }
  }
)

export const changeStudentStatus = createAsyncThunk(
  'students/changeStudentStatus',
  async ({ id, statusData }: { id: string; statusData: any }, { rejectWithValue }) => {
    try {
      return await studentService.changeStudentStatus(id, statusData)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to change student status')
    }
  }
)

const studentSlice = createSlice({
  name: 'students',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null
    },
    clearOperationSuccess: (state) => {
      state.operationSuccess = false
    },
    setCurrentStudent: (state, action: PayloadAction<Student | null>) => {
      state.currentStudent = action.payload
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch Students
      .addCase(fetchStudents.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchStudents.fulfilled, (state, action) => {
        state.loading = false
        state.students = action.payload.content
        state.pagination = {
          page: action.payload.number,
          size: action.payload.size,
          totalElements: action.payload.totalElements,
          totalPages: action.payload.totalPages,
        }
      })
      .addCase(fetchStudents.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch Student By ID
      .addCase(fetchStudentById.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchStudentById.fulfilled, (state, action) => {
        state.loading = false
        state.currentStudent = action.payload
      })
      .addCase(fetchStudentById.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch Student By Student ID
      .addCase(fetchStudentByStudentId.fulfilled, (state, action) => {
        state.currentStudent = action.payload
      })
      // Create Student
      .addCase(createStudent.pending, (state) => {
        state.operationLoading = true
        state.error = null
        state.operationSuccess = false
      })
      .addCase(createStudent.fulfilled, (state, action) => {
        state.operationLoading = false
        state.operationSuccess = true
        state.students.unshift(action.payload)
      })
      .addCase(createStudent.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Update Student
      .addCase(updateStudent.pending, (state) => {
        state.operationLoading = true
        state.error = null
        state.operationSuccess = false
      })
      .addCase(updateStudent.fulfilled, (state, action) => {
        state.operationLoading = false
        state.operationSuccess = true
        const index = state.students.findIndex((s) => s.id === action.payload.id)
        if (index !== -1) {
          state.students[index] = action.payload
        }
        if (state.currentStudent?.id === action.payload.id) {
          state.currentStudent = action.payload
        }
      })
      .addCase(updateStudent.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Delete Student
      .addCase(deleteStudent.pending, (state) => {
        state.operationLoading = true
        state.error = null
      })
      .addCase(deleteStudent.fulfilled, (state, action) => {
        state.operationLoading = false
        state.students = state.students.filter((s) => s.id !== action.payload)
        if (state.currentStudent?.id === action.payload) {
          state.currentStudent = null
        }
      })
      .addCase(deleteStudent.rejected, (state, action) => {
        state.operationLoading = false
        state.error = action.payload as string
      })
      // Change Student Status
      .addCase(changeStudentStatus.fulfilled, (state, action) => {
        const index = state.students.findIndex((s) => s.id === action.payload.id)
        if (index !== -1) {
          state.students[index] = action.payload
        }
        if (state.currentStudent?.id === action.payload.id) {
          state.currentStudent = action.payload
        }
      })
  },
})

export const { clearError, clearOperationSuccess, setCurrentStudent } = studentSlice.actions
export default studentSlice.reducer
