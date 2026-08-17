import { useSelector, useDispatch } from 'react-redux'
import { RootState } from '../store'
import { restoreSession, clearAuth } from '../store/authSlice'
import { useEffect, useRef } from 'react'

export const useAuth = () => {
  const dispatch = useDispatch()
  const { isAuthenticated, user, role, loading, error } = useSelector(
    (state: RootState) => state.auth
  )
  const hasRestored = useRef(false)

  useEffect(() => {
    if (!hasRestored.current) {
      console.log('[useAuth DEBUG] === RESTORING SESSION ===')
      console.log('[useAuth DEBUG] localStorage before restore:', {
        accessToken: localStorage.getItem('accessToken')?.substring(0, 20) + '...',
        refreshToken: localStorage.getItem('refreshToken')?.substring(0, 20) + '...',
        user: localStorage.getItem('user'),
      })
      dispatch(restoreSession())
      hasRestored.current = true
      console.log('[useAuth DEBUG] Session restore dispatched')
    }
  }, [dispatch])

  const logout = () => {
    console.log('[useAuth DEBUG] === LOGOUT ===')
    dispatch(clearAuth())
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('user')
    console.log('[useAuth DEBUG] localStorage cleared')
  }

  console.log('[useAuth DEBUG] Current auth state:', {
    isAuthenticated,
    user: user?.email,
    role,
    loading,
    error,
  })

  return {
    isAuthenticated,
    user,
    role,
    loading,
    error,
    logout,
  }
}
