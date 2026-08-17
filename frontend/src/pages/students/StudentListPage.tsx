import { useEffect, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { fetchStudents, deleteStudent } from '../../store/studentSlice'
import type { RootState } from '../../store'
import type { AppDispatch } from '../../store'
import { Plus, Search, Filter, Edit, Trash2, User } from 'lucide-react'
import type { StudentStatus } from '../../types/school.types'
import { format } from 'date-fns'

const StudentListPage = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { students, loading, error, pagination } = useSelector((state: RootState) => state.students)
  const { user } = useSelector((state: RootState) => state.auth)

  const [currentPage, setCurrentPage] = useState(0)
  const [pageSize] = useState(20)

  useEffect(() => {
    dispatch(fetchStudents({ page: currentPage, size: pageSize }))
  }, [dispatch, currentPage, pageSize])

  const handleDelete = async (id: string) => {
    if (window.confirm('Are you sure you want to delete this student? This action cannot be undone.')) {
      await dispatch(deleteStudent(id))
    }
  }

  const handlePageChange = (page: number) => {
    setCurrentPage(page)
  }

  const canCreate = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canEdit = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canDelete = user?.role === 'SUPER_ADMIN'

  const getStatusBadge = (status: StudentStatus) => {
    switch (status) {
      case 'ACTIVE':
        return <span className="px-2 py-1 bg-green-100 text-green-700 rounded-full text-xs">Active</span>
      case 'INACTIVE':
        return <span className="px-2 py-1 bg-slate-100 text-slate-700 rounded-full text-xs">Inactive</span>
      case 'SUSPENDED':
        return <span className="px-2 py-1 bg-red-100 text-red-700 rounded-full text-xs">Suspended</span>
      case 'GRADUATED':
        return <span className="px-2 py-1 bg-blue-100 text-blue-700 rounded-full text-xs">Graduated</span>
      case 'TRANSFERRED':
        return <span className="px-2 py-1 bg-purple-100 text-purple-700 rounded-full text-xs">Transferred</span>
      case 'WITHDRAWN':
        return <span className="px-2 py-1 bg-orange-100 text-orange-700 rounded-full text-xs">Withdrawn</span>
      default:
        return <span className="px-2 py-1 bg-slate-100 text-slate-700 rounded-full text-xs">{status}</span>
    }
  }

  if (loading && students.length === 0) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-slate-500">Loading students...</div>
      </div>
    )
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-3xl font-bold text-slate-900">Students</h1>
        {canCreate && (
          <button
            onClick={() => navigate('/students/create')}
            className="btn-primary flex items-center space-x-2"
          >
            <Plus className="w-4 h-4" />
            <span>Add Student</span>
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
              placeholder="Search students by name or ID..."
              className="pl-10 pr-4 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 w-full"
            />
          </div>
          <button className="btn-secondary flex items-center space-x-2">
            <Filter className="w-4 h-4" />
            <span>Filters</span>
          </button>
        </div>
      </div>

      {/* Student Data Grid */}
      <div className="card">
        {students.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-slate-500 mb-4">No students found</p>
            {canCreate && (
              <button
                onClick={() => navigate('/students/create')}
                className="btn-primary"
              >
                Add First Student
              </button>
            )}
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full border-collapse">
                <thead>
                  <tr className="bg-slate-50 border-b-2 border-slate-200">
                    <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Student ID</th>
                    <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Name</th>
                    <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Gender</th>
                    <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Admission Date</th>
                    <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Status</th>
                    <th className="text-left py-4 px-4 text-sm font-semibold text-slate-700 bg-slate-100">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {students.map((student, index) => (
                    <tr 
                      key={student.id} 
                      className={`border-b border-slate-200 hover:bg-primary-50 transition-colors cursor-pointer ${index % 2 === 0 ? 'bg-white' : 'bg-slate-50'}`}
                      onClick={() => navigate(`/students/${student.id}`)}
                    >
                      <td className="py-4 px-4 text-sm text-slate-900 font-medium">{student.studentId}</td>
                      <td className="py-4 px-4 text-sm text-slate-900 font-semibold">
                        {student.firstName} {student.middleName} {student.lastName}
                      </td>
                      <td className="py-4 px-4 text-sm text-slate-600">{student.gender}</td>
                      <td className="py-4 px-4 text-sm text-slate-600">
                        {format(new Date(student.admissionDate), 'MMM dd, yyyy')}
                      </td>
                      <td className="py-4 px-4">{getStatusBadge(student.studentStatus)}</td>
                      <td className="py-4 px-4 text-sm">
                        <div className="flex items-center space-x-2" onClick={(e) => e.stopPropagation()}>
                          <button
                            onClick={() => navigate(`/students/${student.id}`)}
                            className="p-2 bg-blue-50 text-blue-600 rounded hover:bg-blue-100 transition-colors"
                            title="View"
                          >
                            <User className="w-4 h-4" />
                          </button>
                          {canEdit && (
                            <button
                              onClick={() => navigate(`/students/${student.id}/edit`)}
                              className="p-2 bg-green-50 text-green-600 rounded hover:bg-green-100 transition-colors"
                              title="Edit"
                            >
                              <Edit className="w-4 h-4" />
                            </button>
                          )}
                          {canDelete && (
                            <button
                              onClick={() => handleDelete(student.id)}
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

            {/* Pagination */}
            {pagination.totalPages > 1 && (
              <div className="flex items-center justify-between mt-4 pt-4 border-t border-slate-200">
                <div className="text-sm text-slate-500">
                  Showing {pagination.page * pagination.size + 1} to{' '}
                  {Math.min((pagination.page + 1) * pagination.size, pagination.totalElements)} of{' '}
                  {pagination.totalElements} students
                </div>
                <div className="flex items-center space-x-2">
                  <button
                    onClick={() => handlePageChange(pagination.page - 1)}
                    disabled={pagination.page === 0}
                    className="px-3 py-1 border border-slate-300 rounded hover:bg-slate-50 disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    Previous
                  </button>
                  {Array.from({ length: pagination.totalPages }, (_, i) => (
                    <button
                      key={i}
                      onClick={() => handlePageChange(i)}
                      className={`px-3 py-1 border rounded ${
                        pagination.page === i
                          ? 'bg-primary-600 text-white border-primary-600'
                          : 'border-slate-300 hover:bg-slate-50'
                      }`}
                    >
                      {i + 1}
                    </button>
                  ))}
                  <button
                    onClick={() => handlePageChange(pagination.page + 1)}
                    disabled={pagination.page === pagination.totalPages - 1}
                    className="px-3 py-1 border border-slate-300 rounded hover:bg-slate-50 disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    Next
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  )
}

export default StudentListPage
