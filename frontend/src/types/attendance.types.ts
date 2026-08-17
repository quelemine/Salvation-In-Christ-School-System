export enum AttendanceStatus {
  PRESENT = 'PRESENT',
  ABSENT = 'ABSENT',
  LATE = 'LATE',
  EXCUSED = 'EXCUSED',
  HALF_DAY = 'HALF_DAY'
}

export interface Attendance {
  id: string
  studentId: string
  studentFirstName: string
  studentLastName: string
  classId: string
  className: string
  attendanceDate: string
  checkInTime: string | null
  checkOutTime: string | null
  status: AttendanceStatus
  remarks: string | null
  markedById: string | null
  markedByFirstName: string | null
  markedByLastName: string | null
  createdAt: string
  updatedAt: string
}

export interface AttendanceCreate {
  studentId: string
  classId: string
  attendanceDate: string
  checkInTime?: string
  checkOutTime?: string
  status: AttendanceStatus
  remarks?: string
  markedById?: string
}

export interface AttendanceUpdate {
  attendanceDate?: string
  checkInTime?: string
  checkOutTime?: string
  status?: AttendanceStatus
  remarks?: string
}

export interface AttendanceStats {
  present: number
  absent: number
  late: number
  excused: number
  halfDay: number
  total: number
  attendancePercentage: number
}

export interface AttendanceFilters {
  studentId?: string
  classId?: string
  date?: string
  startDate?: string
  endDate?: string
  status?: AttendanceStatus
}
