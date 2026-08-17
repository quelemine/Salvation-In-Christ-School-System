import apiClient from './api'
import type {
  FeeCategoryCreate,
  FeeCategoryUpdate,
  FeeStructureCreate,
  FeeStructureUpdate,
  StudentFeeCreate,
  StudentFeeUpdate,
  PaymentCreate,
  InvoiceCreate,
  InvoiceUpdate,
  DiscountCreate,
  ScholarshipCreate,
  WaiverCreate,
  ExchangeRateCreate,
  PaymentMethodConfigurationCreate,
  MobileMoneyProviderCreate,
} from '../types/finance'

export const financeService = {
  // Finance Dashboard API
  getFinanceDashboard: async () => {
    const response = await apiClient.get('/finance/dashboard')
    return response.data.data
  },

  // Fee Category APIs
  getFeeCategories: async (params?: { page?: number; size?: number; sortBy?: string; sortDirection?: string }) => {
    const response = await apiClient.get('/fee-categories', { params })
    return response.data.data
  },

  getFeeCategoryById: async (id: string) => {
    const response = await apiClient.get(`/fee-categories/${id}`)
    return response.data.data
  },

  getFeeCategoryByCode: async (code: string) => {
    const response = await apiClient.get(`/fee-categories/code/${code}`)
    return response.data.data
  },

  getFeeCategoriesByStatus: async (status: string) => {
    const response = await apiClient.get(`/fee-categories/status/${status}`)
    return response.data.data
  },

  searchFeeCategories: async (params?: { name?: string; status?: string; page?: number; size?: number }) => {
    const response = await apiClient.get('/fee-categories/search', { params })
    return response.data.data
  },

  createFeeCategory: async (data: FeeCategoryCreate) => {
    const response = await apiClient.post('/fee-categories', data)
    return response.data.data
  },

  updateFeeCategory: async (id: string, data: FeeCategoryUpdate) => {
    const response = await apiClient.put(`/fee-categories/${id}`, data)
    return response.data.data
  },

  activateFeeCategory: async (id: string) => {
    const response = await apiClient.patch(`/fee-categories/${id}/activate`)
    return response.data.data
  },

  deactivateFeeCategory: async (id: string) => {
    const response = await apiClient.patch(`/fee-categories/${id}/deactivate`)
    return response.data.data
  },

  deleteFeeCategory: async (id: string) => {
    const response = await apiClient.delete(`/fee-categories/${id}`)
    return response.data.data
  },

  // Fee Structure APIs
  getFeeStructures: async (params?: { page?: number; size?: number; academicYearId?: string; classId?: string; status?: string }) => {
    const response = await apiClient.get('/fee-structures', { params })
    return response.data.data
  },

  getFeeStructureById: async (id: string) => {
    const response = await apiClient.get(`/fee-structures/${id}`)
    return response.data.data
  },

  getFeeStructureByCode: async (code: string) => {
    const response = await apiClient.get(`/fee-structures/code/${code}`)
    return response.data.data
  },

  getFeeStructuresByCategory: async (categoryId: string) => {
    const response = await apiClient.get(`/fee-structures/category/${categoryId}`)
    return response.data.data
  },

  getFeeStructuresByAcademicYear: async (academicYearId: string) => {
    const response = await apiClient.get(`/fee-structures/academic-year/${academicYearId}`)
    return response.data.data
  },

  searchFeeStructures: async (params?: { name?: string; status?: string; page?: number; size?: number }) => {
    const response = await apiClient.get('/fee-structures/search', { params })
    return response.data.data
  },

  createFeeStructure: async (data: FeeStructureCreate) => {
    const response = await apiClient.post('/fee-structures', data)
    return response.data.data
  },

  updateFeeStructure: async (id: string, data: FeeStructureUpdate) => {
    const response = await apiClient.put(`/fee-structures/${id}`, data)
    return response.data.data
  },

  activateFeeStructure: async (id: string) => {
    const response = await apiClient.patch(`/fee-structures/${id}/activate`)
    return response.data.data
  },

  deactivateFeeStructure: async (id: string) => {
    const response = await apiClient.patch(`/fee-structures/${id}/deactivate`)
    return response.data.data
  },

  deleteFeeStructure: async (id: string) => {
    const response = await apiClient.delete(`/fee-structures/${id}`)
    return response.data.data
  },

  // Student Fee APIs
  getStudentFees: async (params?: { page?: number; size?: number; studentId?: string; status?: string }) => {
    const response = await apiClient.get('/student-fees', { params })
    return response.data.data
  },

  getStudentFeeById: async (id: string) => {
    const response = await apiClient.get(`/student-fees/${id}`)
    return response.data.data
  },

  getStudentFeesByStudent: async (studentId: string) => {
    const response = await apiClient.get(`/student-fees/student/${studentId}`)
    return response.data.data
  },

  getStudentFeesByFeeStructure: async (feeStructureId: string) => {
    const response = await apiClient.get(`/student-fees/fee-structure/${feeStructureId}`)
    return response.data.data
  },

  getStudentFeesByStatus: async (status: string) => {
    const response = await apiClient.get(`/student-fees/status/${status}`)
    return response.data.data
  },

  createStudentFee: async (data: StudentFeeCreate) => {
    const response = await apiClient.post('/student-fees', data)
    return response.data.data
  },

  assignFeeToStudent: async (data: StudentFeeCreate) => {
    const response = await apiClient.post('/student-fees/assign', data)
    return response.data.data
  },

  assignFeeToClass: async (data: { classId: string; feeStructureId: string; totalAmount: number; currencyId: string }) => {
    const response = await apiClient.post('/student-fees/assign-class', data)
    return response.data.data
  },

  assignFeeToGrade: async (data: { grade: string; feeStructureId: string; totalAmount: number; currencyId: string }) => {
    const response = await apiClient.post('/student-fees/assign-grade', data)
    return response.data.data
  },

  bulkAssignFees: async (data: { studentIds: string[]; feeStructureId: string; totalAmount: number; currencyId: string }) => {
    const response = await apiClient.post('/student-fees/bulk-assign', data)
    return response.data.data
  },

  updateStudentFee: async (id: string, data: StudentFeeUpdate) => {
    const response = await apiClient.put(`/student-fees/${id}`, data)
    return response.data.data
  },

  updateStudentFeePayment: async (id: string, paymentAmount: number) => {
    const response = await apiClient.put(`/student-fees/${id}/payment`, { paymentAmount })
    return response.data.data
  },

  deleteStudentFee: async (id: string) => {
    const response = await apiClient.delete(`/student-fees/${id}`)
    return response.data.data
  },

  // Invoice APIs
  getInvoices: async (params?: { page?: number; size?: number; studentId?: string; status?: string }) => {
    const response = await apiClient.get('/invoices', { params })
    return response.data.data
  },

  getInvoiceById: async (id: string) => {
    const response = await apiClient.get(`/invoices/${id}`)
    return response.data.data
  },

  getInvoiceByNumber: async (invoiceNumber: string) => {
    const response = await apiClient.get(`/invoices/number/${invoiceNumber}`)
    return response.data.data
  },

  getInvoicesByStudent: async (studentId: string) => {
    const response = await apiClient.get(`/invoices/student/${studentId}`)
    return response.data.data
  },

  getInvoicesByStatus: async (status: string) => {
    const response = await apiClient.get(`/invoices/status/${status}`)
    return response.data.data
  },

  createInvoice: async (data: InvoiceCreate) => {
    const response = await apiClient.post('/invoices', data)
    return response.data.data
  },

  updateInvoice: async (id: string, data: InvoiceUpdate) => {
    const response = await apiClient.put(`/invoices/${id}`, data)
    return response.data.data
  },

  issueInvoice: async (id: string) => {
    const response = await apiClient.post(`/invoices/${id}/issue`)
    return response.data.data
  },

  markInvoiceAsPaid: async (id: string) => {
    const response = await apiClient.post(`/invoices/${id}/mark-paid`)
    return response.data.data
  },

  cancelInvoice: async (id: string) => {
    const response = await apiClient.post(`/invoices/${id}/cancel`)
    return response.data.data
  },

  deleteInvoice: async (id: string) => {
    const response = await apiClient.delete(`/invoices/${id}`)
    return response.data.data
  },

  // Payment APIs
  getPayments: async (params?: { page?: number; size?: number; studentId?: string; date?: string; method?: string; startDate?: string; endDate?: string }) => {
    const response = await apiClient.get('/finance/payments', { params })
    return response.data.data
  },

  getPaymentById: async (id: string) => {
    const response = await apiClient.get(`/finance/payments/${id}`)
    return response.data.data
  },

  getPaymentsByStudent: async (studentId: string) => {
    const response = await apiClient.get(`/finance/payments/student/${studentId}`)
    return response.data.data
  },

  getPaymentsByDate: async (date: string) => {
    const response = await apiClient.get(`/finance/payments/date/${date}`)
    return response.data.data
  },

  getPaymentsByMethod: async (method: string) => {
    const response = await apiClient.get(`/finance/payments/method/${method}`)
    return response.data.data
  },

  getPaymentsBetweenDates: async (startDate: string, endDate: string) => {
    const response = await apiClient.get('/finance/payments/between', { params: { startDate, endDate } })
    return response.data.data
  },

  createPayment: async (data: PaymentCreate) => {
    const response = await apiClient.post('/finance/payments', data)
    return response.data.data
  },

  reversePayment: async (id: string, reason: string, reversedBy: string) => {
    const response = await apiClient.post(`/finance/payments/${id}/reverse`, { reason, reversedBy })
    return response.data.data
  },

  // Discount APIs
  getDiscounts: async (params?: { page?: number; size?: number; studentId?: string; status?: string }) => {
    const response = await apiClient.get('/discounts', { params })
    return response.data.data
  },

  getDiscountById: async (id: string) => {
    const response = await apiClient.get(`/discounts/${id}`)
    return response.data.data
  },

  getDiscountsByStudent: async (studentId: string) => {
    const response = await apiClient.get(`/discounts/student/${studentId}`)
    return response.data.data
  },

  getDiscountsByStatus: async (status: string) => {
    const response = await apiClient.get(`/discounts/status/${status}`)
    return response.data.data
  },

  createDiscount: async (data: DiscountCreate) => {
    const response = await apiClient.post('/discounts', data)
    return response.data.data
  },

  approveDiscount: async (id: string, approvedBy: string) => {
    const response = await apiClient.put(`/discounts/${id}/approve`, null, { params: { approvedBy } })
    return response.data.data
  },

  activateDiscount: async (id: string) => {
    const response = await apiClient.put(`/discounts/${id}/activate`)
    return response.data.data
  },

  deactivateDiscount: async (id: string) => {
    const response = await apiClient.put(`/discounts/${id}/deactivate`)
    return response.data.data
  },

  deleteDiscount: async (id: string) => {
    const response = await apiClient.delete(`/discounts/${id}`)
    return response.data.data
  },

  // Scholarship APIs
  getScholarships: async (params?: { page?: number; size?: number; studentId?: string; status?: string }) => {
    const response = await apiClient.get('/scholarships', { params })
    return response.data.data
  },

  getScholarshipById: async (id: string) => {
    const response = await apiClient.get(`/scholarships/${id}`)
    return response.data.data
  },

  getScholarshipsByStudent: async (studentId: string) => {
    const response = await apiClient.get(`/scholarships/student/${studentId}`)
    return response.data.data
  },

  getActiveScholarships: async () => {
    const response = await apiClient.get('/scholarships/active')
    return response.data.data
  },

  createScholarship: async (data: ScholarshipCreate) => {
    const response = await apiClient.post('/scholarships', data)
    return response.data.data
  },

  approveScholarship: async (id: string, approvedBy: string) => {
    const response = await apiClient.put(`/scholarships/${id}/approve`, null, { params: { approvedBy } })
    return response.data.data
  },

  activateScholarship: async (id: string) => {
    const response = await apiClient.put(`/scholarships/${id}/activate`)
    return response.data.data
  },

  deactivateScholarship: async (id: string) => {
    const response = await apiClient.put(`/scholarships/${id}/deactivate`)
    return response.data.data
  },

  deleteScholarship: async (id: string) => {
    const response = await apiClient.delete(`/scholarships/${id}`)
    return response.data.data
  },

  // Waiver APIs
  getWaivers: async (params?: { page?: number; size?: number; studentId?: string; status?: string }) => {
    const response = await apiClient.get('/waivers', { params })
    return response.data.data
  },

  getWaiverById: async (id: string) => {
    const response = await apiClient.get(`/waivers/${id}`)
    return response.data.data
  },

  getWaiversByStudent: async (studentId: string) => {
    const response = await apiClient.get(`/waivers/student/${studentId}`)
    return response.data.data
  },

  createWaiver: async (data: WaiverCreate) => {
    const response = await apiClient.post('/waivers', data)
    return response.data.data
  },

  approveWaiver: async (id: string, approvedBy: string) => {
    const response = await apiClient.put(`/waivers/${id}/approve`, null, { params: { approvedBy } })
    return response.data.data
  },

  deleteWaiver: async (id: string) => {
    const response = await apiClient.delete(`/waivers/${id}`)
    return response.data.data
  },

  // Exchange Rate APIs
  getExchangeRates: async (params?: { page?: number; size?: number }) => {
    const response = await apiClient.get('/exchange-rates', { params })
    return response.data.data
  },

  getExchangeRateById: async (id: string) => {
    const response = await apiClient.get(`/exchange-rates/${id}`)
    return response.data.data
  },

  getLatestExchangeRate: async (baseCurrency: string, targetCurrency: string) => {
    const response = await apiClient.get('/exchange-rates/latest', { params: { baseCurrency, targetCurrency } })
    return response.data.data
  },

  getExchangeRatesByCurrencyPair: async (baseCurrency: string, targetCurrency: string) => {
    const response = await apiClient.get('/exchange-rates/pair', { params: { baseCurrency, targetCurrency } })
    return response.data.data
  },

  convertAmount: async (amount: number, fromCurrency: string, toCurrency: string) => {
    const response = await apiClient.post('/exchange-rates/convert', null, { params: { amount, fromCurrency, toCurrency } })
    return response.data.data
  },

  createExchangeRate: async (data: ExchangeRateCreate) => {
    const response = await apiClient.post('/exchange-rates', data)
    return response.data.data
  },

  updateExchangeRate: async (id: string, data: ExchangeRateCreate) => {
    const response = await apiClient.put(`/exchange-rates/${id}`, data)
    return response.data.data
  },

  deleteExchangeRate: async (id: string) => {
    const response = await apiClient.delete(`/exchange-rates/${id}`)
    return response.data.data
  },

  // Payment Method Configuration APIs
  getPaymentMethodConfigurations: async () => {
    const response = await apiClient.get('/finance/payment-methods')
    return response.data.data
  },

  getPaymentMethodConfiguration: async (paymentMethod: string) => {
    const response = await apiClient.get(`/finance/payment-methods/${paymentMethod}`)
    return response.data.data
  },

  getEnabledPaymentMethods: async () => {
    const response = await apiClient.get('/finance/payment-methods/enabled')
    return response.data.data
  },

  createOrUpdatePaymentMethodConfiguration: async (data: PaymentMethodConfigurationCreate) => {
    const response = await apiClient.post('/finance/payment-methods', data)
    return response.data.data
  },

  enablePaymentMethod: async (paymentMethod: string) => {
    const response = await apiClient.patch(`/finance/payment-methods/${paymentMethod}/enable`)
    return response.data.data
  },

  disablePaymentMethod: async (paymentMethod: string) => {
    const response = await apiClient.patch(`/finance/payment-methods/${paymentMethod}/disable`)
    return response.data.data
  },

  deletePaymentMethodConfiguration: async (id: string) => {
    const response = await apiClient.delete(`/finance/payment-methods/${id}`)
    return response.data.data
  },

  // Mobile Money Provider APIs
  getMobileMoneyProviders: async () => {
    const response = await apiClient.get('/mobile-money-providers')
    return response.data.data
  },

  getMobileMoneyProviderById: async (id: string) => {
    const response = await apiClient.get(`/mobile-money-providers/${id}`)
    return response.data.data
  },

  getActiveMobileMoneyProviders: async () => {
    const response = await apiClient.get('/mobile-money-providers/active')
    return response.data.data
  },

  createMobileMoneyProvider: async (data: MobileMoneyProviderCreate) => {
    const response = await apiClient.post('/mobile-money-providers', data)
    return response.data.data
  },

  // Financial Reports APIs
  getDailyCollectionReport: async (date: string) => {
    const response = await apiClient.get('/reports/finance/daily', { params: { date } })
    return response.data.data
  },

  getOutstandingFeesReport: async () => {
    const response = await apiClient.get('/reports/finance/outstanding')
    return response.data.data
  },

  getPaymentReport: async (startDate: string, endDate: string) => {
    const response = await apiClient.get('/reports/finance/payments', { params: { startDate, endDate } })
    return response.data.data
  },

  getRevenueSummary: async (startDate: string, endDate: string) => {
    const response = await apiClient.get('/reports/finance/revenue-summary', { params: { startDate, endDate } })
    return response.data.data
  },

  // Student Financial Statement APIs
  getStudentFinancialStatement: async (studentId: string, startDate?: string, endDate?: string) => {
    const response = await apiClient.get(`/reports/finance/student/${studentId}/statement`, { params: { startDate, endDate } })
    return response.data.data
  },

  getStudentBalanceSummary: async (studentId: string) => {
    const response = await apiClient.get(`/reports/finance/student/${studentId}/balance-summary`)
    return response.data.data
  },
}
