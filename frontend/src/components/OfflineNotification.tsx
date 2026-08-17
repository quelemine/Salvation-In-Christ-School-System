import { AlertTriangle, Info, X } from 'lucide-react'
import { useState, useEffect } from 'react'
import { connectionMonitor } from '../sync/ConnectionMonitor'

/**
 * Component to display offline mode notifications.
 * Shows alerts when offline and when connection is restored.
 */

export function OfflineNotification() {
  const [isOnline, setIsOnline] = useState(true)
  const [showNotification, setShowNotification] = useState(false)
  const [notificationType, setNotificationType] = useState<'offline' | 'restored'>('offline')

  useEffect(() => {
    const unsubscribe = connectionMonitor.onStatusChange((status) => {
      const wasOnline = isOnline
      setIsOnline(status === 'ONLINE')

      if (wasOnline && status === 'OFFLINE') {
        // Went offline
        setNotificationType('offline')
        setShowNotification(true)
      } else if (!wasOnline && status === 'ONLINE') {
        // Connection restored
        setNotificationType('restored')
        setShowNotification(true)
      }
    })

    return unsubscribe
  }, [isOnline])

  const handleClose = () => {
    setShowNotification(false)
  }

  if (!showNotification) return null

  return (
    <div className="fixed top-4 right-4 z-50 max-w-sm">
      <div
        className={`flex items-start gap-3 p-4 rounded-lg shadow-lg border ${
          notificationType === 'offline'
            ? 'bg-orange-50 dark:bg-orange-900/20 border-orange-200 dark:border-orange-800'
            : 'bg-green-50 dark:bg-green-900/20 border-green-200 dark:border-green-800'
        }`}
      >
        <div
          className={`flex-shrink-0 ${
            notificationType === 'offline' ? 'text-orange-600 dark:text-orange-400' : 'text-green-600 dark:text-green-400'
          }`}
        >
          {notificationType === 'offline' ? (
            <AlertTriangle className="w-5 h-5" />
          ) : (
            <Info className="w-5 h-5" />
          )}
        </div>

        <div className="flex-1">
          <h3
            className={`font-medium text-sm ${
              notificationType === 'offline'
                ? 'text-orange-900 dark:text-orange-100'
                : 'text-green-900 dark:text-green-100'
            }`}
          >
            {notificationType === 'offline' ? 'You are offline' : 'Connection restored'}
          </h3>
          <p
            className={`text-xs mt-1 ${
              notificationType === 'offline'
                ? 'text-orange-700 dark:text-orange-300'
                : 'text-green-700 dark:text-green-300'
            }`}
          >
            {notificationType === 'offline'
              ? 'Attendance will be saved locally and synced when connection is restored.'
              : 'Your pending changes are being synchronized.'}
          </p>
        </div>

        <button
          onClick={handleClose}
          className={`flex-shrink-0 p-1 rounded-md hover:bg-black/5 dark:hover:bg-white/10 ${
            notificationType === 'offline'
              ? 'text-orange-600 dark:text-orange-400'
              : 'text-green-600 dark:text-green-400'
          }`}
        >
          <X className="w-4 h-4" />
        </button>
      </div>
    </div>
  )
}
