export interface DashboardStatistics {
  totalStudents: number
  activeStudents: number
  totalTeachers: number
  activeTeachers: number
  totalClasses: number
  activeClasses: number
  totalDepartments: number
  activeDepartments: number
  currentAcademicYear: string | null
}

export interface QuickAction {
  id: string
  title: string
  description: string
  icon: string
  path: string
  color: 'primary' | 'secondary' | 'accent' | 'success' | 'warning' | 'danger'
}

export interface RecentActivity {
  id: string
  type: 'student' | 'teacher' | 'class' | 'department' | 'academic_year'
  title: string
  description: string
  timestamp: string
  color: string
}
