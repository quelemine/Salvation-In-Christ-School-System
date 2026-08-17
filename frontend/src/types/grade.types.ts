export enum AssessmentType {
  QUIZ = 'QUIZ',
  ASSIGNMENT = 'ASSIGNMENT',
  TEST = 'TEST',
  MIDTERM_EXAMINATION = 'MIDTERM_EXAMINATION',
  FINAL_EXAMINATION = 'FINAL_EXAMINATION',
  PROJECT = 'PROJECT',
  PRACTICAL = 'PRACTICAL',
  OTHER = 'OTHER'
}

export enum AssessmentStatus {
  DRAFT = 'DRAFT',
  SUBMITTED = 'SUBMITTED',
  REVIEWED = 'REVIEWED',
  APPROVED = 'APPROVED',
  PUBLISHED = 'PUBLISHED'
}

export interface Subject {
  id: string
  name: string
  code: string
  description: string | null
  departmentId: string | null
  departmentName: string | null
  isActive: boolean
  createdAt: string
  updatedAt: string
}

export interface SubjectCreate {
  name: string
  code: string
  description?: string
  departmentId?: string
  isActive: boolean
}

export interface Assessment {
  id: string
  subjectId: string
  subjectName: string
  subjectCode: string
  classId: string
  className: string
  academicYearId: string
  academicYearName: string
  assessmentType: AssessmentType
  title: string
  description: string | null
  maximumScore: string
  weight: string
  assessmentDate: string
  status: AssessmentStatus
  createdById: string | null
  createdByFirstName: string | null
  createdByLastName: string | null
  createdAt: string
  updatedAt: string
}

export interface AssessmentCreate {
  subjectId: string
  classId: string
  academicYearId: string
  assessmentType: AssessmentType
  title: string
  description?: string
  maximumScore: string
  weight: string
  assessmentDate: string
  status: AssessmentStatus
  createdById?: string
}

export interface Grade {
  id: string
  assessmentId: string
  assessmentTitle: string
  assessmentType: string
  assessmentMaximumScore: string
  studentId: string
  studentFirstName: string
  studentLastName: string
  studentIdNumber: string
  score: string
  percentage: string
  gradeLetter: string | null
  gradePoint: string | null
  remarks: string | null
  status: AssessmentStatus
  enteredById: string | null
  enteredByFirstName: string | null
  enteredByLastName: string | null
  createdAt: string
  updatedAt: string
}

export interface GradeCreate {
  assessmentId: string
  studentId: string
  score: number
  percentage?: number
  gradeLetter?: string
  gradePoint?: number
  remarks?: string
  status: AssessmentStatus
  enteredById?: string
}

export interface StudentStatistics {
  average: number | null
  passed: number
  failed: number
  total: number
  passRate: number
}

export interface ClassStatistics {
  average: number | null
}

export interface GradingScale {
  id: string
  name: string
  minimumPercentage: string
  maximumPercentage: string
  gradeLetter: string
  gradePoint: string | null
  description: string | null
  isPassing: boolean
  isActive: boolean
  createdAt: string
  updatedAt: string
}
