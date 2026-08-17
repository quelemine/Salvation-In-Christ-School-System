import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate, useParams } from 'react-router-dom'
import { fetchDepartmentById } from '../../../store/departmentSlice'
import type { RootState } from '../../../store'
import type { AppDispatch } from '../../../store'
import { ArrowLeft, Edit, Calendar, Building2 } from 'lucide-react'
import { format } from 'date-fns'
import type { DepartmentStatus } from '../../../types/school.types'

const DepartmentDetailsPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { id } = useParams<{ id: string }>()
  const { currentDepartment, loading, error } = useSelector((state: RootState) => state.departments)
  const { user } = useSelector((state: RootState) => state.auth)

  useEffect(() => {
    if (id) {
      dispatch(fetchDepartmentById(id))
    }
  }, [dispatch, id])

  const canEdit = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'

  const getStatusBadge = (status: DepartmentStatus) => {
    switch (status) {
      case 'ACTIVE':
        return <span className="px-3 py-1 bg-green-100 text-green-700 rounded-full text-sm">Active</span>
      case 'INACTIVE':
        return <span className="px-3 py-1 bg-red-100 text-red-700 rounded-full text-sm">Inactive</span>
      default:
        return <span className="px-3 py-1 bg-slate-100 text-slate-700 rounded-full text-sm">{status}</span>
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading department...</div>
      </div>
    )
  }

  if (!currentDepartment) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Department not found</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <div className="flex items-center space-x-4">
          <button onClick={() => navigate('/departments')} className="p-2 hover:bg-slate-100 rounded-lg">
            <ArrowLeft className="w-5 h-5 text-slate-600" />
          </button>
          <h1 className="text-3xl font-bold text-slate-900">Department Details</h1>
        </div>
        {canEdit && (
          <button
            onClick={() => navigate(`/departments/${id}/edit`)}
            className="btn-secondary flex items-center space-x-2"
          >
            <Edit className="w-4 h-4" />
            <span>Edit Department</span>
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
              <div className="w-16 h-16 bg-primary-100 rounded-lg flex items-center justify-center">
                <Building2 className="w-8 h-8 text-primary-600" />
              </div>
              <div className="flex-1">
                <h2 className="text-2xl font-bold text-slate-900">{currentDepartment.name}</h2>
                <p className="text-slate-500">{currentDepartment.code}</p>
                <div className="mt-2">{getStatusBadge(currentDepartment.status)}</div>
              </div>
            </div>
          </div>

          <div className="card">
            <h3 className="text-lg font-semibold text-slate-900 mb-4">Description</h3>
            <p className="text-slate-600">{currentDepartment.description || 'No description provided'}</p>
          </div>
        </div>

        {/* Sidebar Information */}
        <div className="space-y-6">
          <div className="card">
            <h3 className="text-lg font-semibold text-slate-900 mb-4">Department Information</h3>
            <div className="space-y-4">
              <div>
                <p className="text-sm text-slate-500 mb-1">Department Code</p>
                <p className="text-slate-900 font-medium">{currentDepartment.code}</p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Status</p>
                <div>{getStatusBadge(currentDepartment.status)}</div>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1 flex items-center space-x-1">
                  <Calendar className="w-4 h-4" />
                  <span>Created</span>
                </p>
                <p className="text-slate-900 font-medium">
                  {format(new Date(currentDepartment.createdAt), 'MMM dd, yyyy')}
                </p>
              </div>
              <div>
                <p className="text-sm text-slate-500 mb-1">Last Updated</p>
                <p className="text-slate-900 font-medium">
                  {format(new Date(currentDepartment.updatedAt), 'MMM dd, yyyy')}
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default DepartmentDetailsPage
