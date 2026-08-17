import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { 
  Users, 
  GraduationCap, 
  BookOpen, 
  Calendar, 
  Building2,
  ArrowRight,
  Loader2,
  RefreshCw,
  AlertCircle
} from 'lucide-react'
import { fetchDashboardStatistics, clearError } from '../../store/dashboardSlice'
import type { RootState, AppDispatch } from '../../store'

const AdminDashboard = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { statistics, loading, error } = useSelector((state: RootState) => state.dashboard)

  useEffect(() => {
    dispatch(fetchDashboardStatistics())
  }, [dispatch])

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <Loader2 className="w-8 h-8 animate-spin text-primary-600" />
      </div>
    )
  }

  if (error) {
    return (
      <div className="bg-red-50 border border-red-200 rounded-lg p-6">
        <div className="flex items-center text-red-800 mb-4">
          <AlertCircle className="w-5 h-5 mr-2" />
          <span className="font-medium">Failed to load dashboard statistics</span>
        </div>
        <p className="text-red-700 mb-4">{error}</p>
        <button
          onClick={() => {
            dispatch(clearError())
            dispatch(fetchDashboardStatistics())
          }}
          className="flex items-center space-x-2 px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-colors"
        >
          <RefreshCw className="w-4 h-4" />
          <span>Retry</span>
        </button>
      </div>
    )
  }

  return (
    <div>
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900">Admin Dashboard</h1>
        {statistics?.currentAcademicYear && (
          <p className="text-slate-600 mt-2">
            Academic Year: {statistics.currentAcademicYear}
          </p>
        )}
      </div>

      {/* Statistics Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        {/* Students Card */}
        <div className="card border-l-4 border-l-primary-600">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-slate-500 mb-1">Total Students</p>
              <p className="text-3xl font-bold text-slate-900">{statistics?.totalStudents || 0}</p>
              <p className="text-sm text-green-600 mt-2">Active: {statistics?.activeStudents || 0}</p>
            </div>
            <div className="w-14 h-14 bg-primary-100 rounded-xl flex items-center justify-center">
              <GraduationCap className="w-7 h-7 text-primary-600" />
            </div>
          </div>
        </div>

        {/* Teachers Card */}
        <div className="card border-l-4 border-l-accent-600">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-slate-500 mb-1">Total Teachers</p>
              <p className="text-3xl font-bold text-slate-900">{statistics?.totalTeachers || 0}</p>
              <p className="text-sm text-green-600 mt-2">Active: {statistics?.activeTeachers || 0}</p>
            </div>
            <div className="w-14 h-14 bg-accent-100 rounded-xl flex items-center justify-center">
              <Users className="w-7 h-7 text-accent-600" />
            </div>
          </div>
        </div>

        {/* Classes Card */}
        <div className="card border-l-4 border-l-secondary-600">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-slate-500 mb-1">Total Classes</p>
              <p className="text-3xl font-bold text-slate-900">{statistics?.totalClasses || 0}</p>
              <p className="text-sm text-green-600 mt-2">Active: {statistics?.activeClasses || 0}</p>
            </div>
            <div className="w-14 h-14 bg-secondary-100 rounded-xl flex items-center justify-center">
              <BookOpen className="w-7 h-7 text-secondary-600" />
            </div>
          </div>
        </div>

        {/* Departments Card */}
        <div className="card border-l-4 border-l-green-600">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-slate-500 mb-1">Departments</p>
              <p className="text-3xl font-bold text-slate-900">{statistics?.totalDepartments || 0}</p>
              <p className="text-sm text-green-600 mt-2">Active: {statistics?.activeDepartments || 0}</p>
            </div>
            <div className="w-14 h-14 bg-green-100 rounded-xl flex items-center justify-center">
              <Building2 className="w-7 h-7 text-green-600" />
            </div>
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="mb-8">
        <h2 className="text-xl font-semibold text-slate-900 mb-4">Quick Actions</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          <button 
            onClick={() => navigate('/students/create')}
            className="bg-gradient-to-br from-primary-50 to-primary-100 border-2 border-primary-200 hover:from-primary-100 hover:to-primary-200 transition-all cursor-pointer group rounded-lg p-4 text-left w-full hover:shadow-md"
          >
            <div className="flex items-center space-x-4">
              <div className="w-12 h-12 bg-gradient-to-br from-primary-500 to-primary-600 rounded-lg flex items-center justify-center shadow-sm">
                <GraduationCap className="w-6 h-6 text-white" />
              </div>
              <div className="flex-1">
                <h3 className="font-semibold text-slate-900">Add Student</h3>
                <p className="text-sm text-slate-600">Register a new student</p>
              </div>
              <ArrowRight className="w-5 h-5 text-primary-600 opacity-0 group-hover:opacity-100 transition-opacity" />
            </div>
          </button>
          <button 
            onClick={() => navigate('/classes')}
            className="bg-gradient-to-br from-accent-50 to-accent-100 border-2 border-accent-200 hover:from-accent-100 hover:to-accent-200 transition-all cursor-pointer group rounded-lg p-4 text-left w-full hover:shadow-md"
          >
            <div className="flex items-center space-x-4">
              <div className="w-12 h-12 bg-gradient-to-br from-accent-500 to-accent-600 rounded-lg flex items-center justify-center shadow-sm">
                <BookOpen className="w-6 h-6 text-white" />
              </div>
              <div className="flex-1">
                <h3 className="font-semibold text-slate-900">Manage Classes</h3>
                <p className="text-sm text-slate-600">View and manage classes</p>
              </div>
              <ArrowRight className="w-5 h-5 text-accent-600 opacity-0 group-hover:opacity-100 transition-opacity" />
            </div>
          </button>
          <button 
            onClick={() => navigate('/departments')}
            className="bg-gradient-to-br from-secondary-50 to-secondary-100 border-2 border-secondary-200 hover:from-secondary-100 hover:to-secondary-200 transition-all cursor-pointer group rounded-lg p-4 text-left w-full hover:shadow-md"
          >
            <div className="flex items-center space-x-4">
              <div className="w-12 h-12 bg-gradient-to-br from-secondary-500 to-secondary-600 rounded-lg flex items-center justify-center shadow-sm">
                <Building2 className="w-6 h-6 text-white" />
              </div>
              <div className="flex-1">
                <h3 className="font-semibold text-slate-900">Manage Departments</h3>
                <p className="text-sm text-slate-600">View and manage departments</p>
              </div>
              <ArrowRight className="w-5 h-5 text-secondary-600 opacity-0 group-hover:opacity-100 transition-opacity" />
            </div>
          </button>
          <button 
            onClick={() => navigate('/academic-years')}
            className="bg-gradient-to-br from-green-50 to-green-100 border-2 border-green-200 hover:from-green-100 hover:to-green-200 transition-all cursor-pointer group rounded-lg p-4 text-left w-full hover:shadow-md"
          >
            <div className="flex items-center space-x-4">
              <div className="w-12 h-12 bg-gradient-to-br from-green-500 to-green-600 rounded-lg flex items-center justify-center shadow-sm">
                <Calendar className="w-6 h-6 text-white" />
              </div>
              <div className="flex-1">
                <h3 className="font-semibold text-slate-900">Academic Years</h3>
                <p className="text-sm text-slate-600">Manage academic years</p>
              </div>
              <ArrowRight className="w-5 h-5 text-green-600 opacity-0 group-hover:opacity-100 transition-opacity" />
            </div>
          </button>
        </div>
      </div>

      {/* Academic Year Info */}
      {statistics?.currentAcademicYear && (
        <div className="card bg-gradient-to-r from-primary-600 to-accent-600 text-white">
          <div className="flex items-center justify-between">
            <div>
              <h3 className="text-lg font-semibold mb-1">Current Academic Year</h3>
              <p className="text-primary-100">{statistics.currentAcademicYear}</p>
            </div>
            <Calendar className="w-8 h-8 text-white opacity-80" />
          </div>
        </div>
      )}
    </div>
  )
}

export default AdminDashboard
