import { useState, useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { fetchAllGrades, deleteGrade } from '../../store/gradeSlice'
import type { AppDispatch } from '../../store'
import type { RootState } from '../../store'
import { AssessmentStatus } from '../../types/grade.types'
import { BookOpen, User, Trash2, Edit, TrendingUp } from 'lucide-react'
import { GradeReportPDF } from '../../components/GradeReportPDF'

const GradeList = () => {
  const dispatch = useDispatch<AppDispatch>()
  const { user } = useSelector((state: RootState) => state.auth)
  const [gradeList, setGradeList] = useState<any[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    loadGrades()
  }, [])

  const loadGrades = async () => {
    try {
      setLoading(true)
      const result = await dispatch(fetchAllGrades({ page: 0, size: 10 }))
      if (result.type === 'grades/fetchAllGrades/fulfilled') {
        setGradeList((result.payload as any).content)
      }
    } catch (err: any) {
      setError(err.message || 'Failed to load grades')
    } finally {
      setLoading(false)
    }
  }

  const handleDelete = async (id: string) => {
    if (window.confirm('Are you sure you want to delete this grade record?')) {
      try {
        await dispatch(deleteGrade(id))
        setGradeList(gradeList.filter(g => g.id !== id))
      } catch (err: any) {
        setError(err.message || 'Failed to delete grade')
      }
    }
  }

  const generatePDFData = () => {
    // Group grades by subject for the report
    const gradesBySubject = gradeList.reduce((acc, grade) => {
      if (!acc[grade.subjectName]) {
        acc[grade.subjectName] = []
      }
      acc[grade.subjectName].push({
        subject: grade.subjectName,
        assessment: grade.assessmentTitle,
        score: grade.score,
        grade: grade.gradeLetter || '-',
        remarks: grade.remarks || 'Good performance'
      })
      return acc
    }, {} as Record<string, { subject: string; assessment: string; score: number; grade: string; remarks: string }[]>)

    const allGrades = Object.values(gradesBySubject).flat() as { subject: string; assessment: string; score: number; grade: string; remarks: string }[]

    return {
      studentName: user?.firstName && user?.lastName ? `${user.firstName} ${user.lastName}` : 'Student Name',
      studentId: 'STU001',
      className: 'Grade 10A',
      grade: '10',
      department: 'Science',
      academicYear: '2026/2027',
      grades: allGrades,
      overallPerformance: 'Good academic performance with consistent effort across all subjects.',
      date: new Date().toLocaleDateString()
    }
  }

  const getStatusColor = (status: AssessmentStatus) => {
    switch (status) {
      case AssessmentStatus.PUBLISHED:
        return 'bg-green-100 text-green-800'
      case AssessmentStatus.APPROVED:
        return 'bg-blue-100 text-blue-800'
      case AssessmentStatus.REVIEWED:
        return 'bg-purple-100 text-purple-800'
      case AssessmentStatus.SUBMITTED:
        return 'bg-yellow-100 text-yellow-800'
      case AssessmentStatus.DRAFT:
        return 'bg-gray-100 text-gray-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Grade Records</h1>
          <p className="text-slate-500">Manage student grades and assessments</p>
        </div>
        <div className="flex items-center space-x-3">
          {gradeList.length > 0 && (
            <GradeReportPDF data={generatePDFData()} />
          )}
          <button className="btn-primary">
            Enter Grade
          </button>
        </div>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
          {error}
        </div>
      )}

      <div className="bg-white rounded-lg shadow overflow-hidden">
        <table className="min-w-full divide-y divide-slate-200">
          <thead className="bg-slate-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase tracking-wider">
                Student
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase tracking-wider">
                Assessment
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase tracking-wider">
                Score
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase tracking-wider">
                Percentage
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase tracking-wider">
                Grade
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-slate-500 uppercase tracking-wider">
                Status
              </th>
              <th className="px-6 py-3 text-right text-xs font-medium text-slate-500 uppercase tracking-wider">
                Actions
              </th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-slate-200">
            {gradeList.map((grade) => (
              <tr key={grade.id} className="hover:bg-slate-50">
                <td className="px-6 py-4 whitespace-nowrap">
                  <div className="flex items-center">
                    <div className="flex-shrink-0 h-10 w-10 bg-primary-100 rounded-full flex items-center justify-center">
                      <User className="h-5 w-5 text-primary-600" />
                    </div>
                    <div className="ml-4">
                      <div className="text-sm font-medium text-slate-900">
                        {grade.studentFirstName} {grade.studentLastName}
                      </div>
                      <div className="text-sm text-slate-500">{grade.studentIdNumber}</div>
                    </div>
                  </div>
                </td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-slate-500">
                  <div className="flex items-center">
                    <BookOpen className="h-4 w-4 mr-2 text-slate-400" />
                    {grade.assessmentTitle}
                  </div>
                </td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-slate-500">
                  {grade.score} / {grade.assessmentMaximumScore}
                </td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-slate-500">
                  <div className="flex items-center">
                    <TrendingUp className="h-4 w-4 mr-2 text-slate-400" />
                    {grade.percentage}%
                  </div>
                </td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-slate-500">
                  {grade.gradeLetter || '-'}
                </td>
                <td className="px-6 py-4 whitespace-nowrap">
                  <span className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${getStatusColor(grade.status)}`}>
                    {grade.status}
                  </span>
                </td>
                <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                  <div className="flex items-center justify-end space-x-2">
                    <button className="text-primary-600 hover:text-primary-900">
                      <Edit className="h-4 w-4" />
                    </button>
                    <button
                      onClick={() => handleDelete(grade.id)}
                      className="text-red-600 hover:text-red-900"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {gradeList.length === 0 && (
        <div className="text-center py-12">
          <BookOpen className="h-12 w-12 text-slate-400 mx-auto mb-4" />
          <p className="text-slate-500">No grade records found</p>
        </div>
      )}
    </div>
  )
}

export default GradeList
