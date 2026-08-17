import { useEffect, useState } from 'react'
import { useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { Link } from 'react-router-dom'
import type { RootState } from '../../store'
import { studentService } from '../../services/studentService'
import { Users, Calendar, DollarSign, Bell, MessageSquare, TrendingUp, Download } from 'lucide-react'

const ParentDashboard = () => {
  const navigate = useNavigate()
  const { user } = useSelector((state: RootState) => state.auth)
  const [children, setChildren] = useState<any[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    console.log('[ParentDashboard] Mounted for user:', user?.email, 'role:', user?.role)
    
    // Fetch children for this parent
    const fetchChildren = async () => {
      try {
        if (user?.id) {
          const childrenData = await studentService.getChildrenByParent(user.id)
          setChildren(childrenData)
          console.log('[ParentDashboard] Children fetched:', childrenData)
        }
      } catch (error) {
        console.error('[ParentDashboard] Failed to fetch children:', error)
      } finally {
        setLoading(false)
      }
    }
    
    fetchChildren()
  }, [user])

  const quickActions = [
    {
      title: 'My Children',
      description: 'View your children\'s information and progress',
      icon: Users,
      color: 'bg-blue-500',
      onClick: () => navigate('/students')
    },
    {
      title: 'Attendance',
      description: 'View attendance records',
      icon: Calendar,
      color: 'bg-green-500',
      onClick: () => navigate('/attendance')
    },
    {
      title: 'Grades',
      description: 'View academic performance',
      icon: TrendingUp,
      color: 'bg-purple-500',
      onClick: () => navigate('/grades')
    },
    {
      title: 'Fees',
      description: 'View fee payments and invoices',
      icon: DollarSign,
      color: 'bg-orange-500',
      onClick: () => navigate('/finance/student-fees')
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
      description: 'Communicate with school',
      icon: MessageSquare,
      color: 'bg-pink-500',
      onClick: () => navigate('/communication/messages')
    }
  ]

  return (
    <div className="p-6">
      <div className="mb-6">
        <h1 className="text-3xl font-bold text-slate-900">Parent Dashboard</h1>
        <p className="text-slate-600">Welcome back, {user?.firstName} {user?.lastName}</p>
      </div>

      {/* Children Overview */}
      <div className="mb-8 bg-white rounded-lg shadow-md p-6">
        <h2 className="text-xl font-semibold text-slate-900 mb-4">My Children</h2>
        {loading ? (
          <div className="text-slate-500">Loading...</div>
        ) : children.length === 0 ? (
          <div className="text-slate-500">No children linked to your account yet.</div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {children.map((child) => (
              <div key={child.id} className="border border-slate-200 rounded-lg p-4 hover:shadow-md transition-shadow">
                <div className="flex items-center justify-between mb-3">
                  <div className="flex items-center space-x-3">
                    <div className="w-12 h-12 bg-blue-100 rounded-full flex items-center justify-center">
                      <span className="text-blue-600 font-semibold text-lg">
                        {child.firstName[0]}{child.lastName[0]}
                      </span>
                    </div>
                    <div>
                      <h3 className="font-semibold text-slate-900">{child.firstName} {child.lastName}</h3>
                      <p className="text-sm text-slate-500">{child.studentId}</p>
                    </div>
                  </div>
                  <Link
                    to={`/students/${child.id}/report-card`}
                    className="flex items-center space-x-1 bg-blue-600 text-white px-3 py-1.5 rounded-lg hover:bg-blue-700 transition-colors text-xs"
                  >
                    <Download className="w-3 h-3" />
                    <span>Report</span>
                  </Link>
                </div>
                <div className="space-y-2 text-sm">
                  <div className="flex justify-between">
                    <span className="text-slate-600">Grade:</span>
                    <span className="font-medium">{child.currentClassName || '-'}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">Class:</span>
                    <span className="font-medium">{child.currentClassCode || '-'}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-600">Attendance:</span>
                    <span className="font-medium text-green-600">-</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Quick Actions */}
      <div className="mb-8">
        <h2 className="text-xl font-semibold text-slate-900 mb-4">Quick Actions</h2>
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
      </div>

      {/* Quick Stats */}
      <div className="bg-white rounded-lg shadow-md p-6">
        <h2 className="text-xl font-semibold text-slate-900 mb-4">Quick Stats</h2>
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <div className="bg-blue-50 rounded-lg p-4">
            <p className="text-sm text-slate-600">Children</p>
            <p className="text-2xl font-bold text-blue-600">{children.length}</p>
          </div>
          <div className="bg-green-50 rounded-lg p-4">
            <p className="text-sm text-slate-600">Unread Messages</p>
            <p className="text-2xl font-bold text-green-600">0</p>
          </div>
          <div className="bg-orange-50 rounded-lg p-4">
            <p className="text-sm text-slate-600">Pending Fees</p>
            <p className="text-2xl font-bold text-orange-600">$0</p>
          </div>
          <div className="bg-purple-50 rounded-lg p-4">
            <p className="text-sm text-slate-600">Open Tickets</p>
            <p className="text-2xl font-bold text-purple-600">0</p>
          </div>
        </div>
      </div>
    </div>
  )
}

export default ParentDashboard
