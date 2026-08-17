// Announcement Types
export enum TargetAudience {
  ALL = 'ALL',
  STUDENTS = 'STUDENTS',
  PARENTS = 'PARENTS',
  TEACHERS = 'TEACHERS',
  STAFF = 'STAFF',
  SPECIFIC_CLASS = 'SPECIFIC_CLASS',
  SPECIFIC_DEPARTMENT = 'SPECIFIC_DEPARTMENT',
}

export enum Priority {
  LOW = 'LOW',
  NORMAL = 'NORMAL',
  HIGH = 'HIGH',
  URGENT = 'URGENT',
}

export enum AnnouncementStatus {
  DRAFT = 'DRAFT',
  PUBLISHED = 'PUBLISHED',
  ARCHIVED = 'ARCHIVED',
}

export interface Announcement {
  id: string
  createdById: string
  createdByFirstName: string
  createdByLastName: string
  title: string
  content: string
  targetAudience: TargetAudience
  targetClassId?: string
  targetClassName?: string
  targetDepartmentId?: string
  targetDepartmentName?: string
  priority: Priority
  status: AnnouncementStatus
  publishDate?: string
  expiryDate?: string
  createdAt: string
  updatedAt: string
}

export interface AnnouncementCreate {
  title: string
  content: string
  targetAudience: TargetAudience
  targetClassId?: string
  targetDepartmentId?: string
  priority: Priority
  publishDate?: string
  expiryDate?: string
}

export interface AnnouncementUpdate {
  title: string
  content: string
  targetAudience?: TargetAudience
  targetClassId?: string
  targetDepartmentId?: string
  priority?: Priority
  status?: AnnouncementStatus
  publishDate?: string
  expiryDate?: string
}

// Message Types
export interface Message {
  id: string
  senderId: string
  senderFirstName: string
  senderLastName: string
  receiverId: string
  receiverFirstName: string
  receiverLastName: string
  subject: string
  messageBody: string
  readStatus: boolean
  sentAt: string
  createdAt: string
  updatedAt: string
}

export interface MessageCreate {
  receiverId: string
  subject: string
  messageBody: string
}

// Notification Types
export enum NotificationType {
  ANNOUNCEMENT = 'ANNOUNCEMENT',
  PAYMENT = 'PAYMENT',
  ACADEMIC = 'ACADEMIC',
  SYSTEM = 'SYSTEM',
  GENERAL = 'GENERAL',
}

export interface Notification {
  id: string
  userId: string
  userFirstName: string
  userLastName: string
  title: string
  message: string
  type: NotificationType
  isRead: boolean
  createdAt: string
  updatedAt: string
}

export interface NotificationCreate {
  userId: string
  title: string
  message: string
  type: NotificationType
}
