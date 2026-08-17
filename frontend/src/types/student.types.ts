export interface Student {
  id: string
  studentId: string
  admissionNumber: string
  firstName: string
  middleName: string | null
  lastName: string
  gender: Gender
  dateOfBirth: string
  nationality: string
  profileImage: string | null
  address: string | null
  medicalSummary: string | null
  admissionDate: string
  previousSchool: string | null
  studentStatus: StudentStatus
  userId: string | null
  createdAt: string
  updatedAt: string
  // Current class information from StudentProgression
  currentClassId: string | null
  currentClassName: string | null
  currentClassCode: string | null
  currentAcademicYearId: string | null
  currentAcademicYearName: string | null
  currentDepartmentId: string | null
  currentDepartmentName: string | null
  currentDepartmentCode: string | null
}

export enum Gender {
  MALE = 'MALE',
  FEMALE = 'FEMALE',
  OTHER = 'OTHER',
}

export enum StudentStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  GRADUATED = 'GRADUATED',
  TRANSFERRED = 'TRANSFERRED',
  SUSPENDED = 'SUSPENDED',
}

export interface StudentParent {
  id: string
  studentId: string
  parentName: string
  relationship: ParentRelationship
  phoneNumber: string
  email: string | null
  address: string | null
  isEmergencyContact: boolean
  isPrimaryContact: boolean
  occupation: string | null
  createdAt: string
  updatedAt: string
}

export enum ParentRelationship {
  FATHER = 'FATHER',
  MOTHER = 'MOTHER',
  GUARDIAN = 'GUARDIAN',
  OTHER = 'OTHER',
}
