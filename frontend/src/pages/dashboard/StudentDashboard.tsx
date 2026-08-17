import { useEffect, useState } from 'react'
import { useSelector } from 'react-redux'
import { Link } from 'react-router-dom'
import { 
  BookOpen, 
  DollarSign,
  CheckCircle,
  User,
  TrendingUp,
  Bell,
  Download
} from 'lucide-react'
import type { RootState } from '../../store'
import { announcementService } from '../../services/communicationService'

const StudentDashboard = () => {
  const { user } = useSelector((state: RootState) => state.auth)
  const [studentData] = useState<any>(null)
  const [announcements, setAnnouncements] = useState<any[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchStudentData = async () => {
      try {
        // For students, we need to fetch their own student record
        // This would typically be done via a different endpoint or by using the user's linked student ID
        // For now, we'll skip this and show placeholder data
        console.log('[StudentDashboard] Student data fetch would go here')
      } catch (error) {
        console.error('[StudentDashboard] Failed to fetch student data:', error)
      }
    }

    const fetchAnnouncements = async () => {
      try {
        const data = await announcementService.getAllAnnouncements()
        setAnnouncements(Array.isArray(data) ? data.slice(0, 3) : [])
      } catch (error) {
        console.error('[StudentDashboard] Failed to fetch announcements:', error)
      }
    }

    fetchStudentData()
    fetchAnnouncements()
    setLoading(false)
  }, [user])

  const quickActions = [
    {
      title: 'My Grades',
      description: 'View your academic grades',
      icon: BookOpen,
      path: '/grades',
      color: 'bg-blue-500',
    },
    {
      title: 'My Attendance',
      description: 'View attendance records',
      icon: CheckCircle,
      path: '/attendance',
      color: 'bg-green-500',
    },
    {
      title: 'My Fees',
      description: 'View fee balance and payments',
      icon: DollarSign,
      path: '/finance/student-fees',
      color: 'bg-orange-500',
    },
    {
      title: 'Announcements',
      description: 'View school announcements',
      icon: Bell,
      path: '/communication/announcements',
      color: 'bg-purple-500',
    },
  ]

  return (
    <div className="p-6">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900">Student Dashboard</h1>
        <p className="text-slate-600 mt-2">
          Welcome back, {user?.firstName} {user?.lastName}
        </p>
      </div>

      {loading ? (
        <div className="flex items-center justify-center h-64">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
        </div>
      ) : (
        <>
          {/* Student Profile Card */}
          <div className="bg-white rounded-lg shadow-md p-6 mb-8">
            <div className="flex items-center justify-between mb-4">
              <h2 className="text-xl font-semibold text-slate-900">My Profile</h2>
              {studentData?.id && (
                <Link
                  to={`/students/${studentData.id}/report-card`}
                  className="flex items-center space-x-2 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
                >
                  <Download className="w-4 h-4" />
                  <span className="text-sm font-medium">Download Report Card</span>
                </Link>
              )}
            </div>
            <div className="flex items-start space-x-6">
              <div className="w-24 h-24 bg-blue-100 rounded-full flex items-center justify-center flex-shrink-0">
                {user?.profileImage ? (
                  <img src={user.profileImage} alt="Profile" className="w-full h-full rounded-full object-cover" />
                ) : (
                  <User className="w-12 h-12 text-blue-600" />
                )}
              </div>
              <div className="flex-1 grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <p className="text-sm text-slate-600">Student ID</p>
                  <p className="font-semibold text-slate-900">{studentData?.studentId || '-'}</p>
                </div>
                <div>
                  <p className="text-sm text-slate-600">Full Name</p>
                  <p className="font-semibold text-slate-900">{user?.firstName} {user?.lastName}</p>
                </div>
                <div>
                  <p className="text-sm text-slate-600">Class</p>
                  <p className="font-semibold text-slate-900">{studentData?.currentClassName || '-'}</p>
                </div>
                <div>
                  <p className="text-sm text-slate-600">Grade</p>
                  <p className="font-semibold text-slate-900">{studentData?.currentClassCode || '-'}</p>
                </div>
                <div>
                  <p className="text-sm text-slate-600">Department</p>
                  <p className="font-semibold text-slate-900">{studentData?.currentDepartmentName || '-'}</p>
                </div>
                <div>
                  <p className="text-sm text-slate-600">Academic Year</p>
                  <p className="font-semibold text-slate-900">{studentData?.currentAcademicYearName || '-'}</p>
                </div>
              </div>
            </div>
          </div>

          {/* Quick Actions */}
          <div className="mb-8">
            <h2 className="text-xl font-semibold text-slate-900 mb-4">Quick Actions</h2>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
              {quickActions.map((action) => {
                const Icon = action.icon
                return (
                  <Link
                    key={action.path}
                    to={action.path}
                    className="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow cursor-pointer group"
                  >
                    <div className={`${action.color} w-12 h-12 rounded-lg flex items-center justify-center mb-4`}>
                      <Icon className="w-6 h-6 text-white" />
                    </div>
                    <h3 className="font-semibold text-slate-900">{action.title}</h3>
                    <p className="text-sm text-slate-600">{action.description}</p>
                  </Link>
                )
              })}
            </div>
          </div>

          {/* Academic Progress */}
          <div className="bg-white rounded-lg shadow-md p-6 mb-8">
            <h2 className="text-xl font-semibold text-slate-900 mb-4">Academic Progress</h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className="bg-blue-50 rounded-lg p-4">
                <div className="flex items-center space-x-3">
                  <TrendingUp className="w-8 h-8 text-blue-600" />
                  <div>
                    <p className="text-sm text-slate-600">Current Performance</p>
                    <p className="text-2xl font-bold text-blue-600">-</p>
                  </div>
                </div>
              </div>
              <div className="bg-green-50 rounded-lg p-4">
                <div className="flex items-center space-x-3">
                  <CheckCircle className="w-8 h-8 text-green-600" />
                  <div>
                    <p className="text-sm text-slate-600">Attendance Rate</p>
                    <p className="text-2xl font-bold text-green-600">-</p>
                  </div>
                </div>
              </div>
              <div className="bg-purple-50 rounded-lg p-4">
                <div className="flex items-center space-x-3">
                  <BookOpen className="w-8 h-8 text-purple-600" />
                  <div>
                    <p className="text-sm text-slate-600">Subjects</p>
                    <p className="text-2xl font-bold text-purple-600">-</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          {/* Recent Announcements */}
          <div className="bg-white rounded-lg shadow-md p-6">
            <h2 className="text-xl font-semibold text-slate-900 mb-4">Recent Announcements</h2>
            {announcements.length === 0 ? (
              <p className="text-slate-500">No recent announcements</p>
            ) : (
              <div className="space-y-4">
                {announcements.map((announcement) => (
                  <div key={announcement.id} className="border-b border-slate-200 pb-4 last:border-0">
                    <h3 className="font-semibold text-slate-900">{announcement.title}</h3>
                    <p className="text-sm text-slate-600 mt-1">{announcement.content?.substring(0, 100)}...</p>
                    <p className="text-xs text-slate-400 mt-2">
                      {new Date(announcement.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  )
}

export default StudentDashboard
