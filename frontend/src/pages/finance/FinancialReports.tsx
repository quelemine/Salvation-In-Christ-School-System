import { useEffect, useState } from 'react'
import { financeService } from '../../services/financeService'
import type { DailyCollectionReport, OutstandingFeesReport, PaymentReport, RevenueSummaryReport } from '../../types/finance'
import { Calendar, DollarSign, TrendingUp, FileText, Download } from 'lucide-react'

const FinancialReports = () => {
  const [dailyReport, setDailyReport] = useState<DailyCollectionReport | null>(null)
  const [outstandingReport, setOutstandingReport] = useState<OutstandingFeesReport | null>(null)
  const [paymentReport, setPaymentReport] = useState<PaymentReport | null>(null)
  const [revenueReport, setRevenueReport] = useState<RevenueSummaryReport | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')

  useEffect(() => {
    // Set default date range to current month
    const now = new Date()
    const firstDay = new Date(now.getFullYear(), now.getMonth(), 1)
    const lastDay = new Date(now.getFullYear(), now.getMonth() + 1, 0)
    
    setStartDate(firstDay.toISOString().split('T')[0])
    setEndDate(lastDay.toISOString().split('T')[0])
  }, [])

  useEffect(() => {
    if (startDate && endDate) {
      loadReports()
    }
  }, [startDate, endDate])

  const loadReports = async () => {
    try {
      setLoading(true)
      
      const [daily, outstanding, payment, revenue] = await Promise.all([
        financeService.getDailyCollectionReport(new Date().toISOString().split('T')[0]),
        financeService.getOutstandingFeesReport(),
        financeService.getPaymentReport(startDate, endDate),
        financeService.getRevenueSummary(startDate, endDate)
      ])
      
      setDailyReport(daily.data)
      setOutstandingReport(outstanding.data)
      setPaymentReport(payment.data)
      setRevenueReport(revenue.data)
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load financial reports')
    } finally {
      setLoading(false)
    }
  }

  const formatCurrency = (amount: number, currency: string = 'USD') => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currency,
      minimumFractionDigits: 2
    }).format(amount)
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Financial Reports</h1>
        <button className="flex items-center px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
          <Download className="w-4 h-4 mr-2" />
          Export All Reports
        </button>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 rounded-lg p-4">
          <p className="text-red-800">{error}</p>
        </div>
      )}

      {/* Date Filter */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-4">
        <div className="flex items-end gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Start Date</label>
            <input
              type="date"
              value={startDate}
              onChange={(e) => setStartDate(e.target.value)}
              className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">End Date</label>
            <input
              type="date"
              value={endDate}
              onChange={(e) => setEndDate(e.target.value)}
              className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
          <button
            onClick={loadReports}
            className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
          >
            Generate Reports
          </button>
        </div>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm font-medium text-gray-500">Daily Collections (USD)</p>
              <p className="text-2xl font-bold text-gray-900 mt-1">
                {dailyReport ? formatCurrency(dailyReport.usdTotal, 'USD') : '$0.00'}
              </p>
            </div>
            <div className="p-3 bg-blue-100 rounded-lg">
              <DollarSign className="w-6 h-6 text-blue-600" />
            </div>
          </div>
          <p className="text-sm text-gray-500 mt-2">
            {dailyReport?.transactionCount || 0} transactions today
          </p>
        </div>

        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm font-medium text-gray-500">Daily Collections (LRD)</p>
              <p className="text-2xl font-bold text-gray-900 mt-1">
                {dailyReport ? formatCurrency(dailyReport.lrdTotal, 'LRD') : 'L$0.00'}
              </p>
            </div>
            <div className="p-3 bg-green-100 rounded-lg">
              <DollarSign className="w-6 h-6 text-green-600" />
            </div>
          </div>
          <p className="text-sm text-gray-500 mt-2">
            Today's collections
          </p>
        </div>

        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm font-medium text-gray-500">Outstanding Fees (USD)</p>
              <p className="text-2xl font-bold text-red-600 mt-1">
                {outstandingReport ? formatCurrency(outstandingReport.usdOutstanding, 'USD') : '$0.00'}
              </p>
            </div>
            <div className="p-3 bg-red-100 rounded-lg">
              <FileText className="w-6 h-6 text-red-600" />
            </div>
          </div>
          <p className="text-sm text-gray-500 mt-2">
            {outstandingReport?.outstandingCount || 0} students with outstanding fees
          </p>
        </div>

        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm font-medium text-gray-500">Total Revenue (USD)</p>
              <p className="text-2xl font-bold text-gray-900 mt-1">
                {revenueReport ? formatCurrency(revenueReport.usdRevenue, 'USD') : '$0.00'}
              </p>
            </div>
            <div className="p-3 bg-purple-100 rounded-lg">
              <TrendingUp className="w-6 h-6 text-purple-600" />
            </div>
          </div>
          <p className="text-sm text-gray-500 mt-2">
            Selected period revenue
          </p>
        </div>
      </div>

      {/* Payment Report */}
      {paymentReport && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-lg font-semibold text-gray-900">Payment Report</h2>
            <div className="flex items-center text-sm text-gray-500">
              <Calendar className="w-4 h-4 mr-2" />
              {new Date(paymentReport.startDate).toLocaleDateString()} - {new Date(paymentReport.endDate).toLocaleDateString()}
            </div>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
            <div className="bg-blue-50 rounded-lg p-4">
              <p className="text-sm text-blue-600 font-medium">Total USD Collected</p>
              <p className="text-xl font-bold text-blue-900 mt-1">
                {formatCurrency(paymentReport.usdTotal, 'USD')}
              </p>
            </div>
            <div className="bg-green-50 rounded-lg p-4">
              <p className="text-sm text-green-600 font-medium">Total LRD Collected</p>
              <p className="text-xl font-bold text-green-900 mt-1">
                {formatCurrency(paymentReport.lrdTotal, 'LRD')}
              </p>
            </div>
            <div className="bg-purple-50 rounded-lg p-4">
              <p className="text-sm text-purple-600 font-medium">Total Transactions</p>
              <p className="text-xl font-bold text-purple-900 mt-1">
                {paymentReport.totalTransactions}
              </p>
            </div>
          </div>

          <h3 className="text-md font-medium text-gray-700 mb-3">Payment Methods Breakdown</h3>
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Payment Method
                  </th>
                  <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Total Amount
                  </th>
                  <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Transactions
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {paymentReport.methodSummaries.map((summary, index) => (
                  <tr key={index} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      {summary.paymentMethod}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium text-gray-900">
                      {formatCurrency(summary.totalAmount, 'USD')}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm text-gray-500">
                      {summary.transactionCount}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Revenue Summary */}
      {revenueReport && (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-lg font-semibold text-gray-900">Revenue Summary</h2>
            <div className="flex items-center text-sm text-gray-500">
              <Calendar className="w-4 h-4 mr-2" />
              {new Date(revenueReport.startDate).toLocaleDateString()} - {new Date(revenueReport.endDate).toLocaleDateString()}
            </div>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <h3 className="text-md font-medium text-gray-700 mb-3">USD Revenue</h3>
              <div className="space-y-3">
                <div className="flex justify-between items-center">
                  <span className="text-sm text-gray-600">Revenue Collected</span>
                  <span className="text-sm font-medium text-gray-900">
                    {formatCurrency(revenueReport.usdRevenue, 'USD')}
                  </span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-sm text-gray-600">Total Invoiced</span>
                  <span className="text-sm font-medium text-gray-900">
                    {formatCurrency(revenueReport.usdInvoiced, 'USD')}
                  </span>
                </div>
                <div className="flex justify-between items-center pt-2 border-t">
                  <span className="text-sm font-medium text-gray-700">Collection Rate</span>
                  <span className="text-sm font-bold text-gray-900">
                    {revenueReport.usdInvoiced > 0 
                      ? ((revenueReport.usdRevenue / revenueReport.usdInvoiced) * 100).toFixed(1) 
                      : '0'}%
                  </span>
                </div>
              </div>
            </div>
            
            <div>
              <h3 className="text-md font-medium text-gray-700 mb-3">LRD Revenue</h3>
              <div className="space-y-3">
                <div className="flex justify-between items-center">
                  <span className="text-sm text-gray-600">Revenue Collected</span>
                  <span className="text-sm font-medium text-gray-900">
                    {formatCurrency(revenueReport.lrdRevenue, 'LRD')}
                  </span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-sm text-gray-600">Total Invoiced</span>
                  <span className="text-sm font-medium text-gray-900">
                    {formatCurrency(revenueReport.lrdInvoiced, 'LRD')}
                  </span>
                </div>
                <div className="flex justify-between items-center pt-2 border-t">
                  <span className="text-sm font-medium text-gray-700">Collection Rate</span>
                  <span className="text-sm font-bold text-gray-900">
                    {revenueReport.lrdInvoiced > 0 
                      ? ((revenueReport.lrdRevenue / revenueReport.lrdInvoiced) * 100).toFixed(1) 
                      : '0'}%
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default FinancialReports
