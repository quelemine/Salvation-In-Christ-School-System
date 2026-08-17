import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate, useParams } from 'react-router-dom'
import { fetchStudentById } from '../../store/studentSlice'
import type { RootState } from '../../store'
import type { AppDispatch } from '../../store'
import { ArrowLeft, Edit, Calendar, User, MapPin, GraduationCap, FileText } from 'lucide-react'
import { format } from 'date-fns'
import type { StudentStatus } from '../../types/school.types'

const StudentDetailsPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { id } = useParams<{ id: string }>()
  const { currentStudent, loading, error } = useSelector((state: RootState) => state.students)
  const { user } = useSelector((state: RootState) => state.auth)

  useEffect(() => {
    if (id) {
      dispatch(fetchStudentById(id))
    }
  }, [dispatch, id])

  const canEdit = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'

  const getStatusBadge = (status: StudentStatus) => {
    switch (status) {
      case 'ACTIVE':
        return <span className="px-3 py-1 bg-green-100 text-green-700 rounded-full text-sm">Active</span>
      case 'INACTIVE':
        return <span className="px-3 py-1 bg-slate-100 text-slate-700 rounded-full text-sm">Inactive</span>
      case 'SUSPENDED':
        return <span className="px-3 py-1 bg-red-100 text-red-700 rounded-full text-sm">Suspended</span>
      case 'GRADUATED':
        return <span className="px-3 py-1 bg-blue-100 text-blue-700 rounded-full text-sm">Graduated</span>
      case 'TRANSFERRED':
        return <span className="px-3 py-1 bg-purple-100 text-purple-700 rounded-full text-sm">Transferred</span>
      case 'WITHDRAWN':
        return <span className="px-3 py-1 bg-orange-100 text-orange-700 rounded-full text-sm">Withdrawn</span>
      default:
        return <span className="px-3 py-1 bg-slate-100 text-slate-700 rounded-full text-sm">{status}</span>
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading student...</div>
      </div>
    )
  }

  if (!currentStudent) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Student not found</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <div className="flex items-center space-x-4">
          <button onClick={() => navigate('/students')} className="p-2 hover:bg-slate-100 rounded-lg">
            <ArrowLeft className="w-5 h-5 text-slate-600" />
          </button>
          <h1 className="text-3xl font-bold text-slate-900">Student Details</h1>
        </div>
        {canEdit && (
          <button
            onClick={() => navigate(`/students/${id}/edit`)}
            className="btn-secondary flex items-center space-x-2"
          >
            <Edit className="w-4 h-4" />
            <span>Edit Student</span>
          </button>
        )}
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Information */}
        <div className="lg:col-span-2 space-y-6">
          <div className="card">
            <div className="flex items-start space-x-4">
              <div className="w-20 h-20 bg-primary-100 rounded-lg flex items-center justify-center">
                <User className="w-10 h-10 text-primary-600" />
              </div>
              <div className="flex-1">
                <h2 className="text-2xl font-bold text-slate-900">
                  {currentStudent.firstName} {currentStudent.middleName} {currentStudent.lastName}
                </h2>
                <p className="text-slate-500 text-lg">{currentStudent.studentId}</p>
                <div className="mt-2 flex items-center space-x-3">
                  {getStatusBadge(currentStudent.studentStatus)}
                  <span className="text-slate-500">{currentStudent.gender}</span>
                </div>
              </div>
            </div>
          </div>

          <div className="card">
            <h3 className="text-lg font-semibold text-slate-900 mb-4">Personal Information</h3>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <p className="text-sm text-slate-500 mb-1">First Name</p>
                <p className="text-slate-900 font-medium">{currentStudent.firstName}</p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Middle Name</p>
                <p className="text-slate-900 font-medium">{currentStudent.middleName || '-'}</p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Last Name</p>
                <p className="text-slate-900 font-medium">{currentStudent.lastName}</p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Gender</p>
                <p className="text-slate-900 font-medium">{currentStudent.gender}</p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1 flex items-center space-x-1">
                  <Calendar className="w-4 h-4" />
                  <span>Date of Birth</span>
                </p>
                <p className="text-slate-900 font-medium">
                  {format(new Date(currentStudent.dateOfBirth), 'MMM dd, yyyy')}
                </p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Nationality</p>
                <p className="text-slate-900 font-medium">{currentStudent.nationality || '-'}</p>
              </div>
            </div>
          </div>

          <div className="card">
            <h3 className="text-lg font-semibold text-slate-900 mb-4">Contact Information</h3>
            <div>
              <p className="text-sm text-slate-500 mb-1 flex items-center space-x-1">
                <MapPin className="w-4 h-4" />
                <span>Address</span>
              </p>
              <p className="text-slate-900 font-medium">{currentStudent.address || 'No address provided'}</p>
            </div>
          </div>

          {currentStudent.medicalSummary && (
            <div className="card">
              <h3 className="text-lg font-semibold text-slate-900 mb-4 flex items-center space-x-2">
                <FileText className="w-5 h-5" />
                <span>Medical Summary</span>
              </h3>
              <p className="text-slate-600">{currentStudent.medicalSummary}</p>
            </div>
          )}
        </div>

        {/* Sidebar Information */}
        <div className="space-y-6">
          <div className="card">
            <h3 className="text-lg font-semibold text-slate-900 mb-4">Academic Information</h3>
            <div className="space-y-4">
              <div>
                <p className="text-sm text-slate-500 mb-1 flex items-center space-x-1">
                  <GraduationCap className="w-4 h-4" />
                  <span>Student ID</span>
                </p>
                <p className="text-slate-900 font-medium">{currentStudent.studentId}</p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Admission Number</p>
                <p className="text-slate-900 font-medium">{currentStudent.admissionNumber}</p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1 flex items-center space-x-1">
                  <Calendar className="w-4 h-4" />
                  <span>Admission Date</span>
                </p>
                <p className="text-slate-900 font-medium">
                  {format(new Date(currentStudent.admissionDate), 'MMM dd, yyyy')}
                </p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Previous School</p>
                <p className="text-slate-900 font-medium">{currentStudent.previousSchool || '-'}</p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Status</p>
                <div>{getStatusBadge(currentStudent.studentStatus)}</div>
              </div>
            </div>
          </div>

          <div className="card">
            <h3 className="text-lg font-semibold text-slate-900 mb-4">System Information</h3>
            <div className="space-y-4">
              <div>
                <p className="text-sm text-slate-500 mb-1 flex items-center space-x-1">
                  <Calendar className="w-4 h-4" />
                  <span>Created</span>
                </p>
                <p className="text-slate-900 font-medium">
                  {format(new Date(currentStudent.createdAt), 'MMM dd, yyyy')}
                </p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Last Updated</p>
                <p className="text-slate-900 font-medium">
                  {format(new Date(currentStudent.updatedAt), 'MMM dd, yyyy')}
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default StudentDetailsPage
