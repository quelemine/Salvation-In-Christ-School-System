import { useEffect } from 'react'
import { useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import type { RootState } from '../../store'
import { Users, BookOpen, Calendar, ClipboardList, Bell, MessageSquare, FileText } from 'lucide-react'

const TeacherDashboard = () => {
  const navigate = useNavigate()
  const { user } = useSelector((state: RootState) => state.auth)

  useEffect(() => {
    console.log('[TeacherDashboard] Mounted for user:', user?.email, 'role:', user?.role)
  }, [user])

  const quickActions = [
    {
      title: 'My Classes',
      description: 'View and manage your classes',
      icon: BookOpen,
      color: 'bg-blue-500',
      onClick: () => navigate('/classes')
    },
    {
      title: 'My Students',
      description: 'View your students',
      icon: Users,
      color: 'bg-green-500',
      onClick: () => navigate('/students')
    },
    {
      title: 'Attendance',
      description: 'Mark student attendance',
      icon: Calendar,
      color: 'bg-purple-500',
      onClick: () => navigate('/attendance/mark')
    },
    {
      title: 'Assignments',
      description: 'Manage assignments',
      icon: ClipboardList,
      color: 'bg-orange-500',
      onClick: () => navigate('/grades')
    },
    {
      title: 'Report Cards',
      description: 'Generate student report cards',
      icon: FileText,
      color: 'bg-teal-500',
      onClick: () => navigate('/students')
    },
    {
      title: 'Announcements',
      description: 'View school announcements',
      icon: Bell,
      color: 'bg-yellow-500',
      onClick: () => navigate('/communication/announcements')
    },
    {
      title: 'Messages',
      description: 'Check your messages',
      icon: MessageSquare,
      color: 'bg-pink-500',
      onClick: () => navigate('/communication/messages')
    }
  ]

  return (
    <div className="p-6">
      <div className="mb-6">
        <h1 className="text-3xl font-bold text-slate-900">Teacher Dashboard</h1>
        <p className="text-slate-600">Welcome back, {user?.firstName} {user?.lastName}</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {quickActions.map((action, index) => (
          <button
            key={index}
            onClick={action.onClick}
            className="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow text-left"
          >
            <div className={`${action.color} w-12 h-12 rounded-lg flex items-center justify-center mb-4`}>
              <action.icon className="w-6 h-6 text-white" />
            </div>
            <h3 className="text-lg font-semibold text-slate-900 mb-2">{action.title}</h3>
            <p className="text-slate-600">{action.description}</p>
          </button>
        ))}
      </div>

      <div className="mt-8 bg-white rounded-lg shadow-md p-6">
        <h2 className="text-xl font-semibold text-slate-900 mb-4">Quick Stats</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div className="bg-blue-50 rounded-lg p-4">
            <p className="text-sm text-slate-600">Total Classes</p>
            <p className="text-2xl font-bold text-blue-600">0</p>
          </div>
          <div className="bg-green-50 rounded-lg p-4">
            <p className="text-sm text-slate-600">Total Students</p>
            <p className="text-2xl font-bold text-green-600">0</p>
          </div>
          <div className="bg-purple-50 rounded-lg p-4">
            <p className="text-sm text-slate-600">Pending Tasks</p>
            <p className="text-2xl font-bold text-purple-600">0</p>
          </div>
        </div>
      </div>
    </div>
  )
}

export default TeacherDashboard
