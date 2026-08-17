import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { financeService } from '../services/financeService'
import { Plus, Search, Filter, FileText, Check, X } from 'lucide-react'
import type { Invoice } from '../types/finance'
import { InvoiceStatus } from '../types/finance'

const InvoiceList = () => {
  const navigate = useNavigate()
  const [invoices, setInvoices] = useState<Invoice[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState('')

  useEffect(() => {
    loadInvoices()
  }, [])

  const loadInvoices = async () => {
    try {
      setLoading(true)
      const response = await financeService.getInvoices()
      setInvoices(response.data || [])
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load invoices')
    } finally {
      setLoading(false)
    }
  }

  const issueInvoice = async (id: string) => {
    try {
      await financeService.issueInvoice(id)
      loadInvoices()
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to issue invoice')
    }
  }

  const markAsPaid = async (id: string) => {
    if (!window.confirm('Are you sure you want to mark this invoice as paid?')) return

    try {
      await financeService.markInvoiceAsPaid(id)
      loadInvoices()
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to mark invoice as paid')
    }
  }

  const cancelInvoice = async (id: string) => {
    if (!window.confirm('Are you sure you want to cancel this invoice?')) return

    try {
      await financeService.cancelInvoice(id)
      loadInvoices()
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to cancel invoice')
    }
  }

  const filteredInvoices = invoices.filter((invoice) => {
    const matchesSearch = invoice.studentName.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         invoice.studentIdNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         invoice.invoiceNumber.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesStatus = statusFilter ? invoice.status === statusFilter : true
    return matchesSearch && matchesStatus
  })

  const formatCurrency = (amount: number, currencyCode: string) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currencyCode,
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
        <h1 className="text-2xl font-bold text-gray-900">Invoices</h1>
        <button
          onClick={() => navigate('/finance/invoices/create')}
          className="flex items-center px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
        >
          <Plus className="w-5 h-5 mr-2" />
          Generate Invoice
        </button>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 rounded-lg p-4">
          <p className="text-red-800">{error}</p>
        </div>
      )}

      {/* Filters */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-4">
        <div className="flex flex-col md:flex-row gap-4">
          <div className="flex-1 relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
            <input
              type="text"
              placeholder="Search invoices..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
          <div className="flex items-center gap-2">
            <Filter className="text-gray-400 w-5 h-5" />
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
              className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value="">All Status</option>
              <option value={InvoiceStatus.DRAFT}>Draft</option>
              <option value={InvoiceStatus.ISSUED}>Issued</option>
              <option value={InvoiceStatus.PARTIALLY_PAID}>Partially Paid</option>
              <option value={InvoiceStatus.PAID}>Paid</option>
              <option value={InvoiceStatus.OVERDUE}>Overdue</option>
              <option value={InvoiceStatus.CANCELLED}>Cancelled</option>
            </select>
          </div>
        </div>
      </div>

      {/* Invoice Table */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Invoice Number
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Student
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Net Amount
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Paid Amount
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Balance
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Invoice Date
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Due Date
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Status
                </th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Actions
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredInvoices.length > 0 ? (
                filteredInvoices.map((invoice) => (
                  <tr key={invoice.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-gray-900">{invoice.invoiceNumber}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-gray-900">{invoice.studentName}</div>
                      <div className="text-sm text-gray-500">{invoice.studentIdNumber}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      {formatCurrency(invoice.netAmount, invoice.currencyCode)}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {formatCurrency(invoice.amountPaid, invoice.currencyCode)}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      {formatCurrency(invoice.balanceAmount, invoice.currencyCode)}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {new Date(invoice.invoiceDate).toLocaleDateString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {invoice.dueDate ? new Date(invoice.dueDate).toLocaleDateString() : '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
                        invoice.status === InvoiceStatus.PAID ? 'bg-green-100 text-green-800' :
                        invoice.status === InvoiceStatus.PARTIALLY_PAID ? 'bg-yellow-100 text-yellow-800' :
                        invoice.status === InvoiceStatus.ISSUED ? 'bg-blue-100 text-blue-800' :
                        invoice.status === InvoiceStatus.OVERDUE ? 'bg-red-100 text-red-800' :
                        invoice.status === InvoiceStatus.DRAFT ? 'bg-gray-100 text-gray-800' :
                        'bg-gray-100 text-gray-800'
                      }`}>
                        {invoice.status}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-2">
                      <button className="text-blue-600 hover:text-blue-900">
                        <FileText className="w-5 h-5 inline" />
                      </button>
                      {invoice.status === InvoiceStatus.DRAFT && (
                        <button
                          onClick={() => issueInvoice(invoice.id)}
                          className="text-green-600 hover:text-green-900"
                          title="Issue Invoice"
                        >
                          <Check className="w-5 h-5 inline" />
                        </button>
                      )}
                      {(invoice.status === InvoiceStatus.ISSUED || invoice.status === InvoiceStatus.PARTIALLY_PAID) && (
                        <button
                          onClick={() => markAsPaid(invoice.id)}
                          className="text-green-600 hover:text-green-900"
                          title="Mark as Paid"
                        >
                          <Check className="w-5 h-5 inline" />
                        </button>
                      )}
                      {(invoice.status === InvoiceStatus.DRAFT || invoice.status === InvoiceStatus.ISSUED) && (
                        <button
                          onClick={() => cancelInvoice(invoice.id)}
                          className="text-red-600 hover:text-red-900"
                          title="Cancel Invoice"
                        >
                          <X className="w-5 h-5 inline" />
                        </button>
                      )}
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={9} className="px-6 py-12 text-center text-gray-500">
                    No invoices found
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}

export default InvoiceList
