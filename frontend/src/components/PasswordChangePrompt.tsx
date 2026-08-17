import { useEffect } from 'react'
import { useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { AlertCircle, Lock } from 'lucide-react'
import type { RootState } from '../store'

const PasswordChangePrompt = () => {
  const { user } = useSelector((state: RootState) => state.auth)
  const navigate = useNavigate()

  useEffect(() => {
    if (user?.passwordChangeRequired) {
      // Redirect to settings page to change password
      navigate('/settings')
    }
  }, [user, navigate])

  if (!user?.passwordChangeRequired) {
    return null
  }

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div className="bg-white rounded-lg shadow-xl p-6 max-w-md w-full mx-4">
        <div className="flex items-center space-x-3 mb-4">
          <div className="bg-yellow-100 p-2 rounded-full">
            <AlertCircle className="w-6 h-6 text-yellow-600" />
          </div>
          <div>
            <h3 className="text-lg font-semibold text-slate-900">Password Change Required</h3>
            <p className="text-sm text-slate-600">For your security, please change your default password</p>
          </div>
        </div>
        <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-4 mb-4">
          <div className="flex items-start space-x-2">
            <Lock className="w-5 h-5 text-yellow-600 mt-0.5" />
            <div>
              <p className="text-sm text-yellow-800 font-medium">Security Notice</p>
              <p className="text-xs text-yellow-700 mt-1">
                You are using a temporary password. Please create a new secure password to continue using the system.
              </p>
            </div>
          </div>
        </div>
        <button
          onClick={() => navigate('/settings')}
          className="w-full bg-blue-600 text-white py-2 px-4 rounded-lg hover:bg-blue-700 transition-colors"
        >
          Change Password Now
        </button>
      </div>
    </div>
  )
}

export default PasswordChangePrompt
