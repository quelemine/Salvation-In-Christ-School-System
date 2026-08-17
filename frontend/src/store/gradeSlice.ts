import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import { gradeService } from '../services/gradeService'
import type {
  Subject,
  SubjectCreate,
  Assessment,
  AssessmentCreate,
  Grade,
  GradeCreate,
  StudentStatistics,
  ClassStatistics
} from '../types/grade.types'
import type { PageResponse } from '../types/auth.types'

interface GradeState {
  subjects: Subject[]
  currentSubject: Subject | null
  assessments: Assessment[]
  currentAssessment: Assessment | null
  grades: Grade[]
  currentGrade: Grade | null
  studentGrades: Grade[]
  classGrades: Grade[]
  studentStats: StudentStatistics | null
  classStats: ClassStatistics | null
  loading: boolean
  error: string | null
  pagination: {
    page: number
    size: number
    total: number
  }
}

const initialState: GradeState = {
  subjects: [],
  currentSubject: null,
  assessments: [],
  currentAssessment: null,
  grades: [],
  currentGrade: null,
  studentGrades: [],
  classGrades: [],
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

// Subject thunks
export const createSubject = createAsyncThunk(
  'grades/createSubject',
  async (data: SubjectCreate, { rejectWithValue }) => {
    try {
      return await gradeService.createSubject(data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create subject')
    }
  }
)

export const fetchSubjectById = createAsyncThunk(
  'grades/fetchSubjectById',
  async (id: string, { rejectWithValue }) => {
    try {
      return await gradeService.getSubjectById(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch subject')
    }
  }
)

export const fetchAllSubjects = createAsyncThunk(
  'grades/fetchAllSubjects',
  async (_, { rejectWithValue }) => {
    try {
      return await gradeService.getAllSubjects()
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch subjects')
    }
  }
)

export const fetchActiveSubjects = createAsyncThunk(
  'grades/fetchActiveSubjects',
  async (_, { rejectWithValue }) => {
    try {
      return await gradeService.getActiveSubjects()
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch active subjects')
    }
  }
)

export const deleteSubject = createAsyncThunk(
  'grades/deleteSubject',
  async (id: string, { rejectWithValue }) => {
    try {
      await gradeService.deleteSubject(id)
      return id
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete subject')
    }
  }
)

// Assessment thunks
export const createAssessment = createAsyncThunk(
  'grades/createAssessment',
  async (data: AssessmentCreate, { rejectWithValue }) => {
    try {
      return await gradeService.createAssessment(data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create assessment')
    }
  }
)

export const fetchAssessmentById = createAsyncThunk(
  'grades/fetchAssessmentById',
  async (id: string, { rejectWithValue }) => {
    try {
      return await gradeService.getAssessmentById(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch assessment')
    }
  }
)

export const fetchAllAssessments = createAsyncThunk(
  'grades/fetchAllAssessments',
  async (params: { page?: number; size?: number; sortBy?: string; sortDir?: string } = {}, { rejectWithValue }) => {
    try {
      return await gradeService.getAllAssessments(params)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch assessments')
    }
  }
)

export const fetchAssessmentsByClass = createAsyncThunk(
  'grades/fetchAssessmentsByClass',
  async (classId: string, { rejectWithValue }) => {
    try {
      return await gradeService.getAssessmentsByClass(classId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch assessments')
    }
  }
)

export const deleteAssessment = createAsyncThunk(
  'grades/deleteAssessment',
  async (id: string, { rejectWithValue }) => {
    try {
      await gradeService.deleteAssessment(id)
      return id
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete assessment')
    }
  }
)

// Grade thunks
export const createGrade = createAsyncThunk(
  'grades/createGrade',
  async (data: GradeCreate, { rejectWithValue }) => {
    try {
      return await gradeService.createGrade(data)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create grade')
    }
  }
)

export const fetchGradeById = createAsyncThunk(
  'grades/fetchGradeById',
  async (id: string, { rejectWithValue }) => {
    try {
      return await gradeService.getGradeById(id)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch grade')
    }
  }
)

export const fetchAllGrades = createAsyncThunk(
  'grades/fetchAllGrades',
  async (params: { page?: number; size?: number; sortBy?: string; sortDir?: string } = {}, { rejectWithValue }) => {
    try {
      return await gradeService.getAllGrades(params)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch grades')
    }
  }
)

export const fetchGradesByStudent = createAsyncThunk(
  'grades/fetchGradesByStudent',
  async (studentId: string, { rejectWithValue }) => {
    try {
      return await gradeService.getGradesByStudent(studentId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch grades')
    }
  }
)

export const fetchGradesByAssessment = createAsyncThunk(
  'grades/fetchGradesByAssessment',
  async (assessmentId: string, { rejectWithValue }) => {
    try {
      return await gradeService.getGradesByAssessment(assessmentId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch grades')
    }
  }
)

export const deleteGrade = createAsyncThunk(
  'grades/deleteGrade',
  async (id: string, { rejectWithValue }) => {
    try {
      await gradeService.deleteGrade(id)
      return id
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete grade')
    }
  }
)

export const fetchStudentStatistics = createAsyncThunk(
  'grades/fetchStudentStatistics',
  async (studentId: string, { rejectWithValue }) => {
    try {
      return await gradeService.getStudentStatistics(studentId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch statistics')
    }
  }
)

export const fetchClassStatistics = createAsyncThunk(
  'grades/fetchClassStatistics',
  async (classId: string, { rejectWithValue }) => {
    try {
      return await gradeService.getClassStatistics(classId)
    } catch (error: any) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch statistics')
    }
  }
)

const gradeSlice = createSlice({
  name: 'grades',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null
    },
    clearCurrentSubject: (state) => {
      state.currentSubject = null
    },
    clearCurrentAssessment: (state) => {
      state.currentAssessment = null
    },
    clearCurrentGrade: (state) => {
      state.currentGrade = null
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
      // Subject operations
      .addCase(createSubject.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(createSubject.fulfilled, (state, action) => {
        state.loading = false
        state.currentSubject = action.payload
        state.subjects.push(action.payload)
      })
      .addCase(createSubject.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      .addCase(fetchAllSubjects.fulfilled, (state, action) => {
        state.subjects = action.payload
      })
      .addCase(fetchActiveSubjects.fulfilled, (state, action) => {
        state.subjects = action.payload
      })
      .addCase(deleteSubject.fulfilled, (state, action) => {
        state.subjects = state.subjects.filter(s => s.id !== action.payload)
      })
      // Assessment operations
      .addCase(createAssessment.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(createAssessment.fulfilled, (state, action) => {
        state.loading = false
        state.currentAssessment = action.payload
        state.assessments.push(action.payload)
      })
      .addCase(createAssessment.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      .addCase(fetchAllAssessments.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAllAssessments.fulfilled, (state, action) => {
        state.loading = false
        state.assessments = (action.payload as PageResponse<Assessment>).content
        state.pagination = {
          page: (action.payload as PageResponse<Assessment>).number,
          size: (action.payload as PageResponse<Assessment>).size,
          total: (action.payload as PageResponse<Assessment>).totalElements
        }
      })
      .addCase(fetchAllAssessments.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      .addCase(fetchAssessmentsByClass.fulfilled, (state, action) => {
        state.assessments = action.payload
      })
      .addCase(deleteAssessment.fulfilled, (state, action) => {
        state.assessments = state.assessments.filter(a => a.id !== action.payload)
      })
      // Grade operations
      .addCase(createGrade.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(createGrade.fulfilled, (state, action) => {
        state.loading = false
        state.currentGrade = action.payload
        state.grades.push(action.payload)
      })
      .addCase(createGrade.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      .addCase(fetchAllGrades.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAllGrades.fulfilled, (state, action) => {
        state.loading = false
        state.grades = (action.payload as PageResponse<Grade>).content
        state.pagination = {
          page: (action.payload as PageResponse<Grade>).number,
          size: (action.payload as PageResponse<Grade>).size,
          total: (action.payload as PageResponse<Grade>).totalElements
        }
      })
      .addCase(fetchAllGrades.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      .addCase(fetchGradesByStudent.fulfilled, (state, action) => {
        state.studentGrades = action.payload
      })
      .addCase(fetchGradesByAssessment.fulfilled, (state, action) => {
        state.classGrades = action.payload
      })
      .addCase(deleteGrade.fulfilled, (state, action) => {
        state.grades = state.grades.filter(g => g.id !== action.payload)
      })
      // Statistics
      .addCase(fetchStudentStatistics.fulfilled, (state, action) => {
        state.studentStats = action.payload
      })
      .addCase(fetchClassStatistics.fulfilled, (state, action) => {
        state.classStats = action.payload
      })
  }
})

export const {
  clearError,
  clearCurrentSubject,
  clearCurrentAssessment,
  clearCurrentGrade,
  resetStudentStats,
  resetClassStats
} = gradeSlice.actions

export default gradeSlice.reducer
