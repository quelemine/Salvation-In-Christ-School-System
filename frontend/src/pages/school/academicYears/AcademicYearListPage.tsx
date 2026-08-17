import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { fetchAcademicYears, setActiveAcademicYear, deleteAcademicYear } from '../../../store/academicYearSlice'
import type { RootState } from '../../../store'
import type { AppDispatch } from '../../../store'
import { Plus, Search, Filter, Edit, Trash2, Star } from 'lucide-react'
import type { AcademicYearStatus } from '../../../types/school.types'
import { format } from 'date-fns'

const AcademicYearListPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { academicYears, loading, error, activeAcademicYear } = useSelector((state: RootState) => state.academicYears)
  const { user } = useSelector((state: RootState) => state.auth)

  useEffect(() => {
    dispatch(fetchAcademicYears())
  }, [dispatch])

  const handleSetActive = async (id: string) => {
    if (window.confirm('Are you sure you want to set this as the active academic year?')) {
      await dispatch(setActiveAcademicYear(id))
    }
  }

  const handleDelete = async (id: string) => {
    if (window.confirm('Are you sure you want to delete this academic year? This action cannot be undone.')) {
      await dispatch(deleteAcademicYear(id))
    }
  }

  const canCreate = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canEdit = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canDelete = user?.role === 'SUPER_ADMIN'
  const canSetActive = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'

  const getStatusBadge = (status: AcademicYearStatus) => {
    switch (status) {
      case 'ACTIVE':
        return <span className="px-2 py-1 bg-green-100 text-green-700 rounded-full text-xs">Active</span>
      case 'INACTIVE':
        return <span className="px-2 py-1 bg-slate-100 text-slate-700 rounded-full text-xs">Inactive</span>
      case 'UPCOMING':
        return <span className="px-2 py-1 bg-blue-100 text-blue-700 rounded-full text-xs">Upcoming</span>
      case 'COMPLETED':
        return <span className="px-2 py-1 bg-slate-100 text-slate-700 rounded-full text-xs">Completed</span>
      default:
        return <span className="px-2 py-1 bg-slate-100 text-slate-700 rounded-full text-xs">{status}</span>
    }
  }

  if (loading && academicYears.length === 0) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading academic years...</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-3xl font-bold text-slate-900">Academic Years</h1>
        {canCreate && (
          <button
            onClick={() => navigate('/academic-years/create')}
            className="btn-primary flex items-center space-x-2"
          >
            <Plus className="w-4 h-4" />
            <span>Add Academic Year</span>
          </button>
        )}
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      {/* Search and Filters */}
      <div className="card mb-6">
        <div className="flex items-center space-x-4">
          <div className="flex-1 relative">
            <Search className="w-5 h-5 text-slate-400 absolute left-3 top-1/2 transform -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search academic years..."
              className="pl-10 pr-4 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 w-full"
            />
          </div>
          <button className="btn-secondary flex items-center space-x-2">
            <Filter className="w-4 h-4" />
            <span>Filters</span>
          </button>
        </div>
      </div>

      {/* Academic Year Table */}
      <div className="card">
        {academicYears.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-slate-500 mb-4">No academic years found</p>
            {canCreate && (
              <button
                onClick={() => navigate('/academic-years/create')}
                className="btn-primary"
              >
                Create First Academic Year
              </button>
            )}
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-200">
                  <th className="text-left py-3 px-4 text-sm font-semibold text-slate-700">Name</th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-slate-700">Start Date</th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-slate-700">End Date</th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-slate-700">Status</th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-slate-700">Created</th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-slate-700">Actions</th>
                </tr>
              </thead>
              <tbody>
                {academicYears.map((academicYear) => (
                  <tr 
                    key={academicYear.id} 
                    className={`border-b border-slate-100 hover:bg-slate-50 ${
                      activeAcademicYear?.id === academicYear.id ? 'bg-primary-50' : ''
                    }`}
                  >
                    <td className="py-3 px-4 text-sm text-slate-900 font-medium flex items-center space-x-2">
                      {activeAcademicYear?.id === academicYear.id && (
                        <Star className="w-4 h-4 text-accent-500 fill-accent-500" />
                      )}
                      <span>{academicYear.name}</span>
                    </td>
                    <td className="py-3 px-4 text-sm text-slate-600">
                      {format(new Date(academicYear.startDate), 'MMM dd, yyyy')}
                    </td>
                    <td className="py-3 px-4 text-sm text-slate-600">
                      {format(new Date(academicYear.endDate), 'MMM dd, yyyy')}
                    </td>
                    <td className="py-3 px-4">{getStatusBadge(academicYear.status)}</td>
                    <td className="py-3 px-4 text-sm text-slate-500">
                      {format(new Date(academicYear.createdAt), 'MMM dd, yyyy')}
                    </td>
                    <td className="py-3 px-4 text-sm">
                      <div className="flex items-center space-x-2">
                        {canSetActive && activeAcademicYear?.id !== academicYear.id && (
                          <button
                            onClick={() => handleSetActive(academicYear.id)}
                            className="text-accent-600 hover:text-accent-700"
                            title="Set as Active"
                          >
                            <Star className="w-4 h-4" />
                          </button>
                        )}
                        {canEdit && (
                          <button
                            onClick={() => navigate(`/academic-years/${academicYear.id}/edit`)}
                            className="text-primary-600 hover:text-primary-700"
                            title="Edit"
                          >
                            <Edit className="w-4 h-4" />
                          </button>
                        )}
                        {canDelete && (
                          <button
                            onClick={() => handleDelete(academicYear.id)}
                            className="text-red-600 hover:text-red-700"
                            title="Delete"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}

export default AcademicYearListPage
