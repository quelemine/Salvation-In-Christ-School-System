import { Navigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import DashboardLayout from '../layouts/DashboardLayout'
import AuthLayout from '../layouts/AuthLayout'
import LoginPage from '../pages/auth/LoginPage'
import ForgotPasswordPage from '../pages/auth/ForgotPasswordPage'

// Protected Route Component
const ProtectedRoute = ({ children }: { children: React.ReactNode }) => {
  const { isAuthenticated, loading } = useAuth()

  console.log('[ProtectedRoute DEBUG] isAuthenticated:', isAuthenticated)
  console.log('[ProtectedRoute DEBUG] loading:', loading)

  // Show loading spinner while restoring session
  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-slate-50">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    )
  }

  if (!isAuthenticated) {
    console.log('[ProtectedRoute DEBUG] Not authenticated, redirecting to login')
    return <Navigate to="/login" replace />
  }

  console.log('[ProtectedRoute DEBUG] Authenticated, rendering protected content')
  return <DashboardLayout>{children}</DashboardLayout>
}

// Role-based Protected Route Component
const RoleProtectedRoute = ({ 
  children, 
  allowedRoles 
}: { 
  children: React.ReactNode
  allowedRoles: string[] 
}) => {
  const { isAuthenticated, user, loading } = useAuth()

  console.log('[RoleProtectedRoute DEBUG] isAuthenticated:', isAuthenticated)
  console.log('[RoleProtectedRoute DEBUG] user role:', user?.role)
  console.log('[RoleProtectedRoute DEBUG] allowedRoles:', allowedRoles)
  console.log('[RoleProtectedRoute DEBUG] loading:', loading)

  // Show loading spinner while restoring session
  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-slate-50">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    )
  }

  if (!isAuthenticated) {
    console.log('[RoleProtectedRoute DEBUG] Not authenticated, redirecting to login')
    return <Navigate to="/login" replace />
  }

  if (!user?.role || !allowedRoles.includes(user.role)) {
    console.log('[RoleProtectedRoute DEBUG] User does not have required role, redirecting to dashboard')
    return <Navigate to="/dashboard" replace />
  }

  console.log('[RoleProtectedRoute DEBUG] User has required role, rendering protected content')
  return <DashboardLayout>{children}</DashboardLayout>
}

// Public Route Component (redirect to dashboard if authenticated)
const PublicRoute = ({ children }: { children: React.ReactNode }) => {
  const { isAuthenticated } = useAuth()

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />
  }

  return <AuthLayout>{children}</AuthLayout>
}

// Pages
import AdminDashboard from '../pages/dashboard/AdminDashboard'
import StudentDashboard from '../pages/dashboard/StudentDashboard'
import TeacherDashboard from '../pages/dashboard/TeacherDashboard'
import ParentDashboard from '../pages/dashboard/ParentDashboard'
import StudentListPage from '../pages/students/StudentListPage'
import StudentCreatePage from '../pages/students/StudentCreatePage'
import StudentEditPage from '../pages/students/StudentEditPage'
import StudentDetailsPage from '../pages/students/StudentDetailsPage'
import DepartmentListPage from '../pages/school/departments/DepartmentListPage'
import DepartmentCreatePage from '../pages/school/departments/DepartmentCreatePage'
import DepartmentEditPage from '../pages/school/departments/DepartmentEditPage'
import DepartmentDetailsPage from '../pages/school/departments/DepartmentDetailsPage'
import ClassListPage from '../pages/school/classes/ClassListPage'
import ClassCreatePage from '../pages/school/classes/ClassCreatePage'
import ClassEditPage from '../pages/school/classes/ClassEditPage'
import ClassDetailsPage from '../pages/school/classes/ClassDetailsPage'
import AcademicYearListPage from '../pages/school/academicYears/AcademicYearListPage'
import AcademicYearCreatePage from '../pages/school/academicYears/AcademicYearCreatePage'
import AcademicYearEditPage from '../pages/school/academicYears/AcademicYearEditPage'

// Finance pages
import FinanceDashboard from '../pages/FinanceDashboard'
import FeeStructureList from '../pages/FeeStructureList'
import FeeStructureCreate from '../pages/FeeStructureCreate'
import FeeStructureEdit from '../pages/FeeStructureEdit'
import StudentFeeList from '../pages/StudentFeeList'
import PaymentList from '../pages/PaymentList'
import PaymentCreate from '../pages/PaymentCreate'
import InvoiceList from '../pages/InvoiceList'
import InvoiceCreate from '../pages/InvoiceCreate'

// Communication pages
import Announcements from '../pages/Announcements'
import CreateAnnouncement from '../pages/CreateAnnouncement'
import AnnouncementDetails from '../pages/AnnouncementDetails'
import Messages from '../pages/Messages'
import ComposeMessage from '../pages/ComposeMessage'
import Notifications from '../pages/Notifications'

// Attendance pages
import AttendanceList from '../pages/attendance/AttendanceList'
import MarkAttendance from '../pages/attendance/MarkAttendance'

// Grade pages
import GradeList from '../pages/grades/GradeList'
import EnterGrade from '../pages/grades/EnterGrade'

// Help Desk
import HelpDesk from '../pages/HelpDesk'

// Settings
import ChangePassword from '../pages/settings/ChangePassword'
import ProfilePicture from '../pages/settings/ProfilePicture'

// Admin pages
import UserCreatePage from '../pages/admin/UserCreatePage'

// Sample Report Card Preview
import SampleReportCardPreview from '../pages/SampleReportCardPreview'

const DashboardPage = () => {
  const { user } = useAuth()
  console.log('[DashboardPage] User role:', user?.role)
  
  switch (user?.role) {
    case 'SUPER_ADMIN':
      return <AdminDashboard />
    case 'SCHOOL_ADMIN':
      return <AdminDashboard />
    case 'TEACHER':
      return <TeacherDashboard />
    case 'STUDENT':
      return <StudentDashboard />
    case 'PARENT':
      return <ParentDashboard />
    case 'ACCOUNTANT':
      return <FinanceDashboard />
    default:
      console.warn('[DashboardPage] Unknown role, defaulting to AdminDashboard:', user?.role)
      return <AdminDashboard />
  }
}
const StudentsPage = () => <StudentListPage />
const DepartmentsPage = () => <DepartmentListPage />
const ClassesPage = () => <ClassListPage />
const AcademicYearsPage = () => <AcademicYearListPage />

const FinancePage = () => <FinanceDashboard />
const FeeStructuresPage = () => <FeeStructureList />
const FeeStructureCreatePage = () => <FeeStructureCreate />
const FeeStructureEditPage = () => <FeeStructureEdit />
const StudentFeesPage = () => <StudentFeeList />
const PaymentsPage = () => <PaymentList />
const PaymentCreatePage = () => <PaymentCreate />
const InvoicesPage = () => <InvoiceList />
const InvoiceCreatePage = () => <InvoiceCreate />

const AnnouncementsPage = () => <Announcements />
const CreateAnnouncementPage = () => <CreateAnnouncement />
const AnnouncementDetailsPage = () => <AnnouncementDetails />
const MessagesPage = () => <Messages />
const ComposeMessagePage = () => <ComposeMessage />
const NotificationsPage = () => <Notifications />

const AttendanceListPage = () => <AttendanceList />
const MarkAttendancePage = () => <MarkAttendance />

const GradeListPage = () => <GradeList />
const EnterGradePage = () => <EnterGrade />

const HelpDeskPage = () => <HelpDesk />

const UserCreatePageComponent = () => <UserCreatePage />

const CommunicationPage = () => (
  <div>
    <h1 className="text-3xl font-bold text-slate-900 mb-4">Communication</h1>
    <p className="text-slate-600">Communication Center</p>
  </div>
)

const SettingsPage = () => <ChangePassword />
const ProfilePicturePage = () => <ProfilePicture />

// Route configuration
export const routes = [
  // Public routes
  {
    path: '/login',
    element: <PublicRoute><LoginPage /></PublicRoute>,
  },
  {
    path: '/forgot-password',
    element: <PublicRoute><ForgotPasswordPage /></PublicRoute>,
  },
  // Protected routes
  {
    path: '/dashboard',
    element: <ProtectedRoute><DashboardPage /></ProtectedRoute>,
  },
  {
    path: '/students',
    element: <ProtectedRoute><StudentsPage /></ProtectedRoute>,
  },
  {
    path: '/students/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><StudentCreatePage /></RoleProtectedRoute>,
  },
  {
    path: '/students/:id',
    element: <ProtectedRoute><StudentDetailsPage /></ProtectedRoute>,
  },
  {
    path: '/students/:id/edit',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><StudentEditPage /></RoleProtectedRoute>,
  },
  // Department routes
  {
    path: '/departments',
    element: <ProtectedRoute><DepartmentsPage /></ProtectedRoute>,
  },
  {
    path: '/departments/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><DepartmentCreatePage /></RoleProtectedRoute>,
  },
  {
    path: '/departments/:id',
    element: <ProtectedRoute><DepartmentDetailsPage /></ProtectedRoute>,
  },
  {
    path: '/departments/:id/edit',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><DepartmentEditPage /></RoleProtectedRoute>,
  },
  // Class routes
  {
    path: '/classes',
    element: <ProtectedRoute><ClassesPage /></ProtectedRoute>,
  },
  {
    path: '/classes/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><ClassCreatePage /></RoleProtectedRoute>,
  },
  {
    path: '/classes/:id',
    element: <ProtectedRoute><ClassDetailsPage /></ProtectedRoute>,
  },
  {
    path: '/classes/:id/edit',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><ClassEditPage /></RoleProtectedRoute>,
  },
  // Academic Year routes
  {
    path: '/academic-years',
    element: <ProtectedRoute><AcademicYearsPage /></ProtectedRoute>,
  },
  {
    path: '/academic-years/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><AcademicYearCreatePage /></RoleProtectedRoute>,
  },
  {
    path: '/academic-years/:id/edit',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><AcademicYearEditPage /></RoleProtectedRoute>,
  },
  // Finance routes
  {
    path: '/finance',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT']}><FinancePage /></RoleProtectedRoute>,
  },
  {
    path: '/finance/fees',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT']}><FeeStructuresPage /></RoleProtectedRoute>,
  },
  {
    path: '/finance/fees/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT']}><FeeStructureCreatePage /></RoleProtectedRoute>,
  },
  {
    path: '/finance/fees/:id/edit',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT']}><FeeStructureEditPage /></RoleProtectedRoute>,
  },
  {
    path: '/finance/student-fees',
    element: <ProtectedRoute><StudentFeesPage /></ProtectedRoute>,
  },
  {
    path: '/finance/payments',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT']}><PaymentsPage /></RoleProtectedRoute>,
  },
  {
    path: '/finance/payments/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT']}><PaymentCreatePage /></RoleProtectedRoute>,
  },
  {
    path: '/finance/invoices',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT']}><InvoicesPage /></RoleProtectedRoute>,
  },
  {
    path: '/finance/invoices/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'ACCOUNTANT']}><InvoiceCreatePage /></RoleProtectedRoute>,
  },
  {
    path: '/finance/fee-categories',
    element: <ProtectedRoute><div className="p-6"><h1 className="text-2xl font-bold">Fee Categories</h1><p className="text-gray-600">Manage fee categories</p></div></ProtectedRoute>,
  },
  {
    path: '/finance/student-statement',
    element: <ProtectedRoute><div className="p-6"><h1 className="text-2xl font-bold">Student Financial Statement</h1><p className="text-gray-600">View student financial statements</p></div></ProtectedRoute>,
  },
  {
    path: '/finance/exchange-rates',
    element: <ProtectedRoute><div className="p-6"><h1 className="text-2xl font-bold">Exchange Rates</h1><p className="text-gray-600">Manage currency exchange rates</p></div></ProtectedRoute>,
  },
  {
    path: '/finance/payment-config',
    element: <ProtectedRoute><div className="p-6"><h1 className="text-2xl font-bold">Payment Configuration</h1><p className="text-gray-600">Configure payment methods</p></div></ProtectedRoute>,
  },
  {
    path: '/finance/reports',
    element: <ProtectedRoute><div className="p-6"><h1 className="text-2xl font-bold">Financial Reports</h1><p className="text-gray-600">View financial reports</p></div></ProtectedRoute>,
  },
  // Communication routes
  {
    path: '/communication/announcements',
    element: <ProtectedRoute><AnnouncementsPage /></ProtectedRoute>,
  },
  {
    path: '/communication/announcements/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER']}><CreateAnnouncementPage /></RoleProtectedRoute>,
  },
  {
    path: '/communication/announcements/:id',
    element: <ProtectedRoute><AnnouncementDetailsPage /></ProtectedRoute>,
  },
  {
    path: '/communication/messages',
    element: <ProtectedRoute><MessagesPage /></ProtectedRoute>,
  },
  {
    path: '/communication/messages/compose',
    element: <ProtectedRoute><ComposeMessagePage /></ProtectedRoute>,
  },
  {
    path: '/communication/notifications',
    element: <ProtectedRoute><NotificationsPage /></ProtectedRoute>,
  },
  {
    path: '/communication',
    element: <ProtectedRoute><CommunicationPage /></ProtectedRoute>,
  },
  // Attendance routes
  {
    path: '/attendance',
    element: <ProtectedRoute><AttendanceListPage /></ProtectedRoute>,
  },
  {
    path: '/attendance/mark',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER']}><MarkAttendancePage /></RoleProtectedRoute>,
  },
  // Grade routes
  {
    path: '/grades',
    element: <ProtectedRoute><GradeListPage /></ProtectedRoute>,
  },
  {
    path: '/grades/enter',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL', 'TEACHER']}><EnterGradePage /></RoleProtectedRoute>,
  },
  // Student-specific routes
  {
    path: '/students/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><StudentCreatePage /></RoleProtectedRoute>,
  },
  {
    path: '/students/:id/edit',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><StudentEditPage /></RoleProtectedRoute>,
  },
  // Help Desk routes
  {
    path: '/help-desk',
    element: <ProtectedRoute><HelpDeskPage /></ProtectedRoute>,
  },
  // Admin routes
  {
    path: '/admin/users/create',
    element: <RoleProtectedRoute allowedRoles={['SUPER_ADMIN', 'SCHOOL_ADMIN']}><UserCreatePageComponent /></RoleProtectedRoute>,
  },
  {
    path: '/settings',
    element: <ProtectedRoute><SettingsPage /></ProtectedRoute>,
  },
  {
    path: '/settings/profile-picture',
    element: <ProtectedRoute><ProfilePicturePage /></ProtectedRoute>,
  },
  // Sample Report Card Preview (for design approval)
  {
    path: '/sample-report-card',
    element: <SampleReportCardPreview />,
  },
  // Default redirect
  {
    path: '/',
    element: <Navigate to="/login" replace />,
  },
  {
    path: '*',
    element: <Navigate to="/login" replace />,
  },
]
