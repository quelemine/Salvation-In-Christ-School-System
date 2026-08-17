import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { financeService } from '../../services/financeService'
import { Search, Download, ArrowLeft } from 'lucide-react'
import type { StudentFinancialStatement, FinancialStatementEntry } from '../../types/finance'

const StudentFinancialStatement = () => {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const studentId = searchParams.get('studentId')
  
  const [statement, setStatement] = useState<StudentFinancialStatement | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [searchStudentId, setSearchStudentId] = useState(studentId || '')

  useEffect(() => {
    if (studentId) {
      loadStatement(studentId)
    }
  }, [studentId])

  const loadStatement = async (id: string) => {
    try {
      setLoading(true)
      const response = await financeService.getStudentFinancialStatement(id)
      setStatement(response.data)
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load financial statement')
    } finally {
      setLoading(false)
    }
  }

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault()
    if (searchStudentId) {
      loadStatement(searchStudentId)
    }
  }

  const formatCurrency = (amount: number, currency: string) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currency,
      minimumFractionDigits: 2
    }).format(amount)
  }

  const getEntryTypeColor = (type: string) => {
    switch (type) {
      case 'FEE':
        return 'text-red-600'
      case 'PAYMENT':
        return 'text-green-600'
      case 'DISCOUNT':
        return 'text-blue-600'
      case 'SCHOLARSHIP':
        return 'text-purple-600'
      case 'WAIVER':
        return 'text-orange-600'
      default:
        return 'text-gray-600'
    }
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
      <div className="flex items-center">
        <button
          onClick={() => navigate('/finance')}
          className="mr-4 p-2 hover:bg-gray-100 rounded-lg transition"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>
        <h1 className="text-2xl font-bold text-gray-900">Student Financial Statement</h1>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 rounded-lg p-4">
          <p className="text-red-800">{error}</p>
        </div>
      )}

      {/* Search Student */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-4">
        <form onSubmit={handleSearch} className="flex gap-4">
          <div className="flex-1 relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
            <input
              type="text"
              placeholder="Enter Student ID"
              value={searchStudentId}
              onChange={(e) => setSearchStudentId(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
          <button
            type="submit"
            className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
          >
            Search
          </button>
        </form>
      </div>

      {statement && (
        <>
          {/* Student Summary */}
          <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <h2 className="text-lg font-semibold text-gray-900 mb-4">Student Information</h2>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
              <div>
                <p className="text-sm text-gray-500">Student Name</p>
                <p className="text-lg font-medium text-gray-900">{statement.studentName}</p>
              </div>
              <div>
                <p className="text-sm text-gray-500">Student ID</p>
                <p className="text-lg font-medium text-gray-900">{statement.studentIdNumber}</p>
              </div>
              <div>
                <p className="text-sm text-gray-500">Class</p>
                <p className="text-lg font-medium text-gray-900">{statement.className}</p>
              </div>
              <div>
                <p className="text-sm text-gray-500">USD Balance</p>
                <p className={`text-lg font-medium ${statement.usdBalance > 0 ? 'text-red-600' : 'text-green-600'}`}>
                  {formatCurrency(statement.usdBalance, 'USD')}
                </p>
              </div>
              <div>
                <p className="text-sm text-gray-500">LRD Balance</p>
                <p className={`text-lg font-medium ${statement.lrdBalance > 0 ? 'text-red-600' : 'text-green-600'}`}>
                  {formatCurrency(statement.lrdBalance, 'LRD')}
                </p>
              </div>
            </div>
          </div>

          {/* Transaction History */}
          <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <div className="flex items-center justify-between mb-4">
              <h2 className="text-lg font-semibold text-gray-900">Transaction History</h2>
              <button className="flex items-center px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition">
                <Download className="w-4 h-4 mr-2" />
                Export
              </button>
            </div>
            
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Date
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Type
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Description
                    </th>
                    <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Debit
                    </th>
                    <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Credit
                    </th>
                    <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Balance
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {statement.entries.map((entry: FinancialStatementEntry) => (
                    <tr key={entry.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {new Date(entry.date).toLocaleDateString()}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className={`text-sm font-medium ${getEntryTypeColor(entry.type)}`}>
                          {entry.type}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm text-gray-900">
                        {entry.description}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm text-gray-900">
                        {entry.debit > 0 ? formatCurrency(entry.debit, entry.currency) : '-'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm text-gray-900">
                        {entry.credit > 0 ? formatCurrency(entry.credit, entry.currency) : '-'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium text-gray-900">
                        {formatCurrency(entry.balance, entry.currency)}
                      </td>
                    </tr>
                  ))}
                  {statement.entries.length === 0 && (
                    <tr>
                      <td colSpan={6} className="px-6 py-12 text-center text-gray-500">
                        No transactions found
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </div>
  )
}

export default StudentFinancialStatement
