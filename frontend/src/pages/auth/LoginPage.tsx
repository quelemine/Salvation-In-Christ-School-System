import { useState } from 'react'
import { useDispatch } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { login } from '../../store/authSlice'
import type { AppDispatch } from '../../store'
import sicmssLogo from '../../assets/images/sicmss_logo.jpeg'

const LoginPage = () => {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const dispatch = useDispatch<AppDispatch>()

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError('')
    
    // Clear any existing tokens before login attempt
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('user')
    
    console.log('[LoginPage DEBUG] === LOGIN ATTEMPT START ===')
    console.log('[LoginPage DEBUG] Email:', email)
    console.log('[LoginPage DEBUG] Email length:', email.length)
    console.log('[LoginPage DEBUG] Password length:', password.length)
    console.log('[LoginPage DEBUG] localStorage before login:', {
      accessToken: localStorage.getItem('accessToken'),
      refreshToken: localStorage.getItem('refreshToken'),
      user: localStorage.getItem('user'),
    })
    
    try {
      console.log('[LoginPage DEBUG] Dispatching login action...')
      const result = await dispatch(login({ email, password }))
      console.log('[LoginPage DEBUG] Login action result:', result)
      console.log('[LoginPage DEBUG] Result type:', result.type)
      console.log('[LoginPage DEBUG] Result payload:', result.payload)
      console.log('[LoginPage DEBUG] Result meta:', result.meta)
      
      if (login.fulfilled.match(result)) {
        console.log('[LoginPage DEBUG] === LOGIN SUCCESS ===')
        console.log('[LoginPage DEBUG] localStorage after login:', {
          accessToken: localStorage.getItem('accessToken')?.substring(0, 20) + '...',
          refreshToken: localStorage.getItem('refreshToken')?.substring(0, 20) + '...',
          user: localStorage.getItem('user'),
        })
        console.log('[LoginPage DEBUG] Navigating to dashboard...')
        // Use React Router navigation instead of full page reload
        navigate('/dashboard')
      } else if (login.rejected.match(result)) {
        console.log('[LoginPage DEBUG] === LOGIN FAILED ===')
        console.log('[LoginPage DEBUG] Login rejected with:', result)
        console.log('[LoginPage DEBUG] Error payload:', result.payload)
        setError('Login failed. Please try again.')
      } else {
        console.log('[LoginPage DEBUG] === LOGIN PENDING ===')
        console.log('[LoginPage DEBUG] Login still pending:', result)
      }
    } catch (err: any) {
      console.error('[LoginPage DEBUG] === LOGIN ERROR ===')
      console.error('[LoginPage DEBUG] Error:', err)
      console.error('[LoginPage DEBUG] Error message:', err.message)
      console.error('[LoginPage DEBUG] Error response:', err.response)
      setError(err || 'Login failed. Please try again.')
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-50 to-secondary-50">
      <div className="max-w-md w-full mx-4">
        <div className="bg-white rounded-lg shadow-xl p-8">
          <div className="flex flex-col items-center mb-8">
            <img 
              src={sicmssLogo} 
              alt="SICSS Logo" 
              className="w-24 h-24 object-contain mb-4"
            />
            <h1 className="text-2xl font-bold text-slate-900">SICSS</h1>
            <p className="text-slate-500 text-sm">Salvation In Christ School System</p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-6">
            <div>
              <label htmlFor="email" className="block text-sm font-medium text-slate-700 mb-2">
                Email
              </label>
              <input
                id="email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="input"
                placeholder="Enter your email"
                required
              />
            </div>

            <div>
              <label htmlFor="password" className="block text-sm font-medium text-slate-700 mb-2">
                Password
              </label>
              <input
                id="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="input"
                placeholder="Enter your password"
                required
              />
            </div>

            {error && (
              <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                {error}
              </div>
            )}

            <button
              type="submit"
              className="w-full bg-gradient-to-r from-primary-600 to-accent-600 text-white py-3 text-lg font-medium rounded-md hover:from-primary-700 hover:to-accent-700 transition-all"
            >
              Sign In
            </button>

            <div className="text-center">
              <a href="/forgot-password" className="text-primary-600 hover:text-primary-700 text-sm">
                Forgot your password?
              </a>
            </div>
          </form>

          <div className="mt-6 text-center text-sm text-slate-500">
            Contact your administrator to create an account.
          </div>
        </div>
      </div>
    </div>
  )
}

export default LoginPage
