import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import { attendanceService } from '../services/attendanceService'
import type {
  Attendance,
  AttendanceCreate,
  AttendanceUpdate,
  AttendanceStats
} from '../types/attendance.types'

interface AttendanceState {
  attendanceList: Attendance[]
  currentAttendance: Attendance | null
  studentAttendance: Attendance[]
  classAttendance: Attendance[]
  studentStats: AttendanceStats | null
  classStats: AttendanceStats | null
  loading: boolean
  error: string | null
  pagination: {
    page: number
    size: number
    total: number
  }
}

const initialState: AttendanceState = {
  attendanceList: [],
  currentAttendance: null,
  studentAttendance: [],
  classAttendance: [],
  studentStats: null,
  classStats: null,
  loading: false,
  error: null,
  pagination: {
    page: 0,
    size: 10,
    total: 0
  }
}

export const createAttendance = createAsyncThunk(
  'attendance/create',
  async (data: AttendanceCreate, { rejectWithValue }) => {
    try {
      return await attendanceService.createAttendance(data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create attendance')
    }
  }
)

export const fetchAttendanceById = createAsyncThunk(
  'attendance/fetchById',
  async (id: string, { rejectWithValue }) => {
    try {
      return await attendanceService.getAttendanceById(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch attendance')
    }
  }
)

export const fetchAllAttendance = createAsyncThunk(
  'attendance/fetchAll',
  async (params: { page?: number; size?: number; sortBy?: string; sortDir?: string } = {}, { rejectWithValue }) => {
    try {
      return await attendanceService.getAllAttendance(params)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch attendance')
    }
  }
)

export const fetchAttendanceByStudent = createAsyncThunk(
  'attendance/fetchByStudent',
  async (studentId: string, { rejectWithValue }) => {
    try {
      return await attendanceService.getAttendanceByStudent(studentId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch student attendance')
    }
  }
)

export const fetchAttendanceByClass = createAsyncThunk(
  'attendance/fetchByClass',
  async (classId: string, { rejectWithValue }) => {
    try {
      return await attendanceService.getAttendanceByClass(classId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch class attendance')
    }
  }
)

export const fetchAttendanceByClassAndDate = createAsyncThunk(
  'attendance/fetchByClassAndDate',
  async ({ classId, date }: { classId: string; date: string }, { rejectWithValue }) => {
    try {
      return await attendanceService.getAttendanceByClassAndDate(classId, date)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch attendance')
    }
  }
)

export const updateAttendance = createAsyncThunk(
  'attendance/update',
  async ({ id, data }: { id: string; data: AttendanceUpdate }, { rejectWithValue }) => {
    try {
      return await attendanceService.updateAttendance(id, data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to update attendance')
    }
  }
)

export const deleteAttendance = createAsyncThunk(
  'attendance/delete',
  async (id: string, { rejectWithValue }) => {
    try {
      await attendanceService.deleteAttendance(id)
      return id
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete attendance')
    }
  }
)

export const fetchStudentAttendanceStats = createAsyncThunk(
  'attendance/fetchStudentStats',
  async ({ studentId, startDate, endDate }: { studentId: string; startDate: string; endDate: string }, { rejectWithValue }) => {
    try {
      return await attendanceService.getStudentAttendanceStats(studentId, startDate, endDate)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch student stats')
    }
  }
)

export const fetchClassAttendanceStats = createAsyncThunk(
  'attendance/fetchClassStats',
  async ({ classId, date }: { classId: string; date: string }, { rejectWithValue }) => {
    try {
      return await attendanceService.getClassAttendanceStats(classId, date)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch class stats')
    }
  }
)

const attendanceSlice = createSlice({
  name: 'attendance',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null
    },
    clearCurrentAttendance: (state) => {
      state.currentAttendance = null
    },
    resetStudentStats: (state) => {
      state.studentStats = null
    },
    resetClassStats: (state) => {
      state.classStats = null
    }
  },
  extraReducers: (builder) => {
    builder
      // Create attendance
      .addCase(createAttendance.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(createAttendance.fulfilled, (state, action) => {
        state.loading = false
        state.currentAttendance = action.payload
        state.attendanceList.push(action.payload)
      })
      .addCase(createAttendance.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch attendance by ID
      .addCase(fetchAttendanceById.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAttendanceById.fulfilled, (state, action) => {
        state.loading = false
        state.currentAttendance = action.payload
      })
      .addCase(fetchAttendanceById.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch all attendance
      .addCase(fetchAllAttendance.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAllAttendance.fulfilled, (state, action) => {
        state.loading = false
        state.attendanceList = action.payload.content
        state.pagination = {
          page: action.payload.number,
          size: action.payload.size,
          total: action.payload.totalElements
        }
      })
      .addCase(fetchAllAttendance.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch attendance by student
      .addCase(fetchAttendanceByStudent.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAttendanceByStudent.fulfilled, (state, action) => {
        state.loading = false
        state.studentAttendance = action.payload
      })
      .addCase(fetchAttendanceByStudent.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch attendance by class
      .addCase(fetchAttendanceByClass.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAttendanceByClass.fulfilled, (state, action) => {
        state.loading = false
        state.classAttendance = action.payload
      })
      .addCase(fetchAttendanceByClass.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch attendance by class and date
      .addCase(fetchAttendanceByClassAndDate.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAttendanceByClassAndDate.fulfilled, (state, action) => {
        state.loading = false
        state.classAttendance = action.payload
      })
      .addCase(fetchAttendanceByClassAndDate.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Update attendance
      .addCase(updateAttendance.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(updateAttendance.fulfilled, (state, action) => {
        state.loading = false
        state.currentAttendance = action.payload
        const index = state.attendanceList.findIndex(a => a.id === action.payload.id)
        if (index !== -1) {
          state.attendanceList[index] = action.payload
        }
      })
      .addCase(updateAttendance.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Delete attendance
      .addCase(deleteAttendance.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(deleteAttendance.fulfilled, (state, action) => {
        state.loading = false
        state.attendanceList = state.attendanceList.filter(a => a.id !== action.payload)
        state.currentAttendance = null
      })
      .addCase(deleteAttendance.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch student stats
      .addCase(fetchStudentAttendanceStats.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchStudentAttendanceStats.fulfilled, (state, action) => {
        state.loading = false
        state.studentStats = action.payload
      })
      .addCase(fetchStudentAttendanceStats.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch class stats
      .addCase(fetchClassAttendanceStats.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchClassAttendanceStats.fulfilled, (state, action) => {
        state.loading = false
        state.classStats = action.payload
      })
      .addCase(fetchClassAttendanceStats.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
  }
})

export const { clearError, clearCurrentAttendance, resetStudentStats, resetClassStats } = attendanceSlice.actions
export default attendanceSlice.reducer
