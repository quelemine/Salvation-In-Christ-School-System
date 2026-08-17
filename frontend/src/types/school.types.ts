export interface Department {
  id: string
  name: string
  code: string
  description: string | null
  status: DepartmentStatus
  createdAt: string
  updatedAt: string
}

export enum DepartmentStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
}

export interface DepartmentCreateRequest {
  name: string
  code: string
  description?: string
  status?: DepartmentStatus
}

export interface DepartmentUpdateRequest {
  name?: string
  code?: string
  description?: string
  status?: DepartmentStatus
}

export interface SchoolClass {
  id: string
  name: string
  code: string
  description: string | null
  status: ClassStatus
  departmentId: string | null
  departmentName: string | null
  capacity: number | null
  createdAt: string
  updatedAt: string
}

export enum ClassStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
}

export interface ClassCreateRequest {
  name: string
  code: string
  description?: string
  status?: ClassStatus
  departmentId: string
  capacity?: number
}

export interface ClassUpdateRequest {
  name?: string
  code?: string
  description?: string
  status?: ClassStatus
  departmentId?: string
  capacity?: number
}

export interface AcademicYear {
  id: string
  name: string
  startDate: string
  endDate: string
  status: AcademicYearStatus
  description: string | null
  createdAt: string
  updatedAt: string
}

export enum AcademicYearStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  UPCOMING = 'UPCOMING',
  COMPLETED = 'COMPLETED',
}

export interface AcademicYearCreateRequest {
  name: string
  startDate: string
  endDate: string
  status?: AcademicYearStatus
  description?: string
}

export interface AcademicYearUpdateRequest {
  name?: string
  startDate?: string
  endDate?: string
  status?: AcademicYearStatus
  description?: string
}

// Student Types
export interface Student {
  id: string
  studentId: string
  admissionNumber: string
  firstName: string
  middleName: string | null
  lastName: string
  gender: Gender
  dateOfBirth: string
  nationality: string | null
  profileImage: string | null
  address: string | null
  medicalSummary: string | null
  admissionDate: string
  previousSchool: string | null
  studentStatus: StudentStatus
  userId: string | null
  createdAt: string
  updatedAt: string
}

export enum Gender {
  MALE = 'MALE',
  FEMALE = 'FEMALE',
}

export enum StudentStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  SUSPENDED = 'SUSPENDED',
  GRADUATED = 'GRADUATED',
  TRANSFERRED = 'TRANSFERRED',
  WITHDRAWN = 'WITHDRAWN',
}

export interface StudentCreateRequest {
  firstName: string
  middleName?: string
  lastName: string
  gender: Gender
  dateOfBirth: string
  nationality?: string
  profileImage?: string // Stores the URL after upload
  address?: string
  medicalSummary?: string
  admissionDate: string
  previousSchool?: string
  userId?: string
  classId?: string
  departmentId?: string
  academicYearId?: string
}

export interface StudentUpdateRequest {
  firstName?: string
  middleName?: string
  lastName?: string
  gender?: Gender
  dateOfBirth?: string
  nationality?: string
  profileImage?: string
  address?: string
  medicalSummary?: string
  previousSchool?: string
  studentStatus?: StudentStatus
  userId?: string
}
