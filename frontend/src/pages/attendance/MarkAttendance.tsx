import { useState, useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { createAttendance } from '../../store/attendanceSlice'
import { fetchStudents } from '../../store/studentSlice'
import { fetchClasses } from '../../store/classSlice'
import type { AppDispatch } from '../../store'
import type { RootState } from '../../store'
import { AttendanceStatus } from '../../types/attendance.types'
import { Calendar, Clock, Save } from 'lucide-react'

const MarkAttendance = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { user } = useSelector((state: RootState) => state.auth)
  const { students } = useSelector((state: RootState) => state.students)
  const { classes } = useSelector((state: RootState) => state.classes)
  
  // Check if user can mark attendance
  const canMarkAttendance = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN' || user?.role === 'PRINCIPAL' || user?.role === 'TEACHER'

  useEffect(() => {
    // Redirect if user doesn't have permission
    if (!canMarkAttendance) {
      navigate('/attendance')
      return
    }
  }, [canMarkAttendance, navigate])
  
  const [formData, setFormData] = useState({
    studentId: '',
    classId: '',
    attendanceDate: new Date().toISOString().split('T')[0],
    checkInTime: '',
    checkOutTime: '',
    status: AttendanceStatus.PRESENT,
    remarks: ''
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    // Fetch students and classes for dropdowns
    dispatch(fetchStudents({ page: 0, size: 100 }))
    dispatch(fetchClasses())
  }, [dispatch])

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    })
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    console.log('[MarkAttendance] Form data:', formData)

    try {
      const result = await dispatch(createAttendance(formData))
      console.log('[MarkAttendance] Result:', result)
      
      if (result.type === 'attendance/create/fulfilled') {
        navigate('/attendance')
      } else {
        setError('Failed to mark attendance')
      }
    } catch (err: any) {
      console.error('[MarkAttendance] Error:', err)
      setError(err.message || 'Failed to mark attendance')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-2xl mx-auto">
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-slate-900">Mark Attendance</h1>
        <p className="text-slate-500">Record student attendance for today</p>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-6">
          {error}
        </div>
      )}

      <div className="bg-white rounded-lg shadow p-6">
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label htmlFor="studentId" className="block text-sm font-medium text-slate-700 mb-2">
              Student
            </label>
            <select
              id="studentId"
              name="studentId"
              value={formData.studentId}
              onChange={handleChange}
              className="input"
              required
            >
              <option value="">Select Student</option>
              {students.map((student) => (
                <option key={student.id} value={student.id}>
                  {student.firstName} {student.lastName} ({student.studentId})
                </option>
              ))}
            </select>
          </div>

          <div>
            <label htmlFor="classId" className="block text-sm font-medium text-slate-700 mb-2">
              Class
            </label>
            <select
              id="classId"
              name="classId"
              value={formData.classId}
              onChange={handleChange}
              className="input"
              required
            >
              <option value="">Select Class</option>
              {classes.map((schoolClass) => (
                <option key={schoolClass.id} value={schoolClass.id}>
                  {schoolClass.name} ({schoolClass.code})
                </option>
              ))}
            </select>
          </div>

          <div>
            <label htmlFor="attendanceDate" className="block text-sm font-medium text-slate-700 mb-2">
              Date
            </label>
            <div className="relative">
              <Calendar className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-slate-400" />
              <input
                id="attendanceDate"
                name="attendanceDate"
                type="date"
                value={formData.attendanceDate}
                onChange={handleChange}
                className="input pl-10"
                required
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label htmlFor="checkInTime" className="block text-sm font-medium text-slate-700 mb-2">
                Check In Time
              </label>
              <div className="relative">
                <Clock className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-slate-400" />
                <input
                  id="checkInTime"
                  name="checkInTime"
                  type="time"
                  value={formData.checkInTime}
                  onChange={handleChange}
                  className="input pl-10"
                />
              </div>
            </div>

            <div>
              <label htmlFor="checkOutTime" className="block text-sm font-medium text-slate-700 mb-2">
                Check Out Time
              </label>
              <div className="relative">
                <Clock className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-slate-400" />
                <input
                  id="checkOutTime"
                  name="checkOutTime"
                  type="time"
                  value={formData.checkOutTime}
                  onChange={handleChange}
                  className="input pl-10"
                />
              </div>
            </div>
          </div>

          <div>
            <label htmlFor="status" className="block text-sm font-medium text-slate-700 mb-2">
              Status
            </label>
            <select
              id="status"
              name="status"
              value={formData.status}
              onChange={handleChange}
              className="input"
              required
            >
              <option value={AttendanceStatus.PRESENT}>Present</option>
              <option value={AttendanceStatus.ABSENT}>Absent</option>
              <option value={AttendanceStatus.LATE}>Late</option>
              <option value={AttendanceStatus.EXCUSED}>Excused</option>
              <option value={AttendanceStatus.HALF_DAY}>Half Day</option>
            </select>
          </div>

          <div>
            <label htmlFor="remarks" className="block text-sm font-medium text-slate-700 mb-2">
              Remarks (Optional)
            </label>
            <textarea
              id="remarks"
              name="remarks"
              value={formData.remarks}
              onChange={handleChange}
              className="input"
              rows={3}
              placeholder="Add any additional notes..."
            />
          </div>

          <div className="flex items-center space-x-4">
            <button
              type="submit"
              disabled={loading}
              className="btn-primary flex items-center"
            >
              <Save className="h-5 w-5 mr-2" />
              {loading ? 'Saving...' : 'Save Attendance'}
            </button>
            <button
              type="button"
              onClick={() => navigate('/attendance')}
              className="btn-secondary"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default MarkAttendance
