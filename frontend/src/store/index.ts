import { configureStore } from '@reduxjs/toolkit'
import authReducer from './authSlice'
import departmentReducer from './departmentSlice'
import classReducer from './classSlice'
import academicYearReducer from './academicYearSlice'
import studentReducer from './studentSlice'
import dashboardReducer from './dashboardSlice'
import financeReducer from './slices/financeSlice'
import communicationReducer from './slices/communicationSlice'
import attendanceReducer from './attendanceSlice'
import gradeReducer from './gradeSlice'

export const store = configureStore({
  reducer: {
    auth: authReducer,
    departments: departmentReducer,
    classes: classReducer,
    academicYears: academicYearReducer,
    students: studentReducer,
    dashboard: dashboardReducer,
    finance: financeReducer,
    communication: communicationReducer,
    attendance: attendanceReducer,
    grades: gradeReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: {
        ignoredActions: ['persist/PERSIST', 'persist/REHYDRATE'],
      },
    }),
})

export type RootState = ReturnType<typeof store.getState>
export type AppDispatch = typeof store.dispatch
