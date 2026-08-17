# SICMSS - Database Architecture Design

## 1. Database Overview

### 1.1 Database Selection
**MySQL 8.0**

**Rationale:**
- ACID compliance for data integrity
- Advanced JSON support for flexible schemas
- Full-text search capabilities
- Excellent performance for complex queries
- Strong community support
- Open source and cost-effective
- Supports advanced features like partitions, window functions
- Widely used and well-understood in enterprise environments
- Excellent replication and clustering capabilities

### 1.2 ORM Selection
**Prisma ORM**

**Rationale:**
- Type-safe database access with TypeScript
- Excellent migration system
- Auto-generated types
- Great developer experience
- Built-in query builder
- Support for multiple databases
- Active community and documentation

## 2. Database Schema Design

### 2.1 Core Tables

#### Users & Authentication
```prisma
model User {
  id                String    @id @default(cuid())
  email             String    @unique
  username          String?   @unique
  passwordHash      String
  firstName         String
  lastName          String
  phoneNumber       String?
  profileImage      String?
  role              UserRole
  status            UserStatus @default(ACTIVE)
  emailVerified     Boolean   @default(false)
  lastLoginAt       DateTime?
  passwordChangedAt  DateTime?
  createdAt         DateTime  @default(now())
  updatedAt         DateTime  @updatedAt
  deletedAt         DateTime?

  // Relations
  sessions          Session[]
  auditLogs         AuditLog[]
  notifications     Notification[]

  @@index([email])
  @@index([role])
  @@index([status])
}

enum UserRole {
  SUPER_ADMIN
  SCHOOL_ADMIN
  PRINCIPAL
  VICE_PRINCIPAL
  TEACHER
  ACCOUNTANT
  LIBRARIAN
  TRANSPORT_MANAGER
  PARENT
  STUDENT
}

enum UserStatus {
  ACTIVE
  INACTIVE
  SUSPENDED
  DELETED
}

model Session {
  id           String   @id @default(cuid())
  userId       String
  user         User     @relation(fields: [userId], references: [id])
  token        String   @unique
  refreshToken String?  @unique
  deviceInfo   String?
  ipAddress    String?
  expiresAt    DateTime
  createdAt    DateTime @default(now())

  @@index([userId])
  @@index([token])
}
```

#### School Configuration
```prisma
model School {
  id              String   @id @default(cuid())
  name            String
  code            String   @unique
  logo            String?
  address         String
  city            String
  state           String
  country         String
  postalCode      String?
  phoneNumber     String
  email           String
  website         String?
  establishedYear Int?
  principalId     String?
  principal       User?    @relation("SchoolPrincipal", fields: [principalId], references: [id])
  academicYearId  String?
  academicYear    AcademicYear? @relation(fields: [academicYearId], references: [id])
  settings        Json?
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt

  // Relations
  classes         Class[]
  sections        Section[]
  subjects        Subject[]
  academicYears   AcademicYear[]
  terms           Term[]

  @@index([code])
}

model AcademicYear {
  id          String   @id @default(cuid())
  schoolId    String
  school      School   @relation(fields: [schoolId], references: [id])
  name        String
  startDate   DateTime
  endDate     DateTime
  isCurrent   Boolean  @default(false)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  terms       Term[]
  enrollments Enrollment[]

  @@unique([schoolId, name])
  @@index([schoolId])
  @@index([isCurrent])
}

model Term {
  id              String   @id @default(cuid())
  schoolId        String
  school          School   @relation(fields: [schoolId], references: [id])
  academicYearId  String
  academicYear    AcademicYear @relation(fields: [academicYearId], references: [id])
  name            String
  startDate       DateTime
  endDate         DateTime
  isCurrent       Boolean  @default(false)
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt

  @@unique([schoolId, academicYearId, name])
  @@index([schoolId])
  @@index([academicYearId])
}
```

#### Student Management
```prisma
model Student {
  id                String   @id @default(cuid())
  studentId         String   @unique
  schoolId          String
  firstName         String
  lastName          String
  dateOfBirth       DateTime
  gender            Gender
  bloodGroup        String?
  religion          String?
  nationality       String
  address           String
  city              String
  state             String
  postalCode        String?
  photo             String?
  enrollmentDate    DateTime
  admissionNumber   String   @unique
  previousSchool    String?
  medicalInfo       Json?
  emergencyContact  Json
  parentId          String
  status            StudentStatus @default(ACTIVE)
  createdAt         DateTime @default(now())
  updatedAt         DateTime @updatedAt
  deletedAt         DateTime?

  // Relations
  parent            Parent @relation(fields: [parentId], references: [id])
  enrollments       Enrollment[]
  attendances       Attendance[]
  grades            Grade[]
  disciplinaryActions DisciplinaryAction[]
  documents         StudentDocument[]
  feeRecords        FeeRecord[]
  transportAssignment TransportAssignment?

  @@index([schoolId])
  @@index([studentId])
  @@index([admissionNumber])
  @@index([parentId])
  @@index([status])
}

enum Gender {
  MALE
  FEMALE
  OTHER
}

enum StudentStatus {
  ACTIVE
  INACTIVE
  GRADUATED
  TRANSFERRED
  SUSPENDED
  WITHDRAWN
}

model Parent {
  id              String   @id @default(cuid())
  userId          String?  @unique
  user            User?    @relation(fields: [userId], references: [id])
  firstName       String
  lastName        String
  phoneNumber     String
  alternatePhone  String?
  email           String?
  occupation      String?
  address         String
  city            String
  state           String
  postalCode      String?
  relationship    String
  photo           String?
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt

  // Relations
  students        Student[]
  feePayments     FeePayment[]

  @@index([userId])
  @@index([phoneNumber])
}

model Enrollment {
  id              String   @id @default(cuid())
  studentId       String
  student         Student  @relation(fields: [studentId], references: [id])
  classId         String
  class           Class    @relation(fields: [classId], references: [id])
  sectionId       String
  section         Section  @relation(fields: [sectionId], references: [id])
  academicYearId  String
  academicYear    AcademicYear @relation(fields: [academicYearId], references: [id])
  rollNumber      Int?
  enrollmentDate  DateTime
  status          EnrollmentStatus @default(ACTIVE)
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt

  @@unique([studentId, classId, sectionId, academicYearId])
  @@index([studentId])
  @@index([classId])
  @@index([sectionId])
  @@index([academicYearId])
}

enum EnrollmentStatus {
  ACTIVE
  PROMOTED
  DETAINED
  TRANSFERRED
  WITHDRAWN
}
```

#### Academic Structure
```prisma
model Class {
  id          String   @id @default(cuid())
  schoolId    String
  school      School   @relation(fields: [schoolId], references: [id])
  name        String   // e.g., "Grade 10", "Class 5"
  level       Int      // 1-12 for grade level
  section     String?  // A, B, C, etc.
  capacity    Int?
  roomNumber  String?
  classTeacherId String?
  status      ClassStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  sections    Section[]
  enrollments Enrollment[]
  subjects    SubjectClass[]

  @@unique([schoolId, name, section])
  @@index([schoolId])
  @@index([level])
}

enum ClassStatus {
  ACTIVE
  INACTIVE
  ARCHIVED
}

model Section {
  id          String   @id @default(cuid())
  schoolId    String
  school      School   @relation(fields: [schoolId], references: [id])
  classId     String
  class       Class    @relation(fields: [classId], references: [id])
  name        String   // A, B, C, etc.
  capacity    Int?
  roomNumber  String?
  status      SectionStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  enrollments Enrollment[]

  @@unique([schoolId, classId, name])
  @@index([schoolId])
  @@index([classId])
}

enum SectionStatus {
  ACTIVE
  INACTIVE
  ARCHIVED
}

model Subject {
  id          String   @id @default(cuid())
  schoolId    String
  school      School   @relation(fields: [schoolId], references: [id])
  code        String   @unique
  name        String
  description String?
  isCore      Boolean  @default(false)
  isOptional  Boolean  @default(false)
  passMark    Float?
  maxMark     Float?
  status      SubjectStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  classes     SubjectClass[]
  teacherAssignments TeacherAssignment[]
  grades      Grade[]

  @@index([schoolId])
  @@index([code])
}

enum SubjectStatus {
  ACTIVE
  INACTIVE
  ARCHIVED
}

model SubjectClass {
  id          String   @id @default(cuid())
  classId     String
  class       Class    @relation(fields: [classId], references: [id])
  subjectId   String
  subject     Subject  @relation(fields: [subjectId], references: [id])
  createdAt   DateTime @default(now())

  @@unique([classId, subjectId])
  @@index([classId])
  @@index([subjectId])
}
```

#### Staff Management
```prisma
model Staff {
  id                String   @id @default(cuid())
  userId            String?  @unique
  user              User?    @relation(fields: [userId], references: [id])
  staffId           String   @unique
  schoolId          String
  firstName         String
  lastName          String
  dateOfBirth       DateTime
  gender            Gender
  phoneNumber       String
  alternatePhone    String?
  email             String?
  address           String
  city              String
  state             String
  postalCode        String?
  photo             String?
  joiningDate       DateTime
  qualification     Json?
  experience        Json?
  emergencyContact  Json
  bankDetails       Json?
  designation       String
  department        String?
  employmentType    EmploymentType
  basicSalary       Float?
  status            StaffStatus @default(ACTIVE)
  createdAt         DateTime @default(now())
  updatedAt         DateTime @updatedAt
  deletedAt         DateTime?

  // Relations
  teacherAssignments TeacherAssignment[]
  attendances       StaffAttendance[]
  leaveRequests     LeaveRequest[]
  payrollRecords    PayrollRecord[]

  @@index([schoolId])
  @@index([staffId])
  @@index([userId])
  @@index([status])
}

enum EmploymentType {
  PERMANENT
  CONTRACT
  TEMPORARY
  PART_TIME
}

enum StaffStatus {
  ACTIVE
  INACTIVE
  ON_LEAVE
  RESIGNED
  TERMINATED
  RETIRED
}

model TeacherAssignment {
  id          String   @id @default(cuid())
  staffId     String
  staff       Staff    @relation(fields: [staffId], references: [id])
  subjectId   String
  subject     Subject  @relation(fields: [subjectId], references: [id])
  classId     String?
  sectionId   String?
  academicYearId String
  academicYear AcademicYear @relation(fields: [academicYearId], references: [id])
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@unique([staffId, subjectId, classId, sectionId, academicYearId])
  @@index([staffId])
  @@index([subjectId])
  @@index([academicYearId])
}

model StaffAttendance {
  id          String   @id @default(cuid())
  staffId     String
  staff       Staff    @relation(fields: [staffId], references: [id])
  date        DateTime
  checkInTime DateTime?
  checkOutTime DateTime?
  status      AttendanceStatus
  notes       String?
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@unique([staffId, date])
  @@index([staffId])
  @@index([date])
}

enum AttendanceStatus {
  PRESENT
  ABSENT
  LATE
  HALF_DAY
  LEAVE
  HOLIDAY
}

model LeaveRequest {
  id          String   @id @default(cuid())
  staffId     String
  staff       Staff    @relation(fields: [staffId], references: [id])
  leaveType   LeaveType
  startDate   DateTime
  endDate     DateTime
  days        Int
  reason      String
  status      LeaveStatus @default(PENDING)
  approvedBy  String?
  approvedAt  DateTime?
  rejectionReason String?
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@index([staffId])
  @@index([status])
  @@index([startDate])
}

enum LeaveType {
  SICK_LEAVE
  CASUAL_LEAVE
  EARNED_LEAVE
  MATERNITY_LEAVE
  PATERNITY_LEAVE
  OTHER
}

enum LeaveStatus {
  PENDING
  APPROVED
  REJECTED
  CANCELLED
}

model PayrollRecord {
  id              String   @id @default(cuid())
  staffId         String
  staff           Staff    @relation(fields: [staffId], references: [id])
  month           Int
  year            Int
  basicSalary     Float
  allowances      Json?
  deductions      Json?
  netSalary       Float
  paymentDate     DateTime?
  paymentMethod   String?
  status          PayrollStatus @default(PENDING)
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt

  @@unique([staffId, month, year])
  @@index([staffId])
  @@index([month, year])
  @@index([status])
}

enum PayrollStatus {
  PENDING
  PROCESSED
  PAID
  FAILED
}
```

#### Attendance Management
```prisma
model Attendance {
  id          String   @id @default(cuid())
  studentId   String
  student     Student  @relation(fields: [studentId], references: [id])
  date        DateTime
  status      AttendanceStatus
  checkInTime DateTime?
  checkOutTime DateTime?
  notes       String?
  markedBy    String?
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@unique([studentId, date])
  @@index([studentId])
  @@index([date])
  @@index([status])
}
```

#### Grading System
```prisma
model Grade {
  id              String   @id @default(cuid())
  studentId       String
  student         Student  @relation(fields: [studentId], references: [id])
  subjectId       String
  subject         Subject  @relation(fields: [subjectId], references: [id])
  examId          String?
  exam            Exam?    @relation(fields: [examId], references: [id])
  termId          String?
  academicYearId  String
  marksObtained   Float
  maxMarks        Float
  grade           String?
  remarks         String?
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt

  @@index([studentId])
  @@index([subjectId])
  @@index([examId])
  @@index([academicYearId])
}

model Exam {
  id          String   @id @default(cuid())
  name        String
  examType    ExamType
  startDate   DateTime
  endDate     DateTime
  academicYearId String
  termId      String?
  status      ExamStatus @default(UPCOMING)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  grades      Grade[]

  @@index([academicYearId])
  @@index([startDate])
  @@index([status])
}

enum ExamType {
  MID_TERM
  FINAL_TERM
  UNIT_TEST  
  QUIZ
  ASSIGNMENT
  PRACTICAL
  OTHER
}

enum ExamStatus {
  UPCOMING
  ONGOING
  COMPLETED
  CANCELLED
}
```

#### Fee Management
```prisma
model FeeStructure {
  id          String   @id @default(cuid())
  schoolId    String
  name        String
  description String?
  classId     String?
  academicYearId String
  totalAmount Float
  breakdown   Json     // { tuition: 5000, library: 200, ... }
  dueDate     DateTime?
  status      FeeStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@index([schoolId])
  @@index([classId])
  @@index([academicYearId])
}

enum FeeStatus {
  ACTIVE
  INACTIVE
  ARCHIVED
}

model FeeRecord {
  id              String   @id @default(cuid())
  studentId       String
  student         Student  @relation(fields: [studentId], references: [id])
  feeStructureId  String
  feeStructure    FeeStructure @relation(fields: [feeStructureId], references: [id])
  academicYearId  String
  totalAmount     Float
  paidAmount      Float @default(0)
  balanceAmount   Float
  dueDate         DateTime?
  status          PaymentStatus @default(PENDING)
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt

  // Relations
  payments        FeePayment[]

  @@index([studentId])
  @@index([feeStructureId])
  @@index([academicYearId])
  @@index([status])
}

enum PaymentStatus {
  PENDING
  PARTIAL
  PAID
  OVERDUE
  WAIVED
}

model FeePayment {
  id              String   @id @default(cuid())
  feeRecordId     String
  feeRecord       FeeRecord @relation(fields: [feeRecordId], references: [id])
  parentId        String?
  parent          Parent?  @relation(fields: [parentId], references: [id])
  amount          Float
  paymentMethod   PaymentMethod
  transactionId   String?
  paymentDate     DateTime @default(now())
  receiptNumber   String   @unique
  notes           String?
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt

  @@index([feeRecordId])
  @@index([parentId])
  @@index([paymentDate])
  @@index([receiptNumber])
}

enum PaymentMethod {
  CASH
  BANK_TRANSFER
  CHEQUE
  ONLINE_PAYMENT
  MOBILE_MONEY
}
```

#### Library Management
```prisma
model Book {
  id          String   @id @default(cuid())
  isbn        String?  @unique
  title       String
  author      String
  publisher   String?
  category    String
  quantity    Int
  available   Int
  location    String?
  price       Float?
  description String?
  coverImage  String?
  status      BookStatus @default(AVAILABLE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  borrowings  BookBorrowing[]

  @@index([isbn])
  @@index([category])
  @@index([status])
}

enum BookStatus {
  AVAILABLE
  UNAVAILABLE
  LOST
  DAMAGED
  ARCHIVED
}

model LibraryMember {
  id          String   @id @default(cuid())
  memberId    String   @unique
  memberType  MemberType
  name        String
  phoneNumber String?
  email       String?
  address     String?
  joinDate    DateTime @default(now())
  expiryDate  DateTime?
  status      MemberStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  borrowings  BookBorrowing[]

  @@index([memberId])
  @@index([memberType])
  @@index([status])
}

enum MemberType {
  STUDENT
  TEACHER
  STAFF
}

enum MemberStatus {
  ACTIVE
  INACTIVE
  EXPIRED
  SUSPENDED
}

model BookBorrowing {
  id          String   @id @default(cuid())
  bookId      String
  book        Book     @relation(fields: [bookId], references: [id])
  memberId    String
  member      LibraryMember @relation(fields: [memberId], references: [id])
  borrowDate  DateTime @default(now())
  dueDate     DateTime
  returnDate  DateTime?
  status      BorrowingStatus @default(BORROWED)
  fine        Float @default(0)
  notes       String?
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@index([bookId])
  @@index([memberId])
  @@index([dueDate])
  @@index([status])
}

enum BorrowingStatus {
  BORROWED
  RETURNED
  OVERDUE
  LOST
}
```

#### Transport Management
```prisma
model Vehicle {
  id          String   @id @default(cuid())
  vehicleNumber String @unique
  vehicleType VehicleType
  capacity    Int
  make        String?
  model       String?
  year        Int?
  fuelType    String?
  status      VehicleStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  routes      Route[]
  drivers     Driver[]

  @@index([vehicleNumber])
  @@index([status])
}

enum VehicleType {
  BUS
  MINIBUS
  VAN
  CAR
}

enum VehicleStatus {
  ACTIVE
  INACTIVE
  MAINTENANCE
  OUT_OF_SERVICE
}

model Driver {
  id          String   @id @default(cuid())
  staffId     String?  @unique
  name        String
  phoneNumber String
  licenseNumber String
  licenseExpiry DateTime
  status      DriverStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  vehicles    Vehicle[]
  routes      Route[]

  @@index([licenseNumber])
  @@index([status])
}

enum DriverStatus {
  ACTIVE
  INACTIVE
  SUSPENDED
}

model Route {
  id          String   @id @default(cuid())
  name        String
  description String?
  startPoint  String
  endPoint    String
  stops       Json     // Array of stop points
  distance    Float?
  duration    Int?     // in minutes
  fee         Float?
  vehicleId   String
  vehicle     Vehicle  @relation(fields: [vehicleId], references: [id])
  driverId    String
  driver      Driver   @relation(fields: [driverId], references: [id])
  status      RouteStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  assignments TransportAssignment[]

  @@index([vehicleId])
  @@index([driverId])
  @@index([status])
}

enum RouteStatus {
  ACTIVE
  INACTIVE
  SUSPENDED
}

model TransportAssignment {
  id          String   @id @default(cuid())
  studentId   String   @unique
  student     Student  @relation(fields: [studentId], references: [id])
  routeId     String
  route       Route    @relation(fields: [routeId], references: [id])
  stopPoint   String
  fee         Float
  academicYearId String
  status      AssignmentStatus @default(ACTIVE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@index([studentId])
  @@index([routeId])
  @@index([academicYearId])
  @@index([status])
}

enum AssignmentStatus {
  ACTIVE
  INACTIVE
  TRANSFERRED
}
```

#### Inventory Management
```prisma
model InventoryItem {
  id          String   @id @default(cuid())
  itemCode    String   @unique
  name        String
  category    String
  description String?
  quantity    Int
  unit        String?
  minStock    Int?
  location    String?
  supplierId  String?
  purchasePrice Float?
  sellingPrice  Float?
  status      ItemStatus @default(AVAILABLE)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  // Relations
  stockMovements StockMovement[]

  @@index([itemCode])
  @@index([category])
  @@index([status])
}

enum ItemStatus {
  AVAILABLE
  LOW_STOCK
  OUT_OF_STOCK
  DISCONTINUED
}

model StockMovement {
  id          String   @id @default(cuid())
  itemId      String
  item        InventoryItem @relation(fields: [itemId], references: [id])
  movementType MovementType
  quantity    Int
  reference   String?
  notes       String?
  createdAt   DateTime @default(now())

  @@index([itemId])
  @@index([movementType])
  @@index([createdAt])
}

enum MovementType {
  PURCHASE
  SALE
  TRANSFER
  ADJUSTMENT
  LOSS
  DAMAGE
}
```

#### Communication & Notifications
```prisma
model Announcement {
  id          String   @id @default(cuid())
  title       String
  content     String
  targetType  TargetType
  targetIds   Json?    // Array of target IDs
  priority    Priority
  publishedAt DateTime?
  expiresAt   DateTime?
  createdBy   String
  status      AnnouncementStatus @default(DRAFT)
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@index([targetType])
  @@index([publishedAt])
  @@index([status])
}

enum TargetType {
  ALL
  STUDENTS
  TEACHERS
  PARENTS
  STAFF
  SPECIFIC_CLASS
  SPECIFIC_SECTION
}

enum Priority {
  LOW
  NORMAL
  HIGH
  URGENT
}

enum AnnouncementStatus {
  DRAFT
  PUBLISHED
  ARCHIVED
}

model Message {
  id          String   @id @default(cuid())
  senderId    String
  receiverId  String
  subject     String?
  content     String
  isRead      Boolean @default(false)
  readAt      DateTime?
  createdAt   DateTime @default(now())

  @@index([senderId])
  @@index([receiverId])
  @@index([isRead])
}

model Notification {
  id          String   @id @default(cuid())
  userId      String
  user        User     @relation(fields: [userId], references: [id])
  title       String
  message     String
  type        NotificationType
  data        Json?
  isRead      Boolean @default(false)
  readAt      DateTime?
  createdAt   DateTime @default(now())

  @@index([userId])
  @@index([isRead])
  @@index([createdAt])
}

enum NotificationType {
  INFO
  SUCCESS
  WARNING
  ERROR
  ANNOUNCEMENT
  FEE_REMINDER
  ATTENDANCE_ALERT
}
```

#### Audit & System
```prisma
model AuditLog {
  id          String   @id @default(cuid())
  userId      String
  user        User     @relation(fields: [userId], references: [id])
  action      String
  entity      String
  entityId    String?
  changes     Json?
  ipAddress   String?
  userAgent   String?
  createdAt   DateTime @default(now())

  @@index([userId])
  @@index([entity])
  @@index([createdAt])
}

model StudentDocument {
  id          String   @id @default(cuid())
  studentId   String
  student     Student  @relation(fields: [studentId], references: [id])
  documentType DocumentType
  fileName    String
  fileUrl     String
  fileSize    Int?
  uploadedAt  DateTime @default(now())

  @@index([studentId])
  @@index([documentType])
}

enum DocumentType {
  BIRTH_CERTIFICATE
  PHOTOGRAPH
  TRANSFER_CERTIFICATE
  MEDICAL_RECORD
  OTHER
}

model DisciplinaryAction {
  id          String   @id @default(cuid())
  studentId   String
  student     Student  @relation(fields: [studentId], references: [id])
  incidentDate DateTime
  actionType  String
  description String
  severity    Severity
  actionTaken String?
  reportedBy  String?
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt

  @@index([studentId])
  @@index([incidentDate])
  @@index([severity])
}

enum Severity {
  LOW
  MEDIUM
  HIGH
  SEVERE
}
```

## 3. Database Indexing Strategy

### 3.1 Primary Indexes
- All tables have primary key indexes on `id` (CUID)

### 3.2 Unique Indexes
- User: `email`, `username`
- Student: `studentId`, `admissionNumber`
- Staff: `staffId`
- Book: `isbn`
- LibraryMember: `memberId`
- Vehicle: `vehicleNumber`
- FeePayment: `receiptNumber`

### 3.3 Composite Indexes
- Enrollment: `[studentId, classId, sectionId, academicYearId]`
- TeacherAssignment: `[staffId, subjectId, classId, sectionId, academicYearId]`
- Attendance: `[studentId, date]`
- StaffAttendance: `[staffId, date]`
- PayrollRecord: `[staffId, month, year]`

### 3.4 Foreign Key Indexes
- All foreign key fields are indexed for join performance

### 3.5 Query Optimization Indexes
- Date-based queries: `createdAt`, `startDate`, `endDate`
- Status-based queries: `status` fields
- Search queries: `name`, `email`, `phoneNumber`

## 4. Data Integrity

### 4.1 Constraints
- NOT NULL constraints on required fields
- UNIQUE constraints on identifying fields
- CHECK constraints for data validation
- FOREIGN KEY constraints for referential integrity

### 4.2 Soft Deletes
- Critical tables use `deletedAt` for soft deletes
- Hard deletes only for non-critical data

### 4.3 Transaction Management
- ACID compliance for critical operations
- Database transactions for multi-step operations
- Rollback on failure

## 5. Backup Strategy

### 5.1 Backup Types
- Daily full backups
- Hourly incremental backups
- Binary log-based point-in-time recovery

### 5.2 Retention Policy
- Daily backups: 7 days
- Weekly backups: 4 weeks
- Monthly backups: 12 months
- Yearly backups: 7 years

### 5.3 Backup Storage
- Local storage for quick recovery
- Cloud storage for disaster recovery
- Encrypted backups

## 6. Migration Strategy

### 6.1 Version Control
- Prisma migrations tracked in version control
- Migration files named with timestamps
- Rollback scripts for each migration

### 6.2 Deployment Process
- Test migrations in staging first
- Backup before production migration
- Run migrations during maintenance window
- Verify migration success

### 6.3 Data Seeding
- Seed initial configuration data
- Seed reference data (roles, statuses, etc.)
- Environment-specific seed data
