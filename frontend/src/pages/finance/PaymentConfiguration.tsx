import { useEffect, useState } from 'react'
import { financeService } from '../../services/financeService'
import { PaymentMethod } from '../../types/finance'
import type { PaymentMethodConfiguration, MobileMoneyProvider } from '../../types/finance'
import { CreditCard, Smartphone, DollarSign, Building2, Check, X } from 'lucide-react'

const PaymentConfiguration = () => {
  const [paymentMethods, setPaymentMethods] = useState<PaymentMethodConfiguration[]>([])
  const [mobileProviders, setMobileProviders] = useState<MobileMoneyProvider[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    try {
      setLoading(true)
      const [methodsRes, providersRes] = await Promise.all([
        financeService.getPaymentMethodConfigurations(),
        financeService.getMobileMoneyProviders()
      ])
      setPaymentMethods(methodsRes.data || [])
      setMobileProviders(providersRes.data || [])
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load payment configurations')
    } finally {
      setLoading(false)
    }
  }

  const togglePaymentMethod = async (paymentMethod: string, isEnabled: boolean) => {
    try {
      if (isEnabled) {
        await financeService.disablePaymentMethod(paymentMethod)
      } else {
        await financeService.enablePaymentMethod(paymentMethod)
      }
      loadData()
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update payment method')
    }
  }

  const getPaymentMethodIcon = (method: PaymentMethod) => {
    switch (method) {
      case PaymentMethod.CASH:
        return <DollarSign className="w-5 h-5" />
      case PaymentMethod.CARD:
        return <CreditCard className="w-5 h-5" />
      case PaymentMethod.MOBILE_MONEY:
        return <Smartphone className="w-5 h-5" />
      case PaymentMethod.BANK_TRANSFER:
        return <Building2 className="w-5 h-5" />
      default:
        return <DollarSign className="w-5 h-5" />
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
      <h1 className="text-2xl font-bold text-gray-900">Payment Configuration</h1>

      {error && (
        <div className="bg-red-50 border border-red-200 rounded-lg p-4">
          <p className="text-red-800">{error}</p>
        </div>
      )}

      {/* Payment Methods */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
        <h2 className="text-lg font-semibold text-gray-900 mb-4">Payment Methods</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {Object.values(PaymentMethod).map((method) => {
            const config = paymentMethods.find(p => p.paymentMethod === method)
            const isEnabled = config?.isEnabled || false
            
            return (
              <div
                key={method}
                className={`border rounded-lg p-4 ${
                  isEnabled ? 'border-green-300 bg-green-50' : 'border-gray-200'
                }`}
              >
                <div className="flex items-center justify-between">
                  <div className="flex items-center">
                    <div className={`p-2 rounded-lg ${isEnabled ? 'bg-green-100 text-green-600' : 'bg-gray-100 text-gray-400'}`}>
                      {getPaymentMethodIcon(method)}
                    </div>
                    <div className="ml-3">
                      <p className="text-sm font-medium text-gray-900">{method}</p>
                      <p className="text-xs text-gray-500">
                        {isEnabled ? 'Enabled' : 'Disabled'}
                      </p>
                    </div>
                  </div>
                  <button
                    onClick={() => togglePaymentMethod(method, isEnabled)}
                    className={`p-2 rounded-lg transition ${
                      isEnabled 
                        ? 'bg-green-100 text-green-600 hover:bg-green-200' 
                        : 'bg-gray-100 text-gray-400 hover:bg-gray-200'
                    }`}
                  >
                    {isEnabled ? <Check className="w-5 h-5" /> : <X className="w-5 h-5" />}
                  </button>
                </div>
              </div>
            )
          })}
        </div>
      </div>

      {/* Mobile Money Providers */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-semibold text-gray-900">Mobile Money Providers</h2>
          <button className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition text-sm">
            Add Provider
          </button>
        </div>
        
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Name
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Code
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Description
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
              {mobileProviders.map((provider) => (
                <tr key={provider.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="flex items-center">
                      <Smartphone className="w-5 h-5 text-gray-400 mr-2" />
                      <div className="text-sm font-medium text-gray-900">{provider.name}</div>
                    </div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {provider.code}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {provider.description || '-'}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
                      provider.isActive ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
                    }`}>
                      {provider.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium space-x-2">
                    <button className="text-blue-600 hover:text-blue-900">Edit</button>
                    <button className="text-red-600 hover:text-red-900">Delete</button>
                  </td>
                </tr>
              ))}
              {mobileProviders.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-6 py-12 text-center text-gray-500">
                    No mobile money providers configured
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

export default PaymentConfiguration
