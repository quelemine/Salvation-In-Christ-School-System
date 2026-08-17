import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { fetchDepartments, activateDepartment, deactivateDepartment, deleteDepartment } from '../../../store/departmentSlice'
import type { RootState } from '../../../store'
import type { AppDispatch } from '../../../store'
import { Plus, Search, Filter, Edit, Trash2, Power, PowerOff } from 'lucide-react'
import type { DepartmentStatus } from '../../../types/school.types'
import { format } from 'date-fns'

const DepartmentListPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { departments, loading, error } = useSelector((state: RootState) => state.departments)
  const { user } = useSelector((state: RootState) => state.auth)

  useEffect(() => {
    dispatch(fetchDepartments())
  }, [dispatch])

  const handleActivate = async (id: string) => {
    if (window.confirm('Are you sure you want to activate this department?')) {
      await dispatch(activateDepartment(id))
    }
  }

  const handleDeactivate = async (id: string) => {
    if (window.confirm('Are you sure you want to deactivate this department?')) {
      await dispatch(deactivateDepartment(id))
    }
  }

  const handleDelete = async (id: string) => {
    if (window.confirm('Are you sure you want to delete this department? This action cannot be undone.')) {
      await dispatch(deleteDepartment(id))
    }
  }

  const canCreate = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canEdit = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canDelete = user?.role === 'SUPER_ADMIN'
  const canActivate = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'

  const getStatusBadge = (status: DepartmentStatus) => {
    switch (status) {
      case 'ACTIVE':
        return <span className="px-2 py-1 bg-green-100 text-green-700 rounded-full text-xs">Active</span>
      case 'INACTIVE':
        return <span className="px-2 py-1 bg-red-100 text-red-700 rounded-full text-xs">Inactive</span>
      default:
        return <span className="px-2 py-1 bg-slate-100 text-slate-700 rounded-full text-xs">{status}</span>
    }
  }

  if (loading && departments.length === 0) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading departments...</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-3xl font-bold text-slate-900">Departments</h1>
        {canCreate && (
          <button
            onClick={() => navigate('/departments/create')}
            className="btn-primary flex items-center space-x-2"
          >
            <Plus className="w-4 h-4" />
            <span>Add Department</span>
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
              placeholder="Search departments..."
              className="pl-10 pr-4 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 w-full"
            />
          </div>
          <button className="btn-secondary flex items-center space-x-2">
            <Filter className="w-4 h-4" />
            <span>Filters</span>
          </button>
        </div>
      </div>

      {/* Department Data Grid */}
      <div className="card">
        {departments.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-slate-500 mb-4">No departments found</p>
            {canCreate && (
              <button
                onClick={() => navigate('/departments/create')}
                className="btn-primary"
              >
                Create First Department
              </button>
            )}
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full border-collapse">
              <thead>
                <tr className="bg-slate-50 border-b-2 border-slate-200">
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Name</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Code</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Description</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Status</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Created</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Actions</th>
                </tr>
              </thead>
              <tbody>
                {departments.map((department, index) => (
                  <tr 
                    key={department.id} 
                    className={`border-b border-slate-200 hover:bg-primary-50 transition-colors cursor-pointer ${index % 2 === 0 ? 'bg-white' : 'bg-slate-50'}`}
                    onClick={() => navigate(`/departments/${department.id}`)}
                  >
                    <td className="py-4 px-4 text-sm text-slate-900 font-semibold">{department.name}</td>
                    <td className="py-4 px-4 text-sm text-slate-600 font-medium">{department.code}</td>
                    <td className="py-4 px-4 text-sm text-slate-600 max-w-xs truncate">{department.description || '-'}</td>
                    <td className="py-4 px-4">{getStatusBadge(department.status)}</td>
                    <td className="py-4 px-4 text-sm text-slate-500">
                      {format(new Date(department.createdAt), 'MMM dd, yyyy')}
                    </td>
                    <td className="py-4 px-4 text-sm">
                      <div className="flex items-center space-x-2" onClick={(e) => e.stopPropagation()}>
                        <button
                          onClick={() => navigate(`/departments/${department.id}`)}
                          className="p-2 bg-blue-50 text-blue-600 rounded hover:bg-blue-100 transition-colors"
                          title="View"
                        >
                          View
                        </button>
                        {canEdit && (
                          <button
                            onClick={() => navigate(`/departments/${department.id}/edit`)}
                            className="p-2 bg-green-50 text-green-600 rounded hover:bg-green-100 transition-colors"
                            title="Edit"
                          >
                            <Edit className="w-4 h-4" />
                          </button>
                        )}
                        {canActivate && (
                          <>
                            {department.status === 'ACTIVE' ? (
                              <button
                                onClick={() => handleDeactivate(department.id)}
                                className="p-2 bg-amber-50 text-amber-600 rounded hover:bg-amber-100 transition-colors"
                                title="Deactivate"
                              >
                                <PowerOff className="w-4 h-4" />
                              </button>
                            ) : (
                              <button
                                onClick={() => handleActivate(department.id)}
                                className="p-2 bg-green-50 text-green-600 rounded hover:bg-green-100 transition-colors"
                                title="Activate"
                              >
                                <Power className="w-4 h-4" />
                              </button>
                            )}
                          </>
                        )}
                        {canDelete && (
                          <button
                            onClick={() => handleDelete(department.id)}
                            className="p-2 bg-red-50 text-red-600 rounded hover:bg-red-100 transition-colors"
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

export default DepartmentListPage
