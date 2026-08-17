import { ReactNode, useState, useEffect } from 'react'
import { useAuth } from '../hooks/useAuth'
import { Link, useNavigate } from 'react-router-dom'
import {
  LayoutDashboard,
  Users,
  GraduationCap,
  BookOpen,
  Calendar,
  DollarSign,
  LogOut,
  Menu,
  Bell,
  Search,
  ChevronDown,
  ChevronRight,
  Receipt,
  CreditCard,
  FileText,
  Megaphone,
  Mail,
  MessageSquare,
  CheckCircle,
  TrendingUp,
  HelpCircle,
  X,
  UserPlus
} from 'lucide-react'
import apiClient from '../services/api'
import type { Notification } from '../types/communication'
import sicmssLogo from '../assets/images/sicmss_logo.jpeg'
import PasswordChangePrompt from '../components/PasswordChangePrompt'

interface DashboardLayoutProps {
  children: ReactNode
}

const DashboardLayout = ({ children }: DashboardLayoutProps) => {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)
  const [sidebarOpen, setSidebarOpen] = useState(true)
  const [isMobile, setIsMobile] = useState(false)
  const [financeExpanded, setFinanceExpanded] = useState(false)
  const [adminExpanded, setAdminExpanded] = useState(false)
  const [communicationExpanded, setCommunicationExpanded] = useState(false)
  const [attendanceExpanded, setAttendanceExpanded] = useState(false)
  const [gradesExpanded, setGradesExpanded] = useState(false)
  const [notifications, setNotifications] = useState<Notification[]>([])
  const [showNotifications, setShowNotifications] = useState(false)
  const [unreadCount, setUnreadCount] = useState(0)

  useEffect(() => {
    const checkMobile = () => {
      setIsMobile(window.innerWidth < 1024)
      if (window.innerWidth < 1024) {
        setSidebarOpen(false)
        setSidebarCollapsed(false)
      } else {
        setSidebarOpen(true)
      }
    }

    checkMobile()
    window.addEventListener('resize', checkMobile)
    return () => window.removeEventListener('resize', checkMobile)
  }, [])

  useEffect(() => {
    fetchNotifications()
  }, [])

  const toggleSidebar = () => {
    if (isMobile) {
      setSidebarOpen(!sidebarOpen)
    } else {
      setSidebarCollapsed(!sidebarCollapsed)
    }
  }

  const fetchNotifications = async () => {
    try {
      const response = await apiClient.get('/notifications')
      const notificationsData = response.data.data || []
      setNotifications(notificationsData)
      setUnreadCount(notificationsData.filter((n: Notification) => !n.isRead).length)
    } catch (error) {
      console.error('Failed to fetch notifications:', error)
    }
  }

  const markAsRead = async (notificationId: string) => {
    try {
      await apiClient.put(`/notifications/${notificationId}/read`)
      setNotifications(prev => prev.map(n => 
        n.id === notificationId ? { ...n, isRead: true } : n
      ))
      setUnreadCount(prev => Math.max(0, prev - 1))
    } catch (error) {
      console.error('Failed to mark notification as read:', error)
    }
  }

  const markAllAsRead = async () => {
    try {
      await apiClient.put('/notifications/read-all')
      setNotifications(prev => prev.map(n => ({ ...n, isRead: true })))
      setUnreadCount(0)
    } catch (error) {
      console.error('Failed to mark all notifications as read:', error)
    }
  }

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const canAccessAdmin = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN'
  const canAccessFinance = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN' || user?.role === 'ACCOUNTANT'
  const canAccessAttendance = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN' || user?.role === 'PRINCIPAL' || user?.role === 'TEACHER'
  const canAccessGrades = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN' || user?.role === 'PRINCIPAL' || user?.role === 'TEACHER' || user?.role === 'STUDENT' || user?.role === 'PARENT'
  const canAccessCommunication = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN' || user?.role === 'PRINCIPAL' || user?.role === 'TEACHER' || user?.role === 'STUDENT' || user?.role === 'PARENT'
  const canAccessHelpDesk = user?.role === 'SUPER_ADMIN' || user?.role === 'SCHOOL_ADMIN' || user?.role === 'TEACHER' || user?.role === 'PARENT' || user?.role === 'LIBRARIAN' || user?.role === 'TRANSPORT_MANAGER'

  // Role-specific navigation items
  const getNavigationItems = () => {
    const baseItems = [
      { name: 'Dashboard', icon: LayoutDashboard, path: '/dashboard' },
    ]

    const roleItems: Record<string, any[]> = {
      SUPER_ADMIN: [
        { name: 'Students', icon: GraduationCap, path: '/students' },
        { name: 'Departments', icon: BookOpen, path: '/departments' },
        { name: 'Classes', icon: Users, path: '/classes' },
        { name: 'Academic Years', icon: Calendar, path: '/academic-years' },
      ],
      SCHOOL_ADMIN: [
        { name: 'Students', icon: GraduationCap, path: '/students' },
        { name: 'Departments', icon: BookOpen, path: '/departments' },
        { name: 'Classes', icon: Users, path: '/classes' },
        { name: 'Academic Years', icon: Calendar, path: '/academic-years' },
      ],
      TEACHER: [
        { name: 'My Classes', icon: Users, path: '/classes' },
        { name: 'Students', icon: GraduationCap, path: '/students' },
      ],
      STUDENT: [
        { name: 'My Classes', icon: Users, path: '/classes' },
        { name: 'My Grades', icon: TrendingUp, path: '/grades' },
      ],
      PARENT: [
        { name: 'My Children', icon: GraduationCap, path: '/students' },
        { name: 'Attendance', icon: Calendar, path: '/attendance' },
        { name: 'Grades', icon: TrendingUp, path: '/grades' },
        { name: 'Fees', icon: DollarSign, path: '/finance/student-fees' },
      ],
      ACCOUNTANT: [
        { name: 'Fee Structures', icon: Receipt, path: '/finance/fees' },
        { name: 'Student Fees', icon: DollarSign, path: '/finance/student-fees' },
        { name: 'Payments', icon: CreditCard, path: '/finance/payments' },
        { name: 'Invoices', icon: FileText, path: '/finance/invoices' },
      ],
    }

    return [...baseItems, ...(roleItems[user?.role || ''] || [])]
  }

  const navigationItems = getNavigationItems()

  const adminSubItems = [
    { name: 'Create Account', icon: UserPlus, path: '/admin/users/create' },
  ]

  const financeSubItems = [
    { name: 'Finance Dashboard', icon: LayoutDashboard, path: '/finance' },
    { name: 'Fee Categories', icon: Receipt, path: '/finance/fee-categories' },
    { name: 'Fee Structures', icon: Receipt, path: '/finance/fees' },
    { name: 'Student Fees', icon: DollarSign, path: '/finance/student-fees' },
    { name: 'Payments', icon: CreditCard, path: '/finance/payments' },
    { name: 'Invoices', icon: FileText, path: '/finance/invoices' },
    { name: 'Financial Statement', icon: FileText, path: '/finance/student-statement' },
    { name: 'Exchange Rates', icon: TrendingUp, path: '/finance/exchange-rates' },
    { name: 'Payment Config', icon: CreditCard, path: '/finance/payment-config' },
    { name: 'Financial Reports', icon: FileText, path: '/finance/reports' },
  ]

  const communicationSubItems = [
    { name: 'Announcements', icon: Megaphone, path: '/communication/announcements' },
    { name: 'Messages', icon: Mail, path: '/communication/messages' },
    { name: 'Notifications', icon: Bell, path: '/communication/notifications' },
  ]

  const attendanceSubItems = [
    { name: 'Attendance List', icon: Calendar, path: '/attendance' },
    { name: 'Mark Attendance', icon: CheckCircle, path: '/attendance/mark' },
  ]

  const gradesSubItems = [
    { name: 'Grade List', icon: TrendingUp, path: '/grades' },
    { name: 'Enter Grade', icon: BookOpen, path: '/grades/enter' },
  ]

  // RBAC: Finance module is accessible only to SUPER_ADMIN, SCHOOL_ADMIN, and ACCOUNTANT
  // This ensures that unauthorized users cannot see or access finance-related features

  return (
    <div className="min-h-screen bg-slate-50 flex">
      {/* Password Change Prompt */}
      <PasswordChangePrompt />
      
      {/* Mobile Overlay */}
      {isMobile && sidebarOpen && (
        <div
          className="fixed inset-0 bg-black bg-opacity-50 z-20"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      {/* Sidebar */}
      <aside
        className={`fixed left-0 top-0 h-full bg-gradient-to-b from-primary-600 to-accent-600 text-white transition-all duration-300 z-30 flex flex-col ${
          isMobile ? (sidebarOpen ? 'w-64' : '-translate-x-full') : sidebarCollapsed ? 'w-20' : 'w-64'
        }`}
      >
        {/* Logo/Header */}
        <div className="p-4 border-b border-primary-500/30 flex-shrink-0 flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <img 
              src={sicmssLogo} 
              alt="SICSS Logo" 
              className="w-10 h-10 object-contain rounded-lg"
            />
            {!(isMobile || sidebarCollapsed) && (
              <div>
                <h1 className="font-bold text-lg">SICSS</h1>
                <p className="text-xs text-primary-200">School Management</p>
              </div>
            )}
          </div>
          {isMobile && (
            <button
              onClick={() => setSidebarOpen(false)}
              className="p-2 hover:bg-primary-500/50 rounded-lg"
            >
              <X className="w-5 h-5" />
            </button>
          )}
        </div>

        {/* Scrollable Navigation Area */}
        <nav className="flex-1 overflow-y-auto p-4 space-y-2">
          {navigationItems.map((item) => (
            <Link
              key={item.path}
              to={item.path}
              onClick={() => isMobile && setSidebarOpen(false)}
              className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors"
            >
              <item.icon className="w-5 h-5" />
              {!(isMobile || sidebarCollapsed) && <span>{item.name}</span>}
            </Link>
          ))}

          {canAccessAdmin && !(isMobile || sidebarCollapsed) && (
            <div className="space-y-1">
              <button
                onClick={() => setAdminExpanded(!adminExpanded)}
                className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors w-full"
              >
                <UserPlus className="w-5 h-5" />
                <span>User Management</span>
                {adminExpanded ? <ChevronDown className="w-4 h-4 ml-auto" /> : <ChevronRight className="w-4 h-4 ml-auto" />}
              </button>
              {adminExpanded && (
                <div className="pl-8 space-y-1">
                  {adminSubItems.map((item) => (
                    <Link
                      key={item.path}
                      to={item.path}
                      onClick={() => isMobile && setSidebarOpen(false)}
                      className="flex items-center space-x-3 px-4 py-2 rounded-lg hover:bg-primary-500/50 transition-colors text-sm"
                    >
                      <item.icon className="w-4 h-4" />
                      <span>{item.name}</span>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          )}

          {canAccessAdmin && (isMobile || sidebarCollapsed) && (
            <Link
              to="/admin/users/create"
              onClick={() => isMobile && setSidebarOpen(false)}
              className="flex items-center justify-center px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors"
            >
              <UserPlus className="w-5 h-5" />
            </Link>
          )}

          {canAccessFinance && !(isMobile || sidebarCollapsed) && (
            <div className="space-y-1">
              <button
                onClick={() => setFinanceExpanded(!financeExpanded)}
                className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors w-full"
              >
                <DollarSign className="w-5 h-5" />
                <span>Finance</span>
                {financeExpanded ? <ChevronDown className="w-4 h-4 ml-auto" /> : <ChevronRight className="w-4 h-4 ml-auto" />}
              </button>
              {financeExpanded && (
                <div className="pl-8 space-y-1">
                  {financeSubItems.map((item) => (
                    <Link
                      key={item.path}
                      to={item.path}
                      onClick={() => isMobile && setSidebarOpen(false)}
                      className="flex items-center space-x-3 px-4 py-2 rounded-lg hover:bg-primary-500/50 transition-colors text-sm"
                    >
                      <item.icon className="w-4 h-4" />
                      <span>{item.name}</span>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          )}

          {canAccessFinance && (isMobile || sidebarCollapsed) && (
            <Link
              to="/finance"
              onClick={() => isMobile && setSidebarOpen(false)}
              className="flex items-center justify-center px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors"
            >
              <DollarSign className="w-5 h-5" />
            </Link>
          )}

          {canAccessCommunication && !(isMobile || sidebarCollapsed) && (
            <div className="space-y-1">
              <button
                onClick={() => setCommunicationExpanded(!communicationExpanded)}
                className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors w-full"
              >
                <MessageSquare className="w-5 h-5" />
                <span>Communication</span>
                {communicationExpanded ? <ChevronDown className="w-4 h-4 ml-auto" /> : <ChevronRight className="w-4 h-4 ml-auto" />}
              </button>
              {communicationExpanded && (
                <div className="pl-8 space-y-1">
                  {communicationSubItems.map((item) => (
                    <Link
                      key={item.path}
                      to={item.path}
                      onClick={() => isMobile && setSidebarOpen(false)}
                      className="flex items-center space-x-3 px-4 py-2 rounded-lg hover:bg-primary-500/50 transition-colors text-sm"
                    >
                      <item.icon className="w-4 h-4" />
                      <span>{item.name}</span>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          )}

          {canAccessCommunication && (isMobile || sidebarCollapsed) && (
            <Link
              to="/communication/announcements"
              onClick={() => isMobile && setSidebarOpen(false)}
              className="flex items-center justify-center px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors"
            >
              <MessageSquare className="w-5 h-5" />
            </Link>
          )}

          {canAccessAttendance && !(isMobile || sidebarCollapsed) && (
            <div className="space-y-1">
              <button
                onClick={() => setAttendanceExpanded(!attendanceExpanded)}
                className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors w-full"
              >
                <CheckCircle className="w-5 h-5" />
                <span>Attendance</span>
                {attendanceExpanded ? <ChevronDown className="w-4 h-4 ml-auto" /> : <ChevronRight className="w-4 h-4 ml-auto" />}
              </button>
              {attendanceExpanded && (
                <div className="pl-8 space-y-1">
                  {attendanceSubItems.map((item) => (
                    <Link
                      key={item.path}
                      to={item.path}
                      onClick={() => isMobile && setSidebarOpen(false)}
                      className="flex items-center space-x-3 px-4 py-2 rounded-lg hover:bg-primary-500/50 transition-colors text-sm"
                    >
                      <item.icon className="w-4 h-4" />
                      <span>{item.name}</span>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          )}

          {canAccessAttendance && (isMobile || sidebarCollapsed) && (
            <Link
              to="/attendance"
              onClick={() => isMobile && setSidebarOpen(false)}
              className="flex items-center justify-center px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors"
            >
              <CheckCircle className="w-5 h-5" />
            </Link>
          )}

          {canAccessGrades && !(isMobile || sidebarCollapsed) && (
            <div className="space-y-1">
              <button
                onClick={() => setGradesExpanded(!gradesExpanded)}
                className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors w-full"
              >
                <TrendingUp className="w-5 h-5" />
                <span>Grades</span>
                {gradesExpanded ? <ChevronDown className="w-4 h-4 ml-auto" /> : <ChevronRight className="w-4 h-4 ml-auto" />}
              </button>
              {gradesExpanded && (
                <div className="pl-8 space-y-1">
                  {gradesSubItems.map((item) => (
                    <Link
                      key={item.path}
                      to={item.path}
                      onClick={() => isMobile && setSidebarOpen(false)}
                      className="flex items-center space-x-3 px-4 py-2 rounded-lg hover:bg-primary-500/50 transition-colors text-sm"
                    >
                      <item.icon className="w-4 h-4" />
                      <span>{item.name}</span>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          )}

          {canAccessGrades && (isMobile || sidebarCollapsed) && (
            <Link
              to="/grades"
              onClick={() => isMobile && setSidebarOpen(false)}
              className="flex items-center justify-center px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors"
            >
              <TrendingUp className="w-5 h-5" />
            </Link>
          )}

          {canAccessHelpDesk && !(isMobile || sidebarCollapsed) && (
            <Link
              to="/help-desk"
              onClick={() => isMobile && setSidebarOpen(false)}
              className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors"
            >
              <HelpCircle className="w-5 h-5" />
              <span>Help Desk</span>
            </Link>
          )}

          {canAccessHelpDesk && (isMobile || sidebarCollapsed) && (
            <Link
              to="/help-desk"
              onClick={() => isMobile && setSidebarOpen(false)}
              className="flex items-center justify-center px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors"
            >
              <HelpCircle className="w-5 h-5" />
            </Link>
          )}
        </nav>

        {/* Fixed Bottom Area */}
        <div className="p-4 border-t border-primary-500/30 flex-shrink-0">
          <button
            onClick={handleLogout}
            className="flex items-center space-x-3 px-4 py-3 rounded-lg hover:bg-primary-500/50 transition-colors w-full"
          >
            <LogOut className="w-5 h-5" />
            {!(isMobile || sidebarCollapsed) && <span>Logout</span>}
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className={`flex-1 transition-all duration-300 ${
        isMobile ? 'ml-0' : sidebarCollapsed ? 'ml-20' : 'ml-64'
      }`}>
        {/* Header */}
        <header className="bg-white shadow-sm border-b border-slate-200 sticky top-0 z-20">
          <div className="flex items-center justify-between px-6 py-4">
            <div className="flex items-center space-x-4">
              <button
                onClick={toggleSidebar}
                className="p-2 hover:bg-slate-100 rounded-lg"
              >
                <Menu className="w-5 h-5 text-slate-600" />
              </button>
              <div className="relative">
                <Search className="w-5 h-5 text-slate-400 absolute left-3 top-1/2 transform -translate-y-1/2" />
                <input
                  type="text"
                  placeholder="Search..."
                  className="pl-10 pr-4 py-2 border border-slate-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>
            </div>

            <div className="flex items-center space-x-4">
              <div className="relative">
                <button
                  onClick={() => setShowNotifications(!showNotifications)}
                  className="p-2 hover:bg-slate-100 rounded-lg relative"
                >
                  <Bell className="w-5 h-5 text-slate-600" />
                  {unreadCount > 0 && (
                    <span className="absolute top-1 right-1 w-5 h-5 bg-red-500 rounded-full text-white text-xs flex items-center justify-center">
                      {unreadCount > 9 ? '9+' : unreadCount}
                    </span>
                  )}
                </button>

                {showNotifications && (
                  <div className="absolute right-0 mt-2 w-80 bg-white rounded-lg shadow-lg border border-gray-200 z-50">
                    <div className="p-4 border-b border-gray-200 flex justify-between items-center">
                      <h3 className="font-semibold text-gray-900">Notifications</h3>
                      <button
                        onClick={markAllAsRead}
                        className="text-sm text-blue-600 hover:text-blue-800"
                      >
                        Mark all as read
                      </button>
                    </div>
                    <div className="max-h-96 overflow-y-auto">
                      {notifications.length === 0 ? (
                        <div className="p-4 text-center text-gray-500">
                          No notifications
                        </div>
                      ) : (
                        notifications.map((notification) => (
                          <div
                            key={notification.id}
                            className={`p-4 border-b border-gray-100 hover:bg-gray-50 cursor-pointer ${
                              !notification.isRead ? 'bg-blue-50' : ''
                            }`}
                            onClick={() => markAsRead(notification.id)}
                          >
                            <div className="flex items-start">
                              <div className="flex-1">
                                <p className="text-sm font-medium text-gray-900">{notification.title}</p>
                                <p className="text-sm text-gray-600 mt-1">{notification.message}</p>
                                <p className="text-xs text-gray-400 mt-2">
                                  {new Date(notification.createdAt).toLocaleString()}
                                </p>
                              </div>
                              {!notification.isRead && (
                                <div className="w-2 h-2 bg-blue-600 rounded-full mt-2"></div>
                              )}
                            </div>
                          </div>
                        ))
                      )}
                    </div>
                  </div>
                )}
              </div>

              <div className="flex items-center space-x-3">
                <div className="w-10 h-10 bg-primary-100 rounded-full flex items-center justify-center">
                  <span className="text-primary-600 font-semibold">
                    {user?.firstName?.[0]}{user?.lastName?.[0]}
                  </span>
                </div>
                <div className="hidden md:block">
                  <p className="text-sm font-medium text-slate-900">
                    {user?.firstName} {user?.lastName}
                  </p>
                  <p className="text-xs text-slate-500">{user?.role}</p>
                </div>
              </div>
            </div>
          </div>
        </header>

        {/* Page Content */}
        <main className="p-6">
          {children}
        </main>
      </div>
    </div>
  )
}

export default DashboardLayout
