// Finance Module Types

export enum FeeCategoryStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE'
}

export enum FeeStructureStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  ARCHIVED = 'ARCHIVED'
}

export enum PaymentStatus {
  PAID = 'PAID',
  PARTIAL = 'PARTIAL',
  UNPAID = 'UNPAID',
  OVERDUE = 'OVERDUE'
}

export enum PaymentMethod {
  CASH = 'CASH',
  BANK_TRANSFER = 'BANK_TRANSFER',
  MOBILE_MONEY = 'MOBILE_MONEY',
  CHEQUE = 'CHEQUE',
  CARD = 'CARD'
}

export enum InvoiceStatus {
  DRAFT = 'DRAFT',
  ISSUED = 'ISSUED',
  PARTIALLY_PAID = 'PARTIALLY_PAID',
  PAID = 'PAID',
  OVERDUE = 'OVERDUE',
  CANCELLED = 'CANCELLED'
}

export enum DiscountType {
  PERCENTAGE = 'PERCENTAGE',
  FIXED = 'FIXED'
}

export enum DiscountStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  EXPIRED = 'EXPIRED'
}

export enum ScholarshipStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  EXPIRED = 'EXPIRED'
}

export enum ScholarshipType {
  MERIT = 'MERIT',
  NEED = 'NEED',
  ATHLETIC = 'ATHLETIC',
  ACADEMIC = 'ACADEMIC',
  OTHER = 'OTHER'
}

export enum WaiverStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE'
}

// Fee Category Types
export interface FeeCategory {
  id: string
  name: string
  code: string
  description?: string
  status: FeeCategoryStatus
  createdAt: string
  updatedAt: string
}

export interface FeeCategoryCreate {
  name: string
  code: string
  description?: string
  status?: FeeCategoryStatus
}

export interface FeeCategoryUpdate {
  name?: string
  description?: string
  status?: FeeCategoryStatus
}

export interface FeeCategoryResponseDto {
  id: string
  name: string
  code: string
  description?: string
  status: FeeCategoryStatus
  createdAt: string
  updatedAt: string
}

// Fee Structure Types
export interface FeeStructure {
  id: string
  categoryId: string
  categoryName: string
  academicYearId: string
  academicYearName: string
  term: string
  department?: string
  grade?: string
  classId?: string
  className?: string
  amount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  dueDate?: string
  status: FeeStructureStatus
  createdAt: string
  updatedAt: string
}

export interface FeeStructureCreate {
  categoryId: string
  academicYearId: string
  term: string
  department?: string
  grade?: string
  classId?: string
  amount: number
  currencyId: string
  dueDate?: string
  status?: FeeStructureStatus
}

export interface FeeStructureUpdate {
  categoryId?: string
  term?: string
  department?: string
  grade?: string
  classId?: string
  amount?: number
  currencyId?: string
  dueDate?: string
  status?: FeeStructureStatus
}

export interface FeeStructureResponseDto {
  id: string
  categoryId: string
  categoryName: string
  academicYearId: string
  academicYearName: string
  term: string
  department?: string
  grade?: string
  classId?: string
  className?: string
  amount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  dueDate?: string
  status: FeeStructureStatus
  createdAt: string
  updatedAt: string
}

// Student Fee Types
export interface StudentFee {
  id: string
  studentId: string
  studentName: string
  studentIdNumber: string
  feeStructureId: string
  feeStructureName: string
  totalAmount: number
  paidAmount: number
  balanceAmount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  paymentStatus: PaymentStatus
  dueDate?: string
  createdAt: string
  updatedAt: string
}

export interface StudentFeeCreate {
  studentId: string
  feeStructureId: string
  totalAmount: number
  currencyId: string
}

export interface StudentFeeUpdate {
  totalAmount: number
  currencyId: string
}

export interface StudentFeeResponseDto {
  id: string
  studentId: string
  studentName: string
  studentIdNumber: string
  feeStructureId: string
  feeStructureName: string
  totalAmount: number
  paidAmount: number
  balanceAmount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  paymentStatus: PaymentStatus
  dueDate?: string
  createdAt: string
  updatedAt: string
}

// Invoice Types
export interface Invoice {
  id: string
  invoiceNumber: string
  studentId: string
  studentName: string
  studentIdNumber: string
  academicYearId: string
  academicYearName: string
  term: string
  subtotal: number
  discountAmount: number
  scholarshipAmount: number
  waiverAmount: number
  netAmount: number
  amountPaid: number
  balanceAmount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  status: InvoiceStatus
  invoiceDate: string
  dueDate?: string
  items: InvoiceItem[]
  createdAt: string
  updatedAt: string
}

export interface InvoiceItem {
  id: string
  studentFeeId: string
  description: string
  quantity: number
  unitPrice: number
  lineTotal: number
}

export interface InvoiceCreate {
  studentId: string
  academicYearId: string
  term: string
  items: InvoiceItemDto[]
  discountAmount?: number
  scholarshipAmount?: number
  waiverAmount?: number
  currencyId: string
  dueDate?: string
}

export interface InvoiceItemDto {
  studentFeeId: string
  description: string
  quantity: number
  unitPrice: number
}

export interface InvoiceUpdate {
  term?: string
  items?: InvoiceItemDto[]
  discountAmount?: number
  scholarshipAmount?: number
  waiverAmount?: number
  currencyId?: string
  dueDate?: string
}

export interface InvoiceResponseDto {
  id: string
  invoiceNumber: string
  studentId: string
  studentName: string
  studentIdNumber: string
  academicYearId: string
  academicYearName: string
  term: string
  subtotal: number
  discountAmount: number
  scholarshipAmount: number
  waiverAmount: number
  netAmount: number
  amountPaid: number
  balanceAmount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  status: InvoiceStatus
  invoiceDate: string
  dueDate?: string
  items: InvoiceItemResponseDto[]
  createdAt: string
  updatedAt: string
}

export interface InvoiceItemResponseDto {
  id: string
  studentFeeId: string
  description: string
  quantity: number
  unitPrice: number
  lineTotal: number
}

// Payment Types
export interface Payment {
  id: string
  studentId: string
  studentName: string
  studentIdNumber: string
  studentFeeId?: string
  invoiceId?: string
  amount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  paymentDate: string
  paymentMethod: PaymentMethod
  referenceNumber?: string
  receivedById?: string
  receivedByName?: string
  notes?: string
  createdAt: string
  updatedAt: string
}

export interface PaymentCreate {
  studentId: string
  studentFeeId?: string
  invoiceId?: string
  amount: number
  currencyId: string
  paymentDate: string
  paymentMethod: PaymentMethod
  referenceNumber?: string
  receivedBy?: string
  notes?: string
}

export interface PaymentResponseDto {
  id: string
  studentId: string
  studentName: string
  studentIdNumber: string
  studentFeeId?: string
  invoiceId?: string
  amount: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  paymentDate: string
  paymentMethod: PaymentMethod
  referenceNumber?: string
  receivedById?: string
  receivedByName?: string
  notes?: string
  createdAt: string
  updatedAt: string
}

// Discount Types
export interface Discount {
  id: string
  studentId: string
  studentName: string
  studentFeeId?: string
  discountType: DiscountType
  amount: number
  percentage: number
  currencyId: string
  currencyCode: string
  currencySymbol: string
  reason?: string
  status: DiscountStatus
  approvedById?: string
  approvedByName?: string
  approvedDate?: string
  createdById?: string
  createdByName?: string
  createdAt: string
  updatedAt: string
}

export interface DiscountCreate {
  studentId: string
  studentFeeId?: string
  currencyId: string
  discountType: DiscountType
  amount?: number
  percentage?: number
  reason?: string
  status?: DiscountStatus
  createdById?: string
}

export interface DiscountResponseDto {
  id: string
  studentId: string
  studentName: string
  studentFeeId?: string
  currencyId: string
  currencyCode: string
  currencySymbol: string
  discountType: DiscountType
  amount: number
  percentage: number
  reason?: string
  status: DiscountStatus
  approvedById?: string
  approvedByName?: string
  approvedDate?: string
  createdById?: string
  createdByName?: string
  createdAt: string
  updatedAt: string
}

// Scholarship Types
export interface Scholarship {
  id: string
  name: string
  studentId: string
  studentName: string
  currencyId: string
  currencyCode: string
  currencySymbol: string
  scholarshipType: ScholarshipType
  valueType: DiscountType
  amount: number
  percentage: number
  startDate: string
  endDate?: string
  reason?: string
  status: ScholarshipStatus
  approvedById?: string
  approvedByName?: string
  approvedDate?: string
  createdById?: string
  createdByName?: string
  createdAt: string
  updatedAt: string
}

export interface ScholarshipCreate {
  name: string
  studentId: string
  currencyId: string
  scholarshipType: ScholarshipType
  valueType: DiscountType
  amount?: number
  percentage?: number
  startDate: string
  endDate?: string
  reason?: string
  status?: ScholarshipStatus
  createdById?: string
}

export interface ScholarshipResponseDto {
  id: string
  name: string
  studentId: string
  studentName: string
  currencyId: string
  currencyCode: string
  currencySymbol: string
  scholarshipType: ScholarshipType
  valueType: DiscountType
  amount: number
  percentage: number
  startDate: string
  endDate?: string
  reason?: string
  status: ScholarshipStatus
  approvedById?: string
  approvedByName?: string
  approvedDate?: string
  createdById?: string
  createdByName?: string
  createdAt: string
  updatedAt: string
}

// Waiver Types
export interface Waiver {
  id: string
  studentId: string
  studentName: string
  studentFeeId?: string
  currencyId: string
  currencyCode: string
  currencySymbol: string
  amount: number
  reason?: string
  status: WaiverStatus
  approvedById?: string
  approvedByName?: string
  approvedDate?: string
  createdById?: string
  createdByName?: string
  createdAt: string
  updatedAt: string
}

export interface WaiverCreate {
  studentId: string
  studentFeeId?: string
  currencyId: string
  amount: number
  reason?: string
  status?: WaiverStatus
  createdById?: string
}

export interface WaiverResponseDto {
  id: string
  studentId: string
  studentName: string
  studentFeeId?: string
  currencyId: string
  currencyCode: string
  currencySymbol: string
  amount: number
  reason?: string
  status: WaiverStatus
  approvedById?: string
  approvedByName?: string
  approvedDate?: string
  createdById?: string
  createdByName?: string
  createdAt: string
  updatedAt: string
}

// Exchange Rate Types
export interface ExchangeRate {
  id: string
  baseCurrencyId: string
  baseCurrencyCode: string
  baseCurrencySymbol: string
  targetCurrencyId: string
  targetCurrencyCode: string
  targetCurrencySymbol: string
  rate: number
  effectiveDate: string
  isActive: boolean
  createdAt: string
  updatedAt: string
}

export interface ExchangeRateCreate {
  baseCurrencyId: string
  targetCurrencyId: string
  rate: number
  effectiveDate: string
  isActive?: boolean
}

export interface ExchangeRateResponseDto {
  id: string
  baseCurrencyId: string
  baseCurrencyCode: string
  baseCurrencySymbol: string
  targetCurrencyId: string
  targetCurrencyCode: string
  targetCurrencySymbol: string
  rate: number
  effectiveDate: string
  isActive: boolean
  createdAt: string
  updatedAt: string
}

// Payment Method Configuration Types
export interface PaymentMethodConfiguration {
  id: string
  paymentMethod: PaymentMethod
  isEnabled: boolean
  configuration?: string
  createdAt: string
  updatedAt: string
}

export interface PaymentMethodConfigurationCreate {
  paymentMethod: PaymentMethod
  isEnabled: boolean
  configuration?: string
}

export interface PaymentMethodConfigurationResponseDto {
  id: string
  paymentMethod: PaymentMethod
  isEnabled: boolean
  configuration?: string
  createdAt: string
  updatedAt: string
}

// Mobile Money Provider Types
export interface MobileMoneyProvider {
  id: string
  name: string
  code: string
  isActive: boolean
  description?: string
  createdAt: string
  updatedAt: string
}

export interface MobileMoneyProviderCreate {
  name: string
  code: string
  isActive?: boolean
  description?: string
}

export interface MobileMoneyProviderResponseDto {
  id: string
  name: string
  code: string
  isActive: boolean
  description?: string
  createdAt: string
  updatedAt: string
}

// Financial Report Types
export interface DailyCollectionReport {
  date: string
  usdTotal: number
  lrdTotal: number
  transactionCount: number
}

export interface OutstandingFeesReport {
  usdOutstanding: number
  lrdOutstanding: number
  outstandingCount: number
}

export interface PaymentReport {
  startDate: string
  endDate: string
  usdTotal: number
  lrdTotal: number
  totalTransactions: number
  methodSummaries: PaymentMethodSummary[]
}

export interface PaymentMethodSummary {
  paymentMethod: PaymentMethod
  totalAmount: number
  transactionCount: number
}

export interface RevenueSummaryReport {
  startDate: string
  endDate: string
  usdRevenue: number
  lrdRevenue: number
  usdInvoiced: number
  lrdInvoiced: number
}

// Student Financial Statement Types
export interface FinancialStatementEntry {
  id: string
  date: string
  type: 'FEE' | 'PAYMENT' | 'DISCOUNT' | 'SCHOLARSHIP' | 'WAIVER'
  description: string
  debit: number
  credit: number
  balance: number
  currency: string
}

export interface StudentFinancialStatement {
  studentId: string
  studentName: string
  studentIdNumber: string
  className: string
  entries: FinancialStatementEntry[]
  usdBalance: number
  lrdBalance: number
}

export interface StudentBalanceSummary {
  studentId: string
  studentName: string
  studentIdNumber: string
  usdBalance: number
  lrdBalance: number
  totalBalance: number
}

// Finance Dashboard Types
export interface RecentPayment {
  id: string
  studentName: string
  studentIdNumber: string
  amount: number
  paymentDate: string
  paymentMethod: PaymentMethod
}

export interface FinanceDashboard {
  totalExpectedFees: number
  totalCollected: number
  outstandingBalance: number
  totalStudents: number
  paidStudents: number
  unpaidStudents: number
  recentPayments: RecentPayment[]
  monthlyRevenue: number
  pendingInvoices: number
}
