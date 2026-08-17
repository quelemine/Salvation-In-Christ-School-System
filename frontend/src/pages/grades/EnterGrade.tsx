import { useState, useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { createGrade, fetchAllAssessments } from '../../store/gradeSlice'
import { fetchStudents } from '../../store/studentSlice'
import type { AppDispatch } from '../../store'
import type { RootState } from '../../store'
import { AssessmentStatus } from '../../types/grade.types'
import { Save, Calculator } from 'lucide-react'

const EnterGrade = () => {
  const dispatch = useDispatch<AppDispatch>()
  const navigate = useNavigate()
  const { user } = useSelector((state: RootState) => state.auth)
  const { assessments } = useSelector((state: RootState) => state.grades)
  const { students } = useSelector((state: RootState) => state.students)
  
  // Check if user can enter grades
  const canEnterGrades = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN' || user?.role === 'PRINCIPAL' || user?.role === 'TEACHER'

  useEffect(() => {
    // Redirect if user doesn't have permission
    if (!canEnterGrades) {
      navigate('/grades')
      return
    }
  }, [canEnterGrades, navigate])
  
  const [formData, setFormData] = useState({
    assessmentId: '',
    studentId: '',
    score: '',
    gradeLetter: '',
    gradePoint: '',
    remarks: '',
    status: AssessmentStatus.DRAFT
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    // Fetch assessments and students for dropdowns
    dispatch(fetchAllAssessments({ page: 0, size: 100 }))
    dispatch(fetchStudents({ page: 0, size: 100 }))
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

    console.log('[EnterGrade] Form data:', formData)

    try {
      // Convert score and gradePoint to numbers before sending
      const payload = {
        ...formData,
        score: formData.score ? parseFloat(formData.score) : 0,
        gradePoint: formData.gradePoint ? parseFloat(formData.gradePoint) : undefined,
      }
      console.log('[EnterGrade] Payload:', payload)

      const result = await dispatch(createGrade(payload))
      console.log('[EnterGrade] Result:', result)
      
      if (result.type === 'grades/createGrade/fulfilled') {
        navigate('/grades')
      } else {
        setError('Failed to enter grade')
      }
    } catch (err: any) {
      console.error('[EnterGrade] Error:', err)
      setError(err.message || 'Failed to enter grade')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-2xl mx-auto">
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-slate-900">Enter Grade</h1>
        <p className="text-slate-500">Record student assessment results</p>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded mb-6">
          {error}
        </div>
      )}

      <div className="bg-white rounded-lg shadow p-6">
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label htmlFor="assessmentId" className="block text-sm font-medium text-slate-700 mb-2">
              Assessment
            </label>
            <select
              id="assessmentId"
              name="assessmentId"
              value={formData.assessmentId}
              onChange={handleChange}
              className="input"
              required
            >
              <option value="">Select Assessment</option>
              {assessments.map((assessment) => (
                <option key={assessment.id} value={assessment.id}>
                  {assessment.title} - {assessment.subjectName}
                </option>
              ))}
            </select>
          </div>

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
            <label htmlFor="score" className="block text-sm font-medium text-slate-700 mb-2">
              Score
            </label>
            <div className="relative">
              <Calculator className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-slate-400" />
              <input
                id="score"
                name="score"
                type="number"
                step="0.01"
                value={formData.score}
                onChange={handleChange}
                className="input pl-10"
                placeholder="Enter score"
                required
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label htmlFor="gradeLetter" className="block text-sm font-medium text-slate-700 mb-2">
                Grade Letter (Optional)
              </label>
              <input
                id="gradeLetter"
                name="gradeLetter"
                type="text"
                value={formData.gradeLetter}
                onChange={handleChange}
                className="input"
                placeholder="e.g., A, B, C"
                maxLength={5}
              />
            </div>

            <div>
              <label htmlFor="gradePoint" className="block text-sm font-medium text-slate-700 mb-2">
                Grade Point (Optional)
              </label>
              <input
                id="gradePoint"
                name="gradePoint"
                type="number"
                step="0.1"
                value={formData.gradePoint}
                onChange={handleChange}
                className="input"
                placeholder="e.g., 4.0"
              />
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
              <option value={AssessmentStatus.DRAFT}>Draft</option>
              <option value={AssessmentStatus.SUBMITTED}>Submitted</option>
              <option value={AssessmentStatus.REVIEWED}>Reviewed</option>
              <option value={AssessmentStatus.APPROVED}>Approved</option>
              <option value={AssessmentStatus.PUBLISHED}>Published</option>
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
              {loading ? 'Saving...' : 'Save Grade'}
            </button>
            <button
              type="button"
              onClick={() => navigate('/grades')}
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

export default EnterGrade
