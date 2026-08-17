import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { fetchClasses, activateClass, deactivateClass, deleteClass } from '../../../store/classSlice'
import type { RootState } from '../../../store'
import type { AppDispatch } from '../../../store'
import { Plus, Search, Filter, Edit, Trash2, Power, PowerOff } from 'lucide-react'
import type { ClassStatus } from '../../../types/school.types'
import { format } from 'date-fns'

const ClassListPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { classes, loading, error } = useSelector((state: RootState) => state.classes)
  const { user } = useSelector((state: RootState) => state.auth)

  useEffect(() => {
    dispatch(fetchClasses())
  }, [dispatch])

  const handleActivate = async (id: string) => {
    if (window.confirm('Are you sure you want to activate this class?')) {
      await dispatch(activateClass(id))
    }
  }

  const handleDeactivate = async (id: string) => {
    if (window.confirm('Are you sure you want to deactivate this class?')) {
      await dispatch(deactivateClass(id))
    }
  }

  const handleDelete = async (id: string) => {
    if (window.confirm('Are you sure you want to delete this class? This action cannot be undone.')) {
      await dispatch(deleteClass(id))
    }
  }

  const canCreate = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canEdit = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canDelete = user?.role === 'SUPER_ADMIN'
  const canActivate = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'

  const getStatusBadge = (status: ClassStatus) => {
    switch (status) {
      case 'ACTIVE':
        return <span className="px-2 py-1 bg-green-100 text-green-700 rounded-full text-xs">Active</span>
      case 'INACTIVE':
        return <span className="px-2 py-1 bg-red-100 text-red-700 rounded-full text-xs">Inactive</span>
      default:
        return <span className="px-2 py-1 bg-slate-100 text-slate-700 rounded-full text-xs">{status}</span>
    }
  }

  if (loading && classes.length === 0) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading classes...</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-3xl font-bold text-slate-900">Classes</h1>
        {canCreate && (
          <button
            onClick={() => navigate('/classes/create')}
            className="btn-primary flex items-center space-x-2"
          >
            <Plus className="w-4 h-4" />
            <span>Add Class</span>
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
              placeholder="Search classes..."
              className="pl-10 pr-4 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 w-full"
            />
          </div>
          <button className="btn-secondary flex items-center space-x-2">
            <Filter className="w-4 h-4" />
            <span>Filters</span>
          </button>
        </div>
      </div>

      {/* Class Data Grid */}
      <div className="card">
        {classes.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-slate-500 mb-4">No classes found</p>
            {canCreate && (
              <button
                onClick={() => navigate('/classes/create')}
                className="btn-primary"
              >
                Create First Class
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
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Department</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Capacity</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Status</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Created</th>
                  <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Actions</th>
                </tr>
              </thead>
              <tbody>
                {classes.map((classItem, index) => (
                  <tr 
                    key={classItem.id} 
                    className={`border-b border-slate-200 hover:bg-primary-50 transition-colors cursor-pointer ${index % 2 === 0 ? 'bg-white' : 'bg-slate-50'}`}
                    onClick={() => navigate(`/classes/${classItem.id}`)}
                  >
                    <td className="py-4 px-4 text-sm text-slate-900 font-semibold">{classItem.name}</td>
                    <td className="py-4 px-4 text-sm text-slate-600 font-medium">{classItem.code}</td>
                    <td className="py-4 px-4 text-sm text-slate-600">{classItem.departmentName || '-'}</td>
                    <td className="py-4 px-4 text-sm text-slate-600">{classItem.capacity || '-'}</td>
                    <td className="py-4 px-4">{getStatusBadge(classItem.status)}</td>
                    <td className="py-4 px-4 text-sm text-slate-500">
                      {format(new Date(classItem.createdAt), 'MMM dd, yyyy')}
                    </td>
                    <td className="py-4 px-4 text-sm">
                      <div className="flex items-center space-x-2" onClick={(e) => e.stopPropagation()}>
                        <button
                          onClick={() => navigate(`/classes/${classItem.id}`)}
                          className="p-2 bg-blue-50 text-blue-600 rounded hover:bg-blue-100 transition-colors"
                          title="View"
                        >
                          View
                        </button>
                        {canEdit && (
                          <button
                            onClick={() => navigate(`/classes/${classItem.id}/edit`)}
                            className="p-2 bg-green-50 text-green-600 rounded hover:bg-green-100 transition-colors"
                            title="Edit"
                          >
                            <Edit className="w-4 h-4" />
                          </button>
                        )}
                        {canActivate && (
                          <>
                            {classItem.status === 'ACTIVE' ? (
                              <button
                                onClick={() => handleDeactivate(classItem.id)}
                                className="p-2 bg-amber-50 text-amber-600 rounded hover:bg-amber-100 transition-colors"
                                title="Deactivate"
                              >
                                <PowerOff className="w-4 h-4" />
                              </button>
                            ) : (
                              <button
                                onClick={() => handleActivate(classItem.id)}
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
                            onClick={() => handleDelete(classItem.id)}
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

export default ClassListPage
