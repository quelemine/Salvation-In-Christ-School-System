import Dexie, { Table } from 'dexie'

/**
 * IndexedDB database for offline-first functionality.
 * Stores entities locally for offline access and synchronization.
 */

// Database interface
interface SICMSSDatabase extends Dexie {
  students: Table<StudentRecord>
  attendance: Table<AttendanceRecord>
  grades: Table<GradeRecord>
  payments: Table<PaymentRecord>
  sync_queue: Table<SyncQueueRecord>
  departments: Table<DepartmentRecord>
  classes: Table<ClassRecord>
  academic_years: Table<AcademicYearRecord>
}

// Record interfaces
interface StudentRecord {
  id?: string
  studentId: string
  firstName: string
  lastName: string
  email: string
  phoneNumber: string
  gender: string
  dateOfBirth: string
  nationality: string
  profileImage: string
  address: string
  medicalSummary: string
  admissionDate: string
  previousSchool: string
  departmentId: string
  classId: string
  academicYearId: string
  syncVersion: number
  lastSyncedAt: string
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
  // Additional fields for student cache
  admissionNumber?: string
  middleName?: string
  studentStatus?: string
  userId?: string | null
  currentClassId?: string | null
  currentClassName?: string | null
  currentClassCode?: string | null
  currentAcademicYearId?: string | null
  currentAcademicYearName?: string | null
  currentDepartmentId?: string | null
  currentDepartmentName?: string | null
  currentDepartmentCode?: string | null
  cachedAt?: string
}

interface AttendanceRecord {
  id?: string
  studentId: string
  classId: string
  attendanceDate: string
  checkInTime: string | null
  checkOutTime: string | null
  status: string
  remarks: string
  markedById: string
  syncVersion: number
  lastSyncedAt: string | null
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
  pendingSync?: boolean
}

interface GradeRecord {
  id?: string
  studentId: string
  assessmentId: string
  subjectId: string
  score: number
  maxScore: number
  grade: string
  remarks: string
  syncVersion: number
  lastSyncedAt: string
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
}

interface PaymentRecord {
  id?: string
  studentId: string
  invoiceId: string
  amount: number
  paymentMethod: string
  paymentDate: string
  referenceNumber: string
  status: string
  remarks: string
  syncVersion: number
  lastSyncedAt: string
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
  pendingSync?: boolean
  requiresApproval?: boolean
}

interface SyncQueueRecord {
  id?: string
  entityType: string
  entityId: string
  actionType: 'CREATE' | 'UPDATE' | 'DELETE'
  payload: string
  syncStatus: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
  retryCount: number
  errorMessage: string | null
  clientTimestamp: string
  serverTimestamp: string | null
  createdBy: string
  processedAt: string | null
  createdAt: string
  updatedAt: string
  deletedAt: string | null
}

interface DepartmentRecord {
  id?: string
  name: string
  code: string
  description: string
  status: string
  syncVersion: number
  lastSyncedAt: string
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
}

interface ClassRecord {
  id?: string
  name: string
  code: string
  description: string
  departmentId: string
  capacity: number
  status: string
  syncVersion: number
  lastSyncedAt: string
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
}

interface AcademicYearRecord {
  id?: string
  name: string
  startDate: string
  endDate: string
  status: string
  description: string
  syncVersion: number
  lastSyncedAt: string
  syncSource: 'SERVER' | 'CLIENT'
  createdAt: string
  updatedAt: string
  deletedAt: string | null
}

// Create and export database instance
const db = new Dexie('sicmss_offline_db') as SICMSSDatabase

// Define schema
db.version(1).stores({
  students: 'id, studentId, departmentId, classId, academicYearId, syncVersion, lastSyncedAt, deletedAt',
  attendance: 'id, studentId, classId, attendanceDate, status, syncVersion, lastSyncedAt, deletedAt',
  grades: 'id, studentId, assessmentId, subjectId, syncVersion, lastSyncedAt, deletedAt',
  payments: 'id, studentId, invoiceId, paymentDate, status, syncVersion, lastSyncedAt, deletedAt',
  sync_queue: 'id, entityType, entityId, syncStatus, createdAt, deletedAt',
  departments: 'id, name, code, status, syncVersion, lastSyncedAt, deletedAt',
  classes: 'id, name, departmentId, status, syncVersion, lastSyncedAt, deletedAt',
  academic_years: 'id, name, status, syncVersion, lastSyncedAt, deletedAt'
})

class IndexedDBManager {
  private db: SICMSSDatabase

  constructor() {
    this.db = db
  }

  /**
   * Initialize the database
   */
  async initialize(): Promise<void> {
    try {
      await this.db.open()
      console.log('[IndexedDB] Database initialized successfully')
    } catch (error) {
      console.error('[IndexedDB] Failed to initialize database:', error)
      throw error
    }
  }

  /**
   * Clear all data (for testing/reset)
   */
  async clearAll(): Promise<void> {
    try {
      await this.db.transaction('rw', this.db.students, this.db.attendance, this.db.grades, 
        this.db.payments, this.db.sync_queue, async () => {
          await this.db.students.clear()
          await this.db.attendance.clear()
          await this.db.grades.clear()
          await this.db.payments.clear()
          await this.db.sync_queue.clear()
        })
      await this.db.transaction('rw', this.db.departments, this.db.classes, this.db.academic_years, async () => {
        await this.db.departments.clear()
        await this.db.classes.clear()
        await this.db.academic_years.clear()
      })
      console.log('[IndexedDB] All data cleared')
    } catch (error) {
      console.error('[IndexedDB] Failed to clear data:', error)
      throw error
    }
  }

  // Student operations
  async addStudent(student: StudentRecord): Promise<string> {
    return await this.db.students.add(student)
  }

  async getStudent(id: string): Promise<StudentRecord | undefined> {
    return await this.db.students.get(id)
  }

  async getAllStudents(): Promise<StudentRecord[]> {
    return await this.db.students.where('deletedAt').equals(null as any).toArray()
  }

  async updateStudent(id: string, updates: Partial<StudentRecord>): Promise<number> {
    return await this.db.students.update(id, updates)
  }

  async deleteStudent(id: string): Promise<number> {
    return await this.db.students.update(id, { deletedAt: new Date().toISOString() })
  }

  // Attendance operations
  async addAttendance(attendance: AttendanceRecord): Promise<string> {
    return await this.db.attendance.add(attendance)
  }

  async getAttendance(id: string): Promise<AttendanceRecord | undefined> {
    return await this.db.attendance.get(id)
  }

  async getAttendanceByClass(classId: string, date: string): Promise<AttendanceRecord[]> {
    return await this.db.attendance
      .where('[classId+attendanceDate]')
      .equals([classId, date])
      .toArray()
  }

  async updateAttendance(id: string, updates: Partial<AttendanceRecord>): Promise<number> {
    return await this.db.attendance.update(id, updates)
  }

  // Grade operations
  async addGrade(grade: GradeRecord): Promise<string> {
    return await this.db.grades.add(grade)
  }

  async getGrade(id: string): Promise<GradeRecord | undefined> {
    return await this.db.grades.get(id)
  }

  async getGradesByAssessment(assessmentId: string): Promise<GradeRecord[]> {
    return await this.db.grades.where('assessmentId').equals(assessmentId).toArray()
  }

  async getGradesByStudent(studentId: string): Promise<GradeRecord[]> {
    return await this.db.grades.where('studentId').equals(studentId).toArray()
  }

  async updateGrade(id: string, updates: Partial<GradeRecord>): Promise<number> {
    return await this.db.grades.update(id, updates)
  }

  // Payment operations
  async addPayment(payment: PaymentRecord): Promise<string> {
    return await this.db.payments.add(payment)
  }

  async getPayment(id: string): Promise<PaymentRecord | undefined> {
    return await this.db.payments.get(id)
  }

  async getPaymentsByStudent(studentId: string): Promise<PaymentRecord[]> {
    return await this.db.payments.where('studentId').equals(studentId).toArray()
  }

  async updatePayment(id: string, updates: Partial<PaymentRecord>): Promise<number> {
    return await this.db.payments.update(id, updates)
  }

  // Sync queue operations
  async addToSyncQueue(item: SyncQueueRecord): Promise<string> {
    return await this.db.sync_queue.add(item)
  }

  async getPendingSyncItems(): Promise<SyncQueueRecord[]> {
    return await this.db.sync_queue.where('syncStatus').equals('PENDING').toArray()
  }

  async updateSyncQueueItem(id: string, updates: Partial<SyncQueueRecord>): Promise<number> {
    return await this.db.sync_queue.update(id, updates)
  }

  async removeSyncQueueItem(id: string): Promise<void> {
    await this.db.sync_queue.delete(id)
  }

  // Reference data operations
  async addDepartment(department: DepartmentRecord): Promise<string> {
    return await this.db.departments.add(department)
  }

  async getAllDepartments(): Promise<DepartmentRecord[]> {
    return await this.db.departments.where('deletedAt').equals(null as any).toArray()
  }

  async addClass(classRecord: ClassRecord): Promise<string> {
    return await this.db.classes.add(classRecord)
  }

  async getClassesByDepartment(departmentId: string): Promise<ClassRecord[]> {
    return await this.db.classes.where('departmentId').equals(departmentId).toArray()
  }

  async addAcademicYear(academicYear: AcademicYearRecord): Promise<string> {
    return await this.db.academic_years.add(academicYear)
  }

  async getAllAcademicYears(): Promise<AcademicYearRecord[]> {
    return await this.db.academic_years.where('deletedAt').equals(null as any).toArray()
  }
}

// Export singleton instance
export const indexedDBManager = new IndexedDBManager()
export default indexedDBManager
