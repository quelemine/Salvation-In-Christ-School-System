import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { fetchFinanceDashboard } from '../store/slices/financeSlice'
import { RootState } from '../store'
import { DollarSign, TrendingUp, Users, AlertCircle, Calendar, CreditCard } from 'lucide-react'

const FinanceDashboard = () => {
  const dispatch = useDispatch()
  const { dashboard, loading, error } = useSelector((state: RootState) => state.finance)

  useEffect(() => {
    console.log('[FinanceDashboard] Fetching dashboard data...')
    dispatch(fetchFinanceDashboard() as any)
  }, [dispatch])

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    )
  }

  if (error) {
    console.error('[FinanceDashboard] Error:', error)
    return (
      <div className="bg-red-50 border border-red-200 rounded-lg p-4">
        <div className="flex items-center text-red-800">
          <AlertCircle className="w-5 h-5 mr-2" />
          <span>{error}</span>
        </div>
        <button
          onClick={() => dispatch(fetchFinanceDashboard() as any)}
          className="mt-2 text-red-600 underline text-sm"
        >
          Retry
        </button>
      </div>
    )
  }

  if (!dashboard) {
    console.log('[FinanceDashboard] No dashboard data available')
    return (
      <div className="text-center py-12 text-gray-500">
        <AlertCircle className="w-12 h-12 text-gray-300 mx-auto mb-4" />
        <p>No dashboard data available</p>
        <p className="text-sm text-gray-400 mt-1">Please check if finance data exists in the system</p>
        <button
          onClick={() => dispatch(fetchFinanceDashboard() as any)}
          className="mt-4 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
        >
          Refresh
        </button>
      </div>
    )
  }

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-NG', {
      style: 'currency',
      currency: 'NGN',
    }).format(amount)
  }

  // Safely get dashboard data with fallbacks
  const safeDashboard = dashboard || {
    totalExpectedFees: 0,
    totalCollected: 0,
    outstandingBalance: 0,
    totalStudents: 0,
    paidStudents: 0,
    unpaidStudents: 0,
    monthlyRevenue: 0,
    pendingInvoices: 0,
    recentPayments: [],
  }

  const cards = [
    {
      title: 'Total Expected Fees',
      value: formatCurrency(safeDashboard.totalExpectedFees),
      icon: DollarSign,
      color: 'bg-primary-500',
      textColor: 'text-primary-600',
    },
    {
      title: 'Total Collected',
      value: formatCurrency(safeDashboard.totalCollected),
      icon: TrendingUp,
      color: 'bg-green-500',
      textColor: 'text-green-600',
    },
    {
      title: 'Outstanding Balance',
      value: formatCurrency(safeDashboard.outstandingBalance),
      icon: AlertCircle,
      color: 'bg-red-500',
      textColor: 'text-red-600',
    },
    {
      title: 'Total Students',
      value: safeDashboard.totalStudents.toString(),
      icon: Users,
      color: 'bg-accent-500',
      textColor: 'text-accent-600',
    },
    {
      title: 'Paid Students',
      value: safeDashboard.paidStudents.toString(),
      icon: CreditCard,
      color: 'bg-emerald-500',
      textColor: 'text-emerald-600',
    },
    {
      title: 'Unpaid Students',
      value: safeDashboard.unpaidStudents.toString(),
      icon: Calendar,
      color: 'bg-secondary-500',
      textColor: 'text-secondary-600',
    },
    {
      title: 'Monthly Revenue',
      value: formatCurrency(safeDashboard.monthlyRevenue),
      icon: Calendar,
      color: 'bg-indigo-500',
      textColor: 'text-indigo-600',
    },
    {
      title: 'Pending Invoices',
      value: safeDashboard.pendingInvoices.toString(),
      icon: AlertCircle,
      color: 'bg-amber-500',
      textColor: 'text-amber-600',
    },
  ]

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Finance Dashboard</h1>
        <div className="flex space-x-2">
          <button className="px-4 py-2 bg-gradient-to-r from-primary-600 to-accent-600 text-white rounded-lg hover:from-primary-700 hover:to-accent-700 transition-all">
            Export Report
          </button>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {cards.map((card, index) => (
          <div key={index} className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">{card.title}</p>
                <p className="text-2xl font-bold text-gray-900 mt-1">{card.value}</p>
              </div>
              <div className={`p-3 rounded-lg ${card.color}`}>
                <card.icon className="w-6 h-6 text-white" />
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Recent Payments */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200">
        <div className="p-6 border-b border-gray-200">
          <h2 className="text-lg font-semibold text-gray-900">Recent Payments</h2>
        </div>
        <div className="p-6">
          {safeDashboard.recentPayments && safeDashboard.recentPayments.length > 0 ? (
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Student
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Student ID
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Amount
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Date
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Method
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {safeDashboard.recentPayments.map((payment) => (
                    <tr key={payment.id}>
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                        {payment.studentName}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {payment.studentIdNumber}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                        {formatCurrency(payment.amount)}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {new Date(payment.paymentDate).toLocaleDateString()}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        <span className="px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full bg-primary-100 text-primary-800">
                          {payment.paymentMethod}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="text-center py-8 text-gray-500">
              <p>No recent payments</p>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

export default FinanceDashboard
